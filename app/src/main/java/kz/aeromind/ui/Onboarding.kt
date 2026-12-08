package kz.aeromind.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kz.aeromind.R

@Composable
fun OnboardingScreen(onStart: () -> Unit) {
    val preview = LocalInspectionMode.current
    val intro = remember { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(Unit) { intro.animateTo(1f, spring(dampingRatio = 0.9f, stiffness = 40f)) }
    val drift by rememberInfiniteTransition(label = "wind").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) { almaty(intro.value, drift) }
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(0.7f))
            Column(
                Modifier.graphicsLayer { alpha = intro.value; translationY = (1 - intro.value) * 40.dp.toPx() },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Canvas(Modifier.size(110.dp, 86.dp)) { logo() }
                Spacer(Modifier.height(10.dp))
                Text("AeroMind", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = TextMain)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Умный помощник\nдля чистого воздуха",
                    fontSize = 19.sp,
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center,
                    color = TextMain,
                )
            }
            Spacer(Modifier.weight(2.3f))
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(60.dp)
                    .graphicsLayer { alpha = intro.value; translationY = (1 - intro.value) * 80.dp.toPx() },
            ) {
                Text("Начать", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(10.dp))
                Ic(R.drawable.ic_arrow, null, OnMint, 22.dp)
            }
            Spacer(Modifier.height(10.dp))
            Caption("Спросим разрешение на местоположение и уведомления", color = TextMain, center = true)
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** Знак приложения: два листа и струя ветра. */
private fun DrawScope.logo() {
    val w = size.width
    val h = size.height
    fun leaf(x: Float, y: Float, length: Float, thickness: Float, angle: Float, color: Color) {
        rotate(angle, Offset(x, y)) {
            val p = Path().apply {
                moveTo(x, y)
                quadraticTo(x + length * 0.45f, y - thickness, x + length, y)
                quadraticTo(x + length * 0.55f, y + thickness * 0.7f, x, y)
                close()
            }
            drawPath(p, color)
        }
    }
    leaf(w * 0.08f, h * 0.52f, w * 0.82f, h * 0.38f, -26f, Color(0xFF59C596))
    leaf(w * 0.04f, h * 0.76f, w * 0.64f, h * 0.24f, -13f, Mint)
    val wind = Path().apply {
        moveTo(w * 0.22f, h * 0.88f)
        cubicTo(w * 0.55f, h * 0.84f, w * 0.80f, h * 0.90f, w * 0.80f, h * 0.74f)
        cubicTo(w * 0.80f, h * 0.60f, w * 0.62f, h * 0.62f, w * 0.64f, h * 0.73f)
    }
    drawPath(wind, Color(0xFF59C596), style = Stroke(width = h * 0.075f, cap = StrokeCap.Round))
}

