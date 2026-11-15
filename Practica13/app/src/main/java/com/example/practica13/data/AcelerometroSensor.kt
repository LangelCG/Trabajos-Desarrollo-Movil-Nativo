package com.example.practica13.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.sqrt

/**
 * Práctica 13 - Sensores (Eje X, Eje Y, Eje Z) y Detección de Sacudidas
 *
 * Encargado de obtener el servicio del sistema [SensorManager] y registrar un
 * [SensorEventListener] enfocado en el acelerómetro (Sensor.TYPE_ACCELEROMETER).
 *
 * Los eventos se entregan en un hilo secundario (HandlerThread) para no bloquear
 * el hilo de la UI; el cálculo de la fuerza vectorial y la detección de sacudida
 * se realizan de forma ligera y el resultado se expone como [StateFlow].
 */
class AcelerometroSensor(context: Context) : SensorEventListener {

    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val acelerometro: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // Hilo secundario para recibir los eventos del sensor sin ocupar el hilo principal
    private val handlerThread = android.os.HandlerThread("SensorThread")

    private val _estado = MutableStateFlow(EstadoSensor())
    val estado: StateFlow<EstadoSensor> = _estado

    private var ultimoShake = 0L
    private var shakeCount = 0

    /** true si el dispositivo cuenta con acelerómetro */
    val disponible: Boolean get() = acelerometro != null

    /** Registra el listener. Se llama al iniciar la actividad (onStart). */
    fun registrar() {
        if (!handlerThread.isAlive) handlerThread.start()
        acelerometro?.also {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI,
                android.os.Handler(handlerThread.looper)
            )
        }
    }

    /** Libera el listener. Se llama al detener la actividad (onStop). */
    fun detener() {
        sensorManager.unregisterListener(this)
    }

    fun liberar() {
        detener()
        handlerThread.quitSafely()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Fuerza de aceleración vectorial: |a| = sqrt(x² + y² + z²)
        // Se le resta la gravedad (9.81 m/s²) para quedarse con la aceleración
        // dinámica que provoca el movimiento del usuario.
        val magnitud = sqrt(x * x + y * y + z * z)
        val fuerza = magnitud - SensorManager.GRAVITY_EARTH

        val ahora = System.currentTimeMillis()
        val sacudida = fuerza >= UMBRAL_SHAKE

        // Anti-rebote: se ignoran sacudidas consecutivas en menos de 800 ms
        if (sacudida && ahora - ultimoShake >= INTERVALO_SHAKE) {
            ultimoShake = ahora
            shakeCount++
        }

        _estado.value = EstadoSensor(
            ejeX = x,
            ejeY = y,
            ejeZ = z,
            fuerza = fuerza,
            sacudidaDetectada = sacudida && ahora - ultimoShake < 800,
            contadorShake = shakeCount,
            timestamp = ahora
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se requiere manejo adicional de precisión para esta práctica
    }

    companion object {
        /** Umbral de fuerza (m/s²) a partir del cual se considera sacudida */
        const val UMBRAL_SHAKE = 8.0f

        /** Intervalo mínimo entre sacudidas registradas (ms) */
        const val INTERVALO_SHAKE = 800L
    }
}

/**
 * Estado inmutable que expone el acelerómetro a la capa de presentación.
 */
data class EstadoSensor(
    val ejeX: Float = 0f,
    val ejeY: Float = 0f,
    val ejeZ: Float = 0f,
    val fuerza: Float = 0f,
    val sacudidaDetectada: Boolean = false,
    val contadorShake: Int = 0,
    val timestamp: Long = 0L
)
