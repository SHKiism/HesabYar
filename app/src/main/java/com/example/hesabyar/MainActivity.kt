package com.example.hesabyar

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hesabyar.data.local.prefs.PreferenceManager
import com.example.hesabyar.ui.navigation.DashboardRoute
import com.example.hesabyar.ui.navigation.HesabYarNavGraph
import com.example.hesabyar.ui.navigation.LoginRoute
import com.example.hesabyar.ui.navigation.SplashRoute
import com.example.hesabyar.ui.theme.HesabYarTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by preferenceManager.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            HesabYarTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    var showExitDialog by remember { mutableStateOf(false) }
                    val context = LocalContext.current
                    
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    BackHandler {
                        // Check if current route is a root route that should show exit dialog
                        // Using route string comparison for simplicity as destination.route is string based in NavController
                        // In Nav 2.8.0+, we can also check destination.hasRoute<DashboardRoute>()
                        if (currentRoute?.contains("DashboardRoute") == true || currentRoute?.contains("LoginRoute") == true) {
                            showExitDialog = true
                        } else {
                            if (!navController.popBackStack()) {
                                showExitDialog = true
                            }
                        }
                    }

                    if (showExitDialog) {
                        AlertDialog(
                            onDismissRequest = { showExitDialog = false },
                            title = { Text("Exit App") },
                            text = { Text("Are you sure you want to exit HesabYar?") },
                            confirmButton = {
                                TextButton(onClick = { (context as? Activity)?.finish() }) {
                                    Text("Yes", color = Color(0xFF0D631B))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showExitDialog = false }) {
                                    Text("No", color = Color.Gray)
                                }
                            },
                            containerColor = Color(0xFFF3FAFF)
                        )
                    }

                    HesabYarNavGraph(navController = navController)
                }
            }
        }
    }
}
