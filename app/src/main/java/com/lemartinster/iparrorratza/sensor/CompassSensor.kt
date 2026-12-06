package com.lemartinster.iparrorratza.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Calidad de la calibración del magnetómetro, tal como la informa Android. */
enum class Calibracion { DESCONOCIDA, NO_FIABLE, BAJA, MEDIA, ALTA;

    val necesitaCalibrar: Boolean get() = this == NO_FIABLE || this == BAJA

    companion object {
        fun desdeAndroid(precision: Int): Calibracion = when (precision) {
            SensorManager.SENSOR_STATUS_UNRELIABLE -> NO_FIABLE
            SensorManager.SENSOR_STATUS_ACCURACY_LOW -> BAJA
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> MEDIA
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> ALTA
            else -> DESCONOCIDA
        }
    }
}

data class EstadoBrujula(
    /** Rumbo de aguja del móvil en grados [0, 360), o null si aún no hay lectura. */
    val rumbo: Double? = null,
    val calibracion: Calibracion = Calibracion.DESCONOCIDA,
    val sensorDisponible: Boolean = true,
)

/**
 * Lee el rumbo con el sensor de vector de rotación (fusión de magnetómetro,
 * acelerómetro y giroscopio) y la calidad de calibración del magnetómetro.
 *
 * Fase 1: pensado para usar el móvil en horizontal (pantalla hacia arriba),
 * como una brújula de mano.
 */
class CompassSensor(context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotacion: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val magnetico: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val filtro = FiltroAngular(alfa = 0.15)
    private val matriz = FloatArray(9)
    private val orientacion = FloatArray(3)

    private val _estado = MutableStateFlow(EstadoBrujula(sensorDisponible = rotacion != null))
    val estado: StateFlow<EstadoBrujula> = _estado.asStateFlow()

    fun iniciar() {
        rotacion?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        magnetico?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    fun detener() {
        sensorManager.unregisterListener(this)
        filtro.reiniciar()
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(matriz, event.values)
                SensorManager.getOrientation(matriz, orientacion)
                val azimut = Math.toDegrees(orientacion[0].toDouble())
                val suavizado = filtro.actualizar(azimut)
                _estado.value = _estado.value.copy(rumbo = suavizado)
            }
            Sensor.TYPE_MAGNETIC_FIELD -> actualizarCalibracion(event.accuracy)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD) actualizarCalibracion(accuracy)
    }

    private fun actualizarCalibracion(precision: Int) {
        val nueva = Calibracion.desdeAndroid(precision)
        if (nueva != _estado.value.calibracion) {
            _estado.value = _estado.value.copy(calibracion = nueva)
        }
    }
}
