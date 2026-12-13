package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BackgroundMode
import com.example.model.LumiaSettingsState
import com.example.ui.theme.findAccentById

data class MixTrack(val title: String, val artist: String, val duration: String)

val LumiaMixTracks =
  listOf(
    MixTrack("Cyan Horizon", "Nordic Synth", "3:42"),
    MixTrack("Metro Glass", "ClearBlack", "4:15"),
    MixTrack("PureView Rain", "Espoo Echoes", "3:18"),
    MixTrack("Midnight Tile", "Helsinki Drive", "5:04"),
  )

@Composable
private fun MetroHubScaffold(
  category: String,
  title: String,
  settings: LumiaSettingsState,
  onClose: () -> Unit,
  content: @Composable (fg: Color, surfaceBg: Color, accent: Color, onAccent: Color) -> Unit,
) {
  BackHandler(onBack = onClose)

  val accent = findAccentById(settings.accentId).color
  val onAccent = if (accent.luminance() > 0.62f) Color(0xFF111111) else Color.White
  val isLight = settings.backgroundMode == BackgroundMode.LIGHT
  val bg = if (isLight) Color.White else Color.Black
  val fg = if (isLight) Color(0xFF111111) else Color.White
  val surfaceBg = if (isLight) Color(0xFFF0F0F0) else Color(0xFF161616)

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(bg)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 760.dp)
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onClose, modifier = Modifier.size(48.dp).testTag("hub_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = fg,
          )
        }
        Text(
          text = category.uppercase(),
          style = MaterialTheme.typography.labelLarge,
          color = fg.copy(alpha = 0.7f),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.displaySmall,
        color = fg,
        modifier = Modifier.padding(bottom = 18.dp),
      )
      content(fg, surfaceBg, accent, onAccent)
    }
  }
}

@Composable
fun WeatherHub(
  settings: LumiaSettingsState,
  onClose: () -> Unit,
  onUpdateWeather: (city: String, tempC: Int, useFahrenheit: Boolean) -> Unit,
) {
  var cityInput by remember(settings.weatherCity) { mutableStateOf(settings.weatherCity) }
  var useF by remember(settings.weatherUseFahrenheit) { mutableStateOf(settings.weatherUseFahrenheit) }

  MetroHubScaffold("weather hub", settings.weatherCity.lowercase(), settings, onClose) { fg, surfaceBg, accent, onAccent ->
    val displayTemp = if (useF) (settings.weatherTempC * 9 / 5) + 32 else settings.weatherTempC
    val unit = if (useF) "°F" else "°C"

    Row(
      modifier = Modifier.fillMaxWidth().background(accent).padding(20.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "$displayTemp$unit",
          style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Light),
          color = onAccent,
        )
        Text("Mostly Clear • Humidity 52%", style = MaterialTheme.typography.bodyLarge, color = onAccent)
      }
      Icon(
        imageVector = Icons.Filled.WbSunny,
        contentDescription = null,
        tint = onAccent,
        modifier = Modifier.size(56.dp),
      )
    }

    Spacer(modifier = Modifier.height(16.dp))
    Row(
      modifier = Modifier.fillMaxWidth().background(surfaceBg).padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Use Fahrenheit (°F)", style = MaterialTheme.typography.titleMedium, color = fg)
      Switch(
        checked = useF,
        onCheckedChange = {
          useF = it
          onUpdateWeather(cityInput, settings.weatherTempC, it)
        },
        colors = SwitchDefaults.colors(checkedTrackColor = accent),
      )
    }

    Spacer(modifier = Modifier.height(12.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = cityInput,
        onValueChange = { cityInput = it },
        label = { Text("City on Live Tile") },
        singleLine = true,
        shape = RectangleShape,
        modifier = Modifier.weight(1f),
      )
      Button(
        onClick = { onUpdateWeather(cityInput.ifBlank { "Espoo" }, settings.weatherTempC, useF) },
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
        modifier = Modifier.height(52.dp),
      ) {
        Text("save")
      }
    }

    Spacer(modifier = Modifier.height(18.dp))
    Text("5-day forecast", style = MaterialTheme.typography.titleLarge, color = fg)
    Spacer(modifier = Modifier.height(10.dp))
    listOf("Sunday" to 15, "Monday" to 12, "Tuesday" to 16, "Wednesday" to 18, "Thursday" to 13).forEach { (day, tempC) ->
      val t = if (useF) (tempC * 9 / 5) + 32 else tempC
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(surfaceBg)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(day, style = MaterialTheme.typography.titleMedium, color = fg)
        Text("$t$unit", style = MaterialTheme.typography.titleMedium, color = accent)
      }
    }
  }
}

