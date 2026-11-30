package au.edu.jcu.ghostshift.data

import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.testing.FakeMissionAttemptDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressRepositoryTest {

    private val dao = FakeMissionAttemptDao()
    private var now = 10_000L
    private val repo = ProgressRepository(dao, Clock { now })

    @Test
    fun recordAttempt_storesDurationFromClock() = runTest {
        now = 70_000L
        repo.recordAttempt(MissionCatalog.CIPHER_ID, success = true, traceAtEnd = 20, hintsUsed = 1, startedAt = 10_000L)
        val row = dao.rows.value.single()
        assertEquals(60_000L, row.durationMillis)
        assertEquals(70_000L, row.finishedAt)
    }

    @Test
    fun completedMissionIds_onlyIncludesWins() = runTest {
        repo.recordAttempt(MissionCatalog.CIPHER_ID, success = false, traceAtEnd = 100, hintsUsed = 3, startedAt = 0)
        assertTrue(repo.completedMissionIds.first().isEmpty())
        repo.recordAttempt(MissionCatalog.CIPHER_ID, success = true, traceAtEnd = 15, hintsUsed = 0, startedAt = 0)
        assertEquals(setOf(MissionCatalog.CIPHER_ID), repo.completedMissionIds.first())
    }

    @Test
    fun resetProgress_clearsStats() = runTest {
        repo.recordAttempt(MissionCatalog.CIPHER_ID, success = true, traceAtEnd = 15, hintsUsed = 0, startedAt = 0)
        repo.resetProgress()
        assertEquals(0, repo.stats.first().totalAttempts)
    }
}
