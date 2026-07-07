package com.example.todo.interfaceadapters.port

import com.example.todo.entity.TodoItem

interface TodoRemoteSource {
    suspend fun pushTodo(todo: TodoItem): Result<Unit>
    suspend fun deleteRemoteTodo(id: String): Result<Unit>
    suspend fun fetchRemoteTodos(ownerDeviceId: String): Result<List<TodoItem>>
}
