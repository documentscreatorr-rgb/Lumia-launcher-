package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppEntry
import com.example.model.BatteryTelemetry
import com.example.model.LumiaSettingsState
import com.example.model.MetroTile
import com.example.model.SuperVoocStyle
import com.example.model.TileKind
import com.example.model.TileSize
import com.example.ui.theme.LumiaAccents
import com.example.ui.theme.findAccentById
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiveTileContent(
  tile: MetroTile,
  settings: LumiaSettingsState,
  battery: BatteryTelemetry,
  tickPhase: Int,
  minuteKey: Long,
  installedApp: AppEntry?,
  isFlashlightOn: Boolean,
  isMusicPlaying: Boolean,
  currentTrackTitle: String,
  currentTrackArtist: String,
  contentColor: Color,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    when (tile.kind) {
      TileKind.PHOTOS -> PhotosLiveTile(tile.size, settings, tickPhase, contentColor)
      TileKind.WEATHER -> WeatherLiveTile(tile.size, settings, tickPhase, contentColor)
      TileKind.PEOPLE -> PeopleMosaicLiveTile(tile.size, tickPhase, settings.liveTilesEnabled, contentColor)
      TileKind.CLOCK -> ClockLiveTile(tile.size, minuteKey, contentColor)
      TileKind.CALENDAR -> CalendarLiveTile(tile.size, tickPhase, minuteKey, contentColor)
      TileKind.MUSIC -> MusicLiveTile(tile.size, isMusicPlaying, currentTrackTitle, currentTrackArtist, contentColor)
      TileKind.NOTES -> NotesLiveTile(tile.size, settings.quickNoteText, contentColor)
      TileKind.THEME_STUDIO -> ThemeStudioLiveTile(tile.size, contentColor)
      TileKind.FLASHLIGHT -> FlashlightLiveTile(tile.size, isFlashlightOn, contentColor)
      TileKind.SUPERVOOC -> SuperVoocLiveTile(tile.size, battery, settings)
      TileKind.INSTALLED_APP -> InstalledAppTile(tile, installedApp, contentColor)
      else -> StandardMetroTile(tile, contentColor)
    }

    if (tile.badgeCount > 0) {
      Text(
        text = tile.badgeCount.toString(),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        color = contentColor,
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(top = if (tile.size == TileSize.SMALL) 6.dp else 10.dp, end = 10.dp),
      )
    }
  }
}

@Composable
private fun StandardMetroTile(tile: MetroTile, contentColor: Color) {
  val icon = iconForKind(tile.kind)
  Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
    Icon(
      imageVector = icon,
      contentDescription = tile.title,
      tint = contentColor,
      modifier =
        Modifier.align(Alignment.Center)
          .size(if (tile.size == TileSize.SMALL) 30.dp else 46.dp),
    )
    if (tile.size != TileSize.SMALL) {
      Text(
        text = tile.title,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.align(Alignment.BottomStart),
      )
    }
  }
}

@Composable
private fun InstalledAppTile(tile: MetroTile, appEntry: AppEntry?, contentColor: Color) {
  val iconBitmap = appEntry?.appIconBitmap
  Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
    if (iconBitmap != null) {
      Image(
        bitmap = iconBitmap,
        contentDescription = tile.title,
        modifier =
          Modifier.align(Alignment.Center)
            .size(if (tile.size == TileSize.SMALL) 36.dp else 50.dp),
      )
    } else {
      Icon(
        imageVector = Icons.Filled.Public,
        contentDescription = tile.title,
        tint = contentColor,
        modifier = Modifier.align(Alignment.Center).size(38.dp),
      )
    }
    if (tile.size != TileSize.SMALL) {
      Text(
        text = tile.title,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.align(Alignment.BottomStart),
      )
    }
  }
}

