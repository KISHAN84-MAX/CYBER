package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cyber_safety_prefs")

data class UserPreferences(
    val isDarkMode: Boolean = true,
    val rememberMe: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val alertNotifications: Boolean = true,
    val tipNotifications: Boolean = true,
    val quizReminders: Boolean = true,
    val dailyScreenGoalMinutes: Int = 180,
    val manualScreenTimeLog: Map<String, Int> = emptyMap(),
    val lastNotifiedAlertId: String = ""
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val ALERT_NOTIFICATIONS = booleanPreferencesKey("alert_notifications")
        val TIP_NOTIFICATIONS = booleanPreferencesKey("tip_notifications")
        val QUIZ_REMINDERS = booleanPreferencesKey("quiz_reminders")
        val SCREEN_GOAL_MINUTES = intPreferencesKey("screen_goal_minutes")
        val MANUAL_SCREEN_LOG = stringPreferencesKey("manual_screen_log")
        val LAST_ALERT_ID = stringPreferencesKey("last_alert_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            isDarkMode = prefs[Keys.DARK_MODE] ?: true,
            rememberMe = prefs[Keys.REMEMBER_ME] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            alertNotifications = prefs[Keys.ALERT_NOTIFICATIONS] ?: true,
            tipNotifications = prefs[Keys.TIP_NOTIFICATIONS] ?: true,
            quizReminders = prefs[Keys.QUIZ_REMINDERS] ?: true,
            dailyScreenGoalMinutes = prefs[Keys.SCREEN_GOAL_MINUTES] ?: 180,
            manualScreenTimeLog = decodeScreenLog(prefs[Keys.MANUAL_SCREEN_LOG] ?: ""),
            lastNotifiedAlertId = prefs[Keys.LAST_ALERT_ID] ?: ""
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setRememberMe(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMEMBER_ME] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setAlertNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALERT_NOTIFICATIONS] = enabled }
    }

    suspend fun setTipNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TIP_NOTIFICATIONS] = enabled }
    }

    suspend fun setQuizReminders(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QUIZ_REMINDERS] = enabled }
    }

    suspend fun setDailyScreenGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.SCREEN_GOAL_MINUTES] = minutes.coerceIn(30, 720) }
    }

    suspend fun saveManualScreenEntry(appName: String, minutes: Int) {
        context.dataStore.edit { prefs ->
            val current = decodeScreenLog(prefs[Keys.MANUAL_SCREEN_LOG] ?: "").toMutableMap()
            if (minutes <= 0) {
                current.remove(appName)
            } else {
                current[appName] = minutes.coerceIn(1, 1440)
            }
            prefs[Keys.MANUAL_SCREEN_LOG] = encodeScreenLog(current)
        }
    }

    suspend fun setLastNotifiedAlertId(alertId: String) {
        context.dataStore.edit { it[Keys.LAST_ALERT_ID] = alertId }
    }

    private fun encodeScreenLog(map: Map<String, Int>): String =
        map.entries.joinToString("|") { "${it.key.replace("|", " ").replace(":", " ")}:${it.value}" }

    private fun decodeScreenLog(raw: String): Map<String, Int> {
        if (raw.isBlank()) return defaultManualScreenLog()
        val parsed = raw.split("|").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val mins = parts[1].toIntOrNull()
                if (parts[0].isNotBlank() && mins != null) parts[0] to mins else null
            } else null
        }.toMap()
        return parsed.ifEmpty { defaultManualScreenLog() }
    }

    private fun defaultManualScreenLog(): Map<String, Int> = linkedMapOf(
        "Social Media" to 65,
        "Video & Reels" to 45,
        "Messaging" to 35,
        "Browser" to 25
    )
}
