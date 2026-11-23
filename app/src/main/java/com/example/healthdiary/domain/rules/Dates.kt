package com.example.healthdiary.domain.rules

import java.time.LocalDate

fun todayDate(): String = LocalDate.now().toString()

fun yesterdayDate(): String = LocalDate.now().minusDays(1).toString()
