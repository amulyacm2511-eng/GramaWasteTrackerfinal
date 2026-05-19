package com.gramawaste.tracker.model

import com.google.firebase.database.PropertyName

/**
 * Model class representing an illegal dumping / uncleared garbage location.
 * Residents report these "Blackspots" with a photo and GPS location.
 * Reports are visible to the Panchayat Admin on the Admin Map.
 */
data class Blackspot(

    @get:PropertyName("id")
    @set:PropertyName("id")
    var id: String = "",

    @get:PropertyName("reportedBy")
    @set:PropertyName("reportedBy")
    var reportedBy: String = "Anonymous",

    @get:PropertyName("reporterPhone")
    @set:PropertyName("reporterPhone")
    var reporterPhone: String = "",

    @get:PropertyName("latitude")
    @set:PropertyName("latitude")
    var latitude: Double = 0.0,

    @get:PropertyName("longitude")
    @set:PropertyName("longitude")
    var longitude: Double = 0.0,

    @get:PropertyName("photoUrl")
    @set:PropertyName("photoUrl")
    var photoUrl: String = "",

    @get:PropertyName("description")
    @set:PropertyName("description")
    var description: String = "",

    @get:PropertyName("status")
    @set:PropertyName("status")
    var status: String = STATUS_PENDING,

    @get:PropertyName("timestamp")
    @set:PropertyName("timestamp")
    var timestamp: Long = System.currentTimeMillis(),

    @get:PropertyName("streetName")
    @set:PropertyName("streetName")
    var streetName: String = "",

    @get:PropertyName("adminNote")
    @set:PropertyName("adminNote")
    var adminNote: String = ""

) {
    companion object {
        const val STATUS_PENDING     = "pending"
        const val STATUS_IN_PROGRESS = "in_progress"
        const val STATUS_RESOLVED    = "resolved"
        const val STATUS_REJECTED    = "rejected"

        const val FIREBASE_PATH = "blackspots"
    }

    val isPending: Boolean get() = status == STATUS_PENDING
    val isInProgress: Boolean get() = status == STATUS_IN_PROGRESS
    val isResolved: Boolean get() = status == STATUS_RESOLVED

    val statusKannada: String
        get() = when (status) {
            STATUS_PENDING     -> "⏳ ಬಾಕಿ ಇದೆ"
            STATUS_IN_PROGRESS -> "🔧 ಕ್ರಮ ತೆಗೆದುಕೊಳ್ಳಲಾಗುತ್ತಿದೆ"
            STATUS_RESOLVED    -> "✅ ಸ್ವಚ್ಛಗೊಳಿಸಲಾಗಿದೆ"
            STATUS_REJECTED    -> "❌ ತಿರಸ್ಕರಿಸಲಾಗಿದೆ"
            else               -> status
        }

    val statusEnglish: String
        get() = when (status) {
            STATUS_PENDING     -> "Pending Review"
            STATUS_IN_PROGRESS -> "Being Addressed"
            STATUS_RESOLVED    -> "Cleared ✅"
            STATUS_REJECTED    -> "Report Rejected"
            else               -> status
        }

    val statusColor: String
        get() = when (status) {
            STATUS_PENDING     -> "#FF5722"
            STATUS_IN_PROGRESS -> "#FF9800"
            STATUS_RESOLVED    -> "#4CAF50"
            STATUS_REJECTED    -> "#9E9E9E"
            else               -> "#F44336"
        }

    val timestampFormatted: String
        get() {
            val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(timestamp))
        }

    val hasPhoto: Boolean get() = photoUrl.isNotEmpty()

    fun toMap(): Map<String, Any> = mapOf(
        "id"            to id,
        "reportedBy"    to reportedBy,
        "reporterPhone" to reporterPhone,
        "latitude"      to latitude,
        "longitude"     to longitude,
        "photoUrl"      to photoUrl,
        "description"   to description,
        "status"        to status,
        "timestamp"     to timestamp,
        "streetName"    to streetName,
        "adminNote"     to adminNote
    )
}
