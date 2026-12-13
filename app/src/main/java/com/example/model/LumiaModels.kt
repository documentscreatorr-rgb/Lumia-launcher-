package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

enum class TileSize(val colUnits: Int, val rowUnits: Int, val label: String) {
  SMALL(1, 1, "small"),
  MEDIUM(2, 2, "medium"),
  WIDE(4, 2, "wide");

  fun next(): TileSize =
    when (this) {
      SMALL -> MEDIUM
      MEDIUM -> WIDE
      WIDE -> SMALL
    }
}

enum class TileKind {
  PHONE,
  MESSAGES,
  PEOPLE,
  WEATHER,
  PHOTOS,
  CLOCK,
  CALENDAR,
  MUSIC,
  CAMERA,
  BROWSER,
  THEME_STUDIO,
  NOTES,
  CALCULATOR,
  FLASHLIGHT,
  LOCK_SCREEN,
  SUPERVOOC,
  INSTALLED_APP,
}

data class MetroTile(
  val id: String,
  val title: String,
  val kind: TileKind,
  val size: TileSize,
  val badgeCount: Int = 0,
  val customColorHex: Long? = null,
  val packageName: String? = null,
  val activityName: String? = null,
)

enum class BackgroundMode(val label: String) {
  DARK("dark"),
  LIGHT("light"),
  PARALLAX_AURORA("aurora"),
  PARALLAX_SUNSET("sunset"),
  PARALLAX_CUSTOM("my photo"),
}

enum class TiltIntensity(val maxDegrees: Float, val label: String) {
  SUBTLE(5f, "subtle"),
  CLASSIC(11f, "classic"),
  DRAMATIC(17f, "dramatic"),
}

enum class SuperVoocStyle(val label: String) {
  EMERALD("emerald"),
  CYBER_CYAN("cyber cyan"),
  MATCH_ACCENT("accent"),
}

data class BatteryTelemetry(
  val level: Int = 82,
  val isCharging: Boolean = false,
  val pluggedLabel: String = "SuperVOOC",
  val voltageMv: Int = 4320,
  val temperatureC: Float = 31.4f,
)

data class LumiaSettingsState(
  val accentId: String = "cyan",
  val backgroundMode: BackgroundMode = BackgroundMode.PARALLAX_AURORA,
  val customWallpaperUri: String? = null,
  val tileOpacity: Float = 0.84f,
  val tileGlassSheen: Boolean = true,
  val showMoreTiles: Boolean = false,
  val tiltIntensity: TiltIntensity = TiltIntensity.CLASSIC,
  val liveTilesEnabled: Boolean = true,
  val superVoocAutoTrigger: Boolean = true,
  val superVoocStyle: SuperVoocStyle = SuperVoocStyle.EMERALD,
  val superVoocWattage: String = "100W",
  val quickNoteText: String = "Tap to pin a quick Metro note to your Start screen.",
  val weatherCity: String = "Espoo",
  val weatherTempC: Int = 14,
  val weatherUseFahrenheit: Boolean = false,
  val customPhotoUris: List<String> = emptyList(),
)

data class AppEntry(
  val id: String,
  val label: String,
  val tileKind: TileKind,
  val packageName: String? = null,
  val activityName: String? = null,
  val appIconBitmap: ImageBitmap? = null,
  val isBuiltIn: Boolean = false,
) {
  val sortLetter: Char
    get() {
      val first = label.trim().firstOrNull()?.uppercaseChar() ?: '#'
      return if (first in 'A'..'Z') first else '#'
    }
}

data class PackedTile(
  val tile: MetroTile,
  val col: Int,
  val row: Int,
  val colSpan: Int,
  val rowSpan: Int,
)

data class GridLayoutResult(
  val placements: List<PackedTile>,
  val totalRows: Int,
  val columns: Int,
)

/**
 * 2D Metro bin-packer matching Windows Phone Start screen flow.
 * Places tiles left-to-right, top-to-bottom without overlapping.
 */
fun packMetroTiles(tiles: List<MetroTile>, columns: Int): GridLayoutResult {
  if (tiles.isEmpty()) return GridLayoutResult(emptyList(), 0, columns)
  val occupied = mutableListOf<BooleanArray>()

  fun ensureRows(needed: Int) {
    while (occupied.size < needed) {
      occupied.add(BooleanArray(columns))
    }
  }

  fun fits(row: Int, col: Int, w: Int, h: Int): Boolean {
    if (col + w > columns) return false
    ensureRows(row + h)
    for (r in row until row + h) {
      for (c in col until col + w) {
        if (occupied[r][c]) return false
      }
    }
    return true
  }

  fun occupy(row: Int, col: Int, w: Int, h: Int) {
    ensureRows(row + h)
    for (r in row until row + h) {
      for (c in col until col + w) {
        occupied[r][c] = true
      }
    }
  }

  val placements = ArrayList<PackedTile>(tiles.size)
  var maxRow = 0

  for (tile in tiles) {
    val w = tile.size.colUnits.coerceAtMost(columns)
    val h = tile.size.rowUnits
    var placed = false
    var r = 0
    while (!placed) {
      for (c in 0..(columns - w)) {
        if (fits(r, c, w, h)) {
          occupy(r, c, w, h)
          placements.add(PackedTile(tile, c, r, w, h))
          if (r + h > maxRow) maxRow = r + h
          placed = true
          break
        }
      }
      if (!placed) r++
    }
  }

  return GridLayoutResult(placements = placements, totalRows = maxRow, columns = columns)
}
