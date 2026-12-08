package kz.aeromind.data

import android.content.Context
import kotlinx.serialization.Serializable
import kz.aeromind.domain.Advice
import kz.aeromind.domain.AirSnapshot
import kz.aeromind.domain.AlertState
import kz.aeromind.domain.Place
import java.io.File

@Serializable
data class Settings(
    val alertsEnabled: Boolean = false,
    val backgroundLocation: Boolean = false,
    val widgetAdvice: Boolean = false,
    val manualDistrict: String? = null,
    val onboarded: Boolean = false,
)

@Serializable
data class StoredAdvice(
    val advice: Advice,
    val signature: String,
    val createdAt: Long,
    val background: Boolean = false,
)

/** Общий кэш приложения, виджетов и фоновой проверки. Маршрут не хранится, только последняя точка. */
@Serializable
data class Cache(
    val place: Place? = null,
    val snapshot: AirSnapshot? = null,
    val advice: StoredAdvice? = null,
    val alerts: Map<String, AlertState> = emptyMap(),
    val lastBackgroundAdviceAt: Long = 0,
)

class Storage(context: Context) {
    private val dir = context.noBackupFilesDir
    private val settingsFile = File(dir, "settings.json")
    private val cacheFile = File(dir, "cache.json")
    val stationCacheFile = File(dir, "stations.json")

    private inline fun <reified T> read(file: File, default: T): T =
        runCatching { JSON.decodeFromString<T>(file.readText()) }.getOrDefault(default)

    private inline fun <reified T> write(file: File, value: T) {
        val tmp = File(file.path + ".tmp")
        tmp.writeText(JSON.encodeToString(value))
        tmp.renameTo(file)
    }

    @Synchronized fun settings(): Settings = read(settingsFile, Settings())
    @Synchronized fun updateSettings(f: (Settings) -> Settings): Settings = f(settings()).also { write(settingsFile, it) }
    @Synchronized fun cache(): Cache = read(cacheFile, Cache())
    @Synchronized fun updateCache(f: (Cache) -> Cache): Cache = f(cache()).also { write(cacheFile, it) }
}
