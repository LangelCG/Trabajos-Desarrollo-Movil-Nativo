package com.example.practica13

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.practica13.presentation.SensorScreen
import com.example.practica13.presentation.SensorViewModel
import com.example.practica13.ui.theme.Practica13Theme

class MainActivity : ComponentActivity() {

    private val viewModel: SensorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica13Theme {
                val estado by viewModel.estado.collectAsState()
                SensorScreen(
                    estado = estado,
                    sensorDisponible = viewModel.sensorDisponible
                )
            }
        }
    }

    // Ciclo de vida del sensor: se registra al volver a primer plano
    // y se libera al salir, evitando fugas de batería y de memoria.
    override fun onStart() {
        super.onStart()
        viewModel.registrarSensor()
    }

    override fun onStop() {
        viewModel.detenerSensor()
        super.onStop()
    }
}
