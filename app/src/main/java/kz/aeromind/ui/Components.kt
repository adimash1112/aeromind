package kz.aeromind.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kz.aeromind.R
import kz.aeromind.domain.AdviceAction
import kz.aeromind.domain.AqiCategory

/** Лёгкое нажатие: элемент чуть проседает под пальцем. */
@Composable
fun Modifier.pressable(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.97f else 1f,
        spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "press",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = LocalIndication.current, onClick = onClick)
}

/** Блоки экрана мягко всплывают по очереди. */
@Composable
fun Appear(order: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // В превью Android Studio анимации не идут, поэтому сразу показываем результат.
    val preview = LocalInspectionMode.current
    val progress = remember { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(Unit) {
        delay(order * 55L)
        progress.animateTo(1f, spring(dampingRatio = 0.82f, stiffness = 220f))
    }
    Box(
        modifier.graphicsLayer {
            alpha = progress.value.coerceIn(0f, 1f)
            translationY = (1f - progress.value) * 28.dp.toPx()
        },
    ) { content() }
}

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    color: Color = Surface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val base = modifier.fillMaxWidth()
    val clickable = if (onClick != null) base.pressable(onClick) else base
    Column(clickable.clip(shape).background(color).padding(18.dp), content = content)
}

/** Заголовок простыми словами. */
@Composable
fun Heading(text: String, modifier: Modifier = Modifier, color: Color = TextMain) = Text(
    text,
    modifier = modifier.semantics { heading() },
    color = color,
    fontSize = 18.sp,
    lineHeight = 23.sp,
    fontWeight = FontWeight.Bold,
)

/** Пояснения и научные названия — обычным шрифтом. */
@Composable
fun Caption(text: String, modifier: Modifier = Modifier, color: Color = TextMuted, center: Boolean = false) = Text(
    text,
    modifier = modifier,
    color = color,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    textAlign = if (center) TextAlign.Center else null,
)

@Composable
fun Ic(@DrawableRes res: Int, description: String?, tint: Color = TextMain, size: Dp = 24.dp, modifier: Modifier = Modifier) =
    Icon(painterResource(res), description, modifier.size(size), tint)

/** Уровень всегда назван словом, цвет только дублирует его. */
@Composable
fun LevelChip(category: AqiCategory, text: String = category.amount, textColor: Color = TextMain) {
    Row(
        Modifier.clip(CircleShape).background(Color(category.color).copy(alpha = 0.18f)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(Color(category.color)))
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = textColor)
    }
}

fun AdviceAction.icon() = when (this) {
    AdviceAction.AS_USUAL -> R.drawable.ic_walk
    AdviceAction.WATCH, AdviceAction.SENSITIVE_REDUCE -> R.drawable.ic_heart
    AdviceAction.REDUCE, AdviceAction.AVOID -> R.drawable.ic_run
    AdviceAction.INDOORS -> R.drawable.ic_indoor
    AdviceAction.WINDOWS -> R.drawable.ic_window
    AdviceAction.RESPIRATOR -> R.drawable.ic_mask
    AdviceAction.LATER -> R.drawable.ic_clock
}

@Composable
fun ActionList(actions: List<AdviceAction>, tint: Color = Mint, textColor: Color = TextMain) {
    actions.forEach { action ->
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.Top) {
            Ic(action.icon(), null, tint, 22.dp)
            Spacer(Modifier.width(12.dp))
            Text(action.text, fontSize = 15.sp, lineHeight = 21.sp, color = textColor)
        }
    }
}
