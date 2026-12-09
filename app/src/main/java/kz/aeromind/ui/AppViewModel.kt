package kz.aeromind.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.aeromind.AdviceUnavailable
import kz.aeromind.LocateResult
import kz.aeromind.data.ChatTurn
import kz.aeromind.data.HttpStatusException
import kz.aeromind.domain.MapStation
import kz.aeromind.domain.StationReading
import kz.aeromind.data.MissingKeyException
import kz.aeromind.domain.Advice
import kz.aeromind.domain.AdviceAction
import kz.aeromind.repo
import kz.aeromind.work.Scheduler

enum class LocationPrompt { NONE, ASK_PERMISSION, CHOOSE_DISTRICT, OUTSIDE, UNAVAILABLE }

sealed interface AdviceUi {
    data object Idle : AdviceUi
    data object Loading : AdviceUi
    data object Ready : AdviceUi
    data object NoKey : AdviceUi
    data object NoData : AdviceUi
    data class Error(val message: String) : AdviceUi
}

data class MapUi(
    val stations: List<MapStation> = emptyList(),
    val loading: Boolean = false,
    val failed: Boolean = false,
    val loadedAt: Long = 0,
    val selected: MapStation? = null,
    val details: StationReading? = null,
    val detailsLoading: Boolean = false,
    val advice: Advice? = null,
    val adviceState: AdviceUi = AdviceUi.Idle,
)

data class ChatMessage(val fromUser: Boolean, val text: String, val actions: List<AdviceAction> = emptyList(), val error: Boolean = false)

/** Живёт, пока открыто приложение: вкладки и поворот экрана не очищают чат. */
class AppViewModel(app: Application) : AndroidViewModel(app) {
    val repo = app.repo
    val cache = repo.cache
    val settings = repo.settings

    private val _prompt = MutableStateFlow(LocationPrompt.NONE)
    val prompt: StateFlow<LocationPrompt> = _prompt.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    private val _advice = MutableStateFlow<AdviceUi>(AdviceUi.Idle)
    val advice = _advice.asStateFlow()
    private val _chat = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chat = _chat.asStateFlow()
    private val _chatBusy = MutableStateFlow(false)
    val chatBusy = _chatBusy.asStateFlow()
    private val _keyMasked = MutableStateFlow(repo.secrets.masked())
    val keyMasked = _keyMasked.asStateFlow()

    private val _map = MutableStateFlow(MapUi())
    val map = _map.asStateFlow()
    private var detailsJob: Job? = null
    private var mapAdviceJob: Job? = null

    private var refreshJob: Job? = null
    private var chatJob: Job? = null
    private var started = false

    /** Вызывается при каждом открытии приложения. */
    fun onOpen() {
        // До первого «Начать» разрешения спрашивает приветственный экран.
        if (!settings.value.onboarded) return
        val manual = settings.value.manualDistrict
        when {
            manual != null -> {
                if (cache.value.place?.district != manual) repo.chooseDistrict(manual)
                refresh()
            }
            repo.locator.hasAny() -> locate()
            !started && cache.value.place == null -> _prompt.value = LocationPrompt.ASK_PERMISSION
            cache.value.place != null -> refresh()
            else -> _prompt.value = LocationPrompt.ASK_PERMISSION
        }
        started = true
    }

    fun finishOnboarding(locationGranted: Boolean) {
        repo.updateSettings { it.copy(onboarded = true) }
        started = true
        if (locationGranted) locate() else _prompt.value = LocationPrompt.CHOOSE_DISTRICT
    }

    fun dismissPrompt() {
        _prompt.value = LocationPrompt.NONE
    }

    fun loadMap(force: Boolean = false) {
        val current = _map.value
        if (current.loading || (!force && System.currentTimeMillis() - current.loadedAt < 5 * 60_000)) return
        _map.update { it.copy(loading = true, failed = false) }
        viewModelScope.launch {
            val result = runCatching { repo.regionStations() }
            _map.update {
                result.fold(
                    { list -> it.copy(stations = list, loading = false, loadedAt = System.currentTimeMillis()) },
                    { _ -> it.copy(loading = false, failed = true) },
                )
            }
        }
    }

    fun selectStation(station: MapStation?) {
        detailsJob?.cancel()
        mapAdviceJob?.cancel()
        _map.update {
            it.copy(
                selected = station,
                details = null,
                detailsLoading = station != null,
                advice = null,
                adviceState = if (station == null) AdviceUi.Idle else if (repo.hasKey()) AdviceUi.Loading else AdviceUi.NoKey,
            )
        }
        if (station == null) return
        detailsJob = viewModelScope.launch {
            val details = runCatching { repo.stationDetails(station) }.getOrNull()
            _map.update { it.copy(details = details, detailsLoading = false) }
        }
        // Совет запрашивается параллельно с подробностями датчика.
        if (!repo.hasKey()) return
        mapAdviceJob = viewModelScope.launch {
            val result = try {
                repo.stationAdvice(station) to AdviceUi.Ready
            } catch (_: MissingKeyException) {
                null to AdviceUi.NoKey
            } catch (e: AdviceUnavailable) {
                null to AdviceUi.Error(e.message.orEmpty())
            } catch (e: Exception) {
                null to AdviceUi.Error(connectionError(e))
            }
            _map.update { if (it.selected?.id == station.id) it.copy(advice = result.first, adviceState = result.second) else it }
        }
    }

