package com.example.todo.common.usecase

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.common.usecase.port.DevicePort
import com.example.todo.common.usecase.port.TodoPort
import java.util.UUID
import org.koin.core.annotation.Factory

/**
 * Use case for creating and saving a new [TodoItem] associated with the current device.
 */
@Factory
class AddTodoUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
    /**
     * Creates a new [TodoItem] with the provided attributes and persists it.
     *
     * @param title The title of the todo item; must not be blank.
     * @param description The detailed description of the todo item.
     * @param priority The [Priority] level assigned to the todo item.
     * @param category The category classification for the todo item.
     * @param colorCode The color code string associated with the todo item.
     * @param dueDate Optional due date timestamp in epoch milliseconds.
     * @return A [Result] indicating success or failure. Fails if [title] is blank or persistence fails.
     */
    suspend operator fun invoke(
        title: String,
        description: String,
        priority: Priority,
        category: String,
        colorCode: String,
        dueDate: Long?
    ): Result<Unit> {
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Title cannot be blank"))
        }
        val now = System.currentTimeMillis()
        val deviceId = devicePort.getDeviceId()
        val todo = TodoItem(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            isCompleted = false,
            createdAt = now,
            updatedAt = now,
            ownerDeviceId = deviceId,
            dueDate = dueDate,
            priority = priority,
            category = category,
            colorCode = colorCode
        )
        return todoPort.saveTodo(todo)
    }
}
