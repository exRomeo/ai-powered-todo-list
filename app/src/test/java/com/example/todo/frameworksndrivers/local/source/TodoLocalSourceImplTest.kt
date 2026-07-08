package com.example.todo.frameworksndrivers.local.source

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.common.frameworksndrivers.local.room.PendingDeletionDao
import com.example.todo.common.frameworksndrivers.local.room.TodoDao
import com.example.todo.common.frameworksndrivers.models.PendingDeletionEntity
import com.example.todo.common.frameworksndrivers.models.TodoRoomEntity
import com.example.todo.common.frameworksndrivers.local.source.TodoLocalSourceImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TodoLocalSourceImplTest {
    class FakeTodoDao : TodoDao {
        val entities = mutableListOf<TodoRoomEntity>()
        override fun observeTodosByDevice(deviceId: String): Flow<List<TodoRoomEntity>> = flowOf(entities)
        override suspend fun getTodoById(id: String): TodoRoomEntity? = entities.find { it.id == id }
        override suspend fun upsertTodo(entity: TodoRoomEntity) {
            entities.removeIf { it.id == entity.id }
            entities.add(entity)
        }
        override suspend fun deleteTodoById(id: String) { entities.removeIf { it.id == id } }
    }

    class FakePendingDao : PendingDeletionDao {
        val pending = mutableListOf<PendingDeletionEntity>()
        override suspend fun getPendingIds(): List<String> = pending.map { it.todoId }
        override suspend fun insertPending(entity: PendingDeletionEntity) { pending.add(entity) }
        override suspend fun deletePending(id: String) { pending.removeIf { it.todoId == id } }
    }

    @Test
    fun testUpsertAndObserve() = runTest {
        val todoDao = FakeTodoDao()
        val pendingDao = FakePendingDao()
        val source = TodoLocalSourceImpl(todoDao, pendingDao)
        val item = TodoItem("1", "Clean", "Desc", true, 100L, 100L, "dev-1", null, Priority.HIGH, "Work", "#FFF")
        
        source.upsertTodo(item)
        val fetched = source.getTodoById("1")
        assertEquals("Clean", fetched?.title)
        assertEquals(Priority.HIGH, fetched?.priority)
    }
}
