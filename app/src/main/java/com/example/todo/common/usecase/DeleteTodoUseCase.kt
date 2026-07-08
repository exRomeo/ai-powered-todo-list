package com.example.todo.common.usecase

import com.example.todo.common.usecase.port.TodoPort
import org.koin.core.annotation.Factory

/**
 * Use case for deleting a todo item by its unique identifier.
 */
@Factory
class DeleteTodoUseCase(
    private val todoPort: TodoPort
) {
    /**
     * Deletes the todo item with the specified [id].
     *
     * @param id The unique identifier of the todo item to delete.
     * @return A [Result] indicating whether the deletion was successful.
     */
    suspend operator fun invoke(id: String): Result<Unit> {
        return todoPort.deleteTodo(id)
    }
}
