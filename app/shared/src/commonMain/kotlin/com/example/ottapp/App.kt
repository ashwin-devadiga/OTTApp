package com.example.ottapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.ottapp.app.App as OttApp

/**
 * Host entrypoint used by Android, Desktop, Web, and iOS.
 * Prefer [com.example.ottapp.app.App] for new call sites.
 */
@Composable
@Preview
fun App() {
    OttApp()
}
