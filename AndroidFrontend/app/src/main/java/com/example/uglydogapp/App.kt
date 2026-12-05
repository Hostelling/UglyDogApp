package com.example.uglydogapp

import android.app.Application
import java.net.CookieHandler
import java.net.CookieManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        CookieHandler.setDefault(CookieManager())
    }
}
