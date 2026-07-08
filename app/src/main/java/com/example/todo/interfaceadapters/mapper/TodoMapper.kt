package com.example.todo.interfaceadapters.mapper

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.models.TodoFirestoreDto
import com.example.todo.frameworksndrivers.models.TodoRoomEntity

fun TodoRoomEntity.toDomain(): TodoItem = TodoItem(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    ownerDeviceId = ownerDeviceId,
    dueDate = dueDate,
    priority = runCatching { Priority.valueOf(priority) }.getOrDefault(Priority.MEDIUM),
    category = category,
    colorCode = colorCode
)

fun TodoItem.toRoomEntity(): TodoRoomEntity = TodoRoomEntity(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    ownerDeviceId = ownerDeviceId,
    dueDate = dueDate,
    priority = priority.name,
    category = category,
    colorCode = colorCode
)

fun TodoFirestoreDto.toDomain(): TodoItem = TodoItem(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    ownerDeviceId = ownerDeviceId,
    dueDate = dueDate,
    priority = runCatching { Priority.valueOf(priority) }.getOrDefault(Priority.MEDIUM),
    category = category,
    colorCode = colorCode
)

fun TodoItem.toDto(): TodoFirestoreDto = TodoFirestoreDto(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    ownerDeviceId = ownerDeviceId,
    dueDate = dueDate,
    priority = priority.name,
    category = category,
    colorCode = colorCode
)
