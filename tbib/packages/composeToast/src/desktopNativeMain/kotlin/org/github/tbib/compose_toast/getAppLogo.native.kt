package org.github.tbib.compose_toast

import androidx.compose.ui.graphics.ImageBitmap
import org.github.tbib.compose_toast.toast_ui.NativeToastHostState

internal actual fun getAppLogo(): ImageBitmap? = NativeToastHostState.logo
