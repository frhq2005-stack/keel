package com.keel.enforce

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.CountDownTimer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import com.keel.domain.AccentToken
import com.keel.domain.AppearanceKeys
import com.keel.domain.SOFT_DISMISS_READY_MILLIS
import com.keel.domain.Strictness

/**
 * One full-screen overlay above the blocked app. Plain views on purpose:
 * the service must not need Compose or an Activity to cover an app.
 */
class BlockOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var view: View? = null
    private var timer: CountDownTimer? = null

    fun show(
        message: BlockMessage,
        onGoHome: () -> Unit,
        onSoftDismiss: () -> Unit = {},
        onEmergencyPass: () -> Unit = {},
    ) {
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
        wireExitButtons(inflated, message, onSoftDismiss, onEmergencyPass)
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
        timer?.cancel()
        timer = null
        val current = view ?: return
        view = null
        try {
            windowManager?.removeView(current)
        } catch (_: Exception) {
            // The window is already gone (service stopped); nothing to do.
        }
    }

    /** S1: dismiss unlocks only after a visible wait; S4: logged emergency pass. */
    private fun wireExitButtons(
        inflated: View,
        message: BlockMessage,
        onSoftDismiss: () -> Unit,
        onEmergencyPass: () -> Unit,
    ) {
        val soft = inflated.findViewById<Button>(R.id.overlay_soft)
        if (message.strictness == Strictness.Soft) {
            soft.visibility = View.VISIBLE
            soft.isEnabled = false
            timer = object : CountDownTimer(SOFT_DISMISS_READY_MILLIS, 1_000L) {
                override fun onTick(millisUntilFinished: Long) {
                    val seconds = (millisUntilFinished + 999L) / 1_000L
                    soft.text = context.getString(R.string.overlay_soft_wait, seconds)
                }

                override fun onFinish() {
                    soft.text = context.getString(R.string.overlay_soft_ready)
                    soft.isEnabled = true
                }
            }.start()
            soft.setOnClickListener { onSoftDismiss() }
        } else {
            soft.visibility = View.GONE
        }
        val pass = inflated.findViewById<Button>(R.id.overlay_pass)
        if (message.emergencyPassesLeft > 0) {
            pass.visibility = View.VISIBLE
            pass.text = context.getString(R.string.overlay_pass, message.emergencyPassesLeft)
            pass.setOnClickListener { onEmergencyPass() }
        } else {
            pass.visibility = View.GONE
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
