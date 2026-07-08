package com.example.todo.modules.todolist.interfaceadapters.viewmodel.events

sealed interface TodoListViewModelEvents {
    data object OpenAddTodo : TodoListViewModelEvents
    data class OpenEditTodo(val todoId: String) : TodoListViewModelEvents
    data class ShowToast(val message: String) : TodoListViewModelEvents
}
