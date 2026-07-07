package com.example.todo.interfaceadapters.viewmodel.event

sealed interface TodoListEvent {
    data class ToggleComplete(val id: String) : TodoListEvent
    data class DeleteTodo(val id: String) : TodoListEvent
    data class EditTodo(val id: String) : TodoListEvent
    data object AddTodoClick : TodoListEvent
    data object RefreshSync : TodoListEvent
}
