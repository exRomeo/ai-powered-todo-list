package com.example.todo.frameworksndrivers.remote.source

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.models.TodoFirestoreDto
import com.example.todo.frameworksndrivers.remote.firestore.FirestoreService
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

    private fun TodoFirestoreDto.toDomain() = TodoItem(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        updatedAt = updatedAt,
        ownerDeviceId = ownerDeviceId,
        dueDate = dueDate,
        priority = try { Priority.valueOf(priority) } catch (e: Exception) { Priority.MEDIUM },
        category = category,
        colorCode = colorCode
    )

    private fun TodoItem.toDto() = TodoFirestoreDto(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        updatedAt = updatedAt,
        ownerDeviceId = ownerDeviceId,
        dueDate = dueDate,
        priority = priority.name,
        category = category,
        colorCode = colorCode
    )
}
