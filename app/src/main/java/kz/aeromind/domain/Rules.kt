package kz.aeromind.domain

import kotlin.math.abs

const val MAX_STATION_DISTANCE_M = 5_000.0
const val STATION_CANDIDATES = 6
const val STATIONS_SHOWN = 3

private val REUSABLE_LICENSES = listOf("CC BY", "CC0", "PUBLIC DOMAIN", "DBCL", "ODBL")

fun isReusableLicense(name: String): Boolean {
    val n = name.uppercase()
    // NC и ND не подходят для повторного использования в приложении.
    if ("-NC" in n || "-ND" in n) return false
    return REUSABLE_LICENSES.any { it in n }
}

fun isPlausibleConcentration(value: Double) = value.isFinite() && value >= 0.0 && value <= 2_000.0

fun nearestStations(point: GeoPoint, all: List<Station>): List<Pair<Station, Double>> =
    all.asSequence()
        .distinctBy { it.id }
        .map { it to distanceMeters(point, GeoPoint(it.lat, it.lon)) }
        .filter { it.second <= MAX_STATION_DISTANCE_M }
        .sortedBy { it.second }
        .take(STATION_CANDIDATES)
        .toList()

/** Отбрасывает некорректные, старые и дублирующиеся замеры. */
fun selectReadings(readings: List<StationReading>, now: Long): List<StationReading> =
    readings
        .filter { isPlausibleConcentration(it.pm25) && it.isFresh(now) && isReusableLicense(it.meta.license) }
        .sortedBy { it.distanceM }
        .distinctBy { Triple(Math.round(it.station.lat * 10_000), Math.round(it.station.lon * 10_000), it.pm25) }
        .take(STATIONS_SHOWN)

data class Comparison(val modelPm25: Double, val stationPm25: Double) {
    val difference get() = stationPm25 - modelPm25

    /** Правило интерфейса, не медицинский порог. */
    val notable get() = abs(difference) >= 10.0 && abs(difference) >= 0.3 * modelPm25
    val stationHigher get() = notable && difference > 0
}

fun compare(snapshot: AirSnapshot, now: Long): Comparison? {
    val model = snapshot.freshModel(now)?.pm25 ?: return null
    val station = snapshot.nearest(now)?.pm25 ?: return null
    return Comparison(model, station)
}

/** Самая тревожная из доступных оценок. Ограничивает советы, как индекс не показывается. */
fun riskLevel(snapshot: AirSnapshot, now: Long): AqiCategory? {
    val station = snapshot.nearest(now)
    return listOfNotNull(
        snapshot.freshModel(now)?.usAqi,
        station?.nowCast?.let(::pm25ToAqi),
        station?.pm25?.let(::pm25ToAqi),
    ).maxOrNull()?.let(AqiCategory::of)
}

fun mainPollutant(snapshot: AirSnapshot, now: Long): Pollutant? {
    val model = snapshot.freshModel(now)
    val station = snapshot.nearest(now)
    val modelAqi = model?.usAqi ?: 0
    if (station != null && pm25ToAqi(station.pm25) >= modelAqi) return Pollutant.PM25
    return model?.mainPollutant
}

/** Изменение этой строки означает, что старый совет больше нельзя показывать. */
fun adviceSignature(snapshot: AirSnapshot, now: Long): String? {
    val level = riskLevel(snapshot, now) ?: return null
    return listOf(
        snapshot.place.district,
        level.name,
        mainPollutant(snapshot, now)?.name,
        compare(snapshot, now)?.stationHigher == true,
    ).joinToString("|")
}
