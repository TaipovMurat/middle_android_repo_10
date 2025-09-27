package ru.yandex.buggyweatherapp.repository

import android.location.Geocoder
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.utils.LocationTracker
import javax.inject.Inject


private const val INTERVAL_REQUEST_MILLIS = 10000L
private const val MIN_UPDATE_INTERVAL_MILLIS = 5000L
private const val PERMISSION_ERROR = "Location permission not granted"
private const val LOCATION_TAG = "LocationRepository"
private const val LOCATION_ERROR = "Error getting location"
private const val CITY_NAME_ERROR = "Error getting city name"

class LocationRepositoryImpl @Inject constructor(
    private val fusedLocation: FusedLocationProviderClient,
    private val geocoder: Geocoder,
    private val tracker: LocationTracker
) : LocationRepository {


    override fun getCurrentLocation(callback: (Location?) -> Unit) {
        try {
            fusedLocation.lastLocation
                .addOnSuccessListener { location ->
                    if (location == null) {
                        requestLocationUpdate(callback)
                    } else {
                        val userLocation = getLocation(location)
                        callback(userLocation)
                    }


                }.addOnFailureListener { e ->
                    Log.e(LOCATION_TAG, LOCATION_ERROR, e)
                    callback(null)
                }
        } catch (e: SecurityException) {
            Log.e(LOCATION_TAG, PERMISSION_ERROR, e)
            callback(null)
        }
    }


    override fun requestLocationUpdate(callback: (Location?) -> Unit) {
        try {
            val locationRequest =
                LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, INTERVAL_REQUEST_MILLIS)
                    .setWaitForAccurateLocation(false)
                    .setMinUpdateIntervalMillis(MIN_UPDATE_INTERVAL_MILLIS)
                    .build()

            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    locationResult.lastLocation?.let { location ->
                        val userLocation = getLocation(location)
                        callback(userLocation)

                    }
                }
            }
            fusedLocation.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e(LOCATION_TAG, PERMISSION_ERROR, e)
            callback(null)
        }
    }

    override fun getCityNameFromLocation(location: Location): String? {
        try {
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            return if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                address.locality
                    ?: (address.subAdminArea ?: address.adminArea)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(LOCATION_TAG, CITY_NAME_ERROR, e)
            return null
        }
    }

    override fun startLocationTracking() {
        tracker.startTracking()
    }

    private fun getLocation(location: android.location.Location): Location = Location(
        latitude = location.latitude,
        longitude = location.longitude
    )
}