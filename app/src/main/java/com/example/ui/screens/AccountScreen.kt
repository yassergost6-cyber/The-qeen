package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.HibaRepository
import com.example.model.AuthTabMode
import com.example.model.BookingStatus
import com.example.ui.components.AdminDashboardPanel
import com.example.ui.components.HibaFooter
import com.example.ui.components.SectionHeader
import com.example.ui.components.dialExpertPhone
import com.example.ui.components.sendExpertEmail
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenBorder
import com.example.ui.theme.SuccessGreenText
import com.example.viewmodel.HibaUiState

@Composable
fun AccountScreen(
  uiState: HibaUiState,
  onSelectAuthTab: (AuthTabMode) -> Unit,
  onAuthFullNameChange: (String) -> Unit,
  onAuthPhoneChange: (String) -> Unit,
  onAuthEmailChange: (String) -> Unit,
  onAuthPasswordChange: (String) -> Unit,
  onAuthConfirmPasswordChange: (String) -> Unit,
  onSubmitRegister: () -> Unit,
  onSubmitLogin: (adminOnly: Boolean) -> Unit,
  onLogout: () -> Unit,
  onNavigateToBooking: () -> Unit,
  onUpdateBookingStatus: (Long, BookingStatus) -> Unit,
  onDeleteBooking: (Long) -> Unit,
  onOfferBadgeChange: (String) -> Unit,
  onOfferTitleChange: (String) -> Unit,
  onAddOffer: () -> Unit,
  onDeleteOffer: (String) -> Unit,
  onAdminNewPasswordChange: (String) -> Unit,
  onSaveAdminPassword: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val profile = HibaRepository.expertProfile

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(bottom = 0.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        val currentUser = uiState.currentUser
        when {
          currentUser == null -> {
            AuthEntrySection(
              uiState = uiState,
              onSelectAuthTab = onSelectAuthTab,
              onAuthFullNameChange = onAuthFullNameChange,
              onAuthPhoneChange = onAuthPhoneChange,
              onAuthEmailChange = onAuthEmailChange,
              onAuthPasswordChange = onAuthPasswordChange,
              onAuthConfirmPasswordChange = onAuthConfirmPasswordChange,
              onSubmitRegister = onSubmitRegister,
              onSubmitLogin = onSubmitLogin,
            )
          }

          uiState.isAdmin -> {
            AdminDashboardPanel(
              uiState = uiState,
              onLogout = onLogout,
              onUpdateBookingStatus = onUpdateBookingStatus,
              onDeleteBooking = onDeleteBooking,
              onOfferBadgeChange = onOfferBadgeChange,
              onOfferTitleChange = onOfferTitleChange,
              onAddOffer = onAddOffer,
              onDeleteOffer = onDeleteOffer,
              onAdminNewPasswordChange = onAdminNewPasswordChange,
              onSaveAdminPassword = onSaveAdminPassword,
            )
          }

          else -> {
            MemberAccountDashboard(
              uiState = uiState,
              onLogout = onLogout,
              onNavigateToBooking = onNavigateToBooking,
            )
          }
        }
      }
    }

    item {
      HibaFooter(
        onPhoneClick = { dialExpertPhone(context, profile.phone) },
        onEmailClick = {
          sendExpertEmail(context, profile.email, onCopiedFallback = onShowMessage)
        },
      )
    }
  }
}

