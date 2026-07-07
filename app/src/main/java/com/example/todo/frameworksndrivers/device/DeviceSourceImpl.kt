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
