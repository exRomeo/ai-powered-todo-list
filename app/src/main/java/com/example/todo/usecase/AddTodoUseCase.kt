package com.example.todo.usecase

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.usecase.port.DevicePort
import com.example.todo.usecase.port.TodoPort
import java.util.UUID
import org.koin.core.annotation.Factory

@Factory
class AddTodoUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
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
