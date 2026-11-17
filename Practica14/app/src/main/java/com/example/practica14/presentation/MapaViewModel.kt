package com.example.practica14.presentation

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import com.example.practica14.data.UbicacionProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/** Estado de la pantalla del mapa. */
data class EstadoMapa(
    /** true cuando ya se concedieron los permisos de ubicación. */
    val permisoConcedido: Boolean = false,
    /** true mientras se consulta al proveedor de localización. */
    val cargando: Boolean = false,
    /** Coordenadas obtenidas; null hasta que haya una lectura válida. */
    val latitud: Double? = null,
    val longitud: Double? = null,
    /** Altitud en metros, si el proveedor la reporta. */
    val altitud: Double? = null,
    /** Precisión horizontal en metros. */
    val precision: Float? = null,
    /** Mensaje de error o de permiso denegado, si lo hay. */
    val mensaje: String? = null,
)

/**
 * ViewModel de la Práctica 14: gestiona el permiso de ubicación y la
 * consulta de coordenadas con FusedLocationProviderClient, exponiendo
 * un único estado inmutable a la interfaz Compose.
 */
class MapaViewModel(application: Application) : AndroidViewModel(application) {

    private val ubicacionProvider = UbicacionProvider(application)

    private val _estado = MutableStateFlow(EstadoMapa())
    val estado: StateFlow<EstadoMapa> = _estado

    /** La interfaz avisa aquí cuando el usuario responde al diálogo de permisos. */
    fun onPermisoResultado(concedido: Boolean) {
        _estado.update { it.copy(permisoConcedido = concedido) }
        if (concedido) {
            obtenerUbicacion()
        } else {
            _estado.update {
                it.copy(
                    cargando = false,
                    mensaje = "Permiso de ubicación denegado. Concédelo en Ajustes para ver el mapa.",
                )
            }
        }
    }

    /** Consulta la posición actual (se llama al conceder el permiso y al pulsar "Actualizar"). */
    fun obtenerUbicacion() {
        if (!_estado.value.permisoConcedido) return

        _estado.update { it.copy(cargando = true, mensaje = null) }

        ubicacionProvider.obtenerUbicacion(
            alObtener = { loc: Location? ->
                if (loc != null) {
                    _estado.update {
                        it.copy(
                            cargando = false,
                            latitud = loc.latitude,
                            longitud = loc.longitude,
                            altitud = if (loc.hasAltitude()) loc.altitude else null,
                            precision = if (loc.hasAccuracy()) loc.accuracy else null,
                            mensaje = null,
                        )
                    }
                } else {
                    _estado.update {
                        it.copy(
                            cargando = false,
                            mensaje = "Sin señal de ubicación. Intenta de nuevo en un momento.",
                        )
                    }
                }
            },
            alFallar = { e ->
                _estado.update {
                    it.copy(cargando = false, mensaje = "Error al obtener la ubicación: ${e.message}")
                }
            },
        )
    }

    /** Descarta el mensaje mostrado (botón de cerrar aviso). */
    fun descartarMensaje() {
        _estado.update { it.copy(mensaje = null) }
    }
}
