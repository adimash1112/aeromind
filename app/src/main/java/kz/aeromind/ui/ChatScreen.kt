package kz.aeromind.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kz.aeromind.R

private val SUGGESTIONS = listOf(
    "Что мне сейчас делать?",
    "Можно ли гулять с ребёнком?",
    "Нужна ли маска?",
    "Почему воздух грязный?",
)

@Composable
fun ChatScreen(
    messages: List<ChatMessage>,
    busy: Boolean,
    hasKey: Boolean,
    onSend: (String) -> Unit,
    onNew: () -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var input by rememberSaveable { mutableStateOf("") }
    val list = rememberLazyListState()
    LaunchedEffect(messages.size, busy) {
        val last = messages.size + (if (busy) 1 else 0) - 1
        if (last >= 0) list.animateScrollToItem(last)
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Ic(R.drawable.ic_back, "Назад") }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Ic(R.drawable.ic_sparkle, null, Mint, 22.dp)
                Spacer(Modifier.width(8.dp))
                Heading("ИИ-агент")
            }
            IconButton(onClick = onNew, enabled = messages.isNotEmpty() || busy) {
                Ic(R.drawable.ic_new_chat, "Новая беседа", if (messages.isNotEmpty() || busy) TextMain else TextMuted)
            }
        }
        if (!hasKey) {
            Panel(Modifier.padding(16.dp)) {
                Heading("Нужен ключ ИИ-агента")
                Spacer(Modifier.height(4.dp))
                Caption("Ключ хранится только на этом телефоне в зашифрованном виде.")
                Spacer(Modifier.height(12.dp))
                Button(onClick = onOpenSettings) { Text("Открыть настройки") }
            }
            return@Column
        }
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 16.dp),
            state = list,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (messages.isEmpty() && !busy) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Appear(0) { Caption("Спросите простыми словами. Отвечаю по свежим данным о воздухе, но я не врач и могу ошибаться.") }
                        SUGGESTIONS.forEachIndexed { i, s ->
                            Appear(i + 1) {
                                Text(
                                    s,
                                    fontSize = 15.sp,
                                    color = TextMain,
                                    modifier = Modifier.pressable { onSend(s) }.clip(CircleShape).background(SurfaceHigh)
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                )
                            }
                        }
                    }
                }
            }
            itemsIndexed(messages) { i, message ->
                // Анимируется только новое сообщение, при прокрутке старые не прыгают.
                if (i == messages.lastIndex) Appear(0) { Bubble(message) } else Bubble(message)
            }
            if (busy) item { Appear(0) { Typing() } }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = input,
                onValueChange = { input = it.take(500) },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Задать вопрос…") },
                maxLines = 4,
                shape = RoundedCornerShape(28.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceHigh,
                    unfocusedContainerColor = SurfaceHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = { onSend(input); input = "" },
                enabled = !busy && input.isNotBlank(),
                modifier = Modifier.size(52.dp),
            ) { Ic(R.drawable.ic_send, "Отправить", if (!busy && input.isNotBlank()) OnMint else TextMuted) }
        }
    }
}

@Composable
private fun Bubble(m: ChatMessage) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (m.fromUser) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(
            Modifier.widthIn(max = 330.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(if (m.fromUser) Accent else Surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (!m.fromUser) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Ic(R.drawable.ic_sparkle, null, Mint, 18.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("ИИ-агент", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Mint)
                }
                Spacer(Modifier.height(6.dp))
            }
            Text(m.text, fontSize = 16.sp, lineHeight = 22.sp, color = if (m.error) Warning else TextMain)
            ActionList(m.actions)
        }
    }
}

/** Три точки волной, пока агент отвечает. */
@Composable
private fun Typing() {
    val wave = rememberInfiniteTransition(label = "typing")
    Row(
        Modifier.clip(RoundedCornerShape(22.dp)).background(Surface).padding(horizontal = 18.dp, vertical = 16.dp)
            .semantics { contentDescription = "ИИ-агент отвечает" },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(3) { i ->
            val lift by wave.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse, StartOffset(i * 140)),
                label = "dot$i",
            )
            Box(Modifier.size(8.dp).graphicsLayer { translationY = -lift * 5.dp.toPx(); alpha = 0.4f + lift * 0.6f }.clip(CircleShape).background(Mint))
        }
    }
}
