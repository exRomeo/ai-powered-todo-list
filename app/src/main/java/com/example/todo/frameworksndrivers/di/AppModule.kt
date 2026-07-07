package com.example.todo.frameworksndrivers.di

import com.example.todo.frameworksndrivers.device.DeviceSourceImpl
import com.example.todo.interfaceadapters.gateway.DevicePortImpl
import com.example.todo.interfaceadapters.gateway.DeviceSource
import com.example.todo.usecase.port.DevicePort
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single<DeviceSource> { DeviceSourceImpl(androidContext()) }
    single<DevicePort> { DevicePortImpl(get()) }
}
