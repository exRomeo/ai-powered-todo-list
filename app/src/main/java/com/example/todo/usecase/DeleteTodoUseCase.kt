package com.example.todo.usecase

import com.example.todo.usecase.port.TodoPort
import org.koin.core.annotation.Factory

@Factory
class DeleteTodoUseCase(
    private val todoPort: TodoPort
) {
    suspend operator fun invoke(id: String): Result<Unit> {
        return todoPort.deleteTodo(id)
    }
}
