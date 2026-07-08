package com.example.todo.frameworksndrivers.remote.source

import com.example.todo.entity.TodoItem
import com.example.todo.frameworksndrivers.remote.firestore.FirestoreService
import com.example.todo.interfaceadapters.mapper.toDomain
import com.example.todo.interfaceadapters.mapper.toDto
import com.example.todo.interfaceadapters.port.TodoRemoteSource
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
