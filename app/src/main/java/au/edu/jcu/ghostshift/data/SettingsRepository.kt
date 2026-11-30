package au.edu.jcu.ghostshift.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** An interface so ViewModel tests can use an in-memory fake. */
interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun setDifficulty(difficulty: Difficulty)
    suspend fun setSoundOn(on: Boolean)
    suspend fun setReducedMotion(on: Boolean)
}

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    private object Keys {
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val SOUND = booleanPreferencesKey("sound_on")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    }

    override val settings: Flow<UserSettings> = dataStore.data.map { p ->
        UserSettings(
            difficulty = p[Keys.DIFFICULTY]
                ?.let { name -> Difficulty.entries.firstOrNull { it.name == name } }
                ?: Difficulty.NORMAL,
            soundOn = p[Keys.SOUND] ?: true,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
        )
    }

    override suspend fun setDifficulty(difficulty: Difficulty) {
        dataStore.edit { it[Keys.DIFFICULTY] = difficulty.name }
    }

    override suspend fun setSoundOn(on: Boolean) {
        dataStore.edit { it[Keys.SOUND] = on }
    }

    override suspend fun setReducedMotion(on: Boolean) {
        dataStore.edit { it[Keys.REDUCED_MOTION] = on }
    }
}
