package kz.aeromind.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kz.aeromind.domain.ALMATY_ZONE
import kz.aeromind.domain.GeoPoint
import kz.aeromind.domain.ModelData
import kz.aeromind.domain.ModelHour
import kz.aeromind.domain.Pollutant
import java.time.LocalDateTime
import java.util.Locale

@Serializable
private data class OmCurrent(
    val time: String,
    @SerialName("us_aqi") val usAqi: Int? = null,
    @SerialName("pm2_5") val pm25: Double? = null,
    val pm10: Double? = null,
    @SerialName("nitrogen_dioxide") val no2: Double? = null,
    val ozone: Double? = null,
    @SerialName("us_aqi_pm2_5") val aqiPm25: Int? = null,
    @SerialName("us_aqi_pm10") val aqiPm10: Int? = null,
    @SerialName("us_aqi_nitrogen_dioxide") val aqiNo2: Int? = null,
    @SerialName("us_aqi_ozone") val aqiO3: Int? = null,
)

@Serializable
private data class OmHourly(
    val time: List<String> = emptyList(),
    @SerialName("us_aqi") val usAqi: List<Int?> = emptyList(),
    @SerialName("pm2_5") val pm25: List<Double?> = emptyList(),
)

@Serializable
private data class OmUnits(
    @SerialName("pm2_5") val pm25: String? = null,
    val pm10: String? = null,
    @SerialName("nitrogen_dioxide") val no2: String? = null,
    val ozone: String? = null,
)

@Serializable
private data class OmResponse(
    val current: OmCurrent,
    @SerialName("current_units") val units: OmUnits = OmUnits(),
    val hourly: OmHourly = OmHourly(),
)

private fun localTime(text: String) = LocalDateTime.parse(text).atZone(ALMATY_ZONE).toInstant().toEpochMilli()

private fun Double?.valid(unit: String?) = this?.takeIf { it.isFinite() && it >= 0 && unit == "μg/m³" }

class OpenMeteoProvider : AirModelProvider {
    override suspend fun current(point: GeoPoint, now: Long): ModelData {
        // Округление до ~1 км: точные координаты не покидают телефон.
        val lat = String.format(Locale.US, "%.2f", point.lat)
        val lon = String.format(Locale.US, "%.2f", point.lon)
        val url = "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$lat&longitude=$lon" +
            "&current=us_aqi,pm2_5,pm10,nitrogen_dioxide,ozone,us_aqi_pm2_5,us_aqi_pm10,us_aqi_nitrogen_dioxide,us_aqi_ozone" +
            "&hourly=us_aqi,pm2_5&forecast_hours=8&timezone=Asia%2FAlmaty"
        val r = JSON.decodeFromString<OmResponse>(getText(url))
        val c = r.current
        val perPollutant = listOf(
            Pollutant.PM25 to c.aqiPm25, Pollutant.PM10 to c.aqiPm10,
            Pollutant.NO2 to c.aqiNo2, Pollutant.O3 to c.aqiO3,
        ).mapNotNull { (p, aqi) -> aqi?.takeIf { it >= 0 }?.let { p to it } }.toMap()
        val main = perPollutant.maxByOrNull { it.value }?.key
        val forecast = r.hourly.time.mapIndexed { i, t ->
            ModelHour(
                time = localTime(t),
                usAqi = r.hourly.usAqi.getOrNull(i)?.takeIf { it >= 0 },
                pm25 = r.hourly.pm25.getOrNull(i).valid("μg/m³"),
            )
        }
        val hourStart = localTime(c.time).let { it - it % 3_600_000L }
        return ModelData(
            time = hourStart,
            usAqi = c.usAqi?.takeIf { it in 0..500 },
            pm25 = c.pm25.valid(r.units.pm25),
            pm10 = c.pm10.valid(r.units.pm10),
            no2 = c.no2.valid(r.units.no2),
            o3 = c.ozone.valid(r.units.ozone),
            mainPollutant = main,
            pollutantAqi = perPollutant,
            forecast = forecast,
        )
    }
}
