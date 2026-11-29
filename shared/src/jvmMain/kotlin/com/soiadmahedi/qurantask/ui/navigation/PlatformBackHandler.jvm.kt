package com.soiadmahedi.qurantask.ui.navigation

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Desktop relies on explicit in-UI back navigation.
}

