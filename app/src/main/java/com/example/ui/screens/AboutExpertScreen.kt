package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HibaRepository
import com.example.model.CourseItem
import com.example.model.PortfolioCategory
import com.example.model.PortfolioItem
import com.example.model.ServiceItem
import com.example.ui.components.ContractedPartnersSection
import com.example.ui.components.CourseCard
import com.example.ui.components.HibaFooter
import com.example.ui.components.PortfolioDetailDialog
import com.example.ui.components.ReviewCard
import com.example.ui.components.RoseGradientHeroBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.dialExpertPhone
import com.example.ui.components.sendExpertEmail
import com.example.viewmodel.HibaUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutExpertScreen(
  uiState: HibaUiState,
  onSelectCategory: (PortfolioCategory) -> Unit,
  onOpenPortfolioItem: (PortfolioItem) -> Unit,
  onDismissPortfolioItem: () -> Unit,
  onBookCourse: (CourseItem?) -> Unit,
  onInquireService: (String) -> Unit,
  onNavigateToContact: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val profile = HibaRepository.expertProfile

  uiState.selectedPortfolioItem?.let { item ->
    PortfolioDetailDialog(
      item = item,
      onDismiss = onDismissPortfolioItem,
      onInquireClick = {
        onDismissPortfolioItem()
        onInquireService(it.title)
      },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(bottom = 0.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Editorial Hero Banner
    item {
      RoseGradientHeroBanner {
        Card(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 20.dp),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
          Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_expert_portrait),
              contentDescription = "صورة المحترفة ${profile.shortName}",
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(width = 175.dp, height = 210.dp)
                  .clip(RoundedCornerShape(topStart = 90.dp, topEnd = 90.dp, bottomStart = 22.dp, bottomEnd = 22.dp)),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(999.dp),
            ) {
              Text(
                text = "الهوية التعريفية لمنصة ${profile.brandName}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = profile.shortName,
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Text(
              text = profile.specialty,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              color = MaterialTheme.colorScheme.background,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Text(
                text = "«${profile.quote}»",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(16.dp),
                textAlign = TextAlign.Center,
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = { onBookCourse(null) },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("about_book_button"),
                shape = RoundedCornerShape(999.dp),
              ) {
                Text("احجزي دورتك")
              }
              OutlinedButton(
                onClick = onNavigateToContact,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("about_contact_button"),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
              ) {
                Text("تواصلي معي")
              }
            }
          }
        }
      }
    }

    // 2. الخبرات والتخصصات
    item {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        SectionHeader(badge = "المسار والمهارات", title = "الخبرات والتخصصات")

        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = "الخبرات", style = MaterialTheme.typography.titleLarge)
            }
            profile.experiences.forEach { exp ->
              Row(verticalAlignment = Alignment.Top) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.padding(top = 3.dp).size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = exp,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = "التخصصات", style = MaterialTheme.typography.titleLarge)
            }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              profile.specializations.forEach { spec ->
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  shape = RoundedCornerShape(999.dp),
                ) {
                  Text(
                    text = spec,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // 3. الدورات
    item {
      Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp),
        ) {
          SectionHeader(
            badge = "التكوين الاحترافي",
            title = "الدورات",
            subtitle = "تفاصيل الدورات المتاحة مع المدد الزمنية والأسعار",
          )
        }
      }
    }

    items(HibaRepository.courses, key = { "about_${it.id}" }) { course ->
      Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Box(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
          CourseCard(course = course, onBookClick = { onBookCourse(it) })
        }
      }
    }

    // 4. الخدمات
    item {
      Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "الخدمات التجميلية",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          HibaRepository.services.forEach { service ->
            ServiceCard(service = service, onInquireClick = { onInquireService(service.title) })
          }
        }
      }
    }

    // 5. معرض الأعمال
    item {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        SectionHeader(
          badge = "إبداعات ${profile.brandName}",
          title = "معرض الأعمال",
          subtitle = "انقري على أي عمل لاستعراض التفاصيل",
        )

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
          items(PortfolioCategory.entries) { category ->
            val selected = uiState.selectedPortfolioCategory == category
            FilterChip(
              selected = selected,
              onClick = { onSelectCategory(category) },
              label = { Text(category.label) },
              shape = RoundedCornerShape(999.dp),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          uiState.filteredPortfolio.forEach { item ->
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth().clickable { onOpenPortfolioItem(item) },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Image(
                  painter = painterResource(id = item.imageRes),
                  contentDescription = item.title,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(92.dp).clip(RoundedCornerShape(14.dp)),
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.categoryLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                  )
                }
              }
            }
          }
        }
      }
    }

    // 6. آراء المتدربات
    item {
      Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 24.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          SectionHeader(badge = "شهادات وتقييمات", title = "آراء المتدربات")
          HibaRepository.reviews.forEach { review ->
            ReviewCard(review = review)
          }
        }
      }
    }

    // 6.5. الشركات المتعاقد معها
    item {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
      ) {
        ContractedPartnersSection(partners = HibaRepository.contractedPartners)
      }
    }

    // 7. معلومات التواصل داخل صفحة المحترفة
    item {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
      ) {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SectionHeader(
              badge = "معلومات التواصل",
              title = "تواصلي مع ${profile.fullName}",
              subtitle = "لحجز دورة تكوينية أو الاستفسار عن الخدمات التجميلية",
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = { dialExpertPhone(context, profile.phone) },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                shape = RoundedCornerShape(999.dp),
              ) {
                Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  Text(profile.phone)
                }
              }
              OutlinedButton(
                onClick = {
                  sendExpertEmail(context, profile.email, onCopiedFallback = onShowMessage)
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                shape = RoundedCornerShape(999.dp),
              ) {
                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  Text(profile.email)
                }
              }
            }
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
private fun ServiceCard(service: ServiceItem, onInquireClick: () -> Unit) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Text(text = service.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = service.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = service.tag,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        TextButton(
          onClick = onInquireClick,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text("استفسري الآن")
        }
      }
    }
  }
}
