package com.gramawaste.tracker.service

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.google.firebase.database.*
import com.gramawaste.tracker.MainActivity
import com.gramawaste.tracker.R
import com.gramawaste.tracker.model.TractorLocation
import com.gramawaste.tracker.utils.Constants
import com.gramawaste.tracker.utils.DistanceUtils

class TractorTrackingService : Service() {

    companion object {
        private const val TAG = "TractorTrackingService"
        const val CHANNEL_ID = "tractor_tracking_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "ACTION_START_TRACKING"
        const val ACTION_STOP = "ACTION_STOP_TRACKING"
    }

    private lateinit var database: DatabaseReference
    private var userLat: Double = 0.0
    private var userLng: Double = 0.0
    private var isNearbyAlertSent = false
    private var valueEventListener: ValueEventListener? = null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        database = FirebaseDatabase.getInstance().getReference(TractorLocation.FIREBASE_PATH)
        createNotificationChannel()
        Log.d(TAG, "TractorTrackingService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                userLat = intent.getDoubleExtra("user_lat", 0.0)
                userLng = intent.getDoubleExtra("user_lng", 0.0)
                startForegroundService()
                startListeningToFirebase()
            }
            ACTION_STOP -> {
                stopTracking()
            }
        }
        return START_STICKY
    }

    private fun startForegroundService() {
        val notification = buildNotification("ಕಸ ಸಂಗ್ರಹ ವಾಹನ ಟ್ರ್ಯಾಕ್ ಆಗುತ್ತಿದೆ...", "Tracking tractor location")
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun startListeningToFirebase() {
        // Remove existing listener if any
        valueEventListener?.let { database.removeEventListener(it) }

        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tractorLocation = snapshot.getValue(TractorLocation::class.java) ?: return
                handleTractorLocationUpdate(tractorLocation)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Firebase read failed: ${error.message}")
            }
        }
        database.addValueEventListener(valueEventListener!!)
    }

    private fun handleTractorLocationUpdate(tractorLocation: TractorLocation) {
        if (userLat == 0.0 || userLng == 0.0) return

        val distanceMeters = DistanceUtils.calculateDistance(
            userLat, userLng,
            tractorLocation.latitude, tractorLocation.longitude
        )

        val distanceStreets = DistanceUtils.metersToStreets(distanceMeters)

        Log.d(TAG, "Tractor is $distanceMeters meters away (~$distanceStreets streets)")

        // Broadcast location update to UI
        val broadcastIntent = Intent(Constants.ACTION_TRACTOR_LOCATION_UPDATE).apply {
            putExtra("tractor_lat", tractorLocation.latitude)
            putExtra("tractor_lng", tractorLocation.longitude)
            putExtra("distance_meters", distanceMeters)
            putExtra("distance_streets", distanceStreets)
            putExtra("status", tractorLocation.status)
        }
        sendBroadcast(broadcastIntent)

        // Send nearby alert if within 2 streets (~400m)
        if (distanceMeters <= 400 && !isNearbyAlertSent) {
            isNearbyAlertSent = true
            sendNearbyAlert(distanceStreets)
        }

        // Reset alert flag if tractor moves far away
        if (distanceMeters > 600) {
            isNearbyAlertSent = false
        }

        // Update foreground notification
        updateNotification(distanceMeters, distanceStreets)
    }

    private fun sendNearbyAlert(streets: Int) {
        val notificationIntent = Intent(this, WasteNotificationService::class.java).apply {
            action = WasteNotificationService.ACTION_NEARBY_ALERT
            putExtra("streets_away", streets)
        }
        startService(notificationIntent)
        Log.d(TAG, "Nearby alert triggered: $streets streets away")
    }

    private fun updateNotification(distanceMeters: Double, streets: Int) {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val title = if (distanceMeters <= 400)
            "🚛 ವಾಹನ $streets ಬೀದಿ ದೂರದಲ್ಲಿದೆ!"
        else
            "ಕಸ ಸಂಗ್ರಹ ವಾಹನ ಟ್ರ್ಯಾಕ್ ಆಗುತ್ತಿದೆ"
        val text = "ದೂರ: ${"%.0f".format(distanceMeters)} ಮೀಟರ್ (~$streets ಬೀದಿ)"
        val notification = buildNotification(title, text)
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(title: String, text: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Tractor Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Tracks the waste collection tractor in real-time"
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun stopTracking() {
        valueEventListener?.let { database.removeEventListener(it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
        Log.d(TAG, "TractorTrackingService stopped")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let { database.removeEventListener(it) }
        Log.d(TAG, "TractorTrackingService destroyed")
    }
}
