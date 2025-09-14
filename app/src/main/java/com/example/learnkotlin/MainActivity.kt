package com.example.learnkotlin

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

import com.example.learnkotlin.ui.theme.LearnkotlinTheme

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val requestNotificationListenerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request POST_NOTIFICATIONS permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            LearnkotlinTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    AppContent()
                }
            }
        }
    }

    fun requestNotificationListenerPermission() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        requestNotificationListenerLauncher.launch(intent)
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    var isAccessibilityEnabled by remember { mutableStateOf(AppBlockManager.isAccessibilityServiceEnabled(context)) }
    var isNotificationEnabled by remember { mutableStateOf(AppBlockManager.isNotificationListenerEnabled(context)) }

    LaunchedEffect(Unit) {
        isAccessibilityEnabled = AppBlockManager.isAccessibilityServiceEnabled(context)
        isNotificationEnabled = AppBlockManager.isNotificationListenerEnabled(context)
        if (!isNotificationEnabled) {
            (context as? MainActivity)?.requestNotificationListenerPermission()
        }
    }

    if (!isAccessibilityEnabled || !isNotificationEnabled) {
        ServicesNotEnabledScreen(
            isAccessibilityEnabled = isAccessibilityEnabled,
            isNotificationEnabled = isNotificationEnabled,
            onCheckStatus = {
                isAccessibilityEnabled = AppBlockManager.isAccessibilityServiceEnabled(context)
                isNotificationEnabled = AppBlockManager.isNotificationListenerEnabled(context)
            }
        )
    } else {
        InstalledAppsList()
    }
}

@Composable
fun ServicesNotEnabledScreen(
    isAccessibilityEnabled: Boolean,
    isNotificationEnabled: Boolean,
    onCheckStatus: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.White
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text("Permissions Required", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        ServiceStatusItemMinimal(
            enabled = isAccessibilityEnabled,
            title = "App Blocking Service",
            description = "Required to block apps from opening",
            onEnable = { AppBlockManager.requestAccessibilityPermission(context) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        ServiceStatusItemMinimal(
            enabled = isNotificationEnabled,
            title = "Notification Blocker",
            description = "Required to block notifications from blocked apps",
            onEnable = { AppBlockManager.requestNotificationListenerPermission(context) }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onCheckStatus) {
            Text("Check Status Again")
        }
    }
}

@Composable
fun ServiceStatusItemMinimal(
    enabled: Boolean,
    title: String,
    description: String,
    onEnable: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (enabled) Icons.Default.CheckCircle else Icons.Default.Notifications,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, color = Color.White, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(description, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))
            if (!enabled) Button(onClick = onEnable, modifier = Modifier.fillMaxWidth()) {
                Text("Enable")
            } else {
                Text("✓ Enabled", color = Color.White, modifier = Modifier.align(Alignment.End))
            }
        }
    }
}

@Composable
fun InstalledAppsList() {
    val context = LocalContext.current
    val packageManager = context.packageManager

    // Only store metadata (packageName + label), no icons upfront
    val installedApps = remember {
        packageManager.getInstalledApplications(0)
            .filter { (it.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0 }
            .sortedBy { it.loadLabel(packageManager).toString() }
            .map { appInfo ->
                Pair(appInfo.packageName, appInfo.loadLabel(packageManager).toString())
            }
    }

    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }

    Column {
        // Search bar
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.DarkGray.copy(alpha = 0.8f)),
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
            },
            placeholder = { Text("Search apps…", color = Color.Gray) },
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            singleLine = true
        )

        val filteredApps = installedApps.filter { (_, label) ->
            label.contains(searchQuery.text, ignoreCase = true)
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredApps) { (packageName, appName) ->
                AppListItemMinimal(
                    packageName = packageName,
                    appName = appName
                )
                Divider(color = Color.Gray.copy(alpha = 0.2f))
            }
        }
    }
}

@Composable
fun AppListItemMinimal(
    packageName: String,
    appName: String
) {
    val context = LocalContext.current
    val packageManager = context.packageManager

    // Lazy load app icon (per item)
    val appIcon by remember(packageName) {
        mutableStateOf(
            try {
                packageManager.getApplicationIcon(packageName)
                    .toBitmap(96, 96)
                    .asImageBitmap()
            } catch (e: Exception) {
                null
            }
        )
    }

    val isBlocked = remember { mutableStateOf(AppBlockManager.isAppBlocked(packageName)) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (appIcon != null) {
            Image(
                bitmap = appIcon!!,
                contentDescription = appName,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.Gray)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(appName, color = Color.White, style = MaterialTheme.typography.bodyLarge)
            if (isBlocked.value) {
                Text("Blocked", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            }
        }
        Switch(
            checked = isBlocked.value,
            onCheckedChange = { blocked ->
                if (blocked) AppBlockManager.blockApp(packageName)
                else AppBlockManager.unblockApp(packageName)
                isBlocked.value = blocked
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                uncheckedThumbColor = Color.Gray,
                checkedTrackColor = Color.White.copy(alpha = 0.3f),
                uncheckedTrackColor = Color.Gray.copy(alpha = 0.3f)
            )
        )
    }
}
