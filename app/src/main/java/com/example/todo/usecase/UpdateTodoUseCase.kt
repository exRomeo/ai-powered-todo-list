package com.example.todo.usecase

import com.example.todo.entity.TodoItem
import com.example.todo.usecase.port.TodoPort
import org.koin.core.annotation.Factory

@Factory
class UpdateTodoUseCase(private val todoPort: TodoPort) {
    suspend operator fun invoke(todo: TodoItem): Result<Unit> {
        val updated = todo.copy(updatedAt = System.currentTimeMillis())
        return todoPort.saveTodo(updated)
    }
}
