package com.example.todo.interfaceadapters.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.entity.TodoItem
import com.example.todo.frameworksndrivers.ui.TodoListStateHolderImpl
import com.example.todo.frameworksndrivers.ui.model.TodoListUiState
import com.example.todo.interfaceadapters.viewmodel.event.TodoListEvent
import com.example.todo.usecase.DeleteTodoUseCase
import com.example.todo.usecase.GetTodosUseCase
import com.example.todo.usecase.SyncTodosUseCase
import com.example.todo.usecase.UpdateTodoUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

sealed interface TodoListNavigationEvent {
    data object NavigateToAdd : TodoListNavigationEvent
    data class NavigateToEdit(val id: String) : TodoListNavigationEvent
}

@KoinViewModel
class TodoListViewModel(
    private val stateHolder: TodoListStateHolderImpl,
    private val getTodosUseCase: GetTodosUseCase,
    private val deleteTodoUseCase: DeleteTodoUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val syncTodosUseCase: SyncTodosUseCase
) : ViewModel() {

    val state: StateFlow<TodoListUiState> = stateHolder.state

    private val _navEvents = Channel<TodoListNavigationEvent>(Channel.UNLIMITED)
    val navEvents: Flow<TodoListNavigationEvent> = _navEvents.receiveAsFlow()

    private var currentTodos = listOf<TodoItem>()

    init {
        observeTodos()
        sync()
        observeEvents()
    }

    private fun observeTodos() {
        viewModelScope.launch {
            stateHolder.setLoading()
            getTodosUseCase().collect { items ->
                currentTodos = items
                stateHolder.buildUiModels(items)
            }
        }
    }

    private fun sync() {
        viewModelScope.launch {
            syncTodosUseCase()
        }
    }

    private fun observeEvents() {
        viewModelScope.launch {
            stateHolder.events.collect { event ->
                when (event) {
                    is TodoListEvent.AddTodoClick -> {
                        _navEvents.trySend(TodoListNavigationEvent.NavigateToAdd)
                    }
                    is TodoListEvent.DeleteTodo -> {
                        deleteTodoUseCase(event.id)
                    }
                    is TodoListEvent.EditTodo -> {
                        _navEvents.trySend(TodoListNavigationEvent.NavigateToEdit(event.id))
                    }
                    is TodoListEvent.RefreshSync -> {
                        sync()
                    }
                    is TodoListEvent.ToggleComplete -> {
                        val item = currentTodos.find { it.id == event.id }
                        if (item != null) {
                            updateTodoUseCase(item.copy(isCompleted = !item.isCompleted))
                        }
                    }
                }
            }
        }
    }
}
