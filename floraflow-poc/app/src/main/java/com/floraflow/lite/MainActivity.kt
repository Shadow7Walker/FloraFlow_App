package com.floraflow.lite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import com.floraflow.lite.ui.FloraLiteViewModel
import com.floraflow.lite.ui.screens.FloraLiteScreen
import com.floraflow.lite.ui.theme.BackgroundDark
import com.floraflow.lite.ui.theme.FloraFlowLiteTheme
import com.floraflow.lite.ui.theme.SurfaceDark

class MainActivity : ComponentActivity() {

    private val viewModel: FloraLiteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(BackgroundDark.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(SurfaceDark.toArgb())
        )

        setContent {
            FloraFlowLiteTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundDark
                ) {
                    FloraLiteScreen(viewModel = viewModel)
                }
            }
        }
    }
}

