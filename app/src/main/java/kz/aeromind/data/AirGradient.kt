package kz.aeromind.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kz.aeromind.domain.GeoPoint
import kz.aeromind.domain.HOUR_MS
import kz.aeromind.domain.MapStation
import kz.aeromind.domain.distanceMeters
import kz.aeromind.domain.STATIONS_SHOWN
import kz.aeromind.domain.Station
import kz.aeromind.domain.StationMeta
import kz.aeromind.domain.StationReading
import kz.aeromind.domain.isPlausibleConcentration
import kz.aeromind.domain.isReusableLicense
import kz.aeromind.domain.nearestStations
import kz.aeromind.domain.nowCast
import kz.aeromind.domain.selectReadings
import java.io.File
import java.time.Instant

private const val BASE = "https://map-data.airgradient.com/map/api/v1"
private const val DAY_MS = 24 * HOUR_MS

/** Рамка Алматинской области с запасом: город и область одним запросом (около 150 датчиков, ~27 КБ). */
private const val REGION_BBOX = "xmin=75.1&ymin=42.4&xmax=80.9&ymax=46.3"

@Serializable private data class AgLocation(
    val locationId: Long, val locationName: String = "", val latitude: Double, val longitude: Double,
    val provider: String = "", val sensorType: String = "",
)
@Serializable private data class AgLocations(val items: List<AgLocation> = emptyList())
@Serializable private data class AgLink(val name: String = "", val url: String? = null)
@Serializable private data class AgMeta(
    val ownerName: String? = null, val url: String? = null, val licenses: List<String> = emptyList(),
    val licenseDetails: List<AgLink> = emptyList(), val dataSourceDetail: AgLink? = null,
)
@Serializable private data class AgCurrent(val pm25: Double? = null, val pm10: Double? = null, val measuredAt: String? = null)
@Serializable private data class AgBucket(val timebucket: String, val value: Double? = null)
@Serializable private data class AgHistory(val data: List<AgBucket> = emptyList())
@Serializable private data class AgPoint(
    val type: String = "", val latitude: Double? = null, val longitude: Double? = null,
    val locationId: Long? = null, val locationName: String? = null, val dataSource: String = "", val value: Double? = null,
)
@Serializable private data class AgPoints(val data: List<AgPoint> = emptyList())

@Serializable
private data class StationCache(
    val fetchedAt: Long,
    val stations: List<Station>,
    val meta: Map<Long, StationMeta?> = emptyMap(),
)

/**
 * Список станций кэшируется на сутки, метаданные и лицензия проверяются для каждой станции.
 * Станции берутся из списка городской агломерации Алматы и из запроса по всей области, чтобы датчики Талгара,
 * Каскелена и других мест тоже находились рядом с выбранным районом.
 */
class AirGradientProvider(private val cacheFile: File) : StationProvider {
    private val lock = Mutex()

    private suspend fun cache(now: Long): StationCache = lock.withLock {
        val stored = runCatching { JSON.decodeFromString<StationCache>(cacheFile.readText()) }.getOrNull()
        if (stored != null && now - stored.fetchedAt < DAY_MS) return stored
        val fresh = runCatching {
            val list = JSON.decodeFromString<AgLocations>(getText("$BASE/urban-centers/GHS/2847/locations"))
            val urban = list.items
                // Эталонные станции AirNow приходят через OpenAQ и не отдают текущие замеры.
                .filter { it.provider != "AirNow" }
                .map { Station(it.locationId, it.locationName.trim(), it.latitude, it.longitude, it.provider) }
            val known = urban.mapTo(HashSet()) { it.id }
            val region = runCatching { regionPoints().map { it.first } }.getOrDefault(emptyList())
                .filter { it.id !in known && it.provider != "AirNow" }
            StationCache(fetchedAt = now, stations = urban + region)
        }.getOrElse { if (stored != null) return stored else throw it }
        save(fresh)
        fresh
    }

    private fun save(c: StationCache) = runCatching {
        val tmp = File(cacheFile.path + ".tmp")
        tmp.writeText(JSON.encodeToString(StationCache.serializer(), c))
        tmp.renameTo(cacheFile)
    }

    private suspend fun fetchMeta(station: Station): Result<StationMeta?> = runCatching {
        val m = JSON.decodeFromString<AgMeta>(getText("$BASE/locations/${station.id}"))
        m.licenses.firstOrNull()?.let {
            StationMeta(
                license = it,
                licenseUrl = m.licenseDetails.firstOrNull()?.url,
                owner = m.ownerName?.trim()?.takeIf(String::isNotEmpty),
                ownerUrl = m.url?.let { u -> if (u.startsWith("http")) u else "https://$u" },
                source = m.dataSourceDetail?.name ?: station.provider,
                sourceUrl = m.dataSourceDetail?.url,
            )
        }
    }

