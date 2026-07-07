# Offline-First Todo List Application - Clean Architecture Design Specification

**Date:** 2026-07-07  
**Status:** Approved  
**Author:** Antigravity & User Pair Programming  

---

## 1. Executive Summary & Core Requirements

This document specifies the architecture and technical design for an offline-first Todo List Android application built with modern Android development practices: Kotlin 2.0+, Jetpack Compose, Navigation 3, Room Database, Koin Dependency Injection, and Firebase Firestore.

### Core Capabilities
* **CRUD Functionality:** Full Create, Read, Update, and Delete operations for Todo tasks.
* **Offline-First Synchronization:** Local Room database serves as the Single Source of Truth (SSOT). Edits are written locally instantly and synchronized asynchronously with Firebase Firestore when online.
* **Anonymous User Identification:** Uses Android Device ID (`Settings.Secure.ANDROID_ID` with SharedPreferences UUID fallback) for zero-friction, anonymous user identification without authentication.
* **Clean Architecture / Ports & Adapters:** Strict Hexagonal layered architecture separating enterprise business rules (`entity`), application rules (`usecase`), interface adapters (`interfaceadapters`), and external frameworks/drivers (`frameworksndrivers`).
* **Advanced UI Architecture:** Enforces a three-collaborator relationship (`StateHolder` ↔ `ViewModel` ↔ `Screen`) inspired by modern MVI/MVVM patterns.
* **App Functions Preparation:** Deeply KDoc-documented service contracts prepared for future server-side Firebase Cloud Functions integration.

---

## 2. Package Hierarchy & Layer Responsibilities

The codebase is organized into four concentric rings under `com.example.todo`, enforcing strict dependency rules: inner layers know nothing about outer layers.

```text
com.example.todo/
├── entity/                            # Enterprise rules: Pure domain models
│   ├── TodoItem.kt                    # Core Todo domain model
│   └── models/
│       ├── Priority.kt                # Priority enum/value object
│       └── TodoCategory.kt            # Category model
│
├── usecase/                            # Application rules: Interactors & Ports
│   ├── GetTodosUseCase.kt             # Retrieves stream of todos
│   ├── AddTodoUseCase.kt              # Validates & creates new todo
│   ├── UpdateTodoUseCase.kt           # Updates existing todo
│   ├── DeleteTodoUseCase.kt           # Initiates deletion/tombstone flow
│   ├── SyncTodosUseCase.kt            # Orchestrates offline-to-online sync
│   └── port/                          # Outbound interfaces the use cases depend on
│       ├── TodoPort.kt                # Core repository port for CRUD & sync
│       └── DevicePort.kt              # Port for retrieving anonymous device ID
│
├── interfaceadapters/                  # Translates between usecase and outer world
│   ├── gateway/                       # Implements usecase/port/*Port -> calls frameworksndrivers source
│   │   ├── TodoPortImpl.kt            # Implements TodoPort (coordinates local & remote sources)
│   │   └── DevicePortImpl.kt          # Implements DevicePort
│   ├── port/                          # Interfaces frameworksndrivers must implement
│   │   ├── TodoLocalSource.kt         # Interface for Room offline storage
│   │   ├── TodoRemoteSource.kt        # Interface for Firestore sync & listeners
│   │   └── TodoStateHolder.kt         # Interface for UI state navigation/holding
│   └── viewmodel/                     # MVI/MVVM ViewModels
│       ├── TodoListViewModel.kt
│       ├── AddEditTodoViewModel.kt
│       └── event/                     # MVI User Intent / UI Events
│           ├── TodoListEvent.kt
│           └── AddEditTodoEvent.kt
│
└── frameworksndrivers/                 # Outermost layer: Android, network, DI, UI
    ├── di/                            # Koin DI modules
    │   ├── AppModule.kt               # Koin App/Device module
    │   ├── DataModule.kt              # Koin Room & Firestore sources module
    │   ├── DomainModule.kt            # Koin UseCase & Gateway module
    │   └── UiModule.kt                # Koin ViewModel & StateHolder module
    ├── models/                        # DTOs & Room Entities
    │   ├── TodoRoomEntity.kt          # Room @Entity for todos
    │   ├── PendingDeletionEntity.kt   # Room @Entity for offline deletion queue
    │   └── TodoFirestoreDto.kt        # Firestore serialization DTO
    ├── local/                         # Room database driver
    │   ├── room/
    │   │   ├── TodoDatabase.kt
    │   │   ├── TodoDao.kt
    │   │   └── PendingDeletionDao.kt
    │   └── source/
    │       └── TodoLocalSourceImpl.kt # Implements interfaceadapters/port/TodoLocalSource
    ├── remote/                        # Firebase Firestore driver
    │   ├── firestore/
    │   │   └── FirestoreService.kt    # Firestore collection references & snapshot managers
    │   └── source/
    │       └── TodoRemoteSourceImpl.kt # Implements interfaceadapters/port/TodoRemoteSource
    ├── device/                        # Hardware OS services
    │   └── DeviceSourceImpl.kt        # Retrieves Settings.Secure.ANDROID_ID / UUID
    ├── appfunctions/                  # Prepared stubs & KDoc contracts for Cloud Functions
    │   └── TodoAppFunctionsService.kt # Deeply KDoc'd interfaces for future App Functions
    └── ui/                            # Compose & Navigation 3 UI Layer
        ├── TodoListScreen.kt
        ├── AddEditTodoScreen.kt
        ├── TodoStateHolderImpl.kt     # Implements interfaceadapters/port/TodoStateHolder
        ├── components/                # Reusable UI widgets
        │   ├── TodoCard.kt
        │   ├── ColorPicker.kt
        │   └── PriorityBadge.kt
        └── model/                     # UI-specific state models
            ├── TodoListUiState.kt
            ├── TodoUiModel.kt
            └── AddEditUiState.kt
```

