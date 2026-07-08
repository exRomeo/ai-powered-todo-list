package com.example.todo.modules.addedit.interfaceadapters.port.events

import com.example.todo.common.entity.models.Priority

sealed interface AddEditTodoStateHolderEvents {
    data object BackClicked : AddEditTodoStateHolderEvents
    data class CategoryChanged(val category: String) : AddEditTodoStateHolderEvents
    data class ColorChanged(val colorCode: String) : AddEditTodoStateHolderEvents
    data class DescriptionChanged(val description: String) : AddEditTodoStateHolderEvents
    data class DueDateChanged(val dueDate: Long?) : AddEditTodoStateHolderEvents
    data class PriorityChanged(val priority: Priority) : AddEditTodoStateHolderEvents
    data class TitleChanged(val title: String) : AddEditTodoStateHolderEvents
    data object SaveClicked : AddEditTodoStateHolderEvents
}
