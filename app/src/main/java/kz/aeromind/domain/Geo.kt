package kz.aeromind.domain

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Где находится место: город Алматы или Алматинская область (в границах после разделения областей в 2022 году). */
enum class Area(val title: String) { CITY("Алматы"), REGION("Алматинская область") }

/**
 * [name] — уникальный ключ, его хранит приложение. [label] — как место называют на экране.
 * [center] — центр района (для районов области это райцентр), расстояния считаются от него.
 */
data class District(
    val name: String,
    val center: GeoPoint,
    val area: Area = Area.CITY,
    val label: String = "$name район",
    /** Райцентр, если он не совпадает с названием района. */
    val seat: String? = null,
    val isCity: Boolean = false,
)

/** Центры районов приблизительные: используются для подписи и ручного выбора. */
val ALMATY_DISTRICTS = listOf(
    District("Алатауский", GeoPoint(43.280, 76.820)),
    District("Алмалинский", GeoPoint(43.253, 76.920)),
    District("Ауэзовский", GeoPoint(43.226, 76.856)),
    District("Бостандыкский", GeoPoint(43.215, 76.905)),
    District("Жетысуский", GeoPoint(43.300, 76.935)),
    District("Медеуский", GeoPoint(43.240, 76.965)),
    District("Наурызбайский", GeoPoint(43.205, 76.790)),
    District("Турксибский", GeoPoint(43.345, 76.975)),
)

/**
 * Города и районы Алматинской области. Координаты райцентров взяты из геокодера Open-Meteo (GeoNames).
 * Районы Жетысуской области (Талдыкорган, Жаркент, Сарканд и другие) выделены в отдельную область в 2022 году и сюда не входят.
 */
val REGION_DISTRICTS = listOf(
    District("Конаев", GeoPoint(43.867, 77.063), Area.REGION, label = "г. Конаев", isCity = true),
    District("Балхашский", GeoPoint(44.806, 76.275), Area.REGION, seat = "Баканас"),
    District("Енбекшиказахский", GeoPoint(43.355, 77.452), Area.REGION, seat = "Есик"),
    District("Жамбылский", GeoPoint(43.223, 76.319), Area.REGION, seat = "Узынагаш"),
    District("Илийский", GeoPoint(43.418, 77.022), Area.REGION, seat = "Отеген батыр"),
    District("Карасайский", GeoPoint(43.198, 76.631), Area.REGION, seat = "Каскелен"),
    District("Кегенский", GeoPoint(43.015, 79.226), Area.REGION, seat = "Кеген"),
    District("Райымбекский", GeoPoint(42.726, 80.175), Area.REGION, seat = "Нарынкол"),
    District("Талгарский", GeoPoint(43.302, 77.238), Area.REGION, seat = "Талгар"),
    District("Уйгурский", GeoPoint(43.538, 79.466), Area.REGION, seat = "Чунджа"),
)

val ALL_DISTRICTS = ALMATY_DISTRICTS + REGION_DISTRICTS

fun districtOf(name: String?): District? = ALL_DISTRICTS.firstOrNull { it.name == name }

/** Рамка Алматинской области с запасом. Точное попадание проверяет [isInServiceArea]. */
private const val NORTH = 46.3
private const val WEST = 75.1
private const val EAST = 80.9

/** Грубая линия южной границы с Киргизией: без неё Иссык-Куль оказался бы в 60 км от центра Алматы, то есть «в зоне». */
private fun southLimit(lon: Double) = if (lon <= 79.0) 42.9 else 42.9 - (lon - 79.0) / 1.9 * 0.45

/** Дальше этого расстояния от ближайшего центра район считаем не нашим: так отсекаются Китай и соседние области. */
const val MAX_DISTANCE_TO_CENTER_M = 110_000.0

fun isInServiceArea(p: GeoPoint): Boolean =
    p.lon in WEST..EAST && p.lat in southLimit(p.lon)..NORTH &&
        distanceMeters(p, nearestDistrict(p).center) <= MAX_DISTANCE_TO_CENTER_M

fun nearestDistrict(p: GeoPoint) = ALL_DISTRICTS.minBy { distanceMeters(p, it.center) }

fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
    val dLat = Math.toRadians(b.lat - a.lat)
    val dLon = Math.toRadians(b.lon - a.lon)
    val h = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sin(dLon / 2).pow(2)
    return 2 * 6_371_000.0 * asin(sqrt(h))
}