---

## 3. UI State Architecture (StateHolder ↔ ViewModel ↔ Screen)

To ensure high testability and clean separation between UI state persistence and business logic mediation, we enforce a three-collaborator pattern:

```dot
digraph UI_Architecture {
    rankdir=LR;
    node [shape=box, style=rounded];

    Screen [label="Composable Screen\n(frameworksndrivers/ui)\n• Collects ViewModel.state\n• Observes ViewModel.events\n• Dumb stateless rendering", shape=folder];
    ViewModel [label="ViewModel\n(interfaceadapters/viewmodel)\n• Re-exposes StateHolder.state\n• Subscribes to StateHolder.events\n• Mediates UseCases\n• Emits one-off ViewModelEvents", shape=box];
    StateHolder [label="StateHolder Interface\n(interfaceadapters/port)\n• state: StateFlow<UIState>\n• events: Flow<StateHolderEvent>\n• setLoading/setContent/setError()", shape=oval];
    StateHolderImpl [label="StateHolderImpl\n(frameworksndrivers/ui)\n• Wires UI callbacks to Channel\n• Builds Compose-facing UIState", shape=box];
    UseCase [label="UseCases\n(usecase/)", shape=oval];

    Screen -> ViewModel [label="observes state & events"];
    ViewModel -> StateHolder [label="calls setContent/setError\nobserves events"];
    StateHolderImpl -> StateHolder [label="implements", style=dashed];
    ViewModel -> UseCase [label="executes"];
}
```

### 1. StateHolder (`interfaceadapters/port/TodoStateHolder.kt`)
* Interface owning the UI's single source of truth.
* Exposes `val state: StateFlow<TodoListUiState>` and `val events: Flow<TodoListStateHolderEvent>`.
* Exposes mutator methods (`setLoading()`, `setContent()`, `setError()`) called by ViewModel.

### 2. StateHolderImpl (`frameworksndrivers/ui/TodoStateHolderImpl.kt`)
* Concrete implementation in `frameworksndrivers/ui` that builds framework-shaped Compose UI models.
* Holds `MutableStateFlow<TodoListUiState>` and `Channel<TodoListStateHolderEvent>`.
* Wires user interaction callbacks directly onto UI models:
  ```kotlin
  val uiModel = TodoUiModel(
      id = todo.id,
      title = todo.title,
      colorCode = todo.colorCode,
      onToggleComplete = { trySendEvent(TodoListStateHolderEvent.ToggleComplete(todo.id)) },
      onDelete = { trySendEvent(TodoListStateHolderEvent.DeleteTodo(todo.id)) },
      onEdit = { trySendEvent(TodoListStateHolderEvent.EditTodo(todo.id)) }
  )
  ```

### 3. ViewModel (`interfaceadapters/viewmodel/TodoListViewModel.kt`)
* Depends on `StateHolder` + `UseCases`.
* Re-exposes state: `val state = stateHolder.state`.
* Subscribes to `stateHolder.events`. When received, executes business logic via `UseCases` and pushes results back via `stateHolder.setContent()`.
* Emits one-off navigation/dialog side effects via a private `Channel<TodoListViewModelEvent>`.

