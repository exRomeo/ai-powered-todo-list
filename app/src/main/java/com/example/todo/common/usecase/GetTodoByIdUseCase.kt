package com.example.todo.common.usecase

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.usecase.port.TodoPort
import org.koin.core.annotation.Factory

/**
 * Use case for retrieving a specific [TodoItem] by its unique identifier.
 */
@Factory
class GetTodoByIdUseCase(
    private val todoPort: TodoPort
) {
    /**
     * Retrieves the [TodoItem] associated with the specified [id].
     *
     * @param id The unique identifier of the todo item.
     * @return A [Result] containing the [TodoItem] if found, or failure otherwise.
     */
    suspend operator fun invoke(id: String): Result<TodoItem> {
        return todoPort.getTodoById(id)
    }
}
