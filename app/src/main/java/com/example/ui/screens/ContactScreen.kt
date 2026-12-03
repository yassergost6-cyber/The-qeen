package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.HibaRepository
import com.example.model.RequestType
import com.example.ui.components.HibaFooter
import com.example.ui.components.SectionHeader
import com.example.ui.components.SidiBelAbbesMapCard
import com.example.ui.components.dialExpertPhone
import com.example.ui.components.sendExpertEmail
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenBorder
import com.example.ui.theme.SuccessGreenText
import com.example.viewmodel.HibaUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(
  uiState: HibaUiState,
  onSelectRequestType: (RequestType) -> Unit,
  onClientNameChange: (String) -> Unit,
  onClientPhoneChange: (String) -> Unit,
  onSelectedSubjectChange: (String) -> Unit,
  onMessageChange: (String) -> Unit,
  onSubmitForm: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val profile = HibaRepository.expertProfile
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()
  var subjectMenuExpanded by remember { mutableStateOf(false) }

  LazyColumn(
    state = listState,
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
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        SectionHeader(
          badge = "${profile.brandName} للتواصل والحجوزات",
          title = "تواصلي معنا",
          subtitle = "يسعدنا استقبال استفساراتكِ وحجوزات الدورات والخدمات التجميلية مع ${profile.fullName}",
        )

        // Direct Contact Card & 4 Required Action Buttons
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
          Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "بيانات التواصل المباشر", style = MaterialTheme.typography.titleLarge)

            // Phone Box
            ContactMethodRow(
              icon = { Icon(Icons.Filled.Phone, contentDescription = "الهاتف", tint = MaterialTheme.colorScheme.primary) },
              label = "الهاتف",
              value = profile.phone,
            )

            // Email Box
            ContactMethodRow(
              icon = { Icon(Icons.Filled.Email, contentDescription = "البريد الإلكتروني", tint = MaterialTheme.colorScheme.primary) },
              label = "البريد الإلكتروني",
              value = profile.email,
            )

            Spacer(modifier = Modifier.height(2.dp))

            // 4 Clear Action Buttons
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = { dialExpertPhone(context, profile.phone) },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("contact_call_button"),
                shape = RoundedCornerShape(999.dp),
              ) {
                Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("اتصال هاتفي")
              }

              OutlinedButton(
                onClick = {
                  sendExpertEmail(context, profile.email, onCopiedFallback = onShowMessage)
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("contact_email_button"),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
              ) {
                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("إرسال بريد إلكتروني")
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = {
                  onSelectRequestType(RequestType.COURSE_BOOKING)
                  coroutineScope.launch { listState.animateScrollToItem(1) }
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("contact_book_course_button"),
                shape = RoundedCornerShape(999.dp),
              ) {
                Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("حجز دورة")
              }

              OutlinedButton(
                onClick = {
                  onSelectRequestType(RequestType.SERVICE_INQUIRY)
                  coroutineScope.launch { listState.animateScrollToItem(1) }
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("contact_service_inquiry_button"),
                shape = RoundedCornerShape(999.dp),
              ) {
                Icon(Icons.Filled.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("الاستفسار عن خدمة")
              }
            }
          }
        }
      }
    }

    // Booking / Inquiry Form
    item {
      Card(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Text(text = "نموذج الحجز والاستفسار", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "حددي الدورة أو الخدمة المطلوبة وسنتواصل معكِ في أقرب وقت",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          // Request Type Chips
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RequestType.entries.forEach { type ->
              val selected = uiState.requestType == type
              FilterChip(
                selected = selected,
                onClick = { onSelectRequestType(type) },
                label = { Text(type.label) },
                shape = RoundedCornerShape(999.dp),
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  ),
              )
            }
          }

          OutlinedTextField(
            value = uiState.clientName,
            onValueChange = onClientNameChange,
            label = { Text("الاسم الكامل") },
            placeholder = { Text("أدخلي اسمكِ") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("booking_name_input"),
          )

          OutlinedTextField(
            value = uiState.clientPhone,
            onValueChange = onClientPhoneChange,
            label = { Text("رقم الهاتف") },
            placeholder = { Text("05XXXXXXXX") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("booking_phone_input"),
          )

          ExposedDropdownMenuBox(
            expanded = subjectMenuExpanded,
            onExpandedChange = { subjectMenuExpanded = !subjectMenuExpanded },
          ) {
            OutlinedTextField(
              value = uiState.selectedSubject,
              onValueChange = {},
              readOnly = true,
              label = { Text("الدورة أو الخدمة المطلوبة") },
              placeholder = { Text("اختاري من القائمة") },
              trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectMenuExpanded)
              },
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                  .fillMaxWidth()
                  .testTag("booking_subject_dropdown"),
            )

            ExposedDropdownMenu(
              expanded = subjectMenuExpanded,
              onDismissRequest = { subjectMenuExpanded = false },
            ) {
              HibaRepository.bookingSubjectOptions.forEach { option ->
                DropdownMenuItem(
                  text = { Text(option, style = MaterialTheme.typography.bodyMedium) },
                  onClick = {
                    onSelectedSubjectChange(option)
                    subjectMenuExpanded = false
                  },
                )
              }
            }
          }

          OutlinedTextField(
            value = uiState.message,
            onValueChange = onMessageChange,
            label = { Text("رسالتكِ") },
            placeholder = { Text("اكتبي تفاصيل استفساركِ أو الموعد المناسب لكِ...") },
            minLines = 3,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("booking_message_input"),
          )

          if (!uiState.formError.isNullOrBlank()) {
            Text(
              text = uiState.formError,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
              fontWeight = FontWeight.SemiBold,
            )
          }

          Button(
            onClick = onSubmitForm,
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("submit_booking_button"),
            shape = RoundedCornerShape(999.dp),
          ) {
            Text("إرسال الطلب", style = MaterialTheme.typography.labelLarge)
          }

          if (!uiState.confirmationText.isNullOrBlank()) {
            Surface(
              color = SuccessGreenBg,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, SuccessGreenBorder),
              modifier = Modifier.fillMaxWidth().testTag("booking_confirmation_banner"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = SuccessGreenText,
                  modifier = Modifier.padding(top = 2.dp).size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = uiState.confirmationText,
                  style = MaterialTheme.typography.bodyMedium,
                  color = SuccessGreenText,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }
    }

    // Sidi Bel Abbès Interactive City Map
    item {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
      ) {
        SidiBelAbbesMapCard(onShowMessage = onShowMessage)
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
private fun ContactMethodRow(
  icon: @Composable () -> Unit,
  label: String,
  value: String,
) {
  Surface(
    color = MaterialTheme.colorScheme.background,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = CircleShape,
        modifier = Modifier.size(44.dp),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          icon()
        }
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}
