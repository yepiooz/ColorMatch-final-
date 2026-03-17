package com.efimov.colormatch.domain.model

/**
 * Режим гармонии цветов
 */
enum class HarmonyMode(val displayName: String) {
    COMPLEMENTARY("Комплемент."),
    ANALOGOUS("Аналогичные"),
    TRIADIC("Триадные")
}

/**
 * Данные для отображения круга Иттена
 */
data class IttenWheelState(
    val isVisible: Boolean = false,
    val currentColor: androidx.compose.ui.graphics.Color? = null,
    val currentHue: Float? = null,
    val saturation: Float = 1f,  // Насыщенность цвета (0=серый, 1=насыщенный)
    val harmonyMode: HarmonyMode = HarmonyMode.COMPLEMENTARY,
    val harmonyHues: List<Float> = emptyList()
)