### 4. Composable Screen (`frameworksndrivers/ui/TodoListScreen.kt`)
* Dumb composable host obtained via Koin `koinViewModel()`.
* Collects state via `collectAsStateWithLifecycle()` and renders stateless UI components.
* Observes ViewModel events for side effects. Never interacts with `StateHolder` directly.

---

## 4. Data Models & Offline-First Synchronization Engine

### 1. The Three Data Models
* **Pure Domain Model (`entity/TodoItem.kt`)**:
  ```kotlin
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
* **Room Local Entity (`frameworksndrivers/models/TodoRoomEntity.kt`)**: Annotated with `@Entity(tableName = "todos")` and indexes on `ownerDeviceId` and `updatedAt`.
* **Firestore Remote DTO (`frameworksndrivers/models/TodoFirestoreDto.kt`)**: Annotated with `@DocumentId` and default parameter values for Firebase deserialization.
* **Pending Deletion Queue (`frameworksndrivers/models/PendingDeletionEntity.kt`)**: Tracks hard-deleted IDs waiting for network reconnection: `@Entity(tableName = "pending_deletions")`.

### 2. Synchronization Flow
Room is the Single Source of Truth. All UI reads observe `TodoLocalSource.observeTodos()`.

```dot
digraph Sync_Flow {
    rankdir=TB;
    node [shape=box, style=rounded];

    UI [label="UI (ViewModel / Screen)\nReads ONLY from Room", shape=folder];
    Gateway [label="TodoPortImpl (Gateway)\nCoordinates Local & Remote", shape=box];
    Room [label="Room Database\n(SSOT: todos table\n+ pending_deletions)", shape=cylinder];
    Firestore [label="Firebase Firestore\n(Remote Cloud)", shape=cloud];

    UI -> Room [label="1. Observes local stream (Flow)"];
    UI -> Gateway [label="2. Mutates (Add/Edit/Delete)"];
    Gateway -> Room [label="3. Immediate local write / delete"];
    Gateway -> Firestore [label="4. Async push / delete\n(silently fails if offline)", style=dashed];
    Firestore -> Gateway [label="5. Real-time snapshot listener\n(pushes remote changes when online)"];
    Gateway -> Room [label="6. Last-Write-Wins (LWW)\nconflict resolution update"];
}
```

#### Write & Delete Flow
* **Write:** Immediately saves to Room (`upsertTodo()`). Asynchronously pushes to Firestore. If offline, fails silently while preserving local `updatedAt` timestamp.
* **Delete:** Immediately hard-deletes row from Room's `todos` table and inserts ID into `pending_deletions` table. Attempts remote Firestore deletion; if online, removes row from `pending_deletions` upon success.

#### Online Real-Time Sync (`SyncTodosUseCase`)
* **Queue Flush:** Processes all rows in `pending_deletions` against Firestore.
* **Real-Time Listener:** Listens to Firestore `todos` where `ownerDeviceId == deviceId`.
* **Conflict Resolution (Last-Write-Wins):** Compares timestamps. If `remote.updatedAt > local.updatedAt`, updates Room. If `local.updatedAt > remote.updatedAt`, pushes local version to Firestore.

---

## 5. Anonymous Device ID & App Functions Preparation

### 1. Device ID Provider (`frameworksndrivers/device/DeviceSourceImpl.kt`)
Retrieves `Settings.Secure.ANDROID_ID`. If null or equal to `"9774d56d682e549c"` (emulator bug), generates a UUID and caches it in `SharedPreferences` / DataStore. This ID serves as the partition key (`ownerDeviceId`) for all tasks.

### 2. App Functions Preparation (`frameworksndrivers/appfunctions/TodoAppFunctionsService.kt`)
Prepared with extensive KDoc contracts for future integration with Firebase Cloud Functions:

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
     * @throws com.google.firebase.functions.FirebaseFunctionsException if the server rejects the request.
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

---

## 6. Verification & Testing Strategy
* **Unit Testing:** Because ViewModels depend on `TodoStateHolder` and `TodoPort` interfaces, unit tests execute without Android framework dependencies using fast in-memory test doubles.
* **Integration Testing:** Room DAOs and Mappers verified using in-memory SQLite databases (`Room.inMemoryDatabaseBuilder`).
* **Sync Verification:** Offline scenarios tested by toggling network state and verifying that `pending_deletions` and timestamp-based LWW resolution correctly reconcile upon reconnection.
