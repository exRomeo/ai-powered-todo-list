package com.example.todo.common.entity.models

data class TodoCategory(
    val name: String
) {
    companion object {
        val GENERAL = TodoCategory("General")
        val WORK = TodoCategory("Work")
        val PERSONAL = TodoCategory("Personal")
    }
}
