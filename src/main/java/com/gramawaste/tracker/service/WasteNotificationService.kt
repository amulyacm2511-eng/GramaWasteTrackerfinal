package com.gramawaste.tracker.service

import android.Manifest
import android.app.*
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.gramawaste.tracker.MainActivity
import com.gramawaste.tracker.R

class WasteNotificationService : Service() {

    companion object {
        private const val TAG = "WasteNotificationService"
        const val CHANNEL_ID_ALERT = "waste_alert_channel"
        const val CHANNEL_ID_REMINDER = "waste_reminder_channel"
        const val CHANNEL_ID_BLACKSPOT = "blackspot_channel"

        const val ACTION_NEARBY_ALERT = "ACTION_NEARBY_ALERT"
        const val ACTION_SCHEDULE_REMINDER = "ACTION_SCHEDULE_REMINDER"
        const val ACTION_BLACKSPOT_REPORTED = "ACTION_BLACKSPOT_REPORTED"
        const val ACTION_TRACTOR_ARRIVED = "ACTION_TRACTOR_ARRIVED"

        const val NOTIF_ID_NEARBY = 2001
        const val NOTIF_ID_REMINDER = 2002
        const val NOTIF_ID_BLACKSPOT = 2003
        const val NOTIF_ID_ARRIVED = 2004
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        createAllNotificationChannels()
        Log.d(TAG, "WasteNotificationService created")
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_NEARBY_ALERT -> {
                val streets = intent.getIntExtra("streets_away", 2)
                sendNearbyAlert(streets)
            }
            ACTION_SCHEDULE_REMINDER -> {
                val timeMinutes = intent.getIntExtra("time_minutes", 30)
                sendScheduleReminder(timeMinutes)
            }
            ACTION_BLACKSPOT_REPORTED -> {
                val location = intent.getStringExtra("location_name") ?: "Unknown location"
                sendBlackspotConfirmation(location)
            }
            ACTION_TRACTOR_ARRIVED -> {
                sendTractorArrivedAlert()
            }
        }
        stopSelf()
        return START_NOT_STICKY
    }

    // ─────────────────────────────────────────
    // NOTIFICATION: Tractor Nearby Alert
    // ─────────────────────────────────────────
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun sendNearbyAlert(streetsAway: Int) {
        val title = "🚛 ಕಚರಾ ಗಾಡಿ ಹತ್ತಿರ ಬರುತ್ತಿದೆ!"
        val message = when {
            streetsAway <= 1 -> "ವಾಹನ ನಿಮ್ಮ ಬೀದಿಗೆ ಬರುತ್ತಿದೆ! ತಕ್ಷಣ ಕಸ ತೆಗೆದುಕೊಂಡು ಬನ್ನಿ."
            streetsAway == 2 -> "ವಾಹನ $streetsAway ಬೀದಿ ದೂರದಲ್ಲಿದೆ. ಸಿದ್ಧರಾಗಿ!"
            else -> "ವಾಹನ $streetsAway ಬೀದಿ ದೂರದಲ್ಲಿದೆ."
        }
        val englishSub = "Kachara Gaadi is $streetsAway street(s) away. Get ready!"

        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                putExtra("open_tab", "map")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID_ALERT)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$message\n\n$englishSub"))
            .setSmallIcon(R.mipmap.ic_launcher) // Fixed: using default icon for now
            .setColor(Color.parseColor("#4CAF50"))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setLights(Color.GREEN, 1000, 500)
            .build()

        NotificationManagerCompat.from(this).notify(NOTIF_ID_NEARBY, notification)
        Log.d(TAG, "Nearby alert sent: $streetsAway streets away")
    }

    // ─────────────────────────────────────────
    // NOTIFICATION: Schedule Reminder
    // ─────────────────────────────────────────
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun sendScheduleReminder(timeMinutes: Int) {
        val title = "⏰ ಕಸ ಸಂಗ್ರಹ ಜ್ಞಾಪನೆ"
        val message = "ಇಂದು $timeMinutes ನಿಮಿಷಗಳಲ್ಲಿ ಕಚರಾ ಗಾಡಿ ಬರಲಿದೆ. ಕಸ ತಯಾರಿಡಿ!"
        val englishSub = "Waste collection vehicle arrives in $timeMinutes minutes."

        val notification = NotificationCompat.Builder(this, CHANNEL_ID_REMINDER)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$message\n$englishSub"))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(Color.parseColor("#FF9800"))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(this).notify(NOTIF_ID_REMINDER, notification)
        Log.d(TAG, "Schedule reminder sent: $timeMinutes minutes")
    }

    // ─────────────────────────────────────────
    // NOTIFICATION: Blackspot Reported
    // ─────────────────────────────────────────
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun sendBlackspotConfirmation(locationName: String) {
        val title = "📍 ಬ್ಲ್ಯಾಕ್‌ಸ್ಪಾಟ್ ವರದಿ ಸಲ್ಲಿಸಲಾಗಿದೆ"
        val message = "$locationName ನಲ್ಲಿ ಅಕ್ರಮ ತ್ಯಾಜ್ಯ ವರದಿ ಪಂಚಾಯತ್‌ಗೆ ಕಳಿಸಲಾಗಿದೆ."
        val englishSub = "Blackspot at '$locationName' reported to Panchayat admin."

        val notification = NotificationCompat.Builder(this, CHANNEL_ID_BLACKSPOT)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$message\n\n$englishSub\n\nThank you for helping keep your village clean! 🌿"))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(Color.parseColor("#F44336"))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(this).notify(NOTIF_ID_BLACKSPOT, notification)
        Log.d(TAG, "Blackspot confirmation sent for: $locationName")
    }

    // ─────────────────────────────────────────
    // NOTIFICATION: Tractor Arrived
    // ─────────────────────────────────────────
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun sendTractorArrivedAlert() {
        val title = "🚛 ಕಚರಾ ಗಾಡಿ ಬಂದಿದೆ!"
        val message = "ತಕ್ಷಣ ನಿಮ್ಮ ಕಸ ನೀಡಿ. The collection vehicle has arrived at your street!"

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID_ALERT)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(Color.parseColor("#4CAF50"))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 1000, 300, 1000, 300, 1000))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        NotificationManagerCompat.from(this).notify(NOTIF_ID_ARRIVED, notification)
        Log.d(TAG, "Tractor arrived alert sent")
    }

    // ─────────────────────────────────────────
    // Create Notification Channels
    // ─────────────────────────────────────────
    @RequiresApi(Build.VERSION_CODES.O)
    private fun createAllNotificationChannels() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        // High priority alert channel
        val alertChannel = NotificationChannel(
            CHANNEL_ID_ALERT,
            "Tractor Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when collection tractor is nearby"
            enableLights(true)
            lightColor = Color.GREEN
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 200, 500)
        }

        // Reminder channel
        val reminderChannel = NotificationChannel(
            CHANNEL_ID_REMINDER,
            "Collection Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily waste collection schedule reminders"
        }

        // Blackspot channel
        val blackspotChannel = NotificationChannel(
            CHANNEL_ID_BLACKSPOT,
            "Blackspot Reports",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Confirmations for blackspot reports sent to Panchayat"
        }

        manager.createNotificationChannels(
            listOf(alertChannel, reminderChannel, blackspotChannel)
        )
        Log.d(TAG, "All notification channels created")
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
