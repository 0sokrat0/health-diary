package com.example.healthdiary.core.data

import java.time.LocalDate

fun todayDate(): String = LocalDate.now().toString()

fun yesterdayDate(): String = LocalDate.now().minusDays(1).toString()
