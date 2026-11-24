package healthdiary.ui.common

import androidx.annotation.RawRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.RenderMode
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import healthdiary.R

private val GlassFillDark = Color.White.copy(alpha = 0.08f)
private val GlassFillLight = Color.White.copy(alpha = 0.6f)
private val GlassEdgeDark = Color.White.copy(alpha = 0.22f)
private val GlassEdgeLight = Color.White.copy(alpha = 0.9f)

/** Полупрозрачная карточка с светлой кромкой, как стекло на градиентном фоне. */
@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val dark = LocalDarkTheme.current
    Card(
        modifier,
        colors =
            CardDefaults.cardColors(containerColor = if (dark) GlassFillDark else GlassFillLight),
        border = BorderStroke(1.dp, if (dark) GlassEdgeDark else GlassEdgeLight),
        content = content,
    )
}

@Composable
fun Section(
    title: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlassCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = accent)
            content()
        }
    }
}

@Composable
fun CollapsibleSection(
    title: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    GlassCard(modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 32.dp).clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    title,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                )
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Свернуть" else "Развернуть",
                    tint = accent,
                )
            }
            if (expanded) content()
        }
    }
}

@Composable
fun LottieIcon(
    @RawRes res: Int,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    iterations: Int = LottieConstants.IterateForever,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(res))
    LottieAnimation(
        composition,
        modifier,
        isPlaying = playing,
        iterations = iterations,
        renderMode = RenderMode.HARDWARE,
    )
}

private val MOOD_RES = listOf(R.raw.mood_1, R.raw.mood_2, R.raw.mood_3, R.raw.mood_4, R.raw.mood_5)

@Composable
fun MoodFace(level: Int, selected: Boolean, modifier: Modifier = Modifier) {
    val alpha by animateFloatAsState(if (selected) 1f else 0.7f, label = "face")
    LottieIcon(MOOD_RES[level - 1], modifier.size(44.dp).alpha(alpha), playing = selected)
}

@Composable
fun IconTextButton(icon: ImageVector, text: String, onClick: () -> Unit) {
    FilledTonalButton(onClick) {
        Icon(icon, contentDescription = null, Modifier.size(18.dp))
        Text(text, Modifier.padding(start = 6.dp))
    }
}
