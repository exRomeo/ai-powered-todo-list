package com.example.todo.common.usecase.port

import com.example.todo.common.entity.TodoItem
import kotlinx.coroutines.flow.Flow

interface TodoPort {
    fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>>
    suspend fun getTodoById(id: String): Result<TodoItem>
    suspend fun saveTodo(todo: TodoItem): Result<Unit>
    suspend fun deleteTodo(id: String): Result<Unit>
    suspend fun syncOfflineDeletions(): Result<Unit>
    suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit>
}
