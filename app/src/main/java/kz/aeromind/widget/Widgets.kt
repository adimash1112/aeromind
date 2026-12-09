package kz.aeromind.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import kz.aeromind.MainActivity
import kz.aeromind.R
import kz.aeromind.data.Cache
import kz.aeromind.domain.AdviceAction
import kz.aeromind.domain.AqiCategory
import kz.aeromind.domain.Pollutant
import kz.aeromind.domain.clock
import kz.aeromind.domain.micrograms
import kz.aeromind.repo
import kz.aeromind.work.RecheckWorker
import kz.aeromind.work.Scheduler

private val BG = Color(0xFF1A231F)
private val TEXT = Color(0xFFE8F0EB)
private val MUTED = Color(0xFF9AA8A0)
private val MINT = Color(0xFF9BE3BB)
private val BUTTON = Color(0xFF25423A)

private fun c(color: Color) = ColorProvider(day = color, night = color)

object Widgets {
    /** Пока идёт проверка, виджет показывает «Проверяем…». Метка гаснет сама, если проверка зависла. */
    @Volatile private var busyUntil = 0L

    /** Меняется при каждом старте и конце проверки: открытая сессия Glance по нему перерисовывает виджет. */
    internal val stamp = MutableStateFlow(0L)

    internal fun touch() { stamp.value = System.nanoTime() }

    private fun ids(context: Context, cls: Class<*>) =
        AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, cls))

    fun hasLarge(context: Context) = ids(context, LargeWidgetReceiver::class.java).isNotEmpty()
    fun any(context: Context) = hasLarge(context) || ids(context, SmallWidgetReceiver::class.java).isNotEmpty()

    internal fun isBusy(now: Long) = now < busyUntil

    suspend fun updateAll(context: Context) {
        runCatching { SmallWidget().updateAll(context) }
        runCatching { LargeWidget().updateAll(context) }
    }

    suspend fun startRecheck(context: Context) {
        busyUntil = System.currentTimeMillis() + 60_000
        touch()
        updateAll(context)
        RecheckWorker.start(context)
    }

    suspend fun finishRecheck(context: Context) {
        busyUntil = 0
        touch()
        updateAll(context)
    }
}

/** Нажатие на кнопку «Проверить заново». */
class RecheckAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        Widgets.startRecheck(context)
    }
}

private class WidgetData(cache: Cache, context: Context, now: Long) {
    val snapshot = cache.snapshot
    val model = snapshot?.freshModel(now)
    val station = snapshot?.nearest(now)
    val fresh = snapshot?.hasFreshData(now) == true
    val aqi = model?.usAqi
    val category = aqi?.let(AqiCategory::of)
    val advice = context.repo.validAdvice(cache, now)
    val hasKey = context.repo.hasKey()
    val forecast = snapshot?.forecastAhead(now).orEmpty()
}

@Composable
private fun Icon(@DrawableRes res: Int, tint: Color, size: Dp, description: String? = null) = Image(
    provider = ImageProvider(res),
    contentDescription = description,
    modifier = GlanceModifier.size(size),
    colorFilter = ColorFilter.tint(c(tint)),
)

private fun AdviceAction.iconRes() = when (this) {
    AdviceAction.AS_USUAL -> R.drawable.ic_walk
    AdviceAction.WATCH, AdviceAction.SENSITIVE_REDUCE -> R.drawable.ic_heart
    AdviceAction.REDUCE, AdviceAction.AVOID -> R.drawable.ic_run
    AdviceAction.INDOORS -> R.drawable.ic_indoor
    AdviceAction.WINDOWS -> R.drawable.ic_window
    AdviceAction.RESPIRATOR -> R.drawable.ic_mask
    AdviceAction.LATER -> R.drawable.ic_clock
}

