package com.mostaqbalak.app.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

@Entity(tableName = "sentences")
data class SentenceEntity(
    @PrimaryKey val id: Int,
    val volume: Int,
    val categoryEn: String,
    val english: String,
    val arabicReference: String,
    val completed: Boolean = false
)

@Dao
interface SentenceDao {
    @Query("SELECT * FROM sentences ORDER BY id ASC")
    suspend fun getAll(): List<SentenceEntity>

    @Query("SELECT * FROM sentences WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): SentenceEntity?

    @Query("SELECT COUNT(*) FROM sentences WHERE completed = 1")
    suspend fun countCompleted(): Int

    @Query("UPDATE sentences SET completed = 1 WHERE id = :id")
    suspend fun markCompleted(id: Int)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<SentenceEntity>)
}
