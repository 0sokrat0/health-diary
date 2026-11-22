package com.example.healthdiary.feature.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.core.data.ML_PER_KG
import com.example.healthdiary.core.data.waterGoal
import com.example.healthdiary.core.ui.Section

private const val GLASS_ML = 250

@Composable
fun ProfileScreen(modifier: Modifier = Modifier, model: ProfileViewModel = viewModel()) {
    val weight by model.weightKg.collectAsState()
    val goal = waterGoal(weight)
    LazyColumn(modifier.padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Section("Ваш вес") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = { model.changeWeight(-1) }, modifier = Modifier.semantics { contentDescription = "Уменьшить вес на килограмм" }) { Text("−") }
                    AnimatedContent(
                        weight,
                        transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) },
                        label = "weight",
                    ) { Text("$it кг", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold) }
                    FilledTonalIconButton(onClick = { model.changeWeight(1) }, modifier = Modifier.semantics { contentDescription = "Увеличить вес на килограмм" }) { Text("+") }
                }
            }
        }
        item {
            Section("Ваша норма") {
                Text("$goal мл воды в день", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Это примерно ${goal / GLASS_ML} стаканов по $GLASS_ML мл.")
                Text("Норма считается как $ML_PER_KG мл на килограмм веса. Сон: 7–9 часов.")
            }
        }
        item {
            Section("О приложении") {
                Text("Дневник хранит записи только на этом телефоне. Данные за неделю видны на вкладке «Статистика».")
            }
        }
    }
}