@Composable
fun PhotosHub(
  settings: LumiaSettingsState,
  onClose: () -> Unit,
  onAddPhotos: (List<String>) -> Unit,
  onSetWallpaper: (String) -> Unit,
) {
  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(6)) { uris ->
      if (uris.isNotEmpty()) {
        onAddPhotos(uris.map { it.toString() })
      }
    }

  MetroHubScaffold("photos hub", "camera roll", settings, onClose) { fg, _, accent, onAccent ->
    Button(
      onClick = {
        photoPicker.launch(
          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
      },
      shape = RectangleShape,
      colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
      modifier = Modifier.fillMaxWidth().height(50.dp),
    ) {
      Icon(imageVector = Icons.Filled.AddPhotoAlternate, contentDescription = null)
      Spacer(modifier = Modifier.width(8.dp))
      Text("add photos to live tile")
    }

    Spacer(modifier = Modifier.height(16.dp))
    Text("Bundled Lumia gallery", style = MaterialTheme.typography.titleMedium, color = fg.copy(alpha = 0.75f))
    Spacer(modifier = Modifier.height(8.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_photo_tile_1_1797125703575),
        contentDescription = "Nordic fjord",
        contentScale = ContentScale.Crop,
        modifier = Modifier.weight(1f).aspectRatio(4f / 3f),
      )
      Image(
        painter = painterResource(id = R.drawable.img_photo_tile_2_1797125704160),
        contentDescription = "Urban sunset",
        contentScale = ContentScale.Crop,
        modifier = Modifier.weight(1f).aspectRatio(4f / 3f),
      )
    }

    if (settings.customPhotoUris.isNotEmpty()) {
      Spacer(modifier = Modifier.height(16.dp))
      Text("Your selected photos (tap to set as Start wallpaper)", style = MaterialTheme.typography.titleMedium, color = fg.copy(alpha = 0.75f))
      Spacer(modifier = Modifier.height(8.dp))
      settings.customPhotoUris.chunked(2).forEach { pair ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        ) {
          pair.forEach { uri ->
            AsyncImage(
              model = uri,
              contentDescription = "User photo",
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.weight(1f)
                  .aspectRatio(1f)
                  .clickable { onSetWallpaper(uri) },
            )
          }
          if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
fun PeopleHub(settings: LumiaSettingsState, onClose: () -> Unit) {
  val context = LocalContext.current
  val contacts =
    listOf(
      Triple("Aino Lindqvist", "At the Nokia campus", Color(0xFF1BA1E2)),
      Triple("Mikko Korhonen", "Available on Lumia", Color(0xFF00ABA9)),
      Triple("Sofia Ojala", "Testing PureView shots", Color(0xFFD80073)),
      Triple("Jonas Dahl", "Coffee at 4?", Color(0xFFFA6800)),
      Triple("Elena Rossi", "Listening to MixRadio", Color(0xFF6A00FF)),
    )

  MetroHubScaffold("people hub", "contacts", settings, onClose) { fg, surfaceBg, _, _ ->
    contacts.forEach { (name, status, badgeColor) ->
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(vertical = 5.dp)
            .background(surfaceBg)
            .clickable {
              runCatching {
                context.startActivity(
                  Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
              }
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier.size(48.dp).background(badgeColor),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = name.split(" ").mapNotNull { it.firstOrNull() }.joinToString(""),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(name, style = MaterialTheme.typography.titleMedium, color = fg)
          Text(status, style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
        }
        Icon(
          imageVector = Icons.Filled.Call,
          contentDescription = "Call $name",
          tint = badgeColor,
        )
      }
    }
  }
}

@Composable
fun MusicHub(
  settings: LumiaSettingsState,
  isPlaying: Boolean,
  currentTrackIndex: Int,
  onTogglePlay: () -> Unit,
  onSelectTrack: (Int) -> Unit,
  onClose: () -> Unit,
) {
  MetroHubScaffold("mixradio", "now playing", settings, onClose) { fg, surfaceBg, accent, onAccent ->
    val current = LumiaMixTracks[currentTrackIndex.coerceIn(0, LumiaMixTracks.lastIndex)]
    Column(modifier = Modifier.fillMaxWidth().background(accent).padding(20.dp)) {
      Text(current.title, style = MaterialTheme.typography.headlineLarge, color = onAccent)
      Text("${current.artist} • ${current.duration}", style = MaterialTheme.typography.bodyLarge, color = onAccent.copy(alpha = 0.85f))
      Spacer(modifier = Modifier.height(16.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { onSelectTrack((currentTrackIndex - 1 + LumiaMixTracks.size) % LumiaMixTracks.size) },
          modifier = Modifier.size(48.dp).border(1.5.dp, onAccent),
        ) {
          Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous track", tint = onAccent)
        }
        IconButton(
          onClick = onTogglePlay,
          modifier = Modifier.size(56.dp).background(onAccent),
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = accent,
          )
        }
        IconButton(
          onClick = { onSelectTrack((currentTrackIndex + 1) % LumiaMixTracks.size) },
          modifier = Modifier.size(48.dp).border(1.5.dp, onAccent),
        ) {
          Icon(Icons.Filled.SkipNext, contentDescription = "Next track", tint = onAccent)
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
    LumiaMixTracks.forEachIndexed { idx, track ->
      val active = idx == currentTrackIndex
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(if (active) accent.copy(alpha = 0.25f) else surfaceBg)
            .clickable { onSelectTrack(idx) }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(track.title, style = MaterialTheme.typography.titleMedium, color = fg)
          Text(track.artist, style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
        }
        Text(track.duration, style = MaterialTheme.typography.bodyMedium, color = accent)
      }
    }
  }
}

@Composable
fun NotesHub(
  settings: LumiaSettingsState,
  onSaveNote: (String) -> Unit,
  onClose: () -> Unit,
) {
  var note by remember(settings.quickNoteText) { mutableStateOf(settings.quickNoteText) }

  MetroHubScaffold("metro notes", "live tile note", settings, onClose) { fg, _, accent, onAccent ->
    OutlinedTextField(
      value = note,
      onValueChange = { note = it },
      label = { Text("Text displayed on your Start Screen tile") },
      shape = RectangleShape,
      minLines = 5,
      modifier = Modifier.fillMaxWidth().testTag("metro_note_input"),
    )
    Spacer(modifier = Modifier.height(14.dp))
    Button(
      onClick = {
        onSaveNote(note.ifBlank { "Tap to pin a quick Metro note to your Start screen." })
        onClose()
      },
      shape = RectangleShape,
      colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
      modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_note_button"),
    ) {
      Text("pin note to live tile")
    }
  }
}

@Composable
fun CalculatorHub(settings: LumiaSettingsState, onClose: () -> Unit) {
  var display by remember { mutableStateOf("0") }
  var pendingOp by remember { mutableStateOf<Char?>(null) }
  var storedValue by remember { mutableStateOf<Double?>(null) }
  var clearNext by remember { mutableStateOf(false) }

  fun pressDigit(d: String) {
    if (clearNext || display == "0") {
      display = if (d == ".") "0." else d
      clearNext = false
    } else if (d != "." || !display.contains('.')) {
      display += d
    }
  }

  fun evaluate() {
    val a = storedValue ?: return
    val b = display.toDoubleOrNull() ?: return
    val result =
      when (pendingOp) {
        '+' -> a + b
        '-' -> a - b
        '×' -> a * b
        '÷' -> if (b != 0.0) a / b else Double.NaN
        else -> b
      }
    display =
      if (result.isNaN()) "Error"
      else if (result % 1.0 == 0.0) result.toLong().toString()
      else "%.4f".format(result).trimEnd('0').trimEnd('.')
    storedValue = result
    clearNext = true
  }

  fun pressOp(op: Char) {
    if (storedValue != null && !clearNext) evaluate()
    storedValue = display.toDoubleOrNull()
    pendingOp = op
    clearNext = true
  }

  MetroHubScaffold("utilities", "calculator", settings, onClose) { fg, surfaceBg, accent, onAccent ->
    Box(
      modifier = Modifier.fillMaxWidth().background(surfaceBg).padding(20.dp),
      contentAlignment = Alignment.CenterEnd,
    ) {
      Text(
        text = display,
        style = MaterialTheme.typography.displayMedium.copy(fontSize = 48.sp),
        color = fg,
        maxLines = 1,
      )
    }
    Spacer(modifier = Modifier.height(10.dp))

    val rows =
      listOf(
        listOf("C", "÷", "×", "⌫"),
        listOf("7", "8", "9", "-"),
        listOf("4", "5", "6", "+"),
        listOf("1", "2", "3", "="),
        listOf("0", ".", "", ""),
      )
    rows.forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        row.forEach { key ->
          if (key.isEmpty()) {
            Spacer(modifier = Modifier.weight(1f))
          } else {
            val isOp = key in listOf("÷", "×", "-", "+", "=")
            val bgKey =
              when {
                key == "=" -> accent
                isOp -> accent.copy(alpha = 0.25f)
                else -> surfaceBg
              }
            val fgKey = if (key == "=") onAccent else fg
            Box(
              modifier =
                Modifier.weight(1f)
                  .height(64.dp)
                  .background(bgKey)
                  .clickable {
                    when (key) {
                      "C" -> {
                        display = "0"
                        storedValue = null
                        pendingOp = null
                        clearNext = false
                      }
                      "⌫" -> {
                        display = if (display.length > 1) display.dropLast(1) else "0"
                      }
                      "÷", "×", "-", "+" -> pressOp(key.first())
                      "=" -> {
                        evaluate()
                        pendingOp = null
                      }
                      else -> pressDigit(key)
                    }
                  },
              contentAlignment = Alignment.Center,
            ) {
              Text(key, style = MaterialTheme.typography.headlineMedium, color = fgKey)
            }
          }
        }
      }
    }
  }
}

@Composable
fun PhoneDialerHub(settings: LumiaSettingsState, onClose: () -> Unit) {
  val context = LocalContext.current
  var number by remember { mutableStateOf("") }

  MetroHubScaffold("phone", "keypad", settings, onClose) { fg, surfaceBg, accent, onAccent ->
    Row(
      modifier = Modifier.fillMaxWidth().background(surfaceBg).padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = number.ifEmpty { "enter number" },
        style = MaterialTheme.typography.headlineLarge,
        color = if (number.isEmpty()) fg.copy(alpha = 0.45f) else fg,
        modifier = Modifier.weight(1f),
      )
      IconButton(onClick = { if (number.isNotEmpty()) number = number.dropLast(1) }) {
        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", tint = fg)
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    listOf(
      listOf("1", "2", "3"),
      listOf("4", "5", "6"),
      listOf("7", "8", "9"),
      listOf("*", "0", "#"),
    ).forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        row.forEach { digit ->
          Box(
            modifier =
              Modifier.weight(1f)
                .height(64.dp)
                .background(surfaceBg)
                .clickable { number += digit },
            contentAlignment = Alignment.Center,
          ) {
            Text(digit, style = MaterialTheme.typography.headlineMedium, color = fg)
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Button(
      onClick = {
        runCatching {
          val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(intent)
        }
      },
      shape = RectangleShape,
      colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
      modifier = Modifier.fillMaxWidth().height(54.dp),
    ) {
      Icon(Icons.Filled.Call, contentDescription = null)
      Spacer(modifier = Modifier.width(8.dp))
      Text("call", style = MaterialTheme.typography.titleMedium)
    }
  }
}

@Composable
fun MessagesHub(settings: LumiaSettingsState, onClose: () -> Unit) {
  val context = LocalContext.current
  var recipient by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }

  MetroHubScaffold("messaging", "threads", settings, onClose) { fg, surfaceBg, accent, onAccent ->
    listOf(
      "Aino Lindqvist" to "Hey! Did you try the Cyan parallax tiles?",
      "Mikko Korhonen" to "Lumia 930 amber accent looks super clean.",
    ).forEach { (sender, msg) ->
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .padding(bottom = 8.dp)
            .background(surfaceBg)
            .padding(14.dp)
      ) {
        Text(sender, style = MaterialTheme.typography.titleMedium, color = accent)
        Spacer(modifier = Modifier.height(2.dp))
        Text(msg, style = MaterialTheme.typography.bodyMedium, color = fg)
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Text("Compose SMS", style = MaterialTheme.typography.titleMedium, color = fg)
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = recipient,
      onValueChange = { recipient = it },
      label = { Text("Phone number") },
      singleLine = true,
      shape = RectangleShape,
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = body,
      onValueChange = { body = it },
      label = { Text("Message") },
      shape = RectangleShape,
      minLines = 3,
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
    Button(
      onClick = {
        runCatching {
          val intent =
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$recipient")).apply {
              putExtra("sms_body", body)
              addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
          context.startActivity(intent)
        }
      },
      shape = RectangleShape,
      colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
      modifier = Modifier.fillMaxWidth().height(50.dp),
    ) {
      Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
      Spacer(modifier = Modifier.width(8.dp))
      Text("send via sms app", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
  }
}
