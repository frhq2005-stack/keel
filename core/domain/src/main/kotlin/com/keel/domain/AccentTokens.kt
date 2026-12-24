package com.keel.domain

/**
 * Accent presets and appearance preference keys, shared by the UI and the watcher
 * service. Pure Kotlin: ARGB integers are converted to Android/Compose colors at
 * the edge, so there is only one set of accent values in the app.
 */
enum class AccentToken(val lightArgb: Int, val darkArgb: Int) {
    Orange(0xFFE8531F.toInt(), 0xFFFF7A42.toInt()),
    Green(0xFF3F7F5C.toInt(), 0xFF8FD9AE.toInt()),
    Blue(0xFF3F6E9E.toInt(), 0xFF9CC7F5.toInt()),
    Violet(0xFF6B4B9E.toInt(), 0xFFC9B8F5.toInt()),
    Rose(0xFF9E3F5C.toInt(), 0xFFF5A9BC.toInt()),
    Teal(0xFF2F7F7F.toInt(), 0xFF8FD9D9.toInt()),
}

object AppearanceKeys {
    /** Text and glyphs drawn on top of an accent fill. */
    const val ON_ACCENT_ARGB = 0xFF141110.toInt()
    const val PREFS = "keel"
    const val ACCENT = "accent"
    const val ICON = "icon"

    fun accentOrNull(name: String?): AccentToken? =
        name?.let { stored -> AccentToken.entries.firstOrNull { it.name == stored } }
}
