package com.example.data

import com.example.data.local.BookingRecordEntity
import com.example.data.local.HibaDatabase
import com.example.data.local.ManagedOfferEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.UserAccountEntity
import com.example.model.AuthResult
import com.example.model.BookingRecord
import com.example.model.BookingStatus
import com.example.model.OfferTickerItem
import com.example.model.RequestType
import com.example.model.UserRole
import com.example.model.UserSession
import com.example.security.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface HibaDataStore {
  val currentUser: Flow<UserSession?>
  val allUsers: Flow<List<UserSession>>
  val allBookings: Flow<List<BookingRecord>>
  val offers: Flow<List<OfferTickerItem>>

  suspend fun ensureSeeded()

  suspend fun registerUser(
    fullName: String,
    phone: String,
    email: String,
    password: String,
  ): AuthResult

  suspend fun loginUser(
    phone: String,
    password: String,
    adminOnly: Boolean,
  ): AuthResult

  suspend fun logout()

  suspend fun updateAdminPassword(newPassword: String): Result<Unit>

  suspend fun saveBooking(
    clientName: String,
    clientPhone: String,
    requestType: RequestType,
    subject: String,
    message: String,
    userId: Long?,
  )

  suspend fun updateBookingStatus(bookingId: Long, status: BookingStatus)

  suspend fun deleteBooking(bookingId: Long)

  suspend fun addCustomOffer(badge: String, title: String, targetSubject: String)

  suspend fun deleteOffer(offerId: String)
}

