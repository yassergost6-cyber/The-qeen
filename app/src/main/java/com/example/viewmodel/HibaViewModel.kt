package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.HibaDataStore
import com.example.data.HibaRepository
import com.example.data.InMemoryHibaDataStore
import com.example.data.RoomHibaDataStore
import com.example.data.local.HibaDatabase
import com.example.data.local.SessionPreferences
import com.example.model.AuthResult
import com.example.model.AuthTabMode
import com.example.model.BookingRecord
import com.example.model.BookingStatus
import com.example.model.OfferTickerItem
import com.example.model.PortfolioCategory
import com.example.model.PortfolioItem
import com.example.model.RequestType
import com.example.model.UserRole
import com.example.model.UserSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HibaUiState(
  val selectedPortfolioCategory: PortfolioCategory = PortfolioCategory.ALL,
  val selectedPortfolioItem: PortfolioItem? = null,
  val clientName: String = "",
  val clientPhone: String = "",
  val requestType: RequestType = RequestType.COURSE_BOOKING,
  val selectedSubject: String = "",
  val message: String = "",
  val formError: String? = null,
  val confirmationText: String? = null,
  // Auth & Account State
  val authTabMode: AuthTabMode = AuthTabMode.LOGIN,
  val authFullName: String = "",
  val authPhone: String = "",
  val authEmail: String = "",
  val authPassword: String = "",
  val authConfirmPassword: String = "",
  val authError: String? = null,
  val authSuccessMessage: String? = null,
  val isAuthLoading: Boolean = false,
  val currentUser: UserSession? = null,
  val bookings: List<BookingRecord> = emptyList(),
  val registeredUsers: List<UserSession> = emptyList(),
  val offers: List<OfferTickerItem> = HibaRepository.animatedOffers,
  // Admin Controls State
  val adminNewOfferBadge: String = "",
  val adminNewOfferTitle: String = "",
  val adminNewOfferSubject: String = HibaRepository.bookingSubjectOptions.first(),
  val adminNewPassword: String = "",
  val adminNotice: String? = null,
) {
  val filteredPortfolio: List<PortfolioItem>
    get() =
      if (selectedPortfolioCategory == PortfolioCategory.ALL) {
        HibaRepository.portfolioItems
      } else {
        HibaRepository.portfolioItems.filter { it.category == selectedPortfolioCategory }
      }

  val isAdmin: Boolean
    get() = currentUser?.role == UserRole.ADMIN

  val myBookings: List<BookingRecord>
    get() {
      val user = currentUser ?: return emptyList()
      return bookings.filter { it.userId == user.id || it.clientPhone == user.phone }
    }
}

