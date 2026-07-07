package com.example.todo.frameworksndrivers.di

import org.junit.Test
import org.koin.dsl.module
import org.koin.test.verify.verify

class KoinModuleTest {
    @Test
    fun verifyKoinModules() {
        module {
            includes(appModule, dataModule, domainModule, uiModule)
        }.verify(
            extraTypes = listOf(
                android.content.Context::class,
                android.app.Application::class
            )
        )
    }
}
