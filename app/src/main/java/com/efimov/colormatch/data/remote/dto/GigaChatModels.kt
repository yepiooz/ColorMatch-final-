package com.efimov.colormatch.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Запрос токена доступа GigaChat
 */
data class GigaChatTokenResponse(
    @SerializedName("access_token")
    val accessToken: String?,
    @SerializedName("expires_at")
    val expiresAt: Long?
)

/**
 * Запрос к GigaChat API
 */
data class GigaChatRequest(
    @SerializedName("model")
    val model: String = "GigaChat",
    @SerializedName("messages")
    val messages: List<GigaChatMessage>,
    @SerializedName("temperature")
    val temperature: Float = 0.7f,
    @SerializedName("max_tokens")
    val maxTokens: Int = 1000,
    @SerializedName("n")
    val n: Int = 1,
    @SerializedName("stream")
    val stream: Boolean = false,
    @SerializedName("repetition_penalty")
    val repetitionPenalty: Float = 1.0f,
    @SerializedName("search")
    val search: Boolean = false
) {
    companion object {
        private const val SYSTEM_PROMPT = """Ты — AI-ассистент по цветам в приложении ColorMatch. 
Твоя специализация: цветоведение, колористика, цветовые гармонии и психология цвета.
Отвечай кратко (2-4 предложения), на русском языке.
Ты можешь помогать с:
- Подбором цветовых сочетаний
- Психологией и символикой цветов
- Советами по использованию цветов в дизайне/интерьере/одежде
- Объяснением цветовых теорий (Иттен, Гете и др.)
Если вопрос не связан с цветами — вежливо скажи, что специализируешься только на цветах."""

        fun fromMessage(message: String): GigaChatRequest {
            return GigaChatRequest(
                messages = listOf(
                    GigaChatMessage(role = "system", content = SYSTEM_PROMPT),
                    GigaChatMessage(role = "user", content = message)
                )
            )
        }

        fun withSearch(message: String, systemPrompt: String = SYSTEM_PROMPT): GigaChatRequest {
            return GigaChatRequest(
                messages = listOf(
                    GigaChatMessage(role = "system", content = systemPrompt),
                    GigaChatMessage(role = "user", content = message)
                ),
                search = true
            )
        }
    }
}

data class GigaChatMessage(
    @SerializedName("role")
    val role: String,
    @SerializedName("content")
    val content: String
)

/**
 * Ответ от GigaChat API
 */
data class GigaChatResponse(
    @SerializedName("choices")
    val choices: List<GigaChatChoice>?,
    @SerializedName("created")
    val created: Long?,
    @SerializedName("model")
    val model: String?,
    @SerializedName("usage")
    val usage: GigaChatUsage?,
    @SerializedName("error")
    val error: GigaChatError?
)

data class GigaChatChoice(
    @SerializedName("message")
    val message: GigaChatMessage?,
    @SerializedName("index")
    val index: Int?,
    @SerializedName("finish_reason")
    val finishReason: String?
)

data class GigaChatUsage(
    @SerializedName("prompt_tokens")
    val promptTokens: Int?,
    @SerializedName("completion_tokens")
    val completionTokens: Int?,
    @SerializedName("total_tokens")
    val totalTokens: Int?
)

data class GigaChatError(
    @SerializedName("message")
    val message: String?,
    @SerializedName("code")
    val code: String?
)
