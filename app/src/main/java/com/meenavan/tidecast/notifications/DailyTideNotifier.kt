package com.meenavan.tidecast.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.meenavan.tidecast.MainActivity
import com.meenavan.tidecast.R
import java.util.Calendar

/**
 * Swipe-to-dismiss daily High Tide & Surf Fishing weightage notification.
 * Uses setOngoing(false) + setAutoCancel(true) so swiping away immediately hides it.
 */
object DailyTideNotifier {
    private const val CHANNEL_ID = "find_fish_daily_tide"
    private const val NOTIFICATION_ID = 7001
    private const val PREFS_NAME = "tidecast_prefs"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily High Tide Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily High Tide times and Surf Fishing activity weightage"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun showDailyHighTideNotification(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val spot = prefs.getString("widget_spot_name", "Find Fish") ?: "Find Fish"
        val highTide = prefs.getString("widget_high_tide_text", "High Tide: open app to sync") ?: "High Tide: --"
        val surfWindow = prefs.getString("widget_surf_window_text", "Surf Fishing window ready") ?: ""
        val score = prefs.getInt("widget_surf_score", -1)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            2001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (score >= 0) "$spot • Surf $score%" else "$spot • Daily High Tide"
        val body = "$highTide\n$surfWindow"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(highTide)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(false)      // Swipe left/right cleanly hides it!
            .setAutoCancel(true)    // Tap opens app & dismisses notification
            .setContentIntent(contentPending)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    fun scheduleDailyMorningAlert(context: Context, enabled: Boolean) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, DailyTideNotificationReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            3001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            alarm.cancel(pending)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 5)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        runCatching {
            alarm.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pending
            )
        }
    }
}

class DailyTideNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        DailyTideNotifier.showDailyHighTideNotification(context)
    }
}
