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
            // Boost parallel tile loading & cache size for snappy Satellite zooming!
            osmConfig.tileDownloadThreads = 6
            osmConfig.tileFileSystemThreads = 4
            osmConfig.tileDownloadMaxQueueSize = 60
            osmConfig.tileFileSystemMaxQueueSize = 60
            osmConfig.cacheMapTileCount = 40
            osmConfig.tileFileSystemCacheMaxBytes = 250L * 1024L * 1024L
            osmConfig.tileFileSystemCacheTrimBytes = 200L * 1024L * 1024L
            osmConfig.expirationOverrideDuration = 1000L * 60L * 60L * 24L * 14L // 14-day cache
        }
    }
}
