package kz.aeromind.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kz.aeromind.data.Settings

@Composable
fun SettingsScreen(
    settings: Settings,
    keyMasked: String?,
    placeLabel: String?,
    notificationsBlocked: Boolean,
    onSaveKey: (String) -> Unit,
    onDeleteKey: () -> Unit,
    onAlerts: (Boolean) -> Unit,
    onBackgroundLocation: (Boolean) -> Unit,
    onWidgetAdvice: (Boolean) -> Unit,
    onUseLocation: () -> Unit,
    onPickDistrict: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Настройки", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextMain)

        Appear(0) {
            Panel {
                Toggle(
                    "Предупреждать о плохом воздухе",
                    "Уведомление, когда воздух становится вредным (индекс US AQI выше 100). Проверяем примерно раз в полчаса.",
                    settings.alertsEnabled,
                    onAlerts,
                )
                if (notificationsBlocked) {
                    Spacer(Modifier.height(8.dp))
                    Caption("Телефон запретил уведомления. Разрешите их в настройках телефона для AeroMind.", color = Warning)
                }
                Spacer(Modifier.height(18.dp))
                Toggle(
                    "Следить за районом, когда приложение закрыто",
                    "Нужно разрешение «всегда». Без него предупреждаем по последнему известному району.",
                    settings.backgroundLocation,
                    onBackgroundLocation,
                )
                Spacer(Modifier.height(18.dp))
                Toggle(
                    "Совет на виджете",
                    "Тратит баланс вашего ключа: не чаще раза в час и только если на экране есть большой виджет.",
                    settings.widgetAdvice,
                    onWidgetAdvice,
                )
            }
        }

        Appear(1) {
            Panel {
                Heading("Ваше место")
                Caption(placeLabel?.let { "Сейчас: $it" + if (settings.manualDistrict != null) " (выбран вручную)" else "" } ?: "Не задано")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onUseLocation) { Text("Найти меня") }
                    FilledTonalButton(onClick = onPickDistrict) { Text("Выбрать район") }
                }
            }
        }

        Appear(2) {
            Panel(Modifier.animateContentSize()) {
                Heading("Ключ ИИ-агента")
                Spacer(Modifier.height(4.dp))
                Caption("Нужен, чтобы получать советы. Хранится только на телефоне в зашифрованном виде. Каждый вопрос тратит баланс ключа.")
                Spacer(Modifier.height(10.dp))
                var editing by remember { mutableStateOf(keyMasked == null) }
                var value by remember { mutableStateOf("") }
                if (!editing && keyMasked != null) {
                    Text("Сохранён: $keyMasked", fontSize = 15.sp, color = TextMain)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { editing = true }) { Text("Заменить") }
                        FilledTonalButton(onClick = { onDeleteKey(); editing = true }) { Text("Удалить") }
                    }
                } else {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { value = it.trim() },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ключ (sk-…)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onSaveKey(value); value = ""; editing = false }, enabled = value.length >= 10) { Text("Сохранить") }
                        if (keyMasked != null) FilledTonalButton(onClick = { editing = false; value = "" }) { Text("Отмена") }
                    }
                }
            }
        }

        Appear(3) {
            Panel {
                Heading("О данных")
                Spacer(Modifier.height(4.dp))
                Caption("Расчёт по городу: модель CAMS через Open-Meteo. Датчики: AirGradient и Sensor.Community, открытые лицензии. Карта: OpenFreeMap, OpenStreetMap. Уровни и меры — по AirNow (US EPA). Советы пишет ИИ и проверяет приложение; это не медицинская консультация.")
            }
        }
    }
}

@Composable
private fun Toggle(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, color = TextMain)
            Spacer(Modifier.height(2.dp))
            Caption(description)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}
