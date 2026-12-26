package com.example.data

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

@Entity(tableName = "bookmarked_topics")
data class BookmarkedTopicEntity(
    @PrimaryKey val topicId: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_qa")
data class SavedQaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val question: String,
    val answer: String,
    val mode: String = "QA",
    val subtitle: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_research")
data class CachedResearchEntity(
    @PrimaryKey val cacheKey: String,
    val payload: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface AlHaqqDao {
    @Query("SELECT topicId FROM bookmarked_topics ORDER BY bookmarkedAt DESC")
    fun observeBookmarkedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun bookmarkTopic(entity: BookmarkedTopicEntity)

    @Query("DELETE FROM bookmarked_topics WHERE topicId = :topicId")
    suspend fun removeBookmark(topicId: String)

    @Query("SELECT * FROM saved_qa ORDER BY createdAt DESC")
    fun observeSavedQa(): Flow<List<SavedQaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveQa(entity: SavedQaEntity): Long

    @Query("DELETE FROM saved_qa WHERE id = :id")
    suspend fun deleteSavedQa(id: Long)

    @Query("SELECT payload FROM cached_research WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getCachedResearch(cacheKey: String): String?

    @Query("SELECT * FROM cached_research ORDER BY updatedAt DESC LIMIT 600")
    suspend fun getAllCachedResearch(): List<CachedResearchEntity>

    @Query("SELECT * FROM cached_research WHERE cacheKey LIKE :prefix ORDER BY cacheKey ASC")
    suspend fun getCachedEntriesWithPrefix(prefix: String): List<CachedResearchEntity>

    @Query("SELECT COUNT(*) FROM cached_research")
    fun observeCachedResearchCount(): Flow<Int>

    @Query("SELECT cacheKey FROM cached_research WHERE cacheKey LIKE :prefix")
    suspend fun getCachedKeysWithPrefix(prefix: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putCachedResearch(entity: CachedResearchEntity)

    @Query("DELETE FROM cached_research WHERE cacheKey = :cacheKey")
    suspend fun deleteCachedResearch(cacheKey: String)
}

@Database(
    entities = [BookmarkedTopicEntity::class, SavedQaEntity::class, CachedResearchEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AlHaqqDatabase : RoomDatabase() {
    abstract fun alHaqqDao(): AlHaqqDao

    companion object {
        @Volatile
        private var INSTANCE: AlHaqqDatabase? = null

        fun getInstance(context: Context): AlHaqqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlHaqqDatabase::class.java,
                    "alhaqq_studio.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
