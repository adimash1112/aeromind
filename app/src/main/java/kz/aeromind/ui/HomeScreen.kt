package kz.aeromind.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kz.aeromind.R
import kz.aeromind.data.Cache
import kz.aeromind.data.StoredAdvice
import kz.aeromind.domain.ALL_DISTRICTS
import kz.aeromind.domain.Area
import kz.aeromind.domain.AirSnapshot
import kz.aeromind.domain.AqiCategory
import kz.aeromind.domain.LocationSource
import kz.aeromind.domain.Pollutant
import kz.aeromind.domain.StationReading
import kz.aeromind.domain.clock
import kz.aeromind.domain.compare
import kz.aeromind.domain.distance
import kz.aeromind.domain.micrograms
import kz.aeromind.domain.number
import kz.aeromind.domain.pm10Category
import kz.aeromind.domain.pm25ToAqi

class HomeActions(
    val askPermission: () -> Unit,
    val pickDistrict: () -> Unit,
    val district: (String) -> Unit,
    val dismissPrompt: () -> Unit,
    val refresh: () -> Unit,
    val retryAdvice: () -> Unit,
    val openChat: () -> Unit,
    val openSettings: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    cache: Cache,
    prompt: LocationPrompt,
    loading: Boolean,
    advice: AdviceUi,
    validAdvice: StoredAdvice?,
    alertsOn: Boolean,
    actions: HomeActions,
) {
    val now = System.currentTimeMillis()
    val snapshot = cache.snapshot?.takeIf { it.place.district == cache.place?.district }
    PullToRefreshBox(isRefreshing = loading, onRefresh = actions.refresh, modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier.widthIn(max = 560.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Header(cache, loading, alertsOn, actions)
                if (cache.place == null) {
                    when (prompt) {
                        LocationPrompt.ASK_PERMISSION -> PermissionCard(actions)
                        LocationPrompt.NONE -> if (loading) Loading("Ищем, где вы находитесь…") else PermissionCard(actions)
                        else -> Panel { DistrictPicker(prompt, null, actions.district) }
                    }
                } else if (snapshot == null) {
                    if (loading) Loading("Узнаём, какой сейчас воздух…") else NoData(null, actions.refresh)
                } else if (!snapshot.hasFreshData(now)) {
                    NoData(snapshot, actions.refresh)
                } else {
                    Appear(0) { Verdict(snapshot, now) }
                    Appear(1) { Nearby(snapshot, now) }
                    Appear(2) { AdviceCard(advice, validAdvice, actions) }
                    Appear(3) { Pollutants(snapshot, now) }
                    Appear(4) { Forecast(snapshot, now) }
                    Appear(5) { Sources(snapshot, now) }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
    val sheet = prompt == LocationPrompt.CHOOSE_DISTRICT || prompt == LocationPrompt.OUTSIDE || prompt == LocationPrompt.UNAVAILABLE
    if (sheet && cache.place != null) {
        ModalBottomSheet(
            onDismissRequest = actions.dismissPrompt,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Surface,
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp).navigationBarsPadding()) {
                DistrictPicker(prompt, cache.place.district, actions.district)
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(onClick = actions.askPermission) { Text("Определить по геолокации") }
            }
        }
    }
}

@Composable
private fun Header(cache: Cache, loading: Boolean, alertsOn: Boolean, actions: HomeActions) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Ic(R.drawable.ic_pin, null, Mint, 28.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f).clickable(onClickLabel = "Выбрать район", onClick = actions.pickDistrict).padding(vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val area = cache.place?.area
                Text(
                    area?.title ?: "Алматы",
                    fontSize = if (area == Area.REGION) 19.sp else 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain,
                    maxLines = 1,
                )
                Spacer(Modifier.width(4.dp))
                Ic(R.drawable.ic_chevron_down, null, TextMuted, 22.dp)
            }
            Caption(cache.place?.label ?: "Район не выбран")
        }
        val spin = if (loading) {
            rememberInfiniteTransition(label = "refresh").animateFloat(
                0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "spin",
            )
        } else {
            null
        }
        IconButton(onClick = actions.refresh, enabled = !loading) {
            Ic(R.drawable.ic_refresh, "Обновить", modifier = Modifier.graphicsLayer { rotationZ = spin?.value ?: 0f })
        }
        IconButton(onClick = actions.openSettings) {
            Ic(R.drawable.ic_bell, if (alertsOn) "Уведомления включены" else "Уведомления выключены", if (alertsOn) Mint else TextMuted)
        }
    }
}

