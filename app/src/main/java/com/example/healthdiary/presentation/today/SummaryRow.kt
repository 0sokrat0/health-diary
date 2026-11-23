package com.example.healthdiary.presentation.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.presentation.common.LocalMetricColors

private const val CHIP_TINT_ALPHA = 0.14f

@Composable
internal fun SummaryRow(day: Day, onOpen: (TodayItem) -> Unit) {
    val colors = LocalMetricColors.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SummaryChip(
            Icons.Filled.WaterDrop,
            "${day.waterMl} мл",
            "вода",
            colors.water,
        ) {
            onOpen(TodayItem.Water)
        }
        SummaryChip(
            Icons.Filled.Bedtime,
            "%.1f ч".format(day.sleepHours),
            "сон",
            colors.sleep,
        ) {
            onOpen(TodayItem.Sleep)
        }
        SummaryChip(
            Icons.AutoMirrored.Filled.DirectionsWalk,
            "${day.steps}",
            "шаги",
            colors.steps,
        ) {
            onOpen(TodayItem.Activity)
        }
    }
}

@Composable
private fun RowScope.SummaryChip(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick,
        Modifier.weight(1f),
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = CHIP_TINT_ALPHA),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(icon, contentDescription = null, Modifier.size(20.dp), tint = color)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
