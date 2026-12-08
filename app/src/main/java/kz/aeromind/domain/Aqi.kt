package kz.aeromind.domain

import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Категории US AQI по AirNow, названные простыми словами.
 * [title] — приговор о воздухе, [amount] — сколько в нём загрязнителя.
 */
enum class AqiCategory(val level: Int, val title: String, val amount: String, val color: Long) {
    GOOD(1, "Чистый воздух", "мало", 0xFF5FCB8A),
    MODERATE(2, "Воздух средний", "немного", 0xFFE9D15B),
    SENSITIVE(3, "Вредно детям и пожилым", "многовато", 0xFFF0A04B),
    UNHEALTHY(4, "Вредный воздух", "много", 0xFFEF6A5F),
    VERY_UNHEALTHY(5, "Очень вредный воздух", "очень много", 0xFFB07FD0),
    HAZARDOUS(6, "Опасный воздух", "опасно много", 0xFFB0506A);

    companion object {
        fun of(aqi: Int) = when {
            aqi <= 50 -> GOOD
            aqi <= 100 -> MODERATE
            aqi <= 150 -> SENSITIVE
            aqi <= 200 -> UNHEALTHY
            aqi <= 300 -> VERY_UNHEALTHY
            else -> HAZARDOUS
        }
    }
}

private class Band(val cLow: Double, val cHigh: Double, val iLow: Int, val iHigh: Int)

// Таблица EPA для PM2.5 (редакция 2024 года).
private val PM25_BANDS = listOf(
    Band(0.0, 9.0, 0, 50),
    Band(9.1, 35.4, 51, 100),
    Band(35.5, 55.4, 101, 150),
    Band(55.5, 125.4, 151, 200),
    Band(125.5, 225.4, 201, 300),
    Band(225.5, 325.4, 301, 500),
)

fun pm25ToAqi(concentration: Double): Int {
    val c = floor(concentration.coerceAtLeast(0.0) * 10 + 1e-6) / 10
    val band = PM25_BANDS.firstOrNull { c <= it.cHigh } ?: return 500
    return ((band.iHigh - band.iLow) / (band.cHigh - band.cLow) * (c - band.cLow) + band.iLow).roundToInt()
}

/** Позиция на шкале 0..1: каждой категории — равный отрезок дуги. */
fun scalePosition(aqi: Int): Float {
    val bounds = intArrayOf(0, 50, 100, 150, 200, 300, 500)
    val value = aqi.coerceIn(0, 500)
    val i = (1..6).first { value <= bounds[it] }
    return (i - 1 + (value - bounds[i - 1]).toFloat() / (bounds[i] - bounds[i - 1])) / 6f
}

/** Категория крупной пыли по таблице EPA для PM10. */
fun pm10Category(concentration: Double) = when {
    concentration < 55 -> AqiCategory.GOOD
    concentration < 155 -> AqiCategory.MODERATE
    concentration < 255 -> AqiCategory.SENSITIVE
    concentration < 355 -> AqiCategory.UNHEALTHY
    concentration < 425 -> AqiCategory.VERY_UNHEALTHY
    else -> AqiCategory.HAZARDOUS
}

/**
 * EPA NowCast для частиц.
 * [hours] — часовые средние, индекс 0 — последний полный час, null — пропуск.
 * Нужны минимум два значения из трёх последних часов.
 */
fun nowCast(hours: List<Double?>): Double? {
    val window = hours.take(12)
    if (window.take(3).count { it != null } < 2) return null
    val present = window.filterNotNull()
    val max = present.max()
    if (max <= 0.0) return 0.0
    val weight = (present.min() / max).coerceAtLeast(0.5)
    var sum = 0.0
    var weights = 0.0
    var factor = 1.0
    for (value in window) {
        if (value != null) {
            sum += value * factor
            weights += factor
        }
        factor *= weight
    }
    return floor(sum / weights * 10 + 1e-6) / 10
}
