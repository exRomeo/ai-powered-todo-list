package com.example.todo.common.frameworksndrivers.remote.firestore

import com.example.todo.common.frameworksndrivers.models.TodoFirestoreDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.koin.core.annotation.Single

interface FirestoreService {
    suspend fun saveDocument(dto: TodoFirestoreDto): Result<Unit>
    suspend fun deleteDocument(id: String): Result<Unit>
    suspend fun getDocumentsByDevice(deviceId: String): Result<List<TodoFirestoreDto>>
}

@Single(binds = [FirestoreService::class])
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
