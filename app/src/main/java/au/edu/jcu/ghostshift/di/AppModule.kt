package au.edu.jcu.ghostshift.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import au.edu.jcu.ghostshift.data.DataStoreSettingsRepository
import au.edu.jcu.ghostshift.data.PasswordCheckRepository
import au.edu.jcu.ghostshift.data.PwnedPasswordCheckRepository
import au.edu.jcu.ghostshift.data.SettingsRepository
import au.edu.jcu.ghostshift.data.local.GhostShiftDatabase
import au.edu.jcu.ghostshift.data.local.MissionAttemptDao
import au.edu.jcu.ghostshift.data.remote.PwnedPasswordsApi
import au.edu.jcu.ghostshift.domain.Clock
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GhostShiftDatabase =
        Room.databaseBuilder(context, GhostShiftDatabase::class.java, "ghostshift.db").build()

    @Provides
    fun provideMissionAttemptDao(db: GhostShiftDatabase): MissionAttemptDao = db.missionAttemptDao()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.settingsDataStore

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "GhostShift-EducationApp")
                    .build()
            )
        }
        .build()

    @Provides
    @Singleton
    fun providePwnedPasswordsApi(client: OkHttpClient): PwnedPasswordsApi = Retrofit.Builder()
        .baseUrl(PwnedPasswordsApi.BASE_URL)
        .client(client)
        .build()
        .create(PwnedPasswordsApi::class.java)

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    fun provideClock(): Clock = Clock { System.currentTimeMillis() }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {

    @Binds
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindPasswordCheckRepository(impl: PwnedPasswordCheckRepository): PasswordCheckRepository
}