@Composable
private fun PermissionCard(actions: HomeActions) = Panel {
    Heading("Где вы сейчас?")
    Spacer(Modifier.height(6.dp))
    Caption("Так мы покажем воздух рядом с вами. Путь не сохраняется.")
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = actions.askPermission) { Text("Разрешить") }
        FilledTonalButton(onClick = actions.pickDistrict) { Text("Выбрать район") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DistrictPicker(prompt: LocationPrompt, current: String?, onDistrict: (String) -> Unit) {
    Heading(
        when (prompt) {
            LocationPrompt.OUTSIDE -> "Вы вне Алматы и области"
            LocationPrompt.UNAVAILABLE -> "Не получилось найти вас"
            else -> "Выберите место"
        },
    )
    Spacer(Modifier.height(4.dp))
    Caption(
        if (prompt == LocationPrompt.OUTSIDE) "Приложение работает для Алматы и Алматинской области. Можно посмотреть любой район."
        else "Расстояния будем считать от середины района или от райцентра.",
    )
    Area.entries.forEach { area ->
        Spacer(Modifier.height(14.dp))
        Text(area.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextMuted)
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ALL_DISTRICTS.filter { it.area == area }.forEach { d ->
                FilterChip(selected = d.name == current, onClick = { onDistrict(d.name) }, label = { Text(d.name) })
            }
        }
    }
}

@Composable
private fun Loading(text: String) = Panel {
    Text(text, fontSize = 16.sp, color = TextMain)
    Spacer(Modifier.height(12.dp))
    Shimmer()
}

/** Мерцающие полоски на время загрузки. */
@Composable
private fun Shimmer() {
    val alpha by rememberInfiniteTransition(label = "shimmer").animateFloat(
        0.35f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "alpha",
    )
    Column(Modifier.graphicsLayer { this.alpha = alpha }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(1f, 0.85f, 0.6f).forEach { width ->
            Box(Modifier.fillMaxWidth(width).height(14.dp).clip(RoundedCornerShape(7.dp)).background(Accent))
        }
    }
}

@Composable
private fun NoData(snapshot: AirSnapshot?, onRetry: () -> Unit) = Panel {
    Heading("Пока нет свежих данных")
    Spacer(Modifier.height(4.dp))
    val last = snapshot?.let { s -> listOfNotNull(s.model?.time, s.stations.maxOfOrNull { it.measuredAt }).maxOrNull() }
    Caption(
        (last?.let { "Последний замер был в ${clock(it)}. " } ?: "") +
            "Проверьте интернет: без новых данных мы не можем сказать, какой воздух сейчас.",
    )
    Spacer(Modifier.height(12.dp))
    Button(onClick = onRetry) { Text("Повторить") }
}

@Composable
private fun Verdict(s: AirSnapshot, now: Long) = Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
    AirDial(s.freshModel(now)?.usAqi)
    Caption(
        if (s.freshModel(now) != null) "Расчёт по району (модель CAMS) · обновлено ${clock(s.fetchedAt)}"
        else "Расчёта по району нет, смотрите замер рядом",
        center = true,
    )
}

