package com.example.todo.modules.todolist.frameworksndrivers.ui.models

import com.example.todo.common.entity.models.Priority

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
