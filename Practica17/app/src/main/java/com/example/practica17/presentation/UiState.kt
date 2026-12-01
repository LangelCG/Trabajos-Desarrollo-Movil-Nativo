package com.example.practica17.presentation

/**
 * Práctica 17 - Arquitectura MVVM y Manejo de Estados.
 *
 * Clase sellada que modela los estados de la interfaz de usuario.
 * Tres escenarios: Carga (Loading), Éxito (Success) y Error (Error).
 */
sealed interface UiState {
    data object Loading : UiState
    data class Success(val datos: List<String>) : UiState
    data class Error(val mensaje: String) : UiState
}
