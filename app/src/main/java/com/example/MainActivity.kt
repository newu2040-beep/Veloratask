package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainViewModel
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.VeloraTasksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Full Edge-to-Edge support
        enableEdgeToEdge()

        // Ask for runtime notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val launcher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (isGranted) {
                    android.util.Log.d("MainActivity", "Notifications allowed by user")
                } else {
                    android.util.Log.w("MainActivity", "Notifications denied by user")
                }
            }
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val mainViewModel = androidx.lifecycle.ViewModelProvider(this)[MainViewModel::class.java]

        // Custom Sound Picker result receiver
        val ringtoneLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) {
                val ringtoneUri = result.data?.getParcelableExtra<android.net.Uri>(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                if (ringtoneUri != null) {
                    val ringtoneName = android.media.RingtoneManager.getRingtone(this, ringtoneUri)?.getTitle(this) ?: "Custom Accent Sound"
                    mainViewModel.customNotificationSoundUri.value = ringtoneUri.toString()
                    mainViewModel.customNotificationSoundName.value = ringtoneName
                }
            }
        }

        setContent {
            val currentTheme by mainViewModel.currentTheme.collectAsState()
            val isDarkTheme by mainViewModel.isDarkMode.collectAsState()

            VeloraTasksTheme(
                selectedTheme = currentTheme,
                darkTheme = isDarkTheme
            ) {
                var selectedTab by remember { mutableIntStateOf(0) }

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold"),
                    contentWindowInsets = WindowInsets.systemBars,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            tonalElevation = 8.dp
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Planner Tab") },
                                label = { Text("Planner", fontSize = 11.sp) },
                                modifier = Modifier.testTag("tab_planner")
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Outlined.HourglassEmpty, contentDescription = "Focus Tab") },
                                label = { Text("Focus Room", fontSize = 11.sp) },
                                modifier = Modifier.testTag("tab_focus")
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings Tab") },
                                label = { Text("Settings", fontSize = 11.sp) },
                                modifier = Modifier.testTag("tab_settings")
                            )
                        }
                    }
                ) { innerPadding ->
                    when (selectedTab) {
                        0 -> PlannerScreen(
                            viewModel = mainViewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                        1 -> FocusScreen(
                            viewModel = mainViewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                        2 -> SettingsScreen(
                            viewModel = mainViewModel,
                            onPickCustomSound = {
                                val intent = android.content.Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                    putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TYPE, android.media.RingtoneManager.TYPE_NOTIFICATION)
                                    putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Push Notification Sound")
                                    val currentUri = mainViewModel.customNotificationSoundUri.value
                                    if (currentUri.isNotEmpty()) {
                                        putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, android.net.Uri.parse(currentUri))
                                    }
                                }
                                ringtoneLauncher.launch(intent)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
