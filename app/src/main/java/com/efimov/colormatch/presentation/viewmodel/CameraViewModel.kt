package com.efimov.colormatch.presentation.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.efimov.colormatch.domain.model.HarmonyMode
import com.efimov.colormatch.domain.model.IttenWheelState
import com.efimov.colormatch.domain.repository.CapturedImageRepository
import com.efimov.colormatch.domain.usercase.ComputeHarmonyHuesUseCase
import com.efimov.colormatch.domain.usercase.ProcessImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * ViewModel для CameraScreen.
 * Отвечает за:
 * - Состояние круга Иттена
 * - Live-цвет из камеры
 * - Захват изображения
 */
@HiltViewModel
class CameraViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val capturedImageRepository: CapturedImageRepository,
    private val processImageUseCase: ProcessImageUseCase,
    private val computeHarmonyHuesUseCase: ComputeHarmonyHuesUseCase
) : ViewModel() {

    // Состояние круга Иттена
    private val _ittenWheelState = MutableStateFlow(IttenWheelState())
    val ittenWheelState: StateFlow<IttenWheelState> = _ittenWheelState
    
    // Гироскоп для определения движения устройства
    private val gyroscopeManager = GyroscopeManager(context)
    
    // История последних значений hue для вычисления скорости камеры
    private val hueHistory = ArrayDeque<Float>(5)
    private var lastUpdateTime = 0L
    
    // Базовые параметры адаптивной анимации
    private val baseInterpolationFactor = 0.35f
    private val minInterpolationFactor = 0.15f
    private val maxInterpolationFactor = 0.7f
    
    // Параметры гироскопа
    private val gyroRestThreshold = 0.03f
    private val gyroMaxThreshold = 0.35f
    private val gyroSensitivity = 1.2f
    
    // Параметры шумоподавления
    private val minUpdateIntervalMs = 150L
    private val hueChangeThreshold = 2.5f
    private val minSaturationThreshold = 0.15f
    private var smoothedHue: Float? = null
    private var lastAcceptedHue: Float? = null
    private var lastAcceptedColor: Color? = null
    
    // Целевые значения для интерполяции
    private var targetHue: Float? = null
    private var targetColor: Color? = null
    
    override fun onCleared() {
        super.onCleared()
        gyroscopeManager.stop()
    }
    
    /**
     * Захватить изображение и сохранить в репозиторий для передачи в ResultScreen
     */
    suspend fun captureImage(bitmap: Bitmap, scaleFactor: Float) {
        capturedImageRepository.capture(bitmap, scaleFactor)
    }
    
    /**
     * Показать панель круга Иттена с начальным цветом
     */
    fun showIttenWheel(color: Color, hue: Float, saturation: Float) {
        targetHue = hue
        targetColor = color
        gyroscopeManager.start()
        val harmonyHues = computeHarmonyHuesUseCase(hue, _ittenWheelState.value.harmonyMode)
        _ittenWheelState.value = IttenWheelState(
            isVisible = true,
            currentColor = color,
            currentHue = hue,
            saturation = saturation,
            harmonyMode = _ittenWheelState.value.harmonyMode,
            harmonyHues = harmonyHues
        )
    }
    
    /**
     * Скрыть панель круга Иттена
     */
    fun hideIttenWheel() {
        targetHue = null
        targetColor = null
        gyroscopeManager.stop()
        _ittenWheelState.value = _ittenWheelState.value.copy(
            isVisible = false
        )
    }
    
    /**
     * Обновить цвет для круга Иттена с адаптивной анимацией
     */
    fun updateIttenWheelColor(color: Color, hue: Float, saturation: Float) {
        val currentState = _ittenWheelState.value
        if (!currentState.isVisible) return

        // Для серых цветов (низкая насыщенность) hue неустойчив
        if (saturation < minSaturationThreshold) {
            _ittenWheelState.value = currentState.copy(
                currentColor = color,
                saturation = saturation
            )
            return
        }

        val now = System.currentTimeMillis()

        // Сглаживаем входящий hue (EMA)
        val currentSmoothedHue = smoothedHue
        smoothedHue = if (currentSmoothedHue == null) {
            hue
        } else {
            interpolateHue(currentSmoothedHue, hue, 0.4f)
        }

        // Дросселирование по времени
        if (now - lastUpdateTime < minUpdateIntervalMs) return

        // Фильтр мелких изменений
        val prevHue = lastAcceptedHue
        if (prevHue != null) {
            var diff = kotlin.math.abs(smoothedHue!! - prevHue)
            if (diff > 180) diff = 360 - diff
            if (diff < hueChangeThreshold) return
        }

        val targetHueToUse = smoothedHue!!
        lastAcceptedHue = targetHueToUse
        lastAcceptedColor = color
        lastUpdateTime = now

        val currentHueUI = currentState.currentHue ?: targetHueToUse

        // Вычисляем расстояние до цели
        var distToCurrent = kotlin.math.abs(targetHueToUse - currentHueUI)
        if (distToCurrent > 180) distToCurrent = 360 - distToCurrent

        // Ease-in фактор
        val distanceFactor = (distToCurrent / 180f).coerceIn(0f, 1f)
        val easeInFactor = baseInterpolationFactor + (maxInterpolationFactor - baseInterpolationFactor) * (1f - distanceFactor * distanceFactor)

        // Gyroscope-based boost
        val angularVelocity = gyroscopeManager.angularVelocity.value
        val normalizedVelocity = ((angularVelocity - gyroRestThreshold) / (gyroMaxThreshold - gyroRestThreshold))
            .coerceIn(0f, 1f)
        
        val velocityBoost = if (angularVelocity < gyroRestThreshold) {
            1f
        } else {
            1f + normalizedVelocity * normalizedVelocity * gyroSensitivity
        }.coerceIn(1f, 2.5f)
        
        val adaptiveFactor = (easeInFactor * velocityBoost).coerceIn(minInterpolationFactor, maxInterpolationFactor)
        
        targetHue = targetHueToUse
        targetColor = color

        val interpolatedHue = interpolateHue(currentHueUI, targetHueToUse, adaptiveFactor)
        val interpolatedColor = interpolateColor(currentState.currentColor ?: color, color, adaptiveFactor)

        val harmonyHues = computeHarmonyHuesUseCase(interpolatedHue, currentState.harmonyMode)
        _ittenWheelState.value = currentState.copy(
            currentColor = interpolatedColor,
            currentHue = interpolatedHue,
            harmonyHues = harmonyHues
        )
    }
    
    /**
     * Изменить режим гармонии
     */
    fun setHarmonyMode(mode: HarmonyMode) {
        val currentState = _ittenWheelState.value
        val harmonyHues = currentState.currentHue?.let { hue ->
            computeHarmonyHuesUseCase(hue, mode)
        } ?: emptyList()
        _ittenWheelState.value = currentState.copy(
            harmonyMode = mode,
            harmonyHues = harmonyHues
        )
    }
    
    /**
     * Принудительное обновление круга Иттена
     */
    fun forceUpdateIttenWheel() {
        val currentState = _ittenWheelState.value
        if (!currentState.isVisible) return
        
        lastUpdateTime = 0
        lastAcceptedHue = null
        smoothedHue = null
    }
    
    /**
     * Интерполяция между двумя значениями hue с учётом перехода через 0/360
     */
    private fun interpolateHue(current: Float, target: Float, factor: Float): Float {
        var diff = target - current
        if (diff > 180) diff -= 360
        if (diff < -180) diff += 360
        return (current + diff * factor + 360) % 360
    }
    
    /**
     * Интерполяция между двумя цветами
     */
    private fun interpolateColor(current: Color, target: Color, factor: Float): Color {
        return Color(
            red = current.red + (target.red - current.red) * factor,
            green = current.green + (target.green - current.green) * factor,
            blue = current.blue + (target.blue - current.blue) * factor,
            alpha = current.alpha + (target.alpha - current.alpha) * factor
        )
    }
}