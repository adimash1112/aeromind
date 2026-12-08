package kz.aeromind.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kz.aeromind.domain.AqiCategory
import kz.aeromind.domain.ModelHour
import kz.aeromind.domain.clock
import kz.aeromind.domain.scalePosition
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Дуга качества воздуха: крупное число и приговор простыми словами. */
@Composable
fun AirDial(aqi: Int?) {
    val category = aqi?.let(AqiCategory::of)
    val preview = LocalInspectionMode.current
    val position = remember { Animatable(if (preview) aqi?.let(::scalePosition) ?: 0f else 0f) }
    val number = remember { Animatable(if (preview) (aqi ?: 0).toFloat() else 0f) }
    LaunchedEffect(aqi) { position.animateTo(aqi?.let(::scalePosition) ?: 0f, spring(dampingRatio = 0.72f, stiffness = 45f)) }
    LaunchedEffect(aqi) { number.animateTo((aqi ?: 0).toFloat(), tween(900)) }
    val spoken = if (category == null) "Оценки по городу нет" else "${category.title}. Индекс US AQI $aqi"
    Box(
        Modifier.fillMaxWidth().widthIn(max = 420.dp).aspectRatio(1.55f)
            .clearAndSetSemantics { contentDescription = spoken },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1.55f)) {
            val stroke = 18.dp.toPx()
            val radius = minOf(size.width / 2 - stroke, size.height - stroke * 2.2f)
            val center = Offset(size.width / 2, radius + stroke)
            val box = Size(radius * 2, radius * 2)
            val topLeft = Offset(center.x - radius, center.y - radius)
            // Градиент по кругу: верхняя половина — с 0.5 до 1.0.
            val brush = Brush.sweepGradient(
                0f to Color(AqiCategory.HAZARDOUS.color),
                0.25f to Color(AqiCategory.HAZARDOUS.color),
                0.251f to Color(AqiCategory.GOOD.color),
                0.54f to Color(AqiCategory.GOOD.color),
                0.625f to Color(AqiCategory.MODERATE.color),
                0.708f to Color(AqiCategory.SENSITIVE.color),
                0.792f to Color(AqiCategory.UNHEALTHY.color),
                0.875f to Color(AqiCategory.VERY_UNHEALTHY.color),
                0.96f to Color(AqiCategory.HAZARDOUS.color),
                1f to Color(AqiCategory.HAZARDOUS.color),
                center = center,
            )
            drawArc(brush, 180f, 180f, false, topLeft, box, style = Stroke(stroke, cap = StrokeCap.Round))
            if (category != null) {
                val angle = PI * (1 + position.value.coerceIn(0f, 1f))
                val dot = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
                drawCircle(Color.White, stroke * 0.78f, dot)
                drawCircle(Color(category.color), stroke * 0.46f, dot)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (aqi == null) "—" else number.value.roundToInt().toString(),
                fontSize = 68.sp,
                lineHeight = 72.sp,
                fontWeight = FontWeight.Bold,
                color = TextMain,
            )
            Text(
                category?.title ?: "Нет оценки по городу",
                modifier = Modifier.clip(CircleShape)
                    .background(category?.let { Color(it.color) } ?: SurfaceHigh)
                    .padding(horizontal = 18.dp, vertical = 7.dp),
                color = if (category == null) TextMain else Graphite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Caption("Индекс воздуха · US AQI")
        }
    }
}

/** Прогноз плавной линией, точки окрашены по уровню. */
@Composable
fun ForecastChart(hours: List<ModelHour>) {
    val preview = LocalInspectionMode.current
    val reveal = remember { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(hours) { reveal.snapTo(0f); reveal.animateTo(1f, tween(1100)) }
    val values = hours.map { it.usAqi }
    val known = values.filterNotNull()
    if (known.isEmpty()) {
        Caption("Прогноз сейчас недоступен")
        return
    }
    val low = (known.min() - 20).coerceAtLeast(0)
    val high = known.max() + 20
    val spoken = hours.joinToString { "${clock(it.time)}: ${it.usAqi?.let { v -> AqiCategory.of(v).title } ?: "нет данных"}" }
    Canvas(Modifier.fillMaxWidth().height(96.dp).clearAndSetSemantics { contentDescription = "Прогноз. $spoken" }) {
        val slot = size.width / hours.size
        val pad = 8.dp.toPx()
        val points = values.mapIndexedNotNull { i, v ->
            v?.let {
                val y = pad + (size.height - pad * 2) * (1 - (it - low).toFloat() / (high - low))
                Offset(slot * i + slot / 2, y) to Color(AqiCategory.of(it).color)
            }
        }
        val line = Path().apply {
            points.forEachIndexed { i, (p, _) ->
                if (i == 0) {
                    moveTo(p.x, p.y)
                } else {
                    val prev = points[i - 1].first
                    val mid = (prev.x + p.x) / 2
                    cubicTo(mid, prev.y, mid, p.y, p.x, p.y)
                }
            }
        }
        val area = Path().apply {
            addPath(line)
            lineTo(points.last().first.x, size.height)
            lineTo(points.first().first.x, size.height)
            close()
        }
        val colors = if (points.size > 1) points.map { it.second } else listOf(points[0].second, points[0].second)
        clipRect(right = size.width * reveal.value) {
            drawPath(area, Brush.verticalGradient(listOf(colors.first().copy(alpha = 0.30f), Color.Transparent)))
            drawPath(line, Brush.horizontalGradient(colors), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            points.forEach { (p, color) -> drawCircle(color, 5.dp.toPx(), p) }
        }
    }
    Row(Modifier.fillMaxWidth()) {
        hours.forEach { h ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(h.usAqi?.toString() ?: "—", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextMain)
                Caption(clock(h.time))
            }
        }
    }
}
