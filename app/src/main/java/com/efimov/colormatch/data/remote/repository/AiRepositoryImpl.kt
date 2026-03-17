package com.efimov.colormatch.data.remote.repository

import com.efimov.colormatch.BuildConfig
import com.efimov.colormatch.data.remote.api.GigaChatApiService
import com.efimov.colormatch.data.remote.dto.GigaChatRequest
import com.efimov.colormatch.domain.model.AiResponse
import com.efimov.colormatch.domain.repository.AiRepository
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

// Системный промпт для поиска трендов
private const val TRENDS_SYSTEM_PROMPT = """Ты — эксперт по цветовым трендам в дизайне и моде.
Используй поиск в интернете для получения актуальной информации.
Отвечай структурированно на русском языке."""

/**
 * Реализация репозитория AI через GigaChat
 * Обрабатывает авторизацию, запросы и ошибки
 */
@Singleton
class AiRepositoryImpl @Inject constructor(
    private val apiService: GigaChatApiService
) : AiRepository {

    // Кэш токена
    private var accessToken: String? = null
    private var tokenExpiresAt: Long = 0

    override suspend fun askQuestion(message: String): AiResponse {
        return try {
            // 1. Получаем валидный токен
            val token = getValidToken() ?: return AiResponse.Error("Ошибка авторизации GigaChat")

            // 2. Делаем запрос
            val request = GigaChatRequest.fromMessage(message)
            var lastHttpError: HttpException? = null
            var lastApiErrorMessage: String? = null

            try {
                // ВАЖНО: нужно добавить "Bearer " к токену
                val authHeader = "Bearer $token"
                val response = apiService.generateContent(authHeader, request)

                if (response.error != null) {
                    return AiResponse.Error(
                        "Ошибка API: ${response.error.message ?: "код ${response.error.code}"}"
                    )
                }

                val parsed = parseResponse(response)
                if (parsed != null) {
                    return parsed
                }
            } catch (e: HttpException) {
                // Если ошибка 401, возможно токен протух - сбрасываем его
                if (e.code() == 401) {
                    accessToken = null
                    tokenExpiresAt = 0
                    // Можно было бы попробовать рекурсивно повторить 1 раз, 
                    // но для простоты вернем ошибку, следующий запрос обновит токен
                    return AiResponse.Error("Токен истек, попробуйте снова")
                }

                val code = e.code()
                val errorBody = e.response()?.errorBody()?.string()
                if (errorBody != null) {
                        // Пытаемся извлечь сообщение об ошибке из JSON
                        val msg = extractErrorMessage(errorBody)
                        if (msg != null) {
                            lastApiErrorMessage = msg
                        }
                }

                if (code == 404 || code == 400 || code == 429 || code >= 500) {
                    lastHttpError = e
                }
                return AiResponse.Error(formatHttpError(code) + (lastApiErrorMessage?.let { ": $it" } ?: ""))
            }

            if (lastApiErrorMessage != null) {
                return AiResponse.Error("Ошибка: ${lastApiErrorMessage}")
            } else if (lastHttpError != null) {
                return AiResponse.Error(formatHttpError(lastHttpError.code()))
            } else {
                return AiResponse.Error("Не удалось получить ответ от AI")
            }
        } catch (e: SocketTimeoutException) {
            AiResponse.Error("Превышено время ожидания. Проверьте соединение с интернетом")
        } catch (e: UnknownHostException) {
            AiResponse.Error("Нет подключения к интернету")
        } catch (e: HttpException) {
            AiResponse.Error(formatHttpError(e.code()))
        } catch (e: Exception) {
            AiResponse.Error(e.message ?: "Произошла неизвестная ошибка")
        }
    }

    override suspend fun askWithSearch(message: String, systemPrompt: String?): AiResponse {
        return try {
            val token = getValidToken() ?: return AiResponse.Error("Ошибка авторизации GigaChat")

            val request = GigaChatRequest.withSearch(
                message = message,
                systemPrompt = systemPrompt ?: TRENDS_SYSTEM_PROMPT
            )

            try {
                val authHeader = "Bearer $token"
                val response = apiService.generateContent(authHeader, request)

                if (response.error != null) {
                    return AiResponse.Error(
                        "Ошибка API: ${response.error.message ?: "код ${response.error.code}"}"
                    )
                }

                parseResponse(response) ?: AiResponse.Error("Пустой ответ от AI")
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    accessToken = null
                    tokenExpiresAt = 0
                    return AiResponse.Error("Токен истек, попробуйте снова")
                }
                AiResponse.Error(formatHttpError(e.code()))
            }
        } catch (e: SocketTimeoutException) {
            AiResponse.Error("Превышено время ожидания. Проверьте соединение с интернетом")
        } catch (e: UnknownHostException) {
            AiResponse.Error("Нет подключения к интернету")
        } catch (e: Exception) {
            AiResponse.Error(e.message ?: "Произошла неизвестная ошибка")
        }
    }

    /**
     * Получение валидного токена (из кэша или новый запрос)
     */
    private suspend fun getValidToken(): String? {
        // Если токен есть и не истек (с запасом 60 сек)
        if (accessToken != null && System.currentTimeMillis() < tokenExpiresAt - 60000) {
            return accessToken
        }

        return try {
            val rqUid = UUID.randomUUID().toString()
            // Authorization: Basic <Key>
            val authHeader = "Basic ${BuildConfig.GIGACHAT_AUTH_KEY}"
            
            val response = apiService.getToken(
                authorization = authHeader,
                rqUid = rqUid
            )

            if (response.accessToken != null) {
                accessToken = response.accessToken
                tokenExpiresAt = response.expiresAt ?: (System.currentTimeMillis() + 30 * 60 * 1000)
                response.accessToken
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun parseResponse(response: com.efimov.colormatch.data.remote.dto.GigaChatResponse): AiResponse? {
        val text = response.choices
            ?.firstOrNull()
            ?.message
            ?.content
            ?.trim()

        if (!text.isNullOrEmpty()) {
            return AiResponse.Success(text)
        }

        return null
    }
    
    /**
     * Извлечение сообщения об ошибке из JSON ответа
     */
    private fun extractErrorMessage(json: String): String? {
        return try {
            val jsonObject = org.json.JSONObject(json)
            val error = jsonObject.optJSONObject("error")
            error?.optString("message") ?: jsonObject.optString("message")
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Форматирование HTTP ошибок
     */
    private fun formatHttpError(code: Int): String {
        return when (code) {
            400 -> "Некорректный запрос. Попробуйте переформулировать вопрос"
            401 -> "Ошибка авторизации API. Проверьте ключ"
            403 -> "Доступ запрещён. Проверьте настройки"
            404 -> "Модель не найдена"
            429 -> "Превышен лимит запросов"
            500 -> "Ошибка сервера GigaChat"
            503 -> "Сервис временно недоступен"
            else -> "Ошибка сети (код $code)"
        }
    }
}
