package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryTelemetry
import com.example.model.LumiaSettingsState
import com.example.model.SuperVoocStyle
import com.example.ui.theme.findAccentById
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private data class EnergyParticleSeed(
  val phaseOffset: Float,
  val spreadX: Float,
  val speedScale: Float,
  val radiusDp: Float,
  val alpha: Float,
)

@Composable
fun SuperVoocChargingOverlay(
  battery: BatteryTelemetry,
  settings: LumiaSettingsState,
  onSelectStyle: (SuperVoocStyle) -> Unit,
  onSelectWattage: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  val accentColor = findAccentById(settings.accentId).color
  val primaryGlow =
    when (settings.superVoocStyle) {
      SuperVoocStyle.EMERALD -> Color(0xFF00E676)
      SuperVoocStyle.CYBER_CYAN -> Color(0xFF00E5FF)
      SuperVoocStyle.MATCH_ACCENT -> accentColor
    }
  val secondaryGlow =
    when (settings.superVoocStyle) {
      SuperVoocStyle.EMERALD -> Color(0xFF00E5FF)
      SuperVoocStyle.CYBER_CYAN -> Color(0xFF2979FF)
      SuperVoocStyle.MATCH_ACCENT -> Color(0xFF00E676)
    }

  var entered by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { entered = true }
  val bloomScale by
    animateFloatAsState(
      targetValue = if (entered) 1f else 0.72f,
      animationSpec = tween(420, easing = FastOutSlowInEasing),
      label = "superVoocBloom",
    )

  // Signature SuperVOOC high-precision decimal charge ticker (e.g., 82.47%)
  var hundredths by remember { mutableIntStateOf(14) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(65L)
      hundredths = (hundredths + 1) % 100
    }
  }

  val infinite = rememberInfiniteTransition(label = "superVoocEnergy")
  val outerSpin by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
      label = "outerSpin",
    )
  val innerSpin by
    infinite.animateFloat(
      initialValue = 360f,
      targetValue = 0f,
      animationSpec = infiniteRepeatable(tween(1550, easing = LinearEasing)),
      label = "innerSpin",
    )
  val streamProgress by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
      label = "particleStream",
    )
  val pulseScale by
    infinite.animateFloat(
      initialValue = 0.94f,
      targetValue = 1.06f,
      animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "corePulse",
    )

  // Pre-computed particle seeds so Canvas draws with zero per-frame allocations (smooth on Android 7+)
  val particles =
    remember {
      List(34) { idx ->
        val f = idx / 34f
        EnergyParticleSeed(
          phaseOffset = (idx * 0.173f) % 1f,
          spreadX = sin(idx * 2.3f) * (0.25f + (idx % 5) * 0.15f),
          speedScale = 0.85f + (idx % 4) * 0.12f,
          radiusDp = 1.8f + (idx % 4) * 1.15f,
          alpha = 0.35f + (f * 0.55f),
        )
      }
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF020406))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        )
        .testTag("supervooc_overlay")
  ) {
    // Full-screen GPU-accelerated SuperVOOC Canvas (plasma turbine + rising energy stream)
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width * 0.5f, size.height * 0.44f)
      val baseRadius = (minOf(size.width, size.height) * 0.31f) * bloomScale

      // Ambient deep glow behind the turbine ring
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                primaryGlow.copy(alpha = 0.28f),
                secondaryGlow.copy(alpha = 0.10f),
                Color.Transparent,
              ),
            center = center,
            radius = baseRadius * 1.95f * pulseScale,
          ),
        radius = baseRadius * 1.95f * pulseScale,
        center = center,
      )

      // Bottom USB-C charging port luminous energy flare
      val portCenter = Offset(size.width * 0.5f, size.height * 0.99f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.White.copy(alpha = 0.88f),
                primaryGlow.copy(alpha = 0.65f),
                secondaryGlow.copy(alpha = 0.22f),
                Color.Transparent,
              ),
            center = portCenter,
            radius = size.width * 0.42f * pulseScale,
          ),
        radius = size.width * 0.42f * pulseScale,
        center = portCenter,
      )

      // Vertical energy channel beam flowing from port up to turbine
      val beamTopY = center.y + baseRadius * 0.95f
      val beamHeight = (size.height - beamTopY).coerceAtLeast(1f)
      drawRect(
        brush =
          Brush.verticalGradient(
            colors =
              listOf(
                primaryGlow.copy(alpha = 0.04f),
                primaryGlow.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.55f),
              ),
            startY = beamTopY,
            endY = size.height,
          ),
        topLeft = Offset(center.x - 16.dp.toPx(), beamTopY),
        size = Size(32.dp.toPx(), beamHeight),
      )

      // Rising accelerated SuperVOOC energy particles from USB-C port into ring
      val channelSpreadPx = size.width * 0.16f
      for (p in particles) {
        val t = (streamProgress * p.speedScale + p.phaseOffset) % 1f
        val easedT = t * t // accelerate upward into turbine
        val y = size.height - (size.height - beamTopY + baseRadius * 0.15f) * easedT
        // Pinch narrower near port and converge tightly at ring entry
        val pinch = 1f - (easedT * 0.65f)
        val x = center.x + p.spreadX * channelSpreadPx * pinch
        val fade = if (t < 0.15f) t / 0.15f else if (t > 0.82f) (1f - t) / 0.18f else 1f
        val color = if (p.radiusDp > 3.2f) Color.White else primaryGlow

        drawCircle(
          color = color.copy(alpha = (p.alpha * fade).coerceIn(0f, 1f)),
          radius = p.radiusDp.dp.toPx(),
          center = Offset(x, y),
        )
      }

      // Subtle expanding outer pulse halo
      val waveRadius = baseRadius * (1.02f + streamProgress * 0.34f)
      drawCircle(
        color = primaryGlow.copy(alpha = (1f - streamProgress) * 0.28f),
        radius = waveRadius,
        center = center,
        style = Stroke(width = 1.5.dp.toPx()),
      )

      // Subtle dark glass core disc
      drawCircle(
        color = Color(0xFF04090C).copy(alpha = 0.82f),
        radius = baseRadius * 0.94f,
        center = center,
      )

      // Outer high-speed glowing plasma sweep arc
      val outerRectTopLeft = Offset(center.x - baseRadius, center.y - baseRadius)
      val outerSize = Size(baseRadius * 2f, baseRadius * 2f)
      rotate(degrees = outerSpin, pivot = center) {
        drawArc(
          brush =
            Brush.sweepGradient(
              0.0f to Color.Transparent,
              0.22f to secondaryGlow.copy(alpha = 0.55f),
              0.55f to primaryGlow,
              0.78f to Color.White,
              0.84f to Color.Transparent,
              center = center,
            ),
          startAngle = 0f,
          sweepAngle = 310f,
          useCenter = false,
          topLeft = outerRectTopLeft,
          size = outerSize,
          style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      // Inner counter-rotating luminous energy ring
      val innerRadius = baseRadius * 0.87f
      val innerTopLeft = Offset(center.x - innerRadius, center.y - innerRadius)
      val innerSize = Size(innerRadius * 2f, innerRadius * 2f)
      rotate(degrees = innerSpin, pivot = center) {
        drawArc(
          brush =
            Brush.sweepGradient(
              0.0f to Color.Transparent,
              0.35f to primaryGlow.copy(alpha = 0.8f),
              0.68f to Color.White.copy(alpha = 0.92f),
              0.75f to Color.Transparent,
              center = center,
            ),
          startAngle = 20f,
          sweepAngle = 250f,
          useCenter = false,
          topLeft = innerTopLeft,
          size = innerSize,
          style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      // Orbiting bright plasma nodes around the ring
      for (i in 0 until 6) {
        val angleRad = Math.toRadians((outerSpin + i * 60f).toDouble())
        val orbitR = baseRadius * 1.09f
        val ox = center.x + (cos(angleRad) * orbitR).toFloat()
        val oy = center.y + (sin(angleRad) * orbitR).toFloat()
        drawCircle(
          color = if (i % 2 == 0) Color.White.copy(alpha = 0.8f) else primaryGlow.copy(alpha = 0.85f),
          radius = if (i % 2 == 0) 2.5.dp.toPx() else 3.5.dp.toPx(),
          center = Offset(ox, oy),
        )
      }
    }

    // Top bar with close button and real status tag
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.Bolt,
          contentDescription = null,
          tint = primaryGlow,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = if (battery.isCharging) "FLASH CHARGING • ${battery.pluggedLabel.uppercase()}" else "SUPERVOOC PREVIEW",
          style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
          color = Color.White.copy(alpha = 0.82f),
        )
      }

      IconButton(
        onClick = onDismiss,
        modifier = Modifier.size(48.dp).testTag("close_supervooc_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Close SuperVOOC animation",
          tint = Color.White.copy(alpha = 0.85f),
        )
      }
    }

    // Center SuperVOOC High-Precision Percentage Readout inside the turbine ring
    Column(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .padding(top = 0.dp)
          .fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(modifier = Modifier.weight(0.35f))

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
          imageVector = Icons.Filled.Bolt,
          contentDescription = "SuperVOOC Flash Bolt",
          tint = primaryGlow,
          modifier = Modifier.size(30.dp),
        )
        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = battery.level.toString(),
            style =
              MaterialTheme.typography.displayLarge.copy(
                fontSize = 68.sp,
                lineHeight = 70.sp,
                fontWeight = FontWeight.ExtraLight,
              ),
            color = Color.White,
          )
          val decimalText = String.format(Locale.US, ".%02d%%", hundredths)
          Text(
            text = decimalText,
            style =
              MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Light,
                letterSpacing = 0.5.sp,
              ),
            color = primaryGlow,
            modifier = Modifier.padding(bottom = 11.dp),
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "SUPERVOOC",
          style =
            MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 3.2.sp,
            ),
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
          modifier =
            Modifier.border(1.dp, primaryGlow.copy(alpha = 0.7f))
              .background(primaryGlow.copy(alpha = 0.16f))
              .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
          Text(
            text = "${settings.superVoocWattage} MAX",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = primaryGlow,
          )
        }
      }

      Spacer(modifier = Modifier.weight(0.65f))
    }

    // Bottom live hardware telemetry & style selector controls
    Column(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      val volts = String.format(Locale.US, "%.2fV", battery.voltageMv / 1000f)
      val temp = String.format(Locale.US, "%.1f°C", battery.temperatureC)
      Text(
        text = "${battery.pluggedLabel}  •  $volts  •  $temp",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.78f),
      )

      // Quick color & wattage switches (clickable without dismissing overlay)
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SuperVoocStyle.entries.forEach { style ->
          val selected = settings.superVoocStyle == style
          Box(
            modifier =
              Modifier.border(
                  1.dp,
                  if (selected) primaryGlow else Color.White.copy(alpha = 0.25f),
                )
                .background(if (selected) primaryGlow.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.6f))
                .clickable { onSelectStyle(style) }
                .padding(horizontal = 12.dp, vertical = 7.dp)
                .testTag("vooc_style_${style.name}"),
          ) {
            Text(
              text = style.label,
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) primaryGlow else Color.White.copy(alpha = 0.8f),
            )
          }
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        listOf("65W", "100W", "150W").forEach { watt ->
          val selected = settings.superVoocWattage == watt
          Box(
            modifier =
              Modifier.border(
                  1.dp,
                  if (selected) Color.White else Color.White.copy(alpha = 0.22f),
                )
                .background(if (selected) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.55f))
                .clickable { onSelectWattage(watt) }
                .padding(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Text(
              text = watt,
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) Color.White else Color.White.copy(alpha = 0.7f),
            )
          }
        }
      }

      Text(
        text = "tap anywhere to return to Start",
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.5f),
      )
    }
  }
}
