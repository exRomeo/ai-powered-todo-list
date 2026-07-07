package com.example.todo.usecase

import com.example.todo.usecase.port.DevicePort
import com.example.todo.usecase.port.TodoPort
import org.koin.core.annotation.Factory

@Factory
class SyncTodosUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
    suspend operator fun invoke(): Result<Unit> {
        return try {
            val deviceId = devicePort.getDeviceId()
            todoPort.syncOfflineDeletions()
            todoPort.pullRemoteTodos(deviceId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
