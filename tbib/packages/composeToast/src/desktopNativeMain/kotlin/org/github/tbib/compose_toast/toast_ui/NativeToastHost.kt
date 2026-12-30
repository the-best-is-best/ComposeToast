package org.github.tbib.compose_toast.toast_ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import org.github.tbib.compose_toast.AdvToastStates

internal object NativeToastHostState {
    val mailbox = ToastMailbox()
    private val mounted = MutableStateFlow(false)
    private val warnedMissingHost = MutableStateFlow(false)
    var logo by mutableStateOf<ImageBitmap?>(null)

    fun publish(message: String, type: NativeToastTypeCMP) {
        mailbox.publish(message, type)
        if (!mounted.value && warnedMissingHost.compareAndSet(false, true)) {
            println("ComposeToast: mount NativeToastHost to display the latest pending toast before it expires.")
        }
    }

    fun attach() {
        check(mounted.compareAndSet(false, true)) { "Install exactly one NativeToastHost for the application." }
        warnedMissingHost.value = false
    }

    fun detach() {
        logo = null
        mounted.value = false
    }
}

/**
 * Install once as an overlay in the root Native Compose window. The most recent request wins.
 * Requests before mounting are retained only until their original duration expires.
 */
@Composable
fun NativeToastHost(logo: ImageBitmap? = null, paddingBottom: Int = 20) {
    DisposableEffect(Unit) {
        NativeToastHostState.attach()
        onDispose { NativeToastHostState.detach() }
    }
    SideEffect { NativeToastHostState.logo = logo }

    val request by NativeToastHostState.mailbox.pending.collectAsState()
    val state = remember { AdvToastStates() }
    LaunchedEffect(request) {
        val current = request
        if (current == null) {
            state.show = false
            return@LaunchedEffect
        }
        val remaining = current.remainingMillis()
        if (remaining == 0L) {
            state.show = false
            NativeToastHostState.mailbox.dismiss(current)
            return@LaunchedEffect
        }
        state.message = current.message
        state.duration = remaining
        state.show = true
        try {
            delay(remaining)
            NativeToastHostState.mailbox.dismiss(current)
        } finally {
            state.show = false
        }
    }
    ToastUi(
        state = state,
        align = Arrangement.Bottom,
        paddingBottom = paddingBottom,
        backgroundColor = Color(0xFF3C3C3C),
        textColor = Color.White,
    )
}
