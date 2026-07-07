package com.example.todo.frameworksndrivers.ui.model

data class TodoListUiState(
    val isLoading: Boolean = true,
    val todos: List<TodoUiModel> = emptyList(),
    val errorMessage: String? = null,
    val onAddClick: () -> Unit = {},
    val onRefresh: () -> Unit = {}
)
