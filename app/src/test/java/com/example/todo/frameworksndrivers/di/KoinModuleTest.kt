package com.example.todo.frameworksndrivers.di

import org.junit.Test
import org.koin.test.verify.verify

class KoinModuleTest {
    @Test
    fun verifyKoinModules() {
        AppModule().module().verify(
            extraTypes = listOf(
                android.content.Context::class,
                android.app.Application::class
            )
        )
    }
}
