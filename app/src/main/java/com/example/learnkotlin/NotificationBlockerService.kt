package com.example.learnkotlin

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificationBlockerService : NotificationListenerService() {

    companion object {
        var instance: NotificationBlockerService? = null
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn?.let { notification ->
            // Check if this notification is from a blocked app
            val packageName = notification.packageName
            if (AppBlockService.instance?.isAppBlocked(packageName) == true) {
                // Cancel the notification from blocked app
                cancelNotification(notification.key)
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
    }

    fun cancelNotificationsFromApp(packageName: String) {
        try {
            // Cancel all active notifications from the specified app
            activeNotifications.forEach { notification ->
                if (notification.packageName == packageName) {
                    cancelNotification(notification.key)
                }
            }
        } catch (e: Exception) {
            // Handle exception
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}