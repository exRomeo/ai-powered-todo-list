package com.example.todo.interfaceadapters.gateway

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.common.interfaceadapters.port.TodoLocalSource
import com.example.todo.common.interfaceadapters.port.TodoRemoteSource
import com.example.todo.common.interfaceadapters.gateway.TodoPortImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TodoPortImplTest {
    class FakeLocalSource : TodoLocalSource {
        val items = mutableListOf<TodoItem>()
        override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> = flowOf(items)
        override suspend fun getTodoById(id: String): TodoItem? = items.find { it.id == id }
        override suspend fun upsertTodo(todo: TodoItem) { items.add(todo) }
        override suspend fun deleteTodo(id: String) { items.removeIf { it.id == id } }
        override suspend fun getPendingDeletionIds(): List<String> = emptyList()
        override suspend fun clearPendingDeletion(id: String) {}
    }

    class FakeRemoteSource : TodoRemoteSource {
        var pushCalled = false
        override suspend fun pushTodo(todo: TodoItem): Result<Unit> {
            pushCalled = true
            return Result.success(Unit)
        }
        override suspend fun deleteRemoteTodo(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun fetchRemoteTodos(ownerDeviceId: String): Result<List<TodoItem>> = Result.success(emptyList())
    }

    @Test
    fun testSaveTodoDelegatesToLocalAndRemote() = runTest {
        val local = FakeLocalSource()
        val remote = FakeRemoteSource()
        val gateway = TodoPortImpl(local, remote)
        val todo = TodoItem("1", "Title", "Desc", false, 0L, 0L, "dev-1", null, Priority.LOW, "Gen", "#000000")
        
        gateway.saveTodo(todo)
        assertEquals(1, local.items.size)
        assertEquals(true, remote.pushCalled)
    }
}
