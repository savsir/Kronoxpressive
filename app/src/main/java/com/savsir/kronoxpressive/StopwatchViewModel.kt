package com.savsir.kronoxpressive

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stopwatch state. The elapsed time is not ticked here: the UI derives it from
 * [accumulatedMs] and [startedAtMs] on every frame, so nothing runs while the app is hidden.
 *
 * Times use [SystemClock.elapsedRealtime], which keeps counting in deep sleep and is not
 * affected by wall-clock changes.
 */
data class StopwatchState(
    val running: Boolean = false,
    /** Time counted before the current run started. */
    val accumulatedMs: Long = 0L,
    /** [SystemClock.elapsedRealtime] when the current run started; meaningful only while running. */
    val startedAtMs: Long = 0L,
) {
    fun elapsedAt(nowMs: Long): Long =
        if (running) accumulatedMs + (nowMs - startedAtMs).coerceAtLeast(0L) else accumulatedMs

    val canReset: Boolean get() = !running && accumulatedMs > 0L
}

class StopwatchViewModel(private val handle: SavedStateHandle) : ViewModel() {

    // Saved so the stopwatch survives process death as well as configuration changes.
    private val _state = MutableStateFlow(
        StopwatchState(
            running = handle[KEY_RUNNING] ?: false,
            accumulatedMs = handle[KEY_ACCUMULATED] ?: 0L,
            startedAtMs = handle[KEY_STARTED_AT] ?: 0L,
        )
    )
    val state: StateFlow<StopwatchState> = _state.asStateFlow()

    fun toggle() {
        val now = SystemClock.elapsedRealtime()
        val current = _state.value
        update(
            if (current.running) {
                current.copy(running = false, accumulatedMs = current.elapsedAt(now))
            } else {
                current.copy(running = true, startedAtMs = now)
            }
        )
    }

    fun reset() {
        if (!_state.value.canReset) return
        update(StopwatchState())
    }

    private fun update(new: StopwatchState) {
        _state.value = new
        handle[KEY_RUNNING] = new.running
        handle[KEY_ACCUMULATED] = new.accumulatedMs
        handle[KEY_STARTED_AT] = new.startedAtMs
    }

    private companion object {
        const val KEY_RUNNING = "running"
        const val KEY_ACCUMULATED = "accumulated"
        const val KEY_STARTED_AT = "started_at"
    }
}
