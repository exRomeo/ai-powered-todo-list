package com.example.todo

import android.app.Application
import com.example.todo.common.frameworksndrivers.di.AppModule
import com.google.firebase.FirebaseApp
import org.koin.android.ext.koin.androidContext
import org.koin.plugin.module.dsl.startKoin

class TodoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        startKoin<AppModule> {
            androidContext(this@TodoApplication)
        }
    }
}
