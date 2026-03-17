package com.efimov.colormatch.domain.usercase

import android.graphics.Bitmap
import com.efimov.colormatch.domain.model.ProcessedImageResult
import com.efimov.colormatch.domain.utils.CssColorPalette
import javax.inject.Inject

class ProcessImageUseCase @Inject constructor(
    private val imageProcessor: ImageProcessor,
    private val getClosestColor: GetClosestColorUseCase
) {
    /**
     * Обработать изображение
     * @param originalBitmap исходное изображение
     * @param scaleFactor коэффициент размера области обрезки (из настроек канваса)
     */
    operator fun invoke(originalBitmap: Bitmap, scaleFactor: Float = 0.5f): ProcessedImageResult {
        val cropped = imageProcessor.cropCenterSquare(originalBitmap, scaleFactor)
        val avgColor = imageProcessor.computeAverageColor(cropped)
        val thumbnail = imageProcessor.scaleBitmap(cropped, 200, 200)
        val closest = getClosestColor(avgColor)
        val colorName = CssColorPalette.findClosest(avgColor).name
        val rgbHex = String.format(
            "#%02X%02X%02X",
            (avgColor.red * 255).toInt(),
            (avgColor.green * 255).toInt(),
            (avgColor.blue * 255).toInt()
        )
        return ProcessedImageResult(thumbnail, avgColor, closest,colorName, rgbHex)
    }
}
