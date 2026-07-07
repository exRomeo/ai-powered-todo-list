package com.example.todo.usecase.port

interface DevicePort {
    suspend fun getDeviceId(): String
}
