package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BackgroundMode
import com.example.model.LumiaSettingsState
import com.example.model.MetroTile
import com.example.model.SuperVoocStyle
import com.example.model.TileKind
import com.example.model.TileSize
import com.example.model.TiltIntensity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.lumiaDataStore: DataStore<Preferences> by preferencesDataStore(name = "lumia_theme_prefs")

class LumiaPreferencesRepository(private val context: Context) {

  private object Keys {
    val ACCENT_ID = stringPreferencesKey("accent_id")
    val BACKGROUND_MODE = stringPreferencesKey("background_mode")
    val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    val TILE_OPACITY = floatPreferencesKey("tile_opacity")
    val TILE_GLASS_SHEEN = booleanPreferencesKey("tile_glass_sheen")
    val SHOW_MORE_TILES = booleanPreferencesKey("show_more_tiles")
    val TILT_INTENSITY = stringPreferencesKey("tilt_intensity")
    val LIVE_TILES_ENABLED = booleanPreferencesKey("live_tiles_enabled")
    val SUPERVOOC_AUTO_TRIGGER = booleanPreferencesKey("supervooc_auto_trigger")
    val SUPERVOOC_STYLE = stringPreferencesKey("supervooc_style")
    val SUPERVOOC_WATTAGE = stringPreferencesKey("supervooc_wattage")
    val QUICK_NOTE_TEXT = stringPreferencesKey("quick_note_text")
    val WEATHER_CITY = stringPreferencesKey("weather_city")
    val WEATHER_TEMP_C = intPreferencesKey("weather_temp_c")
    val WEATHER_FAHRENHEIT = booleanPreferencesKey("weather_fahrenheit")
    val CUSTOM_PHOTO_URIS = stringPreferencesKey("custom_photo_uris")
    val TILES_JSON = stringPreferencesKey("tiles_json")
  }

  val settingsFlow: Flow<LumiaSettingsState> =
    context.lumiaDataStore.data.map { prefs -> readSettings(prefs) }

  val tilesFlow: Flow<List<MetroTile>> =
    context.lumiaDataStore.data.map { prefs ->
      val json = prefs[Keys.TILES_JSON]
      if (json.isNullOrBlank()) {
        defaultLumiaTiles()
      } else {
        decodeTiles(json).ifEmpty { defaultLumiaTiles() }
      }
    }

  private fun readSettings(prefs: Preferences): LumiaSettingsState {
    val bgMode =
      prefs[Keys.BACKGROUND_MODE]?.let { runCatching { BackgroundMode.valueOf(it) }.getOrNull() }
        ?: BackgroundMode.PARALLAX_AURORA
    val tilt =
      prefs[Keys.TILT_INTENSITY]?.let { runCatching { TiltIntensity.valueOf(it) }.getOrNull() }
        ?: TiltIntensity.CLASSIC
    val voocStyle =
      prefs[Keys.SUPERVOOC_STYLE]?.let { runCatching { SuperVoocStyle.valueOf(it) }.getOrNull() }
        ?: SuperVoocStyle.EMERALD
    val photosJson = prefs[Keys.CUSTOM_PHOTO_URIS]
    val photoUris =
      if (photosJson.isNullOrBlank()) {
        emptyList()
      } else {
        runCatching {
          val arr = JSONArray(photosJson)
          List(arr.length()) { idx -> arr.getString(idx) }
        }.getOrDefault(emptyList())
      }

    return LumiaSettingsState(
      accentId = prefs[Keys.ACCENT_ID] ?: "cyan",
      backgroundMode = bgMode,
      customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
      tileOpacity = (prefs[Keys.TILE_OPACITY] ?: 0.84f).coerceIn(0.45f, 1.0f),
      tileGlassSheen = prefs[Keys.TILE_GLASS_SHEEN] ?: true,
      showMoreTiles = prefs[Keys.SHOW_MORE_TILES] ?: false,
      tiltIntensity = tilt,
      liveTilesEnabled = prefs[Keys.LIVE_TILES_ENABLED] ?: true,
      superVoocAutoTrigger = prefs[Keys.SUPERVOOC_AUTO_TRIGGER] ?: true,
      superVoocStyle = voocStyle,
      superVoocWattage = prefs[Keys.SUPERVOOC_WATTAGE] ?: "100W",
      quickNoteText =
        prefs[Keys.QUICK_NOTE_TEXT] ?: "Tap to pin a quick Metro note to your Start screen.",
      weatherCity = prefs[Keys.WEATHER_CITY] ?: "Espoo",
      weatherTempC = prefs[Keys.WEATHER_TEMP_C] ?: 14,
      weatherUseFahrenheit = prefs[Keys.WEATHER_FAHRENHEIT] ?: false,
      customPhotoUris = photoUris,
    )
  }

