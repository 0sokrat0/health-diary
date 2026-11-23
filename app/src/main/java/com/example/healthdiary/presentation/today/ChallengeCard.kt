package com.example.healthdiary.presentation.today

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.healthdiary.domain.rules.Challenge
import com.example.healthdiary.presentation.common.Section
import com.example.healthdiary.presentation.common.WavyBar

@Composable
internal fun ChallengeCard(challenge: Challenge, streak: Int) {
    Section("Челлендж дня") {
        Text(
            if (challenge.done) "${challenge.title}: выполнен!" else challenge.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        WavyBar(challenge.progress, MaterialTheme.colorScheme.primary, Modifier.fillMaxWidth())
        Text(challenge.hint, style = MaterialTheme.typography.bodySmall)
        if (streak > 0) Text("Серия: $streak ${daysWord(streak)} подряд")
    }
}

private fun daysWord(n: Int): String =
    when {
        n % 100 in 11..14 -> "дней"
        n % 10 == 1 -> "день"
        n % 10 in 2..4 -> "дня"
        else -> "дней"
    }
