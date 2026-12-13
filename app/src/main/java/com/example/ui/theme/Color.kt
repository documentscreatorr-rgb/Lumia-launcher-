package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val MetroBlack = Color(0xFF000000)
val MetroDarkSurface = Color(0xFF141414)
val MetroDarkSurfaceVariant = Color(0xFF222222)
val MetroWhite = Color(0xFFFFFFFF)
val MetroLightSurface = Color(0xFFF3F3F3)
val MetroLightSurfaceVariant = Color(0xFFE3E3E3)

data class LumiaAccent(
  val id: String,
  val label: String,
  val color: Color,
)

val LumiaAccents =
  listOf(
    LumiaAccent("cyan", "cyan", Color(0xFF1BA1E2)),
    LumiaAccent("cobalt", "cobalt", Color(0xFF0050EF)),
    LumiaAccent("nokia_blue", "nordic blue", Color(0xFF124191)),
    LumiaAccent("teal", "teal", Color(0xFF00ABA9)),
    LumiaAccent("emerald", "emerald", Color(0xFF008A00)),
    LumiaAccent("lumia_green", "lumia green", Color(0xFF7FBA00)),
    LumiaAccent("lime", "lime", Color(0xFFA4C400)),
    LumiaAccent("yellow", "yellow", Color(0xFFE3C800)),
    LumiaAccent("amber", "amber", Color(0xFFF0A30A)),
    LumiaAccent("orange", "orange", Color(0xFFFA6800)),
    LumiaAccent("red", "red", Color(0xFFE51400)),
    LumiaAccent("crimson", "crimson", Color(0xFFA20025)),
    LumiaAccent("coral", "coral", Color(0xFFFF4F4F)),
    LumiaAccent("magenta", "magenta", Color(0xFFD80073)),
    LumiaAccent("pink", "pink", Color(0xFFF472D0)),
    LumiaAccent("violet", "violet", Color(0xFFAA00FF)),
    LumiaAccent("indigo", "indigo", Color(0xFF6A00FF)),
    LumiaAccent("mauve", "mauve", Color(0xFF76608A)),
    LumiaAccent("olive", "olive", Color(0xFF6D8764)),
    LumiaAccent("steel", "steel", Color(0xFF647687)),
    LumiaAccent("taupe", "taupe", Color(0xFF87794E)),
  )

fun findAccentById(id: String): LumiaAccent =
  LumiaAccents.firstOrNull { it.id == id } ?: LumiaAccents.first()
