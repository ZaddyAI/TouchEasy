package com.example.touchease

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("touchease_prefs", Context.MODE_PRIVATE)

    fun getInt(key: String, default: Int = 0): Int = prefs.getInt(key, default)
    fun saveInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()

    fun getString(key: String, default: String = ""): String = prefs.getString(key, default) ?: default
    fun saveString(key: String, value: String) = prefs.edit().putString(key, value).apply()

    fun getFloat(key: String, default: Float = 0f): Float = prefs.getFloat(key, default)
    fun saveFloat(key: String, value: Float) = prefs.edit().putFloat(key, value).apply()

    fun getBoolean(key: String, default: Boolean = false): Boolean = prefs.getBoolean(key, default)
    fun saveBoolean(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()

    fun getStringSet(key: String, default: Set<String> = emptySet()): Set<String> =
        prefs.getStringSet(key, default) ?: default
    fun saveStringSet(key: String, value: Set<String>) =
        prefs.edit().putStringSet(key, value).apply()

    companion object {
        @Volatile
        private var instance: PreferencesManager? = null

        fun getInstance(context: Context): PreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: PreferencesManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
