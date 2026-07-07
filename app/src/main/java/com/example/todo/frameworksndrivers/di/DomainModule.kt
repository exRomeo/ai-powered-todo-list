package com.example.todo.frameworksndrivers.di

import com.example.todo.interfaceadapters.gateway.TodoPortImpl
import com.example.todo.usecase.AddTodoUseCase
import com.example.todo.usecase.DeleteTodoUseCase
import com.example.todo.usecase.GetTodosUseCase
import com.example.todo.usecase.SyncTodosUseCase
import com.example.todo.usecase.UpdateTodoUseCase
import com.example.todo.usecase.port.TodoPort
import org.koin.dsl.module

val domainModule = module {
    single<TodoPort> { TodoPortImpl(get(), get()) }
    factory { GetTodosUseCase(get(), get()) }
    factory { AddTodoUseCase(get(), get()) }
    factory { UpdateTodoUseCase(get()) }
    factory { DeleteTodoUseCase(get()) }
    factory { SyncTodosUseCase(get(), get()) }
}
