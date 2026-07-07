package com.example.todo.interfaceadapters.port

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface TodoStateHolder<S, E> {
    val state: StateFlow<S>
    val events: Flow<E>
    fun setLoading()
    fun setContent(contentState: S)
    fun setError(message: String)
}
