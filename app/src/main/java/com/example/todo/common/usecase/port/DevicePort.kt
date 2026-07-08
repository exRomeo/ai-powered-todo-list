package com.example.todo.common.usecase.port

interface DevicePort {
    suspend fun getDeviceId(): String
}
