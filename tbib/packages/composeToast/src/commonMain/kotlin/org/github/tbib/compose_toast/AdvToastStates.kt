package org.github.tbib.compose_toast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource

@Composable
fun rememberAdvToastStates(): AdvToastStates {
    return rememberSaveable(saver = AdvToastStates.Saver) {
        AdvToastStates()
    }
}

@Stable
class AdvToastStates internal constructor(

) {
    var show by mutableStateOf(false)
        private set
    private var sequence = 0L

    fun dismiss() {
        sequence++
        show = false
    }

    @Composable
    fun messageText(): String = when (val value = message) {
        is StringResource -> org.jetbrains.compose.resources.stringResource(value)
        else -> value.toString()
    }
    internal var message by mutableStateOf<Any>("")

    internal var duration by mutableLongStateOf(3000L)

    suspend fun show(message: String, duration: Long = 3000L) {
        display(message, duration)
    }

    suspend fun show(message: StringResource, duration: Long = 3000L) {
        display(message, duration)
    }

    private suspend fun display(message: Any, duration: Long) {
        val current = ++sequence
        this.show = true
        this.message = message
        this.duration = duration
        try {
            delay(duration)
        } finally {
            if (sequence == current) show = false
        }
    }


    companion object {
        val Saver: Saver<AdvToastStates, *> = listSaver(
            save = {
                listOf(
                    it.show,
                    it.message,
                    it.duration
                )
            },
            restore = {
                AdvToastStates(
                    mapOf(
                        "show" to it[0],
                        "message" to it[1],
                        "duration" to it[2]
                    )
                )
            }
        )
    }

    private constructor(map: Map<String, Any>) : this() {
        show = map["show"] as Boolean
        message = checkNotNull(map["message"])
        duration = map["duration"] as Long
    }


}