  suspend fun updateSettings(transform: (LumiaSettingsState) -> LumiaSettingsState) {
    context.lumiaDataStore.edit { prefs ->
      val current = readSettings(prefs)
      val next = transform(current)
      prefs[Keys.ACCENT_ID] = next.accentId
      prefs[Keys.BACKGROUND_MODE] = next.backgroundMode.name
      if (next.customWallpaperUri != null) {
        prefs[Keys.CUSTOM_WALLPAPER_URI] = next.customWallpaperUri
      } else {
        prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
      }
      prefs[Keys.TILE_OPACITY] = next.tileOpacity
      prefs[Keys.TILE_GLASS_SHEEN] = next.tileGlassSheen
      prefs[Keys.SHOW_MORE_TILES] = next.showMoreTiles
      prefs[Keys.TILT_INTENSITY] = next.tiltIntensity.name
      prefs[Keys.LIVE_TILES_ENABLED] = next.liveTilesEnabled
      prefs[Keys.SUPERVOOC_AUTO_TRIGGER] = next.superVoocAutoTrigger
      prefs[Keys.SUPERVOOC_STYLE] = next.superVoocStyle.name
      prefs[Keys.SUPERVOOC_WATTAGE] = next.superVoocWattage
      prefs[Keys.QUICK_NOTE_TEXT] = next.quickNoteText
      prefs[Keys.WEATHER_CITY] = next.weatherCity
      prefs[Keys.WEATHER_TEMP_C] = next.weatherTempC
      prefs[Keys.WEATHER_FAHRENHEIT] = next.weatherUseFahrenheit
      prefs[Keys.CUSTOM_PHOTO_URIS] = JSONArray(next.customPhotoUris).toString()
    }
  }

  suspend fun saveTiles(tiles: List<MetroTile>) {
    context.lumiaDataStore.edit { prefs -> prefs[Keys.TILES_JSON] = encodeTiles(tiles) }
  }

  private fun encodeTiles(tiles: List<MetroTile>): String {
    val array = JSONArray()
    for (tile in tiles) {
      val obj =
        JSONObject().apply {
          put("id", tile.id)
          put("title", tile.title)
          put("kind", tile.kind.name)
          put("size", tile.size.name)
          put("badgeCount", tile.badgeCount)
          if (tile.customColorHex != null) put("customColorHex", tile.customColorHex)
          if (tile.packageName != null) put("packageName", tile.packageName)
          if (tile.activityName != null) put("activityName", tile.activityName)
        }
      array.put(obj)
    }
    return array.toString()
  }

  private fun decodeTiles(json: String): List<MetroTile> =
    runCatching {
      val array = JSONArray(json)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val kind =
            runCatching { TileKind.valueOf(obj.getString("kind")) }.getOrNull() ?: continue
          val size =
            runCatching { TileSize.valueOf(obj.getString("size")) }.getOrNull() ?: TileSize.MEDIUM
          add(
            MetroTile(
              id = obj.getString("id"),
              title = obj.getString("title"),
              kind = kind,
              size = size,
              badgeCount = obj.optInt("badgeCount", 0),
              customColorHex =
                if (obj.has("customColorHex")) obj.getLong("customColorHex") else null,
              packageName = if (obj.has("packageName")) obj.getString("packageName") else null,
              activityName = if (obj.has("activityName")) obj.getString("activityName") else null,
            )
          )
        }
      }
    }.getOrDefault(emptyList())

  companion object {
    fun defaultLumiaTiles(): List<MetroTile> =
      listOf(
        MetroTile(id = "tile_phone", title = "Phone", kind = TileKind.PHONE, size = TileSize.SMALL, badgeCount = 2),
        MetroTile(id = "tile_messages", title = "Messaging", kind = TileKind.MESSAGES, size = TileSize.SMALL, badgeCount = 4),
        MetroTile(id = "tile_clock", title = "Clock", kind = TileKind.CLOCK, size = TileSize.SMALL),
        MetroTile(id = "tile_camera", title = "Lumia Camera", kind = TileKind.CAMERA, size = TileSize.SMALL),
        MetroTile(id = "tile_people", title = "People", kind = TileKind.PEOPLE, size = TileSize.MEDIUM),
        MetroTile(id = "tile_weather", title = "Weather", kind = TileKind.WEATHER, size = TileSize.MEDIUM),
        MetroTile(id = "tile_photos", title = "Photos", kind = TileKind.PHOTOS, size = TileSize.WIDE),
        MetroTile(id = "tile_supervooc", title = "SuperVOOC", kind = TileKind.SUPERVOOC, size = TileSize.MEDIUM),
        MetroTile(id = "tile_theme", title = "Theme Studio", kind = TileKind.THEME_STUDIO, size = TileSize.MEDIUM),
        MetroTile(id = "tile_music", title = "MixRadio", kind = TileKind.MUSIC, size = TileSize.WIDE),
        MetroTile(id = "tile_calendar", title = "Calendar", kind = TileKind.CALENDAR, size = TileSize.MEDIUM),
        MetroTile(id = "tile_notes", title = "Metro Notes", kind = TileKind.NOTES, size = TileSize.MEDIUM),
        MetroTile(id = "tile_browser", title = "Browser", kind = TileKind.BROWSER, size = TileSize.SMALL),
        MetroTile(id = "tile_calc", title = "Calculator", kind = TileKind.CALCULATOR, size = TileSize.SMALL),
        MetroTile(id = "tile_torch", title = "Flashlight", kind = TileKind.FLASHLIGHT, size = TileSize.SMALL),
        MetroTile(id = "tile_lock", title = "Lock Screen", kind = TileKind.LOCK_SCREEN, size = TileSize.SMALL),
      )
  }
}
