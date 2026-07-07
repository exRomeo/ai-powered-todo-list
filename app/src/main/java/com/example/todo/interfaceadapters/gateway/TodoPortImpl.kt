package com.example.todo.interfaceadapters.gateway

import com.example.todo.entity.TodoItem
import com.example.todo.interfaceadapters.port.TodoLocalSource
import com.example.todo.interfaceadapters.port.TodoRemoteSource
import com.example.todo.usecase.port.TodoPort
import org.koin.core.annotation.Single
import kotlinx.coroutines.flow.Flow

@Single(binds = [TodoPort::class])
class TodoPortImpl(
    private val localSource: TodoLocalSource,
    private val remoteSource: TodoRemoteSource
) : TodoPort {
    override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> {
        return localSource.observeTodos(ownerDeviceId)
    }

    override suspend fun getTodoById(id: String): TodoItem? {
        return localSource.getTodoById(id)
    }

    override suspend fun saveTodo(todo: TodoItem): Result<Unit> {
        return try {
            localSource.upsertTodo(todo)
            remoteSource.pushTodo(todo) // Silently fails if offline
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTodo(id: String): Result<Unit> {
        return try {
            localSource.deleteTodo(id)
            val remoteRes = remoteSource.deleteRemoteTodo(id)
            if (remoteRes.isSuccess) {
                localSource.clearPendingDeletion(id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOfflineDeletions(): Result<Unit> {
        return try {
            val pendingIds = localSource.getPendingDeletionIds()
            for (id in pendingIds) {
                val res = remoteSource.deleteRemoteTodo(id)
                if (res.isSuccess) {
                    localSource.clearPendingDeletion(id)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit> {
        return try {
            val remoteRes = remoteSource.fetchRemoteTodos(ownerDeviceId)
            if (remoteRes.isSuccess) {
                val remoteList = remoteRes.getOrDefault(emptyList())
                for (remoteItem in remoteList) {
                    val localItem = localSource.getTodoById(remoteItem.id)
                    if (localItem == null || remoteItem.updatedAt > localItem.updatedAt) {
                        localSource.upsertTodo(remoteItem)
                    } else if (localItem.updatedAt > remoteItem.updatedAt) {
                        remoteSource.pushTodo(localItem)
                    }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
