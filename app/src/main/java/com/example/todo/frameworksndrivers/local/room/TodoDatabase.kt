package com.example.todo.frameworksndrivers.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.todo.frameworksndrivers.models.PendingDeletionEntity
import com.example.todo.frameworksndrivers.models.TodoRoomEntity

@Database(
    entities = [TodoRoomEntity::class, PendingDeletionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TodoDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao
    abstract fun pendingDeletionDao(): PendingDeletionDao
}
