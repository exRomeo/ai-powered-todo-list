package com.example.todo.modules.addedit.interfaceadapters.port

import com.example.todo.common.entity.models.Priority
import com.example.todo.modules.addedit.frameworksndrivers.ui.models.AddEditUiState
import com.example.todo.modules.addedit.interfaceadapters.port.events.AddEditTodoStateHolderEvents
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AddEditTodoStateHolder {
    val state: StateFlow<AddEditUiState>
    val events: Flow<AddEditTodoStateHolderEvents>

    fun setLoading()
    fun setError(message: String)
    fun updateFields(
        title: String? = null,
        description: String? = null,
        priority: Priority? = null,
        category: String? = null,
        colorCode: String? = null,
        dueDate: Long? = null,
        isSaved: Boolean? = null
    )
}
