package com.example.todo.usecase

import com.example.todo.common.usecase.AddTodoUseCase
import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.common.usecase.port.DevicePort
import com.example.todo.common.usecase.port.TodoPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddTodoUseCaseTest {
    class FakeTodoPort : TodoPort {
        val savedTodos = mutableListOf<TodoItem>()
        override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> = flowOf(savedTodos)
        override suspend fun getTodoById(id: String): Result<TodoItem> = savedTodos.find { it.id == id }?.let { Result.success(it) } ?: Result.failure(NoSuchElementException())
        override suspend fun saveTodo(todo: TodoItem): Result<Unit> {
            savedTodos.add(todo)
            return Result.success(Unit)
        }
        override suspend fun deleteTodo(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun syncOfflineDeletions(): Result<Unit> = Result.success(Unit)
        override suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit> = Result.success(Unit)
    }

    class FakeDevicePort : DevicePort {
        override suspend fun getDeviceId(): String = "device-xyz"
    }

    @Test
    fun testAddTodo() = runTest {
        val todoPort = FakeTodoPort()
        val devicePort = FakeDevicePort()
        val useCase = AddTodoUseCase(todoPort, devicePort)
        
        val result = useCase("Test Title", "Test Desc", Priority.HIGH, "Work", "#FF0000", null)
        assertTrue(result.isSuccess)
        assertEquals(1, todoPort.savedTodos.size)
        assertEquals("device-xyz", todoPort.savedTodos[0].ownerDeviceId)
    }
}
