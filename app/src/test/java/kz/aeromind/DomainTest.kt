package kz.aeromind

import kz.aeromind.domain.*
import org.junit.Assert.*
import org.junit.Test

class DomainTest {
    private val now = 1_765_000_000_000L
    private val place = Place(GeoPoint(43.24, 76.91), "Алмалинский", LocationSource.PRECISE, now)
    private val meta = StationMeta("CC BY-SA 4.0")

    private fun reading(id: Long, d: Double, pm: Double, age: Long = 10 * 60_000L, lic: String = "CC BY-SA 4.0") =
        StationReading(Station(id, "S$id", 43.24 + id / 1000.0, 76.91, "AirGradient"), StationMeta(lic), d, pm, measuredAt = now - age)

    private fun snapshot(aqi: Int? = 120, modelPm: Double? = 43.0, stations: List<StationReading> = emptyList()) = AirSnapshot(
        place, now,
        ModelData(time = now - now % HOUR_MS, usAqi = aqi, pm25 = modelPm, mainPollutant = Pollutant.PM25),
        stations,
    )

    @Test fun aqiBreakpoints() {
        assertEquals(50, pm25ToAqi(9.0))
        assertEquals(51, pm25ToAqi(9.1))
        assertEquals(100, pm25ToAqi(35.4))
        assertEquals(101, pm25ToAqi(35.5))
        assertEquals(500, pm25ToAqi(900.0))
        assertEquals(AqiCategory.SENSITIVE, AqiCategory.of(101))
    }

    @Test fun nowCastNeedsTwoOfThreeRecentHours() {
        assertNull(nowCast(listOf(10.0, null, null, 10.0)))
        assertEquals(10.0, nowCast(listOf(10.0, 10.0, null))!!, 0.01)
        // Резкий рост: минимальный вес 0.5, свежий час весит больше.
        val v = nowCast(listOf(80.0, 20.0, 20.0))!!
        assertTrue(v > 50.0 && v < 80.0)
    }

    @Test fun readingsFilteredAndLimited() {
        val list = listOf(
            reading(1, 500.0, 30.0),
            reading(2, 900.0, -1.0),
            reading(3, 1200.0, 30.0, age = 2 * HOUR_MS),
            reading(4, 1500.0, 30.0, age = -10 * 60_000L),
            reading(5, 1600.0, 40.0, lic = "CC BY-NC 4.0"),
            reading(6, 1700.0, 41.0),
            reading(7, 1800.0, 42.0),
            reading(8, 1900.0, 43.0),
        )
        assertEquals(listOf(1L, 6L, 7L), selectReadings(list, now).map { it.station.id })
    }

    @Test fun comparisonRuleNeedsBothThresholds() {
        assertTrue(Comparison(43.0, 77.0).stationHigher)
        assertFalse(Comparison(43.0, 50.0).notable)   // 7 мкг/м³
        assertFalse(Comparison(100.0, 115.0).notable) // 15%
        assertTrue(Comparison(30.0, 15.0).notable && !Comparison(30.0, 15.0).stationHigher)
    }

    @Test fun staleModelIsNotCurrent() {
        val s = snapshot().copy(model = snapshot().model!!.copy(time = now - 3 * HOUR_MS))
        assertNull(s.freshModel(now))
        assertFalse(s.hasFreshData(now))
    }

    @Test fun alertsFireOnceThenOnHigherCategory() {
        var st = AlertState()
        var r = evaluateAlert(st, 120); st = r.first; assertEquals(AqiCategory.SENSITIVE, r.second)
        r = evaluateAlert(st, 130); st = r.first; assertNull(r.second)
        r = evaluateAlert(st, null); st = r.first; assertNull(r.second)   // пропуск не улучшение
        r = evaluateAlert(st, 90); st = r.first; assertNull(r.second)
        r = evaluateAlert(st, 125); st = r.first; assertNull(r.second)    // одна проверка ниже порога не сбрасывает
        r = evaluateAlert(st, 160); st = r.first; assertEquals(AqiCategory.UNHEALTHY, r.second)
        r = evaluateAlert(st, 80); st = r.first
        r = evaluateAlert(st, 70); st = r.first
        r = evaluateAlert(st, 110); assertEquals(AqiCategory.SENSITIVE, r.second)
    }

