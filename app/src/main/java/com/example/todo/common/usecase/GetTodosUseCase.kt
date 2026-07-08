package com.example.todo.common.usecase

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.usecase.port.DevicePort
import com.example.todo.common.usecase.port.TodoPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Factory

/**
 * Use case for observing the list of [TodoItem]s owned by the current device.
 */
@Factory
class GetTodosUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
    /**
     * Returns a reactive stream of todo items belonging to the current device.
     *
     * @return A [Flow] emitting the updated list of [TodoItem]s for the device.
     */
    operator fun invoke(): Flow<List<TodoItem>> = flow {
        val deviceId = devicePort.getDeviceId()
        emit(deviceId)
    }.flatMapLatest { deviceId ->
        todoPort.observeTodos(deviceId)
    }
}
