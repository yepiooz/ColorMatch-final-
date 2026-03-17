package com.efimov.colormatch.domain.usercase

import com.efimov.colormatch.domain.model.AiResponse
import com.efimov.colormatch.domain.repository.AiRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UseCase для запросов к AI-ассистенту по цветам
 * Инкапсулирует бизнес-логику взаимодействия с AI
 */
@Singleton
class AskAiUseCase @Inject constructor(
    private val repository: AiRepository
) {
    /**
     * Отправить вопрос AI-ассистенту
     * @param message вопрос пользователя
     * @return ответ AI или ошибка
     */
    suspend operator fun invoke(message: String): AiResponse {
        // Валидация входных данных
        if (message.isBlank()) {
            return AiResponse.Error("Сообщение не может быть пустым")
        }
        
        // Ограничение длины сообщения
        val trimmedMessage = message.trim()
        if (trimmedMessage.length > MAX_MESSAGE_LENGTH) {
            return AiResponse.Error("Сообщение слишком длинное (максимум $MAX_MESSAGE_LENGTH символов)")
        }
        
        return repository.askQuestion(trimmedMessage)
    }
    
    /**
     * Отправить вопрос с активированным web-search
     * @param message вопрос пользователя
     * @param systemPrompt системный промпт (опционально)
     * @return ответ AI или ошибка
     */
    suspend fun askWithSearch(message: String, systemPrompt: String? = null): AiResponse {
        if (message.isBlank()) {
            return AiResponse.Error("Сообщение не может быть пустым")
        }
        
        val trimmedMessage = message.trim()
        if (trimmedMessage.length > MAX_MESSAGE_LENGTH) {
            return AiResponse.Error("Сообщение слишком длинное (максимум $MAX_MESSAGE_LENGTH символов)")
        }
        
        return repository.askWithSearch(trimmedMessage, systemPrompt)
    }
    
    companion object {
        private const val MAX_MESSAGE_LENGTH = 2000
    }
}
