package com.efimov.colormatch.domain.utils

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

data class CssColor(val name: String, val color: Color)

/**
 * CSS X11 палитра с русскими названиями цветов
 * ~140 цветов из стандарта CSS/X11
 */
object CssColorPalette {
    
    val colors = listOf(
        // Красные оттенки
        CssColor("Красный", Color(0xFFFF0000)),
        CssColor("Тёмно-красный", Color(0xFF8B0000)),
        CssColor("Огнеупорный кирпич", Color(0xFFB22222)),
        CssColor("Малиновый", Color(0xFFDC143C)),
        CssColor("Индийский красный", Color(0xFFCD5C5C)),
        CssColor("Светло-коралловый", Color(0xFFF08080)),
        CssColor("Коралловый", Color(0xFFFF7F50)),
        CssColor("Томатный", Color(0xFFFF6347)),
        CssColor("Оранжево-красный", Color(0xFFFF4500)),
        CssColor("Лососёвый", Color(0xFFFA8072)),
        CssColor("Тёмный лосось", Color(0xFFE9967A)),
        CssColor("Светлый лосось", Color(0xFFFFA07A)),
        CssColor("Кирпичный", Color(0xFFB22222)),
        CssColor("Бордовый", Color(0xFF800000)),
        CssColor("Розово-бордовый", Color(0xFFC71585)),
        CssColor("Вишнёвый", Color(0xFFDE3163)),
        CssColor("Бледно-красный", Color(0xFFDB7093)),
        
        // Розовые оттенки
        CssColor("Розовый", Color(0xFFFFC0CB)),
        CssColor("Светло-розовый", Color(0xFFFFB6C1)),
        CssColor("Горячий розовый", Color(0xFFFF69B4)),
        CssColor("Тёмный розовый", Color(0xFFFF1493)),
        CssColor("Глубокий розовый", Color(0xFFFF1493)),
        CssColor("Средний розовый", Color(0xFFFFC0CB)),
        CssColor("Бледный розовый", Color(0xFFFFB6C1)),
        CssColor("Фуксия", Color(0xFFFF00FF)),
        CssColor("Маджента", Color(0xFFFF00FF)),
        CssColor("Средняя маджента", Color(0xFFCC0099)),
        CssColor("Тёмная маджента", Color(0xFF8B008B)),
        CssColor("Орхидея", Color(0xFFDA70D6)),
        CssColor("Средняя орхидея", Color(0xFFBA55D3)),
        CssColor("Тёмная орхидея", Color(0xFF9932CC)),
        CssColor("Слива", Color(0xFFDDA0DD)),
        CssColor("Фиалковый", Color(0xFFEE82EE)),
        CssColor("Чертополох", Color(0xFFD8BFD8)),
        
        // Оранжевые оттенки
        CssColor("Оранжевый", Color(0xFFFFA500)),
        CssColor("Тёмный оранжевый", Color(0xFFFF8C00)),
        CssColor("Коралловый оранжевый", Color(0xFFFF7F50)),
        CssColor("Персиковый", Color(0xFFFFDAB9)),
        CssColor("Песочный", Color(0xFFF4A460)),
        CssColor("Тёмный лосось", Color(0xFFE9967A)),
        
        // Жёлтые оттенки
        CssColor("Жёлтый", Color(0xFFFFFF00)),
        CssColor("Светло-жёлтый", Color(0xFFFFFFE0)),
        CssColor("Лимонный", Color(0xFFF0E68C)),
        CssColor("Светлый хаки", Color(0xFFF0E68C)),
        CssColor("Хаки", Color(0xFFF0E68C)),
        CssColor("Тёмный хаки", Color(0xFFBDB76B)),
        CssColor("Золотой", Color(0xFFFFD700)),
        CssColor("Золотистый", Color(0xFFDAA520)),
        CssColor("Бледный золотистый", Color(0xFFEEE8AA)),
        CssColor("Кукурузные рыльца", Color(0xFFF0E68C)),
        CssColor("Одуванчик", Color(0xFFFED85C)),
        
        // Коричневые оттенки
        CssColor("Коричневый", Color(0xFFA52A2A)),
        CssColor("Тёмный коричневый", Color(0xFF8B4513)),
        CssColor("Седло-коричневый", Color(0xFF8B4513)),
        CssColor("Сиена", Color(0xFFA0522D)),
        CssColor("Охра", Color(0xFFD2691E)),
        CssColor("Шоколадный", Color(0xFFD2691E)),
        CssColor("Перу", Color(0xFFCD853F)),
        CssColor("Древесный", Color(0xFFDEB887)),
        CssColor("Тан", Color(0xFFD2B48C)),
        CssColor("Розово-коричневый", Color(0xFFBC8F8F)),
        CssColor("Бежевый", Color(0xFFF5F5DC)),
        CssColor("Бисквит", Color(0xFFFFE4C4)),
        CssColor("Морская раковина", Color(0xFFFFF5EE)),
        CssColor("Мандарин", Color(0xFFFFE4B5)),
        CssColor("Папайя", Color(0xFFFFEFD5)),
        CssColor("Старое кружево", Color(0xFFFDF5E6)),
        CssColor("Льняной", Color(0xFFFAF0E6)),
        CssColor("Кремовый", Color(0xFFFFFDD0)),
        
        // Зелёные оттенки
        CssColor("Зелёный", Color(0xFF008000)),
        CssColor("Тёмно-зелёный", Color(0xFF006400)),
        CssColor("Светло-зелёный", Color(0xFF90EE90)),
        CssColor("Бледно-зелёный", Color(0xFF98FB98)),
        CssColor("Лаймовый", Color(0xFF00FF00)),
        CssColor("Лаймовый зелёный", Color(0xFF32CD32)),
        CssColor("Салатовый", Color(0xFF7FFF00)),
        CssColor("Весенний зелёный", Color(0xFF00FF7F)),
        CssColor("Средний весенний зелёный", Color(0xFF00FA9A)),
        CssColor("Средний морской зелёный", Color(0xFF3CB371)),
        CssColor("Морской зелёный", Color(0xFF2E8B57)),
        CssColor("Тёмный морской зелёный", Color(0xFF8FBC8F)),
        CssColor("Изумрудный", Color(0xFF50C878)),
        CssColor("Лесной зелёный", Color(0xFF228B22)),
        CssColor("Оливковый", Color(0xFF808000)),
        CssColor("Тёмный оливковый", Color(0xFF556B2F)),
        CssColor("Оливково-серый", Color(0xFF6B8E23)),
        CssColor("Жёлто-зелёный", Color(0xFF9ACD32)),
        CssColor("Зелёный папоротник", Color(0xFF4F7942)),
        CssColor("Хаки зелёный", Color(0xFFBDB76B)),
        
        // Голубые и бирюзовые оттенки
        CssColor("Голубой", Color(0xFF00FFFF)),
        CssColor("Светло-голубой", Color(0xFFE0FFFF)),
        CssColor("Бледно-бирюзовый", Color(0xFFAFEEEE)),
        CssColor("Бирюзовый", Color(0xFF40E0D0)),
        CssColor("Тёмный бирюзовый", Color(0xFF00CED1)),
        CssColor("Средний бирюзовый", Color(0xFF48D1CC)),
        CssColor("Аквамарин", Color(0xFF7FFFD4)),
        CssColor("Васильковый", Color(0xFF6495ED)),
        CssColor("Небесный", Color(0xFF87CEEB)),
        CssColor("Светло-небесный", Color(0xFF87CEFA)),
        CssColor("Тёмный небесный", Color(0xFF00BFFF)),
        CssColor("Пудровый", Color(0xFFB0E0E6)),
        CssColor("Тёмный циан", Color(0xFF008B8B)),
        CssColor("Аква", Color(0xFF00FFFF)),
        
        // Синие оттенки
        CssColor("Синий", Color(0xFF0000FF)),
        CssColor("Тёмно-синий", Color(0xFF00008B)),
        CssColor("Средний синий", Color(0xFF0000CD)),
        CssColor("Королевский синий", Color(0xFF4169E1)),
        CssColor("Тёмный королевский синий", Color(0xFF002366)),
        CssColor("Стальной синий", Color(0xFF4682B4)),
        CssColor("Светлый стальной синий", Color(0xFFB0C4DE)),
        CssColor("Полуночный синий", Color(0xFF191970)),
        CssColor("Тёмный сланцевый синий", Color(0xFF483D8B)),
        CssColor("Сланцевый синий", Color(0xFF6A5ACD)),
        CssColor("Средний сланцевый синий", Color(0xFF7B68EE)),
        CssColor("Лазурный", Color(0xFF007FFF)),
        CssColor("Пограничный синий", Color(0xFF0080FF)),
        CssColor("Вmarine", Color(0xFF120A8F)),
        CssColor("Кобальтовый", Color(0xFF0047AB)),
        CssColor("Сапфировый", Color(0xFF0F52BA)),
        CssColor("Индиго", Color(0xFF4B0082)),
        
        // Фиолетовые оттенки
        CssColor("Фиолетовый", Color(0xFF800080)),
        CssColor("Тёмно-фиолетовый", Color(0xFF9400D3)),
        CssColor("Средний фиолетовый", Color(0xFF9370DB)),
        CssColor("Бледный фиолетовый", Color(0xFFDB7093)),
        CssColor("Синий фиолетовый", Color(0xFF8A2BE2)),
        CssColor("Тёмный фиолетовый", Color(0xFF9400D3)),
        CssColor("Тёмная орхидея", Color(0xFF9932CC)),
        CssColor("Тёмный пурпурный", Color(0xFF800080)),
        CssColor("Средняя орхидея", Color(0xFFBA55D3)),
        CssColor("Средний фиолетовый красный", Color(0xFFC71585)),
        CssColor("Бледная орхидея", Color(0xFFDDA0DD)),
        CssColor("Сиреневый", Color(0xFFC8A2C8)),
        CssColor("Лавандовый", Color(0xFFE6E6FA)),
        CssColor("Туманная роза", Color(0xFFFFE4E1)),
        CssColor("Амарантовый", Color(0xFFE52B50)),
        CssColor("Пурпурный", Color(0xFFFF00FF)),
        
        // Серые оттенки
        CssColor("Серый", Color(0xFF808080)),
        CssColor("Тёмно-серый", Color(0xFF404040)),
        CssColor("Светло-серый", Color(0xFFD3D3D3)),
        CssColor("Серебряный", Color(0xFFC0C0C0)),
        CssColor("Гейнсборо", Color(0xFFDCDCDC)),
        CssColor("Светлый сланец", Color(0xFF778899)),
        CssColor("Сланец", Color(0xFF708090)),
        CssColor("Тёмный сланец", Color(0xFF2F4F4F)),
        CssColor("Дымчатый", Color(0xFFF5F5F5)),
        CssColor("Белый дым", Color(0xFFF5F5F5)),
        CssColor("Призрачный белый", Color(0xFFF8F8FF)),
        CssColor("Слоновая кость", Color(0xFFFFFFF0)),
        CssColor("Снежный", Color(0xFFFFFAFA)),
        CssColor("Чёрный", Color(0xFF000000)),
        CssColor("Белый", Color(0xFFFFFFFF)),
        
        // Дополнительные цвета
        CssColor("Серо-голубой", Color(0xFF94A3B8)),
        CssColor("Серо-зелёный", Color(0xFF8FBC8F)),
        CssColor("Серо-фиолетовый", Color(0xFF7F678D)),
        CssColor("Серо-розовый", Color(0xFFB8A09A)),
        CssColor("Серо-синий", Color(0xFF7A8CA8)),
        CssColor("Серо-коричневый", Color(0xFF9E9E7E)),
        CssColor("Горчичный", Color(0xFFFFDB58)),
        CssColor("Ржавый", Color(0xFFB7410E)),
        CssColor("Медный", Color(0xFFB87333)),
        CssColor("Бронзовый", Color(0xFFCD7F32)),
        CssColor("Платиновый", Color(0xFFE5E4E2)),
        CssColor("Шампань", Color(0xFFF7E7CE)),
        CssColor("Розовое золото", Color(0xFFB76E79)),
        CssColor("Военно-морской", Color(0xFF000080)),
        CssColor("Хаки пустыни", Color(0xFFC19A6B)),
        CssColor("Электрик", Color(0xFF7DF9FF)),
        CssColor("Неоновый зелёный", Color(0xFF39FF14)),
        CssColor("Неоновый розовый", Color(0xFFFF6EC7)),
        CssColor("Лавандовая роза", Color(0xFFD891EF)),
        CssColor("Мятно-кремовый", Color(0xFFF5FFFA)),
        CssColor("Мятный", Color(0xFF3EB489)),
        CssColor("Шартрез", Color(0xFFDFFF00)),
        CssColor("Лазурный берег", Color(0xFF007BA7)),
        CssColor("Циан", Color(0xFF00FFFF)),
        CssColor("Циннвальдит", Color(0xFFEBD5C5)),
        CssColor("Кремово-белый", Color(0xFFFFFDD0)),
        CssColor("Античный белый", Color(0xFFFAEBD7)),
        CssColor("Тёплый белый", Color(0xFFFDF5E6)),
        CssColor("Холодный белый", Color(0xFFF0F8FF)),
        CssColor("Медовая дыня", Color(0xFFF0FFF0)),
        CssColor("Ализариновый красный", Color(0xFFE32636)),
        CssColor("Амарантовый розовый", Color(0xFFFF9EA8)),
        CssColor("Янтарный", Color(0xFFFFBF00)),
        CssColor("Аметистовый", Color(0xFF9966CC)),
        CssColor("Берлинская лазурь", Color(0xFF091830)),
        CssColor("Бордюрный синий", Color(0xFF00308F)),
        CssColor("Кадмиевый жёлтый", Color(0xFFFFF600)),
        CssColor("Кадмиевый оранжевый", Color(0xFFFF6B00)),
        CssColor("Кадмиевый красный", Color(0xFFE30022)),
        CssColor("Карминовый", Color(0xFF960018)),
        CssColor("Церулеум", Color(0xFF2A52BE)),
        CssColor("Шампань", Color(0xFFF7E7CE)),
        CssColor("Каштановый", Color(0xFF954535)),
        CssColor("Хромовый жёлтый", Color(0xFFFFA700)),
        CssColor("Кобальтовый синий", Color(0xFF0047AB)),
        CssColor("Тёмный бридж", Color(0xFF8B8589)),
        CssColor("Железо", Color(0xFF48494B)),
        CssColor("Синий Клейна", Color(0xFF002FA7)),
        CssColor("Лазурный", Color(0xFF26619C)),
        CssColor("Малахитовый", Color(0xFF0BDA51)),
        CssColor("Сиена жжёная", Color(0xFFE97451)),
        CssColor("Умбра жжёная", Color(0xFF8A3324)),
        CssColor("Охра", Color(0xFFCC7722)),
        CssColor("Киноварь", Color(0xFFE34234)),
        CssColor("Виридиан", Color(0xFF40826D))
    )

