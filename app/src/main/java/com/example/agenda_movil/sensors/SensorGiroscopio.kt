package com.example.agenda_movil.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SensorGiroscopio(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val giroscopio = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _agitado = MutableStateFlow(false)
    val agitado: StateFlow<Boolean> = _agitado

    private val UMBRAL = 4.0f
    private var ultimoAgitado = 0L

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val fuerza = Math.sqrt((x * x + y * y + z * z).toDouble()).toFloat()

            if (fuerza > UMBRAL) {
                val ahora = System.currentTimeMillis()
                if (ahora - ultimoAgitado > 1000) {
                    ultimoAgitado = ahora
                    _agitado.value = true
                }
            } else {
                _agitado.value = false
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    fun iniciar() {
        sensorManager.registerListener(listener, giroscopio, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun detener() {
        sensorManager.unregisterListener(listener)
    }
}