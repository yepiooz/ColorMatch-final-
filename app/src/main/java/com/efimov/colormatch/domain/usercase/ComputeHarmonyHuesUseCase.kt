package com.efimov.colormatch.domain.usercase

import com.efimov.colormatch.domain.model.HarmonyMode
import javax.inject.Inject

/**
 * Вычислить углы (hue) гармоний для круга Иттена
 */
class ComputeHarmonyHuesUseCase @Inject constructor() {
    
    operator fun invoke(baseHue: Float, mode: HarmonyMode): List<Float> {
        return when (mode) {
            HarmonyMode.COMPLEMENTARY -> listOf((baseHue + 180) % 360)
            HarmonyMode.ANALOGOUS -> listOf(
                (baseHue - 30 + 360) % 360,
                (baseHue + 30) % 360
            )
            HarmonyMode.TRIADIC -> listOf(
                (baseHue + 120) % 360,
                (baseHue + 240) % 360
            )
        }
    }
}