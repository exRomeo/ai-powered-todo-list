package com.example.todo.interfaceadapters.viewmodel

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.modules.addedit.frameworksndrivers.ui.screen.AddEditTodoStateHolderImpl
import com.example.todo.modules.addedit.interfaceadapters.viewmodel.AddEditTodoViewModel
import com.example.todo.common.usecase.AddTodoUseCase
import com.example.todo.common.usecase.GetTodoByIdUseCase
import com.example.todo.common.usecase.UpdateTodoUseCase
import com.example.todo.common.usecase.port.DevicePort
import com.example.todo.common.usecase.port.TodoPort
import com.example.todo.modules.addedit.interfaceadapters.viewmodel.events.AddEditTodoViewModelEvents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddEditTodoViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() { Dispatchers.setMain(testDispatcher) }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    class FakeTodoPort : TodoPort {
        val items = mutableListOf<TodoItem>()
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
    fun testLoadExistingTodo() = runTest {
        val port = FakeTodoPort()
        val existing = TodoItem("1", "Existing Title", "Existing Desc", false, 0L, 0L, "dev", null, Priority.HIGH, "Work", "#FFF")
        port.items.add(existing)

        val stateHolder = AddEditTodoStateHolderImpl()
        val addTodo = AddTodoUseCase(port, FakeDevicePort())
        val updateTodo = UpdateTodoUseCase(port)
        val getTodoById = GetTodoByIdUseCase(port)
        val viewModel = AddEditTodoViewModel("1", stateHolder, addTodo, updateTodo, getTodoById)

        advanceUntilIdle()

        assertEquals("Existing Title", viewModel.state.value.title)
        assertEquals("Existing Desc", viewModel.state.value.description)
        assertEquals(Priority.HIGH, viewModel.state.value.priority)
    }

    @Test
    fun testSaveNewTodoValidationFailure() = runTest {
        val port = FakeTodoPort()
        val stateHolder = AddEditTodoStateHolderImpl()
        val addTodo = AddTodoUseCase(port, FakeDevicePort())
        val updateTodo = UpdateTodoUseCase(port)
        val getTodoById = GetTodoByIdUseCase(port)
        val viewModel = AddEditTodoViewModel(null, stateHolder, addTodo, updateTodo, getTodoById)

        viewModel.state.value.onSave()
        advanceUntilIdle()

        assertEquals("Title cannot be blank", viewModel.state.value.errorMessage)
        assertTrue(port.items.isEmpty())
    }

    @Test
    fun testSaveNewTodoSuccess() = runTest {
        val port = FakeTodoPort()
        val stateHolder = AddEditTodoStateHolderImpl()
        val addTodo = AddTodoUseCase(port, FakeDevicePort())
        val updateTodo = UpdateTodoUseCase(port)
        val getTodoById = GetTodoByIdUseCase(port)
        val viewModel = AddEditTodoViewModel(null, stateHolder, addTodo, updateTodo, getTodoById)

        viewModel.state.value.onTitleChange("New Task")
        advanceUntilIdle()
        assertEquals("New Task", viewModel.state.value.title)

        viewModel.state.value.onSave()
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isSaved)
        assertEquals(1, port.items.size)
        assertEquals("New Task", port.items[0].title)
        assertEquals(AddEditTodoViewModelEvents.NavigateUp, viewModel.navEvents.first())
    }
}
