package com.example.todo.modules.todolist.interfaceadapters.port

import com.example.todo.common.entity.TodoItem
import com.example.todo.modules.todolist.frameworksndrivers.ui.models.TodoListUiState
import com.example.todo.modules.todolist.interfaceadapters.port.events.TodoListStateHolderEvents
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface TodoListStateHolder {
    val state: StateFlow<TodoListUiState>
    val events: Flow<TodoListStateHolderEvents>

    fun setLoading()
    fun setError(message: String)
    fun buildUiModels(items: List<TodoItem>)
}
