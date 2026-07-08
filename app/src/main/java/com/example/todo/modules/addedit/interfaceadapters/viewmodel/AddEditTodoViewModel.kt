package com.example.todo.modules.addedit.interfaceadapters.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.modules.addedit.frameworksndrivers.ui.models.AddEditUiState
import com.example.todo.modules.addedit.interfaceadapters.port.AddEditTodoStateHolder
import com.example.todo.modules.addedit.interfaceadapters.port.events.AddEditTodoStateHolderEvents
import com.example.todo.modules.addedit.interfaceadapters.viewmodel.events.AddEditTodoViewModelEvents
import com.example.todo.common.entity.TodoItem
import com.example.todo.common.usecase.AddTodoUseCase
import com.example.todo.common.usecase.GetTodoByIdUseCase
import com.example.todo.common.usecase.UpdateTodoUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class AddEditTodoViewModel(
    @InjectedParam private val todoId: String?,
    private val stateHolder: AddEditTodoStateHolder,
    private val addTodoUseCase: AddTodoUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val getTodoByIdUseCase: GetTodoByIdUseCase
) : ViewModel() {

    val state: StateFlow<AddEditUiState> = stateHolder.state

    private val _navEvents = Channel<AddEditTodoViewModelEvents>(Channel.UNLIMITED)
    val navEvents: Flow<AddEditTodoViewModelEvents> = _navEvents.receiveAsFlow()

    private var currentTodoId: String? = todoId
    private var originalTodo: TodoItem? = null

    init {
        observeEvents()
        if (todoId != null) {
            loadTodo(todoId)
        }
    }

    fun loadTodo(id: String?) {
        if (id == null) return
        currentTodoId = id
        viewModelScope.launch {
            stateHolder.setLoading()
            val result = getTodoByIdUseCase(id)
            val item = result.getOrNull()
            if (item != null) {
                originalTodo = item
                stateHolder.updateFields(
                    title = item.title,
                    description = item.description,
                    priority = item.priority,
                    category = item.category,
                    colorCode = item.colorCode,
                    dueDate = item.dueDate
                )
            } else {
                stateHolder.setError(result.exceptionOrNull()?.message ?: "Todo not found")
            }
        }
    }

    private fun observeEvents() {
        viewModelScope.launch {
            stateHolder.events.collect { event ->
                when (event) {
                    is AddEditTodoStateHolderEvents.BackClicked -> {
                        _navEvents.trySend(AddEditTodoViewModelEvents.NavigateUp)
                    }
                    is AddEditTodoStateHolderEvents.CategoryChanged -> {
                        stateHolder.updateFields(category = event.category)
                    }
                    is AddEditTodoStateHolderEvents.ColorChanged -> {
                        stateHolder.updateFields(colorCode = event.colorCode)
                    }
                    is AddEditTodoStateHolderEvents.DescriptionChanged -> {
                        stateHolder.updateFields(description = event.description)
                    }
                    is AddEditTodoStateHolderEvents.DueDateChanged -> {
                        stateHolder.updateFields(dueDate = event.dueDate)
                    }
                    is AddEditTodoStateHolderEvents.PriorityChanged -> {
                        stateHolder.updateFields(priority = event.priority)
                    }
                    is AddEditTodoStateHolderEvents.TitleChanged -> {
                        stateHolder.updateFields(title = event.title)
                    }
                    is AddEditTodoStateHolderEvents.SaveClicked -> {
                        saveTodo()
                    }
                }
            }
        }
    }

    private fun saveTodo() = viewModelScope.launch {
        val currentState = state.value
        if (currentState.title.isBlank()) {
            stateHolder.setError("Title cannot be blank")
            return@launch
        }
        stateHolder.setLoading()
        val result = if (currentTodoId == null) {
            addTodoUseCase(
                title = currentState.title,
                description = currentState.description,
                priority = currentState.priority,
                category = currentState.category,
                colorCode = currentState.colorCode,
                dueDate = currentState.dueDate
            )
        } else {
            val orig = originalTodo
            if (orig != null) {
                updateTodoUseCase(
                    orig.copy(
                        title = currentState.title,
                        description = currentState.description,
                        priority = currentState.priority,
                        category = currentState.category,
                        colorCode = currentState.colorCode,
                        dueDate = currentState.dueDate
                    )
                )
            } else {
                Result.failure(IllegalStateException("Original todo not found"))
            }
        }

        if (result.isSuccess) {
            stateHolder.updateFields(isSaved = true)
            _navEvents.trySend(AddEditTodoViewModelEvents.NavigateUp)
        } else {
            val message = result.exceptionOrNull()?.message ?: "Failed to save"
            stateHolder.setError(message)
            _navEvents.trySend(AddEditTodoViewModelEvents.ShowToast(message))
        }
    }
}