/** Кнопка с иконкой и подписью. Во время проверки показывает «Проверяем…» и не нажимается. */
@Composable
private fun RecheckButton(busy: Boolean, short: Boolean) {
    val base = GlanceModifier.background(BUTTON).cornerRadius(16.dp).padding(horizontal = 10.dp, vertical = 6.dp)
    Row(
        modifier = if (busy) base else base.clickable(actionRunCallback<RecheckAction>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(R.drawable.ic_refresh, MINT, 14.dp)
        Spacer(GlanceModifier.width(5.dp))
        Text(
            if (busy) "Проверяем…" else if (short) "Заново" else "Проверить заново",
            style = TextStyle(color = c(MINT), fontSize = 11.sp, fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
    }
}

@Composable
private fun WidgetBody() {
    val context = androidx.glance.LocalContext.current
    val stamp by Widgets.stamp.collectAsState()
    val cache by context.repo.cache.collectAsState()
    val now = System.currentTimeMillis()
    val d = WidgetData(cache, context, now)
    LaunchedEffect(stamp) {
        // Если проверка зависла, через минуту кнопка снова становится нажимаемой.
        if (Widgets.isBusy(System.currentTimeMillis())) {
            delay(61_000)
            Widgets.touch()
        }
    }
    val size = LocalSize.current
    val height = size.height
    val short = size.width < 150.dp
    val showUpdated = size.width >= 260.dp
    val busy = Widgets.isBusy(now)
    val accent = if (d.fresh && d.category != null) Color(d.category.color) else MUTED
    // В одном контейнере Glance держит не больше десяти элементов, поэтому блоки лежат во вложенных колонках.
    Column(
        modifier = GlanceModifier.fillMaxSize().background(BG).cornerRadius(20.dp).padding(12.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(R.drawable.ic_pin, MUTED, 14.dp)
                Spacer(GlanceModifier.width(4.dp))
                Text(
                    d.snapshot?.place?.label ?: "AeroMind",
                    style = TextStyle(color = c(MUTED), fontSize = 12.sp),
                    maxLines = 1,
                )
            }
            if (d.snapshot == null) {
                Text("Откройте приложение", style = TextStyle(color = c(TEXT), fontSize = 14.sp))
            } else if (!d.fresh) {
                Text("Нет свежих данных", style = TextStyle(color = c(TEXT), fontSize = 15.sp, fontWeight = FontWeight.Medium))
                Text("Последняя запись ${clock(d.snapshot.fetchedAt)}", style = TextStyle(color = c(MUTED), fontSize = 12.sp))
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        d.aqi?.toString() ?: "—",
                        style = TextStyle(color = c(accent), fontSize = if (height < 150.dp) 30.sp else 38.sp, fontWeight = FontWeight.Bold),
                    )
                    Spacer(GlanceModifier.width(6.dp))
                    Text("US AQI · расчёт", style = TextStyle(color = c(MUTED), fontSize = 11.sp))
                }
                Text(d.category?.title ?: "Нет модельной оценки", style = TextStyle(color = c(TEXT), fontSize = 13.sp), maxLines = 1)

                // Чем выше виджет, тем больше подробностей. Всё, что не помещается, не рисуется.
                if (height >= 230.dp) StationLine(d)
                if (height >= 400.dp) PollutantGrid(d)
                if (height >= 330.dp && d.forecast.isNotEmpty()) ForecastChart(d.forecast.map { it.time to it.usAqi }, tall = height >= 400.dp)
                if (height >= 450.dp) OutlookLine(d)
                if (height >= 175.dp) {
                    Column(modifier = GlanceModifier.padding(top = 8.dp)) {
                        AdviceBlock(d, showActions = height >= 360.dp, lines = if (height >= 230.dp) 3 else 2)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.fillMaxWidth().padding(top = 6.dp)) {
            if (showUpdated && d.snapshot != null) {
                Text(
                    "Обновлено ${clock(d.snapshot.fetchedAt)}",
                    style = TextStyle(color = c(MUTED), fontSize = 10.sp),
                    modifier = GlanceModifier.defaultWeight(),
                    maxLines = 1,
                )
            } else {
                Spacer(GlanceModifier.defaultWeight())
            }
            RecheckButton(busy, short)
        }
    }
}

@Composable
private fun StationLine(d: WidgetData) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.padding(top = 8.dp)) {
        Icon(R.drawable.ic_pin, MINT, 14.dp)
        Spacer(GlanceModifier.width(6.dp))
        Text(
            d.station?.let { "Пыль рядом: ${micrograms(it.pm25)}" } ?: "Станций рядом нет",
            style = TextStyle(color = c(TEXT), fontSize = 12.sp, fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
    }
}

/** Что именно в воздухе: индекс по каждому загрязнителю, цвет точки показывает уровень. */
@Composable
private fun PollutantGrid(d: WidgetData) {
    val map = d.model?.pollutantAqi.orEmpty()
    val items = Pollutant.entries.mapNotNull { p -> map[p]?.let { p to it } }
    if (items.isEmpty()) return
    Column(modifier = GlanceModifier.padding(top = 10.dp)) {
        Text("Что в воздухе · индекс", style = TextStyle(color = c(MUTED), fontSize = 10.sp), maxLines = 1)
        items.chunked(2).forEach { pair ->
            Row(modifier = GlanceModifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                pair.forEach { (pollutant, value) ->
                    Row(modifier = GlanceModifier.defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = GlanceModifier.size(8.dp).cornerRadius(4.dp).background(Color(AqiCategory.of(value).color))) {}
                        Spacer(GlanceModifier.width(6.dp))
                        Text(
                            "${pollutant.label}  $value",
                            style = TextStyle(color = c(TEXT), fontSize = 12.sp, fontWeight = FontWeight.Medium),
                            maxLines = 1,
                        )
                    }
                }
                if (pair.size == 1) Spacer(GlanceModifier.defaultWeight())
            }
        }
    }
}

/** Одна фраза о ближайших часах: станет чище, хуже или без перемен. По прогнозу модели, не по совету ИИ. */
@Composable
private fun OutlookLine(d: WidgetData) {
    val now = d.aqi ?: return
    val hours = d.forecast.filter { it.usAqi != null }
    if (hours.isEmpty()) return
    val best = hours.minBy { it.usAqi!! }
    val worst = hours.maxBy { it.usAqi!! }
    val text = when {
        best.usAqi!! <= now - 8 -> "Чище станет около ${clock(best.time)} · US AQI ${best.usAqi}"
        worst.usAqi!! >= now + 8 -> "Хуже станет около ${clock(worst.time)} · US AQI ${worst.usAqi}"
        else -> "Ближайшие часы без заметных перемен"
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.padding(top = 8.dp)) {
        Icon(R.drawable.ic_clock, MINT, 14.dp)
        Spacer(GlanceModifier.width(6.dp))
        Text(text, style = TextStyle(color = c(TEXT), fontSize = 12.sp, fontWeight = FontWeight.Medium), maxLines = 1)
    }
}

@Composable
private fun AdviceBlock(d: WidgetData, showActions: Boolean, lines: Int) {
    val advice = d.advice?.advice
    Row(verticalAlignment = Alignment.Top) {
        Icon(R.drawable.ic_sparkle, MINT, 14.dp)
        Spacer(GlanceModifier.width(6.dp))
        Column {
            if (advice != null) {
                Text(advice.summary, style = TextStyle(color = c(TEXT), fontSize = 12.sp, fontWeight = FontWeight.Medium), maxLines = lines)
                Text(
                    "Совет ИИ-агента · ${clock(d.advice.createdAt)}",
                    style = TextStyle(color = c(MUTED), fontSize = 10.sp),
                    maxLines = 1,
                )
            } else {
                Text(
                    if (d.hasKey) "Нажмите «Проверить заново», чтобы получить совет" else "Совет появится после ключа в настройках приложения",
                    style = TextStyle(color = c(MUTED), fontSize = 12.sp),
                    maxLines = lines,
                )
            }
        }
    }
    if (showActions && advice != null) {
        advice.actions.take(2).forEach { action ->
            Spacer(GlanceModifier.height(4.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(action.iconRes(), MINT, 14.dp)
                Spacer(GlanceModifier.width(6.dp))
                Text(action.text, style = TextStyle(color = c(TEXT), fontSize = 11.sp), maxLines = 2)
            }
        }
    }
}

/** Столбики прогноза на ближайшие часы: цвет — уровень, сверху число, снизу время. */
@Composable
private fun ForecastChart(hours: List<Pair<Long, Int?>>, tall: Boolean) {
    val max = (hours.mapNotNull { it.second }.maxOrNull() ?: 1).coerceAtLeast(50)
    val barMax = if (tall) 44 else 28
    Row(modifier = GlanceModifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.Bottom) {
        hours.forEach { (time, v) ->
            Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (tall) Text(v?.toString() ?: "—", style = TextStyle(color = c(TEXT), fontSize = 10.sp), maxLines = 1)
                Box(modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 2.dp)) {
                    val h = if (v == null) 2 else (barMax * v / max).coerceAtLeast(3)
                    Box(
                        modifier = GlanceModifier.fillMaxWidth().height(h.dp).cornerRadius(2.dp)
                            .background(if (v == null) MUTED else Color(AqiCategory.of(v).color)),
                    ) {}
                }
                if (tall) Text(clock(time), style = TextStyle(color = c(MUTED), fontSize = 10.sp), maxLines = 1)
            }
        }
    }
}

class SmallWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) = provideContent { WidgetBody() }
}

class LargeWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) = provideContent { WidgetBody() }
}

abstract class BaseReceiver : GlanceAppWidgetReceiver() {
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Scheduler.apply(context, context.repo.settings.value, hasWidgets = true)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        Scheduler.apply(context, context.repo.settings.value)
    }
}

class SmallWidgetReceiver : BaseReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmallWidget()
}

class LargeWidgetReceiver : BaseReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LargeWidget()
}
