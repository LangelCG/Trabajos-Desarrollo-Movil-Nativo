package com.example.practica14

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.practica14.presentation.MapaScreen
import com.example.practica14.presentation.MapaViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MapaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val estado by viewModel.estado.collectAsState()
            MapaScreen(
                estado = estado,
                onPermisoResultado = viewModel::onPermisoResultado,
                onActualizar = viewModel::obtenerUbicacion,
                onDescartarMensaje = viewModel::descartarMensaje,
            )
        }
    }
}
