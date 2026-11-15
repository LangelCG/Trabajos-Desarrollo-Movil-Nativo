package com.example.practica13.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.practica13.data.AcelerometroSensor
import com.example.practica13.data.EstadoSensor
import kotlinx.coroutines.flow.StateFlow

/**
 * ViewModel que expone el estado del acelerómetro a la interfaz Compose.
 * Gestiona el ciclo de vida del sensor junto con la actividad.
 */
class SensorViewModel(application: Application) : AndroidViewModel(application) {

    private val acelerometro = AcelerometroSensor(application)

    val estado: StateFlow<EstadoSensor> = acelerometro.estado

    val sensorDisponible: Boolean get() = acelerometro.disponible

    fun registrarSensor() = acelerometro.registrar()

    fun detenerSensor() = acelerometro.detener()

    override fun onCleared() {
        acelerometro.liberar()
        super.onCleared()
    }
}
