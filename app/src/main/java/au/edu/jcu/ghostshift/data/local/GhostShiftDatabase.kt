package au.edu.jcu.ghostshift.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MissionAttemptEntity::class], version = 1, exportSchema = true)
abstract class GhostShiftDatabase : RoomDatabase() {
    abstract fun missionAttemptDao(): MissionAttemptDao
}
