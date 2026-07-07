package com.example.todo.frameworksndrivers.ui.model

import com.example.todo.entity.models.Priority

data class TodoUiModel(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val priority: Priority,
    val category: String,
    val colorCode: String,
    val dueDate: Long?,
    val onToggleComplete: () -> Unit,
    val onDelete: () -> Unit,
    val onEdit: () -> Unit
)
