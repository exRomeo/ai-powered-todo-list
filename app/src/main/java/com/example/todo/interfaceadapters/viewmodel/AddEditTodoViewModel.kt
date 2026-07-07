package com.example.todo.interfaceadapters.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.frameworksndrivers.ui.AddEditStateHolderImpl
import com.example.todo.frameworksndrivers.ui.model.AddEditUiState
import com.example.todo.interfaceadapters.viewmodel.event.AddEditTodoEvent
import com.example.todo.usecase.AddTodoUseCase
import com.example.todo.usecase.UpdateTodoUseCase
import com.example.todo.usecase.port.TodoPort
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

sealed interface AddEditNavigationEvent {
    data object NavigateBack : AddEditNavigationEvent
}

@KoinViewModel
class AddEditTodoViewModel(
    @InjectedParam private val todoId: String?,
    private val stateHolder: AddEditStateHolderImpl,
    private val addTodoUseCase: AddTodoUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val todoPort: TodoPort
) : ViewModel() {

    val state: StateFlow<AddEditUiState> = stateHolder.state

    private val _navEvents = Channel<AddEditNavigationEvent>(Channel.BUFFERED)
    val navEvents: Flow<AddEditNavigationEvent> = _navEvents.receiveAsFlow()

    private var currentTodoId: String? = todoId
    private var originalTodo: com.example.todo.entity.TodoItem? = null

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
            val item = todoPort.getTodoById(id)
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
            }
        }
    }

    private fun observeEvents() {
        viewModelScope.launch {
            stateHolder.events.collect { event ->
                when (event) {
                    is AddEditTodoEvent.BackClicked -> {
                        _navEvents.trySend(AddEditNavigationEvent.NavigateBack)
                    }
                    is AddEditTodoEvent.CategoryChanged -> {
                        stateHolder.updateFields(category = event.category)
                    }
                    is AddEditTodoEvent.ColorChanged -> {
                        stateHolder.updateFields(colorCode = event.colorCode)
                    }
                    is AddEditTodoEvent.DescriptionChanged -> {
                        stateHolder.updateFields(description = event.description)
                    }
                    is AddEditTodoEvent.DueDateChanged -> {
                        stateHolder.updateFields(dueDate = event.dueDate)
                    }
                    is AddEditTodoEvent.PriorityChanged -> {
                        stateHolder.updateFields(priority = event.priority)
                    }
                    is AddEditTodoEvent.TitleChanged -> {
                        stateHolder.updateFields(title = event.title)
                    }
                    is AddEditTodoEvent.SaveClicked -> {
                        saveTodo()
                    }
                }
            }
        }
    }

    private suspend fun saveTodo() {
        val currentState = state.value
        if (currentState.title.isBlank()) {
            stateHolder.setError("Title cannot be blank")
            return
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
            _navEvents.trySend(AddEditNavigationEvent.NavigateBack)
        } else {
            stateHolder.setError(result.exceptionOrNull()?.message ?: "Failed to save")
        }
    }
}
