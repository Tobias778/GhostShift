package au.edu.jcu.ghostshift.testing

import au.edu.jcu.ghostshift.data.SettingsRepository
import au.edu.jcu.ghostshift.data.local.BestRun
import au.edu.jcu.ghostshift.data.local.MissionAttemptDao
import au.edu.jcu.ghostshift.data.local.MissionAttemptEntity
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** In-memory DAO that mimics the Room queries, so repositories can be tested on the JVM. */
class FakeMissionAttemptDao : MissionAttemptDao {
    val rows = MutableStateFlow<List<MissionAttemptEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(attempt: MissionAttemptEntity): Long {
        val id = nextId++
        rows.update { it + attempt.copy(id = id) }
        return id
    }

    override fun observeAll(): Flow<List<MissionAttemptEntity>> = rows.map { list -> list.sortedByDescending { it.finishedAt } }

    override fun observeBestRuns(): Flow<List<BestRun>> = rows.map { list ->
        list.filter { it.success }
            .groupBy { it.missionId }
            .map { (id, wins) -> BestRun(id, wins.minOf { it.traceAtEnd }, wins.size) }
    }

    override suspend fun clear() = rows.update { emptyList() }
}

class FakeSettingsRepository(initial: UserSettings = UserSettings()) : SettingsRepository {
    private val state = MutableStateFlow(initial)
    override val settings: Flow<UserSettings> = state
    override suspend fun setDifficulty(difficulty: Difficulty) = state.update { it.copy(difficulty = difficulty) }
    override suspend fun setSoundOn(on: Boolean) = state.update { it.copy(soundOn = on) }
    override suspend fun setReducedMotion(on: Boolean) = state.update { it.copy(reducedMotion = on) }
}

/** Replaces Dispatchers.Main so viewModelScope works in plain JVM tests. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
