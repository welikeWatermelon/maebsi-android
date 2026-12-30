package com.welikewatermelon.maebsi.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.welikewatermelon.maebsi.model.Alarm
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 앱을 껐다 켜도 남는 설정. 화면들이 같은 것을 나눠 쓴다. */
class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
) {
    val settings: Flow<Settings> = dataStore.data.map { it.toSettings() }

    suspend fun setCategory(category: OutfitCategory) {
        dataStore.edit { it[CATEGORY] = category.name }
    }

    suspend fun updateAlarm(transform: (Alarm) -> Alarm) {
        dataStore.edit {
            val alarm = transform(it.toSettings().alarm)
            it[ALARM_IS_ON] = alarm.isOn
            it[ALARM_HOUR] = alarm.hour
            it[ALARM_MINUTE] = alarm.minute
        }
    }

    private fun Preferences.toSettings(): Settings {
        val default = Settings()
        return Settings(
            category = OutfitCategory.entries.find { it.name == this[CATEGORY] } ?: default.category,
            alarm =
                Alarm(
                    isOn = this[ALARM_IS_ON] ?: default.alarm.isOn,
                    hour = this[ALARM_HOUR] ?: default.alarm.hour,
                    minute = this[ALARM_MINUTE] ?: default.alarm.minute,
                ),
        )
    }

    private companion object {
        val CATEGORY = stringPreferencesKey("category")
        val ALARM_IS_ON = booleanPreferencesKey("alarm_is_on")
        val ALARM_HOUR = intPreferencesKey("alarm_hour")
        val ALARM_MINUTE = intPreferencesKey("alarm_minute")
    }
}
