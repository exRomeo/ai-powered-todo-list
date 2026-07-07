package com.example.todo.frameworksndrivers.ui

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.interfaceadapters.viewmodel.event.AddEditTodoEvent
import com.example.todo.interfaceadapters.viewmodel.event.TodoListEvent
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
        assertEquals(TodoListEvent.ToggleComplete("1"), stateHolder.events.first())

        state.todos[0].onDelete()
        assertEquals(TodoListEvent.DeleteTodo("1"), stateHolder.events.first())

        state.todos[0].onEdit()
        assertEquals(TodoListEvent.EditTodo("1"), stateHolder.events.first())

        state.onAddClick()
        assertEquals(TodoListEvent.AddTodoClick, stateHolder.events.first())

        state.onRefresh()
        assertEquals(TodoListEvent.RefreshSync, stateHolder.events.first())
    }

    @Test
    fun testAddEditStateHolderUpdateFieldsAndEvents() = runTest {
        val stateHolder = AddEditStateHolderImpl()
        assertFalse(stateHolder.state.value.isLoading)
        assertEquals("", stateHolder.state.value.title)

        stateHolder.updateFields(title = "New Title", priority = Priority.HIGH)
        assertEquals("New Title", stateHolder.state.value.title)
        assertEquals(Priority.HIGH, stateHolder.state.value.priority)
        assertEquals("General", stateHolder.state.value.category) // unchanged

        stateHolder.state.value.onTitleChange("Updated Title")
        assertEquals(AddEditTodoEvent.TitleChanged("Updated Title"), stateHolder.events.first())

        stateHolder.state.value.onSave()
        assertEquals(AddEditTodoEvent.SaveClicked, stateHolder.events.first())
    }
}
