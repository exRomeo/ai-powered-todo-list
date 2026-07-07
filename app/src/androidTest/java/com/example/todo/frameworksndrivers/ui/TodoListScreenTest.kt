package com.example.todo.frameworksndrivers.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.ui.components.TodoCard
import com.example.todo.frameworksndrivers.ui.model.TodoUiModel
import com.example.todo.ui.theme.TodoTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoListScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testTodoCardDisplaysTitle() {
        val model = TodoUiModel(
            id = "1",
            title = "UI Test Todo",
            description = "Description",
            isCompleted = false,
            priority = Priority.HIGH,
            category = "Work",
            colorCode = "#FF202124",
            dueDate = null,
            onToggleComplete = {},
            onDelete = {},
            onEdit = {}
        )
        composeTestRule.setContent {
            TodoTheme {
                TodoCard(todo = model)
            }
        }
        composeTestRule.onNodeWithText("UI Test Todo").assertIsDisplayed()
        composeTestRule.onNodeWithText("HIGH").assertIsDisplayed()
    }
}
