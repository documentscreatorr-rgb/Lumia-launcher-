package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BackgroundMode
import com.example.model.BatteryTelemetry
import com.example.model.LumiaSettingsState
import com.example.model.SuperVoocStyle
import com.example.model.TileSize
import com.example.model.TiltIntensity
import com.example.ui.components.MetroTiltTile
import com.example.ui.theme.LumiaAccents
import com.example.ui.theme.findAccentById

@Composable
fun ThemeStudioHub(
  settings: LumiaSettingsState,
  battery: BatteryTelemetry,
  isDefaultHomeLauncher: Boolean,
  onClose: () -> Unit,
  onSelectAccent: (String) -> Unit,
  onSelectBackgroundMode: (BackgroundMode) -> Unit,
  onPickWallpaperUri: (String) -> Unit,
  onChangeTileOpacity: (Float) -> Unit,
  onToggleGlassSheen: (Boolean) -> Unit,
  onToggleMoreTiles: (Boolean) -> Unit,
  onSelectTiltIntensity: (TiltIntensity) -> Unit,
  onToggleLiveTiles: (Boolean) -> Unit,
  onToggleSuperVoocAuto: (Boolean) -> Unit,
  onSelectSuperVoocStyle: (SuperVoocStyle) -> Unit,
  onSelectSuperVoocWattage: (String) -> Unit,
  onPreviewSuperVooc: () -> Unit,
  onResetDefaultTiles: () -> Unit,
  onPreviewLockScreen: () -> Unit,
  onOpenSystemHomeSettings: () -> Unit,
) {
  BackHandler(onBack = onClose)

  val accentColor = findAccentById(settings.accentId).color
  val onAccent = if (accentColor.luminance() > 0.62f) Color(0xFF111111) else Color.White
  val isLight = settings.backgroundMode == BackgroundMode.LIGHT
  val bg = if (isLight) Color.White else Color.Black
  val fg = if (isLight) Color(0xFF111111) else Color.White
  val surfaceBg = if (isLight) Color(0xFFF0F0F0) else Color(0xFF161616)
  val superVoocGreen = Color(0xFF00E676)

  val wallpaperPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onPickWallpaperUri(uri.toString())
      }
    }

  var activeTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("theme", "tiles", "system")

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(bg)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).padding(horizontal = 20.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onClose,
          modifier = Modifier.size(48.dp).testTag("theme_studio_back"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = fg,
          )
        }
        Text(
          text = "SETTINGS • LUMIA STUDIO",
          style = MaterialTheme.typography.labelLarge,
          color = fg.copy(alpha = 0.7f),
        )
      }

      // Metro Pivot Header Row
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
      ) {
        tabs.forEachIndexed { idx, label ->
          Text(
            text = label,
            style = MaterialTheme.typography.displaySmall,
            color = if (activeTab == idx) fg else fg.copy(alpha = 0.35f),
            modifier =
              Modifier.clickable { activeTab = idx }.testTag("pivot_tab_$label"),
          )
        }
      }
    }

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 760.dp)
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      when (activeTab) {
        0 -> {
          // Background Mode Section
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Start background",
              style = MaterialTheme.typography.titleLarge,
              color = fg,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(
                BackgroundMode.DARK,
                BackgroundMode.LIGHT,
                BackgroundMode.PARALLAX_AURORA,
                BackgroundMode.PARALLAX_SUNSET,
              ).forEach { mode ->
                val selected = settings.backgroundMode == mode
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .border(1.5.dp, if (selected) accentColor else fg.copy(alpha = 0.3f))
                      .background(if (selected) accentColor else surfaceBg)
                      .clickable { onSelectBackgroundMode(mode) }
                      .padding(vertical = 12.dp)
                      .testTag("bg_mode_${mode.name}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) onAccent else fg,
                  )
                }
              }
            }
            OutlinedButton(
              onClick = {
                wallpaperPicker.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              shape = RectangleShape,
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_wallpaper_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.PhotoLibrary,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "choose custom start photo",
                color = fg,
              )
            }
          }

          // Accent Color Grid (21 Lumia Swatches)
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val currentAccent = findAccentById(settings.accentId)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Accent colour",
                style = MaterialTheme.typography.titleLarge,
                color = fg,
              )
              Text(
                text = currentAccent.label,
                style = MaterialTheme.typography.titleMedium,
                color = currentAccent.color,
              )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              LumiaAccents.chunked(5).forEach { rowAccents ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  rowAccents.forEach { accent ->
                    val selected = accent.id == settings.accentId
                    Box(
                      modifier =
                        Modifier.weight(1f)
                          .height(52.dp)
                          .background(accent.color)
                          .then(
                            if (selected) Modifier.border(2.5.dp, fg)
                            else Modifier
                          )
                          .clickable { onSelectAccent(accent.id) }
                          .testTag("accent_${accent.id}"),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (selected) {
                        Icon(
                          imageVector = Icons.Filled.Check,
                          contentDescription = "${accent.label} selected",
                          tint = if (accent.color.luminance() > 0.62f) Color.Black else Color.White,
                        )
                      }
                    }
                  }
                  repeat(5 - rowAccents.size) {
                    Spacer(modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }

        1 -> {
          // Interactive Tilt Effect Sandbox Preview
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Interactive 3D tilt preview",
              style = MaterialTheme.typography.titleLarge,
              color = fg,
            )
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .background(surfaceBg)
                  .padding(18.dp),
              contentAlignment = Alignment.Center,
            ) {
              MetroTiltTile(
                tileId = "preview_tilt_tile",
                title = "Press any corner",
                size = TileSize.WIDE,
                baseColor = accentColor,
                tileOpacity = settings.tileOpacity,
                maxTiltDegrees = settings.tiltIntensity.maxDegrees,
                isParallaxMode =
                  settings.backgroundMode == BackgroundMode.PARALLAX_AURORA ||
                    settings.backgroundMode == BackgroundMode.PARALLAX_SUNSET ||
                    settings.backgroundMode == BackgroundMode.PARALLAX_CUSTOM,
                showGlassSheen = settings.tileGlassSheen,
                isEditingThis = false,
                isAnyEditing = false,
                onTap = {},
                onLongPress = {},
                onResize = {},
                onUnpin = {},
                onMovePrev = {},
                onMoveNext = {},
                modifier = Modifier.fillMaxWidth().height(110.dp),
              ) {
                Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                  Icon(
                    imageVector = Icons.Filled.TouchApp,
                    contentDescription = null,
                    tint = onAccent,
                    modifier = Modifier.align(Alignment.Center).size(36.dp),
                  )
                  Text(
                    text = "Press corners to feel Lumia 3D tilt (${settings.tiltIntensity.label})",
                    style = MaterialTheme.typography.labelLarge,
                    color = onAccent,
                    modifier = Modifier.align(Alignment.BottomStart),
                  )
                }
              }
            }
          }

          // Tilt Intensity Selector
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Tilt physics intensity",
              style = MaterialTheme.typography.titleLarge,
              color = fg,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              TiltIntensity.entries.forEach { intensity ->
                val selected = settings.tiltIntensity == intensity
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .border(1.5.dp, if (selected) accentColor else fg.copy(alpha = 0.3f))
                      .background(if (selected) accentColor else surfaceBg)
                      .clickable { onSelectTiltIntensity(intensity) }
                      .padding(vertical = 12.dp)
                      .testTag("tilt_${intensity.name}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = intensity.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) onAccent else fg,
                  )
                }
              }
            }
          }

          // Tile Transparency Slider (Parallax Glass)
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Parallax tile opacity",
                style = MaterialTheme.typography.titleLarge,
                color = fg,
              )
              Text(
                text = "${(settings.tileOpacity * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
              )
            }
            Slider(
              value = settings.tileOpacity,
              onValueChange = onChangeTileOpacity,
              valueRange = 0.45f..1.0f,
              colors =
                SliderDefaults.colors(
                  thumbColor = accentColor,
                  activeTrackColor = accentColor,
                ),
            )
          }

          // Metro Glass Sheen Toggle
          Row(
            modifier = Modifier.fillMaxWidth().background(surfaceBg).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = "Metro glass sheen",
                style = MaterialTheme.typography.titleMedium,
                color = fg,
              )
              Text(
                text = "Subtle diagonal specular finish & crisp edge highlights",
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.65f),
              )
            }
            Switch(
              checked = settings.tileGlassSheen,
              onCheckedChange = onToggleGlassSheen,
              colors = SwitchDefaults.colors(checkedTrackColor = accentColor),
              modifier = Modifier.testTag("toggle_glass_sheen"),
            )
          }

          // Show More Tiles Toggle (WP8.1 3-column mode)
          Row(
            modifier = Modifier.fillMaxWidth().background(surfaceBg).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = "Show more tiles",
                style = MaterialTheme.typography.titleMedium,
                color = fg,
              )
              Text(
                text = "High-density 6-unit Lumia grid layout",
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.65f),
              )
            }
            Switch(
              checked = settings.showMoreTiles,
              onCheckedChange = onToggleMoreTiles,
              colors = SwitchDefaults.colors(checkedTrackColor = accentColor),
              modifier = Modifier.testTag("toggle_more_tiles"),
            )
          }

          // Live Tile Animation Toggle
          Row(
            modifier = Modifier.fillMaxWidth().background(surfaceBg).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = "Live tile animations",
                style = MaterialTheme.typography.titleMedium,
                color = fg,
              )
              Text(
                text = "Flipping People mosaic, Weather, Calendar & Photos",
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.65f),
              )
            }
            Switch(
              checked = settings.liveTilesEnabled,
              onCheckedChange = onToggleLiveTiles,
              colors = SwitchDefaults.colors(checkedTrackColor = accentColor),
              modifier = Modifier.testTag("toggle_live_tiles"),
            )
          }

          OutlinedButton(
            onClick = onResetDefaultTiles,
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = null,
              tint = fg,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("restore default Lumia Start layout", color = fg)
          }
        }

        else -> {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Home Launcher Recognition Card
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .background(surfaceBg)
                  .border(1.5.dp, if (isDefaultHomeLauncher) superVoocGreen else accentColor)
                  .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Home launcher",
                  style = MaterialTheme.typography.titleLarge,
                  color = fg,
                )
                Text(
                  text = if (isDefaultHomeLauncher) "ACTIVE" else "READY",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = if (isDefaultHomeLauncher) superVoocGreen else accentColor,
                )
              }
              Text(
                text =
                  if (isDefaultHomeLauncher) {
                    "Lumia Tiles is currently your active Android Home launcher. Press the Home button anytime to return directly to your Live Tiles."
                  } else {
                    "Your phone recognizes Lumia Tiles as an Android Home app. Tap below to select Lumia Tiles as your default home screen."
                  },
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.78f),
              )
              Button(
                onClick = onOpenSystemHomeSettings,
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = onAccent),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("set_default_home_button"),
              ) {
                Icon(imageVector = Icons.Filled.Home, contentDescription = null)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = if (isDefaultHomeLauncher) "manage default home app" else "set as default home launcher",
                  style = MaterialTheme.typography.titleMedium,
                )
              }
            }

            // SuperVOOC Flash Charge Studio
            Column(
              modifier = Modifier.fillMaxWidth().background(surfaceBg).padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = superVoocGreen,
                    modifier = Modifier.size(22.dp),
                  )
                  Text(
                    text = "SuperVOOC charging",
                    style = MaterialTheme.typography.titleLarge,
                    color = fg,
                  )
                }
                Text(
                  text = "${battery.level}% • ${if (battery.isCharging) battery.pluggedLabel else "Idle"}",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (battery.isCharging) superVoocGreen else fg.copy(alpha = 0.7f),
                )
              }

              Button(
                onClick = onPreviewSuperVooc,
                shape = RectangleShape,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = superVoocGreen,
                    contentColor = Color(0xFF04140B),
                  ),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("studio_supervooc_preview"),
              ) {
                Icon(imageVector = Icons.Filled.Bolt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("preview SuperVOOC animation", style = MaterialTheme.typography.titleMedium)
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                  Text(
                    text = "Auto-launch when charging",
                    style = MaterialTheme.typography.titleMedium,
                    color = fg,
                  )
                  Text(
                    text = "Play SuperVOOC plasma ring whenever power connects",
                    style = MaterialTheme.typography.bodySmall,
                    color = fg.copy(alpha = 0.68f),
                  )
                }
                Switch(
                  checked = settings.superVoocAutoTrigger,
                  onCheckedChange = onToggleSuperVoocAuto,
                  colors = SwitchDefaults.colors(checkedTrackColor = superVoocGreen),
                  modifier = Modifier.testTag("toggle_supervooc_auto"),
                )
              }

              Text(
                text = "Plasma ring theme",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.78f),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                SuperVoocStyle.entries.forEach { style ->
                  val selected = settings.superVoocStyle == style
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .border(1.5.dp, if (selected) superVoocGreen else fg.copy(alpha = 0.25f))
                        .background(if (selected) superVoocGreen.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable { onSelectSuperVoocStyle(style) }
                        .padding(vertical = 10.dp)
                        .testTag("supervooc_style_${style.name}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = style.label,
                      style = MaterialTheme.typography.labelMedium,
                      color = fg,
                    )
                  }
                }
              }

              Text(
                text = "Flash charge badge",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.78f),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf("65W", "100W", "150W").forEach { watt ->
                  val selected = settings.superVoocWattage == watt
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .border(1.5.dp, if (selected) superVoocGreen else fg.copy(alpha = 0.25f))
                        .background(if (selected) superVoocGreen.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable { onSelectSuperVoocWattage(watt) }
                        .padding(vertical = 10.dp)
                        .testTag("supervooc_watt_$watt"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = watt,
                      style = MaterialTheme.typography.labelLarge,
                      color = fg,
                    )
                  }
                }
              }
            }

            OutlinedButton(
              onClick = onPreviewLockScreen,
              shape = RectangleShape,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("studio_lock_preview"),
            ) {
              Icon(imageVector = Icons.Filled.Lock, contentDescription = null, tint = fg)
              Spacer(modifier = Modifier.width(10.dp))
              Text("preview Lumia lock screen", style = MaterialTheme.typography.titleMedium, color = fg)
            }

            Column(
              modifier = Modifier.fillMaxWidth().background(surfaceBg).padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Lumia Tiles Metro Engine • Android 7+",
                style = MaterialTheme.typography.titleMedium,
                color = fg,
              )
              Text(
                text =
                  "Optimized for Android 7.0 (API 24) and newer with GPU-layered parallax scrolling, pre-cached app icons, and a single shared Live Tile ticker. Long-press any tile on Start to resize, reorder, or unpin.",
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.75f),
              )
            }
          }
        }
      }
    }
  }
}
