package com.example.todo.common.frameworksndrivers.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.todo.common.frameworksndrivers.models.PendingDeletionEntity

@Dao
interface PendingDeletionDao {
    @Query("SELECT todoId FROM pending_deletions")
    suspend fun getPendingIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPending(entity: PendingDeletionEntity)

    @Query("DELETE FROM pending_deletions WHERE todoId = :id")
    suspend fun deletePending(id: String)
}
