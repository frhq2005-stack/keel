package com.keel.enforce

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button

/**
 * One full-screen overlay above the blocked app. Plain views on purpose:
 * the service must not need Compose or an Activity to cover an app.
 */
class BlockOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var view: View? = null

    fun show(onGoHome: () -> Unit) {
        if (view != null || windowManager == null) return
        val inflated = LayoutInflater.from(context).inflate(R.layout.overlay_block, null)
        inflated.findViewById<Button>(R.id.overlay_home).setOnClickListener { onGoHome() }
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
        runCatching { windowManager?.removeView(current) }
    }
}
