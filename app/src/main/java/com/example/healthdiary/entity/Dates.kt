package com.example.healthdiary.entity

import java.time.LocalDate

fun todayDate(): String = LocalDate.now().toString()

fun yesterdayDate(): String = LocalDate.now().minusDays(1).toString()
