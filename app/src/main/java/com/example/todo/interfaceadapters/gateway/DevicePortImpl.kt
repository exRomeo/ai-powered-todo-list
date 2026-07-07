package com.example.todo.interfaceadapters.gateway

import com.example.todo.usecase.port.DevicePort
import org.koin.core.annotation.Single

interface DeviceSource {
    suspend fun fetchDeviceId(): String
}

@Single(binds = [DevicePort::class])
class DevicePortImpl(
    private val deviceSource: DeviceSource
) : DevicePort {
    override suspend fun getDeviceId(): String {
        return deviceSource.fetchDeviceId()
    }
}
