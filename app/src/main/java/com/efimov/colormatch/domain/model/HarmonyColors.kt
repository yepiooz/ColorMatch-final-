package com.efimov.colormatch.domain.model

import androidx.compose.ui.graphics.Color

/**
 * Гармоничные цветовые сочетания
 * @param primaryColor реальный основной цвет (для отображения)
 * @param primaryName название ближайшего цвета из палитры
 * @param complementary реальные комплементарные цвета с их названиями
 * @param analogous реальные аналогичные цвета с их названиями
 * @param triadic реальные триадные цвета с их названиями
 */
data class HarmonyColors(
    val primaryColor: Color,
    val primaryName: String,
    val complementary: List<HarmonyColor>,
    val analogous: List<HarmonyColor>,
    val triadic: List<HarmonyColor>
)

/**
 * Гармоничный цвет с названием
 */
data class HarmonyColor(
    val color: Color,
    val name: String
)