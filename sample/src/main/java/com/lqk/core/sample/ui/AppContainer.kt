package com.lqk.core.sample.ui

import android.content.Context
import com.lqk.core.sample.BuildConfig
import com.lqk.core.update.UpdateContainer
import com.lqk.core.update.UpdateManager
import com.lqk.core.update.data.UpdateConfig

object AppContainer {
    private val updateContainer: UpdateContainer by lazy {
        UpdateContainer(
            config = UpdateConfig(
                baseUrl = BuildConfig.BASE_URL,
                versionJsonPath = BuildConfig.VERSION_JSON_PATH,
                referer = BuildConfig.BASE_URL,
                apkFileNamePrefix = "SampleApp",
            )
        )
    }

    @Volatile
    private var updateManager: UpdateManager? = null

    fun provideUpdateManager(context: Context): UpdateManager {
        return updateManager ?: synchronized(this) {
            updateManager ?: UpdateManager(
                context = context.applicationContext,
                container = updateContainer
            ).also { updateManager = it }
        }
    }
}
