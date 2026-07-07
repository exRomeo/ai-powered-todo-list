package com.example.todo.usecase

import com.example.todo.usecase.port.TodoPort

class DeleteTodoUseCase(
    private val todoPort: TodoPort
) {
    suspend operator fun invoke(id: String): Result<Unit> {
        return todoPort.deleteTodo(id)
    }
}
