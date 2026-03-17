package com.efimov.colormatch.domain.model

/**
 * Элемент тренда для отображения в попапе
 */
data class TrendItem(
    val category: String,    // Название категории (Web Design, Fashion, etc.)
    val score: Int,          // Процент популярности (0-100)
    val description: String  // Краткое описание (3-4 строчки)
)

/**
 * Ответ AI с трендами
 */
data class TrendsResponse(
    val trends: List<TrendItem>
)