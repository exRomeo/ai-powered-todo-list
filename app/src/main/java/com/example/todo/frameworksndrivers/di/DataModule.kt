package com.example.todo.frameworksndrivers.di

import androidx.room.Room
import com.example.todo.frameworksndrivers.local.room.TodoDatabase
import com.example.todo.frameworksndrivers.local.source.TodoLocalSourceImpl
import com.example.todo.frameworksndrivers.remote.firestore.FirestoreService
import com.example.todo.frameworksndrivers.remote.firestore.FirestoreServiceImpl
import com.example.todo.frameworksndrivers.remote.source.TodoRemoteSourceImpl
import com.example.todo.interfaceadapters.port.TodoLocalSource
import com.example.todo.interfaceadapters.port.TodoRemoteSource
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single { Room.databaseBuilder(androidContext(), TodoDatabase::class.java, "todo_db").build() }
    single { get<TodoDatabase>().todoDao() }
    single { get<TodoDatabase>().pendingDeletionDao() }
    single { FirebaseFirestore.getInstance() }
    single<FirestoreService> { FirestoreServiceImpl(get()) }
    single<TodoLocalSource> { TodoLocalSourceImpl(get(), get()) }
    single<TodoRemoteSource> { TodoRemoteSourceImpl(get()) }
}
