package com.example.todo.common.frameworksndrivers.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_deletions")
data class PendingDeletionEntity(
    @PrimaryKey val todoId: String,
    val deletedAt: Long
)
