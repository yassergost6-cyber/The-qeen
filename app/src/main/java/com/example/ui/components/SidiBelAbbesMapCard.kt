package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.HibaRepository
import com.example.model.CityLandmark
import com.example.ui.theme.MapBlockSurface
import com.example.ui.theme.MapGridLine
import com.example.ui.theme.MapHighwayAccent
import com.example.ui.theme.MapLandBg
import com.example.ui.theme.MapParkBorder
import com.example.ui.theme.MapParkGreen
import com.example.ui.theme.MapRoadCasing
import com.example.ui.theme.MapRoadMain
import com.example.ui.theme.MapRoadSecondary
import com.example.ui.theme.RoseDarkAccent
import com.example.ui.theme.RoseGoldPrimary
import kotlin.math.roundToInt

fun openSidiBelAbbesInMaps(context: Context, onFallback: (String) -> Unit) {
  val info = HibaRepository.sidiBelAbbesInfo
  val label = Uri.encode("${HibaRepository.expertProfile.brandName} - ${info.cityName}")
  val geoUri = Uri.parse("geo:${info.latitude},${info.longitude}?q=${info.latitude},${info.longitude}($label)")
  val intent = Intent(Intent.ACTION_VIEW, geoUri)
  val started = runCatching { context.startActivity(intent) }.isSuccess
  if (!started) {
    onFallback("الموقع: ${info.districtName} (${info.coordinatesText})")
  }
}