    fun onPermissionResult(granted: Boolean) {
        if (granted) locate() else _prompt.value = LocationPrompt.CHOOSE_DISTRICT
    }

    fun locate() {
        repo.useLocation()
        viewModelScope.launch {
            _loading.value = true
            when (repo.locate()) {
                is LocateResult.Ok -> _prompt.value = LocationPrompt.NONE
                LocateResult.OutsideArea -> _prompt.value = LocationPrompt.OUTSIDE
                LocateResult.Unavailable -> _prompt.value = LocationPrompt.UNAVAILABLE
            }
            _loading.value = false
            if (cache.value.place != null) refresh()
        }
    }

    fun showDistrictPicker() {
        _prompt.value = LocationPrompt.CHOOSE_DISTRICT
    }

    fun chooseDistrict(name: String) {
        repo.chooseDistrict(name)
        _prompt.value = LocationPrompt.NONE
        refresh()
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _loading.value = true
            repo.refresh()
            _loading.value = false
            loadAdvice()
        }
    }

    fun loadAdvice() {
        val now = System.currentTimeMillis()
        val snapshot = cache.value.snapshot
        when {
            snapshot == null || !snapshot.hasFreshData(now) -> _advice.value = AdviceUi.NoData
            repo.validAdvice() != null -> _advice.value = AdviceUi.Ready
            !repo.hasKey() -> _advice.value = AdviceUi.NoKey
            else -> viewModelScope.launch {
                _advice.value = AdviceUi.Loading
                _advice.value = try {
                    repo.requestAdvice()
                    AdviceUi.Ready
                } catch (_: MissingKeyException) {
                    AdviceUi.NoKey
                } catch (e: AdviceUnavailable) {
                    AdviceUi.Error("Совет сейчас недоступен. ${e.message}")
                } catch (e: Exception) {
                    AdviceUi.Error(connectionError(e))
                }
            }
        }
    }

    fun send(question: String) {
        val text = question.trim()
        if (text.isEmpty() || _chatBusy.value) return
        _chat.update { it + ChatMessage(true, text) }
        chatJob = viewModelScope.launch {
            _chatBusy.value = true
            val history = _chat.value.filterNot { it.error }.map { ChatTurn(if (it.fromUser) "user" else "assistant", it.text) }
            val reply = try {
                val answer = repo.ask(history)
                ChatMessage(false, answer.text, answer.actions)
            } catch (_: MissingKeyException) {
                ChatMessage(false, "Добавьте ключ в настройках, чтобы спрашивать ИИ-агента.", error = true)
            } catch (e: AdviceUnavailable) {
                ChatMessage(false, "Ответ сейчас недоступен. ${e.message}", error = true)
            } catch (e: Exception) {
                ChatMessage(false, connectionError(e), error = true)
            }
            _chat.update { it + reply }
            _chatBusy.value = false
        }
    }

    /** Без технических подробностей: в них может быть адрес сервиса. */
    private fun connectionError(e: Exception) = when ((e as? HttpStatusException)?.code) {
        401, 403 -> "Ключ не подошёл. Проверьте его в настройках."
        402 -> "На ключе закончились деньги."
        429 -> "Слишком много вопросов подряд. Подождите минуту."
        else -> "ИИ-агент не отвечает. Проверьте интернет и попробуйте ещё раз."
    }

    fun newConversation() {
        chatJob?.cancel()
        _chatBusy.value = false
        _chat.value = emptyList()
    }

    fun saveKey(key: String) {
        if (key.isBlank()) return
        repo.secrets.save(key)
        _keyMasked.value = repo.secrets.masked()
        loadAdvice()
    }

    fun deleteKey() {
        repo.secrets.delete()
        _keyMasked.value = null
        _advice.value = AdviceUi.NoKey
    }

    fun setAlerts(enabled: Boolean) = updateSchedule { it.copy(alertsEnabled = enabled) }
    fun setBackgroundLocation(enabled: Boolean) = updateSchedule { it.copy(backgroundLocation = enabled) }
    fun setWidgetAdvice(enabled: Boolean) = updateSchedule { it.copy(widgetAdvice = enabled) }

    private fun updateSchedule(f: (kz.aeromind.data.Settings) -> kz.aeromind.data.Settings) {
        repo.updateSettings(f)
        Scheduler.apply(getApplication(), settings.value)
    }
}
