package com.example.healthdiary.controller.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.healthdiary.entity.MOOD_LEVELS
import com.example.healthdiary.entity.SLEEP_MAX_HOURS

val MOOD_NAMES = listOf("Не отмечено", "Плохо", "Так себе", "Нормально", "Хорошо", "Отлично")

@Composable
fun MoodPicker(mood: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        (1..MOOD_LEVELS).forEach { level ->
            Box(
                Modifier.size(52.dp)
                    .clip(CircleShape)
                    .selectable(
                        mood == level,
                        role = Role.RadioButton,
                        onClick = { onSelect(level) },
                    )
                    .semantics {
                        contentDescription =
                            "Самочувствие $level из $MOOD_LEVELS, ${MOOD_NAMES[level]}"
                    },
                contentAlignment = Alignment.Center,
            ) {
                MoodFace(level, mood == level)
            }
        }
    }
}

@Composable
fun SleepSlider(hours: Float, onChange: (Float) -> Unit) {
    Slider(
        value = hours,
        onValueChange = onChange,
        valueRange = 0f..SLEEP_MAX_HOURS.toFloat(),
        steps = SLEEP_MAX_HOURS * 2 - 1,
        modifier = Modifier.semantics { contentDescription = "Сон, часов" },
    )
}

@Composable
fun NumberField(label: String, value: String, maxDigits: Int, onChange: (String) -> Unit) {
    OutlinedTextField(
        value,
        { onChange(it.filter(Char::isDigit).take(maxDigits)) },
        Modifier.fillMaxWidth(),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
}
