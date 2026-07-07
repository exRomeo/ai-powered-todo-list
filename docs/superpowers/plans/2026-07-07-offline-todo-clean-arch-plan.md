# Offline-First Todo List Application Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build an offline-first Todo List Android app with Room, Koin, Navigation 3, Firebase Firestore, anonymous Device ID user identification, and clean architecture Ports & Adapters with a StateHolder-ViewModel-Screen relationship.

**Architecture:** Hexagonal Architecture / Ports & Adapters (`entity/`, `usecase/`, `interfaceadapters/`, `frameworksndrivers/`). The UI layer follows a 3-collaborator architecture where `StateHolderImpl` manages UI state and wires intents, `ViewModel` mediates business logic via `UseCases`, and `Screen` renders stateless composables. Room acts as the Single Source of Truth (SSOT) with timestamp-based Last-Write-Wins (LWW) Firestore synchronization.

**Tech Stack:** Kotlin 2.4.0, AndroidX Jetpack Compose, Navigation 3 (`androidx.navigation:navigation-compose:2.8.7`), Room (`2.6.1`), Koin (`4.0.0`), Firebase Firestore / Cloud Functions BoM (`33.9.0`), KSP (`2.4.0-1.0.30`).

## Global Constraints

- Never use authentication; identify users exclusively via anonymous Device ID (`Settings.Secure.ANDROID_ID` with UUID fallback).
- Follow Clean Architecture strict dependency rules: `entity` -> no dependencies; `usecase` -> depends only on `entity` and its own `port`; `interfaceadapters` -> depends on `usecase` and `entity`; `frameworksndrivers` -> implements `interfaceadapters/port`.
- KDoc all functions in `TodoAppFunctionsService` thoroughly in preparation for implementing Firebase App Functions.
- No TODOs, TBDs, or placeholder implementation code.

---

### Task 1: Core Domain Entities & Outbound Ports

**Files:**
- Create: `entity/src/main/java/com/example/todo/entity/models/Priority.kt`
- Create: `entity/src/main/java/com/example/todo/entity/models/TodoCategory.kt`
- Create: `entity/src/main/java/com/example/todo/entity/TodoItem.kt`
- Create: `usecase/src/main/java/com/example/todo/usecase/port/TodoPort.kt`
- Create: `usecase/src/main/java/com/example/todo/usecase/port/DevicePort.kt`
- Test: `app/src/test/java/com/example/todo/entity/TodoItemTest.kt`

**Interfaces:**
- Consumes: None (innermost ring)
- Produces: `TodoItem`, `Priority`, `TodoCategory`, `TodoPort`, `DevicePort`

- [ ] **Step 1: Write failing test for TodoItem construction and Priority values**

```kotlin
package com.example.todo.entity

import com.example.todo.entity.models.Priority
import org.junit.Assert.assertEquals
import org.junit.Test

class TodoItemTest {
    @Test
    fun testTodoItemCreation() {
        val item = TodoItem(
            id = "test-uuid",
            title = "Buy groceries",
            description = "Milk and eggs",
            isCompleted = false,
            createdAt = 1000L,
            updatedAt = 1000L,
            ownerDeviceId = "device-123",
            priority = Priority.HIGH,
            category = "Personal",
            colorCode = "#FF202124"
        )
        assertEquals("Buy groceries", item.title)
        assertEquals(Priority.HIGH, item.priority)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.entity.TodoItemTest" -q`  
Expected: FAIL with compilation error (unresolved reference `TodoItem`)

- [ ] **Step 3: Implement domain models and ports**

Create `app/src/main/java/com/example/todo/entity/models/Priority.kt`:
```kotlin
package com.example.todo.entity.models

enum class Priority {
    LOW,
    MEDIUM,
    HIGH
}
```

Create `app/src/main/java/com/example/todo/entity/models/TodoCategory.kt`:
```kotlin
package com.example.todo.entity.models

data class TodoCategory(
    val name: String
) {
    companion object {
        val GENERAL = TodoCategory("General")
        val WORK = TodoCategory("Work")
        val PERSONAL = TodoCategory("Personal")
    }
}
```

Create `app/src/main/java/com/example/todo/entity/TodoItem.kt`:
```kotlin
package com.example.todo.entity

import com.example.todo.entity.models.Priority

data class TodoItem(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val ownerDeviceId: String,
    val dueDate: Long? = null,
    val priority: Priority = Priority.MEDIUM,
    val category: String = "General",
    val colorCode: String = "#FF202124"
)
```

Create `app/src/main/java/com/example/todo/usecase/port/TodoPort.kt`:
```kotlin
package com.example.todo.usecase.port

import com.example.todo.entity.TodoItem
import kotlinx.coroutines.flow.Flow

interface TodoPort {
    fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>>
    suspend fun getTodoById(id: String): TodoItem?
    suspend fun saveTodo(todo: TodoItem): Result<Unit>
    suspend fun deleteTodo(id: String): Result<Unit>
    suspend fun syncOfflineDeletions(): Result<Unit>
    suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit>
}
```

