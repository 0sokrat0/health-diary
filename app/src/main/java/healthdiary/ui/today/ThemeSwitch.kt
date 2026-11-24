package healthdiary.ui.today

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import healthdiary.data.model.ThemeMode

private val OPTIONS =
    listOf(
        Triple(ThemeMode.SYSTEM, Icons.Filled.BrightnessAuto, "Как в системе"),
        Triple(ThemeMode.LIGHT, Icons.Filled.LightMode, "Светлая тема"),
        Triple(ThemeMode.DARK, Icons.Filled.DarkMode, "Тёмная тема"),
    )

@Composable
internal fun ThemeSwitch(mode: ThemeMode, onChange: (ThemeMode) -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        SingleChoiceSegmentedButtonRow {
            OPTIONS.forEachIndexed { index, (option, icon, label) ->
                SegmentedButton(
                    selected = mode == option,
                    onClick = { onChange(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, OPTIONS.size),
                    icon = {},
                ) {
                    Icon(icon, contentDescription = label, Modifier.size(20.dp))
                }
            }
        }
    }
}
