package com.example.todo.interfaceadapters.viewmodel

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.modules.todolist.frameworksndrivers.ui.screen.TodoListStateHolderImpl
import com.example.todo.modules.todolist.interfaceadapters.viewmodel.TodoListViewModel
import com.example.todo.common.usecase.DeleteTodoUseCase
import com.example.todo.common.usecase.GetTodosUseCase
import com.example.todo.common.usecase.SyncTodosUseCase
import com.example.todo.common.usecase.UpdateTodoUseCase
import com.example.todo.common.usecase.port.DevicePort
import com.example.todo.common.usecase.port.TodoPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() { Dispatchers.setMain(testDispatcher) }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    class FakePort : TodoPort {
        val items = mutableListOf<TodoItem>(
            TodoItem("1", "Test Task", "Desc", false, 0L, 0L, "dev", null, Priority.HIGH, "Work", "#FFF")
        )
        override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> = flowOf(items)
        override suspend fun getTodoById(id: String): Result<TodoItem> = items.find { it.id == id }?.let { Result.success(it) } ?: Result.failure(NoSuchElementException())
        override suspend fun saveTodo(todo: TodoItem): Result<Unit> {
            items.removeIf { it.id == todo.id }
            items.add(todo)
            return Result.success(Unit)
        }
        override suspend fun deleteTodo(id: String): Result<Unit> {
            items.removeIf { it.id == id }
            return Result.success(Unit)
        }
        override suspend fun syncOfflineDeletions(): Result<Unit> = Result.success(Unit)
        override suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit> = Result.success(Unit)
    }

    class FakeDevicePort : DevicePort {
        override suspend fun getDeviceId(): String = "dev"
    }

    @Test
    fun testViewModelLoadsTodos() = runTest {
        val port = FakePort()
        val getTodos = GetTodosUseCase(port, FakeDevicePort())
        val deleteTodo = DeleteTodoUseCase(port)
        val updateTodo = UpdateTodoUseCase(port)
        val syncTodos = SyncTodosUseCase(port, FakeDevicePort())
        val stateHolder = TodoListStateHolderImpl()

        val viewModel = TodoListViewModel(stateHolder, getTodos, deleteTodo, updateTodo, syncTodos)
        advanceUntilIdle()
        
        val state = viewModel.state.value
        assertEquals(false, state.isLoading)
        assertEquals(1, state.todos.size)
        assertEquals("Test Task", state.todos[0].title)
    }
}
