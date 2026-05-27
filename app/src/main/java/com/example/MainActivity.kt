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

        setContent {
            val mainViewModel: MainViewModel = viewModel()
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
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
