package com.example.todo.usecase

import com.example.todo.entity.TodoItem
import com.example.todo.usecase.port.DevicePort
import com.example.todo.usecase.port.TodoPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Factory

@Factory
class GetTodosUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
    operator fun invoke(): Flow<List<TodoItem>> = flow {
        val deviceId = devicePort.getDeviceId()
        emit(deviceId)
    }.flatMapLatest { deviceId ->
        todoPort.observeTodos(deviceId)
    }
}
