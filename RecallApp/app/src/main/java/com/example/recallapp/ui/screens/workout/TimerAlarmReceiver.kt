package com.example.recallapp.ui.screens.workout

import android.Manifest
import android.content.BroadcastReceiver
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class TimerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        // Save the completed timer state.
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STATUS, "FINISHED")
            .putLong(KEY_END_TIME, 0L)
            .putInt(KEY_REMAINING_SECONDS, 0)
            .apply()

        createNotificationChannel(context)

        // Android 13+ requires notification permission.
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(
            context,
            WorkoutTimerViewModel.CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Focus session completed! 🎉")
            .setContentText("Great work! Take a short break and recharge.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        "Great work! You've completed your focus session. " +
                                "Take a short break, relax, and recharge."
                    )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        manager.notify(
            WorkoutTimerViewModel.NOTIFICATION_ID,
            notification
        )
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                WorkoutTimerViewModel.CHANNEL_ID,
                "Workout Timer",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val PREFS_NAME = "workout_timer_prefs"
        const val KEY_STATUS = "timer_status"
        const val KEY_END_TIME = "timer_end_time"
        const val KEY_REMAINING_SECONDS = "timer_remaining_seconds"
        const val KEY_TOTAL_SECONDS = "timer_total_seconds"
    }
}