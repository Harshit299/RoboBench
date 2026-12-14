package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.robobench.ui.RoboBenchApp
import com.example.robobench.ui.RoboBenchViewModel
import com.example.ui.theme.RoboBenchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: RoboBenchViewModel = viewModel()
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            RoboBenchTheme(darkTheme = prefs.isDarkTheme) {
                RoboBenchApp(vm = vm)
            }
        }
    }
}
