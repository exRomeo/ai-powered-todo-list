package com.example.todo.modules.addedit.interfaceadapters.viewmodel.events

sealed interface AddEditTodoViewModelEvents {
    data object NavigateUp : AddEditTodoViewModelEvents
    data class ShowToast(val message: String) : AddEditTodoViewModelEvents
}
