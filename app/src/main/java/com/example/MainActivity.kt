package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.core.configureAppCheck
import com.example.data.AppContainer
import com.example.ui.StudioApp
import com.example.ui.StudioViewModel
import com.example.ui.theme.EditXDevilTheme

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // STEP 2: Enable dark obsidian edge-to-edge chrome
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#0A0A0C")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#121216"))
        )

        // STEP 3: Initialize manual DI container and ViewModel
        appContainer = AppContainer(applicationContext)
        val studioViewModel = ViewModelProvider(
            this,
            StudioViewModel.Factory(appContainer)
        )[StudioViewModel::class.java]

        // STEP 4: Render Jetpack Compose UI
        setContent {
            EditXDevilTheme {
                StudioApp(viewModel = studioViewModel)
            }
        }
    }

    override fun onDestroy() {
        if (::appContainer.isInitialized) {
            appContainer.voiceoverPlayer.shutdown()
        }
        super.onDestroy()
    }
}