@Composable
private fun Nearby(s: AirSnapshot, now: Long) = Panel {
    val station = s.nearest(now)
    if (station == null) {
        Heading("Рядом нет свежих замеров")
        Spacer(Modifier.height(4.dp))
        Caption(
            if (s.stationsFailed) "Не получилось загрузить датчики."
            else "В пределах 5 км нет датчиков с замером за последний час. Дуга выше — это расчёт, а не замер на улице.",
        )
        return@Panel
    }
    val category = AqiCategory.of(pm25ToAqi(station.pm25))
    Heading("Рядом с вами пыли ${category.amount}")
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.Bottom) {
        Text(number(station.pm25), fontSize = 36.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, color = TextMain)
        Spacer(Modifier.width(8.dp))
        Caption("мкг/м³ · PM2.5", Modifier.padding(bottom = 5.dp))
    }
    Spacer(Modifier.height(8.dp))
    val from = if (s.place.source == LocationSource.DISTRICT) s.place.centerPhrase else "от вас"
    Caption("Датчик «${station.station.name}», ${distance(station.distanceM)} $from, замер в ${clock(station.measuredAt)}")
    compare(s, now)?.takeIf { it.notable }?.let { c ->
        Spacer(Modifier.height(10.dp))
        Text(
            if (c.stationHigher) "Здесь грязнее, чем в среднем по расчёту" else "Здесь чище, чем в среднем по расчёту",
            color = if (c.stationHigher) Warning else Mint,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Caption("Датчик ${number(c.stationPm25)}, расчёт ${number(c.modelPm25)} мкг/м³. Датчик показывает этот момент, расчёт — среднее за час.")
    }
    station.nowCast?.let {
        Spacer(Modifier.height(8.dp))
        val aqi = pm25ToAqi(it)
        Caption("За последние часы: ${AqiCategory.of(aqi).title.lowercase()} (индекс $aqi, расчёт NowCast по этому датчику)")
    }
}

@Composable
private fun AdviceCard(state: AdviceUi, stored: StoredAdvice?, actions: HomeActions) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier.fillMaxWidth()
            .pressable(if (state == AdviceUi.NoKey) actions.openSettings else actions.openChat)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Accent, SurfaceHigh)))
            .border(1.dp, AccentLine, shape)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Ic(R.drawable.ic_sparkle, null, Mint, 24.dp)
            Spacer(Modifier.width(10.dp))
            Heading("Совет от ИИ-агента")
        }
        Spacer(Modifier.height(10.dp))
        when {
            stored != null -> {
                Text(stored.advice.summary, fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, color = TextMain)
                Spacer(Modifier.height(6.dp))
                Text(stored.advice.explanation, fontSize = 15.sp, lineHeight = 21.sp, color = TextMain)
                ActionList(stored.advice.actions)
                Spacer(Modifier.height(10.dp))
                Caption("Нажмите, чтобы спросить. ИИ может ошибаться.")
            }
            state == AdviceUi.Loading -> {
                Caption("ИИ-агент подбирает совет…", color = TextMain)
                Spacer(Modifier.height(10.dp))
                Shimmer()
            }
            state == AdviceUi.NoKey -> {
                Text("Чтобы получать советы, добавьте ключ в настройках", fontSize = 15.sp, color = TextMain)
                Spacer(Modifier.height(10.dp))
                Button(onClick = actions.openSettings) { Text("Открыть настройки") }
            }
            state is AdviceUi.Error -> {
                Text(state.message, fontSize = 15.sp, color = TextMain)
                Spacer(Modifier.height(10.dp))
                FilledTonalButton(onClick = actions.retryAdvice) { Text("Повторить") }
            }
            else -> FilledTonalButton(onClick = actions.retryAdvice) { Text("Получить совет") }
        }
    }
}

private class PollutantValue(val kind: Pollutant, val value: Double?, val category: AqiCategory?, val origin: String)

