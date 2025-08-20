package com.example.simpleclock.data.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.os.Build

object NotificationUtils {
    const val ALARM_CHANNEL_ID = "alarm_channel"

    fun createAlarmChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(ALARM_CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    ALARM_CHANNEL_ID,
                    "Alarm",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifikasi untuk alarm"
                    enableLights(true)
                    lightColor = Color.RED
                    enableVibration(true)
                    setBypassDnd(true)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                }
                nm.createNotificationChannel(ch)
            }
        }
    }
}
