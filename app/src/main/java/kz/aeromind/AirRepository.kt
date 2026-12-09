package kz.aeromind

import android.content.Context
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kz.aeromind.data.AirModelProvider
import kz.aeromind.data.Cache
import kz.aeromind.data.ChatTurn
import kz.aeromind.data.LlmProvider
import kz.aeromind.data.Locator
import kz.aeromind.data.MissingKeyException
import kz.aeromind.data.SecretStore
import kz.aeromind.data.Settings
import kz.aeromind.data.StationProvider
import kz.aeromind.data.Storage
import kz.aeromind.data.StoredAdvice
import kz.aeromind.domain.ALMATY_DISTRICTS
import kz.aeromind.domain.Advice
import kz.aeromind.domain.AdviceContext
import kz.aeromind.domain.AirSnapshot
import kz.aeromind.domain.Answer
import kz.aeromind.domain.GeoPoint
import kz.aeromind.domain.HOUR_MS
import kz.aeromind.domain.MapStation
import kz.aeromind.domain.StationReading
import kz.aeromind.domain.InvalidAdvice
import kz.aeromind.domain.LocationSource
import kz.aeromind.domain.Place
import kz.aeromind.domain.adviceSignature
import kz.aeromind.domain.advicePrompt
import kz.aeromind.domain.buildContext
import kz.aeromind.domain.buildMapContext
import kz.aeromind.domain.mapAdvicePrompt
import kz.aeromind.domain.chatPrompt
import kz.aeromind.domain.isInAlmaty
import kz.aeromind.domain.nearestDistrict
import kz.aeromind.domain.parseAdvice
import kz.aeromind.domain.parseAnswer
import kz.aeromind.widget.Widgets

sealed interface LocateResult {
    data class Ok(val place: Place) : LocateResult
    data object OutsideAlmaty : LocateResult
    data object Unavailable : LocateResult
}

class AdviceUnavailable(message: String) : Exception(message)

