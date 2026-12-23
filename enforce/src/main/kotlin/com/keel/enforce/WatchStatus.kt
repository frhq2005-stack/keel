package com.keel.enforce

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-process watch status for the UI. It is not persisted: after the app
 * process dies it reads false until the service starts again (the service
 * notification is the honest source while the process is gone).
 */
object WatchStatus {
    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running.asStateFlow()

    private val _coveredPackage = MutableStateFlow<String?>(null)
    val coveredPackage: StateFlow<String?> = _coveredPackage.asStateFlow()

    private val _problem = MutableStateFlow<String?>(null)

    /** A permission or service problem the user must see; null when healthy. */
    val problem: StateFlow<String?> = _problem.asStateFlow()

    fun setRunning(value: Boolean) {
        _running.value = value
        if (!value) _coveredPackage.value = null
    }

    fun setCovered(packageName: String?) {
        _coveredPackage.value = packageName
    }

    fun setProblem(problem: String?) {
        _problem.value = problem
    }
}
