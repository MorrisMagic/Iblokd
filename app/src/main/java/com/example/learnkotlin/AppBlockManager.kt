package com.example.learnkotlin

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.TextUtils
import android.widget.Toast

object AppBlockManager {

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        try {
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false

            val serviceName = "${context.packageName}/com.example.learnkotlin.AppBlockService"
            return TextUtils.split(enabledServices, ":").any { it.equals(serviceName, ignoreCase = true) }
        } catch (e: Exception) {
            return false
        }
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        try {
            val enabledListeners = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false

            return enabledListeners.contains(context.packageName)
        } catch (e: Exception) {
            return false
        }
    }

    fun requestAccessibilityPermission(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Toast.makeText(
                context,
                "Please enable 'App Block Service' in Accessibility settings",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open accessibility settings", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestNotificationListenerPermission(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Toast.makeText(
                context,
                "Please enable notification access for this app",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open notification settings", Toast.LENGTH_SHORT).show()
        }
    }

    fun isAppBlocked(packageName: String): Boolean {
        return AppBlockService.instance?.isAppBlocked(packageName) ?: false
    }

    fun blockApp(packageName: String) {
        AppBlockService.instance?.addBlockedApp(packageName)
        AppBlockService.instance?.let {
            NotificationHelper.showBlockedAppsNotification(it, it.getBlockedApps())
        }
    }

    fun unblockApp(packageName: String) {
        AppBlockService.instance?.removeBlockedApp(packageName)
        AppBlockService.instance?.let {
            NotificationHelper.showBlockedAppsNotification(it, it.getBlockedApps())
        }
    }

}