package kz.aeromind.domain

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

val ALMATY_ZONE: ZoneId = ZoneId.of("Asia/Almaty")
private val CLOCK = DateTimeFormatter.ofPattern("HH:mm")

fun clock(time: Long): String = CLOCK.format(Instant.ofEpochMilli(time).atZone(ALMATY_ZONE))

fun number(value: Double?): String = when {
    value == null -> "—"
    value >= 100 -> value.roundToInt().toString()
    else -> String.format(Locale.forLanguageTag("ru"), "%.1f", value)
}

fun micrograms(value: Double?) = if (value == null) "—" else "${number(value)} мкг/м³"

fun distance(meters: Double): String =
    if (meters < 950) "${(meters / 100).roundToInt().coerceAtLeast(1) * 100} м"
    else String.format(Locale.forLanguageTag("ru"), "%.1f км", meters / 1000)
