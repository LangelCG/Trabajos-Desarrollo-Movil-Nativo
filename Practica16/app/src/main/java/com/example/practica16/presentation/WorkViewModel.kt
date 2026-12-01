package com.example.practica16.presentation

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.practica16.data.DescargaWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EstadoWork(
    val estado: String = "Sin trabajo en cola",
    val progreso: Int = 0,
    val total: Int = 0,
    val mensaje: String = "",
    val restricciones: String = "",
)

class WorkViewModel : ViewModel() {

    private val _estado = MutableStateFlow(EstadoWork())
    val estado: StateFlow<EstadoWork> = _estado.asStateFlow()

    private var workManager: WorkManager? = null
    private var liveDataActual: LiveData<WorkInfo?>? = null
    private var observador: Observer<WorkInfo?>? = null
    private var idTrabajo: java.util.UUID? = null

    fun encolarTarea(context: Context) {
        val wm = WorkManager.getInstance(context)
        workManager = wm

        // Limpia el observador anterior si existe.
        limpiarObservador()

        // Restricciones del sistema: batería no baja + red conectada.
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request: OneTimeWorkRequest = OneTimeWorkRequestBuilder<DescargaWorker>()
            .setConstraints(constraints)
            .build()

        idTrabajo = request.id

        _estado.value = _estado.value.copy(
            restricciones = "Batería no baja · Red conectada",
            estado = "Encolando…",
            progreso = 0,
            total = 0,
            mensaje = "",
        )

        wm.enqueue(request)

        // Observa el estado del trabajo en tiempo real (WorkInfo).
        val ld = wm.getWorkInfoByIdLiveData(request.id)
        val obs = Observer<WorkInfo?> { info ->
            if (info == null) return@Observer
            val progreso = info.progress.getInt(DescargaWorker.KEY_PASO, 0)
            val total = info.progress.getInt(DescargaWorker.KEY_TOTAL, 0)
            val mensaje = info.outputData.getString(DescargaWorker.KEY_MENSAJE) ?: ""
            _estado.value = _estado.value.copy(
                estado = estadoTexto(info.state),
                progreso = progreso,
                total = total,
                mensaje = mensaje,
            )
        }
        liveDataActual = ld
        observador = obs
        ld.observeForever(obs)
    }

    private fun limpiarObservador() {
        val ld = liveDataActual
        val obs = observador
        if (ld != null && obs != null) {
            ld.removeObserver(obs)
        }
        liveDataActual = null
        observador = null
    }

    private fun estadoTexto(state: WorkInfo.State): String = when (state) {
        WorkInfo.State.ENQUEUED -> "En cola (esperando restricciones)"
        WorkInfo.State.RUNNING -> "Ejecutando…"
        WorkInfo.State.SUCCEEDED -> "Completado"
        WorkInfo.State.FAILED -> "Fallido"
        WorkInfo.State.CANCELLED -> "Cancelado"
        WorkInfo.State.BLOCKED -> "Bloqueado"
    }

    fun cancelarTarea() {
        val id = idTrabajo ?: return
        workManager?.cancelWorkById(id)
        limpiarObservador()
        _estado.value = _estado.value.copy(estado = "Cancelado")
    }

    override fun onCleared() {
        super.onCleared()
        limpiarObservador()
    }
}
