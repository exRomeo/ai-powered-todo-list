package com.example.todo.modules.todolist.frameworksndrivers.ui.screen

import com.example.todo.common.entity.TodoItem
import com.example.todo.modules.todolist.frameworksndrivers.ui.models.TodoListUiState
import com.example.todo.modules.todolist.frameworksndrivers.ui.models.TodoUiModel
import com.example.todo.modules.todolist.interfaceadapters.port.TodoListStateHolder
import com.example.todo.modules.todolist.interfaceadapters.port.events.TodoListStateHolderEvents
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.Factory

@Factory(binds = [TodoListStateHolder::class])
class TodoListStateHolderImpl : TodoListStateHolder {
    private val _state = MutableStateFlow(
        TodoListUiState(
            onAddClick = { trySendEvent(TodoListStateHolderEvents.AddTodoClick) },
            onRefresh = { trySendEvent(TodoListStateHolderEvents.RefreshSync) }
        )
    )
    override val state: StateFlow<TodoListUiState> = _state.asStateFlow()

    private val _eventChannel = Channel<TodoListStateHolderEvents>(Channel.UNLIMITED)
    override val events: Flow<TodoListStateHolderEvents> = _eventChannel.receiveAsFlow()

    private fun trySendEvent(event: TodoListStateHolderEvents) {
        _eventChannel.trySend(event)
    }

    override fun setLoading() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
    }

    override fun setError(message: String) {
        _state.update { it.copy(isLoading = false, errorMessage = message) }
    }

    override fun buildUiModels(items: List<TodoItem>) {
        val models = items.map { item ->
            TodoUiModel(
                id = item.id,
                title = item.title,
                description = item.description,
                isCompleted = item.isCompleted,
                priority = item.priority,
                category = item.category,
                colorCode = item.colorCode,
                dueDate = item.dueDate,
                onToggleComplete = { trySendEvent(TodoListStateHolderEvents.ToggleComplete(item.id)) },
                onDelete = { trySendEvent(TodoListStateHolderEvents.DeleteTodo(item.id)) },
                onEdit = { trySendEvent(TodoListStateHolderEvents.EditTodo(item.id)) }
            )
        }
        _state.update {
            it.copy(
                isLoading = false,
                todos = models,
                errorMessage = null,
                onAddClick = { trySendEvent(TodoListStateHolderEvents.AddTodoClick) },
                onRefresh = { trySendEvent(TodoListStateHolderEvents.RefreshSync) }
            )
        }
    }
}
