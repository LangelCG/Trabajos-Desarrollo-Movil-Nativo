package com.example.practica16.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay

/**
 * Práctica 16 - Tareas en Segundo Plano con WorkManager.
 *
 * Worker que simula una tarea diferible (descarga/sincronización de datos)
 * en segundo plano. WorkManager garantiza su ejecución aunque la app
 * se cierre, respetando las restricciones (Constraints) configuradas.
 */
class DescargaWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Simulación de una tarea larga: descarga en varios pasos.
        val pasos = 5
        for (paso in 1..pasos) {
            // Publica el progreso para que la UI lo observe en tiempo real.
            setProgress(
                androidx.work.Data.Builder()
                    .putInt(KEY_PASO, paso)
                    .putInt(KEY_TOTAL, pasos)
                    .build()
            )
            delay(1000)
        }
        return Result.success(
            androidx.work.Data.Builder()
                .putString(KEY_MENSAJE, "Tarea completada: $pasos pasos ejecutados")
                .build()
        )
    }

    companion object {
        const val KEY_PASO = "paso"
        const val KEY_TOTAL = "total"
        const val KEY_MENSAJE = "mensaje"
        const val NOMBRE_TRABAJO = "descarga_simulada"
    }
}
