package com.example.todo.modules.todolist.frameworksndrivers.ui.models

data class TodoListUiState(
    val isLoading: Boolean = true,
    val todos: List<TodoUiModel> = emptyList(),
    val errorMessage: String? = null,
    val onAddClick: () -> Unit = {},
    val onRefresh: () -> Unit = {}
)
