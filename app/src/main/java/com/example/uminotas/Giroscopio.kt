package com.example.uminotas

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class ManejoGiroscopio(
    context: Context,
    private val derecha: () -> Unit,
    private val izquierda: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private var isBlocked = false
    private val threshold = 4.0f
    private val releaseThreshold = 0.3f

    fun registrar() {
        sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun unregistrar() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_GYROSCOPE) {
            val rotY = event.values[1]

            if (!isBlocked) {
                if (rotY > threshold) {
                    isBlocked = true
                    derecha()
                } else if (rotY < -threshold) {
                    isBlocked = true
                    izquierda()
                }
            } else {
                if (kotlin.math.abs(rotY) < releaseThreshold) {
                    isBlocked = false
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}