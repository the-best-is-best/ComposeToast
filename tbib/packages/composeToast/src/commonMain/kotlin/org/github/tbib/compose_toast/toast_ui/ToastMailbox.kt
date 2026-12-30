package org.github.tbib.compose_toast.toast_ui

import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Retains only the latest request; older requests cannot dismiss a newer toast. */
internal class ToastMailbox(private val timeSource: TimeSource = TimeSource.Monotonic) {
    private val requests = MutableStateFlow<ToastRequest?>(null)
    val pending = requests.asStateFlow()

    fun publish(message: String, type: NativeToastTypeCMP) {
        requests.value = ToastRequest(message, type.durationMillis, timeSource.markNow())
    }

    fun dismiss(request: ToastRequest) {
        requests.compareAndSet(request, null)
    }
}

internal class ToastRequest(
    val message: String,
    val durationMillis: Long,
    private val started: TimeMark,
) {
    fun remainingMillis(): Long = (durationMillis - started.elapsedNow().inWholeMilliseconds).coerceAtLeast(0L)
}
