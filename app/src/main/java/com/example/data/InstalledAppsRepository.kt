package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppEntry
import com.example.model.TileKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

  suspend fun loadAllApps(): List<AppEntry> =
    withContext(Dispatchers.IO) {
      val builtInApps =
        listOf(
          AppEntry("builtin_browser", "Browser", TileKind.BROWSER, isBuiltIn = true),
          AppEntry("builtin_calc", "Calculator", TileKind.CALCULATOR, isBuiltIn = true),
          AppEntry("builtin_calendar", "Calendar", TileKind.CALENDAR, isBuiltIn = true),
          AppEntry("builtin_camera", "Lumia Camera", TileKind.CAMERA, isBuiltIn = true),
          AppEntry("builtin_clock", "Clock", TileKind.CLOCK, isBuiltIn = true),
          AppEntry("builtin_torch", "Flashlight", TileKind.FLASHLIGHT, isBuiltIn = true),
          AppEntry("builtin_lock", "Lock Screen", TileKind.LOCK_SCREEN, isBuiltIn = true),
          AppEntry("builtin_messages", "Messaging", TileKind.MESSAGES, isBuiltIn = true),
          AppEntry("builtin_notes", "Metro Notes", TileKind.NOTES, isBuiltIn = true),
          AppEntry("builtin_music", "MixRadio", TileKind.MUSIC, isBuiltIn = true),
          AppEntry("builtin_people", "People", TileKind.PEOPLE, isBuiltIn = true),
          AppEntry("builtin_phone", "Phone", TileKind.PHONE, isBuiltIn = true),
          AppEntry("builtin_photos", "Photos", TileKind.PHOTOS, isBuiltIn = true),
          AppEntry("builtin_supervooc", "SuperVOOC", TileKind.SUPERVOOC, isBuiltIn = true),
          AppEntry("builtin_theme", "Theme Studio", TileKind.THEME_STUDIO, isBuiltIn = true),
          AppEntry("builtin_weather", "Weather", TileKind.WEATHER, isBuiltIn = true),
        )

      val pm = context.packageManager
      val mainIntent =
        Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }

      val resolveInfos =
        runCatching {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
          } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
          }
        }.getOrDefault(emptyList())

      val deviceApps =
        resolveInfos
          .filter { it.activityInfo.packageName != context.packageName }
          .mapNotNull { info ->
            val pkg = info.activityInfo.packageName ?: return@mapNotNull null
            val act = info.activityInfo.name ?: return@mapNotNull null
            val label = runCatching { info.loadLabel(pm).toString() }.getOrNull() ?: pkg
            val iconBitmap =
              runCatching { info.loadIcon(pm)?.let { renderIconBitmap(it) } }.getOrNull()
            AppEntry(
              id = "app_${pkg}_$act",
              label = label,
              tileKind = TileKind.INSTALLED_APP,
              packageName = pkg,
              activityName = act,
              appIconBitmap = iconBitmap,
              isBuiltIn = false,
            )
          }

      (builtInApps + deviceApps).sortedBy { it.label.lowercase() }
    }

  private fun renderIconBitmap(drawable: Drawable): ImageBitmap {
    // 88x88 ARGB_8888 keeps RAM low and scrolling silky-smooth on Android 7+ devices
    val targetSize = 88
    val bitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap.asImageBitmap()
  }
}
