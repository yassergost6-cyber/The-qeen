package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.OfferTickerItem
import com.example.ui.theme.FooterRoseGold
import com.example.ui.theme.TickerBadgeGold
import com.example.ui.theme.TickerStripDark
import kotlinx.coroutines.delay

@Composable
fun AnimatedOffersTickerBar(
  offers: List<OfferTickerItem>,
  onOfferClick: (OfferTickerItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (offers.isEmpty()) return

  var activeIndex by remember(offers.size) { mutableIntStateOf(0) }
  LaunchedEffect(offers) {
    while (true) {
      delay(3600L)
      activeIndex = (activeIndex + 1) % offers.size
    }
  }

  val pulseTransition = rememberInfiniteTransition(label = "offer_pulse")
  val dotAlpha by
    pulseTransition.animateFloat(
      initialValue = 0.35f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  val activeOffer = offers[activeIndex.coerceIn(0, offers.lastIndex)]
  val marqueeLine =
    remember(offers) {
      offers.joinToString(separator = "   ✦   ") { "${it.badge}: ${it.title}" }
    }

  Column(
    modifier = modifier.fillMaxWidth().testTag("animated_offers_bar"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // 1. Continuous animated marquee ticker strip
    Surface(
      color = TickerStripDark,
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, FooterRoseGold.copy(alpha = 0.35f)),
      shadowElevation = 3.dp,
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .clickable { onOfferClick(activeOffer) },
    ) {
      Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = TickerBadgeGold,
            shape = RoundedCornerShape(999.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(7.dp)
                    .alpha(dotAlpha)
                    .clip(CircleShape)
                    .background(TickerStripDark),
              )
              Icon(
                imageVector = Icons.Filled.LocalOffer,
                contentDescription = "أهم العروض",
                tint = TickerStripDark,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "أهم العروض",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TickerStripDark,
              )
            }
          }

          Text(
            text = marqueeLine,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1,
            modifier =
              Modifier.weight(1f)
                .basicMarquee(
                  iterations = Int.MAX_VALUE,
                  velocity = 46.dp,
                ),
          )
        }

        // Auto-rotating highlighted offer preview line
        AnimatedContent(
          targetState = activeOffer,
          transitionSpec = {
            fadeIn(tween(350)) togetherWith fadeOut(tween(250))
          },
          label = "featured_offer_cycle",
          modifier = Modifier.padding(top = 6.dp),
        ) { offer ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "• ${offer.title}",
              style = MaterialTheme.typography.bodySmall,
              color = FooterRoseGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "احجزي الآن",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = TickerBadgeGold,
            )
          }
        }
      }
    }

    // 2. Quick clickable offer pills for immediate selection
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
      items(offers, key = { it.id }) { offer ->
        val isHighlighted = offer.id == activeOffer.id
        Surface(
          onClick = { onOfferClick(offer) },
          color =
            if (isHighlighted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(999.dp),
          border =
            BorderStroke(
              width = 1.dp,
              color =
                if (isHighlighted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
            ),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("offer_chip_${offer.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = offer.badge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color =
                if (isHighlighted) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.primary,
            )
            Text(
              text = offer.targetSubject.substringBefore(" —"),
              style = MaterialTheme.typography.labelMedium,
              color =
                if (isHighlighted) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}
