package com.efimov.colormatch.domain.model

/**
 * Модель ответа от AI-ассистента
 */
sealed class AiResponse {
    /**
     * Успешный ответ
     */
    data class Success(val text: String) : AiResponse()
    
    /**
     * Ошибка
     */
    data class Error(val message: String) : AiResponse()
    
    /**
     * Загрузка
     */
    data object Loading : AiResponse()
    
    /**
     * Начальное состояние
     */
    data object Idle : AiResponse()
}