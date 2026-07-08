package com.example.todo.common.frameworksndrivers.device

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.todo.common.interfaceadapters.gateway.DeviceSource
import org.koin.core.annotation.Single
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

@Single(binds = [DeviceSource::class])
class DeviceSourceImpl(
    private val context: Context
) : DeviceSource {
    override suspend fun fetchDeviceId(): String = withContext(Dispatchers.IO) {
        val prefs: SharedPreferences = context.getSharedPreferences("todo_device_prefs", Context.MODE_PRIVATE)
        val cached = prefs.getString("anon_device_id", null)
        if (cached != null) return@withContext cached
        val newId = UUID.randomUUID().toString()
        prefs.edit { putString("anon_device_id", newId) }
        newId
    }
}