    @Test fun modelAndLocalAlertsTrackedSeparately() {
        val s = snapshot(aqi = 120, stations = listOf(reading(1, 300.0, 80.0).copy(nowCast = 70.0)))
        val (states, alerts) = evaluateAlerts(emptyMap(), s, now)
        assertEquals(setOf(AlertSource.MODEL, AlertSource.LOCAL), alerts.map { it.source }.toSet())
        assertEquals(2, states.size)
    }

    @Test fun adviceSignatureChangesWithCategoryAndDivergence() {
        val a = adviceSignature(snapshot(aqi = 120, modelPm = 30.0), now)
        val b = adviceSignature(snapshot(aqi = 160), now)
        val c = adviceSignature(snapshot(aqi = 120, modelPm = 30.0, stations = listOf(reading(1, 300.0, 45.0))), now)
        assertNotEquals(a, b)
        assertNotEquals(a, c)
    }

    private val ctx get() = buildContext(snapshot(stations = listOf(reading(1, 300.0, 80.0))), now)!!

    private fun advice(summary: String, explanation: String, actions: String = "\"REDUCE\"") =
        """{"summary":"$summary","explanation":"$explanation","actions":[$actions],"facts":["station_pm25"]}"""

    @Test fun plainShortAdviceAccepted() {
        val result = parseAdvice(advice("Сегодня лучше меньше гулять", "Рядом с вами много мелкой пыли, больше, чем по городу."), ctx)
        assertEquals(listOf(AdviceAction.REDUCE), result.actions)
    }

    @Test fun adviceWithScientificTermsRejected() {
        listOf("Концентрация PM2.5 повышена.", "Индекс AQI высокий.", "Рядом {station_pm25} пыли.", "Много NO₂ в воздухе.").forEach { text ->
            assertThrows(text, InvalidAdvice::class.java) { parseAdvice(advice("Меньше гуляйте", text), ctx) }
        }
    }

    @Test fun longAdviceRejected() {
        assertThrows(InvalidAdvice::class.java) { parseAdvice(advice("Меньше гуляйте", "Много пыли. ".repeat(30)), ctx) }
    }

    @Test fun chatAnswerRendersFacts() {
        val answer = parseAnswer("""{"answer":"Рядом сейчас {station_pm25} пыли.","actions":[]}""", ctx)
        assertTrue(answer.text.contains("80,0 мкг/м³"))
    }

    @Test fun scaleGivesEqualArcToEachCategory() {
        assertEquals(0f, scalePosition(0), 0.001f)
        assertEquals(1f / 6, scalePosition(50), 0.001f)
        assertEquals(0.5f, scalePosition(150), 0.001f)
        assertEquals(1f, scalePosition(900), 0.001f)
    }

    @Test fun adviceWithRawNumbersRejected() {
        val json = """{"summary":"Сократите нагрузки","explanation":"Рядом 80 мкг.","actions":["REDUCE"],"facts":[]}"""
        assertThrows(InvalidAdvice::class.java) { parseAdvice(json, ctx) }
    }

    @Test fun reassuranceRejectedWhenElevated() {
        val json = """{"summary":"Воздух чистый, всё в порядке","explanation":"Можно гулять.","actions":["LATER"],"facts":[]}"""
        assertThrows(InvalidAdvice::class.java) { parseAdvice(json, ctx) }
    }

    @Test fun disallowedActionRejected() {
        val json = """{"summary":"Гуляйте","explanation":"Без ограничений?","actions":["AS_USUAL"],"facts":[]}"""
        assertThrows(InvalidAdvice::class.java) { parseAdvice(json, ctx) }
    }

    @Test fun gasProtectionClaimRejected() {
        val json = """{"answer":"Респиратор защитит вас от газов NO₂.","actions":[]}"""
        assertThrows(InvalidAdvice::class.java) { parseAnswer(json, ctx) }
        val ok = """{"answer":"Респиратор уменьшает вдыхание частиц, но не защищает от газов.","actions":["RESPIRATOR"]}"""
        assertEquals(1, parseAnswer(ok, ctx).actions.size)
    }

    @Test fun promptHasNoCoordinatesOrStationName() {
        val json = ctx.toPromptJson()
        assertFalse(json.contains("43.24"))
        assertFalse(json.contains("S1"))
    }

