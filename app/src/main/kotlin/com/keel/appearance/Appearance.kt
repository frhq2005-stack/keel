package com.keel.appearance

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.keel.design.theme.KeelAccent

/** Launcher icon variants. Each maps to one enabled activity-alias in the manifest. */
enum class AppIconVariant(val label: String, val aliasClass: String) {
    Default("Keel", "com.keel.LauncherDefault"),
    Ember("Ember", "com.keel.LauncherEmber"),
    Night("Night", "com.keel.LauncherNight"),
}

data class Appearance(
    val accent: KeelAccent = KeelAccent.Orange,
    val icon: AppIconVariant = AppIconVariant.Default,
)

/** Accent and icon choice, kept in the same preferences file as the rest of the app. */
class AppearanceStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("keel", Context.MODE_PRIVATE)

    fun load(): Appearance = Appearance(
        accent = KeelAccent.entries.firstOrNull { it.name == prefs.getString(KEY_ACCENT, null) }
            ?: KeelAccent.Orange,
        icon = AppIconVariant.entries.firstOrNull { it.name == prefs.getString(KEY_ICON, null) }
            ?: AppIconVariant.Default,
    )

    fun save(appearance: Appearance) {
        prefs.edit()
            .putString(KEY_ACCENT, appearance.accent.name)
            .putString(KEY_ICON, appearance.icon.name)
            .apply()
    }

    private companion object {
        const val KEY_ACCENT = "accent"
        const val KEY_ICON = "icon"
    }
}

/**
 * Switches the launcher icon by enabling the chosen alias first and only then
 * disabling the others, so the app can never lose every launcher entry.
 * The launcher may take a moment to refresh.
 */
fun applyIcon(context: Context, variant: AppIconVariant) {
    val pm = context.packageManager
    val enabled = ComponentName(context.packageName, variant.aliasClass)
    pm.setComponentEnabledSetting(
        enabled,
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
        PackageManager.DONT_KILL_APP,
    )
    AppIconVariant.entries.filter { it != variant }.forEach { other ->
        pm.setComponentEnabledSetting(
            ComponentName(context.packageName, other.aliasClass),
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
        )
    }
}
