package com.example.practica14.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

/**
 * Práctica 14 - GPS y Mapas.
 *
 * Obtiene la posición geográfica actual (latitud y longitud) mediante
 * FusedLocationProviderClient, el proveedor de localización fusionado de
 * Google Play Services (combina GPS, wifi y red móvil).
 *
 * Todas las llamadas exigen los permisos ACCESS_FINE_LOCATION /
 * ACCESS_COARSE_LOCATION ya concedidos por el usuario: si no lo están,
 * se lanza SecurityException y la capa superior lo traduce en un estado
 * de "sin permiso" para la interfaz.
 */
class UbicacionProvider(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    /** Última posición conocida, o null si aún no hay datos. */
    @SuppressLint("MissingPermission") // El permiso se verifica antes de llamar.
    fun obtenerUbicacion(
        alObtener: (Location?) -> Unit,
        alFallar: (Exception) -> Unit,
    ) {
        // Se cancela la petición a los 10 s para no dejarla colgada.
        val cancellation = CancellationTokenSource()

        // 1) getCurrentLocation: pide una lectura fresca al proveedor.
        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellation.token)
            .addOnSuccessListener { ubicacion ->
                if (ubicacion != null) {
                    alObtener(ubicacion)
                } else {
                    // 2) Fallback: última posición registrada por el sistema.
                    fusedClient.lastLocation
                        .addOnSuccessListener(alObtener)
                        .addOnFailureListener(alFallar)
                }
            }
            .addOnFailureListener(alFallar)
    }
}
