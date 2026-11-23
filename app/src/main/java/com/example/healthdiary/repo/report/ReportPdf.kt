package com.example.healthdiary.repo.report

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.healthdiary.entity.Day
import com.example.healthdiary.entity.Intake
import com.example.healthdiary.entity.MOOD_LEVELS
import com.example.healthdiary.entity.Medicine
import com.example.healthdiary.entity.SLEEP_GOAL_HOURS
import com.example.healthdiary.entity.STEPS_GOAL
import com.example.healthdiary.entity.WATER_GOAL_ML
import com.example.healthdiary.entity.bmi
import com.example.healthdiary.entity.bmiCategory
import java.io.File
import java.time.LocalDate

private const val PAGE_WIDTH = 595
private const val PAGE_HEIGHT = 842
private const val MARGIN = 36f
private const val FIRST_LINE_Y = MARGIN + 14f
private const val NEXT_PAGE_TOP_Y = MARGIN + 10f
private const val BOTTOM_LIMIT = PAGE_HEIGHT - 50f
private const val FOOTER_Y = PAGE_HEIGHT - 20f
private const val ROW_HEIGHT = 16f
private const val SECTION_GAP = 8f
private const val TITLE_GAP = 20f
private const val CHART_HEIGHT = 60f
private const val CHART_GAP = CHART_HEIGHT + 22f
private const val MAX_NOTE_CHARS = 90
private const val MAX_CELL_CHARS = 12
private const val MAX_SYMPTOMS_CHARS = 38
private const val DISCLAIMER =
    "Отчёт составлен приложением по записям пользователя и не заменяет консультацию врача."

private val COLUMNS =
    listOf(
        "Дата" to 0f,
        "Вода" to 62f,
        "Сон" to 106f,
        "Шаги" to 140f,
        "Кофе" to 184f,
        "Настр." to 218f,
        "Пульс" to 258f,
        "Вес" to 296f,
        "Симптомы" to 334f,
    )

object ReportPdf {
    fun create(
        context: Context,
        days: List<Day>,
        medicines: List<Medicine>,
        intakes: List<Intake>,
        heightCm: Int,
    ): File {
        val document = PdfDocument()
        try {
            ReportWriter(document).apply {
                summary(days, heightCm)
                medicines(medicines, intakes, days.size)
                charts(days)
                table(days)
                notes(days)
                finish()
            }
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            return File(dir, "health-report.pdf").also { file ->
                file.outputStream().use { document.writeTo(it) }
            }
        } finally {
            document.close()
        }
    }
}

private class ReportWriter(private val document: PdfDocument) {
    private val text =
        Paint().apply {
            textSize = 10f
            color = Color.BLACK
        }
    private val bold = Paint(text).apply { isFakeBoldText = true }
    private val title = Paint(bold).apply { textSize = 18f }
    private val muted =
        Paint(text).apply {
            color = Color.DKGRAY
            textSize = 8f
        }

    private var pageNumber = 1
    private var page = startPage()
    private var canvas: Canvas = page.canvas
    private var y = FIRST_LINE_Y

    fun summary(days: List<Day>, heightCm: Int) {
        canvas.drawText("Отчёт о здоровье", MARGIN, y, title)
        y += TITLE_GAP
        line(
            "Период: ${days.firstOrNull()?.date ?: "-"} - ${days.lastOrNull()?.date ?: "-"}, " +
                "записей: ${days.size}. Составлен ${LocalDate.now()}.",
            muted,
        )
        gap()
        line("Средние значения", bold)
        line(
            "Вода: ${average(days.map { it.waterMl.toFloat() }).toInt()} мл в день (норма $WATER_GOAL_ML)"
        )
        line(
            "Сон: ${average(days.map { it.sleepHours }).oneDecimal()} ч (норма от ${SLEEP_GOAL_HOURS.toInt()})"
        )
        line("Шаги: ${average(days.map { it.steps.toFloat() }).toInt()} в день (норма $STEPS_GOAL)")
        line("Кофе: ${average(days.map { it.coffee.toFloat() }).oneDecimal()} чашки в день")
        line(
            "Самочувствие: ${average(days.map { it.mood.toFloat() }).oneDecimal()} из $MOOD_LEVELS"
        )
        average(days.map { it.pulse.toFloat() })
            .takeIf { it > 0 }
            ?.let { line("Пульс: ${it.toInt()} уд/мин") }
        days.lastOrNull { it.weightKg > 0f }?.let { line(weightLine(it.weightKg, heightCm)) }
        gap()
    }

