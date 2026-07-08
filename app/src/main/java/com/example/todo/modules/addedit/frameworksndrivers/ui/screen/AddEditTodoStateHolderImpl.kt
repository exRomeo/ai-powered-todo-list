package com.example.todo.modules.addedit.frameworksndrivers.ui.screen

import com.example.todo.common.entity.models.Priority
import com.example.todo.modules.addedit.frameworksndrivers.ui.models.AddEditUiState
import com.example.todo.modules.addedit.interfaceadapters.port.AddEditTodoStateHolder
import com.example.todo.modules.addedit.interfaceadapters.port.events.AddEditTodoStateHolderEvents
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.Factory

@Factory(binds = [AddEditTodoStateHolder::class])
class AddEditTodoStateHolderImpl : AddEditTodoStateHolder {
    private val _state = MutableStateFlow(
        AddEditUiState(
            onTitleChange = { trySendEvent(AddEditTodoStateHolderEvents.TitleChanged(it)) },
            onDescriptionChange = { trySendEvent(AddEditTodoStateHolderEvents.DescriptionChanged(it)) },
            onPriorityChange = { trySendEvent(AddEditTodoStateHolderEvents.PriorityChanged(it)) },
            onCategoryChange = { trySendEvent(AddEditTodoStateHolderEvents.CategoryChanged(it)) },
            onColorChange = { trySendEvent(AddEditTodoStateHolderEvents.ColorChanged(it)) },
            onDueDateChange = { trySendEvent(AddEditTodoStateHolderEvents.DueDateChanged(it)) },
            onSave = { trySendEvent(AddEditTodoStateHolderEvents.SaveClicked) },
            onBack = { trySendEvent(AddEditTodoStateHolderEvents.BackClicked) }
        )
    )
    override val state: StateFlow<AddEditUiState> = _state.asStateFlow()

    private val _eventChannel = Channel<AddEditTodoStateHolderEvents>(Channel.BUFFERED)
    override val events: Flow<AddEditTodoStateHolderEvents> = _eventChannel.receiveAsFlow()

    private fun trySendEvent(event: AddEditTodoStateHolderEvents) {
        _eventChannel.trySend(event)
    }

    override fun setLoading() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
    }

    override fun setError(message: String) {
        _state.update { it.copy(isLoading = false, errorMessage = message) }
    }

    override fun updateFields(
        title: String?,
        description: String?,
        priority: Priority?,
        category: String?,
        colorCode: String?,
        dueDate: Long?,
        isSaved: Boolean?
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
