package com.example.todo.frameworksndrivers.local.source

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.local.room.PendingDeletionDao
import com.example.todo.frameworksndrivers.local.room.TodoDao
import com.example.todo.frameworksndrivers.models.PendingDeletionEntity
import com.example.todo.frameworksndrivers.models.TodoRoomEntity
import com.example.todo.interfaceadapters.port.TodoLocalSource
import org.koin.core.annotation.Single
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Single(binds = [TodoLocalSource::class])
class TodoLocalSourceImpl(
    private val todoDao: TodoDao,
    private val pendingDao: PendingDeletionDao
) : TodoLocalSource {

    override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> {
        return todoDao.observeTodosByDevice(ownerDeviceId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getTodoById(id: String): TodoItem? {
        return todoDao.getTodoById(id)?.toDomain()
    }

    override suspend fun upsertTodo(todo: TodoItem) {
        todoDao.upsertTodo(todo.toRoomEntity())
    }

    override suspend fun deleteTodo(id: String) {
        todoDao.deleteTodoById(id)
        pendingDao.insertPending(PendingDeletionEntity(id, System.currentTimeMillis()))
    }

    override suspend fun getPendingDeletionIds(): List<String> {
        return pendingDao.getPendingIds()
    }

    override suspend fun clearPendingDeletion(id: String) {
        pendingDao.deletePending(id)
    }

    private fun TodoRoomEntity.toDomain() = TodoItem(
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

    private fun TodoItem.toRoomEntity() = TodoRoomEntity(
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