class RoomHibaDataStore(
  private val database: HibaDatabase,
  private val sessionPrefs: SessionPreferences,
) : HibaDataStore {
  private val userDao = database.userAccountDao()
  private val bookingDao = database.bookingRecordDao()
  private val offerDao = database.managedOfferDao()
  private val seedMutex = Mutex()
  @Volatile private var seeded = false

  @OptIn(ExperimentalCoroutinesApi::class)
  override val currentUser: Flow<UserSession?> =
    sessionPrefs.loggedInUserId.flatMapLatest { userId ->
      if (userId == null) {
        flowOf(null)
      } else {
        userDao.observeUserById(userId).map { it?.toSession() }
      }
    }

  override val allUsers: Flow<List<UserSession>> =
    userDao.observeAllUsers().map { list -> list.map { it.toSession() } }

  override val allBookings: Flow<List<BookingRecord>> =
    bookingDao.observeAllBookings().map { list -> list.map { it.toDomain() } }

  override val offers: Flow<List<OfferTickerItem>> =
    offerDao.observeOffers().map { list ->
      if (list.isEmpty()) HibaRepository.animatedOffers
      else list.map { OfferTickerItem(it.id, it.badge, it.title, it.targetSubject) }
    }

  override suspend fun ensureSeeded() {
    if (seeded) return
    seedMutex.withLock {
      if (seeded) return
      val existingAdmin = userDao.findByPhone(PasswordHasher.ADMIN_SEED_PHONE)
      if (existingAdmin == null) {
        userDao.insertUser(
          UserAccountEntity(
            fullName = HibaRepository.expertProfile.fullName,
            phone = PasswordHasher.ADMIN_SEED_PHONE,
            email = HibaRepository.expertProfile.email,
            passwordSalt = PasswordHasher.ADMIN_SEED_SALT_HEX,
            passwordHash = PasswordHasher.ADMIN_SEED_HASH_HEX,
            role = UserRole.ADMIN.name,
          ),
        )
      }
      if (offerDao.countOffers() == 0) {
        offerDao.insertAll(
          HibaRepository.animatedOffers.mapIndexed { index, offer ->
            ManagedOfferEntity(
              id = offer.id,
              badge = offer.badge,
              title = offer.title,
              targetSubject = offer.targetSubject,
              sortOrder = index,
            )
          },
        )
      }
      seeded = true
    }
  }

  override suspend fun registerUser(
    fullName: String,
    phone: String,
    email: String,
    password: String,
  ): AuthResult {
    ensureSeeded()
    val cleanName = fullName.trim()
    val normalizedPhone = PasswordHasher.normalizePhone(phone)
    val cleanEmail = email.trim()
    val cleanPassword = password.trim()

    if (cleanName.length < 2) {
      return AuthResult.Error("يرجى إدخال الاسم الكامل بشكل صحيح.")
    }
    if (normalizedPhone.length < 9) {
      return AuthResult.Error("يرجى إدخال رقم هاتف صحيح مكون من 9 أرقام على الأقل.")
    }
    if (cleanPassword.length < 6) {
      return AuthResult.Error("يجب أن تتكون كلمة السر من 6 أحرف أو أرقام على الأقل.")
    }

    return try {
      if (userDao.findByPhone(normalizedPhone) != null) {
        return AuthResult.Error("رقم الهاتف مسجل مسبقًا، يمكنكِ تسجيل الدخول مباشرة.")
      }

      val salt = PasswordHasher.generateSalt()
      val hash = PasswordHasher.hashPassword(cleanPassword, salt)
      val newId =
        userDao.insertUser(
          UserAccountEntity(
            fullName = cleanName,
            phone = normalizedPhone,
            email = cleanEmail,
            passwordSalt = salt,
            passwordHash = hash,
            role = UserRole.USER.name,
          ),
        )
      sessionPrefs.saveLoggedInUserId(newId)
      val session = UserSession(newId, cleanName, normalizedPhone, cleanEmail, UserRole.USER)
      AuthResult.Success(session)
    } catch (e: kotlinx.coroutines.CancellationException) {
      throw e
    } catch (_: Exception) {
      AuthResult.Error("تعذر إنشاء الحساب، تأكدي من عدم تسجيل رقم الهاتف مسبقًا.")
    }
  }

  override suspend fun loginUser(
    phone: String,
    password: String,
    adminOnly: Boolean,
  ): AuthResult {
    ensureSeeded()
    val normalizedPhone = PasswordHasher.normalizePhone(phone)
    if (normalizedPhone.length < 9) {
      return AuthResult.Error("يرجى إدخال رقم الهاتف الصحيح.")
    }
    val cleanPassword = password.trim()
    if (cleanPassword.isBlank()) {
      return AuthResult.Error("يرجى إدخال كلمة السر.")
    }

    val entity =
      userDao.findByPhone(normalizedPhone)
        ?: return AuthResult.Error("بيانات الدخول غير صحيحة أو الحساب غير مسجل.")

    val verified =
      PasswordHasher.verifyPassword(
        password = cleanPassword,
        saltHex = entity.passwordSalt,
        expectedHashHex = entity.passwordHash,
      )
    if (!verified) {
      return AuthResult.Error("رقم الهاتف أو كلمة السر غير صحيحة.")
    }

    val session = entity.toSession()
    if (adminOnly && session.role != UserRole.ADMIN) {
      return AuthResult.Error("هذا الحساب ليس بصلاحية أدمن.")
    }

    sessionPrefs.saveLoggedInUserId(session.id)
    return AuthResult.Success(session)
  }

  override suspend fun logout() {
    sessionPrefs.clearSession()
  }

  override suspend fun updateAdminPassword(newPassword: String): Result<Unit> {
    val active = currentUser.firstOrNull()
    if (active?.role != UserRole.ADMIN) {
      return Result.failure(IllegalStateException("صلاحية الأدمن مطلوبة."))
    }
    if (newPassword.length < 6) {
      return Result.failure(IllegalArgumentException("يجب أن تكون كلمة السر 6 أحرف على الأقل."))
    }
    val salt = PasswordHasher.generateSalt()
    val hash = PasswordHasher.hashPassword(newPassword, salt)
    userDao.updatePasswordByPhone(active.phone, salt, hash)
    return Result.success(Unit)
  }

  override suspend fun saveBooking(
    clientName: String,
    clientPhone: String,
    requestType: RequestType,
    subject: String,
    message: String,
    userId: Long?,
  ) {
    ensureSeeded()
    bookingDao.insertBooking(
      BookingRecordEntity(
        clientName = clientName.trim(),
        clientPhone = PasswordHasher.normalizePhone(clientPhone).ifBlank { clientPhone.trim() },
        requestType = requestType.name,
        subject = subject.trim(),
        message = message.trim(),
        status = BookingStatus.PENDING.name,
        userId = userId,
      ),
    )
  }

  override suspend fun updateBookingStatus(bookingId: Long, status: BookingStatus) {
    val active = currentUser.firstOrNull()
    if (active?.role != UserRole.ADMIN) return
    bookingDao.updateStatus(bookingId, status.name)
  }

  override suspend fun deleteBooking(bookingId: Long) {
    val active = currentUser.firstOrNull()
    if (active?.role != UserRole.ADMIN) return
    bookingDao.deleteById(bookingId)
  }

  override suspend fun addCustomOffer(badge: String, title: String, targetSubject: String) {
    val active = currentUser.firstOrNull()
    if (active?.role != UserRole.ADMIN) return
    val cleanTitle = title.trim()
    val cleanBadge = badge.trim().ifBlank { "عرض خاص" }
    if (cleanTitle.isEmpty()) return
    val newOrder = offerDao.countOffers()
    offerDao.insertOffer(
      ManagedOfferEntity(
        id = "offer_custom_${System.currentTimeMillis()}",
        badge = cleanBadge,
        title = cleanTitle,
        targetSubject = targetSubject.ifBlank { HibaRepository.bookingSubjectOptions.first() },
        sortOrder = newOrder,
      ),
    )
  }

  override suspend fun deleteOffer(offerId: String) {
    val active = currentUser.firstOrNull()
    if (active?.role != UserRole.ADMIN) return
    offerDao.deleteOffer(offerId)
  }

  private fun UserAccountEntity.toSession(): UserSession {
    val parsedRole = UserRole.entries.firstOrNull { it.name == role } ?: UserRole.USER
    return UserSession(
      id = id,
      fullName = fullName,
      phone = phone,
      email = email,
      role = parsedRole,
    )
  }

  private fun BookingRecordEntity.toDomain(): BookingRecord {
    val parsedType = RequestType.entries.firstOrNull { it.name == requestType } ?: RequestType.COURSE_BOOKING
    val parsedStatus = BookingStatus.entries.firstOrNull { it.name == status } ?: BookingStatus.PENDING
    return BookingRecord(
      id = id,
      clientName = clientName,
      clientPhone = clientPhone,
      requestType = parsedType,
      subject = subject,
      message = message,
      status = parsedStatus,
      userId = userId,
      createdAt = createdAt,
    )
  }
}

