package com.lqk.core.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.lqk.core.sample.ui.SampleViewModel
import com.lqk.core.sample.ui.theme.ComposeCoreLibraryTheme
import com.lqk.core.ui.base.RootContainer
import com.lqk.core.update.UpdateContainer
import com.lqk.core.update.UpdateDialog
import com.lqk.core.update.UpdateManager
import com.lqk.core.update.data.AppVersionInfo
import com.lqk.core.update.data.UpdateConfig
import com.lqk.core.update.data.UpdateState

class SamplePreviewActivity : ComponentActivity() {
    private val viewModel: SampleViewModel by viewModels { SampleViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComposeCoreLibraryTheme {
                MySampleContentTransition(viewModel)
            }
        }
    }
}

@Composable
fun MySampleContentTransition(viewModel: SampleViewModel) {
    val updateManager = viewModel.updateManager
    MySampleContent(updateManager)
}

@Composable
fun MySampleContent(updateManager: UpdateManager) {
    RootContainer() {
        UpdateDialog(updateManager)
    }
}

@Preview(showBackground = true)
@Composable
fun MySampleContentPreview() {
    val context = LocalContext.current
    val previewManager = remember {
        UpdateManager(
            context = context,
            container = UpdateContainer(
                config = UpdateConfig(
                    baseUrl = "https://example.com",
                    versionJsonPath = "version.json",
                    referer = "https://example.com",
                    apkFileNamePrefix = "PreviewApp"
                )
            )
        ).apply {
            setPreviewState(
                UpdateState.Available(
                    AppVersionInfo(
                        versionCode = 2,
                        versionName = "1.0.2",
                        updateLog = "1. 优化界面交互体验\n2. 修复已知问题",
                        downloadUrl = "",
                        forceUpdate = false
                    )
                )
            )
        }
    }

    ComposeCoreLibraryTheme {
        MySampleContent(previewManager)
    }
}