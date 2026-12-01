package com.example.practica17.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del patrón MVVM: mantiene el estado de la UI en un
 * MutableStateFlow y lo expone como StateFlow inmutable a la vista.
 */
class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    /** Simula una operación asíncrona (petición de red / base de datos). */
    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            delay(3000) // Tiempo de "carga"

            // Simulación: 3 de cada 4 intentos tienen éxito.
            val exito = (1..4).random() != 4
            if (exito) {
                _uiState.value = UiState.Success(
                    listOf(
                        "Producto 1 — Disponible",
                        "Producto 2 — Disponible",
                        "Producto 3 — Agotado",
                        "Producto 4 — Disponible",
                    )
                )
            } else {
                _uiState.value = UiState.Error(
                    "No se pudo conectar con el servidor. Revisa tu red."
                )
            }
        }
    }

    /** Reinicia el ciclo de estados para la demostración. */
    fun reintentar() = cargarDatos()

    /** Fuerza el escenario de error para la demostración. */
    fun simularError() {
        _uiState.value = UiState.Error(
            "No se pudo conectar con el servidor. Revisa tu red."
        )
    }
}