@Composable
private fun SuperVoocLiveTile(
  size: TileSize,
  battery: BatteryTelemetry,
  settings: LumiaSettingsState,
) {
  val accentColor = findAccentById(settings.accentId).color
  val glowColor =
    when (settings.superVoocStyle) {
      SuperVoocStyle.EMERALD -> Color(0xFF00FF87)
      SuperVoocStyle.CYBER_CYAN -> Color(0xFF00F0FF)
      SuperVoocStyle.MATCH_ACCENT -> accentColor
    }
  val bgBrush =
    remember(glowColor) {
      Brush.linearGradient(
        colors = listOf(Color(0xFF061A13), Color(0xFF0B2E22), glowColor.copy(alpha = 0.24f))
      )
    }
  val fillFraction = (battery.level / 100f).coerceIn(0.05f, 1f)

  Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
    // Bottom live charge bar
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(4.dp)
          .align(Alignment.BottomStart)
          .background(Color.White.copy(alpha = 0.14f))
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth(fillFraction)
            .fillMaxHeight()
            .background(glowColor)
      )
    }

    Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
      if (size == TileSize.SMALL) {
        Column(
          modifier = Modifier.align(Alignment.Center),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Filled.Bolt,
            contentDescription = "SuperVOOC",
            tint = glowColor,
            modifier = Modifier.size(24.dp),
          )
          Text(
            text = "${battery.level}%",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
          )
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column {
            Text(
              text = "${battery.level}%",
              style = MaterialTheme.typography.displaySmall.copy(fontSize = 34.sp, fontWeight = FontWeight.Light),
              color = Color.White,
            )
            Text(
              text = if (battery.isCharging) "FLASH ${settings.superVoocWattage}" else settings.superVoocWattage,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
              color = glowColor,
            )
          }
          Box(
            modifier =
              Modifier.size(30.dp)
                .background(glowColor.copy(alpha = 0.18f))
                .border(1.dp, glowColor.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Bolt,
              contentDescription = "SuperVOOC Flash Charge",
              tint = glowColor,
              modifier = Modifier.size(19.dp),
            )
          }
        }

        if (size == TileSize.WIDE) {
          Text(
            text =
              if (battery.isCharging) "${battery.pluggedLabel} • ${battery.temperatureC}°C"
              else "tap for SuperVOOC animation",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 2.dp),
          )
        }

        Text(
          text = "SuperVOOC",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 2.dp),
        )
      }
    }
  }
}

@Composable
private fun ClockLiveTile(size: TileSize, minuteKey: Long, contentColor: Color) {
  val now = remember(minuteKey) { Date() }
  val timeText = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(now) }
  val dateText = remember(now) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now) }

  Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
    if (size == TileSize.SMALL) {
      Text(
        text = timeText,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
        color = contentColor,
        modifier = Modifier.align(Alignment.Center),
      )
    } else {
      Column(modifier = Modifier.align(Alignment.CenterStart)) {
        Text(
          text = timeText,
          style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp, fontWeight = FontWeight.Light),
          color = contentColor,
        )
        Text(
          text = dateText,
          style = MaterialTheme.typography.bodyMedium,
          color = contentColor.copy(alpha = 0.85f),
        )
      }
      Text(
        text = "Clock",
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        modifier = Modifier.align(Alignment.BottomStart),
      )
    }
  }
}

@Composable
private fun CalendarLiveTile(size: TileSize, tickPhase: Int, minuteKey: Long, contentColor: Color) {
  val now = remember(minuteKey) { Date() }
  val dayNum = remember(now) { SimpleDateFormat("d", Locale.getDefault()).format(now) }
  val dayName = remember(now) { SimpleDateFormat("EEEE", Locale.getDefault()).format(now) }
  val showAgenda = size != TileSize.SMALL && tickPhase % 2 == 1

  Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
    if (size == TileSize.SMALL) {
      Text(
        text = dayNum,
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
        color = contentColor,
        modifier = Modifier.align(Alignment.Center),
      )
    } else {
      AnimatedContent(
        targetState = showAgenda,
        transitionSpec = {
          (slideInVertically { it / 2 } + fadeIn()) togetherWith
            (slideOutVertically { -it / 2 } + fadeOut())
        },
        modifier = Modifier.fillMaxSize(),
        label = "calendarFlip",
      ) { agenda ->
        Box(modifier = Modifier.fillMaxSize()) {
          if (!agenda) {
            Column(modifier = Modifier.align(Alignment.TopStart)) {
              Text(
                text = dayName.lowercase(),
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.85f),
              )
              Text(
                text = dayNum,
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Light),
                color = contentColor,
              )
            }
          } else {
            Column(modifier = Modifier.align(Alignment.TopStart)) {
              Text(
                text = "Lumia Design Sync",
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Today • 15:30 • Studio B",
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.82f),
              )
            }
          }
          Text(
            text = "Calendar",
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            modifier = Modifier.align(Alignment.BottomStart),
          )
        }
      }
    }
  }
}

