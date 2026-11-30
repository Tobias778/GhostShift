package au.edu.jcu.ghostshift.data

import au.edu.jcu.ghostshift.data.remote.PwnedPasswordsApi
import au.edu.jcu.ghostshift.di.IoDispatcher
import au.edu.jcu.ghostshift.domain.PwnedPasswords
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface PasswordCheckRepository {
    /** How many times the password appears in known breaches (0 = not found). */
    suspend fun timesBreached(password: String): Result<Int>
}

@Singleton
class PwnedPasswordCheckRepository @Inject constructor(
    private val api: PwnedPasswordsApi,
    @IoDispatcher private val io: CoroutineDispatcher,
) : PasswordCheckRepository {

    override suspend fun timesBreached(password: String): Result<Int> = withContext(io) {
        runCatching {
            val (prefix, suffix) = PwnedPasswords.split(PwnedPasswords.sha1Hex(password))
            // Only the 5-character prefix is sent over the network.
            val body = api.range(prefix).use { it.string() }
            PwnedPasswords.countFor(body, suffix)
        }
    }
}
