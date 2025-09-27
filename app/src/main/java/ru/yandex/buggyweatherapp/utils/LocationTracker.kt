package ru.yandex.buggyweatherapp.utils

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject


private const val MIN_TIME = 5000L
private const val MIN_DISTANCE = 10f
private const val TRACKER_TAG = "LocationTracker"
private const val PERMISSION_DENIED = "Permission denied"
private const val STARTING_LOCATION_ERROR = "Error starting location tracking"
class LocationTracker @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val listeners =
        CopyOnWriteArrayList<(ru.yandex.buggyweatherapp.model.Location) -> Unit>()

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {

            val newLocation = ru.yandex.buggyweatherapp.model.Location(
                latitude = location.latitude,
                longitude = location.longitude
            )
            notifyListeners(newLocation)
        }

        override fun onProviderEnabled(provider: String) {}

        override fun onProviderDisabled(provider: String) {}
    }

    fun startTracking() {
        try {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                MIN_TIME, // 5 секунд
                MIN_DISTANCE, // 10 метров
                locationListener
            )
        } catch (e: SecurityException) {
            Log.e(TRACKER_TAG, PERMISSION_DENIED, e)
        } catch (e: Exception) {
            Log.e(TRACKER_TAG, STARTING_LOCATION_ERROR, e)
        }
    }

    fun addListener(listener: (ru.yandex.buggyweatherapp.model.Location) -> Unit) {
        listeners.add(listener)
    }

    private fun notifyListeners(location: ru.yandex.buggyweatherapp.model.Location) {
        Handler(Looper.getMainLooper()).post {
            for (listener in listeners) {
                listener(location)
            }
        }
    }


}