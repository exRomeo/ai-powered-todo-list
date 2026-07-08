package com.example.todo.common.frameworksndrivers.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "todos",
    indices = [Index(value = ["ownerDeviceId"]), Index(value = ["updatedAt"])]
)
data class TodoRoomEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val ownerDeviceId: String,
    val dueDate: Long?,
    val priority: String,
    val category: String,
    val colorCode: String
)
