package healthdiary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import healthdiary.R
import healthdiary.ui.common.LottieIcon
import healthdiary.ui.common.Mascot
import healthdiary.ui.common.MascotMood
import healthdiary.ui.common.MoodFace
import kotlinx.coroutines.launch

private class OnboardingPage(
    val title: String,
    val text: String,
    val visual: @Composable () -> Unit,
)

private val ONBOARDING =
    listOf(
        OnboardingPage(
            "Привет, я Люми",
            "Буду рядом весь день: напомню про воду, отмечу сон и скажу, как идут дела. " +
                "Одно касание добавляет стакан, кольцо показывает, сколько осталось до нормы.",
        ) {
            Mascot(mood = MascotMood.CHEER, size = 200.dp)
        },
        OnboardingPage(
            "Высыпайтесь",
            "Отмечайте сон ползунком, приложение оценит его и подскажет, когда лечь пораньше.",
        ) {
            LottieIcon(R.raw.emoji_sleep, Modifier.size(200.dp))
        },
        OnboardingPage(
            "Следите за самочувствием",
            "Оценка от 1 до 5 за пару секунд, а на вкладке «Статистика» видно, " +
                "как день связан со сном и водой.",
        ) {
            MoodFace(5, selected = true, Modifier.size(200.dp))
        },
    )

@Composable
fun Onboarding(onStart: () -> Unit) {
    val pager = rememberPagerState { ONBOARDING.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == ONBOARDING.lastIndex
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(pager, Modifier.weight(1f)) { index ->
            val page = ONBOARDING[index]
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                page.visual()
                Text(
                    page.title,
                    Modifier.padding(top = 24.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(page.text, Modifier.padding(top = 12.dp), textAlign = TextAlign.Center)
            }
        }
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ONBOARDING.indices.forEach { index ->
                val color =
                    if (index == pager.currentPage) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                Box(Modifier.size(10.dp).background(color, CircleShape))
            }
        }
        Button(
            onClick = {
                if (last) onStart()
                else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            }
        ) {
            Text(if (last) "Начать" else "Дальше")
        }
        TextButton(onClick = onStart, enabled = !last) { Text(if (last) " " else "Пропустить") }
    }
}
