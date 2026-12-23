package com.keel.enforce

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the watcher last saw and decided. Shown on Focus so failures are not silent. */
data class WatchSnapshot(
    val running: Boolean = false,
    val coveredPackage: String? = null,
    val problem: String? = null,
    val error: String? = null,
    val lastForeground: String? = null,
    val lastVerdict: String? = null,
    val lastPollAtMillis: Long = 0L,
    val pollCount: Int = 0,
)

/**
 * Plain-words diagnostic for the Focus card. Pure so the cases are testable:
 * an error wins, then a permission problem, then whether checks even ran,
 * whether any app was seen, and finally what the last decision was.
 */
fun watchSummary(snapshot: WatchSnapshot, nowMillis: Long): String = when {
    snapshot.error != null -> "Watcher error: ${snapshot.error}"
    snapshot.problem != null -> "Blocking is off: ${snapshot.problem}"
    !snapshot.running -> "Not running."
    snapshot.pollCount == 0 -> "Watching, but no check has run yet."
    snapshot.lastForeground == null -> "Watching. No app seen in ${snapshot.pollCount} checks."
    else -> {
        val ageSeconds = ((nowMillis - snapshot.lastPollAtMillis) / 1000).coerceAtLeast(0)
        "Last app: ${snapshot.lastForeground} · ${snapshot.lastVerdict ?: "no verdict"} · " +
            "${snapshot.pollCount} checks, ${ageSeconds}s ago"
    }
}

/**
 * In-process watch status for the UI. It is not persisted: after the app
 * process dies it reads false until the service starts again (the service
 * notification is the honest source while the process is gone).
 */
object WatchStatus {
    private val _snapshot = MutableStateFlow(WatchSnapshot())
    val snapshot: StateFlow<WatchSnapshot> = _snapshot.asStateFlow()

    fun setRunning(value: Boolean) {
        update {
            it.copy(
                running = value,
                coveredPackage = if (value) it.coveredPackage else null,
                lastForeground = if (value) it.lastForeground else null,
                lastVerdict = if (value) it.lastVerdict else null,
                pollCount = if (value) it.pollCount else 0,
            )
        }
    }

    fun setCovered(packageName: String?) {
        update { it.copy(coveredPackage = packageName) }
    }

    fun setProblem(problem: String?) {
        update { it.copy(problem = problem) }
    }

    fun setError(error: String?) {
        update { it.copy(error = error) }
    }

    fun recordPoll(foreground: String?, verdict: String, atMillis: Long) {
        update {
            it.copy(
                lastForeground = foreground,
                lastVerdict = verdict,
                lastPollAtMillis = atMillis,
                pollCount = it.pollCount + 1,
                error = null,
            )
        }
    }

    private fun update(transform: (WatchSnapshot) -> WatchSnapshot) {
        _snapshot.value = transform(_snapshot.value)
    }
}
