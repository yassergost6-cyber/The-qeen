package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.HibaRepository
import com.example.model.CourseItem
import com.example.model.PortfolioItem
import com.example.model.TraineeReview
import com.example.ui.theme.FooterEspresso
import com.example.ui.theme.FooterMuted
import com.example.ui.theme.FooterRoseGold
import com.example.ui.theme.GoldStar
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoseDarkAccent
import com.example.ui.theme.RoseGoldPrimary

fun dialExpertPhone(context: Context, phone: String) {
  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
  runCatching { context.startActivity(intent) }
}

fun sendExpertEmail(
  context: Context,
  email: String,
  subject: String = "استفسار - Hiba cristal",
  body: String = "",
  onCopiedFallback: (String) -> Unit,
) {
  val mailUri =
    Uri.parse("mailto:$email?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")
  val intent = Intent(Intent.ACTION_SENDTO, mailUri)
  val started = runCatching { context.startActivity(intent) }.isSuccess
  if (!started) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("email", email))
    onCopiedFallback("تم نسخ البريد الإلكتروني: $email")
  }
}

@Composable
fun SectionHeader(
  badge: String,
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.secondaryContainer,
      shape = RoundedCornerShape(999.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Text(
        text = badge,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
      )
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    if (!subtitle.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun CourseCard(
  course: CourseItem,
  onBookClick: (CourseItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor =
    if (course.isFeaturedOffer) RoseGoldPrimary else MaterialTheme.colorScheme.outline
  val borderWidth = if (course.isFeaturedOffer) 2.dp else 1.dp

  Card(
    modifier = modifier.fillMaxWidth().testTag("course_card_${course.id}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(borderWidth, borderColor),
    elevation = CardDefaults.cardElevation(defaultElevation = if (course.isFeaturedOffer) 5.dp else 2.dp),
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(999.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = "مدة الدورة",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "المدة: ${course.duration}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        if (!course.badgeLabel.isNullOrBlank()) {
          Surface(
            color =
              if (course.isFeaturedOffer) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = course.badgeLabel,
              style = MaterialTheme.typography.labelSmall,
              color =
                if (course.isFeaturedOffer) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = course.title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = course.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(14.dp))

      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(14.dp),
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = course.priceText,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.primary,
            )
            if (!course.originalPriceText.isNullOrBlank()) {
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = course.originalPriceText,
                style = MaterialTheme.typography.bodyMedium.copy(
                  textDecoration = TextDecoration.LineThrough,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = course.priceNote,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Button(
        onClick = { onBookClick(course) },
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("book_course_${course.id}"),
        shape = RoundedCornerShape(999.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
      ) {
        Text(text = "احجزي دورتكِ الآن", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
fun ReviewCard(review: TraineeReview, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(review.rating) {
          Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = GoldStar,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "«${review.quote}»",
        style = MaterialTheme.typography.bodyMedium,
        fontStyle = FontStyle.Italic,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = review.author,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
fun PortfolioDetailDialog(
  item: PortfolioItem,
  onDismiss: () -> Unit,
  onInquireClick: (PortfolioItem) -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Box {
          Image(
            painter = painterResource(id = item.imageRes),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(210.dp),
          )
          IconButton(
            onClick = onDismiss,
            modifier =
              Modifier.align(Alignment.TopEnd)
                .padding(10.dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f)),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "إغلاق",
              tint = Color.White,
            )
          }
        }
        Column(modifier = Modifier.padding(20.dp)) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = item.categoryLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = item.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = item.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = { onInquireClick(item) },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(999.dp),
          ) {
            Text("الاستفسار عن هذه الخدمة")
          }
        }
      }
    }
  }
}

@Composable
fun HibaFooter(
  onPhoneClick: () -> Unit,
  onEmailClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val profile = HibaRepository.expertProfile
  Surface(
    modifier = modifier.fillMaxWidth().testTag("hiba_footer"),
    color = FooterEspresso,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column {
        Text(
          text = profile.brandName,
          fontFamily = PlayfairDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.headlineMedium,
          color = FooterRoseGold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = profile.tagline,
          style = MaterialTheme.typography.bodyMedium,
          fontStyle = FontStyle.Italic,
          color = FooterMuted,
        )
      }

      HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "محترفة التجميل والتكوين:",
          style = MaterialTheme.typography.labelLarge,
          color = FooterRoseGold,
        )
        Text(
          text = profile.fullName,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          color = Color.White,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "للتواصل:",
          style = MaterialTheme.typography.labelLarge,
          color = FooterRoseGold,
        )
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onPhoneClick)
              .padding(vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Phone,
            contentDescription = "هاتف المحترفة",
            tint = FooterRoseGold,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = profile.phone,
              style = MaterialTheme.typography.bodyLarge,
              color = Color.White,
            )
          }
        }
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onEmailClick)
              .padding(vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Email,
            contentDescription = "البريد الإلكتروني للمحترفة",
            tint = FooterRoseGold,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = profile.email,
              style = MaterialTheme.typography.bodyLarge,
              color = Color.White,
            )
          }
        }
      }

      HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "شركاء التعاقد الرسمي:",
          style = MaterialTheme.typography.labelLarge,
          color = FooterRoseGold,
        )
        Text(
          text = "شركة Nibal  •  شركة حسناوي  •  شركة Infinity",
          style = MaterialTheme.typography.bodySmall,
          color = Color.White,
        )
        Text(
          text = "سيدي بلعباس — الجزائر",
          style = MaterialTheme.typography.bodySmall,
          color = FooterMuted,
        )
      }

      HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

      Text(
        text = "${profile.brandName} — ${profile.fullName}",
        style = MaterialTheme.typography.bodySmall,
        color = FooterMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
fun RoseGradientHeroBanner(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  Box(
    modifier =
      modifier.fillMaxWidth()
        .background(
          Brush.verticalGradient(
            colors =
              listOf(
                RoseDarkAccent.copy(alpha = 0.12f),
                MaterialTheme.colorScheme.background,
              ),
          ),
        ),
  ) {
    content()
  }
}
