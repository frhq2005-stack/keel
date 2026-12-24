package com.keel.enforce

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import com.keel.domain.AccentToken
import com.keel.domain.AppearanceKeys

/**
 * One full-screen overlay above the blocked app. Plain views on purpose:
 * the service must not need Compose or an Activity to cover an app.
 */
class BlockOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var view: View? = null

    fun show(message: BlockMessage, onGoHome: () -> Unit) {
        if (view != null || windowManager == null) return
        val inflated = LayoutInflater.from(context).inflate(R.layout.overlay_block, null)
        val accentArgb = accentArgb(context)
        inflated.findViewById<View>(R.id.overlay_accent).setBackgroundColor(accentArgb)
        inflated.findViewById<Button>(R.id.overlay_home).apply {
            backgroundTintList = ColorStateList.valueOf(accentArgb)
            setTextColor(AppearanceKeys.ON_ACCENT_ARGB)
            setOnClickListener { onGoHome() }
        }
        inflated.findViewById<TextView>(R.id.overlay_habits).text = leftoverText(message)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.OPAQUE,
        ).apply { gravity = Gravity.TOP or Gravity.START }
        windowManager.addView(inflated, params)
        view = inflated
    }

    fun hide() {
        val current = view ?: return
        view = null
        try {
            windowManager?.removeView(current)
        } catch (_: Exception) {
            // The window is already gone (service stopped); nothing to do.
        }
    }

    private fun leftoverText(message: BlockMessage): String {
        val left = context.resources.getQuantityString(
            R.plurals.overlay_habits_left,
            message.habitsLeft,
            message.habitsLeft,
        )
        if (message.habitNames.isEmpty()) return left
        val shown = message.habitNames.take(MAX_NAMES)
        val more = message.habitNames.size - shown.size
        val names = shown.joinToString()
        return if (more > 0) "$left: $names, ${context.getString(R.string.overlay_more, more)}" else "$left: $names"
    }

    private companion object {
        const val MAX_NAMES = 3
    }
}

/** Accent used by the overlay, chosen from the same saved preference as the UI. */
internal fun accentArgb(context: Context): Int {
    val dark = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
        Configuration.UI_MODE_NIGHT_YES
    val prefs = context.applicationContext
        .getSharedPreferences(AppearanceKeys.PREFS, Context.MODE_PRIVATE)
    val token = AppearanceKeys.accentOrNull(prefs.getString(AppearanceKeys.ACCENT, null))
        ?: AccentToken.Orange
    return if (dark) token.darkArgb else token.lightArgb
}
