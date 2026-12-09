package kz.aeromind.data

import kz.aeromind.domain.GeoPoint
import kz.aeromind.domain.MapStation
import kz.aeromind.domain.ModelData
import kz.aeromind.domain.StationReading

/** Интерфейсы поставщиков: при переходе на свой сервер меняются только реализации. */
interface AirModelProvider {
    suspend fun current(point: GeoPoint, now: Long): ModelData
}

interface StationProvider {
    suspend fun nearby(point: GeoPoint, now: Long): List<StationReading>

    /** Все станции Алматы и Алматинской области со свежими замерами — для карты. */
    suspend fun regionwide(now: Long): List<MapStation>

    /** Подробности одной станции: время замера, расстояние, автор и лицензия. */
    suspend fun details(station: MapStation, from: GeoPoint, now: Long): StationReading?
}

data class ChatTurn(val role: String, val content: String)

interface LlmProvider {
    /** Возвращает текст JSON-ответа модели. */
    suspend fun complete(apiKey: String, system: String, turns: List<ChatTurn>): String
}

class MissingKeyException : Exception("Не задан ключ ИИ-агента")
