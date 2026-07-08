package com.example.todo.common.usecase

import com.example.todo.common.usecase.port.DevicePort
import com.example.todo.common.usecase.port.TodoPort
import org.koin.core.annotation.Factory

/**
 * Use case for synchronizing local todo items with the remote data store.
 */
@Factory
class SyncTodosUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
    /**
     * Synchronizes offline deletions and pulls remote updates for the current device.
     *
     * @return A [Result] indicating whether synchronization succeeded or failed.
     */
    suspend operator fun invoke(): Result<Unit> {
        return runCatching {
            val deviceId = devicePort.getDeviceId()
            todoPort.syncOfflineDeletions()
            todoPort.pullRemoteTodos(deviceId)
        }
    }
}
