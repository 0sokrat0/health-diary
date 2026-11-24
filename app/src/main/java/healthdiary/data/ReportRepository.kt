package healthdiary.data

import android.content.Context
import healthdiary.data.model.Day
import healthdiary.data.model.Intake
import healthdiary.data.model.Medicine
import healthdiary.data.report.ReportPdf
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReportRepository(
    private val context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun create(
        days: List<Day>,
        medicines: List<Medicine>,
        intakes: List<Intake>,
        heightCm: Int,
    ): File = withContext(io) { ReportPdf.create(context, days, medicines, intakes, heightCm) }
}