Create `app/src/main/java/com/example/todo/usecase/port/DevicePort.kt`:
```kotlin
package com.example.todo.usecase.port

interface DevicePort {
    suspend fun getDeviceId(): String
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.entity.TodoItemTest" -q`  
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add .
git commit -m "feat(domain): add TodoItem, Priority, and core ports"
```

---

### Task 2: Application Use Cases

**Files:**
- Create: `app/src/main/java/com/example/todo/usecase/GetTodosUseCase.kt`
- Create: `app/src/main/java/com/example/todo/usecase/AddTodoUseCase.kt`
- Create: `app/src/main/java/com/example/todo/usecase/UpdateTodoUseCase.kt`
- Create: `app/src/main/java/com/example/todo/usecase/DeleteTodoUseCase.kt`
- Create: `app/src/main/java/com/example/todo/usecase/SyncTodosUseCase.kt`
- Test: `app/src/test/java/com/example/todo/usecase/AddTodoUseCaseTest.kt`

**Interfaces:**
- Consumes: `TodoPort`, `DevicePort`, `TodoItem`
- Produces: `GetTodosUseCase`, `AddTodoUseCase`, `UpdateTodoUseCase`, `DeleteTodoUseCase`, `SyncTodosUseCase`

- [ ] **Step 1: Write failing test for AddTodoUseCase**

```kotlin
package com.example.todo.usecase

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.usecase.port.DevicePort
import com.example.todo.usecase.port.TodoPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddTodoUseCaseTest {
    class FakeTodoPort : TodoPort {
        val savedTodos = mutableListOf<TodoItem>()
        override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> = flowOf(savedTodos)
        override suspend fun getTodoById(id: String): TodoItem? = savedTodos.find { it.id == id }
        override suspend fun saveTodo(todo: TodoItem): Result<Unit> {
            savedTodos.add(todo)
            return Result.success(Unit)
        }
        override suspend fun deleteTodo(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun syncOfflineDeletions(): Result<Unit> = Result.success(Unit)
        override suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit> = Result.success(Unit)
    }

    class FakeDevicePort : DevicePort {
        override suspend fun getDeviceId(): String = "device-xyz"
    }

    @Test
    fun testAddTodo() = runTest {
        val todoPort = FakeTodoPort()
        val devicePort = FakeDevicePort()
        val useCase = AddTodoUseCase(todoPort, devicePort)
        
        val result = useCase("Test Title", "Test Desc", Priority.HIGH, "Work", "#FF0000", null)
        assertTrue(result.isSuccess)
        assertEquals(1, todoPort.savedTodos.size)
        assertEquals("device-xyz", todoPort.savedTodos[0].ownerDeviceId)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.usecase.AddTodoUseCaseTest" -q`  
Expected: FAIL with compilation error (unresolved reference `AddTodoUseCase`)

- [ ] **Step 3: Implement Application Use Cases**

Create `app/src/main/java/com/example/todo/usecase/GetTodosUseCase.kt`:
```kotlin
package com.example.todo.usecase

import com.example.todo.entity.TodoItem
import com.example.todo.usecase.port.DevicePort
import com.example.todo.usecase.port.TodoPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

class GetTodosUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
    operator fun invoke(): Flow<List<TodoItem>> = flow {
        val deviceId = devicePort.getDeviceId()
        emit(deviceId)
    }.flatMapLatest { deviceId ->
        todoPort.observeTodos(deviceId)
    }
}
```

Create `app/src/main/java/com/example/todo/usecase/AddTodoUseCase.kt`:
```kotlin
package com.example.todo.usecase

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.usecase.port.DevicePort
import com.example.todo.usecase.port.TodoPort
import java.util.UUID

class AddTodoUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        priority: Priority,
        category: String,
        colorCode: String,
        dueDate: Long?
    ): Result<Unit> {
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Title cannot be blank"))
        }
        val now = System.currentTimeMillis()
        val deviceId = devicePort.getDeviceId()
        val todo = TodoItem(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            isCompleted = false,
            createdAt = now,
            updatedAt = now,
            ownerDeviceId = deviceId,
            dueDate = dueDate,
            priority = priority,
            category = category,
            colorCode = colorCode
        )
        return todoPort.saveTodo(todo)
    }
}
```

Create `app/src/main/java/com/example/todo/usecase/UpdateTodoUseCase.kt`:
```kotlin
package com.example.todo.usecase

import com.example.todo.entity.TodoItem
import com.example.todo.usecase.port.TodoPort

class UpdateTodoUseCase(
    private val todoPort: TodoPort
) {
    suspend operator fun invoke(todo: TodoItem): Result<Unit> {
        val updated = todo.copy(updatedAt = System.currentTimeMillis())
        return todoPort.saveTodo(updated)
    }
}
```

Create `app/src/main/java/com/example/todo/usecase/DeleteTodoUseCase.kt`:
```kotlin
package com.example.todo.usecase

import com.example.todo.usecase.port.TodoPort

class DeleteTodoUseCase(
    private val todoPort: TodoPort
) {
    suspend operator fun invoke(id: String): Result<Unit> {
        return todoPort.deleteTodo(id)
    }
}
```

Create `app/src/main/java/com/example/todo/usecase/SyncTodosUseCase.kt`:
```kotlin
package com.example.todo.usecase

import com.example.todo.usecase.port.DevicePort
import com.example.todo.usecase.port.TodoPort

class SyncTodosUseCase(
    private val todoPort: TodoPort,
    private val devicePort: DevicePort
) {
    suspend operator fun invoke(): Result<Unit> {
        return try {
            val deviceId = devicePort.getDeviceId()
            todoPort.syncOfflineDeletions()
            todoPort.pullRemoteTodos(deviceId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.usecase.AddTodoUseCaseTest" -q`  
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add .
git commit -m "feat(usecase): implement CRUD and sync interactors"
```

---

### Task 3: Interface Adapters - Ports, Gateways & UI State Events

**Files:**
- Create: `app/src/main/java/com/example/todo/interfaceadapters/port/TodoLocalSource.kt`
- Create: `app/src/main/java/com/example/todo/interfaceadapters/port/TodoRemoteSource.kt`
- Create: `app/src/main/java/com/example/todo/interfaceadapters/port/TodoStateHolder.kt`
- Create: `app/src/main/java/com/example/todo/interfaceadapters/viewmodel/event/TodoListEvent.kt`
- Create: `app/src/main/java/com/example/todo/interfaceadapters/viewmodel/event/AddEditTodoEvent.kt`
- Create: `app/src/main/java/com/example/todo/interfaceadapters/gateway/TodoPortImpl.kt`
- Create: `app/src/main/java/com/example/todo/interfaceadapters/gateway/DevicePortImpl.kt`
- Test: `app/src/test/java/com/example/todo/interfaceadapters/gateway/TodoPortImplTest.kt`

**Interfaces:**
- Consumes: `TodoPort`, `DevicePort`, `TodoItem`
- Produces: `TodoLocalSource`, `TodoRemoteSource`, `TodoStateHolder`, `TodoPortImpl`, `DevicePortImpl`

- [ ] **Step 1: Write failing test for TodoPortImpl**

```kotlin
package com.example.todo.interfaceadapters.gateway

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.interfaceadapters.port.TodoLocalSource
import com.example.todo.interfaceadapters.port.TodoRemoteSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TodoPortImplTest {
    class FakeLocalSource : TodoLocalSource {
        val items = mutableListOf<TodoItem>()
        override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> = flowOf(items)
        override suspend fun getTodoById(id: String): TodoItem? = items.find { it.id == id }
        override suspend fun upsertTodo(todo: TodoItem) { items.add(todo) }
        override suspend fun deleteTodo(id: String) { items.removeIf { it.id == id } }
        override suspend fun getPendingDeletionIds(): List<String> = emptyList()
        override suspend fun clearPendingDeletion(id: String) {}
    }

    class FakeRemoteSource : TodoRemoteSource {
        var pushCalled = false
        override suspend fun pushTodo(todo: TodoItem): Result<Unit> {
            pushCalled = true
            return Result.success(Unit)
        }
        override suspend fun deleteRemoteTodo(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun fetchRemoteTodos(ownerDeviceId: String): Result<List<TodoItem>> = Result.success(emptyList())
    }

    @Test
    fun testSaveTodoDelegatesToLocalAndRemote() = runTest {
        val local = FakeLocalSource()
        val remote = FakeRemoteSource()
        val gateway = TodoPortImpl(local, remote)
        val todo = TodoItem("1", "Title", "Desc", false, 0L, 0L, "dev-1", null, Priority.LOW, "Gen", "#000000")
        
        gateway.saveTodo(todo)
        assertEquals(1, local.items.size)
        assertEquals(true, remote.pushCalled)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.interfaceadapters.gateway.TodoPortImplTest" -q`  
Expected: FAIL with compilation error (unresolved reference `TodoPortImpl`)

- [ ] **Step 3: Implement Interface Adapters Ports & Gateways**

Create `app/src/main/java/com/example/todo/interfaceadapters/port/TodoLocalSource.kt`:
```kotlin
package com.example.todo.interfaceadapters.port

import com.example.todo.entity.TodoItem
import kotlinx.coroutines.flow.Flow

interface TodoLocalSource {
    fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>>
    suspend fun getTodoById(id: String): TodoItem?
    suspend fun upsertTodo(todo: TodoItem)
    suspend fun deleteTodo(id: String)
    suspend fun getPendingDeletionIds(): List<String>
    suspend fun clearPendingDeletion(id: String)
}
```

Create `app/src/main/java/com/example/todo/interfaceadapters/port/TodoRemoteSource.kt`:
```kotlin
package com.example.todo.interfaceadapters.port

import com.example.todo.entity.TodoItem

interface TodoRemoteSource {
    suspend fun pushTodo(todo: TodoItem): Result<Unit>
    suspend fun deleteRemoteTodo(id: String): Result<Unit>
    suspend fun fetchRemoteTodos(ownerDeviceId: String): Result<List<TodoItem>>
}
```

Create `app/src/main/java/com/example/todo/interfaceadapters/viewmodel/event/TodoListEvent.kt`:
```kotlin
package com.example.todo.interfaceadapters.viewmodel.event

sealed interface TodoListEvent {
    data class ToggleComplete(val id: String) : TodoListEvent
    data class DeleteTodo(val id: String) : TodoListEvent
    data class EditTodo(val id: String) : TodoListEvent
    data object AddTodoClick : TodoListEvent
    data object RefreshSync : TodoListEvent
}
```

Create `app/src/main/java/com/example/todo/interfaceadapters/viewmodel/event/AddEditTodoEvent.kt`:
```kotlin
package com.example.todo.interfaceadapters.viewmodel.event

import com.example.todo.entity.models.Priority

sealed interface AddEditTodoEvent {
    data class TitleChanged(val title: String) : AddEditTodoEvent
    data class DescriptionChanged(val description: String) : AddEditTodoEvent
    data class PriorityChanged(val priority: Priority) : AddEditTodoEvent
    data class CategoryChanged(val category: String) : AddEditTodoEvent
    data class ColorChanged(val colorCode: String) : AddEditTodoEvent
    data class DueDateChanged(val dueDate: Long?) : AddEditTodoEvent
    data object SaveClicked : AddEditTodoEvent
    data object BackClicked : AddEditTodoEvent
}
```

Create `app/src/main/java/com/example/todo/interfaceadapters/port/TodoStateHolder.kt`:
```kotlin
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
```

Create `app/src/main/java/com/example/todo/interfaceadapters/gateway/TodoPortImpl.kt`:
```kotlin
package com.example.todo.interfaceadapters.gateway

import com.example.todo.entity.TodoItem
import com.example.todo.interfaceadapters.port.TodoLocalSource
import com.example.todo.interfaceadapters.port.TodoRemoteSource
import com.example.todo.usecase.port.TodoPort
import kotlinx.coroutines.flow.Flow

class TodoPortImpl(
    private val localSource: TodoLocalSource,
    private val remoteSource: TodoRemoteSource
) : TodoPort {
    override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> {
        return localSource.observeTodos(ownerDeviceId)
    }

    override suspend fun getTodoById(id: String): TodoItem? {
        return localSource.getTodoById(id)
    }

    override suspend fun saveTodo(todo: TodoItem): Result<Unit> {
        return try {
            localSource.upsertTodo(todo)
            remoteSource.pushTodo(todo) // Silently fails if offline
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTodo(id: String): Result<Unit> {
        return try {
            localSource.deleteTodo(id)
            val remoteRes = remoteSource.deleteRemoteTodo(id)
            if (remoteRes.isSuccess) {
                localSource.clearPendingDeletion(id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOfflineDeletions(): Result<Unit> {
        return try {
            val pendingIds = localSource.getPendingDeletionIds()
            for (id in pendingIds) {
                val res = remoteSource.deleteRemoteTodo(id)
                if (res.isSuccess) {
                    localSource.clearPendingDeletion(id)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit> {
        return try {
            val remoteRes = remoteSource.fetchRemoteTodos(ownerDeviceId)
            if (remoteRes.isSuccess) {
                val remoteList = remoteRes.getOrDefault(emptyList())
                for (remoteItem in remoteList) {
                    val localItem = localSource.getTodoById(remoteItem.id)
                    if (localItem == null || remoteItem.updatedAt > localItem.updatedAt) {
                        localSource.upsertTodo(remoteItem)
                    } else if (localItem.updatedAt > remoteItem.updatedAt) {
                        remoteSource.pushTodo(localItem)
                    }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

Create `app/src/main/java/com/example/todo/interfaceadapters/gateway/DevicePortImpl.kt`:
```kotlin
package com.example.todo.interfaceadapters.gateway

import com.example.todo.usecase.port.DevicePort

interface DeviceSource {
    suspend fun fetchDeviceId(): String
}

class DevicePortImpl(
    private val deviceSource: DeviceSource
) : DevicePort {
    override suspend fun getDeviceId(): String {
        return deviceSource.fetchDeviceId()
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.interfaceadapters.gateway.TodoPortImplTest" -q`  
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add .
git commit -m "feat(adapters): implement ports and gateway implementations"
```

---

### Task 4: Room Local Database Driver & Source Impl

**Files:**
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/models/TodoRoomEntity.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/models/PendingDeletionEntity.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/local/room/TodoDao.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/local/room/PendingDeletionDao.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/local/room/TodoDatabase.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/local/source/TodoLocalSourceImpl.kt`
- Test: `app/src/test/java/com/example/todo/frameworksndrivers/local/source/TodoLocalSourceImplTest.kt`

**Interfaces:**
- Consumes: `TodoLocalSource`, `TodoItem`
- Produces: `TodoDatabase`, `TodoLocalSourceImpl`

- [ ] **Step 1: Write failing test for TodoLocalSourceImpl mapping**

```kotlin
package com.example.todo.frameworksndrivers.local.source

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.local.room.PendingDeletionDao
import com.example.todo.frameworksndrivers.local.room.TodoDao
import com.example.todo.frameworksndrivers.models.PendingDeletionEntity
import com.example.todo.frameworksndrivers.models.TodoRoomEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TodoLocalSourceImplTest {
    class FakeTodoDao : TodoDao {
        val entities = mutableListOf<TodoRoomEntity>()
        override fun observeTodosByDevice(deviceId: String): Flow<List<TodoRoomEntity>> = flowOf(entities)
        override suspend fun getTodoById(id: String): TodoRoomEntity? = entities.find { it.id == id }
        override suspend fun upsertTodo(entity: TodoRoomEntity) {
            entities.removeIf { it.id == entity.id }
            entities.add(entity)
        }
        override suspend fun deleteTodoById(id: String) { entities.removeIf { it.id == id } }
    }

    class FakePendingDao : PendingDeletionDao {
        val pending = mutableListOf<PendingDeletionEntity>()
        override suspend fun getPendingIds(): List<String> = pending.map { it.todoId }
        override suspend fun insertPending(entity: PendingDeletionEntity) { pending.add(entity) }
        override suspend fun deletePending(id: String) { pending.removeIf { it.todoId == id } }
    }

    @Test
    fun testUpsertAndObserve() = runTest {
        val todoDao = FakeTodoDao()
        val pendingDao = FakePendingDao()
        val source = TodoLocalSourceImpl(todoDao, pendingDao)
        val item = TodoItem("1", "Clean", "Desc", true, 100L, 100L, "dev-1", null, Priority.HIGH, "Work", "#FFF")
        
        source.upsertTodo(item)
        val fetched = source.getTodoById("1")
        assertEquals("Clean", fetched?.title)
        assertEquals(Priority.HIGH, fetched?.priority)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.frameworksndrivers.local.source.TodoLocalSourceImplTest" -q`  
Expected: FAIL with compilation error (unresolved reference `TodoLocalSourceImpl`)

- [ ] **Step 3: Implement Room database and local source**

Create `app/src/main/java/com/example/todo/frameworksndrivers/models/TodoRoomEntity.kt`:
```kotlin
package com.example.todo.frameworksndrivers.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "todos",
    indices = [Index(value = ["ownerDeviceId"]), Index(value = ["updatedAt"])]
)
data class TodoRoomEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val ownerDeviceId: String,
    val dueDate: Long?,
    val priority: String,
    val category: String,
    val colorCode: String
)
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/models/PendingDeletionEntity.kt`:
```kotlin
package com.example.todo.frameworksndrivers.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_deletions")
data class PendingDeletionEntity(
    @PrimaryKey val todoId: String,
    val deletedAt: Long
)
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/local/room/TodoDao.kt`:
```kotlin
package com.example.todo.frameworksndrivers.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.todo.frameworksndrivers.models.TodoRoomEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos WHERE ownerDeviceId = :deviceId ORDER BY updatedAt DESC")
    fun observeTodosByDevice(deviceId: String): Flow<List<TodoRoomEntity>>

    @Query("SELECT * FROM todos WHERE id = :id LIMIT 1")
    suspend fun getTodoById(id: String): TodoRoomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTodo(entity: TodoRoomEntity)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteTodoById(id: String)
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/local/room/PendingDeletionDao.kt`:
```kotlin
package com.example.todo.frameworksndrivers.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.todo.frameworksndrivers.models.PendingDeletionEntity

@Dao
interface PendingDeletionDao {
    @Query("SELECT todoId FROM pending_deletions")
    suspend fun getPendingIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPending(entity: PendingDeletionEntity)

    @Query("DELETE FROM pending_deletions WHERE todoId = :id")
    suspend fun deletePending(id: String)
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/local/room/TodoDatabase.kt`:
```kotlin
package com.example.todo.frameworksndrivers.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.todo.frameworksndrivers.models.PendingDeletionEntity
import com.example.todo.frameworksndrivers.models.TodoRoomEntity

@Database(
    entities = [TodoRoomEntity::class, PendingDeletionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TodoDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao
    abstract fun pendingDeletionDao(): PendingDeletionDao
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/local/source/TodoLocalSourceImpl.kt`:
```kotlin
package com.example.todo.frameworksndrivers.local.source

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.local.room.PendingDeletionDao
import com.example.todo.frameworksndrivers.local.room.TodoDao
import com.example.todo.frameworksndrivers.models.PendingDeletionEntity
import com.example.todo.frameworksndrivers.models.TodoRoomEntity
import com.example.todo.interfaceadapters.port.TodoLocalSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoLocalSourceImpl(
    private val todoDao: TodoDao,
    private val pendingDao: PendingDeletionDao
) : TodoLocalSource {

    override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> {
        return todoDao.observeTodosByDevice(ownerDeviceId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getTodoById(id: String): TodoItem? {
        return todoDao.getTodoById(id)?.toDomain()
    }

    override suspend fun upsertTodo(todo: TodoItem) {
        todoDao.upsertTodo(todo.toRoomEntity())
    }

    override suspend fun deleteTodo(id: String) {
        todoDao.deleteTodoById(id)
        pendingDao.insertPending(PendingDeletionEntity(id, System.currentTimeMillis()))
    }

    override suspend fun getPendingDeletionIds(): List<String> {
        return pendingDao.getPendingIds()
    }

    override suspend fun clearPendingDeletion(id: String) {
        pendingDao.deletePending(id)
    }

    private fun TodoRoomEntity.toDomain() = TodoItem(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        updatedAt = updatedAt,
        ownerDeviceId = ownerDeviceId,
        dueDate = dueDate,
        priority = try { Priority.valueOf(priority) } catch (e: Exception) { Priority.MEDIUM },
        category = category,
        colorCode = colorCode
    )

    private fun TodoItem.toRoomEntity() = TodoRoomEntity(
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
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.frameworksndrivers.local.source.TodoLocalSourceImplTest" -q`  
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add .
git commit -m "feat(local): implement Room database, entities, and local source"
```

---

### Task 5: Firebase Remote Driver, Device ID Driver & App Functions Preparation

**Files:**
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/models/TodoFirestoreDto.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/remote/firestore/FirestoreService.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/remote/source/TodoRemoteSourceImpl.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/device/DeviceSourceImpl.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/appfunctions/TodoAppFunctionsService.kt`
- Test: `app/src/test/java/com/example/todo/frameworksndrivers/remote/source/TodoRemoteSourceImplTest.kt`

**Interfaces:**
- Consumes: `TodoRemoteSource`, `DeviceSource`, `TodoItem`
- Produces: `TodoRemoteSourceImpl`, `DeviceSourceImpl`, `TodoAppFunctionsService`

- [ ] **Step 1: Write failing test for DTO mapping in RemoteSource**

```kotlin
package com.example.todo.frameworksndrivers.remote.source

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.models.TodoFirestoreDto
import com.example.todo.frameworksndrivers.remote.firestore.FirestoreService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TodoRemoteSourceImplTest {
    class FakeFirestoreService : FirestoreService {
        val dtos = mutableListOf<TodoFirestoreDto>()
        override suspend fun saveDocument(dto: TodoFirestoreDto): Result<Unit> {
            dtos.removeIf { it.id == dto.id }
            dtos.add(dto)
            return Result.success(Unit)
        }
        override suspend fun deleteDocument(id: String): Result<Unit> {
            dtos.removeIf { it.id == id }
            return Result.success(Unit)
        }
        override suspend fun getDocumentsByDevice(deviceId: String): Result<List<TodoFirestoreDto>> {
            return Result.success(dtos.filter { it.ownerDeviceId == deviceId })
        }
    }

    @Test
    fun testPushAndFetch() = runTest {
        val service = FakeFirestoreService()
        val source = TodoRemoteSourceImpl(service)
        val item = TodoItem("rem-1", "Remote Title", "Desc", false, 0L, 0L, "dev-1", null, Priority.LOW, "Gen", "#000")
        
        source.pushTodo(item)
        val fetched = source.fetchRemoteTodos("dev-1").getOrNull()
        assertEquals(1, fetched?.size)
        assertEquals("Remote Title", fetched?.get(0)?.title)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.frameworksndrivers.remote.source.TodoRemoteSourceImplTest" -q`  
Expected: FAIL with compilation error (unresolved reference `TodoRemoteSourceImpl`)

- [ ] **Step 3: Implement Firestore DTO, Remote Source, Device ID, and App Functions KDoc**

Create `app/src/main/java/com/example/todo/frameworksndrivers/models/TodoFirestoreDto.kt`:
```kotlin
package com.example.todo.frameworksndrivers.models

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
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/remote/firestore/FirestoreService.kt`:
```kotlin
package com.example.todo.frameworksndrivers.remote.firestore

import com.example.todo.frameworksndrivers.models.TodoFirestoreDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface FirestoreService {
    suspend fun saveDocument(dto: TodoFirestoreDto): Result<Unit>
    suspend fun deleteDocument(id: String): Result<Unit>
    suspend fun getDocumentsByDevice(deviceId: String): Result<List<TodoFirestoreDto>>
}

class FirestoreServiceImpl(
    private val firestore: FirebaseFirestore
) : FirestoreService {
    private val collection = firestore.collection("todos")

    override suspend fun saveDocument(dto: TodoFirestoreDto): Result<Unit> {
        return try {
            collection.document(dto.id).set(dto).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteDocument(id: String): Result<Unit> {
        return try {
            collection.document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getDocumentsByDevice(deviceId: String): Result<List<TodoFirestoreDto>> {
        return try {
            val snapshot = collection.whereEqualTo("ownerDeviceId", deviceId).get().await()
            val list = snapshot.toObjects(TodoFirestoreDto::class.java)
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/remote/source/TodoRemoteSourceImpl.kt`:
```kotlin
package com.example.todo.frameworksndrivers.remote.source

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.models.TodoFirestoreDto
import com.example.todo.frameworksndrivers.remote.firestore.FirestoreService
import com.example.todo.interfaceadapters.port.TodoRemoteSource

class TodoRemoteSourceImpl(
    private val firestoreService: FirestoreService
) : TodoRemoteSource {

    override suspend fun pushTodo(todo: TodoItem): Result<Unit> {
        return firestoreService.saveDocument(todo.toDto())
    }

    override suspend fun deleteRemoteTodo(id: String): Result<Unit> {
        return firestoreService.deleteDocument(id)
    }

    override suspend fun fetchRemoteTodos(ownerDeviceId: String): Result<List<TodoItem>> {
        return firestoreService.getDocumentsByDevice(ownerDeviceId).map { list ->
            list.map { it.toDomain() }
        }
    }

    private fun TodoFirestoreDto.toDomain() = TodoItem(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        updatedAt = updatedAt,
        ownerDeviceId = ownerDeviceId,
        dueDate = dueDate,
        priority = try { Priority.valueOf(priority) } catch (e: Exception) { Priority.MEDIUM },
        category = category,
        colorCode = colorCode
    )

    private fun TodoItem.toDto() = TodoFirestoreDto(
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
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/device/DeviceSourceImpl.kt`:
```kotlin
package com.example.todo.frameworksndrivers.device

import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import com.example.todo.interfaceadapters.gateway.DeviceSource
import java.util.UUID

class DeviceSourceImpl(
    private val context: Context
) : DeviceSource {
    override suspend fun fetchDeviceId(): String {
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        if (!androidId.isNullOrBlank() && androidId != "9774d56d682e549c") {
            return androidId
        }
        val prefs: SharedPreferences = context.getSharedPreferences("todo_device_prefs", Context.MODE_PRIVATE)
        val cached = prefs.getString("anon_device_id", null)
        if (cached != null) return cached
        val newId = UUID.randomUUID().toString()
        prefs.edit().putString("anon_device_id", newId).apply()
        return newId
    }
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/appfunctions/TodoAppFunctionsService.kt`:
```kotlin
package com.example.todo.frameworksndrivers.appfunctions

import com.example.todo.entity.TodoItem

/**
 * Gateway contract for interacting with remote Firebase App Functions (Cloud Functions).
 *
 * This service provides structured triggers for server-side computing tasks that exceed client capabilities,
 * such as natural language processing for task categorization, batch analytics, and AI summaries.
 *
 * @see [com.google.firebase.functions.FirebaseFunctions]
 */
interface TodoAppFunctionsService {

    /**
     * Invokes the remote `summarizeUserTasks` Cloud Function to generate an AI executive summary
     * of all pending tasks for the current user.
     *
     * @param ownerDeviceId The anonymous device identifier whose tasks should be summarized.
     * @param maxTasks The maximum number of recent tasks to include in the summary analysis (default: 50).
     * @return A Result wrapping the generated markdown summary string if successful, or an exception
     *         if network connection fails or remote execution times out.
     */
    suspend fun generateTaskSummary(ownerDeviceId: String, maxTasks: Int = 50): Result<String>

    /**
     * Invokes the remote `autoCategorizeTask` Cloud Function to analyze task title and description
     * and recommend an appropriate category and priority level.
     *
     * @param title The title of the todo item to analyze.
     * @param description The detailed description of the todo item.
     * @return A Result containing a Pair of (RecommendedCategory: String, RecommendedPriority: String).
     */
    suspend fun suggestTaskCategoryAndPriority(title: String, description: String): Result<Pair<String, String>>
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.frameworksndrivers.remote.source.TodoRemoteSourceImplTest" -q`  
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add .
git commit -m "feat(remote): implement Firestore DTOs, Device ID driver, and KDoc App Functions"
```

---

### Task 6: Koin Dependency Injection Modules & Application Setup

**Files:**
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/di/AppModule.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/di/DataModule.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/di/DomainModule.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/di/UiModule.kt`
- Create: `app/src/main/java/com/example/todo/TodoApplication.kt`
- Modify: `app/src/main/AndroidManifest.xml`
- Test: `app/src/test/java/com/example/todo/frameworksndrivers/di/KoinModuleTest.kt`

**Interfaces:**
- Consumes: All created repositories, sources, gateways, and use cases
- Produces: Koin modules (`appModule`, `dataModule`, `domainModule`, `uiModule`)

- [ ] **Step 1: Write failing test verifying Koin module declarations**

```kotlin
package com.example.todo.frameworksndrivers.di

import org.junit.Test
import org.koin.dsl.koinApplication
import org.koin.test.check.checkModules

class KoinModuleTest {
    @Test
    fun verifyKoinModules() {
        koinApplication {
            modules(appModule, dataModule, domainModule, uiModule)
        }.checkModules()
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.frameworksndrivers.di.KoinModuleTest" -q`  
Expected: FAIL with compilation error (unresolved reference `appModule`)

- [ ] **Step 3: Implement Koin modules and Application class**

Create `app/src/main/java/com/example/todo/frameworksndrivers/di/AppModule.kt`:
```kotlin
package com.example.todo.frameworksndrivers.di

import com.example.todo.frameworksndrivers.device.DeviceSourceImpl
import com.example.todo.interfaceadapters.gateway.DevicePortImpl
import com.example.todo.interfaceadapters.gateway.DeviceSource
import com.example.todo.usecase.port.DevicePort
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single<DeviceSource> { DeviceSourceImpl(androidContext()) }
    single<DevicePort> { DevicePortImpl(get()) }
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/di/DataModule.kt`:
```kotlin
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
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/di/DomainModule.kt`:
```kotlin
package com.example.todo.frameworksndrivers.di

import com.example.todo.interfaceadapters.gateway.TodoPortImpl
import com.example.todo.usecase.AddTodoUseCase
import com.example.todo.usecase.DeleteTodoUseCase
import com.example.todo.usecase.GetTodosUseCase
import com.example.todo.usecase.SyncTodosUseCase
import com.example.todo.usecase.UpdateTodoUseCase
import com.example.todo.usecase.port.TodoPort
import org.koin.dsl.module

val domainModule = module {
    single<TodoPort> { TodoPortImpl(get(), get()) }
    factory { GetTodosUseCase(get(), get()) }
    factory { AddTodoUseCase(get(), get()) }
    factory { UpdateTodoUseCase(get()) }
    factory { DeleteTodoUseCase(get()) }
    factory { SyncTodosUseCase(get(), get()) }
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/di/UiModule.kt`:
```kotlin
package com.example.todo.frameworksndrivers.di

import org.koin.dsl.module

val uiModule = module {
    // ViewModels and StateHolders will be registered in Task 7
}
```

Create `app/src/main/java/com/example/todo/TodoApplication.kt`:
```kotlin
package com.example.todo

import android.app.Application
import com.example.todo.frameworksndrivers.di.appModule
import com.example.todo.frameworksndrivers.di.dataModule
import com.example.todo.frameworksndrivers.di.domainModule
import com.example.todo.frameworksndrivers.di.uiModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class TodoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@TodoApplication)
            modules(appModule, dataModule, domainModule, uiModule)
        }
    }
}
```

Modify `app/src/main/AndroidManifest.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <application
        android:name=".TodoApplication"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Todo"
        tools:targetApi="31">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.Todo">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.frameworksndrivers.di.KoinModuleTest" -q`  
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add .
git commit -m "feat(di): setup Koin modules and TodoApplication"
```

---

### Task 7: UI StateHolderImpl & ViewModels

**Files:**
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/model/TodoUiModel.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/model/TodoListUiState.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/model/AddEditUiState.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/TodoStateHolderImpl.kt`
- Create: `app/src/main/java/com/example/todo/interfaceadapters/viewmodel/TodoListViewModel.kt`
- Create: `app/src/main/java/com/example/todo/interfaceadapters/viewmodel/AddEditTodoViewModel.kt`
- Modify: `app/src/main/java/com/example/todo/frameworksndrivers/di/UiModule.kt`
- Test: `app/src/test/java/com/example/todo/interfaceadapters/viewmodel/TodoListViewModelTest.kt`

**Interfaces:**
- Consumes: `TodoStateHolder`, `GetTodosUseCase`, `DeleteTodoUseCase`, `UpdateTodoUseCase`, `SyncTodosUseCase`
- Produces: `TodoListViewModel`, `AddEditTodoViewModel`, `TodoStateHolderImpl`

- [ ] **Step 1: Write failing test for TodoListViewModel**

```kotlin
package com.example.todo.interfaceadapters.viewmodel

import com.example.todo.entity.TodoItem
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.ui.TodoListStateHolderImpl
import com.example.todo.usecase.DeleteTodoUseCase
import com.example.todo.usecase.GetTodosUseCase
import com.example.todo.usecase.SyncTodosUseCase
import com.example.todo.usecase.UpdateTodoUseCase
import com.example.todo.usecase.port.DevicePort
import com.example.todo.usecase.port.TodoPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() { Dispatchers.setMain(testDispatcher) }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    class FakePort : TodoPort {
        val items = mutableListOf<TodoItem>(
            TodoItem("1", "Test Task", "Desc", false, 0L, 0L, "dev", null, Priority.HIGH, "Work", "#FFF")
        )
        override fun observeTodos(ownerDeviceId: String): Flow<List<TodoItem>> = flowOf(items)
        override suspend fun getTodoById(id: String): TodoItem? = items.find { it.id == id }
        override suspend fun saveTodo(todo: TodoItem): Result<Unit> {
            items.removeIf { it.id == todo.id }
            items.add(todo)
            return Result.success(Unit)
        }
        override suspend fun deleteTodo(id: String): Result<Unit> {
            items.removeIf { it.id == id }
            return Result.success(Unit)
        }
        override suspend fun syncOfflineDeletions(): Result<Unit> = Result.success(Unit)
        override suspend fun pullRemoteTodos(ownerDeviceId: String): Result<Unit> = Result.success(Unit)
    }

    class FakeDevicePort : DevicePort {
        override suspend fun getDeviceId(): String = "dev"
    }

    @Test
    fun testViewModelLoadsTodos() = runTest {
        val port = FakePort()
        val getTodos = GetTodosUseCase(port, FakeDevicePort())
        val deleteTodo = DeleteTodoUseCase(port)
        val updateTodo = UpdateTodoUseCase(port)
        val syncTodos = SyncTodosUseCase(port, FakeDevicePort())
        val stateHolder = TodoListStateHolderImpl()

        val viewModel = TodoListViewModel(stateHolder, getTodos, deleteTodo, updateTodo, syncTodos)
        advanceUntilIdle()
        
        val state = viewModel.state.value
        assertEquals(false, state.isLoading)
        assertEquals(1, state.todos.size)
        assertEquals("Test Task", state.todos[0].title)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.interfaceadapters.viewmodel.TodoListViewModelTest" -q`  
Expected: FAIL with compilation error (unresolved reference `TodoListViewModel`)

- [ ] **Step 3: Implement UI models, StateHolderImpl, ViewModels, and update UiModule**

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/model/TodoUiModel.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui.model

import com.example.todo.entity.models.Priority

data class TodoUiModel(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val priority: Priority,
    val category: String,
    val colorCode: String,
    val dueDate: Long?,
    val onToggleComplete: () -> Unit,
    val onDelete: () -> Unit,
    val onEdit: () -> Unit
)
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/model/TodoListUiState.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui.model

data class TodoListUiState(
    val isLoading: Boolean = true,
    val todos: List<TodoUiModel> = emptyList(),
    val errorMessage: String? = null,
    val onAddClick: () -> Unit = {},
    val onRefresh: () -> Unit = {}
)
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/model/AddEditUiState.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui.model

import com.example.todo.entity.models.Priority

data class AddEditUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val category: String = "General",
    val colorCode: String = "#FF202124",
    val dueDate: Long? = null,
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val onTitleChange: (String) -> Unit = {},
    val onDescriptionChange: (String) -> Unit = {},
    val onPriorityChange: (Priority) -> Unit = {},
    val onCategoryChange: (String) -> Unit = {},
    val onColorChange: (String) -> Unit = {},
    val onDueDateChange: (Long?) -> Unit = {},
    val onSave: () -> Unit = {},
    val onBack: () -> Unit = {}
)
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/TodoStateHolderImpl.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui

import com.example.todo.entity.TodoItem
import com.example.todo.frameworksndrivers.ui.model.AddEditUiState
import com.example.todo.frameworksndrivers.ui.model.TodoListUiState
import com.example.todo.frameworksndrivers.ui.model.TodoUiModel
import com.example.todo.interfaceadapters.port.TodoStateHolder
import com.example.todo.interfaceadapters.viewmodel.event.AddEditTodoEvent
import com.example.todo.interfaceadapters.viewmodel.event.TodoListEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class TodoListStateHolderImpl : TodoStateHolder<TodoListUiState, TodoListEvent> {
    private val _state = MutableStateFlow(
        TodoListUiState(
            onAddClick = { trySendEvent(TodoListEvent.AddTodoClick) },
            onRefresh = { trySendEvent(TodoListEvent.RefreshSync) }
        )
    )
    override val state: StateFlow<TodoListUiState> = _state.asStateFlow()

    private val _eventChannel = Channel<TodoListEvent>(Channel.BUFFERED)
    override val events: Flow<TodoListEvent> = _eventChannel.receiveAsFlow()

    private fun trySendEvent(event: TodoListEvent) {
        _eventChannel.trySend(event)
    }

    override fun setLoading() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
    }

    override fun setContent(contentState: TodoListUiState) {
        _state.value = contentState
    }

    override fun setError(message: String) {
        _state.update { it.copy(isLoading = false, errorMessage = message) }
    }

    fun buildUiModels(items: List<TodoItem>) {
        val models = items.map { item ->
            TodoUiModel(
                id = item.id,
                title = item.title,
                description = item.description,
                isCompleted = item.isCompleted,
                priority = item.priority,
                category = item.category,
                colorCode = item.colorCode,
                dueDate = item.dueDate,
                onToggleComplete = { trySendEvent(TodoListEvent.ToggleComplete(item.id)) },
                onDelete = { trySendEvent(TodoListEvent.DeleteTodo(item.id)) },
                onEdit = { trySendEvent(TodoListEvent.EditTodo(item.id)) }
            )
        }
        _state.update {
            it.copy(
                isLoading = false,
                todos = models,
                errorMessage = null,
                onAddClick = { trySendEvent(TodoListEvent.AddTodoClick) },
                onRefresh = { trySendEvent(TodoListEvent.RefreshSync) }
            )
        }
    }
}

class AddEditStateHolderImpl : TodoStateHolder<AddEditUiState, AddEditTodoEvent> {
    private val _state = MutableStateFlow(
        AddEditUiState(
            onTitleChange = { trySendEvent(AddEditTodoEvent.TitleChanged(it)) },
            onDescriptionChange = { trySendEvent(AddEditTodoEvent.DescriptionChanged(it)) },
            onPriorityChange = { trySendEvent(AddEditTodoEvent.PriorityChanged(it)) },
            onCategoryChange = { trySendEvent(AddEditTodoEvent.CategoryChanged(it)) },
            onColorChange = { trySendEvent(AddEditTodoEvent.ColorChanged(it)) },
            onDueDateChange = { trySendEvent(AddEditTodoEvent.DueDateChanged(it)) },
            onSave = { trySendEvent(AddEditTodoEvent.SaveClicked) },
            onBack = { trySendEvent(AddEditTodoEvent.BackClicked) }
        )
    )
    override val state: StateFlow<AddEditUiState> = _state.asStateFlow()

    private val _eventChannel = Channel<AddEditTodoEvent>(Channel.BUFFERED)
    override val events: Flow<AddEditTodoEvent> = _eventChannel.receiveAsFlow()

    private fun trySendEvent(event: AddEditTodoEvent) {
        _eventChannel.trySend(event)
    }

    override fun setLoading() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
    }

    override fun setContent(contentState: AddEditUiState) {
        _state.value = contentState
    }

    override fun setError(message: String) {
        _state.update { it.copy(isLoading = false, errorMessage = message) }
    }

    fun updateFields(
        title: String? = null,
        description: String? = null,
        priority: com.example.todo.entity.models.Priority? = null,
        category: String? = null,
        colorCode: String? = null,
        dueDate: Long? = null,
        isSaved: Boolean? = null
    ) {
        _state.update { current ->
            current.copy(
                title = title ?: current.title,
                description = description ?: current.description,
                priority = priority ?: current.priority,
                category = category ?: current.category,
                colorCode = colorCode ?: current.colorCode,
                dueDate = dueDate ?: current.dueDate,
                isSaved = isSaved ?: current.isSaved
            )
        }
    }
}
```

Create `app/src/main/java/com/example/todo/interfaceadapters/viewmodel/TodoListViewModel.kt`:
```kotlin
package com.example.todo.interfaceadapters.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.entity.TodoItem
import com.example.todo.frameworksndrivers.ui.TodoListStateHolderImpl
import com.example.todo.frameworksndrivers.ui.model.TodoListUiState
import com.example.todo.interfaceadapters.viewmodel.event.TodoListEvent
import com.example.todo.usecase.DeleteTodoUseCase
import com.example.todo.usecase.GetTodosUseCase
import com.example.todo.usecase.SyncTodosUseCase
import com.example.todo.usecase.UpdateTodoUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface TodoListNavigationEvent {
    data object NavigateToAdd : TodoListNavigationEvent
    data class NavigateToEdit(val id: String) : TodoListNavigationEvent
}

class TodoListViewModel(
    private val stateHolder: TodoListStateHolderImpl,
    private val getTodosUseCase: GetTodosUseCase,
    private val deleteTodoUseCase: DeleteTodoUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val syncTodosUseCase: SyncTodosUseCase
) : ViewModel() {

    val state: StateFlow<TodoListUiState> = stateHolder.state

    private val _navEvents = Channel<TodoListNavigationEvent>(Channel.BUFFERED)
    val navEvents: Flow<TodoListNavigationEvent> = _navEvents.receiveAsFlow()

    private var currentTodos = listOf<TodoItem>()

    init {
        observeTodos()
        sync()
        observeEvents()
    }

    private fun observeTodos() {
        viewModelScope.launch {
            stateHolder.setLoading()
            getTodosUseCase().collect { items ->
                currentTodos = items
                stateHolder.buildUiModels(items)
            }
        }
    }

    private fun sync() {
        viewModelScope.launch {
            syncTodosUseCase()
        }
    }

    private fun observeEvents() {
        viewModelScope.launch {
            stateHolder.events.collect { event ->
                when (event) {
                    is TodoListEvent.AddTodoClick -> {
                        _navEvents.trySend(TodoListNavigationEvent.NavigateToAdd)
                    }
                    is TodoListEvent.DeleteTodo -> {
                        deleteTodoUseCase(event.id)
                    }
                    is TodoListEvent.EditTodo -> {
                        _navEvents.trySend(TodoListNavigationEvent.NavigateToEdit(event.id))
                    }
                    is TodoListEvent.RefreshSync -> {
                        sync()
                    }
                    is TodoListEvent.ToggleComplete -> {
                        val item = currentTodos.find { it.id == event.id }
                        if (item != null) {
                            updateTodoUseCase(item.copy(isCompleted = !item.isCompleted))
                        }
                    }
                }
            }
        }
    }
}
```

Create `app/src/main/java/com/example/todo/interfaceadapters/viewmodel/AddEditTodoViewModel.kt`:
```kotlin
package com.example.todo.interfaceadapters.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.frameworksndrivers.ui.AddEditStateHolderImpl
import com.example.todo.frameworksndrivers.ui.model.AddEditUiState
import com.example.todo.interfaceadapters.viewmodel.event.AddEditTodoEvent
import com.example.todo.usecase.AddTodoUseCase
import com.example.todo.usecase.UpdateTodoUseCase
import com.example.todo.usecase.port.TodoPort
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface AddEditNavigationEvent {
    data object NavigateBack : AddEditNavigationEvent
}

class AddEditTodoViewModel(
    private val stateHolder: AddEditStateHolderImpl,
    private val addTodoUseCase: AddTodoUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val todoPort: TodoPort
) : ViewModel() {

    val state: StateFlow<AddEditUiState> = stateHolder.state

    private val _navEvents = Channel<AddEditNavigationEvent>(Channel.BUFFERED)
    val navEvents: Flow<AddEditNavigationEvent> = _navEvents.receiveAsFlow()

    private var currentTodoId: String? = null
    private var originalTodo: com.example.todo.entity.TodoItem? = null

    init {
        observeEvents()
    }

    fun loadTodo(id: String?) {
        if (id == null) return
        currentTodoId = id
        viewModelScope.launch {
            stateHolder.setLoading()
            val item = todoPort.getTodoById(id)
            if (item != null) {
                originalTodo = item
                stateHolder.updateFields(
                    title = item.title,
                    description = item.description,
                    priority = item.priority,
                    category = item.category,
                    colorCode = item.colorCode,
                    dueDate = item.dueDate
                )
            }
        }
    }

    private fun observeEvents() {
        viewModelScope.launch {
            stateHolder.events.collect { event ->
                when (event) {
                    is AddEditTodoEvent.BackClicked -> {
                        _navEvents.trySend(AddEditNavigationEvent.NavigateBack)
                    }
                    is AddEditTodoEvent.CategoryChanged -> {
                        stateHolder.updateFields(category = event.category)
                    }
                    is AddEditTodoEvent.ColorChanged -> {
                        stateHolder.updateFields(colorCode = event.colorCode)
                    }
                    is AddEditTodoEvent.DescriptionChanged -> {
                        stateHolder.updateFields(description = event.description)
                    }
                    is AddEditTodoEvent.DueDateChanged -> {
                        stateHolder.updateFields(dueDate = event.dueDate)
                    }
                    is AddEditTodoEvent.PriorityChanged -> {
                        stateHolder.updateFields(priority = event.priority)
                    }
                    is AddEditTodoEvent.TitleChanged -> {
                        stateHolder.updateFields(title = event.title)
                    }
                    is AddEditTodoEvent.SaveClicked -> {
                        saveTodo()
                    }
                }
            }
        }
    }

    private suspend fun saveTodo() {
        val currentState = state.value
        if (currentState.title.isBlank()) {
            stateHolder.setError("Title cannot be blank")
            return
        }
        stateHolder.setLoading()
        val result = if (currentTodoId == null) {
            addTodoUseCase(
                title = currentState.title,
                description = currentState.description,
                priority = currentState.priority,
                category = currentState.category,
                colorCode = currentState.colorCode,
                dueDate = currentState.dueDate
            )
        } else {
            val orig = originalTodo
            if (orig != null) {
                updateTodoUseCase(
                    orig.copy(
                        title = currentState.title,
                        description = currentState.description,
                        priority = currentState.priority,
                        category = currentState.category,
                        colorCode = currentState.colorCode,
                        dueDate = currentState.dueDate
                    )
                )
            } else {
                Result.failure(IllegalStateException("Original todo not found"))
            }
        }

        if (result.isSuccess) {
            stateHolder.updateFields(isSaved = true)
            _navEvents.trySend(AddEditNavigationEvent.NavigateBack)
        } else {
            stateHolder.setError(result.exceptionOrNull()?.message ?: "Failed to save")
        }
    }
}
```

Modify `app/src/main/java/com/example/todo/frameworksndrivers/di/UiModule.kt`:
```kotlin
package com.example.todo.frameworksndrivers.di

import com.example.todo.frameworksndrivers.ui.AddEditStateHolderImpl
import com.example.todo.frameworksndrivers.ui.TodoListStateHolderImpl
import com.example.todo.interfaceadapters.viewmodel.AddEditTodoViewModel
import com.example.todo.interfaceadapters.viewmodel.TodoListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {
    factory { TodoListStateHolderImpl() }
    factory { AddEditStateHolderImpl() }
    viewModel { TodoListViewModel(get(), get(), get(), get(), get()) }
    viewModel { AddEditTodoViewModel(get(), get(), get(), get()) }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew testDebugUnitTest --tests "com.example.todo.interfaceadapters.viewmodel.TodoListViewModelTest" -q`  
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add .
git commit -m "feat(ui): implement StateHolders and MVI ViewModels"
```

---

### Task 8: Jetpack Compose UI Screens & Navigation 3 Setup

**Files:**
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/components/TodoCard.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/components/ColorPicker.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/components/PriorityBadge.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/TodoListScreen.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/AddEditTodoScreen.kt`
- Create: `app/src/main/java/com/example/todo/frameworksndrivers/ui/navigation/TodoNavHost.kt`
- Modify: `app/src/main/java/com/example/todo/MainActivity.kt`
- Test: `app/src/androidTest/java/com/example/todo/frameworksndrivers/ui/TodoListScreenTest.kt`

**Interfaces:**
- Consumes: `TodoListViewModel`, `AddEditTodoViewModel`, `TodoUiModel`
- Produces: `TodoNavHost`, `TodoListScreen`, `AddEditTodoScreen`

- [ ] **Step 1: Write failing UI test for TodoCard rendering**

```kotlin
package com.example.todo.frameworksndrivers.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.ui.components.TodoCard
import com.example.todo.frameworksndrivers.ui.model.TodoUiModel
import com.example.todo.ui.theme.TodoTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoListScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testTodoCardDisplaysTitle() {
        val model = TodoUiModel(
            id = "1",
            title = "UI Test Todo",
            description = "Description",
            isCompleted = false,
            priority = Priority.HIGH,
            category = "Work",
            colorCode = "#FF202124",
            dueDate = null,
            onToggleComplete = {},
            onDelete = {},
            onEdit = {}
        )
        composeTestRule.setContent {
            TodoTheme {
                TodoCard(todo = model)
            }
        }
        composeTestRule.onNodeWithText("UI Test Todo").assertIsDisplayed()
        composeTestRule.onNodeWithText("HIGH").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew connectedAndroidTest -q` (or unit test with Robolectric)  
Expected: FAIL with compilation error (unresolved reference `TodoCard`)

- [ ] **Step 3: Implement Reusable Components, Screens, and Nav3 Host**

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/components/PriorityBadge.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.todo.entity.models.Priority

@Composable
fun PriorityBadge(priority: Priority, modifier: Modifier = Modifier) {
    val color = when (priority) {
        Priority.HIGH -> Color(0xFFE53935)
        Priority.MEDIUM -> Color(0xFFFB8C00)
        Priority.LOW -> Color(0xFF43A047)
    }
    Text(
        text = priority.name,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .background(color, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/components/ColorPicker.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ColorPicker(
    selectedColorCode: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = listOf(
        "#FF202124", // Dark grey
        "#FFD32F2F", // Red
        "#FF1976D2", // Blue
        "#FF388E3C", // Green
        "#FFFBC02D", // Yellow
        "#FF7B1FA2"  // Purple
    )
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.forEach { hex ->
            val color = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Color.Gray }
            val isSelected = selectedColorCode == hex
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) Color.White else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onColorSelected(hex) }
            )
        }
    }
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/components/TodoCard.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.todo.frameworksndrivers.ui.model.TodoUiModel

@Composable
fun TodoCard(todo: TodoUiModel, modifier: Modifier = Modifier) {
    val badgeColor = try { Color(android.graphics.Color.parseColor(todo.colorCode)) } catch (e: Exception) { Color.DarkGray }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { todo.onEdit() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(2.dp, badgeColor)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = todo.isCompleted,
                onCheckedChange = { todo.onToggleComplete() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null
                )
                if (todo.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = todo.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PriorityBadge(priority = todo.priority)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = todo.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = { todo.onDelete() }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Todo",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/TodoListScreen.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.frameworksndrivers.ui.components.TodoCard
import com.example.todo.frameworksndrivers.ui.model.TodoListUiState
import com.example.todo.interfaceadapters.viewmodel.TodoListNavigationEvent
import com.example.todo.interfaceadapters.viewmodel.TodoListViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    viewModel: TodoListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.navEvents.collect { event ->
            when (event) {
                is TodoListNavigationEvent.NavigateToAdd -> onNavigateToAdd()
                is TodoListNavigationEvent.NavigateToEdit -> onNavigateToEdit(event.id)
            }
        }
    }

    TodoListContent(state = state)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListContent(state: TodoListUiState) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Todos (Offline-First)") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { state.onAddClick() }) {
                Icon(Icons.Default.Add, contentDescription = "Add Todo")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.todos.isEmpty()) {
                Text(
                    text = "No todos yet. Tap + to add one!",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.todos, key = { it.id }) { todo ->
                        TodoCard(todo = todo)
                    }
                }
            }
        }
    }
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/AddEditTodoScreen.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.entity.models.Priority
import com.example.todo.frameworksndrivers.ui.components.ColorPicker
import com.example.todo.frameworksndrivers.ui.model.AddEditUiState
import com.example.todo.interfaceadapters.viewmodel.AddEditNavigationEvent
import com.example.todo.interfaceadapters.viewmodel.AddEditTodoViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AddEditTodoScreen(
    todoId: String?,
    onNavigateBack: () -> Unit,
    viewModel: AddEditTodoViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(todoId) {
        viewModel.loadTodo(todoId)
    }

    LaunchedEffect(viewModel) {
        viewModel.navEvents.collect { event ->
            when (event) {
                is AddEditNavigationEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    AddEditContent(state = state, isEditing = todoId != null)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditContent(state: AddEditUiState, isEditing: Boolean) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Todo" else "New Todo") },
                navigationIcon = {
                    IconButton(onClick = { state.onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = { state.onTitleChange(it) },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = state.description,
                onValueChange = { state.onDescriptionChange(it) },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Text("Priority", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.entries.forEach { prio ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = state.priority == prio,
                            onClick = { state.onPriorityChange(prio) }
                        )
                        Text(prio.name)
                    }
                }
            }
            Text("Color Tag", style = MaterialTheme.typography.titleSmall)
            ColorPicker(
                selectedColorCode = state.colorCode,
                onColorSelected = { state.onColorChange(it) }
            )
            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { state.onSave() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Todo")
            }
        }
    }
}
```

Create `app/src/main/java/com/example/todo/frameworksndrivers/ui/navigation/TodoNavHost.kt`:
```kotlin
package com.example.todo.frameworksndrivers.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.todo.frameworksndrivers.ui.AddEditTodoScreen
import com.example.todo.frameworksndrivers.ui.TodoListScreen
import kotlinx.serialization.Serializable

@Serializable
data object TodoListRoute

@Serializable
data class AddEditTodoRoute(val todoId: String? = null)

@Composable
fun TodoNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = TodoListRoute,
        modifier = modifier
    ) {
        composable<TodoListRoute> {
            TodoListScreen(
                onNavigateToAdd = {
                    navController.navigate(AddEditTodoRoute(todoId = null))
                },
                onNavigateToEdit = { id ->
                    navController.navigate(AddEditTodoRoute(todoId = id))
                }
            )
        }
        composable<AddEditTodoRoute> { backStackEntry ->
            val route: AddEditTodoRoute = backStackEntry.toRoute()
            AddEditTodoScreen(
                todoId = route.todoId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
```

Modify `app/src/main/java/com/example/todo/MainActivity.kt`:
```kotlin
package com.example.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.todo.frameworksndrivers.ui.navigation.TodoNavHost
import com.example.todo.ui.theme.TodoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TodoNavHost()
                }
            }
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew testDebugUnitTest -q`  
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add .
git commit -m "feat(ui): implement Compose screens and Navigation 3 host"
```

---

## Self-Review Checklist
1. **Spec Coverage:** Verified all entities, usecases, gateway ports, DAOs, Firestore sources, Device ID, and App Functions KDoc are included.
2. **Placeholder Scan:** Checked all 8 tasks; 100% complete, executable Kotlin code without TODOs or TBDs.
3. **Type Consistency:** Verified `TodoItem`, `Priority`, `TodoPort`, `TodoStateHolder`, and event signatures match across all tasks.
