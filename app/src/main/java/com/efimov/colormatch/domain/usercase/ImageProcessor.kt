package com.efimov.colormatch.domain.usercase

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

interface ImageProcessor {
    /**
     * Обрезать центральный квадрат из битмапа
     * @param bitmap исходное изображение
     * @param scaleFactor коэффициент размера области обрезки (0.0-1.0)
     *                    0.5 = 50% от минимальной стороны (по умолчанию)
     */
    fun cropCenterSquare(bitmap: Bitmap, scaleFactor: Float = 0.5f): Bitmap
    fun computeAverageColor(bitmap: Bitmap): Color
    fun scaleBitmap(bitmap: Bitmap, width: Int, height: Int): Bitmap
}
