package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_tips")
data class CachedTipEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val priority: Int
)

@Entity(tableName = "cached_guides")
data class CachedGuideEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val category: String,
    val readTimeMinutes: Int
)

@Entity(tableName = "local_quiz_history")
data class LocalQuizHistoryEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val userId: String,
    val category: String,
    val score: Int,
    val totalQuestions: Int,
    val percentage: Int,
    val timestampMillis: Long
)

@Dao
interface CyberLocalDao {
    @Query("SELECT * FROM cached_tips ORDER BY priority ASC")
    fun observeTips(): Flow<List<CachedTipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTips(tips: List<CachedTipEntity>)

    @Query("SELECT * FROM cached_guides ORDER BY title ASC")
    fun observeGuides(): Flow<List<CachedGuideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuides(guides: List<CachedGuideEntity>)

    @Query("SELECT * FROM local_quiz_history WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeQuizHistory(userId: String): Flow<List<LocalQuizHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizHistory(entry: LocalQuizHistoryEntity)
}

@Database(
    entities = [CachedTipEntity::class, CachedGuideEntity::class, LocalQuizHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CyberRoomDatabase : RoomDatabase() {
    abstract fun cyberLocalDao(): CyberLocalDao

    companion object {
        @Volatile
        private var INSTANCE: CyberRoomDatabase? = null

        fun getInstance(context: Context): CyberRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CyberRoomDatabase::class.java,
                    "cyber_safety_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
