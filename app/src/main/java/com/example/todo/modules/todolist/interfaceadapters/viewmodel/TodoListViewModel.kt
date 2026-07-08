package com.example.todo.modules.todolist.interfaceadapters.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.common.entity.TodoItem
import com.example.todo.modules.todolist.frameworksndrivers.ui.models.TodoListUiState
import com.example.todo.modules.todolist.interfaceadapters.port.TodoListStateHolder
import com.example.todo.modules.todolist.interfaceadapters.port.events.TodoListStateHolderEvents
import com.example.todo.modules.todolist.interfaceadapters.viewmodel.events.TodoListViewModelEvents
import com.example.todo.common.usecase.DeleteTodoUseCase
import com.example.todo.common.usecase.GetTodosUseCase
import com.example.todo.common.usecase.SyncTodosUseCase
import com.example.todo.common.usecase.UpdateTodoUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class TodoListViewModel(
    private val stateHolder: TodoListStateHolder,
    private val getTodosUseCase: GetTodosUseCase,
    private val deleteTodoUseCase: DeleteTodoUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val syncTodosUseCase: SyncTodosUseCase
) : ViewModel() {

    val state: StateFlow<TodoListUiState> = stateHolder.state

    private val _navEvents = Channel<TodoListViewModelEvents>(Channel.UNLIMITED)
    val navEvents: Flow<TodoListViewModelEvents> = _navEvents.receiveAsFlow()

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
                    is TodoListStateHolderEvents.AddTodoClick -> {
                        _navEvents.trySend(TodoListViewModelEvents.OpenAddTodo)
                    }
                    is TodoListStateHolderEvents.DeleteTodo -> {
                        deleteTodo(event.id)
                    }
                    is TodoListStateHolderEvents.EditTodo -> {
                        _navEvents.trySend(TodoListViewModelEvents.OpenEditTodo(event.id))
                    }
                    is TodoListStateHolderEvents.RefreshSync -> {
                        sync()
                    }
                    is TodoListStateHolderEvents.ToggleComplete -> {
                        toggleComplete(event.id)
                    }
                }
            }
        }
    }

    private fun deleteTodo(id: String) = viewModelScope.launch {
        val result = deleteTodoUseCase(id)
        if (result.isSuccess) {
            _navEvents.trySend(TodoListViewModelEvents.ShowToast("Todo deleted"))
        } else {
            _navEvents.trySend(
                TodoListViewModelEvents.ShowToast(
                    result.exceptionOrNull()?.message ?: "Failed to delete"
                )
            )
        }
    }

    private fun toggleComplete(id: String) = viewModelScope.launch {
        val item = currentTodos.find { it.id == id }
        if (item != null) {
            val result = updateTodoUseCase(item.copy(isCompleted = !item.isCompleted))
            if (result.isFailure) {
                _navEvents.trySend(
                    TodoListViewModelEvents.ShowToast(
                        result.exceptionOrNull()?.message ?: "Failed to update"
                    )
                )
            }
        }
    }
}
