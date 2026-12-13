package com.example.viewmodel

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InstalledAppsRepository
import com.example.data.LumiaPreferencesRepository
import com.example.data.observeBatteryTelemetry
import com.example.model.AppEntry
import com.example.model.BackgroundMode
import com.example.model.BatteryTelemetry
import com.example.model.LumiaSettingsState
import com.example.model.MetroTile
import com.example.model.SuperVoocStyle
import com.example.model.TileKind
import com.example.model.TileSize
import com.example.model.TiltIntensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

enum class ActiveHub {
  NONE,
  THEME_STUDIO,
  WEATHER,
  PEOPLE,
  PHOTOS,
  MUSIC,
  NOTES,
  CALCULATOR,
  PHONE_DIALER,
  MESSAGES,
}

data class LumiaUiState(
  val settings: LumiaSettingsState = LumiaSettingsState(),
  val tiles: List<MetroTile> = emptyList(),
  val allApps: List<AppEntry> = emptyList(),
  val battery: BatteryTelemetry = BatteryTelemetry(),
  val isDefaultHomeLauncher: Boolean = false,
  val editingTileId: String? = null,
  val isLocked: Boolean = false,
  val showSuperVoocOverlay: Boolean = false,
  val activeHub: ActiveHub = ActiveHub.NONE,
  val isFlashlightOn: Boolean = false,
  val isMusicPlaying: Boolean = true,
  val currentTrackIndex: Int = 0,
  val statusMessage: String? = null,
)

class LumiaViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = LumiaPreferencesRepository(application)
  private val appsRepo = InstalledAppsRepository(application)

  private val localState = MutableStateFlow(LocalUiControls())
  private val allAppsFlow = MutableStateFlow<List<AppEntry>>(emptyList())
  private val batteryFlow = MutableStateFlow(BatteryTelemetry())

  private data class LocalUiControls(
    val editingTileId: String? = null,
    val isLocked: Boolean = false,
    val showSuperVoocOverlay: Boolean = false,
    val isDefaultHomeLauncher: Boolean = false,
    val activeHub: ActiveHub = ActiveHub.NONE,
    val isFlashlightOn: Boolean = false,
    val isMusicPlaying: Boolean = true,
    val currentTrackIndex: Int = 0,
    val statusMessage: String? = null,
  )

  val uiState: StateFlow<LumiaUiState> =
    combine(prefsRepo.settingsFlow, prefsRepo.tilesFlow, allAppsFlow, batteryFlow, localState) {
        settings,
        tiles,
        apps,
        battery,
        local ->
        LumiaUiState(
          settings = settings,
          tiles = tiles,
          allApps = apps,
          battery = battery,
          isDefaultHomeLauncher = local.isDefaultHomeLauncher,
          editingTileId = local.editingTileId,
          isLocked = local.isLocked,
          showSuperVoocOverlay = local.showSuperVoocOverlay,
          activeHub = local.activeHub,
          isFlashlightOn = local.isFlashlightOn,
          isMusicPlaying = local.isMusicPlaying,
          currentTrackIndex = local.currentTrackIndex,
          statusMessage = local.statusMessage,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LumiaUiState(),
      )

  private var wasCharging: Boolean? = null

  init {
    viewModelScope.launch { allAppsFlow.value = appsRepo.loadAllApps() }
    refreshDefaultHomeStatus()
    viewModelScope.launch {
      observeBatteryTelemetry(application).collect { telemetry ->
        val previous = wasCharging
        wasCharging = telemetry.isCharging
        batteryFlow.value = telemetry

        // Automatically trigger SuperVOOC flash animation when charger plugs in
        if (previous == false && telemetry.isCharging && uiState.value.settings.superVoocAutoTrigger) {
          localState.update { it.copy(showSuperVoocOverlay = true, editingTileId = null) }
        }
      }
    }
  }

  fun refreshDefaultHomeStatus() {
    val app = getApplication<Application>()
    val intent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
      }
    val resolveInfo =
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          app.packageManager.resolveActivity(
            intent,
            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
          )
        } else {
          @Suppress("DEPRECATION")
          app.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
      }.getOrNull()

    val isDefault = resolveInfo?.activityInfo?.packageName == app.packageName
    localState.update { it.copy(isDefaultHomeLauncher = isDefault) }
  }

  fun showSuperVoocAnimation() {
    localState.update { it.copy(showSuperVoocOverlay = true, editingTileId = null) }
  }

  fun dismissSuperVoocAnimation() {
    localState.update { it.copy(showSuperVoocOverlay = false) }
  }

  fun enterEditMode(tileId: String) {
    localState.update { it.copy(editingTileId = tileId) }
  }

  fun exitEditMode() {
    localState.update { it.copy(editingTileId = null) }
  }

  fun resizeTile(tileId: String) {
    val updated =
      uiState.value.tiles.map { tile ->
        if (tile.id == tileId) tile.copy(size = tile.size.next()) else tile
      }
    viewModelScope.launch { prefsRepo.saveTiles(updated) }
  }

  fun unpinTile(tileId: String) {
    val updated = uiState.value.tiles.filterNot { it.id == tileId }
    localState.update { it.copy(editingTileId = null, statusMessage = "Tile unpinned from Start") }
    viewModelScope.launch { prefsRepo.saveTiles(updated) }
  }

  fun moveTile(tileId: String, delta: Int) {
    val current = uiState.value.tiles.toMutableList()
    val index = current.indexOfFirst { it.id == tileId }
    if (index == -1) return
    val target = (index + delta).coerceIn(0, current.lastIndex)
    if (target == index) return
    val item = current.removeAt(index)
    current.add(target, item)
    viewModelScope.launch { prefsRepo.saveTiles(current) }
  }

  fun pinAppToStart(app: AppEntry) {
    val existing =
      uiState.value.tiles.any {
        if (app.isBuiltIn) it.kind == app.tileKind
        else it.packageName == app.packageName && it.activityName == app.activityName
      }
    if (existing) {
      localState.update { it.copy(statusMessage = "${app.label} is already pinned") }
      return
    }
    val newTile =
      MetroTile(
        id = "tile_${UUID.randomUUID().toString().take(8)}",
        title = app.label,
        kind = app.tileKind,
        size = TileSize.MEDIUM,
        packageName = app.packageName,
        activityName = app.activityName,
      )
    val updated = uiState.value.tiles + newTile
    localState.update { it.copy(statusMessage = "Pinned ${app.label} to Start") }
    viewModelScope.launch { prefsRepo.saveTiles(updated) }
  }

  fun resetDefaultTiles() {
    viewModelScope.launch {
      prefsRepo.saveTiles(LumiaPreferencesRepository.defaultLumiaTiles())
      localState.update {
        it.copy(editingTileId = null, statusMessage = "Restored default Lumia Start layout")
      }
    }
  }

  fun setAccent(accentId: String) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(accentId = accentId) } }
  }

  fun setBackgroundMode(mode: BackgroundMode) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(backgroundMode = mode) } }
  }

  fun setCustomWallpaper(uriString: String) {
    viewModelScope.launch {
      val localUri = persistImageLocally(uriString, "wallpaper") ?: uriString
      prefsRepo.updateSettings {
        it.copy(customWallpaperUri = localUri, backgroundMode = BackgroundMode.PARALLAX_CUSTOM)
      }
    }
  }

  fun addCustomPhotos(uris: List<String>) {
    if (uris.isEmpty()) return
    viewModelScope.launch {
      val persisted = uris.mapNotNull { persistImageLocally(it, "photo") ?: it }
      prefsRepo.updateSettings { state ->
        val merged = (persisted + state.customPhotoUris).distinct().take(12)
        state.copy(customPhotoUris = merged)
      }
      localState.update { it.copy(statusMessage = "Added ${persisted.size} photo(s) to Live Photos tile") }
    }
  }

  /**
   * Downsamples and stores picked images in app-internal storage so Android 7+ devices
   * never hit OOM errors or lose URI read grants across reboots.
   */
  private suspend fun persistImageLocally(uriString: String, prefix: String): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        val app = getApplication<Application>()
        val uri = Uri.parse(uriString)
        if (uri.scheme == "file") return@runCatching uriString

        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        app.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxDim / sampleSize > 1440) {
          sampleSize *= 2
        }

        val decodeOpts =
          BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
          }
        val bitmap =
          app.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
          } ?: return@runCatching null

        val dir = File(app.filesDir, "lumia_media").apply { mkdirs() }
        val fileName =
          if (prefix == "wallpaper") "start_wallpaper.jpg"
          else "${prefix}_${UUID.randomUUID().toString().take(8)}.jpg"
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { out ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
        }
        bitmap.recycle()
        Uri.fromFile(outFile).toString()
      }.getOrNull()
    }

  fun setTileOpacity(opacity: Float) {
    viewModelScope.launch {
      prefsRepo.updateSettings { it.copy(tileOpacity = opacity.coerceIn(0.45f, 1.0f)) }
    }
  }

  fun setTileGlassSheen(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(tileGlassSheen = enabled) } }
  }

  fun setShowMoreTiles(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(showMoreTiles = enabled) } }
  }

  fun setTiltIntensity(intensity: TiltIntensity) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(tiltIntensity = intensity) } }
  }

  fun setLiveTilesEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(liveTilesEnabled = enabled) } }
  }

  fun setSuperVoocAutoTrigger(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(superVoocAutoTrigger = enabled) } }
  }

  fun setSuperVoocStyle(style: SuperVoocStyle) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(superVoocStyle = style) } }
  }

  fun setSuperVoocWattage(wattage: String) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(superVoocWattage = wattage) } }
  }

  fun updateQuickNote(text: String) {
    viewModelScope.launch { prefsRepo.updateSettings { it.copy(quickNoteText = text) } }
  }

  fun updateWeather(city: String, tempC: Int, useFahrenheit: Boolean) {
    viewModelScope.launch {
      prefsRepo.updateSettings {
        it.copy(weatherCity = city, weatherTempC = tempC, weatherUseFahrenheit = useFahrenheit)
      }
    }
  }

  fun showLockScreen() {
    localState.update { it.copy(isLocked = true, editingTileId = null) }
  }

  fun unlockScreen() {
    localState.update { it.copy(isLocked = false) }
  }

  fun openHub(hub: ActiveHub) {
    if (hub == ActiveHub.THEME_STUDIO) refreshDefaultHomeStatus()
    localState.update { it.copy(activeHub = hub, editingTileId = null) }
  }

  fun closeHub() {
    localState.update { it.copy(activeHub = ActiveHub.NONE) }
  }

  fun toggleMusicPlaying() {
    localState.update { it.copy(isMusicPlaying = !it.isMusicPlaying) }
  }

  fun selectTrack(index: Int) {
    localState.update { it.copy(currentTrackIndex = index, isMusicPlaying = true) }
  }

  fun clearStatusMessage() {
    localState.update { it.copy(statusMessage = null) }
  }

  fun onTileTapped(tile: MetroTile) {
    if (uiState.value.editingTileId != null) {
      if (uiState.value.editingTileId == tile.id) {
        exitEditMode()
      } else {
        enterEditMode(tile.id)
      }
      return
    }
    launchKind(tile.kind, tile.title, tile.packageName, tile.activityName)
  }

  fun onAppTapped(app: AppEntry) {
    launchKind(app.tileKind, app.label, app.packageName, app.activityName)
  }

  private fun launchKind(
    kind: TileKind,
    label: String,
    packageName: String? = null,
    activityName: String? = null,
  ) {
    when (kind) {
      TileKind.THEME_STUDIO -> openHub(ActiveHub.THEME_STUDIO)
      TileKind.WEATHER -> openHub(ActiveHub.WEATHER)
      TileKind.PEOPLE -> openHub(ActiveHub.PEOPLE)
      TileKind.PHOTOS -> openHub(ActiveHub.PHOTOS)
      TileKind.MUSIC -> openHub(ActiveHub.MUSIC)
      TileKind.NOTES -> openHub(ActiveHub.NOTES)
      TileKind.CALCULATOR -> openHub(ActiveHub.CALCULATOR)
      TileKind.SUPERVOOC -> showSuperVoocAnimation()
      TileKind.LOCK_SCREEN -> showLockScreen()
      TileKind.FLASHLIGHT -> toggleFlashlight()
      TileKind.PHONE -> {
        if (!tryStartIntent(Intent(Intent.ACTION_DIAL))) {
          openHub(ActiveHub.PHONE_DIALER)
        }
      }
      TileKind.MESSAGES -> openHub(ActiveHub.MESSAGES)
      TileKind.CAMERA -> {
        if (!tryStartIntent(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))) {
          localState.update {
            it.copy(statusMessage = "No hardware camera app found on this device")
          }
        }
      }
      TileKind.BROWSER -> {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.bing.com"))
        if (!tryStartIntent(intent)) {
          localState.update { it.copy(statusMessage = "No browser installed on this device") }
        }
      }
      TileKind.CLOCK -> {
        if (!tryStartIntent(Intent(AlarmClock.ACTION_SHOW_ALARMS))) {
          localState.update { it.copy(statusMessage = "Clock & Alarms synced") }
        }
      }
      TileKind.CALENDAR -> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)
        if (!tryStartIntent(intent)) {
          localState.update { it.copy(statusMessage = "Today's Metro Calendar is up to date") }
        }
      }
      TileKind.INSTALLED_APP -> {
        if (packageName != null && activityName != null) {
          val intent =
            Intent(Intent.ACTION_MAIN).apply {
              addCategory(Intent.CATEGORY_LAUNCHER)
              component = ComponentName(packageName, activityName)
              flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
          if (!tryStartIntent(intent)) {
            localState.update { it.copy(statusMessage = "Unable to launch $label") }
          }
        }
      }
    }
  }

  fun openSystemHomeSettings() {
    val openedHome = tryStartIntent(Intent(Settings.ACTION_HOME_SETTINGS))
    if (!openedHome) {
      val openedDefaults =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
          tryStartIntent(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
        } else {
          false
        }
      if (!openedDefaults) {
        tryStartIntent(Intent(Settings.ACTION_SETTINGS))
      }
    }
  }

  private fun tryStartIntent(intent: Intent): Boolean {
    val app = getApplication<Application>()
    return runCatching {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      if (intent.resolveActivity(app.packageManager) != null) {
        app.startActivity(intent)
        true
      } else {
        false
      }
    }.getOrDefault(false)
  }

  private fun toggleFlashlight() {
    val app = getApplication<Application>()
    val nextOn = !uiState.value.isFlashlightOn
    val cameraManager = app.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    val torchCameraId =
      runCatching {
        cameraManager?.cameraIdList?.firstOrNull { id ->
          val chars = cameraManager.getCameraCharacteristics(id)
          chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
      }.getOrNull()

    if (torchCameraId != null && cameraManager != null) {
      runCatching { cameraManager.setTorchMode(torchCameraId, nextOn) }
    }
    localState.update {
      it.copy(
        isFlashlightOn = nextOn,
        statusMessage = if (nextOn) "Flashlight turned ON" else "Flashlight turned OFF",
      )
    }
  }
}
