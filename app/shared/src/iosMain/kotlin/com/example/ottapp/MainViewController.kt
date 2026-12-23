package com.example.ottapp

import androidx.compose.ui.window.ComposeUIViewController
import com.example.ottapp.app.di.initKoin

private var koinStarted = false

fun MainViewController() = ComposeUIViewController {
    if (!koinStarted) {
        initKoin()
        koinStarted = true
    }
    App()
}
