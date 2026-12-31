package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReelProjectDao {
    @Query("SELECT * FROM reel_projects ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ReelProjectEntity>>

    @Query("SELECT * FROM reel_projects WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ReelProjectEntity?>

    @Query("SELECT * FROM reel_projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ReelProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ReelProjectEntity): Long

    @Update
    suspend fun update(entity: ReelProjectEntity)

    @Query("UPDATE reel_projects SET title = :newTitle, updatedAt = :updatedAt WHERE id = :id")
    suspend fun renameById(id: Long, newTitle: String, updatedAt: Long)

    @Query("DELETE FROM reel_projects WHERE id = :id")
    suspend fun deleteById(id: Long)
}
