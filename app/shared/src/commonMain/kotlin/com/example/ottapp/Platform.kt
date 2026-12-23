package com.example.ottapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
