package com.soiadmahedi.qurantask

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.application

fun main() = application {
    val systemDark = isSystemInDarkTheme()
    var isDarkTheme by remember { mutableStateOf(systemDark) }

    QuranTaskDesktopWindow(
        isDarkTheme = isDarkTheme,
        onCloseRequest = ::exitApplication,
    ) {
        App(
            onDarkThemeChanged = { isDarkTheme = it },
        )
    }
}
