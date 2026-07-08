package com.example.todo.common.frameworksndrivers.remote.source

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.frameworksndrivers.remote.firestore.FirestoreService
import com.example.todo.common.interfaceadapters.mapper.toDomain
import com.example.todo.common.interfaceadapters.mapper.toDto
import com.example.todo.common.interfaceadapters.port.TodoRemoteSource
import org.koin.core.annotation.Single

@Single(binds = [TodoRemoteSource::class])
class TodoRemoteSourceImpl(
    private val firestoreService: FirestoreService
) : TodoRemoteSource {

    override suspend fun pushTodo(todo: TodoItem): Result<Unit> {
        return firestoreService.saveDocument(todo.toDto())
    }

    override suspend fun deleteRemoteTodo(id: String): Result<Unit> {
        return firestoreService.deleteDocument(id)
    }

    override suspend fun fetchRemoteTodos(ownerDeviceId: String): Result<List<TodoItem>> {
        return firestoreService.getDocumentsByDevice(ownerDeviceId).map { list ->
            list.map { it.toDomain() }
        }
    }
}