    // Предвычисленные LAB-координаты для цветов палитры
    private val labColors: List<FloatArray> = colors.map { rgbToLab(it.color) }

    /**
     * Найти ближайший цвет по евклидову расстоянию в LAB пространстве
     */
    fun findClosest(target: Color): CssColor {
        val targetLab = rgbToLab(target)
        var bestIndex = 0
        var bestDistance = Double.MAX_VALUE
        for (i in labColors.indices) {
            val dist = labDistance(targetLab, labColors[i])
            if (dist < bestDistance) {
                bestDistance = dist
                bestIndex = i
            }
        }
        return colors[bestIndex]
    }

    /**
     * Преобразование RGB в LAB
     */
    private fun rgbToLab(color: Color): FloatArray {
        val r = color.red.toDouble()
        val g = color.green.toDouble()
        val b = color.blue.toDouble()

        // 1. RGB to XYZ (D65 illuminant)
        fun linearize(c: Double): Double =
            if (c > 0.04045) ((c + 0.055) / 1.055).pow(2.4) else c / 12.92

        val rLin = linearize(r)
        val gLin = linearize(g)
        val bLin = linearize(b)

        val x = rLin * 0.4124564 + gLin * 0.3575761 + bLin * 0.1804375
        val y = rLin * 0.2126729 + gLin * 0.7151522 + bLin * 0.0721750
        val z = rLin * 0.0193339 + gLin * 0.1191920 + bLin * 0.9503041

        // 2. XYZ to LAB
        fun f(t: Double): Double =
            if (t > 0.008856) t.pow(1.0 / 3.0) else (7.787 * t + 16.0 / 116.0)

        val xr = x / 0.95047
        val yr = y / 1.0
        val zr = z / 1.08883

        val fx = f(xr)
        val fy = f(yr)
        val fz = f(zr)

        val L = (116.0 * fy - 16.0).toFloat()
        val A = (500.0 * (fx - fy)).toFloat()
        val B = (200.0 * (fy - fz)).toFloat()

        return floatArrayOf(L, A, B)
    }

    private fun labDistance(lab1: FloatArray, lab2: FloatArray): Double {
        val dL = lab1[0] - lab2[0]
        val dA = lab1[1] - lab2[1]
        val dB = lab1[2] - lab2[2]
        return (dL * dL + dA * dA + dB * dB).toDouble()
    }
}