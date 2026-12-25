package com.lqk.core.sample.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lqk.core.update.UpdateManager

class SampleViewModel(
    application: Application,
    val updateManager: UpdateManager,
) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "SampleViewModel"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                SampleViewModel(
                    application = app,
                    updateManager = AppContainer.provideUpdateManager(app),
                )
            }
        }
    }
}