package org.github.tbib.compose_toast.toast_ui

actual object NativeShowToastCMP {
    actual fun show(msg: String, nativeToastType: NativeToastTypeCMP) {
        NativeToastHostState.publish(msg, nativeToastType)
    }
}
