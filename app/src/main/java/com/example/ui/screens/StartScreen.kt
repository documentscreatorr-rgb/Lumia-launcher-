package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BackgroundMode
import com.example.model.LumiaSettingsState
import com.example.model.packMetroTiles
import com.example.ui.components.LiveTileContent
import com.example.ui.components.MetroTiltTile
import com.example.ui.theme.findAccentById
import com.example.viewmodel.ActiveHub
import com.example.viewmodel.LumiaUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LumiaParallaxBackground(
  settings: LumiaSettingsState,
  scrollOffsetProvider: () -> Float,
  modifier: Modifier = Modifier,
) {
  val isLight = settings.backgroundMode == BackgroundMode.LIGHT
  val bgColor = if (isLight) Color(0xFFF7F7F7) else Color.Black

  Box(modifier = modifier.fillMaxSize().background(bgColor)) {
    // Reading scrollOffsetProvider inside graphicsLayer avoids recomposition during scroll on Android 7+
    val parallaxModifier =
      Modifier.fillMaxSize().graphicsLayer {
        scaleX = 1.14f
        scaleY = 1.14f
        translationY = -(scrollOffsetProvider() * 0.22f).coerceIn(-180f, 180f)
      }

    val scrimBrush =
      remember {
        Brush.verticalGradient(
          colors =
            listOf(
              Color.Black.copy(alpha = 0.36f),
              Color.Black.copy(alpha = 0.16f),
              Color.Black.copy(alpha = 0.42f),
            )
        )
      }

    when (settings.backgroundMode) {
      BackgroundMode.PARALLAX_AURORA -> {
        Image(
          painter = painterResource(id = R.drawable.img_wallpaper_aurora_1797125702325),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = parallaxModifier,
        )
        Box(modifier = Modifier.fillMaxSize().background(scrimBrush))
      }
      BackgroundMode.PARALLAX_SUNSET -> {
        Image(
          painter = painterResource(id = R.drawable.img_wallpaper_sunset_1797125703169),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = parallaxModifier,
        )
        Box(modifier = Modifier.fillMaxSize().background(scrimBrush))
      }
      BackgroundMode.PARALLAX_CUSTOM -> {
        if (settings.customWallpaperUri != null) {
          AsyncImage(
            model = settings.customWallpaperUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = parallaxModifier,
          )
          Box(modifier = Modifier.fillMaxSize().background(scrimBrush))
        } else {
          Image(
            painter = painterResource(id = R.drawable.img_wallpaper_aurora_1797125702325),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = parallaxModifier,
          )
          Box(modifier = Modifier.fillMaxSize().background(scrimBrush))
        }
      }
      BackgroundMode.DARK,
      BackgroundMode.LIGHT -> Unit
    }
  }
}