@Composable
private fun WeatherLiveTile(
  size: TileSize,
  settings: LumiaSettingsState,
  tickPhase: Int,
  contentColor: Color,
) {
  val tempDisplay =
    if (settings.weatherUseFahrenheit) "${(settings.weatherTempC * 9 / 5) + 32}°"
    else "${settings.weatherTempC}°"
  val showForecast = size != TileSize.SMALL && tickPhase % 2 == 1

  Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
    if (size == TileSize.SMALL) {
      Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(
          imageVector = Icons.Filled.WbSunny,
          contentDescription = "Weather",
          tint = contentColor,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = tempDisplay,
          style = MaterialTheme.typography.titleMedium,
          color = contentColor,
        )
      }
    } else {
      AnimatedContent(
        targetState = showForecast,
        transitionSpec = {
          (slideInVertically { it } + fadeIn()) togetherWith
            (slideOutVertically { -it } + fadeOut())
        },
        modifier = Modifier.fillMaxSize(),
        label = "weatherFlip",
      ) { forecast ->
        Box(modifier = Modifier.fillMaxSize()) {
          if (!forecast) {
            Row(
              modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = tempDisplay,
                  style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, fontWeight = FontWeight.Light),
                  color = contentColor,
                )
                Text(
                  text = "Mostly Clear",
                  style = MaterialTheme.typography.bodyMedium,
                  color = contentColor.copy(alpha = 0.86f),
                )
              }
              Icon(
                imageVector = Icons.Filled.WbSunny,
                contentDescription = "Mostly Clear",
                tint = contentColor,
                modifier = Modifier.size(36.dp),
              )
            }
          } else {
            Column(modifier = Modifier.align(Alignment.TopStart)) {
              Text(
                text = "3-day outlook",
                style = MaterialTheme.typography.titleSmall,
                color = contentColor.copy(alpha = 0.85f),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("Sun\n15°", style = MaterialTheme.typography.bodyMedium, color = contentColor)
                Text("Mon\n12°", style = MaterialTheme.typography.bodyMedium, color = contentColor)
                Text("Tue\n16°", style = MaterialTheme.typography.bodyMedium, color = contentColor)
              }
            }
          }
          Text(
            text = settings.weatherCity,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            modifier = Modifier.align(Alignment.BottomStart),
          )
        }
      }
    }
  }
}

@Composable
private fun PhotosLiveTile(
  size: TileSize,
  settings: LumiaSettingsState,
  tickPhase: Int,
  contentColor: Color,
) {
  val builtInPhotos =
    remember {
      listOf(
        R.drawable.img_photo_tile_1_1797125703575,
        R.drawable.img_photo_tile_2_1797125704160,
      )
    }
  val totalPhotos = builtInPhotos.size + settings.customPhotoUris.size
  val currentIndex = if (totalPhotos > 0) tickPhase % totalPhotos else 0

  Box(modifier = Modifier.fillMaxSize()) {
    AnimatedContent(
      targetState = currentIndex,
      transitionSpec = { fadeIn(tween(700)) togetherWith fadeOut(tween(700)) },
      label = "photoTileCycle",
    ) { index ->
      if (index < settings.customPhotoUris.size) {
        AsyncImage(
          model = settings.customPhotoUris[index],
          contentDescription = "Photos live tile",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        val resIdx = (index - settings.customPhotoUris.size).coerceIn(0, builtInPhotos.lastIndex)
        Image(
          painter = painterResource(id = builtInPhotos[resIdx]),
          contentDescription = "Photos live tile",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f))
            )
          )
    )

    if (size != TileSize.SMALL) {
      Text(
        text = "Photos",
        style = MaterialTheme.typography.labelLarge,
        color = Color.White,
        modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
      )
    } else {
      Icon(
        imageVector = Icons.Filled.PhotoLibrary,
        contentDescription = "Photos",
        tint = contentColor,
        modifier = Modifier.align(Alignment.Center).size(26.dp),
      )
    }
  }
}

