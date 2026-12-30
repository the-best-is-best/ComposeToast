package org.github.tbib.compose_toast.toast_ui

enum class NativeToastTypeCMP {
    SHORT, LONG
}

internal val NativeToastTypeCMP.durationMillis: Long
    get() = if (this == NativeToastTypeCMP.SHORT) 2000L else 3500L

expect object NativeShowToastCMP {
    fun show(
        msg: String,
        nativeToastType: NativeToastTypeCMP
    )
}