@Composable
private fun AuthEntrySection(
  uiState: HibaUiState,
  onSelectAuthTab: (AuthTabMode) -> Unit,
  onAuthFullNameChange: (String) -> Unit,
  onAuthPhoneChange: (String) -> Unit,
  onAuthEmailChange: (String) -> Unit,
  onAuthPasswordChange: (String) -> Unit,
  onAuthConfirmPasswordChange: (String) -> Unit,
  onSubmitRegister: () -> Unit,
  onSubmitLogin: (adminOnly: Boolean) -> Unit,
) {
  var showPassword by remember { mutableStateOf(false) }
  var showConfirmPassword by remember { mutableStateOf(false) }

  SectionHeader(
    badge = "بوابة الأعضاء والإدارة",
    title = "حسابي وتسجيل الدخول",
    subtitle = "سجّلي حسابًا لمتابعة دوراتكِ وحجوزاتكِ أو استخدمي خانة دخول الأدمن لإدارة المنصة",
  )

  SingleChoiceSegmentedButtonRow(
    modifier = Modifier.fillMaxWidth().testTag("auth_mode_tabs"),
  ) {
    val modes = AuthTabMode.entries
    modes.forEachIndexed { index, mode ->
      SegmentedButton(
        selected = uiState.authTabMode == mode,
        onClick = { onSelectAuthTab(mode) },
        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
        icon = {},
        colors =
          SegmentedButtonDefaults.colors(
            activeContainerColor = MaterialTheme.colorScheme.primary,
            activeContentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier = Modifier.testTag("auth_tab_${mode.name.lowercase()}"),
      ) {
        Text(
          text = mode.label,
          style = MaterialTheme.typography.labelMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }

  if (!uiState.authSuccessMessage.isNullOrBlank()) {
    Surface(
      color = SuccessGreenBg,
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.dp, SuccessGreenBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = uiState.authSuccessMessage,
        style = MaterialTheme.typography.bodyMedium,
        color = SuccessGreenText,
        modifier = Modifier.padding(14.dp),
      )
    }
  }

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = if (uiState.authTabMode == AuthTabMode.ADMIN) 1.5.dp else 1.dp,
        color =
          if (uiState.authTabMode == AuthTabMode.ADMIN) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      when (uiState.authTabMode) {
        AuthTabMode.LOGIN -> {
          Text(text = "تسجيل الدخول", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "أدخلي رقم هاتفكِ وكلمة السر للوصول إلى حسابكِ.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          PhoneInputField(
            value = uiState.authPhone,
            onValueChange = onAuthPhoneChange,
            testTag = "login_phone_input",
          )

          PasswordInputField(
            value = uiState.authPassword,
            onValueChange = onAuthPasswordChange,
            label = "كلمة السر",
            visible = showPassword,
            onToggleVisible = { showPassword = !showPassword },
            testTag = "login_password_input",
          )

          AuthErrorText(uiState.authError)

          Button(
            onClick = { onSubmitLogin(false) },
            enabled = !uiState.isAuthLoading,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("login_submit_button"),
          ) {
            Text("دخول إلى الحساب")
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "ليس لديكِ حساب بعد؟",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = { onSelectAuthTab(AuthTabMode.REGISTER) }) {
              Text("سجّلي حسابًا جديدًا")
            }
          }
        }

        AuthTabMode.REGISTER -> {
          Text(text = "إنشاء حساب جديد", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "أنشئي حسابكِ لحفظ حجوزات الدورات والاستفسارات ومتابعتها بسهولة.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          OutlinedTextField(
            value = uiState.authFullName,
            onValueChange = onAuthFullNameChange,
            label = { Text("الاسم الكامل") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("register_name_input"),
          )

          PhoneInputField(
            value = uiState.authPhone,
            onValueChange = onAuthPhoneChange,
            testTag = "register_phone_input",
          )

          OutlinedTextField(
            value = uiState.authEmail,
            onValueChange = onAuthEmailChange,
            label = { Text("البريد الإلكتروني (اختياري)") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("register_email_input"),
          )

          PasswordInputField(
            value = uiState.authPassword,
            onValueChange = onAuthPasswordChange,
            label = "كلمة السر (6 أحرف على الأقل)",
            visible = showPassword,
            onToggleVisible = { showPassword = !showPassword },
            testTag = "register_password_input",
          )

          PasswordInputField(
            value = uiState.authConfirmPassword,
            onValueChange = onAuthConfirmPasswordChange,
            label = "تأكيد كلمة السر",
            visible = showConfirmPassword,
            onToggleVisible = { showConfirmPassword = !showConfirmPassword },
            testTag = "register_confirm_password_input",
          )

          AuthErrorText(uiState.authError)

          Button(
            onClick = onSubmitRegister,
            enabled = !uiState.isAuthLoading,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("register_submit_button"),
          ) {
            Text("تسجيل الحساب")
          }
        }

        AuthTabMode.ADMIN -> {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.AdminPanelSettings,
                contentDescription = "خانة دخول الأدمن",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "خانة دخول الأدمن",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "دخول مخصص لإدارة الحجوزات والعروض وحسابات منصة Hiba cristal",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }

          PhoneInputField(
            value = uiState.authPhone,
            onValueChange = onAuthPhoneChange,
            testTag = "admin_phone_input",
          )

          PasswordInputField(
            value = uiState.authPassword,
            onValueChange = onAuthPasswordChange,
            label = "كلمة سر الأدمن",
            visible = showPassword,
            onToggleVisible = { showPassword = !showPassword },
            testTag = "admin_password_input",
          )

          AuthErrorText(uiState.authError)

          Button(
            onClick = { onSubmitLogin(true) },
            enabled = !uiState.isAuthLoading,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("admin_login_button"),
          ) {
            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("دخول الأدمن")
          }
        }
      }
    }
  }
}

@Composable
private fun MemberAccountDashboard(
  uiState: HibaUiState,
  onLogout: () -> Unit,
  onNavigateToBooking: () -> Unit,
) {
  val user = uiState.currentUser ?: return
  val initial = user.fullName.firstOrNull()?.toString() ?: "H"

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = Modifier.fillMaxWidth().testTag("member_account_card"),
  ) {
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = CircleShape,
          modifier = Modifier.size(56.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = initial,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = user.fullName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = user.phone,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          if (user.email.isNotBlank()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = user.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onNavigateToBooking,
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("حجز دورة")
        }
        OutlinedButton(
          onClick = onLogout,
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("member_logout_button"),
        ) {
          Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("تسجيل الخروج")
        }
      }
    }
  }

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(text = "حجوزاتي وطلباتي", style = MaterialTheme.typography.titleLarge)
      if (uiState.myBookings.isEmpty()) {
        Text(
          text = "لم تقومي بإرسال أي طلب حجز أو استفسار بعد.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        uiState.myBookings.forEach { booking ->
          Surface(
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = booking.requestType.label,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  shape = RoundedCornerShape(999.dp),
                ) {
                  Text(
                    text = booking.status.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
              if (booking.subject.isNotBlank()) {
                Text(text = booking.subject, style = MaterialTheme.typography.bodyMedium)
              }
              if (booking.message.isNotBlank()) {
                Text(
                  text = booking.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PhoneInputField(
  value: String,
  onValueChange: (String) -> Unit,
  testTag: String,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text("رقم الهاتف") },
    placeholder = { Text("05XXXXXXXX") },
    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  )
}

@Composable
private fun PasswordInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  visible: Boolean,
  onToggleVisible: () -> Unit,
  testTag: String,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
    trailingIcon = {
      IconButton(onClick = onToggleVisible) {
        Icon(
          imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
          contentDescription = if (visible) "إخفاء كلمة السر" else "إظهار كلمة السر",
        )
      }
    },
    singleLine = true,
    keyboardOptions =
      KeyboardOptions(
        keyboardType = KeyboardType.Password,
        capitalization = KeyboardCapitalization.None,
        autoCorrectEnabled = false,
      ),
    visualTransformation =
      if (visible) VisualTransformation.None else PasswordVisualTransformation(),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  )
}

@Composable
private fun AuthErrorText(error: String?) {
  if (!error.isNullOrBlank()) {
    Text(
      text = error,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.error,
      fontWeight = FontWeight.SemiBold,
    )
  }
}
