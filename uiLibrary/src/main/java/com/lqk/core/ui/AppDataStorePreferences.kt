package com.lqk.core.ui

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class DarkModeConfig(val label: String) {
    FOLLOW_SYSTEM("跟随系统"),
    LIGHT("浅色模式"),
    DARK("深色模式")
}

class DataStorePreferencesManager private constructor(
    context: Context,
    storeName: String = "app_settings"
) {
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = { context.applicationContext.preferencesDataStoreFile(storeName) }
    )

    companion object {
        private const val KEY_DARK_MODE = "dark_mode_config"

        @Volatile
        private var instance: DataStorePreferencesManager? = null

        /**
         * 库内部统一维护单例，外部直接调用 AppPreferences.getInstance(context) 即可
         */
        fun getInstance(
            context: Context,
            storeName: String = "${context.applicationContext.packageName}_preferences"
        ): DataStorePreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: DataStorePreferencesManager(
                    context = context.applicationContext,
                    storeName = storeName
                ).also { instance = it }
            }
        }
    }

    // 带 IOException 兜底的安全数据流
    private val safeDataFlow: Flow<Preferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    // ==================== 1. 通用基础类型读写 ====================

    fun getString(key: String, defaultValue: String = ""): Flow<String> {
        val prefKey = stringPreferencesKey(key)
        return safeDataFlow.map { it[prefKey] ?: defaultValue }
    }

    suspend fun putString(key: String, value: String) {
        dataStore.edit { it[stringPreferencesKey(key)] = value }
    }

    fun getBoolean(key: String, defaultValue: Boolean = false): Flow<Boolean> {
        val prefKey = booleanPreferencesKey(key)
        return safeDataFlow.map { it[prefKey] ?: defaultValue }
    }

    suspend fun putBoolean(key: String, value: Boolean) {
        dataStore.edit { it[booleanPreferencesKey(key)] = value }
    }

    fun getInt(key: String, defaultValue: Int = 0): Flow<Int> {
        val prefKey = intPreferencesKey(key)
        return safeDataFlow.map { it[prefKey] ?: defaultValue }
    }

    suspend fun putInt(key: String, value: Int) {
        dataStore.edit { it[intPreferencesKey(key)] = value }
    }

    fun getLong(key: String, defaultValue: Long = 0L): Flow<Long> {
        val prefKey = longPreferencesKey(key)
        return safeDataFlow.map { it[prefKey] ?: defaultValue }
    }

    suspend fun putLong(key: String, value: Long) {
        dataStore.edit { it[longPreferencesKey(key)] = value }
    }

    fun getFloat(key: String, defaultValue: Float = 0f): Flow<Float> {
        val prefKey = floatPreferencesKey(key)
        return safeDataFlow.map { it[prefKey] ?: defaultValue }
    }

    suspend fun putFloat(key: String, value: Float) {
        dataStore.edit { it[floatPreferencesKey(key)] = value }
    }

    // ==================== 2. 通用枚举类型读写（内联泛型） ====================

    inline fun <reified T : Enum<T>> getEnum(key: String, defaultValue: T): Flow<T> {
        return getString(key, defaultValue.name).map { savedName ->
            enumValues<T>().find { it.name == savedName } ?: defaultValue
        }
    }

    suspend inline fun <reified T : Enum<T>> putEnum(key: String, value: T) {
        putString(key, value.name)
    }

    // ==================== 3. 内置深色模式快捷能力 ====================

    val darkModeFlow: Flow<DarkModeConfig> = getEnum(
        key = KEY_DARK_MODE,
        defaultValue = DarkModeConfig.LIGHT
    )

    suspend fun setDarkModeConfig(config: DarkModeConfig) {
        putEnum(KEY_DARK_MODE, config)
    }

    // ==================== 4. 删除 / 清空 ====================

    suspend fun removeString(key: String) {
        dataStore.edit { it.remove(stringPreferencesKey(key)) }
    }

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}