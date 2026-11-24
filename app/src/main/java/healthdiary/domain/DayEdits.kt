package healthdiary.domain

import healthdiary.data.model.Day

fun Day.with(entry: TodayEntry): Day =
    when (entry) {
        is TodayEntry.Water -> copy(waterMl = waterMl + entry.ml)
        is TodayEntry.UndoWater -> copy(waterMl = (waterMl - entry.ml).coerceAtLeast(0))
        is TodayEntry.Sleep -> copy(sleepHours = entry.hours)
        is TodayEntry.Mood -> copy(mood = entry.level)
        is TodayEntry.Coffee -> copy(coffee = (coffee + entry.delta).coerceAtLeast(0))
        is TodayEntry.Weight -> copy(weightKg = entry.kg)
        is TodayEntry.Note -> copy(note = entry.text)
        is TodayEntry.Symptom -> withSymptomToggled(entry.tag)
    }

/** Применяет к текущей записи только те поля, которые пользователь изменил в редакторе. */
fun Day.withEdits(original: Day, edited: Day): Day =
    copy(
        waterMl = pick(waterMl, original.waterMl, edited.waterMl),
        sleepHours = pick(sleepHours, original.sleepHours, edited.sleepHours),
        mood = pick(mood, original.mood, edited.mood),
        steps = pick(steps, original.steps, edited.steps),
        coffee = pick(coffee, original.coffee, edited.coffee),
        pulse = pick(pulse, original.pulse, edited.pulse),
        workoutMin = pick(workoutMin, original.workoutMin, edited.workoutMin),
        weightKg = pick(weightKg, original.weightKg, edited.weightKg),
        symptoms = pick(symptoms, original.symptoms, edited.symptoms),
        note = pick(note, original.note, edited.note),
    )

private fun <T> pick(current: T, original: T, edited: T): T =
    if (edited != original) edited else current