@Composable
private fun PeopleMosaicLiveTile(
  size: TileSize,
  tickPhase: Int,
  liveEnabled: Boolean,
  contentColor: Color,
) {
  val peopleColors =
    remember {
      listOf(
        Color(0xFF00ABA9),
        Color(0xFFD80073),
        Color(0xFFFA6800),
        Color(0xFF1BA1E2),
        Color(0xFF6A00FF),
        Color(0xFF008A00),
        Color(0xFFE51400),
        Color(0xFFF0A30A),
        Color(0xFFAA00FF),
      )
    }
  val initials = remember { listOf("AL", "MK", "SO", "JD", "ER", "TN", "KP", "LW", "HB") }

  if (size == TileSize.SMALL) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Icon(
        imageVector = Icons.Filled.Groups,
        contentDescription = "People",
        tint = contentColor,
        modifier = Modifier.size(30.dp),
      )
    }
    return
  }

  val cols = if (size == TileSize.WIDE) 6 else 3
  val rows = 3

  Box(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
      for (r in 0 until rows) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
          for (c in 0 until cols) {
            val idx = (r * cols + c) % peopleColors.size
            val flipped = liveEnabled && ((tickPhase + idx) % 5 == 0)
            val rot by
              animateFloatAsState(
                targetValue = if (flipped) 180f else 0f,
                animationSpec = tween(550),
                label = "peopleCellFlip_$idx",
              )
            Box(
              modifier =
                Modifier.weight(1f)
                  .fillMaxHeight()
                  .padding(1.dp)
                  .graphicsLayer { rotationX = rot }
                  .background(
                    if (rot > 90f) peopleColors[(idx + 3) % peopleColors.size]
                    else peopleColors[idx]
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = initials[idx],
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier.graphicsLayer { if (rot > 90f) rotationX = 180f },
              )
            }
          }
        }
      }
    }
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(34.dp)
          .align(Alignment.BottomStart)
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
            )
          )
    )
    Text(
      text = "People",
      style = MaterialTheme.typography.labelLarge,
      color = Color.White,
      modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
    )
  }
}

@Composable
private fun MusicLiveTile(
  size: TileSize,
  isPlaying: Boolean,
  trackTitle: String,
  trackArtist: String,
  contentColor: Color,
) {
  // Only run infinite equalizer animations when actively playing for Android 7+ battery & GPU efficiency
  val bars: List<Float> =
    if (isPlaying && size != TileSize.SMALL) {
      val infiniteTransition = rememberInfiniteTransition(label = "eqBars")
      val bar1 by
        infiniteTransition.animateFloat(
          initialValue = 0.25f,
          targetValue = 0.95f,
          animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
          label = "eq1",
        )
      val bar2 by
        infiniteTransition.animateFloat(
          initialValue = 0.85f,
          targetValue = 0.2f,
          animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
          label = "eq2",
        )
      val bar3 by
        infiniteTransition.animateFloat(
          initialValue = 0.35f,
          targetValue = 1.0f,
          animationSpec = infiniteRepeatable(tween(510, easing = LinearEasing), RepeatMode.Reverse),
          label = "eq3",
        )
      val bar4 by
        infiniteTransition.animateFloat(
          initialValue = 0.7f,
          targetValue = 0.3f,
          animationSpec = infiniteRepeatable(tween(390, easing = LinearEasing), RepeatMode.Reverse),
          label = "eq4",
        )
      listOf(bar1, bar2, bar3, bar4)
    } else {
      listOf(0.30f, 0.55f, 0.25f, 0.45f)
    }

  Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
    if (size == TileSize.SMALL) {
      Icon(
        imageVector = Icons.Filled.MusicNote,
        contentDescription = "MixRadio",
        tint = contentColor,
        modifier = Modifier.align(Alignment.Center).size(30.dp),
      )
    } else {
      Row(
        modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = trackTitle,
            style = MaterialTheme.typography.titleMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = trackArtist,
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor.copy(alpha = 0.82f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
          modifier = Modifier.height(28.dp),
          horizontalArrangement = Arrangement.spacedBy(3.dp),
          verticalAlignment = Alignment.Bottom,
        ) {
          bars.forEach { level ->
            Box(
              modifier =
                Modifier.width(5.dp)
                  .fillMaxHeight(level)
                  .background(contentColor.copy(alpha = 0.9f))
            )
          }
        }
      }
      Text(
        text = if (isPlaying) "MixRadio • Playing" else "MixRadio • Paused",
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        modifier = Modifier.align(Alignment.BottomStart),
      )
    }
  }
}

