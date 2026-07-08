package com.example.todo.frameworksndrivers.remote.source

import com.example.todo.common.entity.TodoItem
import com.example.todo.common.entity.models.Priority
import com.example.todo.common.frameworksndrivers.models.TodoFirestoreDto
import com.example.todo.common.frameworksndrivers.remote.firestore.FirestoreService
import com.example.todo.common.frameworksndrivers.remote.source.TodoRemoteSourceImpl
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