class InMemoryHibaDataStore : HibaDataStore {
  private val usersState =
    MutableStateFlow(
      listOf(
        UserAccountEntity(
          id = 1L,
          fullName = HibaRepository.expertProfile.fullName,
          phone = PasswordHasher.ADMIN_SEED_PHONE,
          email = HibaRepository.expertProfile.email,
          passwordSalt = PasswordHasher.ADMIN_SEED_SALT_HEX,
          passwordHash = PasswordHasher.ADMIN_SEED_HASH_HEX,
          role = UserRole.ADMIN.name,
        ),
      ),
    )
  private val currentUserIdState = MutableStateFlow<Long?>(null)
  private val bookingsState = MutableStateFlow<List<BookingRecord>>(emptyList())
  private val offersState = MutableStateFlow(HibaRepository.animatedOffers)
  private var nextUserId = 2L
  private var nextBookingId = 1L

  @OptIn(ExperimentalCoroutinesApi::class)
  override val currentUser: Flow<UserSession?> =
    currentUserIdState.flatMapLatest { id ->
      usersState.map { users ->
        users.firstOrNull { it.id == id }?.let {
          val role = UserRole.entries.firstOrNull { r -> r.name == it.role } ?: UserRole.USER
          UserSession(it.id, it.fullName, it.phone, it.email, role)
        }
      }
    }

  override val allUsers: Flow<List<UserSession>> =
    usersState.map { list ->
      list.map {
        val role = UserRole.entries.firstOrNull { r -> r.name == it.role } ?: UserRole.USER
        UserSession(it.id, it.fullName, it.phone, it.email, role)
      }
    }

  override val allBookings: Flow<List<BookingRecord>> = bookingsState

  override val offers: Flow<List<OfferTickerItem>> = offersState

  override suspend fun ensureSeeded() = Unit

  override suspend fun registerUser(
    fullName: String,
    phone: String,
    email: String,
    password: String,
  ): AuthResult {
    val cleanName = fullName.trim()
    val normalizedPhone = PasswordHasher.normalizePhone(phone)
    val cleanEmail = email.trim()
    val cleanPassword = password.trim()

    if (cleanName.length < 2) {
      return AuthResult.Error("يرجى إدخال الاسم الكامل بشكل صحيح.")
    }
    if (normalizedPhone.length < 9) {
      return AuthResult.Error("يرجى إدخال رقم هاتف صحيح مكون من 9 أرقام على الأقل.")
    }
    if (cleanPassword.length < 6) {
      return AuthResult.Error("يجب أن تتكون كلمة السر من 6 أحرف أو أرقام على الأقل.")
    }
    if (usersState.value.any { it.phone == normalizedPhone }) {
      return AuthResult.Error("رقم الهاتف مسجل مسبقًا، يمكنكِ تسجيل الدخول مباشرة.")
    }

    val salt = PasswordHasher.generateSalt()
    val hash = PasswordHasher.hashPassword(cleanPassword, salt)
    val newId = nextUserId++
    val entity =
      UserAccountEntity(
        id = newId,
        fullName = cleanName,
        phone = normalizedPhone,
        email = cleanEmail,
        passwordSalt = salt,
        passwordHash = hash,
        role = UserRole.USER.name,
      )
    usersState.update { listOf(entity) + it }
    currentUserIdState.value = newId
    return AuthResult.Success(UserSession(newId, cleanName, normalizedPhone, cleanEmail, UserRole.USER))
  }