@Composable
private fun Pollutants(s: AirSnapshot, now: Long) {
    val model = s.freshModel(now)
    val station = s.nearest(now)
    fun fromModel(kind: Pollutant, value: Double?) =
        PollutantValue(kind, value, model?.pollutantAqi?.get(kind)?.let(AqiCategory::of), "расчёт по району")
    val items = listOf(
        station?.let { PollutantValue(Pollutant.PM25, it.pm25, AqiCategory.of(pm25ToAqi(it.pm25)), "датчик рядом") }
            ?: fromModel(Pollutant.PM25, model?.pm25),
        station?.pm10?.let { PollutantValue(Pollutant.PM10, it, pm10Category(it), "датчик рядом") }
            ?: fromModel(Pollutant.PM10, model?.pm10),
        fromModel(Pollutant.NO2, model?.no2),
        fromModel(Pollutant.O3, model?.o3),
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { pair ->
            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { item ->
                    Panel(Modifier.weight(1f).fillMaxHeight()) {
                        Heading(item.kind.plain)
                        Caption(item.kind.label)
                        Spacer(Modifier.height(8.dp))
                        Text(number(item.value), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextMain)
                        Caption("мкг/м³")
                        Spacer(Modifier.height(8.dp))
                        item.category?.let { LevelChip(it) }
                        Spacer(Modifier.height(6.dp))
                        Caption(if (item.value == null) "нет данных" else item.origin)
                    }
                }
            }
        }
    }
}

@Composable
private fun Forecast(s: AirSnapshot, now: Long) = Panel {
    Heading("Что будет дальше")
    Caption("Прогноз на 6 часов · US AQI")
    Spacer(Modifier.height(10.dp))
    ForecastChart(s.forecastAhead(now))
}

@Composable
private fun Sources(s: AirSnapshot, now: Long) {
    var open by rememberSaveable { mutableStateOf(false) }
    val uri = LocalUriHandler.current
    Panel(onClick = { open = !open }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading("Откуда эти цифры", Modifier.weight(1f))
            Ic(R.drawable.ic_chevron_down, if (open) "Свернуть" else "Развернуть", TextMuted, modifier = Modifier.graphicsLayer { rotationZ = if (open) 180f else 0f })
        }
        AnimatedVisibility(open) {
            Column {
                Spacer(Modifier.height(10.dp))
                Text("Расчёт по району", fontWeight = FontWeight.Medium, color = TextMain)
                Caption("Модель Copernicus (CAMS) через Open-Meteo. Это оценка для большой территории, а не замер на улице. Координаты округлены примерно до 1 км.")
                Link("open-meteo.com", "https://open-meteo.com/en/docs/air-quality-api", uri)
                s.model?.let { Caption("Час оценки: ${clock(it.time)}") }
                Spacer(Modifier.height(12.dp))
                Text("Датчики в пределах 5 км", fontWeight = FontWeight.Medium, color = TextMain)
                val fresh = s.freshStations(now)
                if (fresh.isEmpty()) Caption("Нет свежих замеров")
                fresh.forEachIndexed { i, r -> StationRow(r, i == 0, uri) }
                Spacer(Modifier.height(8.dp))
                Caption("Данные датчиков — AirGradient Map API. Сравнение и NowCast считает приложение.")
            }
        }
    }
}

@Composable
private fun StationRow(r: StationReading, nearest: Boolean, uri: UriHandler) {
    Spacer(Modifier.height(8.dp))
    Text((if (nearest) "Основной: " else "") + r.station.name, fontSize = 14.sp, color = TextMain)
    Caption("PM2.5 ${micrograms(r.pm25)} · ${clock(r.measuredAt)} · ${distance(r.distanceM)}")
    LicenseLines(r, uri)
}

@Composable
fun LicenseLines(r: StationReading, uri: UriHandler, muted: Color = TextMuted, link: Color = Mint) {
    Caption(listOfNotNull(r.meta.owner?.let { "Автор: $it" }, "Лицензия: ${r.meta.license}", r.meta.source?.let { "Платформа: $it" }).joinToString(" · "), color = muted)
    r.meta.licenseUrl?.let { Link("Текст лицензии", it, uri, link) }
    r.meta.ownerUrl?.let { Link(it.removePrefix("https://").removePrefix("http://"), it, uri, link) }
}

@Composable
private fun Link(text: String, url: String, uri: UriHandler, color: Color = Mint) {
    Text(
        text,
        color = color,
        fontSize = 13.sp,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable { runCatching { uri.openUri(url) } }.padding(vertical = 4.dp),
    )
}
