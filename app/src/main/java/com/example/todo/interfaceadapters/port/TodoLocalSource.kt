package com.example.todo.interfaceadapters.port

import com.example.todo.entity.TodoItem
import kotlinx.coroutines.flow.Flow

interface TodoLocalSource {
    fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>>
    suspend fun getTodoById(id: String): TodoItem?
    suspend fun upsertTodo(todo: TodoItem)
    suspend fun deleteTodo(id: String)
    suspend fun getPendingDeletionIds(): List<String>
    suspend fun clearPendingDeletion(id: String)
}
