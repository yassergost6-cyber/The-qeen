package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HibaRepository
import com.example.model.CourseItem
import com.example.model.OfferTickerItem
import com.example.ui.components.AnimatedOffersTickerBar
import com.example.ui.components.ContractedPartnersSection
import com.example.ui.components.CourseCard
import com.example.ui.components.HibaFooter
import com.example.ui.components.RoseGradientHeroBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.SidiBelAbbesMapCard
import com.example.ui.components.dialExpertPhone
import com.example.ui.components.sendExpertEmail
import com.example.ui.theme.GoldStar
import com.example.ui.theme.PlayfairDisplayFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
  offers: List<OfferTickerItem>,
  onNavigateToAbout: () -> Unit,
  onNavigateToContact: () -> Unit,
  onBookCourse: (CourseItem?) -> Unit,
  onBookOffer: (OfferTickerItem) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val profile = HibaRepository.expertProfile
  val courses = HibaRepository.courses
  val partners = HibaRepository.contractedPartners

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(bottom = 0.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Luxury Hero Section
    item {
      RoseGradientHeroBanner {
        Column(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          // Animated Moving Offers Bar
          AnimatedOffersTickerBar(
            offers = offers,
            onOfferClick = onBookOffer,
          )

          // Brand Wordmark & Slogan Header
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = profile.brandName,
              fontFamily = PlayfairDisplayFontFamily,
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = profile.tagline,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          // Hero Banner Card with generated visual asset
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
          ) {
            Column {
              Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                Image(
                  painter = painterResource(id = R.drawable.img_hero_beauty),
                  contentDescription = "منصة Hiba cristal للتجميل والتكوين",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier =
                    Modifier.fillMaxSize()
                      .background(
                        Brush.verticalGradient(
                          colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                        ),
                      ),
                )
                Surface(
                  color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                  shape = RoundedCornerShape(999.dp),
                  modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
                ) {
                  Text(
                    text = "بإشراف ${profile.fullName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }

              Column(modifier = Modifier.padding(20.dp)) {
                Text(
                  text = "اكتشفي جمالك… وطوّري مهاراتكِ في عالم التجميل",
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text =
                    "دورات تكوينية تطبيقية وخدمات تجميل متخصصة تشمل التجميل، رشم الحنة، تركيب الرموش، باك الحواجب، وتركيب الأظافر وأظافر الصلاة.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Button(
                    onClick = { onBookCourse(null) },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("hero_book_button"),
                    shape = RoundedCornerShape(999.dp),
                  ) {
                    Text("احجزي دورتك")
                  }
                  OutlinedButton(
                    onClick = onNavigateToAbout,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("hero_about_button"),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                  ) {
                    Text("تعرفي على الخبيرة")
                  }
                }
              }
            }
          }

          // Quick Metrics Strip
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricPill(title = "6 تخصصات", subtitle = "تكوين عملي", modifier = Modifier.weight(1f))
            MetricPill(title = "17000 دج", subtitle = "عرض التجميل", modifier = Modifier.weight(1f))
            MetricPill(title = "مرافقة فردية", subtitle = "للمتدربات", modifier = Modifier.weight(1f))
          }
        }
      }
    }

    // 2. Section: عن المحترفة / تعرفي على الخبيرة
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 28.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          SectionHeader(
            badge = "تعرفي على الخبيرة",
            title = "عن المحترفة",
            subtitle = "خبرة تجمع بين الذوق الرفيع في التجميل وتكوين جيل متمكن من المحترفات",
          )

          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              // Portrait in arch frame
              Image(
                painter = painterResource(id = R.drawable.img_expert_portrait),
                contentDescription = "صورة المحترفة ${profile.fullName}",
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.size(width = 160.dp, height = 195.dp)
                    .clip(RoundedCornerShape(topStart = 85.dp, topEnd = 85.dp, bottomStart = 20.dp, bottomEnd = 20.dp)),
              )

              Spacer(modifier = Modifier.height(14.dp))

              Text(
                text = profile.fullName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = profile.specialty,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
              )

              Spacer(modifier = Modifier.height(12.dp))

              Text(
                text = profile.quote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )

              Spacer(modifier = Modifier.height(16.dp))

              // Contact Chips
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.background,
                  shape = RoundedCornerShape(999.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  onClick = { dialExpertPhone(context, profile.phone) },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Phone,
                      contentDescription = "هاتف",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                      Text(text = profile.phone, style = MaterialTheme.typography.labelLarge)
                    }
                  }
                }

                Surface(
                  color = MaterialTheme.colorScheme.background,
                  shape = RoundedCornerShape(999.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  onClick = {
                    sendExpertEmail(context, profile.email, onCopiedFallback = onShowMessage)
                  },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Email,
                      contentDescription = "بريد",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                      Text(text = profile.email, style = MaterialTheme.typography.labelLarge)
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(18.dp))
              HorizontalDivider(color = MaterialTheme.colorScheme.outline)
              Spacer(modifier = Modifier.height(16.dp))

              // Specializations & Services
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Filled.Spa,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "التخصصات والخدمات",
                    style = MaterialTheme.typography.titleSmall,
                  )
                }
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  profile.specializations.forEach { spec ->
                    Surface(
                      color = MaterialTheme.colorScheme.background,
                      shape = RoundedCornerShape(999.dp),
                      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                      Text(
                        text = spec,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              // Courses Offered
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "الدورات التي تقدمها",
                    style = MaterialTheme.typography.titleSmall,
                  )
                }
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  courses.forEach { course ->
                    Surface(
                      color = MaterialTheme.colorScheme.secondaryContainer,
                      shape = RoundedCornerShape(999.dp),
                    ) {
                      Text(
                        text = "${course.title} (${course.duration})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              // Trainee Review Highlight
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) {
                      Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = GoldStar,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "«${HibaRepository.reviews.first().quote}»",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "— ${HibaRepository.reviews.first().author}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }

              Spacer(modifier = Modifier.height(18.dp))

              // Action Buttons: تواصلي معي + احجزي دورتك
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = { onBookCourse(null) },
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("expert_book_button"),
                  shape = RoundedCornerShape(999.dp),
                ) {
                  Text("احجزي دورتك")
                }
                OutlinedButton(
                  onClick = onNavigateToContact,
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("expert_contact_button"),
                  shape = RoundedCornerShape(999.dp),
                  border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                ) {
                  Text("تواصلي معي")
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              TextButton(
                onClick = onNavigateToAbout,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("expert_full_profile_button"),
              ) {
                Text(
                  text = "استكشفي الملف الكامل للمحترفة",
                  style = MaterialTheme.typography.labelLarge,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }

    // 3. Section: الدورات المتاحة والأسعار
    item {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 12.dp),
      ) {
        SectionHeader(
          badge = "البرنامج التكويني والأسعار",
          title = "الدورات المتاحة",
          subtitle = "اختاري الدورة التي تناسبكِ وابدئي التطبيق العملي بإشراف مباشر",
        )
      }
    }

    items(courses, key = { it.id }) { course ->
      Box(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
      ) {
        CourseCard(
          course = course,
          onBookClick = { onBookCourse(it) },
        )
      }
    }

    // 4. Section: الشركات المتعاقد معها (Nibal، حسناوي، Infinity)
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
      ) {
        Column(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 26.dp),
        ) {
          ContractedPartnersSection(partners = partners)
        }
      }
    }

    // 5. Section: خريطة مدينة سيدي بلعباس
    item {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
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
private fun MetricPill(title: String, subtitle: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}
