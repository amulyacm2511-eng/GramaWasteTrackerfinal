package com.gramawaste.tracker.utils

import android.location.Location

object DistanceUtils {

    /**
     * Calculates the distance between two points in meters using the Haversine formula.
     */
    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0].toDouble()
    }

    /**
     * Rough estimation of distance in "streets".
     * Assuming an average street length of 200 meters in a village/town context.
     */
    fun metersToStreets(meters: Double): Int {
        return (meters / 200).toInt().coerceAtLeast(1)
    }
}
