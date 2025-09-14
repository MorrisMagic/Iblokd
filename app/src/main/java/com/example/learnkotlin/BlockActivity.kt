package com.example.learnkotlin

import android.app.ActivityManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.learnkotlin.ui.theme.LearnkotlinTheme

class BlockActivity : ComponentActivity() {

    private var blockedAppPackage: String? = null
    private var blockedAppName: String = "App"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make this Activity full-screen and non-dismissible
        setFinishOnTouchOutside(false)

        // Get blocked app package from intent
        blockedAppPackage = intent.getStringExtra("BLOCKED_APP_PACKAGE")
        blockedAppPackage?.let {
            blockedAppName = getAppNameFromPackage(it)
            removeBlockedAppFromRecents(it)
        }

        setContent {
            LearnkotlinTheme {
                BlockScreen(
                    appName = blockedAppName,
                    onExit = {
                        // Exit button → return to Home screen
                        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(homeIntent)
                        finish()
                    }
                )
            }
        }
    }

    override fun onBackPressed() {
        // Disable back button
    }

    // Helper: Get app name from package
    private fun getAppNameFromPackage(packageName: String): String {
        return try {
            val pm = packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName
        }
    }

    // Helper: Remove blocked app from recent tasks
    private fun removeBlockedAppFromRecents(packageName: String) {
        try {
            val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
            am.appTasks.forEach { task ->
                val taskInfo = task.taskInfo
                if (taskInfo.baseIntent.component?.packageName == packageName) {
                    task.finishAndRemoveTask()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

@Composable
fun BlockScreen(appName: String, onExit: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        color = Color.Black
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$appName is Blocked",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Red
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "This app is blocked by your settings.",
                fontSize = 18.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = onExit,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Exit", fontSize = 18.sp)
            }
        }
    }
}
