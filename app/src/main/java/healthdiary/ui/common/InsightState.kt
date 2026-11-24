package healthdiary.ui.common

sealed interface InsightState {
    data object Loading : InsightState

    data class Ready(val text: String) : InsightState

    data object Failed : InsightState
}

suspend fun loadInsight(request: suspend () -> Result<String>): InsightState =
    request().fold({ InsightState.Ready(it) }, { InsightState.Failed })
