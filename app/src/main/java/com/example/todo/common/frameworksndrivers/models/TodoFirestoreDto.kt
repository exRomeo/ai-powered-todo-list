package com.example.todo.common.frameworksndrivers.models

import com.google.firebase.firestore.DocumentId

data class TodoFirestoreDto(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val ownerDeviceId: String = "",
    val dueDate: Long? = null,
    val priority: String = "MEDIUM",
    val category: String = "General",
    val colorCode: String = "#FF202124"
)
