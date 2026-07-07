package com.example.todo.frameworksndrivers.ui

import com.example.todo.entity.TodoItem
import com.example.todo.frameworksndrivers.ui.model.AddEditUiState
import com.example.todo.frameworksndrivers.ui.model.TodoListUiState
import com.example.todo.frameworksndrivers.ui.model.TodoUiModel
import com.example.todo.interfaceadapters.port.TodoStateHolder
import com.example.todo.interfaceadapters.viewmodel.event.AddEditTodoEvent
import com.example.todo.interfaceadapters.viewmodel.event.TodoListEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.Factory

@Factory
class TodoListStateHolderImpl : TodoStateHolder<TodoListUiState, TodoListEvent> {
    private val _state = MutableStateFlow(
        TodoListUiState(
            onAddClick = { trySendEvent(TodoListEvent.AddTodoClick) },
            onRefresh = { trySendEvent(TodoListEvent.RefreshSync) }
        )
    )
    override val state: StateFlow<TodoListUiState> = _state.asStateFlow()

    private val _eventChannel = Channel<TodoListEvent>(Channel.UNLIMITED)
    override val events: Flow<TodoListEvent> = _eventChannel.receiveAsFlow()

    private fun trySendEvent(event: TodoListEvent) {
        _eventChannel.trySend(event)
    }

    override fun setLoading() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
    }

    override fun setContent(contentState: TodoListUiState) {
        _state.value = contentState
    }

    override fun setError(message: String) {
        _state.update { it.copy(isLoading = false, errorMessage = message) }
    }

    fun buildUiModels(items: List<TodoItem>) {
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
                onToggleComplete = { trySendEvent(TodoListEvent.ToggleComplete(item.id)) },
                onDelete = { trySendEvent(TodoListEvent.DeleteTodo(item.id)) },
                onEdit = { trySendEvent(TodoListEvent.EditTodo(item.id)) }
            )
        }
        _state.update {
            it.copy(
                isLoading = false,
                todos = models,
                errorMessage = null,
                onAddClick = { trySendEvent(TodoListEvent.AddTodoClick) },
                onRefresh = { trySendEvent(TodoListEvent.RefreshSync) }
            )
        }
    }
}

@Factory
class AddEditStateHolderImpl : TodoStateHolder<AddEditUiState, AddEditTodoEvent> {
    private val _state = MutableStateFlow(
        AddEditUiState(
            onTitleChange = { trySendEvent(AddEditTodoEvent.TitleChanged(it)) },
            onDescriptionChange = { trySendEvent(AddEditTodoEvent.DescriptionChanged(it)) },
            onPriorityChange = { trySendEvent(AddEditTodoEvent.PriorityChanged(it)) },
            onCategoryChange = { trySendEvent(AddEditTodoEvent.CategoryChanged(it)) },
            onColorChange = { trySendEvent(AddEditTodoEvent.ColorChanged(it)) },
            onDueDateChange = { trySendEvent(AddEditTodoEvent.DueDateChanged(it)) },
            onSave = { trySendEvent(AddEditTodoEvent.SaveClicked) },
            onBack = { trySendEvent(AddEditTodoEvent.BackClicked) }
        )
    )
    override val state: StateFlow<AddEditUiState> = _state.asStateFlow()

    private val _eventChannel = Channel<AddEditTodoEvent>(Channel.BUFFERED)
    override val events: Flow<AddEditTodoEvent> = _eventChannel.receiveAsFlow()

    private fun trySendEvent(event: AddEditTodoEvent) {
        _eventChannel.trySend(event)
    }

    override fun setLoading() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
    }

    override fun setContent(contentState: AddEditUiState) {
        _state.value = contentState
    }

    override fun setError(message: String) {
        _state.update { it.copy(isLoading = false, errorMessage = message) }
    }

    fun updateFields(
        title: String? = null,
        description: String? = null,
        priority: com.example.todo.entity.models.Priority? = null,
        category: String? = null,
        colorCode: String? = null,
        dueDate: Long? = null,
        isSaved: Boolean? = null
    ) {
        _state.update { current ->
            current.copy(
                title = title ?: current.title,
                description = description ?: current.description,
                priority = priority ?: current.priority,
                category = category ?: current.category,
                colorCode = colorCode ?: current.colorCode,
                dueDate = dueDate ?: current.dueDate,
                isSaved = isSaved ?: current.isSaved
            )
        }
    }
}
