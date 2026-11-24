package healthdiary.ui.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

sealed interface InsightState {
    data object Loading : InsightState

    data class Ready(val text: String) : InsightState

    data object Failed : InsightState
}

fun insightFlow(request: suspend () -> Result<String>): Flow<InsightState> = flow {
    emit(InsightState.Loading)
    emit(request().fold({ InsightState.Ready(it) }, { InsightState.Failed }))
}
