package com.example.todo.common.usecase

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.usecase.port.TodoPort
import org.koin.core.annotation.Factory

/**
 * Use case for updating an existing [TodoItem].
 */
@Factory
class UpdateTodoUseCase(private val todoPort: TodoPort) {
    /**
     * Updates the given [todo] item with the current timestamp and persists it.
     *
     * @param todo The [TodoItem] containing updated data.
     * @return A [Result] indicating success or failure of the update operation.
     */
    suspend operator fun invoke(todo: TodoItem): Result<Unit> {
        val updated = todo.copy(updatedAt = System.currentTimeMillis())
        return todoPort.saveTodo(updated)
    }
}
