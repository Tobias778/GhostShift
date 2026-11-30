package au.edu.jcu.ghostshift.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

/** https://haveibeenpwned.com/API/v3#PwnedPasswords — free, no API key needed. */
interface PwnedPasswordsApi {

    /** Add-Padding makes every response a similar size, so observers can't guess the prefix from it. */
    @Headers("Add-Padding: true")
    @GET("range/{prefix}")
    suspend fun range(@Path("prefix") hashPrefix: String): ResponseBody

    companion object {
        const val BASE_URL = "https://api.pwnedpasswords.com/"
    }
}
