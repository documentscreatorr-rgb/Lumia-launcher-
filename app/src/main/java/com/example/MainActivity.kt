package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.BackgroundMode
import com.example.ui.screens.AllAppsScreen
import com.example.ui.screens.CalculatorHub
import com.example.ui.screens.LockScreenOverlay
import com.example.ui.screens.LumiaMixTracks
import com.example.ui.screens.LumiaParallaxBackground
import com.example.ui.screens.MessagesHub
import com.example.ui.screens.MusicHub
import com.example.ui.screens.NotesHub
import com.example.ui.screens.PeopleHub
import com.example.ui.screens.PhoneDialerHub
import com.example.ui.screens.PhotosHub
import com.example.ui.screens.StartScreen
import com.example.ui.screens.SuperVoocChargingOverlay
import com.example.ui.screens.ThemeStudioHub
import com.example.ui.screens.WeatherHub
import com.example.ui.theme.LumiaTheme
import com.example.ui.theme.findAccentById
import com.example.viewmodel.ActiveHub
import com.example.viewmodel.LumiaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { LumiaApp() }
  }
}

@Composable
fun LumiaApp(viewModel: LumiaViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val settings = uiState.settings
  val accentColor = findAccentById(settings.accentId).color
  val isDark = settings.backgroundMode != BackgroundMode.LIGHT

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    viewModel.refreshDefaultHomeStatus()
  }

  LumiaTheme(darkTheme = isDark, accentColor = accentColor) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val startScrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.statusMessage) {
      if (uiState.statusMessage != null) {
        delay(2200L)
        viewModel.clearStatusMessage()
      }
    }

    val onStartRoot =
      pagerState.currentPage == 0 &&
        uiState.editingTileId == null &&
        uiState.activeHub == ActiveHub.NONE &&
        !uiState.isLocked &&
        !uiState.showSuperVoocOverlay

    BackHandler(
      enabled =
        uiState.editingTileId != null &&
          uiState.activeHub == ActiveHub.NONE &&
          !uiState.isLocked &&
          !uiState.showSuperVoocOverlay
    ) {
      viewModel.exitEditMode()
    }

    BackHandler(
      enabled =
        pagerState.currentPage == 1 &&
          uiState.activeHub == ActiveHub.NONE &&
          !uiState.isLocked &&
          !uiState.showSuperVoocOverlay
    ) {
      coroutineScope.launch { pagerState.animateScrollToPage(0) }
    }

    // When acting as the device's default Home Launcher, Back returns to the top of Start instead of exiting
    BackHandler(enabled = uiState.isDefaultHomeLauncher && onStartRoot) {
      if (startScrollState.value > 0) {
        coroutineScope.launch { startScrollState.animateScrollTo(0) }
      }
    }

    val currentTrack =
      LumiaMixTracks[uiState.currentTrackIndex.coerceIn(0, LumiaMixTracks.lastIndex)]

    Box(modifier = Modifier.fillMaxSize()) {
      // Zero-recomposition GPU parallax wallpaper shared behind Start Screen and All Apps
      LumiaParallaxBackground(
        settings = settings,
        scrollOffsetProvider = {
          startScrollState.value.toFloat() +
            (pagerState.currentPage * 140f) +
            (pagerState.currentPageOffsetFraction * 140f)
        },
      )

      // 2-Page Windows Phone Start <-> All Apps Horizontal Panorama
      HorizontalPager(
        state = pagerState,
        userScrollEnabled =
          uiState.editingTileId == null &&
            uiState.activeHub == ActiveHub.NONE &&
            !uiState.isLocked &&
            !uiState.showSuperVoocOverlay,
        modifier = Modifier.fillMaxSize(),
      ) { page ->
        when (page) {
          0 ->
            StartScreen(
              uiState = uiState,
              scrollState = startScrollState,
              trackTitle = currentTrack.title,
              trackArtist = currentTrack.artist,
              onTileTap = viewModel::onTileTapped,
              onTileLongPress = viewModel::enterEditMode,
              onExitEditMode = viewModel::exitEditMode,
              onResizeTile = viewModel::resizeTile,
              onUnpinTile = viewModel::unpinTile,
              onMoveTile = viewModel::moveTile,
              onOpenAllApps = { coroutineScope.launch { pagerState.animateScrollToPage(1) } },
              onOpenHub = viewModel::openHub,
              onShowLockScreen = viewModel::showLockScreen,
              onShowSuperVooc = viewModel::showSuperVoocAnimation,
            )
          1 ->
            AllAppsScreen(
              uiState = uiState,
              onBackToStart = { coroutineScope.launch { pagerState.animateScrollToPage(0) } },
              onAppTap = viewModel::onAppTapped,
              onPinApp = { app ->
                viewModel.pinAppToStart(app)
                coroutineScope.launch { pagerState.animateScrollToPage(0) }
              },
            )
        }
      }

      // Active Metro Hub (Theme Studio, Weather, Photos, People, Music, Notes, Calculator, Dialer, Messages)
      AnimatedContent(
        targetState = uiState.activeHub,
        transitionSpec = {
          (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(220))) togetherWith
            (slideOutHorizontally(tween(200)) { -it / 4 } + fadeOut(tween(180)))
        },
        label = "activeMetroHub",
      ) { hub ->
        when (hub) {
          ActiveHub.NONE -> Unit
          ActiveHub.THEME_STUDIO ->
            ThemeStudioHub(
              settings = settings,
              battery = uiState.battery,
              isDefaultHomeLauncher = uiState.isDefaultHomeLauncher,
              onClose = viewModel::closeHub,
              onSelectAccent = viewModel::setAccent,
              onSelectBackgroundMode = viewModel::setBackgroundMode,
              onPickWallpaperUri = viewModel::setCustomWallpaper,
              onChangeTileOpacity = viewModel::setTileOpacity,
              onToggleGlassSheen = viewModel::setTileGlassSheen,
              onToggleMoreTiles = viewModel::setShowMoreTiles,
              onSelectTiltIntensity = viewModel::setTiltIntensity,
              onToggleLiveTiles = viewModel::setLiveTilesEnabled,
              onToggleSuperVoocAuto = viewModel::setSuperVoocAutoTrigger,
              onSelectSuperVoocStyle = viewModel::setSuperVoocStyle,
              onSelectSuperVoocWattage = viewModel::setSuperVoocWattage,
              onPreviewSuperVooc = {
                viewModel.closeHub()
                viewModel.showSuperVoocAnimation()
              },
              onResetDefaultTiles = viewModel::resetDefaultTiles,
              onPreviewLockScreen = {
                viewModel.closeHub()
                viewModel.showLockScreen()
              },
              onOpenSystemHomeSettings = viewModel::openSystemHomeSettings,
            )
          ActiveHub.WEATHER ->
            WeatherHub(
              settings = settings,
              onClose = viewModel::closeHub,
              onUpdateWeather = viewModel::updateWeather,
            )
          ActiveHub.PHOTOS ->
            PhotosHub(
              settings = settings,
              onClose = viewModel::closeHub,
              onAddPhotos = viewModel::addCustomPhotos,
              onSetWallpaper = { uri ->
                viewModel.setCustomWallpaper(uri)
                viewModel.closeHub()
              },
            )
          ActiveHub.PEOPLE -> PeopleHub(settings = settings, onClose = viewModel::closeHub)
          ActiveHub.MUSIC ->
            MusicHub(
              settings = settings,
              isPlaying = uiState.isMusicPlaying,
              currentTrackIndex = uiState.currentTrackIndex,
              onTogglePlay = viewModel::toggleMusicPlaying,
              onSelectTrack = viewModel::selectTrack,
              onClose = viewModel::closeHub,
            )
          ActiveHub.NOTES ->
            NotesHub(
              settings = settings,
              onSaveNote = viewModel::updateQuickNote,
              onClose = viewModel::closeHub,
            )
          ActiveHub.CALCULATOR -> CalculatorHub(settings = settings, onClose = viewModel::closeHub)
          ActiveHub.PHONE_DIALER -> PhoneDialerHub(settings = settings, onClose = viewModel::closeHub)
          ActiveHub.MESSAGES -> MessagesHub(settings = settings, onClose = viewModel::closeHub)
        }
      }

      // Windows Phone / Lumia Interactive Lock Screen Overlay
      AnimatedVisibility(
        visible = uiState.isLocked,
        enter = slideInVertically(tween(280)) { -it } + fadeIn(tween(220)),
        exit = slideOutVertically(tween(260)) { -it } + fadeOut(tween(200)),
      ) {
        BackHandler(enabled = !uiState.showSuperVoocOverlay, onBack = viewModel::unlockScreen)
        LockScreenOverlay(
          settings = settings,
          battery = uiState.battery,
          onUnlock = viewModel::unlockScreen,
          onShowSuperVooc = viewModel::showSuperVoocAnimation,
        )
      }

      // SuperVOOC Flash Charge Full-Screen Overlay
      AnimatedVisibility(
        visible = uiState.showSuperVoocOverlay,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(220)),
      ) {
        SuperVoocChargingOverlay(
          battery = uiState.battery,
          settings = settings,
          onSelectStyle = viewModel::setSuperVoocStyle,
          onSelectWattage = viewModel::setSuperVoocWattage,
          onDismiss = viewModel::dismissSuperVoocAnimation,
        )
      }

      // Windows Phone Top Metro Toast Banner
      AnimatedVisibility(
        visible = uiState.statusMessage != null,
        enter = slideInVertically(tween(220)) { -it } + fadeIn(),
        exit = slideOutVertically(tween(200)) { -it } + fadeOut(),
        modifier = Modifier.align(Alignment.TopCenter),
      ) {
        val toastTextColor = if (accentColor.luminance() > 0.62f) Color(0xFF111111) else Color.White
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .background(accentColor)
              .windowInsetsPadding(WindowInsets.statusBars)
              .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
          Text(
            text = uiState.statusMessage.orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            color = toastTextColor,
          )
        }
      }
    }
  }
}
