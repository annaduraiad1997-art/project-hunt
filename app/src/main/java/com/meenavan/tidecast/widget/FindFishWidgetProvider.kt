package com.meenavan.tidecast.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.meenavan.tidecast.MainActivity
import com.meenavan.tidecast.R

/**
 * Glassmorphic Android Home Screen Widget displaying today's High Tide times
 * and Surf Fishing activity weightage % for the user's selected beach spot.
 */
class FindFishWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(appWidgetId, buildViews(context))
        }
    }

    companion object {
        private const val PREFS_NAME = "tidecast_prefs"
        private const val KEY_SPOT = "widget_spot_name"
        private const val KEY_HIGH_TIDE = "widget_high_tide_text"
        private const val KEY_SURF_WINDOW = "widget_surf_window_text"
        private const val KEY_SURF_SCORE = "widget_surf_score"

        fun saveSnapshot(
            context: Context,
            spotName: String,
            highTideSummary: String,
            surfWindow: String,
            surfScore: Int
        ) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SPOT, spotName)
                .putString(KEY_HIGH_TIDE, highTideSummary)
                .putString(KEY_SURF_WINDOW, surfWindow)
                .putInt(KEY_SURF_SCORE, surfScore)
                .apply()
            updateAll(context)
        }

        fun updateAll(context: Context) {
            runCatching {
                val manager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, FindFishWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component)
                if (ids.isNotEmpty()) {
                    val views = buildViews(context)
                    for (id in ids) {
                        manager.updateAppWidget(id, views)
                    }
                }
            }
        }

        private fun buildViews(context: Context): RemoteViews {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val spot = prefs.getString(KEY_SPOT, "Open Find Fish to sync spot") ?: "Find Fish"
            val highTide = prefs.getString(KEY_HIGH_TIDE, "High Tide: --") ?: "High Tide: --"
            val surfWindow = prefs.getString(KEY_SURF_WINDOW, "Best Surf Time: --") ?: "Best Surf Time: --"
            val score = prefs.getInt(KEY_SURF_SCORE, -1)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                1001,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            return RemoteViews(context.packageName, R.layout.widget_find_fish).apply {
                setTextViewText(R.id.widget_spot_name, spot)
                setTextViewText(R.id.widget_high_tide, highTide)
                setTextViewText(R.id.widget_surf_window, surfWindow)
                setTextViewText(
                    R.id.widget_score_badge,
                    if (score >= 0) "Surf Weight $score%" else "Surf --%"
                )
                setOnClickPendingIntent(R.id.widget_root, pending)
            }
        }
    }
}
