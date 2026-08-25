package com.volco.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.volco.app.core.constants.AudioStreamType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "volco_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val BATTERY_FULL_ALARM_ENABLED = booleanPreferencesKey("battery_full_alarm_enabled")
        val BATTERY_LOW_TTS_ENABLED = booleanPreferencesKey("battery_low_tts_enabled")
        val BATTERY_LOW_THRESHOLD = intPreferencesKey("battery_low_threshold")
        val VOLUME_LOCK_ENABLED = booleanPreferencesKey("volume_lock_enabled")
        val LOCKED_VOLUMES = stringPreferencesKey("locked_volumes")
        val NORMAL_VOLUMES = stringPreferencesKey("normal_volumes")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BATTERY_MONITOR_ENABLED = booleanPreferencesKey("battery_monitor_enabled")
    }

    val batteryFullAlarmEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[BATTERY_FULL_ALARM_ENABLED] ?: true
    }

    val batteryLowTtsEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[BATTERY_LOW_TTS_ENABLED] ?: true
    }

    val batteryLowThreshold: Flow<Int> = dataStore.data.map { prefs ->
        prefs[BATTERY_LOW_THRESHOLD] ?: 25
    }

    val volumeLockEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[VOLUME_LOCK_ENABLED] ?: false
    }

    val batteryMonitorEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[BATTERY_MONITOR_ENABLED] ?: false
    }

    val themeMode: Flow<String> = dataStore.data.map { prefs ->
        prefs[THEME_MODE] ?: "system"
    }

    suspend fun setBatteryFullAlarmEnabled(enabled: Boolean) {
        dataStore.edit { it[BATTERY_FULL_ALARM_ENABLED] = enabled }
    }

    suspend fun setBatteryLowTtsEnabled(enabled: Boolean) {
        dataStore.edit { it[BATTERY_LOW_TTS_ENABLED] = enabled }
    }

    suspend fun setBatteryLowThreshold(threshold: Int) {
        dataStore.edit { it[BATTERY_LOW_THRESHOLD] = threshold }
    }

    suspend fun setVolumeLockEnabled(enabled: Boolean) {
        dataStore.edit { it[VOLUME_LOCK_ENABLED] = enabled }
    }

    suspend fun setBatteryMonitorEnabled(enabled: Boolean) {
        dataStore.edit { it[BATTERY_MONITOR_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { it[THEME_MODE] = mode }
    }

    suspend fun lockVolume(streamType: AudioStreamType, level: Int) {
        dataStore.edit { prefs ->
            val current = getLockedVolumesMap(prefs)
            val updated = current.toMutableMap()
            updated[streamType.name] = level
            prefs[LOCKED_VOLUMES] = Json.encodeToString(updated)
        }
    }

    suspend fun unlockVolume(streamType: AudioStreamType) {
        dataStore.edit { prefs ->
            val current = getLockedVolumesMap(prefs)
            val updated = current.toMutableMap()
            updated.remove(streamType.name)
            prefs[LOCKED_VOLUMES] = Json.encodeToString(updated)
        }
    }

    fun getLockedVolumes(): Flow<Map<String, Int>> = dataStore.data.map { prefs ->
        getLockedVolumesMap(prefs)
    }

    suspend fun saveNormalVolumes(volumes: Map<String, Int>) {
        dataStore.edit { prefs ->
            prefs[NORMAL_VOLUMES] = Json.encodeToString(volumes)
        }
    }

    suspend fun getNormalVolumes(): Map<String, Int> {
        val prefs = dataStore.data.first()
        val json = prefs[NORMAL_VOLUMES] ?: return emptyMap()
        return try {
            Json.decodeFromString(json)
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun getLockedVolumesMap(prefs: Preferences): Map<String, Int> {
        val json = prefs[LOCKED_VOLUMES] ?: return emptyMap()
        return try {
            Json.decodeFromString(json)
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun resetAll() {
        dataStore.edit { it.clear() }
    }
}
