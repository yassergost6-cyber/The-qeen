package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.BookingStatus
import com.example.model.UserRole
import com.example.ui.theme.FooterEspresso
import com.example.ui.theme.FooterRoseGold
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenBorder
import com.example.ui.theme.SuccessGreenText
import com.example.viewmodel.HibaUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardPanel(
  uiState: HibaUiState,
  onLogout: () -> Unit,
  onUpdateBookingStatus: (Long, BookingStatus) -> Unit,
  onDeleteBooking: (Long) -> Unit,
  onOfferBadgeChange: (String) -> Unit,
  onOfferTitleChange: (String) -> Unit,
  onAddOffer: () -> Unit,
  onDeleteOffer: (String) -> Unit,
  onAdminNewPasswordChange: (String) -> Unit,
  onSaveAdminPassword: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val currentUser = uiState.currentUser ?: return
  var showNewPassword by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth().testTag("admin_dashboard_panel"),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    // 1. Admin Identity Header Card
    Surface(
      color = FooterEspresso,
      shape = RoundedCornerShape(24.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.AdminPanelSettings,
              contentDescription = "لوحة الأدمن",
              tint = FooterRoseGold,
              modifier = Modifier.size(30.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "لوحة تحكم الأدمن",
                style = MaterialTheme.typography.titleLarge,
                color = FooterRoseGold,
              )
              Text(
                text = currentUser.fullName,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
              )
            }
          }

          OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, FooterRoseGold),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("admin_logout_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Logout,
              contentDescription = "خروج",
              tint = FooterRoseGold,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("خروج", color = FooterRoseGold)
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AdminStatChip(
            label = "الحجوزات",
            count = uiState.bookings.size.toString(),
            modifier = Modifier.weight(1f),
          )
          AdminStatChip(
            label = "الحسابات",
            count = uiState.registeredUsers.size.toString(),
            modifier = Modifier.weight(1f),
          )
          AdminStatChip(
            label = "العروض",
            count = uiState.offers.size.toString(),
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    if (!uiState.adminNotice.isNullOrBlank()) {
      Surface(
        color = SuccessGreenBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SuccessGreenBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = uiState.adminNotice,
          style = MaterialTheme.typography.bodyMedium,
          color = SuccessGreenText,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(14.dp),
        )
      }
    }

    // 2. Bookings Management
    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = "إدارة الحجوزات والاستفسارات", style = MaterialTheme.typography.titleLarge)

        if (uiState.bookings.isEmpty()) {
          Text(
            text = "لا توجد حجوزات أو استفسارات مسجلة بعد. أي طلب يُرسل من صفحة «تواصلي معنا» سيظهر هنا فورًا.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          uiState.bookings.forEach { booking ->
            Surface(
              color = MaterialTheme.colorScheme.background,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = booking.clientName,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                      Text(
                        text = booking.clientPhone,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                  Row {
                    IconButton(onClick = { dialExpertPhone(context, booking.clientPhone) }) {
                      Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = "اتصال بالعميلة",
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    }
                    IconButton(onClick = { onDeleteBooking(booking.id) }) {
                      Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "حذف الطلب",
                        tint = MaterialTheme.colorScheme.error,
                      )
                    }
                  }
                }

                Text(
                  text = "${booking.requestType.label}: ${booking.subject.ifBlank { "استفسار عام" }}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                )
                if (booking.message.isNotBlank()) {
                  Text(
                    text = booking.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  BookingStatus.entries.forEach { status ->
                    FilterChip(
                      selected = booking.status == status,
                      onClick = { onUpdateBookingStatus(booking.id, status) },
                      label = { Text(status.label, style = MaterialTheme.typography.labelSmall) },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = MaterialTheme.colorScheme.primary,
                          selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // 3. Animated Ticker Offers Management
    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "إدارة شريط العروض المتحرك", style = MaterialTheme.typography.titleLarge)
        }

        OutlinedTextField(
          value = uiState.adminNewOfferBadge,
          onValueChange = onOfferBadgeChange,
          label = { Text("شارة العرض (مثال: عرض خاص)") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("admin_offer_badge_input"),
        )

        OutlinedTextField(
          value = uiState.adminNewOfferTitle,
          onValueChange = onOfferTitleChange,
          label = { Text("نص العرض في الشريط المتحرك") },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("admin_offer_title_input"),
        )

        Button(
          onClick = onAddOffer,
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("admin_add_offer_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("إضافة عرض للشريط المتحرك")
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        uiState.offers.forEach { offer ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = offer.badge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = offer.title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            if (uiState.offers.size > 1) {
              IconButton(onClick = { onDeleteOffer(offer.id) }) {
                Icon(
                  imageVector = Icons.Filled.Delete,
                  contentDescription = "حذف العرض",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }
    }

    // 4. Registered Users List
    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.Group, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "الحسابات المسجلة", style = MaterialTheme.typography.titleLarge)
        }
        uiState.registeredUsers.forEach { user ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(text = user.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                  text = user.phone,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Surface(
              color =
                if (user.role == UserRole.ADMIN) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(999.dp),
            ) {
              Text(
                text = user.role.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }

    // 5. Update Admin Password
    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "تغيير كلمة سر الأدمن", style = MaterialTheme.typography.titleMedium)
        }
        OutlinedTextField(
          value = uiState.adminNewPassword,
          onValueChange = onAdminNewPasswordChange,
          label = { Text("كلمة السر الجديدة (6 أحرف على الأقل)") },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Password,
              capitalization = KeyboardCapitalization.None,
              autoCorrectEnabled = false,
            ),
          visualTransformation =
            if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showNewPassword = !showNewPassword }) {
              Icon(
                imageVector = if (showNewPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = if (showNewPassword) "إخفاء كلمة السر" else "إظهار كلمة السر",
              )
            }
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("admin_new_password_input"),
        )
        OutlinedButton(
          onClick = onSaveAdminPassword,
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("admin_save_password_button"),
        ) {
          Text("حفظ كلمة السر الجديدة")
        }
      }
    }
  }
}

@Composable
private fun AdminStatChip(label: String, count: String, modifier: Modifier = Modifier) {
  Surface(
    color = Color.White.copy(alpha = 0.1f),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = count,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = FooterRoseGold,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
      )
    }
  }
}
