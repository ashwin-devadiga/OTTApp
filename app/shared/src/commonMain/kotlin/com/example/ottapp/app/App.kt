package com.example.ottapp.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.ottapp.app.navigation.OttNavHost

@Composable
@Preview
fun App() {
    MaterialTheme {
        OttNavHost()
    }
}