  override suspend fun loginUser(
    phone: String,
    password: String,
    adminOnly: Boolean,
  ): AuthResult {
    val normalizedPhone = PasswordHasher.normalizePhone(phone)
    if (normalizedPhone.length < 9) {
      return AuthResult.Error("يرجى إدخال رقم الهاتف الصحيح.")
    }
    val cleanPassword = password.trim()
    if (cleanPassword.isBlank()) {
      return AuthResult.Error("يرجى إدخال كلمة السر.")
    }

    val entity =
      usersState.value.firstOrNull { it.phone == normalizedPhone }
        ?: return AuthResult.Error("بيانات الدخول غير صحيحة أو الحساب غير مسجل.")

    if (!PasswordHasher.verifyPassword(cleanPassword, entity.passwordSalt, entity.passwordHash)) {
      return AuthResult.Error("رقم الهاتف أو كلمة السر غير صحيحة.")
    }

    val role = UserRole.entries.firstOrNull { it.name == entity.role } ?: UserRole.USER
    if (adminOnly && role != UserRole.ADMIN) {
      return AuthResult.Error("هذا الحساب ليس بصلاحية أدمن.")
    }

    currentUserIdState.value = entity.id
    return AuthResult.Success(UserSession(entity.id, entity.fullName, entity.phone, entity.email, role))
  }

  override suspend fun logout() {
    currentUserIdState.value = null
  }

  override suspend fun updateAdminPassword(newPassword: String): Result<Unit> {
    val activeId = currentUserIdState.value
    val active = usersState.value.firstOrNull { it.id == activeId }
    if (active?.role != UserRole.ADMIN.name) {
      return Result.failure(IllegalStateException("صلاحية الأدمن مطلوبة."))
    }
    if (newPassword.length < 6) {
      return Result.failure(IllegalArgumentException("يجب أن تكون كلمة السر 6 أحرف على الأقل."))
    }
    val salt = PasswordHasher.generateSalt()
    val hash = PasswordHasher.hashPassword(newPassword, salt)
    usersState.update { list ->
      list.map {
        if (it.id == active.id) it.copy(passwordSalt = salt, passwordHash = hash) else it
      }
    }
    return Result.success(Unit)
  }

  override suspend fun saveBooking(
    clientName: String,
    clientPhone: String,
    requestType: RequestType,
    subject: String,
    message: String,
    userId: Long?,
  ) {
    val record =
      BookingRecord(
        id = nextBookingId++,
        clientName = clientName.trim(),
        clientPhone = PasswordHasher.normalizePhone(clientPhone).ifBlank { clientPhone.trim() },
        requestType = requestType,
        subject = subject.trim(),
        message = message.trim(),
        status = BookingStatus.PENDING,
        userId = userId,
        createdAt = System.currentTimeMillis(),
      )
    bookingsState.update { listOf(record) + it }
  }

  override suspend fun updateBookingStatus(bookingId: Long, status: BookingStatus) {
    val active = usersState.value.firstOrNull { it.id == currentUserIdState.value }
    if (active?.role != UserRole.ADMIN.name) return
    bookingsState.update { list ->
      list.map { if (it.id == bookingId) it.copy(status = status) else it }
    }
  }

  override suspend fun deleteBooking(bookingId: Long) {
    val active = usersState.value.firstOrNull { it.id == currentUserIdState.value }
    if (active?.role != UserRole.ADMIN.name) return
    bookingsState.update { list -> list.filterNot { it.id == bookingId } }
  }

  override suspend fun addCustomOffer(badge: String, title: String, targetSubject: String) {
    val active = usersState.value.firstOrNull { it.id == currentUserIdState.value }
    if (active?.role != UserRole.ADMIN.name) return
    val cleanTitle = title.trim()
    val cleanBadge = badge.trim().ifBlank { "عرض خاص" }
    if (cleanTitle.isEmpty()) return
    offersState.update { list ->
      list +
        OfferTickerItem(
          id = "offer_custom_${list.size + 1}",
          badge = cleanBadge,
          title = cleanTitle,
          targetSubject = targetSubject.ifBlank { HibaRepository.bookingSubjectOptions.first() },
        )
    }
  }

  override suspend fun deleteOffer(offerId: String) {
    val active = usersState.value.firstOrNull { it.id == currentUserIdState.value }
    if (active?.role != UserRole.ADMIN.name) return
    offersState.update { list -> list.filterNot { it.id == offerId } }
  }
}
