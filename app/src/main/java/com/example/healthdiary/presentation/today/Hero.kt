package com.example.healthdiary.presentation.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.healthdiary.R
import com.example.healthdiary.presentation.common.LottieIcon
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class DayPart(
    val greeting: String,
    val banner: Int,
    val emoji: Int,
    val phrases: List<String>,
) {
    NIGHT(
        "Доброй ночи",
        R.drawable.banner_night,
        R.raw.emoji_moon,
        listOf(
            "Сон важнее всего: телефон лучше отложить.",
            "Ночью организм восстанавливается, дайте ему поспать.",
            "Стакан воды и в постель, остальное подождёт.",
        ),
    ),
    MORNING(
        "Доброе утро",
        R.drawable.banner_morning,
        R.raw.emoji_sunrise,
        listOf(
            "Начните день со стакана воды.",
            "Оцените, как вы выспались, ползунок ниже.",
            "Утренняя прогулка поможет проснуться.",
        ),
    ),
    DAY(
        "Добрый день",
        R.drawable.banner_day,
        R.raw.emoji_sun,
        listOf(
            "Пейте воду по глотку, не откладывая на вечер.",
            "Встаньте и пройдитесь: шагомер уже считает.",
            "Кофе лучше запивать стаканом воды.",
        ),
    ),
    EVENING(
        "Добрый вечер",
        R.drawable.banner_evening,
        R.raw.emoji_sunset,
        listOf(
            "Подведите итоги дня: вода, шаги, самочувствие.",
            "Не пейте много воды перед сном, но норму закройте.",
            "Вечерний свет и без экранов готовят ко сну.",
        ),
    ),
}

private fun dayPart(hour: Int) =
    when {
        hour < 6 -> DayPart.NIGHT
        hour < 12 -> DayPart.MORNING
        hour < 18 -> DayPart.DAY
        else -> DayPart.EVENING
    }

@Composable
internal fun Hero() {
    val part = dayPart(LocalTime.now().hour)
    val phrase = part.phrases[LocalDate.now().dayOfYear % part.phrases.size]
    Box(Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(24.dp))) {
        AsyncImage(
            part.banner,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Column(
            Modifier.align(Alignment.CenterStart).padding(start = 20.dp, end = 96.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                part.greeting,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                LocalDate.now()
                    .format(
                        DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru"))
                    )
                    .replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
            Text(
                phrase,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                color = Color.White,
            )
        }
        LottieIcon(
            part.emoji,
            Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(72.dp),
        )
    }
}
