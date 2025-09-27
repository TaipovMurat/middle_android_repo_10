package ru.yandex.buggyweatherapp

import android.app.Application
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import dagger.hilt.android.HiltAndroidApp

private const val MEMORY_CACHE_PERCENT = 0.25
private const val DISK_CACHE_PERCENT = 0.02
private const val IMAGE_CACHE = "image_cache"
@HiltAndroidApp
class WeatherApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): coil.ImageLoader {
        return coil.ImageLoader.Builder(applicationContext)
            .memoryCache {
                MemoryCache.Builder(applicationContext)
                    .maxSizePercent(MEMORY_CACHE_PERCENT)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(applicationContext.cacheDir.resolve(IMAGE_CACHE))
                    .maxSizePercent(DISK_CACHE_PERCENT)
                    .build()
            }
            .build()
    }
}