/** Собственная иллюстрация: Заилийский Алатау, телебашня на Кок-Тобе и город. */
private fun DrawScope.almaty(intro: Float, drift: Float) {
    val w = size.width
    val h = size.height
    drawRect(
        Brush.verticalGradient(
            0f to Color(0xFF071D18), 0.35f to Color(0xFF14463A), 0.55f to Color(0xFF5E9C8B), 0.70f to Color(0xFF9CC5B4),
        ),
    )
    // Ветер
    for (i in 0..2) {
        val y = h * (0.40f + i * 0.055f)
        val x = w * (-0.2f + 0.35f * i) + drift * w * (0.25f + i * 0.08f)
        drawLine(Color.White.copy(alpha = 0.10f), Offset(x, y), Offset(x + w * 0.35f, y), strokeWidth = 5f, cap = StrokeCap.Round)
    }
    fun ridge(points: List<Pair<Float, Float>>, color: Color) {
        val p = Path().apply {
            moveTo(0f, h)
            points.forEach { lineTo(w * it.first, h * it.second) }
            lineTo(w, h)
            close()
        }
        drawPath(p, color)
    }
    fun snow(px: Float, py: Float, spread: Float, depth: Float) {
        val p = Path().apply {
            moveTo(w * px, h * py)
            lineTo(w * (px + spread), h * (py + depth))
            lineTo(w * (px + spread * 0.45f), h * (py + depth * 0.62f))
            lineTo(w * (px + spread * 0.12f), h * (py + depth * 1.05f))
            lineTo(w * (px - spread * 0.35f), h * (py + depth * 0.58f))
            lineTo(w * (px - spread), h * (py + depth))
            close()
        }
        drawPath(p, Color(0xFFEAF4F1))
    }
    translate(top = (1 - intro) * h * 0.05f) {
        ridge(
            listOf(0f to .60f, .12f to .52f, .20f to .555f, .34f to .465f, .45f to .54f, .57f to .50f, .70f to .445f, .82f to .53f, .92f to .50f, 1f to .545f),
            Color(0xFF5B8A8A),
        )
        snow(.34f, .465f, .10f, .052f)
        snow(.70f, .445f, .11f, .058f)
        snow(.12f, .52f, .07f, .030f)
        snow(.92f, .50f, .06f, .028f)
    }
    translate(top = (1 - intro) * h * 0.09f) {
        ridge(listOf(0f to .61f, .16f to .575f, .33f to .625f, .52f to .58f, .66f to .615f, .80f to .575f, 1f to .62f), Color(0xFF2E5F55))
    }
    translate(top = (1 - intro) * h * 0.13f) {
        // Холм Кок-Тобе и телебашня
        ridge(listOf(0f to .70f, .55f to .69f, .74f to .625f, .86f to .645f, 1f to .68f), Color(0xFF1C463A))
        val tx = w * 0.78f
        val base = h * 0.632f
        val top = h * 0.475f
        val steel = Color(0xFFDCE9E5)
        drawLine(steel, Offset(tx - w * 0.018f, base), Offset(tx - w * 0.004f, h * 0.545f), strokeWidth = 4f)
        drawLine(steel, Offset(tx + w * 0.018f, base), Offset(tx + w * 0.004f, h * 0.545f), strokeWidth = 4f)
        drawLine(steel, Offset(tx, base), Offset(tx, top), strokeWidth = 5f)
        drawOval(steel, Offset(tx - w * 0.022f, h * 0.543f), Size(w * 0.044f, h * 0.009f))
        drawCircle(Color(0xFFEF6A5F), 5f + drift * 2f, Offset(tx, top))
        // Город
        val heights = listOf(.030f, .052f, .040f, .070f, .036f, .058f, .045f, .082f, .038f, .050f, .064f, .033f, .048f, .056f)
        val slot = w / heights.size
        heights.forEachIndexed { i, tall ->
            val topY = h * (0.700f - tall)
            drawRect(if (i % 2 == 0) Color(0xFF234F44) else Color(0xFF2B5A4E), Offset(i * slot + 3f, topY), Size(slot - 6f, h * tall + 4f))
            var y = topY + 14f
            var row = 0
            while (y < h * 0.692f) {
                if ((i + row) % 3 != 0) drawRect(Color(0xFFE9D9A0).copy(alpha = 0.55f), Offset(i * slot + slot * 0.3f, y), Size(7f, 9f))
                y += 24f
                row++
            }
        }
        ridge(listOf(0f to .695f, .18f to .70f, .40f to .692f, .62f to .702f, .83f to .694f, 1f to .70f), Color(0xFF12342A))
    }
    // Листва на переднем плане и затемнение под кнопкой
    translate(top = (1 - intro) * h * 0.18f) {
        val greens = listOf(Color(0xFF1B5A3C), Color(0xFF24704A), Color(0xFF123F2C))
        for (i in 0 until 26) {
            val side = i % 2 == 0
            val x = if (side) w * ((i % 7) * 0.052f) else w * (1f - (i % 7) * 0.052f)
            val y = h * (0.715f + (i % 5) * 0.022f)
            val sway = (drift - 0.5f) * 6f
            rotate((if (side) -35f else 35f) + (i % 4) * 14f + sway, Offset(x, y)) {
                drawOval(greens[i % 3], Offset(x - w * 0.07f, y - h * 0.014f), Size(w * 0.14f, h * 0.028f))
            }
        }
    }
    drawRect(Brush.verticalGradient(0.66f to Color.Transparent, 0.82f to Graphite.copy(alpha = 0.96f), 1f to Graphite))
}
