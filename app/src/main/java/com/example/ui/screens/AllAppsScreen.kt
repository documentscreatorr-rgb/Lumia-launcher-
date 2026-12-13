package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppEntry
import com.example.model.BackgroundMode
import com.example.ui.components.iconForKind
import com.example.ui.theme.findAccentById
import com.example.viewmodel.LumiaUiState
import kotlinx.coroutines.launch

private sealed interface AppListItem {
  data class Header(val letter: Char) : AppListItem
  data class Entry(val app: AppEntry) : AppListItem
}

@Composable
fun AllAppsScreen(
  uiState: LumiaUiState,
  onBackToStart: () -> Unit,
  onAppTap: (AppEntry) -> Unit,
  onPinApp: (AppEntry) -> Unit,
) {
  val settings = uiState.settings
  val accentColor = findAccentById(settings.accentId).color
  val isLightSolid = settings.backgroundMode == BackgroundMode.LIGHT
  val textColor = if (isLightSolid) Color(0xFF111111) else Color.White
  val onAccent = if (accentColor.luminance() > 0.62f) Color(0xFF111111) else Color.White
  val subtleBg =
    if (isLightSolid) Color.Black.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.48f)

  var searchQuery by remember { mutableStateOf("") }
  var showAlphabetOverlay by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  val filteredApps =
    remember(uiState.allApps, searchQuery) {
      if (searchQuery.isBlank()) uiState.allApps
      else uiState.allApps.filter { it.label.contains(searchQuery.trim(), ignoreCase = true) }
    }

  val groupedItems =
    remember(filteredApps) {
      buildList {
        var currentLetter: Char? = null
        filteredApps.forEach { app ->
          if (app.sortLetter != currentLetter) {
            val letter = app.sortLetter
            currentLetter = letter
            add(AppListItem.Header(letter))
          }
          add(AppListItem.Entry(app))
        }
      }
    }

  val availableLetters =
    remember(groupedItems) {
      groupedItems.filterIsInstance<AppListItem.Header>().map { it.letter }.toSet()
    }

  val letterIndexMap =
    remember(groupedItems) {
      buildMap {
        groupedItems.forEachIndexed { idx, item ->
          if (item is AppListItem.Header) put(item.letter, idx)
        }
      }
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(subtleBg)
        .windowInsetsPadding(WindowInsets.statusBars)
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Header & Back Arrow
      Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).padding(top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(CircleShape)
              .border(2.dp, textColor, CircleShape)
              .clickable(onClick = onBackToStart)
              .testTag("back_to_start_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back to Start",
            tint = textColor,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
          text = "apps",
          style = MaterialTheme.typography.displaySmall,
          color = textColor,
        )
      }

      // Metro Search Box
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 760.dp)
            .border(1.5.dp, textColor.copy(alpha = 0.55f))
            .background(if (isLightSolid) Color.White else Color.Black.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.Search,
          contentDescription = "Search apps",
          tint = textColor.copy(alpha = 0.7f),
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
          if (searchQuery.isEmpty()) {
            Text(
              text = "search apps",
              style = MaterialTheme.typography.bodyLarge,
              color = textColor.copy(alpha = 0.5f),
            )
          }
          BasicTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
            cursorBrush = SolidColor(accentColor),
            modifier = Modifier.fillMaxWidth().testTag("apps_search_input"),
          )
        }
        if (searchQuery.isNotEmpty()) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Clear search",
            tint = textColor,
            modifier = Modifier.size(20.dp).clickable { searchQuery = "" },
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Apps List
      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 32.dp),
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 760.dp)
            .weight(1f)
            .windowInsetsPadding(WindowInsets.navigationBars),
      ) {
        items(
          items = groupedItems,
          key = { item ->
            when (item) {
              is AppListItem.Header -> "hdr_${item.letter}"
              is AppListItem.Entry -> item.app.id
            }
          },
          contentType = { item ->
            when (item) {
              is AppListItem.Header -> "header"
              is AppListItem.Entry -> "entry"
            }
          },
        ) { item ->
          when (item) {
            is AppListItem.Header -> {
              Box(
                modifier =
                  Modifier.padding(top = 12.dp, bottom = 6.dp)
                    .size(44.dp)
                    .border(1.5.dp, accentColor)
                    .clickable { showAlphabetOverlay = true }
                    .testTag("letter_header_${item.letter}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = item.letter.lowercaseChar().toString(),
                  style = MaterialTheme.typography.titleLarge,
                  color = accentColor,
                )
              }
            }
            is AppListItem.Entry -> {
              val app = item.app
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { onAppTap(app) }
                    .padding(vertical = 7.dp)
                    .testTag("app_row_${app.id}"),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.size(44.dp)
                      .background(accentColor)
                      .then(
                        if (settings.tileGlassSheen) {
                          Modifier.border(0.5.dp, Color.White.copy(alpha = 0.24f))
                        } else {
                          Modifier
                        }
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  val iconBitmap = app.appIconBitmap
                  if (iconBitmap != null) {
                    Image(
                      bitmap = iconBitmap,
                      contentDescription = app.label,
                      modifier = Modifier.size(30.dp),
                    )
                  } else {
                    Icon(
                      imageVector = iconForKind(app.tileKind),
                      contentDescription = app.label,
                      tint = onAccent,
                      modifier = Modifier.size(24.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                  text = app.label,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                  color = textColor,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = { onPinApp(app) },
                  modifier = Modifier.size(48.dp).testTag("pin_${app.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.PushPin,
                    contentDescription = "Pin ${app.label} to Start",
                    tint = textColor.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Windows Phone A-Z Jump List Overlay
    AnimatedVisibility(
      visible = showAlphabetOverlay,
      enter = fadeIn() + scaleIn(initialScale = 0.92f),
      exit = fadeOut() + scaleOut(targetScale = 0.92f),
    ) {
      val alphabet = remember { listOf('#') + ('A'..'Z').toList() }
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.92f))
            .clickable { showAlphabetOverlay = false }
            .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        LazyVerticalGrid(
          columns = GridCells.Fixed(4),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.widthIn(max = 380.dp),
        ) {
          items(alphabet) { letter ->
            val enabled = availableLetters.contains(letter)
            Box(
              modifier =
                Modifier.size(64.dp)
                  .background(if (enabled) accentColor else Color(0xFF1F1F1F))
                  .clickable(enabled = enabled) {
                    showAlphabetOverlay = false
                    letterIndexMap[letter]?.let { idx ->
                      coroutineScope.launch { listState.animateScrollToItem(idx) }
                    }
                  },
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = letter.lowercaseChar().toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = if (enabled) onAccent else Color(0xFF555555),
              )
            }
          }
        }
      }
    }
  }
}
