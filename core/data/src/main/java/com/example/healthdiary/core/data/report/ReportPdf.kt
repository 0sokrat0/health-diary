package com.example.healthdiary.core.data.report

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.healthdiary.core.domain.model.Day
import com.example.healthdiary.core.domain.model.Intake
import com.example.healthdiary.core.domain.model.Medicine
import com.example.healthdiary.core.domain.rules.SLEEP_GOAL_HOURS
import com.example.healthdiary.core.domain.rules.STEPS_GOAL
import com.example.healthdiary.core.domain.rules.WATER_GOAL_ML
import com.example.healthdiary.core.domain.rules.bmi
import com.example.healthdiary.core.domain.rules.bmiCategory
import java.io.File
import java.time.LocalDate

private const val PAGE_WIDTH = 595
private const val PAGE_HEIGHT = 842
private const val MARGIN = 36f
private const val ROW_HEIGHT = 16f
private const val CHART_HEIGHT = 60f
private const val DISCLAIMER =
    "Отчёт составлен приложением по записям пользователя и не заменяет консультацию врача."

object ReportPdf {
    fun create(
        context: Context,
        days: List<Day>,
        medicines: List<Medicine>,
        intakes: List<Intake>,
        heightCm: Int,
    ): File {
        val document = PdfDocument()
        val text =
            Paint().apply {
                textSize = 10f
                color = Color.BLACK
            }
        val bold = Paint(text).apply { isFakeBoldText = true }
        val title = Paint(bold).apply { textSize = 18f }
        val muted =
            Paint(text).apply {
                color = Color.DKGRAY
                textSize = 8f
            }

        var pageNumber = 1
        var page =
            document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
        var canvas: Canvas = page.canvas
        var y = MARGIN + 14f

        fun nextPage() {
            canvas.drawText(DISCLAIMER, MARGIN, PAGE_HEIGHT - 20f, muted)
            document.finishPage(page)
            page =
                document.startPage(
                    PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, ++pageNumber).create()
                )
            canvas = page.canvas
            y = MARGIN + 10f
        }

        fun line(content: String, paint: Paint = text) {
            if (y > PAGE_HEIGHT - 50f) nextPage()
            canvas.drawText(content, MARGIN, y, paint)
            y += ROW_HEIGHT
        }

        fun average(values: List<Float>) =
            values.filter { it > 0f }.average().takeIf { !it.isNaN() } ?: 0.0

        canvas.drawText("Отчёт о здоровье", MARGIN, y, title)
        y += 20f
        line(
            "Период: ${days.firstOrNull()?.date ?: "-"} - ${days.lastOrNull()?.date ?: "-"}, " +
                "записей: ${days.size}. Составлен ${LocalDate.now()}.",
            muted,
        )
        y += 8f

        line("Средние значения", bold)
        line(
            "Вода: ${average(days.map { it.waterMl.toFloat() }).toInt()} мл в день " +
                "(норма $WATER_GOAL_ML)"
        )
        line(
            "Сон: ${"%.1f".format(average(days.map { it.sleepHours }))} ч " +
                "(норма от ${SLEEP_GOAL_HOURS.toInt()})"
        )
        line("Шаги: ${average(days.map { it.steps.toFloat() }).toInt()} в день (норма $STEPS_GOAL)")
        line("Кофе: ${"%.1f".format(average(days.map { it.coffee.toFloat() }))} чашки в день")
        line("Самочувствие: ${"%.1f".format(average(days.map { it.mood.toFloat() }))} из 5")
        average(days.map { it.pulse.toFloat() })
            .takeIf { it > 0 }
            ?.let { line("Пульс: ${it.toInt()} уд/мин") }
        days
            .lastOrNull { it.weightKg > 0f }
            ?.let { last ->
                val index = bmi(last.weightKg, heightCm)
                line(
                    "Вес: ${"%.1f".format(last.weightKg)} кг" +
                        if (index > 0f) ", ИМТ ${"%.1f".format(index)} (${bmiCategory(index)})"
                        else ""
                )
            }
        y += 8f

        if (medicines.isNotEmpty()) {
            line("Лекарства и витамины", bold)
            medicines.forEach { medicine ->
                val taken = intakes.count { it.medicineId == medicine.id }
                line("${medicine.name}, ${medicine.time}: принято дней $taken из ${days.size}")
            }
            y += 8f
        }

        line("Графики", bold)
        listOf(
                Triple("Вода, мл", days.map { it.waterMl.toFloat() }, WATER_GOAL_ML.toFloat()),
                Triple("Сон, ч", days.map { it.sleepHours }, SLEEP_GOAL_HOURS),
                Triple("Шаги", days.map { it.steps.toFloat() }, STEPS_GOAL.toFloat()),
            )
            .forEach { (name, values, goal) ->
                if (y > PAGE_HEIGHT - 50f - CHART_HEIGHT - 16f) nextPage()
                drawChart(canvas, name, values, goal, y, text)
                y += CHART_HEIGHT + 22f
            }

        line("По дням", bold)
        val columns =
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
        fun row(cells: List<String>, paint: Paint) {
            if (y > PAGE_HEIGHT - 50f) nextPage()
            cells.forEachIndexed { i, cell ->
                canvas.drawText(
                    cell.take(if (i == cells.lastIndex) 38 else 12),
                    MARGIN + columns[i].second,
                    y,
                    paint,
                )
            }
            y += ROW_HEIGHT
        }
        row(columns.map { it.first }, bold)
        days.asReversed().forEach { d ->
            row(
                listOf(
                    d.date.substring(5),
                    "${d.waterMl}",
                    "%.1f".format(d.sleepHours),
                    "${d.steps}",
                    "${d.coffee}",
                    if (d.mood == 0) "-" else "${d.mood}/5",
                    if (d.pulse == 0) "-" else "${d.pulse}",
                    if (d.weightKg == 0f) "-" else "%.1f".format(d.weightKg),
                    d.symptoms.replace(",", ", "),
                ),
                text,
            )
        }
        days
            .filter { it.note.isNotBlank() }
            .takeIf { it.isNotEmpty() }
            ?.let { withNotes ->
                y += 8f
                line("Заметки", bold)
                withNotes.forEach { line("${it.date.substring(5)}: ${it.note.take(90)}") }
            }
        canvas.drawText(DISCLAIMER, MARGIN, PAGE_HEIGHT - 20f, muted)
        document.finishPage(page)

        val file = File(File(context.cacheDir, "reports").apply { mkdirs() }, "health-report.pdf")
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun drawChart(
        canvas: Canvas,
        name: String,
        values: List<Float>,
        goal: Float,
        top: Float,
        text: Paint,
    ) {
        canvas.drawText(name, MARGIN, top + 10f, text)
        val width = PAGE_WIDTH - 2 * MARGIN
        val max = maxOf(values.maxOrNull() ?: 0f, goal) * 1.1f
        val bar = if (values.isEmpty()) 0f else width / values.size
        val fill = Paint().apply { color = Color.rgb(3, 105, 161) }
        val chartTop = top + 14f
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
}
