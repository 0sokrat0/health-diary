package healthdiary.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import healthdiary.data.model.ThemeMode
import healthdiary.ui.common.LocalDarkTheme

private val OPTIONS =
    listOf(
        Triple(ThemeMode.SYSTEM, Icons.Filled.BrightnessAuto, "Как в системе"),
        Triple(ThemeMode.LIGHT, Icons.Filled.LightMode, "Светлая тема"),
        Triple(ThemeMode.DARK, Icons.Filled.DarkMode, "Тёмная тема"),
    )

/** Стеклянная таблетка с тремя значками: система, светлая, тёмная. */
@Composable
internal fun ThemeSwitch(mode: ThemeMode, onChange: (ThemeMode) -> Unit) {
    val dark = LocalDarkTheme.current
    val fill = if (dark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.6f)
    val edge = if (dark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.9f)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Row(
            Modifier.clip(CircleShape)
                .background(fill)
                .border(BorderStroke(1.dp, edge), CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            OPTIONS.forEach { (option, icon, label) ->
                ThemeOption(icon, label, selected = mode == option) { onChange(option) }
            }
        }
    }
}

@Composable
private fun ThemeOption(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(40.dp)
            .clip(CircleShape)
            .background(if (selected) colors.primary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            Modifier.size(20.dp),
            tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        )
    }
}
