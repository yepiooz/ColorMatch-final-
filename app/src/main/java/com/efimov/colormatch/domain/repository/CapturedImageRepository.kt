package com.efimov.colormatch.domain.repository

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import com.efimov.colormatch.domain.model.ProcessedImageResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Временное хранилище захваченного изображения для передачи между экранами.
 * Очищается после использования.
 */
@Singleton
class CapturedImageRepository @Inject constructor() {
    private var _capturedResult: ProcessedImageResult? = null
    private var _capturedBitmap: Bitmap? = null
    private var _scaleFactor: Float = 0.5f
    
    val capturedResult: ProcessedImageResult? get() = _capturedResult
    
    /**
     * Сохранить захваченное изображение
     */
    fun capture(bitmap: Bitmap, scaleFactor: Float) {
        _capturedBitmap = bitmap
        _scaleFactor = scaleFactor
        _capturedResult = null // Результат будет вычислен в ResultViewModel
    }
    
    /**
     * Получить захваченное изображение для обработки
     */
    fun getAndClearBitmap(): Pair<Bitmap?, Float> {
        val bitmap = _capturedBitmap
        val factor = _scaleFactor
        _capturedBitmap = null
        return Pair(bitmap, factor)
    }
    
    /**
     * Сохранить результат обработки
     */
    fun setResult(result: ProcessedImageResult) {
        _capturedResult = result
    }
    
    /**
     * Получить результат и очистить
     */
    fun getAndClearResult(): ProcessedImageResult? {
        val result = _capturedResult
        _capturedResult = null
        return result
    }
    
    /**
     * Очистить всё
     */
    fun clear() {
        _capturedBitmap = null
        _capturedResult = null
        _scaleFactor = 0.5f
    }
}