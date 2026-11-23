package com.example.healthdiary.usecase

import java.io.File

private const val REPORT_DAYS = 30

class CreateReport(private val repository: HealthRepository) {
    suspend operator fun invoke(): File = repository.createReport(REPORT_DAYS)
}
