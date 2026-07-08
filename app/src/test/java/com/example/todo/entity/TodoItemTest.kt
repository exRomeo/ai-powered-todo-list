package com.example.todo.entity

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.common.entity.models.TodoCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TodoItemTest {
    @Test
    fun testTodoItemCreation() {
        val item = TodoItem(
            id = "test-uuid",
            title = "Buy groceries",
            description = "Milk and eggs",
            isCompleted = false,
            createdAt = 1000L,
            updatedAt = 1000L,
            ownerDeviceId = "device-123",
            priority = Priority.HIGH,
            category = "Personal",
            colorCode = "#FF202124"
        )
        assertEquals("Buy groceries", item.title)
        assertEquals(Priority.HIGH, item.priority)
    }

    @Test
    fun testTodoItemDefaultValues() {
        val item = TodoItem(
            id = "test-uuid-2",
            title = "Default test",
            description = "Testing defaults",
            isCompleted = true,
            createdAt = 2000L,
            updatedAt = 2000L,
            ownerDeviceId = "device-456"
        )
        assertNull(item.dueDate)
        assertEquals(Priority.MEDIUM, item.priority)
        assertEquals("General", item.category)
        assertEquals("#FF202124", item.colorCode)
    }

    @Test
    fun testTodoCategoryConstants() {
        assertEquals("General", TodoCategory.GENERAL.name)
        assertEquals("Work", TodoCategory.WORK.name)
        assertEquals("Personal", TodoCategory.PERSONAL.name)
    }
}
