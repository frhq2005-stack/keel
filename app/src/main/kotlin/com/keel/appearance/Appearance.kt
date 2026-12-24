package com.keel.appearance

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.keel.design.theme.KeelAccent
import com.keel.domain.AppearanceKeys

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
        .getSharedPreferences(AppearanceKeys.PREFS, Context.MODE_PRIVATE)

    fun load(): Appearance {
        val accent = AppearanceKeys.accentOrNull(prefs.getString(AppearanceKeys.ACCENT, null))
        val icon = prefs.getString(AppearanceKeys.ICON, null)
        return Appearance(
            accent = accent?.let { token -> KeelAccent.entries.first { it.token == token } }
                ?: KeelAccent.Orange,
            icon = AppIconVariant.entries.firstOrNull { it.name == icon }
                ?: AppIconVariant.Default,
        )
    }

    fun save(appearance: Appearance) {
        prefs.edit()
            .putString(AppearanceKeys.ACCENT, appearance.accent.name)
            .putString(AppearanceKeys.ICON, appearance.icon.name)
            .apply()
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
