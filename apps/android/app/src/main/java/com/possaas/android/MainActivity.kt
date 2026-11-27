package com.possaas.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.possaas.android.ui.screens.PosRootScreen
import com.possaas.android.ui.state.PosViewModel
import com.possaas.android.ui.theme.PosAndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val app = application as PosApplication
        setContent {
            PosAndroidTheme {
                val posViewModel: PosViewModel = viewModel(
                    factory = PosViewModel.Factory(app.repository)
                )
                PosRootScreen(viewModel = posViewModel)
            }
        }
    }
}
