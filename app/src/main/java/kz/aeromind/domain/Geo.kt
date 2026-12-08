package kz.aeromind.domain

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class District(val name: String, val center: GeoPoint)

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

fun isInAlmaty(p: GeoPoint) = p.lat in 43.03..43.45 && p.lon in 76.70..77.15

fun nearestDistrict(p: GeoPoint) = ALMATY_DISTRICTS.minBy { distanceMeters(p, it.center) }

fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
    val dLat = Math.toRadians(b.lat - a.lat)
    val dLon = Math.toRadians(b.lon - a.lon)
    val h = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sin(dLon / 2).pow(2)
    return 2 * 6_371_000.0 * asin(sqrt(h))
}
