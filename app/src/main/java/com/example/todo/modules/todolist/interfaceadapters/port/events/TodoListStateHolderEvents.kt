package com.example.todo.modules.todolist.interfaceadapters.port.events

sealed interface TodoListStateHolderEvents {
    data object AddTodoClick : TodoListStateHolderEvents
    data class EditTodo(val id: String) : TodoListStateHolderEvents
    data class ToggleComplete(val id: String) : TodoListStateHolderEvents
    data class DeleteTodo(val id: String) : TodoListStateHolderEvents
    data object RefreshSync : TodoListStateHolderEvents
}
