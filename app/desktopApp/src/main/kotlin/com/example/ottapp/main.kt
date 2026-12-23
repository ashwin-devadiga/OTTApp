package com.example.ottapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.ottapp.app.di.initKoin

fun main() {
    initKoin()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "OTTApp",
        ) {
            App()
        }
    }
}
