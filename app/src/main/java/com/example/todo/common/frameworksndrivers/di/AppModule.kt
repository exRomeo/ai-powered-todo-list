package com.example.todo.common.frameworksndrivers.di

import android.content.Context
import androidx.room.Room
import com.example.todo.common.frameworksndrivers.local.room.PendingDeletionDao
import com.example.todo.common.frameworksndrivers.local.room.TodoDao
import com.example.todo.common.frameworksndrivers.local.room.TodoDatabase
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@KoinApplication
@Module
@ComponentScan("com.example.todo")
class AppModule {
    @Single
    fun provideDatabase(context: Context): TodoDatabase =
        Room.databaseBuilder(context, TodoDatabase::class.java, "todo_db").build()

    @Single
    fun provideTodoDao(database: TodoDatabase): TodoDao = database.todoDao()

    @Single
    fun providePendingDeletionDao(database: TodoDatabase): PendingDeletionDao = database.pendingDeletionDao()

    @Single
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}
