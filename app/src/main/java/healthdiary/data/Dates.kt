package healthdiary.data

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

fun todayDate(): String = LocalDate.now().toString()

fun yesterdayDate(): String = LocalDate.now().minusDays(1).toString()

fun currentDate(): Flow<String> = flow {
    while (true) {
        emit(todayDate())
        val midnight = LocalDate.now().plusDays(1).atStartOfDay()
        delay(Duration.between(LocalDateTime.now(), midnight).toMillis() + 1)
    }
}
    .distinctUntilChanged()
