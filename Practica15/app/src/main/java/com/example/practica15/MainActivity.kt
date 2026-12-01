package com.example.practica15

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.practica15.presentation.NotificacionScreen
import com.example.practica15.presentation.NotificacionViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: NotificacionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotificacionScreen(viewModel = viewModel)
        }
    }
}