@Composable
private fun NotesLiveTile(size: TileSize, noteText: String, contentColor: Color) {
  Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
    if (size == TileSize.SMALL) {
      Icon(
        imageVector = Icons.Filled.EditNote,
        contentDescription = "Metro Notes",
        tint = contentColor,
        modifier = Modifier.align(Alignment.Center).size(30.dp),
      )
    } else {
      Text(
        text = noteText,
        style = MaterialTheme.typography.bodyMedium,
        color = contentColor.copy(alpha = 0.92f),
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.align(Alignment.TopStart).padding(bottom = 22.dp),
      )
      Text(
        text = "Metro Notes",
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        modifier = Modifier.align(Alignment.BottomStart),
      )
    }
  }
}

@Composable
private fun ThemeStudioLiveTile(size: TileSize, contentColor: Color) {
  Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
    if (size == TileSize.SMALL) {
      Icon(
        imageVector = Icons.Filled.Palette,
        contentDescription = "Theme Studio",
        tint = contentColor,
        modifier = Modifier.align(Alignment.Center).size(30.dp),
      )
    } else {
      Column(modifier = Modifier.align(Alignment.TopStart)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          listOf(0, 3, 5, 9, 13).forEach { idx ->
            Box(
              modifier =
                Modifier.size(if (size == TileSize.WIDE) 24.dp else 18.dp)
                  .background(LumiaAccents[idx].color)
                  .border(0.5.dp, Color.White.copy(alpha = 0.35f))
            )
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "21 accents • SuperVOOC",
          style = MaterialTheme.typography.bodySmall,
          color = contentColor.copy(alpha = 0.8f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = "Theme Studio",
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        modifier = Modifier.align(Alignment.BottomStart),
      )
    }
  }
}

@Composable
private fun FlashlightLiveTile(size: TileSize, isOn: Boolean, contentColor: Color) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(if (isOn) Color(0xFFFFC107).copy(alpha = 0.32f) else Color.Transparent)
        .padding(10.dp)
  ) {
    Icon(
      imageVector = if (isOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
      contentDescription = "Flashlight",
      tint = contentColor,
      modifier = Modifier.align(Alignment.Center).size(if (size == TileSize.SMALL) 28.dp else 44.dp),
    )
    if (size != TileSize.SMALL) {
      Text(
        text = if (isOn) "Flashlight • ON" else "Flashlight",
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        modifier = Modifier.align(Alignment.BottomStart),
      )
    }
  }
}

fun iconForKind(kind: TileKind): ImageVector =
  when (kind) {
    TileKind.PHONE -> Icons.Filled.Call
    TileKind.MESSAGES -> Icons.Filled.ChatBubble
    TileKind.PEOPLE -> Icons.Filled.Groups
    TileKind.WEATHER -> Icons.Filled.WbSunny
    TileKind.PHOTOS -> Icons.Filled.PhotoLibrary
    TileKind.CLOCK -> Icons.Filled.Schedule
    TileKind.CALENDAR -> Icons.Filled.CalendarMonth
    TileKind.MUSIC -> Icons.Filled.MusicNote
    TileKind.CAMERA -> Icons.Filled.CameraAlt
    TileKind.BROWSER -> Icons.Filled.Public
    TileKind.THEME_STUDIO -> Icons.Filled.Palette
    TileKind.NOTES -> Icons.Filled.EditNote
    TileKind.CALCULATOR -> Icons.Filled.Calculate
    TileKind.FLASHLIGHT -> Icons.Filled.FlashlightOn
    TileKind.LOCK_SCREEN -> Icons.Filled.Lock
    TileKind.SUPERVOOC -> Icons.Filled.Bolt
    TileKind.INSTALLED_APP -> Icons.Filled.Public
  }
