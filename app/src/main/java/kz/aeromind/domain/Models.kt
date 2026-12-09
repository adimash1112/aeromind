package kz.aeromind.domain

import kotlinx.serialization.Serializable

const val HOUR_MS = 3_600_000L
const val FUTURE_TOLERANCE_MS = 5 * 60_000L

@Serializable
data class GeoPoint(val lat: Double, val lon: Double)

enum class LocationSource { PRECISE, COARSE, DISTRICT }

@Serializable
data class Place(
    val point: GeoPoint,
    val district: String,
    val source: LocationSource,
    val confirmedAt: Long,
) {
    private val info get() = districtOf(district)

    /** Название места без приписки о точности: «Медеуский район», «г. Конаев». */
    val districtLabel: String get() = info?.label ?: "$district район"

    /** Город Алматы или Алматинская область: по названию района, поэтому старые сохранённые места тоже читаются. */
    val area: Area get() = info?.area ?: Area.CITY

    /** От чего считаются расстояния, если место выбрано вручную. */
    val centerPhrase: String get() = if (info?.isCity == true) "от центра города" else "от центра района"

    val label: String
        get() = when (source) {
            LocationSource.PRECISE -> districtLabel
            LocationSource.COARSE -> "≈ $districtLabel"
            LocationSource.DISTRICT -> districtLabel
        }
    val accuracyNote: String?
        get() = when (source) {
            LocationSource.PRECISE -> null
            LocationSource.COARSE -> "Местоположение приблизительное, расстояния неточные"
            LocationSource.DISTRICT -> "Расстояния считаются $centerPhrase"
        }
}

@Serializable
data class Station(
    val id: Long,
    val name: String,
    val lat: Double,
    val lon: Double,
    val provider: String,
)

@Serializable
data class StationMeta(
    val license: String,
    val licenseUrl: String? = null,
    val owner: String? = null,
    val ownerUrl: String? = null,
    val source: String? = null,
    val sourceUrl: String? = null,
)

@Serializable
data class StationReading(
    val station: Station,
    val meta: StationMeta,
    val distanceM: Double,
    val pm25: Double,
    val pm10: Double? = null,
    val measuredAt: Long,
    /** NowCast PM2.5, расчёт приложения по почасовой истории станции. */
    val nowCast: Double? = null,
) {
    fun isFresh(now: Long) = measuredAt <= now + FUTURE_TOLERANCE_MS && now - measuredAt <= HOUR_MS
}

/** [plain] — простое название для заголовков, [label] — научное, обычным шрифтом. */
enum class Pollutant(val plain: String, val label: String) {
    PM25("Мелкая пыль", "PM2.5"), PM10("Крупная пыль", "PM10"), NO2("Газы от машин", "NO₂"), O3("Озон", "O₃");

    val isParticle get() = this == PM25 || this == PM10
}

@Serializable
data class ModelHour(val time: Long, val usAqi: Int? = null, val pm25: Double? = null)

@Serializable
data class ModelData(
    /** Начало часа, к которому относится оценка. */
    val time: Long,
    val usAqi: Int? = null,
    val pm25: Double? = null,
    val pm10: Double? = null,
    val no2: Double? = null,
    val o3: Double? = null,
    val mainPollutant: Pollutant? = null,
    /** Индекс US AQI по каждому загрязнителю, чтобы объяснить его уровень словами. */
    val pollutantAqi: Map<Pollutant, Int> = emptyMap(),
    val forecast: List<ModelHour> = emptyList(),
) {
    fun isCurrent(now: Long) = now >= time - FUTURE_TOLERANCE_MS && now < time + HOUR_MS + FUTURE_TOLERANCE_MS
}

/** Точка на карте: последний замер мелкой пыли за час. */
data class MapStation(val id: Long, val name: String, val lat: Double, val lon: Double, val pm25: Double)

@Serializable
data class AirSnapshot(
    val place: Place,
    val fetchedAt: Long,
    val model: ModelData? = null,
    /** Отсортированы по расстоянию. */
    val stations: List<StationReading> = emptyList(),
    val modelFailed: Boolean = false,
    val stationsFailed: Boolean = false,
) {
    fun freshModel(now: Long) = model?.takeIf { it.isCurrent(now) }
    fun freshStations(now: Long) = stations.filter { it.isFresh(now) }
    fun nearest(now: Long) = freshStations(now).firstOrNull()
    fun hasFreshData(now: Long) = freshModel(now)?.usAqi != null || nearest(now) != null
    fun forecastAhead(now: Long) = model?.forecast.orEmpty().filter { it.time > now }.take(6)
}
