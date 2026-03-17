package com.efimov.colormatch.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efimov.colormatch.domain.model.HarmonyMode

/**
 * Панель с кругом Иттена и селектором гармоний (уменьшенная на 25%)
 */
@Composable
fun IttenPanel(
    visible: Boolean,
    selectedHue: Float?,
    primaryColor: Color,
    harmonyMode: HarmonyMode,
    harmonyHues: List<Float>,
    onHarmonyModeChange: (HarmonyMode) -> Unit,
    modifier: Modifier = Modifier,
    saturation: Float = 1f
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Индикатор сверху
                Box(
                    modifier = Modifier
                        .size(width = 30.dp, height = 3.dp)
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            RoundedCornerShape(2.dp)
                        )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Заголовок
                Text(
                    text = "Круг Иттена",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Селектор гармоний
                HarmonyModeSelector(
                    currentMode = harmonyMode,
                    onModeChange = onHarmonyModeChange
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Круг Иттена (165.dp = 220.dp * 0.75)
                IttenColorWheel(
                    modifier = Modifier.size(165.dp),
                    selectedHue = selectedHue,
                    harmonyHues = harmonyHues,
                    primaryColor = primaryColor,
                    saturation = saturation
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Цветовые образцы - скрываем гармонии при низкой насыщенности
                ColorSwatches(
                    primaryColor = primaryColor,
                    harmonyHues = harmonyHues,
                    saturation = saturation
                )
            }
        }
    }
}

/**
 * Селектор режима гармонии
 */
@Composable
private fun HarmonyModeSelector(
    currentMode: HarmonyMode,
    onModeChange: (HarmonyMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(8.dp)
            )
            .padding(2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        HarmonyMode.entries.forEach { mode ->
            val isSelected = mode == currentMode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else Color.Transparent,
                        RoundedCornerShape(6.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onModeChange(mode) }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.displayName,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Отображение цветовых образцов с названиями цветов
 * Для серых/чёрных/белых (R ≈ G ≈ B) показывает только основной цвет
 */
@Composable
private fun ColorSwatches(
    primaryColor: Color,
    harmonyHues: List<Float>,
    modifier: Modifier = Modifier,
    saturation: Float = 1f
) {
    // Определяем серый/чёрный/белый по RGB (R ≈ G ≈ B)
    val isGrayScale = isGrayScaleColor(primaryColor)
    val showHarmonies = !isGrayScale && harmonyHues.isNotEmpty()
    
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Основной цвет - всегда показываем
        ColorSwatch(color = primaryColor, label = getColorNameFromColor(primaryColor))
        
        // Гармонии показываем только для цветных (не серых) оттенков
        if (showHarmonies) {
            Spacer(modifier = Modifier.width(6.dp))
            
            // Цвета гармонии - используем saturation/value из primaryColor
            harmonyHues.take(2).forEach { hue ->
                val color = hueToColorWithSaturation(hue, primaryColor)
                ColorSwatch(
                    color = color,
                    label = getColorName(hue)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
        }
    }
}

/**
 * Один цветовой образец с плавной анимацией
 */
@Composable
private fun ColorSwatch(
    color: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    // Плавная анимация цвета
    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "animatedSwatchColor"
    )
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(animatedColor, RoundedCornerShape(6.dp))
        )
        Text(
            text = label,
            fontSize = 8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

/**
 * Преобразовать hue в цвет
 */
private fun hueToColor(hue: Float): Color {
    return android.graphics.Color.valueOf(
        android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f))
    ).let { Color(it.red(), it.green(), it.blue()) }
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
 * Получить название цвета по hue (на основе круга Иттена)
 */
private fun getColorName(hue: Float): String {
    val h = ((hue % 360) + 360) % 360
    return when {
        h in 0f..15f || h in 345f..360f -> "Красный"
        h in 15f..45f -> "Оранжевый"
        h in 45f..75f -> "Жёлтый"
        h in 75f..105f -> "Жёлто-зелёный"
        h in 105f..135f -> "Зелёный"
        h in 135f..165f -> "Сине-зелёный"
        h in 165f..195f -> "Бирюзовый"
        h in 195f..225f -> "Синий"
        h in 225f..255f -> "Сине-фиолетовый"
        h in 255f..285f -> "Фиолетовый"
        h in 285f..315f -> "Пурпурный"
        h in 315f..345f -> "Розовый"
        else -> "Красный"
    }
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
 * Получить название цвета из Color объекта
 * Определяет серые/чёрные/белые оттенки по RGB значениям (R ≈ G ≈ B)
 */
private fun getColorNameFromColor(color: Color): String {
    val r = (color.red * 255).toInt()
    val g = (color.green * 255).toInt()
    val b = (color.blue * 255).toInt()
    
    // Проверяем, является ли цвет серым (R ≈ G ≈ B)
    val maxDiff = maxOf(
        kotlin.math.abs(r - g),
        kotlin.math.abs(g - b),
        kotlin.math.abs(r - b)
    )
    
    // Если R ≈ G ≈ B - это оттенок серого/чёрного/белого
    if (maxDiff <= 25) {
        val brightness = (r + g + b) / 3f
        return when {
            brightness >= 240 -> "Белый"
            brightness >= 180 -> "Светло-серый"
            brightness >= 120 -> "Серый"
            brightness >= 60 -> "Тёмно-серый"
            else -> "Чёрный"
        }
    }
    
    // Для цветных оттенков определяем по hue
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(r, g, b, hsv)
    return getColorName(hsv[0])
}
