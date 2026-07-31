package com.example.cyberpath.utils

import android.content.Context

class NotificationPreferences(context: Context) {

    private val prefs =
        context.getSharedPreferences(
            "notification_prefs",
            Context.MODE_PRIVATE
        )

    companion object {
        private const val LAST_NOTIFICATION_TIME = "last_notification_time"

        // 1 hour
        const val NOTIFICATION_INTERVAL =
            60 * 60 * 1000L
    }

    fun canShowNotification(): Boolean {

        val lastTime =
            prefs.getLong(
                LAST_NOTIFICATION_TIME,
                0L
            )

        return System.currentTimeMillis() - lastTime >=
                NOTIFICATION_INTERVAL
    }

    fun saveNotificationTime() {

        prefs.edit()
            .putLong(
                LAST_NOTIFICATION_TIME,
                System.currentTimeMillis()
            )
            .apply()

    }
}