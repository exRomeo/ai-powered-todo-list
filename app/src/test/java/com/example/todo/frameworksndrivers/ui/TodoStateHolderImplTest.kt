package com.example.todo.frameworksndrivers.ui

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.modules.addedit.frameworksndrivers.ui.screen.AddEditTodoStateHolderImpl
import com.example.todo.modules.todolist.frameworksndrivers.ui.screen.TodoListStateHolderImpl
import com.example.todo.modules.addedit.interfaceadapters.port.events.AddEditTodoStateHolderEvents
import com.example.todo.modules.todolist.interfaceadapters.port.events.TodoListStateHolderEvents
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoStateHolderImplTest {

    @Test
    fun testTodoListStateHolderBuildUiModelsAndEvents() = runTest {
        val stateHolder = TodoListStateHolderImpl()
        assertTrue(stateHolder.state.value.isLoading)
        assertTrue(stateHolder.state.value.todos.isEmpty())

        val todoItem = TodoItem("1", "Title", "Desc", false, 0L, 0L, "dev", null, Priority.HIGH, "Work", "#FFF")
        stateHolder.buildUiModels(listOf(todoItem))

        val state = stateHolder.state.value
        assertFalse(state.isLoading)
        assertEquals(1, state.todos.size)
        assertEquals("Title", state.todos[0].title)

        // Test interaction callbacks send events
        state.todos[0].onToggleComplete()
        assertEquals(TodoListStateHolderEvents.ToggleComplete("1"), stateHolder.events.first())

        state.todos[0].onDelete()
        assertEquals(TodoListStateHolderEvents.DeleteTodo("1"), stateHolder.events.first())

        state.todos[0].onEdit()
        assertEquals(TodoListStateHolderEvents.EditTodo("1"), stateHolder.events.first())

        state.onAddClick()
        assertEquals(TodoListStateHolderEvents.AddTodoClick, stateHolder.events.first())

        state.onRefresh()
        assertEquals(TodoListStateHolderEvents.RefreshSync, stateHolder.events.first())
    }

    @Test
    fun testAddEditStateHolderUpdateFieldsAndEvents() = runTest {
        val stateHolder = AddEditTodoStateHolderImpl()
        assertFalse(stateHolder.state.value.isLoading)
        assertEquals("", stateHolder.state.value.title)

        stateHolder.updateFields(title = "New Title", priority = Priority.HIGH)
        assertEquals("New Title", stateHolder.state.value.title)
        assertEquals(Priority.HIGH, stateHolder.state.value.priority)
        assertEquals("General", stateHolder.state.value.category) // unchanged

        stateHolder.state.value.onTitleChange("Updated Title")
        assertEquals(AddEditTodoStateHolderEvents.TitleChanged("Updated Title"), stateHolder.events.first())

        stateHolder.state.value.onSave()
        assertEquals(AddEditTodoStateHolderEvents.SaveClicked, stateHolder.events.first())
    }
}
