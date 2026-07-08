package com.example.todo.common.interfaceadapters.gateway

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.interfaceadapters.port.TodoLocalSource
import com.example.todo.common.interfaceadapters.port.TodoRemoteSource
import com.example.todo.common.usecase.port.TodoPort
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

    override suspend fun getTodoById(id: String): Result<TodoItem> {
        return runCatching {
            val item = localSource.getTodoById(id)
            if (item != null) item else throw NoSuchElementException("Todo with id $id not found")
        }
    }

    override suspend fun saveTodo(todo: TodoItem): Result<Unit> {
        return runCatching {
            localSource.upsertTodo(todo)
            remoteSource.pushTodo(todo) // Silently fails if offline
        }
    }

    override suspend fun deleteTodo(id: String): Result<Unit> {
        return runCatching {
            localSource.deleteTodo(id)
            val remoteRes = remoteSource.deleteRemoteTodo(id)
            if (remoteRes.isSuccess) {
                localSource.clearPendingDeletion(id)
            }
        }
    }

    override suspend fun syncOfflineDeletions(): Result<Unit> {
        return runCatching {
            val pendingIds = localSource.getPendingDeletionIds()
            for (id in pendingIds) {
                val res = remoteSource.deleteRemoteTodo(id)
                if (res.isSuccess) {
                    localSource.clearPendingDeletion(id)
                }
            }
        }
    }

    override suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit> {
        return runCatching {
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
        }
    }
}
