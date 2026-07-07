package com.example.todo.interfaceadapters.viewmodel.event

import com.example.todo.entity.models.Priority

sealed interface AddEditTodoEvent {
    data class TitleChanged(val title: String) : AddEditTodoEvent
    data class DescriptionChanged(val description: String) : AddEditTodoEvent
    data class PriorityChanged(val priority: Priority) : AddEditTodoEvent
    data class CategoryChanged(val category: String) : AddEditTodoEvent
    data class ColorChanged(val colorCode: String) : AddEditTodoEvent
    data class DueDateChanged(val dueDate: Long?) : AddEditTodoEvent
    data object SaveClicked : AddEditTodoEvent
    data object BackClicked : AddEditTodoEvent
}
