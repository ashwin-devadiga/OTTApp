package com.example.ottapp

import android.app.Application
import com.example.ottapp.app.di.initKoin

class OttApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
