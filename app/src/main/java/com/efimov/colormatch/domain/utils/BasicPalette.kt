package com.efimov.colormatch.domain.utils

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

data class PaletteColor(val name: String, val color: Color)

object BasicPalette {
    
    /**
     * Динамическое определение названия цвета на основе HSV
     */
    fun findClosest(target: Color): PaletteColor {
        val name = getColorName(target)
        return PaletteColor(name, target)
    }
    
    private fun getColorName(color: Color): String {
        // Извлекаем RGB компоненты (0..255)
        val r = (color.red * 255).toInt()
        val g = (color.green * 255).toInt()
        val b = (color.blue * 255).toInt()
        
        // Вычисляем HSV
        val hsv = rgbToHsv(r, g, b)
        val h = hsv[0] // Hue: 0..360
        val s = hsv[1] // Saturation: 0..100
        val v = hsv[2] // Value (яркость): 0..100
        
        // Определяем название
        return when {
            // Чёрный и почти чёрный
            v < 10 -> "Чёрный"
            
            // Белый и почти белый
            v > 95 && s < 5 -> "Белый"
            
            // Серые (низкая насыщенность)
            s < 10 -> when {
                v < 20 -> "Чёрный"
                v < 35 -> "Тёмно-серый"
                v < 50 -> "Серый"
                v < 75 -> "Светло-серый"
                else -> "Белый"
            }
            
            // Определяем оттенок по Hue
            else -> {
                val hueName = getHueName(h, s, v)
                val saturationPrefix = getSaturationPrefix(s)
                val brightnessSuffix = getBrightnessSuffix(v)
                
                when {
                    v < 25 -> "Тёмно-$hueName"
                    v > 75 && s < 50 -> "Светло-$hueName"
                    s < 30 -> "Серо-$hueName"
                    else -> hueName
                }
            }
        }
    }
    
    private fun getHueName(h: Float, s: Float, v: Float): String {
        return when {
            // Красный (0-15, 345-360)
            h < 15 || h >= 345 -> {
                if (v < 30 && s < 50) "бордовый" else "красный"
            }
            // Оранжевый (15-45)
            h < 45 -> {
                if (h < 25 && s > 70) "оранжевый" else "оранжевый"
            }
            // Жёлтый (45-70)
            h < 70 -> "жёлтый"
            // Жёлто-зелёный (70-90)
            h < 90 -> "салатовый"
            // Зелёный (90-150)
            h < 150 -> "зелёный"
            // Голубой/Бирюзовый (150-195)
            h < 195 -> {
                if (s > 60) "бирюзовый" else "голубой"
            }
            // Синий (195-260)
            h < 260 -> "синий"
            // Фиолетовый (260-290)
            h < 290 -> "фиолетовый"
            // Пурпурный/Розовый (290-345)
            h < 345 -> {
                if (s > 60 && v > 60) "розовый" else "пурпурный"
            }
            else -> "красный"
        }
    }
    
    private fun getSaturationPrefix(s: Float): String {
        return when {
            s < 20 -> "серо-"
            s < 40 -> "приглушённый "
            else -> ""
        }
    }
    
    private fun getBrightnessSuffix(v: Float): String {
        return when {
            v < 25 -> "тёмно-"
            v > 80 -> "светло-"
            else -> ""
        }
    }
    
    /**
     * Преобразование RGB (0..255) в HSV
     * Возвращает [H: 0..360, S: 0..100, V: 0..100]
     */
    private fun rgbToHsv(r: Int, g: Int, b: Int): FloatArray {
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f
        
        val max = maxOf(rf, gf, bf)
        val min = minOf(rf, gf, bf)
        val delta = max - min
        
        val v = max * 100f
        val s = if (max == 0f) 0f else (delta / max) * 100f
        
        val h = when {
            delta == 0f -> 0f
            max == rf -> 60f * (((gf - bf) / delta) % 6)
            max == gf -> 60f * (((bf - rf) / delta) + 2)
            else -> 60f * (((rf - gf) / delta) + 4)
        }
        
        val hNormalized = if (h < 0) h + 360f else h
        
        return floatArrayOf(hNormalized, s, v)
    }
}