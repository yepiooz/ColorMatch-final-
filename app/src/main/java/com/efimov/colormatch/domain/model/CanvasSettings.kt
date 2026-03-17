package com.efimov.colormatch.domain.model

/**
 * Настройки прямоугольника (канваса) для захвата цвета
 */
data class CanvasSettings(
    val size: CanvasSize = CanvasSize.MEDIUM,
    val opacity: Float = 0.6f,         // 0.0 - 1.0 (60% прозрачности по умолчанию)
    val isDashed: Boolean = false,
    val markerStyle: MarkerStyle = MarkerStyle.CORNERS  // стиль маркера - углы по умолчанию
)

/**
 * Размер прямоугольника
 */
enum class CanvasSize(val label: String, val scaleFactor: Float) {
    SMALL("Маленький", 0.3f),
    MEDIUM("Средний", 0.5f)
}

/**
 * Стиль маркера захвата
 */
enum class MarkerStyle(val label: String) {
    FRAME("Рамка"),      // полный прямоугольник
    CORNERS("Углы")      // только скруглённые уголки
}
