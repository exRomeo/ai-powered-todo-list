package com.example.todo.interfaceadapters.gateway

import com.example.todo.usecase.port.DevicePort

interface DeviceSource {
    suspend fun fetchDeviceId(): String
}

class DevicePortImpl(
    private val deviceSource: DeviceSource
) : DevicePort {
    override suspend fun getDeviceId(): String {
        return deviceSource.fetchDeviceId()
    }
}
