package kz.aeromind.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import kz.aeromind.MainActivity
import kz.aeromind.data.Cache
import kz.aeromind.domain.AqiCategory
import kz.aeromind.domain.clock
import kz.aeromind.domain.micrograms
import kz.aeromind.repo
import kz.aeromind.work.Scheduler

private val BG = Color(0xFF1A231F)
private val TEXT = Color(0xFFE8F0EB)
private val MUTED = Color(0xFF9AA8A0)

private fun c(color: Color) = ColorProvider(day = color, night = color)

object Widgets {
    private fun ids(context: Context, cls: Class<*>) =
        AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, cls))

    fun hasLarge(context: Context) = ids(context, LargeWidgetReceiver::class.java).isNotEmpty()
    fun any(context: Context) = hasLarge(context) || ids(context, SmallWidgetReceiver::class.java).isNotEmpty()

    suspend fun updateAll(context: Context) {
        runCatching { SmallWidget().updateAll(context) }
        runCatching { LargeWidget().updateAll(context) }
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
    val forecast = snapshot?.forecastAhead(now).orEmpty()
}

@Composable
private fun WidgetBody(large: Boolean) {
    val context = androidx.glance.LocalContext.current
    val now = System.currentTimeMillis()
    val d = WidgetData(context.repo.cache.value, context, now)
    val size = LocalSize.current
    val compact = size.height < 150.dp
    val accent = if (d.fresh && d.category != null) Color(d.category.color) else MUTED
    Column(
        modifier = GlanceModifier.fillMaxSize().background(BG).cornerRadius(20.dp).padding(12.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Text(
            d.snapshot?.place?.label ?: "AeroMind",
            style = TextStyle(color = c(MUTED), fontSize = 12.sp),
            maxLines = 1,
        )
        if (d.snapshot == null) {
            Text("Откройте приложение", style = TextStyle(color = c(TEXT), fontSize = 14.sp))
            return@Column
        }
        if (!d.fresh) {
            Text("Нет свежих данных", style = TextStyle(color = c(TEXT), fontSize = 15.sp, fontWeight = FontWeight.Medium))
            Text("Последняя запись ${clock(d.snapshot.fetchedAt)}", style = TextStyle(color = c(MUTED), fontSize = 12.sp))
            return@Column
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                d.aqi?.toString() ?: "—",
                style = TextStyle(color = c(accent), fontSize = if (compact) 30.sp else 38.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(GlanceModifier.width(6.dp))
            Text("US AQI · расчёт", style = TextStyle(color = c(MUTED), fontSize = 11.sp))
        }
        Text(d.category?.title ?: "Нет модельной оценки", style = TextStyle(color = c(TEXT), fontSize = 13.sp), maxLines = 2)
        if (large && !compact) {
            Spacer(GlanceModifier.height(8.dp))
            Text(
                d.station?.let { "Мелкая пыль рядом: ${micrograms(it.pm25)}" } ?: "Станций рядом нет",
                style = TextStyle(color = c(TEXT), fontSize = 13.sp, fontWeight = FontWeight.Medium),
                maxLines = 1,
            )
            if (d.forecast.isNotEmpty() && size.height >= 220.dp) {
                Spacer(GlanceModifier.height(6.dp))
                MiniChart(d.forecast.map { it.usAqi })
            }
            d.advice?.let {
                Spacer(GlanceModifier.height(6.dp))
                Text(it.advice.summary, style = TextStyle(color = c(TEXT), fontSize = 12.sp), maxLines = 2)
                Text("Совет ИИ-агента · ${clock(it.createdAt)}", style = TextStyle(color = c(MUTED), fontSize = 10.sp))
            }
        }
        Spacer(GlanceModifier.defaultWeight())
        Text("Обновлено ${clock(d.snapshot.fetchedAt)}", style = TextStyle(color = c(MUTED), fontSize = 10.sp))
    }
}

@Composable
private fun MiniChart(values: List<Int?>) {
    val max = (values.filterNotNull().maxOrNull() ?: 1).coerceAtLeast(50)
    Row(modifier = GlanceModifier.fillMaxWidth().height(36.dp), verticalAlignment = Alignment.Bottom) {
        values.forEach { v ->
            val h = if (v == null) 2 else (32 * v / max).coerceAtLeast(3)
            Box(
                modifier = GlanceModifier.defaultWeight().height(h.dp).padding(horizontal = 2.dp),
            ) {
                Box(
                    modifier = GlanceModifier.fillMaxSize().cornerRadius(2.dp)
                        .background(if (v == null) MUTED else Color(AqiCategory.of(v).color)),
                ) {}
            }
        }
    }
}

class SmallWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) = provideContent { WidgetBody(large = false) }
}

class LargeWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) = provideContent { WidgetBody(large = true) }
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
