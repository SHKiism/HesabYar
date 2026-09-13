package com.example.hesabyar

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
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

import androidx.appcompat.app.AppCompatDelegate

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    
    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val savedThemeMode = preferenceManager.getThemeMode()
        val nightMode = when (savedThemeMode) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)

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
                            title = { Text(stringResource(R.string.exit_title), color = MaterialTheme.colorScheme.onSurface) },
                            text = { Text(stringResource(R.string.exit_message), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                            confirmButton = {
                                TextButton(onClick = { (context as? Activity)?.finish() }) {
                                    Text(stringResource(R.string.action_yes), color = MaterialTheme.colorScheme.primary)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showExitDialog = false }) {
                                    Text(stringResource(R.string.action_no), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    }

                    HesabYarNavGraph(navController = navController)
                }
            }
        }
    }
}