    fun medicines(medicines: List<Medicine>, intakes: List<Intake>, dayCount: Int) {
        if (medicines.isEmpty()) return
        line("Лекарства и витамины", bold)
        medicines.forEach { medicine ->
            val taken = intakes.count { it.medicineId == medicine.id }
            line("${medicine.name}, ${medicine.time}: принято дней $taken из $dayCount")
        }
        gap()
    }

    fun charts(days: List<Day>) {
        line("Графики", bold)
        val charts =
            listOf(
                Triple("Вода, мл", days.map { it.waterMl.toFloat() }, WATER_GOAL_ML.toFloat()),
                Triple("Сон, ч", days.map { it.sleepHours }, SLEEP_GOAL_HOURS),
                Triple("Шаги", days.map { it.steps.toFloat() }, STEPS_GOAL.toFloat()),
            )
        charts.forEach { (name, values, goal) ->
            if (y > BOTTOM_LIMIT - CHART_HEIGHT - ROW_HEIGHT) nextPage()
            drawChart(name, values, goal)
            y += CHART_GAP
        }
    }

    fun table(days: List<Day>) {
        line("По дням", bold)
        row(COLUMNS.map { it.first }, bold)
        days.asReversed().forEach { row(dayCells(it), text) }
    }

    fun notes(days: List<Day>) {
        val withNotes = days.filter { it.note.isNotBlank() }
        if (withNotes.isEmpty()) return
        gap()
        line("Заметки", bold)
        withNotes.forEach { line("${it.date.substring(5)}: ${it.note.take(MAX_NOTE_CHARS)}") }
    }

    fun finish() {
        canvas.drawText(DISCLAIMER, MARGIN, FOOTER_Y, muted)
        document.finishPage(page)
    }

    private fun startPage() =
        document.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        )

    private fun nextPage() {
        finish()
        pageNumber++
        page = startPage()
        canvas = page.canvas
        y = NEXT_PAGE_TOP_Y
    }

    private fun gap() {
        y += SECTION_GAP
    }

    private fun line(content: String, paint: Paint = text) {
        if (y > BOTTOM_LIMIT) nextPage()
        canvas.drawText(content, MARGIN, y, paint)
        y += ROW_HEIGHT
    }

    private fun row(cells: List<String>, paint: Paint) {
        if (y > BOTTOM_LIMIT) nextPage()
        cells.forEachIndexed { i, cell ->
            val limit = if (i == cells.lastIndex) MAX_SYMPTOMS_CHARS else MAX_CELL_CHARS
            canvas.drawText(cell.take(limit), MARGIN + COLUMNS[i].second, y, paint)
        }
        y += ROW_HEIGHT
    }

    private fun dayCells(day: Day) =
        listOf(
            day.date.substring(5),
            "${day.waterMl}",
            day.sleepHours.oneDecimal(),
            "${day.steps}",
            "${day.coffee}",
            if (day.mood == 0) "-" else "${day.mood}/$MOOD_LEVELS",
            if (day.pulse == 0) "-" else "${day.pulse}",
            if (day.weightKg == 0f) "-" else day.weightKg.oneDecimal(),
            day.symptoms.replace(",", ", "),
        )

    private fun weightLine(weightKg: Float, heightCm: Int): String {
        val index = bmi(weightKg, heightCm)
        val bmiPart = if (index > 0f) ", ИМТ ${index.oneDecimal()} (${bmiCategory(index)})" else ""
        return "Вес: ${weightKg.oneDecimal()} кг$bmiPart"
    }

    private fun drawChart(name: String, values: List<Float>, goal: Float) {
        canvas.drawText(name, MARGIN, y + 10f, text)
        val width = PAGE_WIDTH - 2 * MARGIN
        val max = maxOf(values.maxOrNull() ?: 0f, goal) * 1.1f
        val bar = if (values.isEmpty()) 0f else width / values.size
        val fill = Paint().apply { color = Color.rgb(3, 105, 161) }
        val chartTop = y + 14f
        values.forEachIndexed { i, v ->
            val h = if (max == 0f) 0f else CHART_HEIGHT * v / max
            canvas.drawRect(
                MARGIN + i * bar + 1f,
                chartTop + CHART_HEIGHT - h,
                MARGIN + (i + 1) * bar - 1f,
                chartTop + CHART_HEIGHT,
                fill,
            )
        }
        val goalY = chartTop + CHART_HEIGHT - CHART_HEIGHT * goal / max
        val dash =
            Paint().apply {
                color = Color.GRAY
                strokeWidth = 0.7f
            }
        canvas.drawLine(MARGIN, goalY, MARGIN + width, goalY, dash)
    }

    private fun average(values: List<Float>): Float =
        values.filter { it > 0f }.average().takeIf { !it.isNaN() }?.toFloat() ?: 0f

    private fun Float.oneDecimal() = "%.1f".format(this)
}
