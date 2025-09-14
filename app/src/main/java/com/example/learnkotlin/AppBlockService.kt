package com.example.learnkotlin

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.view.accessibility.AccessibilityEvent

class AppBlockService : AccessibilityService() {

    companion object {
        private const val PREFS_NAME = "AppBlockPrefs"
        private const val BLOCKED_APPS_KEY = "blocked_apps"
        var instance: AppBlockService? = null
    }

    private lateinit var prefs: SharedPreferences
    private val blockedPackages = HashSet<String>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadBlockedApps()
        configureService()

        // Show current blocked apps notification
        NotificationHelper.showBlockedAppsNotification(this, getBlockedApps())
    }

    private fun loadBlockedApps() {
        val blockedAppsString = prefs.getString(BLOCKED_APPS_KEY, "") ?: ""
        blockedPackages.clear()
        blockedPackages.addAll(blockedAppsString.split(",").filter { it.isNotBlank() })
    }

    private fun saveBlockedApps() {
        prefs.edit().putString(BLOCKED_APPS_KEY, blockedPackages.joinToString(",")).apply()
    }

    private fun configureService() {
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
            notificationTimeout = 100
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let {
            if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                val packageName = event.packageName?.toString()
                packageName?.let {
                    if (blockedPackages.contains(packageName)) {
                        // Launch BlockActivity
                        val intent = Intent(this, BlockActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            putExtra("BLOCKED_APP_PACKAGE", packageName)
                        }
                        startActivity(intent)

                        // Kill blocked app background process
                        killBlockedApp(packageName)
                    }
                }
            }
        }
    }

    override fun onInterrupt() {}

    fun addBlockedApp(packageName: String) {
        blockedPackages.add(packageName)
        saveBlockedApps()
        NotificationHelper.showBlockedAppsNotification(this, getBlockedApps())
        cancelAppNotifications(packageName)
    }

    fun removeBlockedApp(packageName: String) {
        blockedPackages.remove(packageName)
        saveBlockedApps()
        NotificationHelper.showBlockedAppsNotification(this, getBlockedApps())
    }

    fun isAppBlocked(packageName: String) = blockedPackages.contains(packageName)

    fun getBlockedApps(): Set<String> = HashSet(blockedPackages)

    private fun cancelAppNotifications(packageName: String) {
        NotificationBlockerService.instance?.cancelNotificationsFromApp(packageName)
    }

    private fun killBlockedApp(packageName: String) {
        try {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            am.killBackgroundProcesses(packageName)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }
}
