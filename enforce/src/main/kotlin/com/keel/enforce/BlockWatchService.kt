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
import android.graphics.drawable.Icon
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.keel.data.DatabaseProvider
import com.keel.data.DeviceId
import com.keel.data.EventMetaFactory
import com.keel.data.EventRepository
import com.keel.domain.BlockTarget
import com.keel.domain.DayProgress
import com.keel.domain.DecideContext
import com.keel.domain.EMERGENCY_PASSES_PER_MONTH
import com.keel.domain.EmergencyPass
import com.keel.domain.HabitEvent
import com.keel.domain.HabitState
import com.keel.domain.RuleChange
import com.keel.domain.Verdict
import com.keel.domain.canUseEmergencyPass
import com.keel.domain.decide
import com.keel.domain.dueRuleChanges
import com.keel.domain.emergencyPassActive
import com.keel.domain.emergencyPassesUsed
import com.keel.domain.fold
import com.keel.domain.softDismissActive
import java.time.LocalDateTime
import kotlinx.coroutines.CancellationException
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
import kotlinx.coroutines.withContext

/**
 * Watches the foreground app, reads the same event log as the UI, and covers
 * apps that [decide] blocks. Polling stops while the screen is off.
 *
 * One bad poll never kills the loop: the error goes to [WatchStatus] and the
 * next poll tries again. The poll period bounds the detection delay.
 */
