package com.efimov.colormatch.presentation.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efimov.colormatch.domain.model.AiResponse
import com.efimov.colormatch.domain.model.TrendItem
import com.efimov.colormatch.domain.model.TrendsResponse
import com.efimov.colormatch.domain.usercase.AskAiUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

/**
 * ViewModel для AI-ассистента по цветам
 */
@HiltViewModel
class AiViewModel @Inject constructor(
    private val askAiUseCase: AskAiUseCase
) : ViewModel() {

    private val _response = MutableStateFlow<AiResponse>(AiResponse.Idle)
    val response: StateFlow<AiResponse> = _response

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText

    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory

    // Тренды для попапа
    private val _trendsResponse = MutableStateFlow<TrendsResponse?>(null)
    val trendsResponse: StateFlow<TrendsResponse?> = _trendsResponse

    private val _trendsLoading = MutableStateFlow(false)
    val trendsLoading: StateFlow<Boolean> = _trendsLoading

    // Кэш трендов по цвету (ключ = hex цвет)
    private val trendsCache = mutableMapOf<String, TrendsResponse>()

    /**
     * Установить текст ввода
     */
    fun setInputText(text: String) {
        _inputText.value = text
    }

    /**
     * Отправить сообщение AI-ассистенту
     */
    fun sendMessage(message: String, currentColor: Color? = null) {
        if (message.isBlank()) return

        // Добавляем сообщение пользователя в историю
        val userMessage = ChatMessage(
            text = message,
            isUser = true,
            color = currentColor
        )
        _chatHistory.value = _chatHistory.value + userMessage
        _inputText.value = ""
        _response.value = AiResponse.Loading

        viewModelScope.launch {
            // Формируем промпт с контекстом цвета
            val prompt = buildPrompt(message, currentColor)
            val result = askAiUseCase(prompt)
            _response.value = result

            // Добавляем ответ AI в историю
            if (result is AiResponse.Success) {
                val aiMessage = ChatMessage(
                    text = result.text,
                    isUser = false,
                    color = null
                )
                _chatHistory.value = _chatHistory.value + aiMessage
            }
        }
    }

    /**
     * Очистить историю чата
     */
    fun clearHistory() {
        _chatHistory.value = emptyList()
        _response.value = AiResponse.Idle
    }

    /**
     * Запрос актуальных трендов с web-search
     */
    fun askTrends() {
        _response.value = AiResponse.Loading

        viewModelScope.launch {
            val prompt = """Используй поиск в интернете. Найди актуальные цветовые тренды 2026 года для дизайнеров.

Ответь в формате:

## Актуальные тренды 2026

### Топ-5 цветов:
1. **Название** (HEX: #XXXXXX) — сфера применения
2. ...

### Таблица комплексных сочетаний для дизайнеров:
| Базовый цвет | Сочетание | Вероятность успеха | Сфера применения |
|--------------|-----------|---------------------|------------------|
| Синий | Оранжевый + Белый | 85% | Интерьер, брендинг |
| ... | ... | ... | ... |

### Рекомендации:
- Для интерьера: ...
- Для веб-дизайна: ...
- Для брендинга: ...

Используй только РЕАЛЬНЫЕ актуальные данные из интернета!"""

            val result = askAiUseCase.askWithSearch(prompt)
            _response.value = result
        }
    }

    /**
     * Запрос трендов для конкретного цвета с web-search
     * Сначала проверяет кэш, если есть - берёт из него
     */
    fun askColorTrends(colorHex: String, colorName: String) {
        // Проверяем кэш
        val cached = trendsCache[colorHex]
        if (cached != null) {
            _trendsResponse.value = cached
            return
        }

        _trendsLoading.value = true
        _trendsResponse.value = null

        viewModelScope.launch {
            val prompt = """Используй поиск в интернете. Определи актуальность цвета "$colorName" ($colorHex) в 2026 году.

Проанализируй тренды в 6 категориях дизайна и верни ТОЛЬКО валидный JSON без markdown:

{
  "trends": [
    {
      "category": "Web Design",
      "score": 75,
      "description": "Популярен для фонов и карточек. Тренд в минималистичных интерфейсах. Хорошо сочетается с белым и серым."
    },
    {
      "category": "Fashion",
      "score": 85,
      "description": "Топ весенних коллекций 2026. Встречается у Gucci и Prada. Идеален для пальто и сумок."
    },
    {
      "category": "Interior Design",
      "score": 40,
      "description": "Используется как акцент в спальнях. Хорош для декоративных подушек. Не популярен для стен."
    },
    {
      "category": "Graphic Design",
      "score": 50,
      "description": "Применяется в афишах и плакатах. Популярен в музыке и искусстве. Средняя востребованность."
    },
    {
      "category": "Branding",
      "score": 65,
      "description": "Используется в tech-стартапах. Ассоциируется с инновациями. Хорош для логотипов."
    },
    {
      "category": "UI/UX",
      "score": 72,
      "description": "Тренд для call-to-action кнопок. Повышает конверсию. Хорошо работает с темной темой."
    }
  ]
}

Важно: score от 0 до 100, description в 3-4 коротких предложения. Используй РЕАЛЬНЫЕ данные из интернета!"""

            val result = askAiUseCase.askWithSearch(prompt)
            
            when (result) {
                is AiResponse.Success -> {
                    try {
                        val jsonText = result.text
                            .replace("```json", "")
                            .replace("```", "")
                            .trim()
                        val json = JSONObject(jsonText)
                        val trendsArray = json.getJSONArray("trends")
                        val trends = mutableListOf<TrendItem>()
                        
                        for (i in 0 until trendsArray.length()) {
                            val item = trendsArray.getJSONObject(i)
                            trends.add(
                                TrendItem(
                                    category = item.getString("category"),
                                    score = item.getInt("score").coerceIn(0, 100),
                                    description = item.getString("description")
                                )
                            )
                        }
                        
                        val response = TrendsResponse(trends)
                        _trendsResponse.value = response
                        // Сохраняем в кэш
                        trendsCache[colorHex] = response
                    } catch (e: Exception) {
                        // Если парсинг не удался, используем fallback
                        val fallback = getFallbackTrends()
                        _trendsResponse.value = fallback
                        trendsCache[colorHex] = fallback
                    }
                }
                is AiResponse.Error -> {
                    val fallback = getFallbackTrends()
                    _trendsResponse.value = fallback
                    trendsCache[colorHex] = fallback
                }
                else -> {}
            }
            
            _trendsLoading.value = false
        }
    }

    /**
     * Fallback данные если AI не смог вернуть ответ
     */
    private fun getFallbackTrends(): TrendsResponse {
        return TrendsResponse(
            listOf(
                TrendItem("Web Design", 65, "Популярен для современных сайтов. Хорошо сочетается с минимализмом. Тренд 2026 года."),
                TrendItem("Fashion", 70, "Встречается в коллекциях дизайнеров. Актуален для аксессуаров. Сезонный тренд."),
                TrendItem("Interior Design", 55, "Подходит для акцентов в интерьере. Хорош для текстиля. Умеренная популярность."),
                TrendItem("Graphic Design", 60, "Используется в брендинге. Популярен в печати. Средняя востребованность."),
                TrendItem("Branding", 68, "Ассоциируется с инновациями. Хорош для tech-брендов. Современный образ."),
                TrendItem("UI/UX", 62, "Подходит для интерактивных элементов. Работает в светлых темах. Стабильный интерес.")
            )
        )
    }

    /**
     * Очистить данные трендов
     */
    fun clearTrends() {
        _trendsResponse.value = null
        _trendsLoading.value = false
    }

    /**
     * Построить промпт с контекстом цвета
     */
    private fun buildPrompt(message: String, currentColor: Color?): String {
        return if (currentColor != null) {
            val hsv = FloatArray(3)
            android.graphics.Color.RGBToHSV(
                (currentColor.red * 255).toInt(),
                (currentColor.green * 255).toInt(),
                (currentColor.blue * 255).toInt(),
                hsv
            )
            val colorContext = """
Текущий цвет пользователя: RGB(${(currentColor.red * 255).toInt()}, ${(currentColor.green * 255).toInt()}, ${(currentColor.blue * 255).toInt()}), 
HSV: H=${hsv[0].toInt()}°, S=${(hsv[1] * 100).toInt()}%, V=${(hsv[2] * 100).toInt()}%
"""
            colorContext + "\n" + message
        } else {
            message
        }
    }
}

/**
 * Сообщение в чате
 */
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val color: Color?
)