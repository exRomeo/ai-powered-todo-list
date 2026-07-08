package com.example.todo.common.entity

import com.example.todo.common.entity.models.Priority

data class TodoItem(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val ownerDeviceId: String,
    val dueDate: Long? = null,
    val priority: Priority = Priority.MEDIUM,
    val category: String = "General",
    val colorCode: String = "#FF202124"
)