class HibaViewModel(
  private val dataStore: HibaDataStore = InMemoryHibaDataStore(),
) : ViewModel() {
  private val _uiState = MutableStateFlow(HibaUiState())
  val uiState: StateFlow<HibaUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      try {
        dataStore.ensureSeeded()
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        // Proceed with reactive observation even if initial seed encountered a transient I/O issue
      }

      combine(
        dataStore.currentUser,
        dataStore.allBookings,
        dataStore.allUsers,
        dataStore.offers,
      ) { user, bookings, users, offers ->
        QuadData(user, bookings, users, offers)
      }
        .catch { /* Keep last known UI state on transient storage errors */ }
        .collect { (user, bookings, users, offers) ->
          _uiState.update { state ->
            state.copy(
              currentUser = user,
              bookings = bookings,
              registeredUsers = users,
              offers = offers,
            )
          }
        }
    }
  }

  fun selectPortfolioCategory(category: PortfolioCategory) {
    _uiState.update { it.copy(selectedPortfolioCategory = category) }
  }

  fun openPortfolioDetail(item: PortfolioItem) {
    _uiState.update { it.copy(selectedPortfolioItem = item) }
  }

  fun closePortfolioDetail() {
    _uiState.update { it.copy(selectedPortfolioItem = null) }
  }

  fun prepareBooking(type: RequestType, subject: String = "") {
    _uiState.update { state ->
      val activeUser = state.currentUser
      state.copy(
        requestType = type,
        selectedSubject = subject.ifBlank { state.selectedSubject },
        clientName = state.clientName.ifBlank { activeUser?.fullName.orEmpty() },
        clientPhone = state.clientPhone.ifBlank { activeUser?.phone.orEmpty() },
        confirmationText = null,
        formError = null,
      )
    }
  }

  fun updateClientName(name: String) {
    _uiState.update { it.copy(clientName = name, formError = null) }
  }

  fun updateClientPhone(phone: String) {
    _uiState.update { it.copy(clientPhone = phone, formError = null) }
  }

  fun updateRequestType(type: RequestType) {
    _uiState.update { it.copy(requestType = type, confirmationText = null) }
  }

  fun updateSelectedSubject(subject: String) {
    _uiState.update { it.copy(selectedSubject = subject) }
  }

  fun updateMessage(message: String) {
    _uiState.update { it.copy(message = message) }
  }

  fun submitBookingForm() {
    val current = _uiState.value
    val trimmedName = current.clientName.trim()
    val trimmedPhone = current.clientPhone.trim()

    if (trimmedName.isEmpty()) {
      _uiState.update { it.copy(formError = "يرجى إدخال الاسم الكامل للمتابعة.") }
      return
    }
    if (trimmedPhone.length < 9) {
      _uiState.update { it.copy(formError = "يرجى إدخال رقم هاتف صحيح.") }
      return
    }

    val subjectNote =
      if (current.selectedSubject.isNotBlank()) " (${current.selectedSubject})" else ""
    val confirmation =
      "شكرًا لكِ $trimmedName، تم تسجيل طلبكِ: ${current.requestType.label}$subjectNote. للتأكيد السريع يمكنكِ الاتصال بالآنسة زيان صفاء سهام على الرقم ${HibaRepository.expertProfile.phone}."

    viewModelScope.launch {
      dataStore.saveBooking(
        clientName = trimmedName,
        clientPhone = trimmedPhone,
        requestType = current.requestType,
        subject = current.selectedSubject,
        message = current.message,
        userId = current.currentUser?.id,
      )
    }

    _uiState.update {
      it.copy(
        clientName = "",
        clientPhone = "",
        selectedSubject = "",
        message = "",
        formError = null,
        confirmationText = confirmation,
      )
    }
  }

  fun dismissConfirmation() {
    _uiState.update { it.copy(confirmationText = null) }
  }

  // --- Auth & Account Actions ---

  fun selectAuthTab(mode: AuthTabMode) {
    _uiState.update {
      it.copy(
        authTabMode = mode,
        authPassword = "",
        authConfirmPassword = "",
        authError = null,
        authSuccessMessage = null,
      )
    }
  }

  fun updateAuthFullName(value: String) {
    _uiState.update { it.copy(authFullName = value, authError = null) }
  }

  fun updateAuthPhone(value: String) {
    _uiState.update { it.copy(authPhone = value, authError = null) }
  }

  fun updateAuthEmail(value: String) {
    _uiState.update { it.copy(authEmail = value, authError = null) }
  }

  fun updateAuthPassword(value: String) {
    _uiState.update { it.copy(authPassword = value, authError = null) }
  }

  fun updateAuthConfirmPassword(value: String) {
    _uiState.update { it.copy(authConfirmPassword = value, authError = null) }
  }

  fun submitRegister() {
    val current = _uiState.value
    if (current.authPassword != current.authConfirmPassword) {
      _uiState.update { it.copy(authError = "كلمتا السر غير متطابقتين.") }
      return
    }
    _uiState.update { it.copy(isAuthLoading = true, authError = null, authSuccessMessage = null) }
    viewModelScope.launch {
      when (
        val result =
          dataStore.registerUser(
            fullName = current.authFullName,
            phone = current.authPhone,
            email = current.authEmail,
            password = current.authPassword,
          )
      ) {
        is AuthResult.Success -> {
          _uiState.update {
            it.copy(
              isAuthLoading = false,
              authFullName = "",
              authPhone = "",
              authEmail = "",
              authPassword = "",
              authConfirmPassword = "",
              authError = null,
              authSuccessMessage = "مرحبًا بكِ ${result.session.fullName}، تم إنشاء حسابكِ بنجاح.",
            )
          }
        }
        is AuthResult.Error -> {
          _uiState.update {
            it.copy(
              isAuthLoading = false,
              authError = result.message,
            )
          }
        }
      }
    }
  }

  fun submitLogin(adminOnly: Boolean) {
    val current = _uiState.value
    _uiState.update { it.copy(isAuthLoading = true, authError = null, authSuccessMessage = null) }
    viewModelScope.launch {
      when (
        val result =
          dataStore.loginUser(
            phone = current.authPhone,
            password = current.authPassword,
            adminOnly = adminOnly,
          )
      ) {
        is AuthResult.Success -> {
          val greeting =
            if (result.session.role == UserRole.ADMIN) {
              "تم تسجيل دخول الأدمن بنجاح — مرحبًا ${result.session.fullName}."
            } else {
              "تم تسجيل دخولكِ بنجاح — مرحبًا ${result.session.fullName}."
            }
          _uiState.update {
            it.copy(
              isAuthLoading = false,
              authPhone = "",
              authPassword = "",
              authConfirmPassword = "",
              authError = null,
              authSuccessMessage = greeting,
            )
          }
        }
        is AuthResult.Error -> {
          _uiState.update {
            it.copy(
              isAuthLoading = false,
              authError = result.message,
            )
          }
        }
      }
    }
  }

  fun logout() {
    viewModelScope.launch {
      dataStore.logout()
      _uiState.update {
        it.copy(
          authPassword = "",
          authConfirmPassword = "",
          authError = null,
          authSuccessMessage = "تم تسجيل الخروج بنجاح.",
          adminNotice = null,
        )
      }
    }
  }

  // --- Admin Dashboard Actions ---

  fun updateBookingStatus(bookingId: Long, status: BookingStatus) {
    viewModelScope.launch {
      dataStore.updateBookingStatus(bookingId, status)
    }
  }

  fun deleteBooking(bookingId: Long) {
    viewModelScope.launch {
      dataStore.deleteBooking(bookingId)
    }
  }

  fun updateAdminNewOfferBadge(value: String) {
    _uiState.update { it.copy(adminNewOfferBadge = value, adminNotice = null) }
  }

  fun updateAdminNewOfferTitle(value: String) {
    _uiState.update { it.copy(adminNewOfferTitle = value, adminNotice = null) }
  }

  fun updateAdminNewOfferSubject(value: String) {
    _uiState.update { it.copy(adminNewOfferSubject = value, adminNotice = null) }
  }

  fun addCustomOffer() {
    val current = _uiState.value
    if (current.adminNewOfferTitle.isBlank()) {
      _uiState.update { it.copy(adminNotice = "يرجى كتابة نص العرض قبل الإضافة.") }
      return
    }
    viewModelScope.launch {
      dataStore.addCustomOffer(
        badge = current.adminNewOfferBadge,
        title = current.adminNewOfferTitle,
        targetSubject = current.adminNewOfferSubject,
      )
      _uiState.update {
        it.copy(
          adminNewOfferBadge = "",
          adminNewOfferTitle = "",
          adminNotice = "تمت إضافة العرض إلى الشريط المتحرك بنجاح.",
        )
      }
    }
  }

  fun deleteOffer(offerId: String) {
    viewModelScope.launch {
      dataStore.deleteOffer(offerId)
      _uiState.update { it.copy(adminNotice = "تم حذف العرض من الشريط.") }
    }
  }

  fun updateAdminNewPassword(value: String) {
    _uiState.update { it.copy(adminNewPassword = value, adminNotice = null) }
  }

  fun saveAdminPassword() {
    val newPass = _uiState.value.adminNewPassword
    viewModelScope.launch {
      val result = dataStore.updateAdminPassword(newPass)
      _uiState.update { state ->
        if (result.isSuccess) {
          state.copy(
            adminNewPassword = "",
            adminNotice = "تم تحديث كلمة سر الأدمن بنجاح.",
          )
        } else {
          state.copy(
            adminNotice = result.exceptionOrNull()?.message ?: "تعذر تحديث كلمة السر.",
          )
        }
      }
    }
  }

  private data class QuadData(
    val user: UserSession?,
    val bookings: List<BookingRecord>,
    val users: List<UserSession>,
    val offers: List<OfferTickerItem>,
  )

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val appContext = context.applicationContext
        val db = HibaDatabase.getInstance(appContext)
        val prefs = SessionPreferences(appContext)
        HibaViewModel(RoomHibaDataStore(db, prefs))
      }
    }
  }
}
