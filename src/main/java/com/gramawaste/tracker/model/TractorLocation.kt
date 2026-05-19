package com.gramawaste.tracker.model

import com.google.firebase.database.PropertyName

/**
 * Model class representing the real-time location of the waste collection tractor.
 * This data is synced from Firebase Realtime Database.
 *
 * Firebase DB Structure:
 * tractor_location/
 *   ├── latitude: Double
 *   ├── longitude: Double
 *   ├── status: String       ("active", "inactive", "completed")
 *   ├── driverName: String
 *   ├── speed: Double        (km/h)
 *   ├── heading: Float       (0-360 degrees)
 *   ├── lastUpdated: Long    (timestamp millis)
 *   └── currentStreet: String
 */
data class TractorLocation(

    @get:PropertyName("latitude")
    @set:PropertyName("latitude")
    var latitude: Double = 0.0,

    @get:PropertyName("longitude")
    @set:PropertyName("longitude")
    var longitude: Double = 0.0,

    @get:PropertyName("status")
    @set:PropertyName("status")
    var status: String = STATUS_INACTIVE,

    @get:PropertyName("driverName")
    @set:PropertyName("driverName")
    var driverName: String = "Unknown Driver",

    @get:PropertyName("speed")
    @set:PropertyName("speed")
    var speed: Double = 0.0,

    @get:PropertyName("heading")
    @set:PropertyName("heading")
    var heading: Float = 0f,

    @get:PropertyName("lastUpdated")
    @set:PropertyName("lastUpdated")
    var lastUpdated: Long = System.currentTimeMillis(),

    @get:PropertyName("currentStreet")
    @set:PropertyName("currentStreet")
    var currentStreet: String = ""

) {
    // ── Companion: Status Constants ───────────────────────
    companion object {
        const val STATUS_ACTIVE    = "active"
        const val STATUS_INACTIVE  = "inactive"
        const val STATUS_COMPLETED = "completed"
        const val STATUS_PAUSED    = "paused"

        // Firebase path
        const val FIREBASE_PATH = "tractor_location"
    }

    // ── Computed Properties ───────────────────────────────

    /** Returns true if tractor is currently collecting waste */
    val isActive: Boolean
        get() = status == STATUS_ACTIVE

    /** Returns true if today's collection is finished */
    val isCompleted: Boolean
        get() = status == STATUS_COMPLETED

    /** Returns a human-readable status in Kannada */
    val statusKannada: String
        get() = when (status) {
            STATUS_ACTIVE    -> "ಸಕ್ರಿಯ - ಸಂಗ್ರಹ ನಡೆಯುತ್ತಿದೆ"
            STATUS_INACTIVE  -> "ನಿಷ್ಕ್ರಿಯ"
            STATUS_COMPLETED -> "ಇಂದಿನ ಸಂಗ್ರಹ ಪೂರ್ಣ"
            STATUS_PAUSED    -> "ತಾತ್ಕಾಲಿಕ ವಿರಾಮ"
            else             -> status
        }

    /** Returns a human-readable status in English */
    val statusEnglish: String
        get() = when (status) {
            STATUS_ACTIVE    -> "Active - Collecting Waste"
            STATUS_INACTIVE  -> "Not Started Yet"
            STATUS_COMPLETED -> "Today's Collection Done"
            STATUS_PAUSED    -> "Temporarily Paused"
            else             -> status
        }

    /** Returns speed as formatted string */
    val speedFormatted: String
        get() = "${"%.1f".format(speed)} km/h"

    /** Returns true if location data is stale (older than 2 minutes) */
    val isStale: Boolean
        get() = System.currentTimeMillis() - lastUpdated > 2 * 60 * 1000L

    /** Returns formatted last updated time */
    val lastUpdatedFormatted: String
        get() {
            val diff = System.currentTimeMillis() - lastUpdated
            return when {
                diff < 60_000L      -> "Just now"
                diff < 3_600_000L   -> "${diff / 60_000L} min ago"
                else                -> "${diff / 3_600_000L} hr ago"
            }
        }

    /**
     * Returns a heading direction label
     * N, NE, E, SE, S, SW, W, NW
     */
    val headingLabel: String
        get() = when {
            heading < 22.5  -> "N"
            heading < 67.5  -> "NE"
            heading < 112.5 -> "E"
            heading < 157.5 -> "SE"
            heading < 202.5 -> "S"
            heading < 247.5 -> "SW"
            heading < 292.5 -> "W"
            heading < 337.5 -> "NW"
            else            -> "N"
        }

    /** Convert to Firebase-compatible map */
    fun toMap(): Map<String, Any> = mapOf(
        "latitude"      to latitude,
        "longitude"     to longitude,
        "status"        to status,
        "driverName"    to driverName,
        "speed"         to speed,
        "heading"       to heading,
        "lastUpdated"   to lastUpdated,
        "currentStreet" to currentStreet
    )
}
