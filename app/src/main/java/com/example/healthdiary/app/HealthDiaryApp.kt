package com.example.healthdiary.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras

class HealthDiaryApp : Application() {
    val graph by lazy { AppGraph(this) }
}

val Context.graph: AppGraph
    get() = (applicationContext as HealthDiaryApp).graph

fun CreationExtras.graph(): AppGraph = (this[APPLICATION_KEY] as HealthDiaryApp).graph

fun CreationExtras.application(): Application = this[APPLICATION_KEY] as Application
