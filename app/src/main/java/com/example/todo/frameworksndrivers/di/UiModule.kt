package com.example.todo.frameworksndrivers.di

import com.example.todo.frameworksndrivers.ui.AddEditStateHolderImpl
import com.example.todo.frameworksndrivers.ui.TodoListStateHolderImpl
import com.example.todo.interfaceadapters.viewmodel.AddEditTodoViewModel
import com.example.todo.interfaceadapters.viewmodel.TodoListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {
    factory { TodoListStateHolderImpl() }
    factory { AddEditStateHolderImpl() }
    viewModel { TodoListViewModel(get(), get(), get(), get(), get()) }
    viewModel { AddEditTodoViewModel(get(), get(), get(), get()) }
}
