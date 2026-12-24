package com.example.ottapp.core.data

actual object ApiConfig {
    // Webpack UI is on 8081; API stays on 8080 (CORS on :server).
    actual val baseUrl: String = "http://localhost:8080"
}
