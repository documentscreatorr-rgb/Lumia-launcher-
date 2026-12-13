package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryTelemetry
import com.example.model.LumiaSettingsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LockScreenOverlay(
  settings: LumiaSettingsState,
  battery: BatteryTelemetry,
  onUnlock: () -> Unit,
  onShowSuperVooc: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val offsetY = remember { Animatable(0f) }

  var tick by remember { mutableIntStateOf(0) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(1000L)
      tick++
    }
  }
  val now = remember(tick) { Date() }
  val timeStr = remember(now) { SimpleDateFormat("H:mm", Locale.getDefault()).format(now) }
  val dayStr = remember(now) { SimpleDateFormat("EEEE", Locale.getDefault()).format(now) }
  val dateStr = remember(now) { SimpleDateFormat("MMMM d", Locale.getDefault()).format(now) }

  val tempDisplay =
    if (settings.weatherUseFahrenheit) "${(settings.weatherTempC * 9 / 5) + 32}°"
    else "${settings.weatherTempC}°"

  Box(
    modifier =
      Modifier.fillMaxSize()
        .offset { IntOffset(0, offsetY.value.roundToInt()) }
        .pointerInput(Unit) {
          detectVerticalDragGestures(
            onDragEnd = {
              scope.launch {
                if (offsetY.value < -240f) {
                  offsetY.animateTo(-2200f, spring(stiffness = Spring.StiffnessMediumLow))
                  onUnlock()
                } else {
                  offsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
                }
              }
            },
            onVerticalDrag = { _, dragAmount ->
              scope.launch {
                val next = (offsetY.value + dragAmount).coerceAtMost(0f)
                offsetY.snapTo(next)
              }
            },
          )
        }
        .testTag("lumia_lock_screen")
  ) {
    LumiaParallaxBackground(settings = settings, scrollOffsetProvider = { 0f })

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Black.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.78f))
            )
          )
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.statusBars)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 24.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top glance hint
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onUnlock() }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.KeyboardArrowUp,
          contentDescription = "Slide up to unlock",
          tint = Color.White.copy(alpha = 0.85f),
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "slide up or tap here to unlock",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.85f),
        )
      }

      // Iconic Windows Phone bottom-left ultra-light clock & notifications
      Column(modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Text(
          text = timeStr,
          style =
            MaterialTheme.typography.displayLarge.copy(
              fontSize = 84.sp,
              lineHeight = 86.sp,
              fontWeight = FontWeight.Thin,
            ),
          color = Color.White,
        )
        Text(
          text = dayStr,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
          color = Color.White,
        )
        Text(
          text = dateStr,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
          color = Color.White.copy(alpha = 0.9f),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.WbSunny,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${settings.weatherCity} $tempDisplay • Mostly Clear",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Call,
              contentDescription = "Missed calls",
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("2", style = MaterialTheme.typography.titleMedium, color = Color.White)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.ChatBubble,
              contentDescription = "Unread messages",
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("4", style = MaterialTheme.typography.titleMedium, color = Color.White)
          }
          Row(
            modifier =
              Modifier.clickable(onClick = onShowSuperVooc)
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("lock_screen_supervooc_button"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Bolt,
              contentDescription = "Battery and SuperVOOC",
              tint = if (battery.isCharging) Color(0xFF00FF87) else Color.White,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (battery.isCharging) "${battery.level}% ${settings.superVoocWattage}" else "${battery.level}%",
              style = MaterialTheme.typography.titleMedium,
              color = if (battery.isCharging) Color(0xFF00FF87) else Color.White,
            )
          }
        }
      }
    }
  }
}
