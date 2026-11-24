package com.soiadmahedi.qurantask.ui.navigation

import androidx.compose.runtime.Composable

/**
 * Handles system back navigation on platforms that provide a hardware/gesture back action.
 */
@Composable
expect fun PlatformBackHandler(enabled: Boolean = true, onBack: () -> Unit)

