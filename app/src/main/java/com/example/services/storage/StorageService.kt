package com.example.services.storage

import android.content.Context
import android.content.SharedPreferences

interface StorageService {
    fun getString(key: String, defaultValue: String = ""): String
    fun saveString(key: String, value: String)
    fun getSet(key: String, defaultValue: Set<String> = emptySet()): Set<String>
    fun saveSet(key: String, value: Set<String>)
    fun clear()
}

class SharedPreferencesStorageService(context: Context) : StorageService {
    private val prefs: SharedPreferences = context.getSharedPreferences("msc_app_prefs", Context.MODE_PRIVATE)

    override fun getString(key: String, defaultValue: String): String {
        return prefs.getString(key, defaultValue) ?: defaultValue
    }

    override fun saveString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun getSet(key: String, defaultValue: Set<String>): Set<String> {
        return prefs.getStringSet(key, defaultValue) ?: defaultValue
    }

    override fun saveSet(key: String, value: Set<String>) {
        prefs.edit().putStringSet(key, value).apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }
}