class AirRepository(
    private val context: Context,
    val storage: Storage,
    val secrets: SecretStore,
    val locator: Locator,
    private val model: AirModelProvider,
    private val stations: StationProvider,
    private val llm: LlmProvider,
) {
    private val refreshLock = Mutex()
    private val adviceLock = Mutex()
    private val _cache = MutableStateFlow(storage.cache())
    val cache: StateFlow<Cache> = _cache
    private val _settings = MutableStateFlow(storage.settings())
    val settings: StateFlow<Settings> = _settings

    private fun update(f: (Cache) -> Cache) {
        _cache.value = storage.updateCache(f)
    }

    fun updateSettings(f: (Settings) -> Settings) {
        _settings.value = storage.updateSettings(f)
    }

    fun hasKey() = secrets.hasKey()

    suspend fun locate(): LocateResult {
        val fix = locator.current() ?: return LocateResult.Unavailable
        if (!isInAlmaty(fix.point)) return LocateResult.OutsideAlmaty
        val place = Place(fix.point, nearestDistrict(fix.point).name, fix.source, System.currentTimeMillis())
        setPlace(place)
        return LocateResult.Ok(place)
    }

    fun chooseDistrict(name: String) {
        val district = ALMATY_DISTRICTS.first { it.name == name }
        updateSettings { it.copy(manualDistrict = name) }
        setPlace(Place(district.center, district.name, LocationSource.DISTRICT, System.currentTimeMillis()))
    }

    fun useLocation() = updateSettings { it.copy(manualDistrict = null) }

    private fun setPlace(place: Place) = update { c ->
        val sameDistrict = c.place?.district == place.district
        c.copy(place = place, advice = if (sameDistrict) c.advice else null)
    }

    /** Загружает модель и станции параллельно. Ошибка одного источника не скрывает другой. */
    suspend fun refresh(): AirSnapshot? = refreshLock.withLock {
        val place = _cache.value.place ?: return null
        val now = System.currentTimeMillis()
        val snapshot = coroutineScope {
            val m = async { runCatching { model.current(place.point, now) } }
            val s = async { runCatching { stations.nearby(place.point, now) } }
            val mr = m.await()
            val sr = s.await()
            val previous = _cache.value.snapshot?.takeIf { it.place.district == place.district }
            if (mr.isFailure && sr.isFailure && previous != null) {
                // Сеть недоступна: сохраняем последние данные, они будут помечены как устаревшие.
                return@coroutineScope previous.copy(modelFailed = true, stationsFailed = true)
            }
            AirSnapshot(
                place = place,
                fetchedAt = now,
                model = mr.getOrNull() ?: previous?.model,
                stations = sr.getOrNull() ?: previous?.stations.orEmpty(),
                modelFailed = mr.isFailure,
                stationsFailed = sr.isFailure,
            )
        }
        update { c ->
            val advice = c.advice?.takeIf { it.signature == adviceSignature(snapshot, now) }
            c.copy(snapshot = snapshot, advice = advice)
        }
        Widgets.updateAll(context)
        snapshot
    }

    /** Совет, который можно показывать сейчас: та же ситуация, не старше часа, данные свежие. */
    fun validAdvice(cache: Cache = _cache.value, now: Long = System.currentTimeMillis()): StoredAdvice? {
        val snapshot = cache.snapshot ?: return null
        val advice = cache.advice ?: return null
        if (!snapshot.hasFreshData(now)) return null
        if (advice.signature != adviceSignature(snapshot, now)) return null
        if (now - advice.createdAt > HOUR_MS) return null
        return advice
    }

    fun context(now: Long = System.currentTimeMillis()): AdviceContext? {
        val snapshot = _cache.value.snapshot ?: return null
        if (!snapshot.hasFreshData(now)) return null
        return buildContext(snapshot, now)
    }

    /** Один повтор при неверном ответе, затем сообщение о недоступности. Отклонённый текст не показывается. */
    private suspend fun <T> validated(system: String, turns: List<ChatTurn>, parse: (String) -> T): T {
        val key = secrets.read() ?: throw MissingKeyException()
        var attempt = turns
        repeat(2) {
            val raw = llm.complete(key, system, attempt)
            try {
                return parse(raw)
            } catch (e: InvalidAdvice) {
                // Повтор с указанием причины. Отклонённый текст пользователю не показывается.
                attempt = turns + ChatTurn("assistant", raw) +
                    ChatTurn("user", "Ответ отклонён: ${e.message}. Исправь и пришли JSON заново.")
            }
        }
        throw AdviceUnavailable("Не получилось составить понятный совет, попробуйте ещё раз.")
    }

    suspend fun requestAdvice(background: Boolean = false): Advice = adviceLock.withLock {
        val now = System.currentTimeMillis()
        validAdvice(now = now)?.let { return it.advice }
        val snapshot = _cache.value.snapshot ?: throw AdviceUnavailable("Нет данных")
        val context = context(now) ?: throw AdviceUnavailable("Нет свежих данных")
        val signature = adviceSignature(snapshot, now) ?: throw AdviceUnavailable("Нет свежих данных")
        val advice = validated(
            advicePrompt(context),
            listOf(ChatTurn("user", "Дай совет на ближайшие часы.")),
        ) { parseAdvice(it, context) }
        update { it.copy(advice = StoredAdvice(advice, signature, now, background)) }
        Widgets.updateAll(this.context)
        advice
    }

    suspend fun ask(history: List<ChatTurn>): Answer {
        val now = System.currentTimeMillis()
        val snapshot = _cache.value.snapshot
        // Перед каждым вопросом проверяем свежесть данных.
        if (snapshot == null || now - snapshot.fetchedAt > 15 * 60_000 || !snapshot.hasFreshData(now)) refresh()
        val context = context() ?: throw AdviceUnavailable("Нет свежих данных о воздухе")
        // Ответ модели хранится только в виде отображённого текста; в историю она получает его как assistant.
        return validated(chatPrompt(context), history.takeLast(12)) { parseAnswer(it, context) }
    }

    private val mapAdvice = java.util.concurrent.ConcurrentHashMap<String, Pair<Long, Advice>>()

    /** Короткий совет для датчика на карте. Один и тот же совет не запрашивается повторно полчаса. */
    suspend fun stationAdvice(station: MapStation): Advice {
        val now = System.currentTimeMillis()
        val context = buildMapContext(station.pm25)
        val key = "${station.id}:${context.level.level}"
        mapAdvice[key]?.takeIf { now - it.first < 30 * 60_000L }?.let { return it.second }
        val advice = validated(
            mapAdvicePrompt(context),
            listOf(ChatTurn("user", "Дай короткий совет для этого места.")),
        ) { parseAdvice(it, context) }
        mapAdvice[key] = now to advice
        return advice
    }

    suspend fun cityStations(): List<MapStation> = stations.citywide(System.currentTimeMillis())

    suspend fun stationDetails(station: MapStation): StationReading? {
        val from = _cache.value.place?.point ?: GeoPoint(station.lat, station.lon)
        return stations.details(station, from, System.currentTimeMillis())
    }

    fun saveAlerts(alerts: Map<String, kz.aeromind.domain.AlertState>) = update { it.copy(alerts = alerts) }

    fun markBackgroundAdvice(now: Long) = update { it.copy(lastBackgroundAdviceAt = now) }
}