class BlockWatchService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val screenOn = MutableStateFlow(true)
    private lateinit var reader: ForegroundAppReader
    private lateinit var overlay: BlockOverlay
    private lateinit var essentials: Set<String>
    private lateinit var repository: EventRepository
    private lateinit var meta: EventMetaFactory

    @Volatile
    private var logState = HabitState()
    private var lastForeground: String? = null
    private var coveredMessage: BlockMessage? = null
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
        essentials = DeviceEssentials.resolve(this)
        createChannel()
        startAsForeground()
        registerScreenReceiver()
        WatchStatus.setRunning(true)

        repository = EventRepository(DatabaseProvider.get(this).eventDao())
        meta = EventMetaFactory(deviceId = DeviceId.get(this))
        scope.launch { repository.state.collect { logState = it } }
        scope.launch {
            screenOn.collectLatest { on ->
                if (!on) {
                    withContext(Dispatchers.Main) { hideOverlay() }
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
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: IllegalArgumentException) {
            // Already unregistered; nothing to do.
        }
        hideOverlay()
        WatchStatus.setRunning(false)
        WatchStatus.setProblem(null)
        WatchStatus.setError(null)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private suspend fun watchLoop() {
        while (currentCoroutineContext().isActive) {
            val problem = permissionProblem(
                Enforcement.hasUsageAccess(this),
                Enforcement.canDrawOverlays(this),
            )
            WatchStatus.setProblem(problem)
            if (problem == null) {
                try {
                    pollOnce()
                } catch (e: CancellationException) {
                    throw e
                } catch (t: Throwable) {
                    Log.e(TAG, "poll failed", t)
                    WatchStatus.setError(t.message ?: t::class.simpleName)
                }
            }
            delay(POLL_INTERVAL_MILLIS)
        }
    }

    /** Apply any S2/S3 loosening whose cooldown ended, even while the app was closed. */
    private suspend fun commitDueRuleChanges() {
        val wall = BootClock.wallMillis()
        val elapsed = BootClock.elapsedMillis()
        val boot = BootClock.bootId(this)
        for (request in dueRuleChanges(logState, wall, elapsed, boot)) {
            val underlying = when (val change = request.change) {
                is RuleChange.SaveGroup -> HabitEvent.BlockGroupSaved(change.group)
                is RuleChange.RemoveGroup -> HabitEvent.BlockGroupRemoved(change.id)
            }
            append(HabitEvent.RuleChangeCommitted(request.id, wall))
            append(underlying)
            Log.i(TAG, "committed due rule change ${request.id}")
        }
    }

    /** Ordered writes: callers must be in a coroutine so a commit precedes its rule event. */
    private suspend fun append(event: HabitEvent) {
        try {
            if (repository.append(event, meta.next())) logState = fold(logState, event)
        } catch (t: Throwable) {
            Log.e(TAG, "event append failed", t)
            WatchStatus.setError("Log: ${t.message ?: t::class.simpleName}")
        }
    }

    private suspend fun pollOnce() {
        commitDueRuleChanges()
        val now = BootClock.wallMillis()
        val changes = reader.resumedBetween(queryFrom - OVERLAP_MILLIS, now)
        queryFrom = now
        latestForeground(changes)?.let { lastForeground = it.packageName }
        val foreground = lastForeground
        if (foreground == null) {
            WatchStatus.recordPoll(null, "no app seen yet", BootClock.wallMillis())
            return
        }

        val wall = BootClock.wallMillis()
        val elapsed = BootClock.elapsedMillis()
        val boot = BootClock.bootId(this)
        val clock = LocalDateTime.now()
        val today = clock.toLocalDate()
        val progress = DayProgress(
            doneHabits = logState.habits.keys.filter { logState.isDone(it, today) }.toSet(),
        )
        val passActive = emergencyPassActive(logState, wall, elapsed, boot)
        val dismissActive = softDismissActive(logState, wall, elapsed, boot)
        val verdict = decide(
            groups = logState.blockGroups.values.toList(),
            target = BlockTarget.App(foreground),
            context = DecideContext(
                now = clock,
                progress = progress,
                selfPackage = packageName,
                essentials = essentials,
                emergencyPassActive = passActive,
                softDismissActive = dismissActive,
            ),
        )
        val verdictText = when (verdict) {
            is Verdict.Allow -> "allow (${verdict.reason.name.lowercase()})"
            is Verdict.Block -> "block ${verdict.groupId} (${verdict.habitsLeft} left)"
        }
        WatchStatus.recordPoll(foreground, verdictText, BootClock.wallMillis())
        Log.d(TAG, "foreground=$foreground verdict=$verdictText")

        // WindowManager needs a Looper: overlays are only touched on the main thread.
        withContext(Dispatchers.Main.immediate) {
            when (verdict) {
                is Verdict.Block -> {
                    val message = blockMessage(verdict, logState).copy(
                        emergencyPassesLeft = if (canUseEmergencyPass(logState, wall, elapsed, boot)) {
                            EMERGENCY_PASSES_PER_MONTH - emergencyPassesUsed(logState, wall, elapsed, boot)
                        } else 0,
                    )
                    showCover(message)
                }
                is Verdict.Allow -> hideOverlay()
            }
        }
    }

    /** Main thread only. */
    private fun showCover(message: BlockMessage) {
        if (message == coveredMessage) return
        hideOverlay()
        try {
            overlay.show(
                message = message,
                onGoHome = ::goHome,
                onSoftDismiss = { onSoftDismiss() },
                onEmergencyPass = { onEmergencyPass() },
            )
            coveredMessage = message
            WatchStatus.setCovered(lastForeground)
        } catch (t: Throwable) {
            Log.e(TAG, "overlay failed", t)
            WatchStatus.setError("Overlay: ${t.message ?: t::class.simpleName}")
        }
    }

    /** Main thread only. */
    private fun hideOverlay() {
        overlay.hide()
        coveredMessage = null
        WatchStatus.setCovered(null)
    }

    /** Main thread only (the overlay button calls it). */
    private fun onSoftDismiss() {
        hideOverlay()
        scope.launch {
            append(
                HabitEvent.SoftDismissed(
                    atWallMillis = BootClock.wallMillis(),
                    elapsedMillis = BootClock.elapsedMillis(),
                    bootId = BootClock.bootId(this@BlockWatchService),
                ),
            )
        }
    }

    /** Main thread only (the overlay button calls it). S4 is always logged. */
    private fun onEmergencyPass() {
        hideOverlay()
        scope.launch {
            append(
                HabitEvent.EmergencyPassUsed(
                    EmergencyPass(
                        id = java.util.UUID.randomUUID().toString(),
                        atWallMillis = BootClock.wallMillis(),
                        elapsedMillis = BootClock.elapsedMillis(),
                        bootId = BootClock.bootId(this@BlockWatchService),
                    ),
                ),
            )
        }
    }

    /** Main thread only (the overlay button calls it). */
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
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(this, R.drawable.ic_watch),
                    getString(R.string.watch_stop),
                    stop,
                ).build(),
            )
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        /** Lost permissions are named plainly on Focus instead of failing silently. */
        fun permissionProblem(usageAccess: Boolean, overlay: Boolean): String? = when {
            !usageAccess -> "Usage access is off. Keel cannot see apps."
            !overlay -> "Display over other apps is off. Keel cannot block."
            else -> null
        }

        const val ACTION_STOP = "com.keel.enforce.STOP"
        private const val TAG = "KeelWatch"
        private const val CHANNEL_ID = "watch"
        private const val NOTIFICATION_ID = 1

        /** Detection delay is bounded by this. One second is a battery/response trade-off. */
        const val POLL_INTERVAL_MILLIS = 1_000L

        /** Overlap so an event on the boundary is not lost between polls. */
        private const val OVERLAP_MILLIS = 2_000L

        /** On start, look back far enough to find the app already in front. */
        private const val INITIAL_LOOKBACK_MILLIS = 10 * 60_000L
    }
}