@Composable
fun SidiBelAbbesMapCard(
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val info = HibaRepository.sidiBelAbbesInfo
  val landmarks = HibaRepository.sidiBelAbbesLandmarks
  var selectedLandmark by remember { mutableStateOf(landmarks.first()) }
  var isZoomed by remember { mutableStateOf(false) }

  val zoomScale by
    animateFloatAsState(
      targetValue = if (isZoomed) 1.28f else 1f,
      animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
      label = "map_zoom",
    )

  val infiniteTransition = rememberInfiniteTransition(label = "pin_pulse")
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 1f,
      targetValue = 1.65f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1400, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "halo_scale",
    )
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1400, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "halo_alpha",
    )

  Column(
    modifier = modifier.fillMaxWidth().testTag("sidi_bel_abbes_map_section"),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    SectionHeader(
      badge = "موقعنا الجغرافي",
      title = "خريطة مدينة ${info.cityName}",
      subtitle = "اكتشفي موقع منصة Hiba cristal ومعالم مدينة سيدي بلعباس التفاعلية",
    )

    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      modifier = Modifier.fillMaxWidth().testTag("sidi_bel_abbes_map_card"),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // City Header Strip
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = CircleShape,
              modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.LocationOn,
                  contentDescription = "موقع سيدي بلعباس",
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "ولاية ${info.cityName} — ${info.countryName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                  text = info.coordinatesText,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = "الجزائر 22",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }
        }

        // Interactive Canvas City Map of Sidi Bel Abbès
        BoxWithConstraints(
          modifier =
            Modifier.fillMaxWidth()
              .height(275.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(MapLandBg),
        ) {
          val mapWidthPx = constraints.maxWidth.toFloat()
          val mapHeightPx = constraints.maxHeight.toFloat()

          // Zoomable vector map layer
          Box(
            modifier =
              Modifier.fillMaxSize()
                .graphicsLayer(
                  scaleX = zoomScale,
                  scaleY = zoomScale,
                ),
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val w = size.width
              val h = size.height

              // Urban district blocks
              val blockSpecs =
                listOf(
                  Triple(0.08f, 0.14f, Size(w * 0.22f, h * 0.18f)),
                  Triple(0.36f, 0.12f, Size(w * 0.24f, h * 0.17f)),
                  Triple(0.66f, 0.16f, Size(w * 0.24f, h * 0.20f)),
                  Triple(0.10f, 0.40f, Size(w * 0.20f, h * 0.22f)),
                  Triple(0.36f, 0.40f, Size(w * 0.26f, h * 0.20f)),
                  Triple(0.68f, 0.44f, Size(w * 0.22f, h * 0.20f)),
                  Triple(0.42f, 0.68f, Size(w * 0.26f, h * 0.22f)),
                )
              blockSpecs.forEach { (rx, ry, sz) ->
                drawRoundRect(
                  color = MapBlockSurface,
                  topLeft = Offset(w * rx, h * ry),
                  size = sz,
                  cornerRadius = CornerRadius(18f, 18f),
                )
              }

              // Park / Green areas (Wiam & central gardens)
              drawRoundRect(
                color = MapParkGreen,
                topLeft = Offset(w * 0.12f, h * 0.64f),
                size = Size(w * 0.24f, h * 0.24f),
                cornerRadius = CornerRadius(24f, 24f),
              )
              drawRoundRect(
                color = MapParkBorder,
                topLeft = Offset(w * 0.12f, h * 0.64f),
                size = Size(w * 0.24f, h * 0.24f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 2f),
              )

              // Subtle coordinate grid lines
              for (i in 1..4) {
                val xPos = w * (i * 0.2f)
                val yPos = h * (i * 0.2f)
                drawLine(MapGridLine, Offset(xPos, 0f), Offset(xPos, h), strokeWidth = 1.2f)
                drawLine(MapGridLine, Offset(0f, yPos), Offset(w, yPos), strokeWidth = 1.2f)
              }

              // Secondary city streets
              drawLine(MapRoadSecondary, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = 10f)
              drawLine(MapRoadSecondary, Offset(0f, h * 0.62f), Offset(w, h * 0.62f), strokeWidth = 10f)
              drawLine(MapRoadSecondary, Offset(w * 0.34f, 0f), Offset(w * 0.34f, h), strokeWidth = 10f)
              drawLine(MapRoadSecondary, Offset(w * 0.64f, 0f), Offset(w * 0.64f, h), strokeWidth = 10f)

              // Major arterial highway path (Oran Road -> Center -> Tlemcen Road)
              val highwayPath =
                Path().apply {
                  moveTo(w * 0.16f, 0f)
                  quadraticTo(w * 0.40f, h * 0.38f, w * 0.50f, h * 0.48f)
                  quadraticTo(w * 0.64f, h * 0.62f, w * 0.88f, h)
                }
              drawPath(
                path = highwayPath,
                color = MapRoadCasing,
                style = Stroke(width = 22f, cap = StrokeCap.Round),
              )
              drawPath(
                path = highwayPath,
                color = MapRoadMain,
                style = Stroke(width = 16f, cap = StrokeCap.Round),
              )

              // Cross-city axis (Le Rocher <-> Wiam)
              val crossAxis =
                Path().apply {
                  moveTo(0f, h * 0.78f)
                  quadraticTo(w * 0.35f, h * 0.56f, w * 0.50f, h * 0.48f)
                  quadraticTo(w * 0.72f, h * 0.34f, w, h * 0.22f)
                }
              drawPath(
                path = crossAxis,
                color = MapRoadCasing,
                style = Stroke(width = 18f, cap = StrokeCap.Round),
              )
              drawPath(
                path = crossAxis,
                color = MapHighwayAccent,
                style = Stroke(width = 12f, cap = StrokeCap.Round),
              )

              // Central Plaza Roundabout (1er Novembre)
              drawCircle(
                color = MapRoadCasing,
                radius = 22f,
                center = Offset(w * 0.43f, h * 0.35f),
              )
              drawCircle(
                color = MapRoadMain,
                radius = 16f,
                center = Offset(w * 0.43f, h * 0.35f),
              )
              drawCircle(
                color = MapParkGreen,
                radius = 9f,
                center = Offset(w * 0.43f, h * 0.35f),
              )

              // Pulsing Halo on Hiba cristal Studio Center
              val studioCenter = Offset(w * 0.50f, h * 0.48f)
              drawCircle(
                color = RoseGoldPrimary.copy(alpha = pulseAlpha),
                radius = 26f * pulseScale,
                center = studioCenter,
              )
              drawCircle(
                color = RoseGoldPrimary.copy(alpha = 0.20f),
                radius = 24f,
                center = studioCenter,
              )
            }

            // Interactive Landmark Pins positioned proportionally
            landmarks.forEach { landmark ->
              val isSelected = selectedLandmark.id == landmark.id
              val pinX = (landmark.relX * mapWidthPx).roundToInt()
              val pinY = (landmark.relY * mapHeightPx).roundToInt()

              LandmarkPinOverlay(
                landmark = landmark,
                isSelected = isSelected,
                onClick = { selectedLandmark = landmark },
                modifier =
                  Modifier.absoluteOffset {
                    IntOffset(
                      x = pinX - 58,
                      y = pinY - 30,
                    )
                  },
              )
            }
          }

          // Top-start Watermark Badge (City Name)
          Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Explore,
                contentDescription = "بوصلة خريطة سيدي بلعباس",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "خريطة سيدي بلعباس",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          // Map Controls (Zoom & Reset to Hiba cristal pin)
          Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FilledIconButton(
              onClick = { isZoomed = !isZoomed },
              colors =
                IconButtonDefaults.filledIconButtonColors(
                  containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                  contentColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.size(38.dp).testTag("map_zoom_button"),
            ) {
              Icon(
                imageVector = if (isZoomed) Icons.Filled.ZoomOut else Icons.Filled.ZoomIn,
                contentDescription = if (isZoomed) "تصغير الخريطة" else "تكبير الخريطة",
                modifier = Modifier.size(20.dp),
              )
            }

            FilledIconButton(
              onClick = {
                selectedLandmark = landmarks.first()
                isZoomed = false
              },
              colors =
                IconButtonDefaults.filledIconButtonColors(
                  containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                  contentColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.size(38.dp).testTag("map_center_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = "توسيط موقع Hiba cristal",
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        // Selected Landmark Info Strip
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
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = selectedLandmark.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Text(
                text = selectedLandmark.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Button(
          onClick = { openSidiBelAbbesInMaps(context, onFallback = onShowMessage) },
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("open_sidi_bel_abbes_map_button"),
          shape = RoundedCornerShape(999.dp),
        ) {
          Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "افتحي خريطة سيدي بلعباس في تطبيق الخرائط",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun LandmarkPinOverlay(
  landmark: CityLandmark,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor =
    when {
      landmark.isMainStudio -> RoseDarkAccent
      isSelected -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
    }
  val textColor =
    if (landmark.isMainStudio || isSelected) Color.White
    else MaterialTheme.colorScheme.onSurface

  Surface(
    color = bgColor,
    shape = RoundedCornerShape(999.dp),
    border =
      BorderStroke(
        width = if (landmark.isMainStudio || isSelected) 1.5.dp else 1.dp,
        color = if (landmark.isMainStudio) Color.White else MaterialTheme.colorScheme.outline,
      ),
    shadowElevation = if (landmark.isMainStudio || isSelected) 5.dp else 2.dp,
    modifier = modifier.clickable(onClick = onClick).testTag("map_pin_${landmark.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.LocationOn,
        contentDescription = landmark.name,
        tint = if (landmark.isMainStudio || isSelected) Color.White else RoseGoldPrimary,
        modifier = Modifier.size(if (landmark.isMainStudio) 15.dp else 13.dp),
      )
      Text(
        text = if (landmark.isMainStudio) "Hiba cristal" else landmark.name,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = if (landmark.isMainStudio || isSelected) FontWeight.Bold else FontWeight.Medium,
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