    @Test fun respiratorNotOfferedForGases() {
        assertFalse(AdviceAction.RESPIRATOR in allowedActions(AqiCategory.UNHEALTHY, Pollutant.O3))
        assertTrue(AdviceAction.RESPIRATOR in allowedActions(AqiCategory.UNHEALTHY, Pollutant.PM25))
    }

    @Test fun mapAdviceUsesOnlyStationFacts() {
        val ctx = buildMapContext(60.8)
        assertTrue(ctx.has("station_pm25") && ctx.has("local_aqi"))
        assertEquals(AqiCategory.UNHEALTHY, ctx.level)
        assertFalse(ctx.has("model_aqi"))
        val ok = """{"summary":"Здесь воздух вредный","explanation":"Рядом много мелкой пыли, лучше не задерживаться на улице.","actions":["INDOORS"],"facts":["station_pm25"]}"""
        assertEquals("Здесь воздух вредный", parseAdvice(ok, ctx).summary)
    }

    @Test fun mapAdviceRejectedWhenReassuringAtBadReading() {
        val ctx = buildMapContext(60.8)
        val bad = """{"summary":"Здесь воздух чистый","explanation":"Можно гулять.","actions":["LATER"],"facts":[]}"""
        assertThrows(InvalidAdvice::class.java) { parseAdvice(bad, ctx) }
    }

    @Test fun mapPromptHasNoStationName() {
        val ctx = buildMapContext(12.0)
        assertFalse(mapAdvicePrompt(ctx).contains("Samal"))
        assertTrue(mapAdvicePrompt(ctx).contains("station_pm25"))
    }

    @Test fun districtNamesAreUniqueAndCentersInsideServiceArea() {
        assertEquals(ALL_DISTRICTS.size, ALL_DISTRICTS.map { it.name }.toSet().size)
        assertEquals(8, ALMATY_DISTRICTS.size)
        assertEquals(10, REGION_DISTRICTS.size)
        ALL_DISTRICTS.forEach { assertTrue("${it.name} вне зоны работы", isInServiceArea(it.center)) }
    }

    @Test fun regionPlacesAreFoundByLocation() {
        // Талгар, Каскелен, Конаев и Нарынкол: свой район, а не ближайший городской.
        assertEquals("Талгарский", nearestDistrict(GeoPoint(43.30, 77.24)).name)
        assertEquals("Карасайский", nearestDistrict(GeoPoint(43.20, 76.63)).name)
        assertEquals("Конаев", nearestDistrict(GeoPoint(43.87, 77.06)).name)
        assertEquals("Райымбекский", nearestDistrict(GeoPoint(42.73, 80.17)).name)
        // Центр Алматы остаётся городским районом.
        assertEquals(Area.CITY, nearestDistrict(GeoPoint(43.238, 76.945)).area)
    }

    @Test fun serviceAreaCutsOffNeighbours() {
        assertTrue(isInServiceArea(GeoPoint(43.24, 76.91)))     // Алматы
        assertTrue(isInServiceArea(GeoPoint(43.01, 79.23)))     // Кеген
        assertFalse(isInServiceArea(GeoPoint(42.87, 74.59)))    // Бишкек
        assertFalse(isInServiceArea(GeoPoint(42.65, 77.08)))    // Чолпон-Ата
        assertFalse(isInServiceArea(GeoPoint(45.02, 78.37)))    // Талдыкорган, Жетысуская область
        assertFalse(isInServiceArea(GeoPoint(51.17, 71.43)))    // Астана
    }

    @Test fun placeLabelsForRegion() {
        val konaev = Place(GeoPoint(43.867, 77.063), "Конаев", LocationSource.DISTRICT, now)
        assertEquals("г. Конаев", konaev.label)
        assertEquals(Area.REGION, konaev.area)
        assertEquals("Расстояния считаются от центра города", konaev.accuracyNote)
        val talgar = Place(GeoPoint(43.30, 77.24), "Талгарский", LocationSource.COARSE, now)
        assertEquals("≈ Талгарский район", talgar.label)
        // Старое сохранённое место читается как раньше.
        assertEquals("Медеуский район", Place(GeoPoint(43.24, 76.96), "Медеуский", LocationSource.PRECISE, now).label)
        assertEquals(Area.CITY, place.area)
    }
}
