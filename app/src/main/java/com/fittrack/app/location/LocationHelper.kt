package com.fittrack.app.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.*

/**
 * Updated Data Class to include Coordinates
 * Necessary for 2D map rendering and path tracking
 */
data class LocationUpdate(
    val distanceKm: Float,
    val speedKmh: Float,
    val latitude: Double,
    val longitude: Double
)

class LocationHelper(context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    private var locationCallback: LocationCallback? = null
    var onLocationUpdate: ((LocationUpdate) -> Unit)? = null
    private var lastLocation: Location? = null

    // Minimum distance in meters to count as a real movement (filters GPS noise)
    private val minDistanceMeters = 3f

    @SuppressLint("MissingPermission")
    fun startTracking() {
        lastLocation = null // Reset on new session

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
            .setMinUpdateIntervalMillis(1000)
            .setMinUpdateDistanceMeters(2f) // Only update if moved at least 2 meters
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (location in result.locations) {
                    // Skip locations with very poor accuracy
                    if (location.accuracy > 30f) continue

                    lastLocation?.let { prevLocation ->
                        val distanceMeters = prevLocation.distanceTo(location)

                        // Filter out GPS jitter — ignore tiny movements
                        if (distanceMeters >= minDistanceMeters) {
                            
                            // 1. Calculate Speed
                            val speedMps = if (location.hasSpeed() && location.speed > 0.3f) {
                                location.speed // meters per second from GPS
                            } else {
                                val timeDeltaSeconds = (location.time - prevLocation.time) / 1000f
                                if (timeDeltaSeconds > 0) distanceMeters / timeDeltaSeconds else 0f
                            }

                            val speedKmh = speedMps * 3.6f // Convert m/s to km/h
                            val distanceKm = distanceMeters / 1000f

                            // 2. Invoke callback with GPS coordinates for mapping
                            onLocationUpdate?.invoke(
                                LocationUpdate(
                                    distanceKm = distanceKm,
                                    speedKmh = speedKmh,
                                    latitude = location.latitude,
                                    longitude = location.longitude
                                )
                            )
                        }
                    }
                    lastLocation = location
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }

    fun stopTracking() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        lastLocation = null
    }
}