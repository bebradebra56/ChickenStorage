package com.chiking.storgasoft

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiking.storgasoft.data.model.ThemeMode
import com.chiking.storgasoft.ui.navigation.AppNavigation
import com.chiking.storgasoft.ui.theme.ChickenStorageTheme
import com.chiking.storgasoft.viewmodel.EggViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: EggViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()
            var currentTheme by remember { mutableStateOf(ThemeMode.LIGHT) }
            
            LaunchedEffect(settings) {
                currentTheme = settings.themeMode
            }
            
            ChickenStorageTheme(
                darkTheme = currentTheme == ThemeMode.DARK,
                farmTheme = currentTheme == ThemeMode.FARM
            ) {
                AppNavigation(
                    onThemeChange = { theme ->
                        currentTheme = theme
                    },
                    viewModel = viewModel
                )
            }
        }
    }
}