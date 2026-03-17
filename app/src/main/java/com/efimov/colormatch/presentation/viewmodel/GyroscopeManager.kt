package com.efimov.colormatch.presentation.viewmodel

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Менеджер гироскопа для определения физического движения устройства.
 * Возвращает angular velocity в рад/с и накопленный угол поворота в градусах.
 */
class GyroscopeManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gyroscopeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    
    // Angular velocity в рад/с (по каждой оси)
    private val _angularVelocity = MutableStateFlow(0f)
    val angularVelocity: StateFlow<Float> = _angularVelocity
    
    // Накопленный угол поворота в градусах
    private val _totalRotationDegrees = MutableStateFlow(0f)
    val totalRotationDegrees: StateFlow<Float> = _totalRotationDegrees
    
    // Скорость изменения угла в градусах/сек
    private val _rotationSpeedDegrees = MutableStateFlow(0f)
    val rotationSpeedDegrees: StateFlow<Float> = _rotationSpeedDegrees
    
    // Сглаженное значение (EMA)
    private var smoothedVelocity = 0f
    private val smoothingFactor = 0.3f
    
    // История для усреднения
    private val velocityHistory = ArrayDeque<Float>(5)
    
    private var isRegistered = false
    private var lastTimestamp = 0L

    /**
     * Начать отслеживание гироскопа
     */
    fun start() {
        if (!isRegistered && gyroscopeSensor != null) {
            sensorManager.registerListener(
                this,
                gyroscopeSensor,
                SensorManager.SENSOR_DELAY_UI // ~60Hz — достаточно для UI
            )
            isRegistered = true
            lastTimestamp = 0L
            _totalRotationDegrees.value = 0f
        }
    }

    /**
     * Остановить отслеживание
     */
    fun stop() {
        if (isRegistered) {
            sensorManager.unregisterListener(this)
            isRegistered = false
        }
    }
    
    /**
     * Сбросить накопленный угол
     */
    fun resetRotation() {
        _totalRotationDegrees.value = 0f
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        
        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            // Берем модуль скорости по всем осям (насколько быстро крутится телефон в любом направлении)
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            
            // Magnitude angular velocity (рад/с)
            val magnitude = kotlin.math.sqrt(x * x + y * y + z * z)
            
            // Вычисляем dt (время между измерениями)
            if (lastTimestamp != 0L) {
                val dt = (event.timestamp - lastTimestamp) * 1e-9f // наносекунды в секунды
                
                // Интегрируем угловую скорость для получения угла поворота
                // magnitude (рад/с) * dt (с) = угол в радианах
                val deltaRadians = magnitude * dt
                val deltaDegrees = Math.toDegrees(deltaRadians.toDouble()).toFloat()
                
                _totalRotationDegrees.value += deltaDegrees
                _rotationSpeedDegrees.value = Math.toDegrees(magnitude.toDouble()).toFloat()
            }
            lastTimestamp = event.timestamp
            
            // Сглаживание
            velocityHistory.addLast(magnitude)
            if (velocityHistory.size > 5) velocityHistory.removeFirst()
            
            val avgVelocity = velocityHistory.average().toFloat()
            
            // EMA сглаживание
            smoothedVelocity = smoothedVelocity * (1 - smoothingFactor) + avgVelocity * smoothingFactor
            
            _angularVelocity.value = smoothedVelocity
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Можно игнорировать
    }
}