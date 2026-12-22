package com.keel.enforce

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Watches the foreground app and covers blocked ones with [BlockOverlay].
 *
 * Polling is deliberately stopped while the screen is off. The poll period is
 * the detection delay: the overlay appears at most one period after the app
 * comes to the front. Measured values live in ADR 0003; nothing here is
 * measured on a real phone yet.
 */
class BlockWatchService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val screenOn = MutableStateFlow(true)
    private lateinit var reader: ForegroundAppReader
    private lateinit var overlay: BlockOverlay
    private var lastForeground: String? = null
    private var covered: String? = null
    private var queryFrom = 0L

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_ON -> screenOn.value = true
                Intent.ACTION_SCREEN_OFF -> screenOn.value = false
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        reader = ForegroundAppReader(this)
        overlay = BlockOverlay(this)
        createChannel()
        startAsForeground()
        registerScreenReceiver()
        WatchStatus.setRunning(true)
        scope.launch {
            screenOn.collectLatest { on ->
                if (!on) {
                    hideOverlay()
                    return@collectLatest
                }
                queryFrom = System.currentTimeMillis() - INITIAL_LOOKBACK_MILLIS
                watchLoop()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        runCatching { unregisterReceiver(screenReceiver) }
        hideOverlay()
        WatchStatus.setRunning(false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private suspend fun watchLoop() {
        while (currentCoroutineContext().isActive) {
            if (Enforcement.hasUsageAccess(this)) {
                val now = System.currentTimeMillis()
                val changes = reader.resumedBetween(queryFrom - OVERLAP_MILLIS, now)
                queryFrom = now
                latestForeground(changes)?.let { lastForeground = it.packageName }

                when (decideOverlay(lastForeground, BlockedApps.demo, overlayShown = covered != null)) {
                    OverlayAction.SHOW -> if (Enforcement.canDrawOverlays(this)) {
                        overlay.show(onGoHome = ::goHome)
                        covered = lastForeground
                        WatchStatus.setCovered(covered)
                    }
                    OverlayAction.HIDE -> hideOverlay()
                    OverlayAction.NONE -> Unit
                }
            }
            delay(POLL_INTERVAL_MILLIS)
        }
    }

    private fun hideOverlay() {
        overlay.hide()
        covered = null
        WatchStatus.setCovered(null)
    }

    private fun goHome() {
        hideOverlay()
        val home = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_HOME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(home)
    }

    private fun registerScreenReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(screenReceiver, filter)
        }
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.watch_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    private fun startAsForeground() {
        val stop = PendingIntent.getService(
            this,
            0,
            Intent(this, BlockWatchService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val open = packageManager.getLaunchIntentForPackage(packageName)?.let {
            PendingIntent.getActivity(
                this,
                1,
                it,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }
        val notification: Notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_watch)
            .setContentTitle(getString(R.string.watch_title))
            .setContentText(getString(R.string.watch_text))
            .setContentIntent(open)
            .addAction(Notification.Action.Builder(R.drawable.ic_watch, getString(R.string.watch_stop), stop).build())
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        const val ACTION_STOP = "com.keel.enforce.STOP"
        private const val CHANNEL_ID = "watch"
        private const val NOTIFICATION_ID = 1

        /** Detection delay is bounded by this. One second is a battery/response trade-off. */
        const val POLL_INTERVAL_MILLIS = 1_000L

        /** Overlap so an event on the boundary is not lost between polls. */
        private const val OVERLAP_MILLIS = 2_000L

        /** On start, look back far enough to find the app already in front. */
        private const val INITIAL_LOOKBACK_MILLIS = 60_000L
    }
}
