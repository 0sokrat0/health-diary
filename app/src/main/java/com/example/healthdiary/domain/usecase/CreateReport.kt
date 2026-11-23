package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.repository.HealthRepository
import java.io.File

private const val REPORT_DAYS = 30

class CreateReport(private val repository: HealthRepository) {
    suspend operator fun invoke(): File = repository.createReport(REPORT_DAYS)
}
