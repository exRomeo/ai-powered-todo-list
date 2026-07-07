package com.example.todo

import android.app.Application
import com.example.todo.frameworksndrivers.di.appModule
import com.example.todo.frameworksndrivers.di.dataModule
import com.example.todo.frameworksndrivers.di.domainModule
import com.example.todo.frameworksndrivers.di.uiModule
import com.google.firebase.FirebaseApp
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class TodoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        startKoin {
            androidContext(this@TodoApplication)
            modules(appModule, dataModule, domainModule, uiModule)
        }
    }
}
