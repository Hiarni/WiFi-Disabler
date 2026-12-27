package dev.hiarni.wifidisabler.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.hiarni.wifidisabler.core.GuardEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

data class Settings(
    val enabled: Boolean = true,
    val blocked: Set<String> = emptySet(),
    val reliableMode: Boolean = false,
    val notifyOnDisable: Boolean = false,
    val reliabilityHintDismissed: Boolean = false,
    val events: List<GuardEvent> = emptyList(),
) {
    /** The watcher only needs to run when it is switched on and has something to watch for. */
    val isActive: Boolean get() = enabled && blocked.isNotEmpty()
}

/** A damaged settings file would otherwise crash every start, including the background receivers. */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class SettingsRepository internal constructor(private val store: DataStore<Preferences>) {

    private object Keys {
        val enabled = booleanPreferencesKey("enabled")
        val blocked = stringSetPreferencesKey("blocked_ssids")
        val reliable = booleanPreferencesKey("reliable_mode")
        val notify = booleanPreferencesKey("notify_on_disable")
        val hintDismissed = booleanPreferencesKey("reliability_hint_dismissed")
        val events = stringPreferencesKey("events")
    }

    val settings: Flow<Settings> = store.data.map { p ->
        Settings(
            enabled = p[Keys.enabled] ?: true,
            blocked = p[Keys.blocked] ?: emptySet(),
            reliableMode = p[Keys.reliable] ?: false,
            notifyOnDisable = p[Keys.notify] ?: false,
            reliabilityHintDismissed = p[Keys.hintDismissed] ?: false,
            events = GuardEvent.decode(p[Keys.events]),
        )
    }

    suspend fun snapshot(): Settings = settings.first()

    /** Storage full: the change is lost, but neither the app nor the guard may crash over it. */
    private suspend fun edit(change: (MutablePreferences) -> Unit) {
        try {
            store.edit { change(it) }
        } catch (e: IOException) {
            Log.w("SettingsRepository", "Settings not saved", e)
        }
    }

    suspend fun setEnabled(value: Boolean) = edit { it[Keys.enabled] = value }
    suspend fun toggleEnabled() = edit { it[Keys.enabled] = !(it[Keys.enabled] ?: true) }
    suspend fun setReliableMode(value: Boolean) = edit { it[Keys.reliable] = value }
    suspend fun setNotifyOnDisable(value: Boolean) = edit { it[Keys.notify] = value }
    suspend fun dismissReliabilityHint() = edit { it[Keys.hintDismissed] = true }

    /** The first network starts the guard: an empty list has nothing to pause, so a leftover pause is dropped. */
    suspend fun addBlocked(ssid: String) = edit {
        val current = it[Keys.blocked] ?: emptySet()
        if (current.isEmpty()) it[Keys.enabled] = true
        it[Keys.blocked] = current + ssid
    }

    suspend fun removeBlocked(ssid: String) = edit {
        it[Keys.blocked] = (it[Keys.blocked] ?: emptySet()) - ssid
    }

    suspend fun addEvent(event: GuardEvent) = edit {
        it[Keys.events] = GuardEvent.encode(GuardEvent.prepend(event, GuardEvent.decode(it[Keys.events])))
    }

    suspend fun clearEvents() = edit { it.remove(Keys.events) }

    companion object {
        @Volatile private var instance: SettingsRepository? = null

        fun get(context: Context): SettingsRepository =
            instance ?: synchronized(this) {
                instance ?: SettingsRepository(context.applicationContext.dataStore).also { instance = it }
            }
    }
}
