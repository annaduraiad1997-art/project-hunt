package com.meenavan.tidecast

import android.app.Application
import org.osmdroid.config.Configuration
import java.io.File

class TideCastApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Save last uncaught stack trace locally so device-only issues can be diagnosed easily
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val trace = throwable.stackTraceToString().take(4000)
                getSharedPreferences("tidecast_prefs", MODE_PRIVATE)
                    .edit()
                    .putString("last_crash_trace", trace)
                    .commit()
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }

        // Safely initialize OSMDroid configuration and tile cache
        runCatching {
            val osmConfig = Configuration.getInstance()
            osmConfig.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
            osmConfig.userAgentValue = packageName
            val basePath = File(cacheDir, "osmdroid")
            if (!basePath.exists()) basePath.mkdirs()
            osmConfig.osmdroidBasePath = basePath
            val tileCache = File(basePath, "tiles")
            if (!tileCache.exists()) tileCache.mkdirs()
            osmConfig.osmdroidTileCache = tileCache
        }
    }
}
