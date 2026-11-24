package healthdiary.domain

sealed interface TodayEntry {
    data class Water(val ml: Int) : TodayEntry

    data class UndoWater(val ml: Int) : TodayEntry

    data class Sleep(val hours: Float) : TodayEntry

    data class Mood(val level: Int) : TodayEntry

    data class Coffee(val delta: Int) : TodayEntry

    data class Weight(val kg: Float) : TodayEntry

    data class Note(val text: String) : TodayEntry

    data class Symptom(val tag: String) : TodayEntry
}
