package com.efimov.colormatch.presentation.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Круг Иттена - 12-секторный цветовой круг с плавной анимацией
 */
@Composable
fun IttenColorWheel(
    modifier: Modifier = Modifier,
    selectedHue: Float? = null,
    harmonyHues: List<Float> = emptyList(),
    primaryColor: Color = Color.Red,
    saturation: Float = 1f
) {
    // Плавная анимация для hue
    val animatedHue by animateFloatAsState(
        targetValue = selectedHue ?: 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "animatedHue"
    )
    
    // Плавная анимация для цвета
    val animatedColor by animateColorAsState(
        targetValue = primaryColor,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "animatedColor"
    )
    
    // Определяем серый/чёрный/белый по RGB (R ≈ G ≈ B)
    // Если все компоненты примерно равны - это оттенок серого, кружки скрываем
    val isGrayScale = isGrayScaleColor(primaryColor)
    
    // Плавная анимация для opacity кружков
    // Показываем кружки только если это НЕ серый/чёрный/белый
    val targetOpacity = if (isGrayScale) 0f else 1f
    val animatedOpacity by animateFloatAsState(
        targetValue = targetOpacity,
        animationSpec = tween(durationMillis = 200),
        label = "animatedOpacity"
    )
    
    // 12 цветов круга Иттена
    val ittenColors = listOf(
        Color(0xFFFF0000), // Красный (0°)
        Color(0xFFFF8000), // Красно-оранжевый (30°)
        Color(0xFFFFFF00), // Жёлтый (60°)
        Color(0xFF80FF00), // Жёлто-зелёный (90°)
        Color(0xFF00FF00), // Зелёный (120°)
        Color(0xFF00FF80), // Зелёно-голубой (150°)
        Color(0xFF00FFFF), // Голубой (180°)
        Color(0xFF0080FF), // Сине-голубой (210°)
        Color(0xFF0000FF), // Синий (240°)
        Color(0xFF8000FF), // Сине-фиолетовый (270°)
        Color(0xFFFF00FF), // Фиолетовый (300°)
        Color(0xFFFF0080), // Красно-фиолетовый (330°)
    )

    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = minOf(centerX, centerY) - 20.dp.toPx()
        
        // Рисуем 12 секторов
        ittenColors.forEachIndexed { index, color ->
            val startAngle = index * 30f - 90f // Начинаем с верха (красный)
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = 30f,
                useCenter = true,
                topLeft = Offset(centerX - radius, centerY - radius),
                size = Size(radius * 2, radius * 2)
            )
        }
        
        // Рисуем границу круга
        drawCircle(
            color = Color.White,
            radius = radius,
            center = Offset(centerX, centerY),
            style = Stroke(width = 3.dp.toPx())
        )
        
        // Рисуем точку выбранного цвета (основной)
        if (selectedHue != null && animatedOpacity > 0f) {
            val angleRad = (animatedHue - 90) * PI.toFloat() / 180f
            val pointX = centerX + radius * 0.7f * cos(angleRad).toFloat()
            val pointY = centerY + radius * 0.7f * sin(angleRad).toFloat()
            
            // Внешний круг (белая обводка)
            drawCircle(
                color = Color.White.copy(alpha = animatedOpacity),
                radius = 14.dp.toPx(),
                center = Offset(pointX, pointY)
            )
            // Внутренний круг (анимированный цвет)
            drawCircle(
                color = animatedColor.copy(alpha = animatedOpacity),
                radius = 11.dp.toPx(),
                center = Offset(pointX, pointY)
            )
        }
        
        // Рисуем точки гармоний с плавной анимацией
        if (animatedOpacity > 0f) {
            harmonyHues.forEach { hue ->
                // Интерполируем hue для гармоний (добавляем смещение относительно основного цвета)
                val animatedHarmonyHue = animatedHue + (hue - (selectedHue ?: 0f))
                val normalizedHarmonyHue = ((animatedHarmonyHue % 360) + 360) % 360
                
                val angleRad = (normalizedHarmonyHue - 90) * PI.toFloat() / 180f
                val pointX = centerX + radius * 0.7f * cos(angleRad).toFloat()
                val pointY = centerY + radius * 0.7f * sin(angleRad).toFloat()
                
                // Вычисляем цвет для этой гармони (сохраняем saturation/value из animatedColor)
                val harmonyColor = hueToColorWithSaturation(normalizedHarmonyHue, animatedColor)
                
                // Внешний круг (белая обводка)
                drawCircle(
                    color = Color.White.copy(alpha = animatedOpacity),
                    radius = 12.dp.toPx(),
                    center = Offset(pointX, pointY)
                )
                // Внутренний круг (реальный цвет гармони)
                drawCircle(
                    color = harmonyColor.copy(alpha = animatedOpacity),
                    radius = 9.dp.toPx(),
                    center = Offset(pointX, pointY)
                )
            }
        }
    }
}

/**
 * Преобразовать hue в цвет, сохраняя saturation и value из referenceColor
 */
private fun hueToColorWithSaturation(hue: Float, referenceColor: Color): Color {
    // Извлекаем saturation и value из referenceColor
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (referenceColor.red * 255).toInt(),
        (referenceColor.green * 255).toInt(),
        (referenceColor.blue * 255).toInt(),
        hsv
    )
    
    // Используем новый hue, но сохраняем saturation и value из referenceColor
    val newHsv = floatArrayOf(hue, hsv[1], hsv[2])
    val colorInt = android.graphics.Color.HSVToColor(newHsv)
    return Color(
        red = android.graphics.Color.red(colorInt) / 255f,
        green = android.graphics.Color.green(colorInt) / 255f,
        blue = android.graphics.Color.blue(colorInt) / 255f
    )
}

/**
 * Проверить, является ли цвет серым/чёрным/белым по RGB значениям
 * Если R ≈ G ≈ B (разница не более 25), то это оттенок серого
 */
private fun isGrayScaleColor(color: Color, threshold: Int = 25): Boolean {
    val r = (color.red * 255).toInt()
    val g = (color.green * 255).toInt()
    val b = (color.blue * 255).toInt()
    
    val maxDiff = maxOf(
        kotlin.math.abs(r - g),
        kotlin.math.abs(g - b),
        kotlin.math.abs(r - b)
    )
    
    return maxDiff <= threshold
}

/**
 * Вычислить угол (hue) по позиции на круге
 */
fun calculateHueFromPosition(
    centerX: Float,
    centerY: Float,
    touchX: Float,
    touchY: Float
): Float {
    val dx = touchX - centerX
    val dy = touchY - centerY
    var angle = kotlin.math.atan2(dy, dx) * 180f / PI.toFloat()
    angle = (angle + 90 + 360) % 360 // Приводим к 0-360, начиная с верха
    return angle
}