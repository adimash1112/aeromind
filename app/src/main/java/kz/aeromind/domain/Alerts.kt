package kz.aeromind.domain

import kotlinx.serialization.Serializable

const val ALERT_THRESHOLD = 101

enum class AlertSource(val label: String) {
    MODEL("US AQI, модель CAMS"),
    LOCAL("PM2.5 станции, расчёт приложения NowCast"),
}

@Serializable
data class AlertState(val notifiedLevel: Int = 0, val belowCount: Int = 0)

data class Alert(val source: AlertSource, val aqi: Int, val category: AqiCategory)

/**
 * Предупреждаем при первом значении от 101 и при переходе в более высокую категорию.
 * Состояние сбрасывается после двух проверок подряд ниже порога. Пропуск данных не меняет состояние.
 */
fun evaluateAlert(state: AlertState, aqi: Int?): Pair<AlertState, AqiCategory?> {
    if (aqi == null) return state to null
    if (aqi < ALERT_THRESHOLD) {
        val below = state.belowCount + 1
        return (if (below >= 2) AlertState() else state.copy(belowCount = below)) to null
    }
    val category = AqiCategory.of(aqi)
    return if (category.level > state.notifiedLevel) {
        AlertState(notifiedLevel = category.level) to category
    } else {
        state.copy(belowCount = 0) to null
    }
}

/** Состояния хранятся отдельно по району и источнику. */
fun evaluateAlerts(
    states: Map<String, AlertState>,
    snapshot: AirSnapshot,
    now: Long,
): Pair<Map<String, AlertState>, List<Alert>> {
    val values = mapOf(
        AlertSource.MODEL to snapshot.freshModel(now)?.usAqi,
        AlertSource.LOCAL to snapshot.nearest(now)?.nowCast?.let(::pm25ToAqi),
    )
    val next = states.toMutableMap()
    val alerts = values.mapNotNull { (source, aqi) ->
        val key = "${snapshot.place.district}|${source.name}"
        val (state, category) = evaluateAlert(states[key] ?: AlertState(), aqi)
        next[key] = state
        category?.let { Alert(source, aqi!!, it) }
    }
    return next to alerts
}