@Composable
fun StartScreen(
  uiState: LumiaUiState,
  scrollState: ScrollState,
  trackTitle: String,
  trackArtist: String,
  onTileTap: (com.example.model.MetroTile) -> Unit,
  onTileLongPress: (String) -> Unit,
  onExitEditMode: () -> Unit,
  onResizeTile: (String) -> Unit,
  onUnpinTile: (String) -> Unit,
  onMoveTile: (String, Int) -> Unit,
  onOpenAllApps: () -> Unit,
  onOpenHub: (ActiveHub) -> Unit,
  onShowLockScreen: () -> Unit,
  onShowSuperVooc: () -> Unit,
) {
  val settings = uiState.settings
  val accentColor = findAccentById(settings.accentId).color
  val isParallax =
    settings.backgroundMode == BackgroundMode.PARALLAX_AURORA ||
      settings.backgroundMode == BackgroundMode.PARALLAX_SUNSET ||
      settings.backgroundMode == BackgroundMode.PARALLAX_CUSTOM
  val isLightSolid = settings.backgroundMode == BackgroundMode.LIGHT
  val chromeTextColor = if (isLightSolid) Color(0xFF111111) else Color.White
  val tileTextColor = if (accentColor.luminance() > 0.62f && !isParallax) Color(0xFF111111) else Color.White

  // Single shared ticker for all Live Tiles (smooth & battery-friendly on Android 7+)
  var tickPhase by remember { mutableIntStateOf(0) }
  var minuteKey by remember { mutableLongStateOf(System.currentTimeMillis() / 60_000L) }
  LaunchedEffect(settings.liveTilesEnabled) {
    while (true) {
      delay(4000L)
      if (settings.liveTilesEnabled) {
        tickPhase = (tickPhase + 1) % 6
      }
      val newMinute = System.currentTimeMillis() / 60_000L
      if (newMinute != minuteKey) {
        minuteKey = newMinute
      }
    }
  }

  val headerDate =
    remember(minuteKey) {
      SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date()).lowercase()
    }
  val appLookup =
    remember(uiState.allApps) { uiState.allApps.associateBy { "${it.packageName}:${it.activityName}" } }

  val battery = uiState.battery
  val chargeAccent = Color(0xFF00FF87)
  val pillBg =
    when {
      battery.isCharging -> Color(0xFF062C1E).copy(alpha = 0.85f)
      isLightSolid -> Color.Black.copy(alpha = 0.08f)
      else -> Color.White.copy(alpha = 0.14f)
    }
  val pillBorder =
    when {
      battery.isCharging -> chargeAccent.copy(alpha = 0.72f)
      isLightSolid -> Color.Black.copy(alpha = 0.22f)
      else -> Color.White.copy(alpha = 0.28f)
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .windowInsetsPadding(WindowInsets.statusBars)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          enabled = uiState.editingTileId != null,
          onClick = onExitEditMode,
        )
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(scrollState)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Enhanced Metro Start Header with live date, SuperVOOC battery pill, Lock Screen & Theme Studio
      Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).padding(top = 10.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "lumia",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
            color = chromeTextColor.copy(alpha = 0.96f),
          )
          Text(
            text = headerDate,
            style = MaterialTheme.typography.bodySmall,
            color = chromeTextColor.copy(alpha = 0.68f),
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Interactive Battery / SuperVOOC pill (48dp touch height)
          Box(
            modifier =
              Modifier.height(48.dp)
                .clickable(onClick = onShowSuperVooc)
                .padding(horizontal = 4.dp)
                .testTag("quick_supervooc_button"),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              modifier =
                Modifier.background(pillBg)
                  .border(1.dp, pillBorder)
                  .padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = "SuperVOOC Flash Charge",
                tint = if (battery.isCharging) chargeAccent else chromeTextColor.copy(alpha = 0.88f),
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "${battery.level}%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (battery.isCharging) Color.White else chromeTextColor,
              )
            }
          }

          IconButton(
            onClick = onShowLockScreen,
            modifier = Modifier.size(48.dp).testTag("quick_lock_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = "Preview Lock Screen",
              tint = chromeTextColor.copy(alpha = 0.9f),
            )
          }
          IconButton(
            onClick = { onOpenHub(ActiveHub.THEME_STUDIO) },
            modifier = Modifier.size(48.dp).testTag("quick_theme_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Palette,
              contentDescription = "Open Theme Studio",
              tint = chromeTextColor.copy(alpha = 0.9f),
            )
          }
        }
      }

      // Edit mode banner
      AnimatedVisibility(
        visible = uiState.editingTileId != null,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 760.dp)
              .padding(bottom = 10.dp)
              .background(accentColor.copy(alpha = 0.92f))
              .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "tap corners to resize, move, or unpin",
            style = MaterialTheme.typography.bodyMedium,
            color = tileTextColor,
          )
          Row(
            modifier =
              Modifier.clickable(onClick = onExitEditMode)
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag("done_editing_button"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Check,
              contentDescription = "Done editing",
              tint = tileTextColor,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "done",
              style = MaterialTheme.typography.labelLarge,
              color = tileTextColor,
            )
          }
        }
      }

      // Responsive Start Grid (4 units on standard phone, 6 units on "more tiles" or wide tablets)
      BoxWithConstraints(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
        val columns =
          when {
            maxWidth >= 600.dp -> 6
            settings.showMoreTiles -> 6
            else -> 4
          }
        val gap = if (columns >= 6) 7.dp else 9.dp
        val unitSize = (maxWidth - gap * (columns - 1)) / columns

        val layout =
          remember(uiState.tiles, columns) { packMetroTiles(uiState.tiles, columns) }
        val gridHeight =
          if (layout.totalRows == 0) 120.dp
          else unitSize * layout.totalRows + gap * (layout.totalRows - 1)

        Box(modifier = Modifier.fillMaxWidth().height(gridHeight)) {
          layout.placements.forEach { placed ->
            val targetX = (unitSize + gap) * placed.col
            val targetY = (unitSize + gap) * placed.row
            val targetW = unitSize * placed.colSpan + gap * (placed.colSpan - 1)
            val targetH = unitSize * placed.rowSpan + gap * (placed.rowSpan - 1)

            val animX by
              animateDpAsState(
                targetValue = targetX,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tileX_${placed.tile.id}",
              )
            val animY by
              animateDpAsState(
                targetValue = targetY,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tileY_${placed.tile.id}",
              )
            val animW by
              animateDpAsState(
                targetValue = targetW,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tileW_${placed.tile.id}",
              )
            val animH by
              animateDpAsState(
                targetValue = targetH,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tileH_${placed.tile.id}",
              )

            val tileColor =
              placed.tile.customColorHex?.let { Color(it) } ?: accentColor
            val installedApp =
              if (placed.tile.packageName != null) {
                appLookup["${placed.tile.packageName}:${placed.tile.activityName}"]
              } else {
                null
              }

            MetroTiltTile(
              tileId = placed.tile.id,
              title = placed.tile.title,
              size = placed.tile.size,
              baseColor = tileColor,
              tileOpacity = settings.tileOpacity,
              maxTiltDegrees = settings.tiltIntensity.maxDegrees,
              isParallaxMode = isParallax,
              showGlassSheen = settings.tileGlassSheen,
              isEditingThis = uiState.editingTileId == placed.tile.id,
              isAnyEditing = uiState.editingTileId != null,
              onTap = { onTileTap(placed.tile) },
              onLongPress = { onTileLongPress(placed.tile.id) },
              onResize = { onResizeTile(placed.tile.id) },
              onUnpin = { onUnpinTile(placed.tile.id) },
              onMovePrev = { onMoveTile(placed.tile.id, -1) },
              onMoveNext = { onMoveTile(placed.tile.id, 1) },
              modifier = Modifier.offset(x = animX, y = animY).size(width = animW, height = animH),
            ) {
              LiveTileContent(
                tile = placed.tile,
                settings = settings,
                battery = battery,
                tickPhase = tickPhase,
                minuteKey = minuteKey,
                installedApp = installedApp,
                isFlashlightOn = uiState.isFlashlightOn,
                isMusicPlaying = uiState.isMusicPlaying,
                currentTrackTitle = trackTitle,
                currentTrackArtist = trackArtist,
                contentColor = tileTextColor,
              )
            }
          }
        }
      }

      // Iconic Windows Phone "All Apps" circular arrow button at bottom of Start Screen
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 760.dp)
            .padding(top = 20.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier =
            Modifier.clip(CircleShape)
              .clickable(onClick = onOpenAllApps)
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("all_apps_arrow_button"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "all apps",
            style = MaterialTheme.typography.titleMedium,
            color = chromeTextColor.copy(alpha = 0.88f),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Box(
            modifier =
              Modifier.size(44.dp)
                .border(2.dp, chromeTextColor, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Go to All Apps",
              tint = chromeTextColor,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }
}
