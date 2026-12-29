package com.meenavan.tidecast

import android.app.Application
import org.osmdroid.config.Configuration
import java.io.File

class TideCastApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Configure OSMDroid with a valid user agent and internal tile cache path
        val osmConfig = Configuration.getInstance()
        osmConfig.userAgentValue = packageName
        val basePath = File(cacheDir, "osmdroid")
        if (!basePath.exists()) basePath.mkdirs()
        osmConfig.osmdroidBasePath = basePath
        val tileCache = File(basePath, "tiles")
        if (!tileCache.exists()) tileCache.mkdirs()
        osmConfig.osmdroidTileCache = tileCache
    }
}
