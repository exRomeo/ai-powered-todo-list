package com.example.todo.usecase

import com.example.todo.entity.TodoItem
import com.example.todo.usecase.port.TodoPort
import org.koin.core.annotation.Factory

@Factory
class GetTodoByIdUseCase(
    private val todoPort: TodoPort
) {
    suspend operator fun invoke(id: String): Result<TodoItem> {
        return todoPort.getTodoById(id)
    }
}
