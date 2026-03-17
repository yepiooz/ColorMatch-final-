package com.efimov.colormatch.domain.usercase

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.efimov.colormatch.domain.model.HarmonyColor
import com.efimov.colormatch.domain.model.HarmonyColors
import javax.inject.Inject
import android.graphics.Color as AndroidColor

/**
 * UseCase для вычисления гармоничных цветовых сочетаний
 * Возвращает РЕАЛЬНЫЕ гармоничные цвета (не из ограниченной палитры!)
 * с названиями ближайших цветов из палитры
 */
class ComputeHarmoniesUseCase @Inject constructor(
    private val getClosestColor: GetClosestColorUseCase
) {
    operator fun invoke(baseColor: Color): HarmonyColors {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(baseColor.toArgb(), hsv)
        val baseHue = hsv[0]
        val baseSat = hsv[1]
        val baseValue = hsv[2]

        // Создаём гармоничный цвет с названием ближайшего из палитры
        fun createHarmonyColor(hueOffset: Float): HarmonyColor {
            val newHue = (baseHue + hueOffset + 360) % 360
            val rgb = AndroidColor.HSVToColor(floatArrayOf(newHue, baseSat, baseValue))
            val color = Color(rgb)
            val closest = getClosestColor(color)
            return HarmonyColor(
                color = color,
                name = closest.name
            )
        }

        // Название для основного цвета
        val primaryName = getClosestColor(baseColor).name

        return HarmonyColors(
            primaryColor = baseColor,
            primaryName = primaryName,
            complementary = listOf(createHarmonyColor(180f)),
            analogous = listOf(
                createHarmonyColor(-30f),
                createHarmonyColor(30f)
            ),
            triadic = listOf(
                createHarmonyColor(120f),
                createHarmonyColor(240f)
            )
        )
    }
}