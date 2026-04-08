package com.example.agenda_movil.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SensorLuz(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensorLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    private val _esModoOscuro = MutableStateFlow(true)
    val esModoOscuro: StateFlow<Boolean> = _esModoOscuro

    private var modoManual = true
    private var ultimaLuz = 0f
    private var ultimoCambio = 0L

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (modoManual) return
            val luz = event.values[0]
            val ahora = System.currentTimeMillis()

            if (Math.abs(luz - ultimaLuz) > 20f && ahora - ultimoCambio > 3000) {
                ultimaLuz = luz
                ultimoCambio = ahora
                _esModoOscuro.value = luz < 50f
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    fun iniciar() {
        sensorManager.registerListener(listener, sensorLuz, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun detener() {
        sensorManager.unregisterListener(listener)
    }

    fun cambiarModoManual(oscuro: Boolean) {
        modoManual = true
        _esModoOscuro.value = oscuro
    }

    fun activarModoAutomatico() {
        modoManual = false
    }
}