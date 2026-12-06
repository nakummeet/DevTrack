package com.example.devtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.devtrack.ui.navigation.DevTrackNavHost
import com.example.devtrack.ui.theme.DevTrackTheme
import com.example.devtrack.ui.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevTrackTheme(darkTheme = true, dynamicColor = false) {
                // Activity-scoped ViewModel, shared by both screens.
                val taskViewModel: TaskViewModel = viewModel()
                DevTrackNavHost(taskViewModel)
            }
        }
    }
}