    private suspend fun remember(found: Map<Long, StationMeta?>, now: Long) {
        if (found.isEmpty()) return
        val base = cache(now)
        lock.withLock {
            val current = runCatching { JSON.decodeFromString<StationCache>(cacheFile.readText()) }.getOrNull() ?: base
            save(current.copy(meta = current.meta + found))
        }
    }

    private suspend fun meta(station: Station, now: Long): StationMeta? {
        val c = cache(now)
        if (c.meta.containsKey(station.id)) return c.meta[station.id]
        val result = fetchMeta(station).getOrElse { return null }
        remember(mapOf(station.id to result), now)
        return result
    }

    /** Датчики со свежим замером PM2.5 по всей рамке области: станция и значение. */
    private suspend fun regionPoints(): List<Pair<Station, Double>> {
        val url = "$BASE/measurements/current/cluster?$REGION_BBOX&zoom=14&measure=pm25"
        return JSON.decodeFromString<AgPoints>(getText(url)).data.mapNotNull { p ->
            val id = p.locationId ?: return@mapNotNull null
            val value = p.value?.takeIf(::isPlausibleConcentration) ?: return@mapNotNull null
            if (p.type != "sensor" || p.latitude == null || p.longitude == null) return@mapNotNull null
            Station(id, p.locationName.orEmpty().trim(), p.latitude, p.longitude, p.dataSource) to value
        }.distinctBy { it.first.id }
    }

    override suspend fun regionwide(now: Long): List<MapStation> = coroutineScope {
        val points = regionPoints()

        // Лицензию проверяем у каждой станции; ответы кэшируются на сутки вместе со списком.
        val known = cache(now).meta
        val gate = Semaphore(8)
        val fetched = points.map { it.first }.filter { it.id !in known }
            .map { s -> async { gate.withPermit { s.id to fetchMeta(s) } } }
            .map { it.await() }
            .filter { it.second.isSuccess }
            .associate { it.first to it.second.getOrNull() }
        remember(fetched, now)
        val all = known + fetched

        points.filter { (s, _) -> all[s.id]?.let { isReusableLicense(it.license) } == true }
            .map { (s, value) -> MapStation(s.id, s.name, s.lat, s.lon, value) }
    }

    override suspend fun details(station: MapStation, from: GeoPoint, now: Long): StationReading? {
        val s = Station(station.id, station.name, station.lat, station.lon, "AirGradient")
        return reading(s, distanceMeters(from, GeoPoint(station.lat, station.lon)), now)
    }

    private suspend fun reading(station: Station, distanceM: Double, now: Long): StationReading? {
        val meta = meta(station, now) ?: return null
        if (!isReusableLicense(meta.license)) return null
        val current = try {
            JSON.decodeFromString<AgCurrent>(getText("$BASE/locations/${station.id}/measures/current"))
        } catch (e: HttpStatusException) {
            if (e.code == 404) return null else throw e
        }
        val pm25 = current.pm25?.takeIf(::isPlausibleConcentration) ?: return null
        val measuredAt = current.measuredAt?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() } ?: return null
        return StationReading(
            station = station, meta = meta, distanceM = distanceM, pm25 = pm25,
            pm10 = current.pm10?.takeIf(::isPlausibleConcentration), measuredAt = measuredAt,
        )
    }

    /** Почасовые средние за 12 полных часов для NowCast. */
    private suspend fun nowCastFor(station: Station, now: Long): Double? = runCatching {
        val end = now - now % HOUR_MS
        val start = end - 12 * HOUR_MS
        val url = "$BASE/locations/${station.id}/measures/history?start=${Instant.ofEpochMilli(start)}" +
            "&end=${Instant.ofEpochMilli(end)}&bucketSize=1h&measure=pm25"
        val byHour = JSON.decodeFromString<AgHistory>(getText(url)).data.mapNotNull { b ->
            val t = runCatching { Instant.parse(b.timebucket).toEpochMilli() }.getOrNull() ?: return@mapNotNull null
            val v = b.value?.takeIf(::isPlausibleConcentration) ?: return@mapNotNull null
            t to v
        }.toMap()
        nowCast((1..12).map { byHour[end - it * HOUR_MS] })
    }.getOrNull()

    override suspend fun nearby(point: GeoPoint, now: Long): List<StationReading> = coroutineScope {
        val candidates = nearestStations(point, cache(now).stations)
        val results = candidates.map { (s, d) -> async { runCatching { reading(s, d, now) } } }.map { it.await() }
        if (candidates.isNotEmpty() && results.all { it.isFailure }) throw results.first().exceptionOrNull()!!
        val selected = selectReadings(results.mapNotNull { it.getOrNull() }, now).take(STATIONS_SHOWN)
        val nearest = selected.firstOrNull() ?: return@coroutineScope selected
        listOf(nearest.copy(nowCast = nowCastFor(nearest.station, now))) + selected.drop(1)
    }
}
