package com.example.healthdiary.repo.persistent

import android.content.Context

private const val INSIGHT_TTL_MS = 3 * 60 * 60 * 1000L

class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("health", Context.MODE_PRIVATE)

    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(value) = prefs.edit().putBoolean("onboarded", value).apply()

    var heightCm: Int
        get() = prefs.getInt("heightCm", 0)
        set(value) = prefs.edit().putInt("heightCm", value).apply()

    var healthConnectAsked: Boolean
        get() = prefs.getBoolean("healthConnectAsked", false)
        set(value) = prefs.edit().putBoolean("healthConnectAsked", value).apply()

    fun stepBase(date: String): Long = prefs.getLong("stepBase_$date", -1)

    fun saveStepBase(date: String, steps: Long) =
        prefs.edit().putLong("stepBase_$date", steps).apply()

    fun insight(key: String): String? {
        val age = System.currentTimeMillis() - prefs.getLong("insight_time_$key", 0)
        return if (age < INSIGHT_TTL_MS) prefs.getString("insight_text_$key", null) else null
    }

    fun saveInsight(key: String, text: String) {
        prefs
            .edit()
            .putString("insight_text_$key", text)
            .putLong("insight_time_$key", System.currentTimeMillis())
            .apply()
    }
}
