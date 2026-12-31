package com.lqk.core.ui.base

import android.app.Activity
import android.content.res.Resources
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.window.core.layout.WindowSizeClass
import com.liqikun.application.ui.theme.Color4F46E5
import com.liqikun.application.ui.theme.ColorF5F6F8
import com.lqk.core.ui.R
import com.lqk.core.ui.UiDesignConfig

fun Int.dpFromDesign(): Dp {
    return (this * scale).dp
}

fun Float.dpFromDesign(): Dp {
    return (this * scale).dp
}

fun Int.spFromDesign(): TextUnit {
    return (this * scale).sp
}

/**
 * 当前屏幕的实际逻辑宽度 (dp)
 * 使用 get() 动态获取，确保手机/车机旋转横竖屏时能实时拿到最新宽度
 */
val screenWidthDp: Float
    get() = Resources.getSystem().displayMetrics.run {
        if (density > 0) {
            widthPixels / density
        } else {
            /**
             * • 为什么要写 else：正常真机上 density 永远大于 0。但在某些极其特殊的定制车机固件、后台无头服务或极端模拟器初始化瞬间，density 可能会意外返回 0（如果直接除以 0 会导致 NaN 或无穷大，进而让整个 Compose 界面崩溃）。
             * • 兜底效果：一旦发现 density <= 0，就不做除法了，直接看一眼宽是不是大于高（判断横屏还是竖屏），然后直接返回默认基准值 960F 或 480F。这样算出来的 scale 会安全地变成 1.0，保证界面至少能正常显示，不会崩溃。
             */
            if (widthPixels > heightPixels) {
                UiDesignConfig.landscapeDesignWidthDp
            } else {
                UiDesignConfig.portraitDesignWidthDp
            }
        }
    }

/**
 * 动态缩放比例：
 * - 横屏 (widthPixels > heightPixels) : 按横屏设计稿基准计算
 * - 竖屏 (widthPixels <= heightPixels) : 按竖屏设计稿基准计算
 */
val scale: Float
    get() = Resources.getSystem().displayMetrics.run {
        val isLandscape = widthPixels > heightPixels
        val designBaseWidth = if (isLandscape) {
            UiDesignConfig.landscapeDesignWidthDp
        } else {
            UiDesignConfig.portraitDesignWidthDp
        }
        screenWidthDp / designBaseWidth
    }


@Composable
fun SpecialStatusBarLight() {
    // OS7（Android 17 / SDK 37）起系统已修复下列问题，直接跳过：
    // 少了这次人为的状态变化，也就不会再有"白-黑-白"的闪烁。
    if (Build.VERSION.SDK_INT > 36) return

    val view = LocalView.current
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val window = (context as Activity).window
        val controller = WindowCompat.getInsetsController(window, view)
        // 1. 顺着系统的意思，先设为黑图标（true）
        controller.isAppearanceLightStatusBars = true
        // 2. 只等两帧（约 16~33ms，原来 100ms 约 6 帧），留出把这次变化同步给 SystemUI 的时间，
        //    同时把可见的黑图标阶段压到肉眼几乎看不出的程度
        repeat(2) { withFrameNanos { } }
        // 3. 暴力反转，设为白图标（false）
        controller.isAppearanceLightStatusBars = false
        // 4. 再次保险：设置一个微小的状态栏背景颜色，锁定 iQOO 引擎（Android 15+ 已失效，勿恢复）
//        window.statusBarColor = "#01000000".toColorInt()
    }
}

@Composable
fun RootContainer(
    isAutoStatusBarPadding: Boolean = true,
    isShowTitleBar: Boolean = false,
    titleString: String = "",
    onBackClick: (() -> Unit)? = null,
    twoColumnLandscape: @Composable RowScope.() -> Unit = {},
    tabletPortrait: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    // 1. adaptiveInfo 是 WindowAdaptiveInfo 类型
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    // 1. 手机横屏 (矮屏：高度 < 480dp)
    val isLandscapePhone = !windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)
    // 2. 平板横屏 / 桌面 (大屏：宽度 >= 840dp)
    val isExpandedWidth = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    // 🌟 归为一类：只要满足“手机横屏”或“平板横屏”，统一执行【左右双列布局】
    val isTwoColumnLandscape = isLandscapePhone || isExpandedWidth
    // 3. 平板竖屏 (宽度 600~840dp 且非横屏), 这种竖向布局,但是要限宽
    val isTabletPortrait = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) && !isTwoColumnLandscape

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
//            .background(color = ColorF5F6F8),
        containerColor = ColorF5F6F8,
        //contentWindowInsets 影响innerPadding的值
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
//        contentWindowInsets = WindowInsets.navigationBars
//        contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Top) //可以这样保留顶部和侧边间距
    ) { innerPadding ->
//        val density = LocalDensity.current
//        val navBottom = WindowInsets.navigationBars.getBottom(density)
//        val gestureBottom = WindowInsets.systemGestures.getBottom(density)
//        val safeBottom = WindowInsets.safeDrawing.getBottom(density)
//        KLog.d { "横屏 navBottom=$navBottom, gestureBottom=$gestureBottom, safeBottom=$safeBottom" }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding() // 核心：处理键盘弹起高度，替代 adjustResize
                .padding(innerPadding)// 这行完全是为了消红
                // 1. 取底部强制手势区作为实际间距
                .windowInsetsPadding(
                    WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom)
                )
                // 2. 把底部相关的其它类型也消费掉，防止页面里二次叠加, 尤其注意,子布局不可再调用systemGesturesPadding,会导致间距错误叠加
                .consumeWindowInsets(WindowInsets.systemGestures.only(WindowInsetsSides.Bottom))
                .consumeWindowInsets(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                .consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        ) {
            when {
                // =================================================================
                // 分支 1：手机横屏 / 平板横屏 ➔ 统一采用【左右双列布局 (Row)】
                // =================================================================
                isTwoColumnLandscape -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (!isShowTitleBar && isAutoStatusBarPadding) {
                                    Modifier.statusBarsPadding()
                                } else {
                                    Modifier
                                }
                            ),
                    ) {
                        if (isShowTitleBar) {
                            TitleGroup(title = titleString, onBackClick = onBackClick)
                        }
                        Row(
                            modifier = Modifier
                                .weight(1F)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            twoColumnLandscape()
                        }
                    }
                }

                // =================================================================
                // 分支 2：平板竖屏 ➔ 采用【上下布局 + 限制最大宽度 500dp 居中】
                // =================================================================
                isTabletPortrait -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (!isShowTitleBar && isAutoStatusBarPadding) {
                                    Modifier.statusBarsPadding()
                                } else {
                                    Modifier
                                }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally// 子元素居
                    ) {
                        if (isShowTitleBar) {
                            TitleGroup(title = titleString, onBackClick = onBackClick)
                        }
                        Column(
                            modifier = Modifier
                                .widthIn(max = 360.dpFromDesign()) // 防卡片无限拉宽，防止上下大留白
                                .fillMaxWidth()
                                .weight(1F),
                        ) {
                            tabletPortrait()
                        }
                    }
                }

                // =================================================================
                // 分支 3：默认手机竖屏（默认兜底） ➔ 保持原汁原味的手机单列布局
                // =================================================================
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (!isShowTitleBar && isAutoStatusBarPadding) {
                                    Modifier.statusBarsPadding()
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        if (isShowTitleBar) {
                            TitleGroup(title = titleString, onBackClick = onBackClick)
                        }
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun TitleGroup(modifier: Modifier = Modifier, title: String = "", backgroundColor: Color = Color4F46E5, onBackClick: (() -> Unit)? = null) {
    val activity = LocalActivity.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = backgroundColor)
            .statusBarsPadding()
            .height(63.dpFromDesign())
            .padding(horizontal = 11.dpFromDesign()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(37.dpFromDesign())
                .clip(CircleShape)
                .clickable {
                    if (onBackClick != null) {
                        onBackClick.invoke()
                    } else {
                        activity?.finish()
                    }
                }
        ) {
            Image(
                painter = painterResource(id = R.drawable.icon_left_back),
                contentDescription = null,
                modifier = Modifier
                    .padding(11.dpFromDesign())
                    .fillMaxSize()
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.padding(11.dpFromDesign())
        )
    }
}

@Composable
fun BaseDialog(
    dismissOnBackPress: Boolean,
    dismissOnClickOutside: Boolean,
    onDismiss: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = { onDismiss.invoke() },
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside,
            usePlatformDefaultWidth = false // 解除系统默认的窄窗口限制，把宽度控制权完全交给你的 Card
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                // 点击 Card 外部的透明区域时触发关闭（模拟原生 Dialog 行为）
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(12.dpFromDesign()),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .padding(horizontal = 24.dpFromDesign())
                    .widthIn(max = 420.dpFromDesign())// 限制最大宽度：横屏车机/平板上固定为 420.dpFromDesign()，不会太窄也不会太宽
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                content()
            }
        }
    }
}

@Composable
fun BaseDialog(
    title: String,
    contentText: String,
    cancelBtnText: String = "取消",
    confirmBtnText: String = "确定",
    isShowCancelBtn: Boolean = true,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    onDismiss: () -> Unit = {},
    content: @Composable () -> Unit = {},
    onCancelBtnClick: () -> Unit = {},
    onConfirmBtnClick: () -> Unit,
) {
    Dialog(
        onDismissRequest = { onDismiss.invoke() },
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside,
            usePlatformDefaultWidth = false // 解除系统默认的窄窗口限制，把宽度控制权完全交给你的 Card
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                // 点击 Card 外部的透明区域时触发关闭（模拟原生 Dialog 行为）
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(12.dpFromDesign()),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .padding(horizontal = 24.dpFromDesign())
                    .widthIn(max = 420.dpFromDesign())// 限制最大宽度：横屏车机/平板上固定为 420.dpFromDesign()，不会太窄也不会太宽
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dpFromDesign())
                ) {
                    Text(
                        text = title,
                        fontSize = 18.spFromDesign(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dpFromDesign()))
                    Text(
                        text = contentText,
                        fontSize = 14.spFromDesign(),
                        lineHeight = 20.spFromDesign(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dpFromDesign())
                            .verticalScroll(rememberScrollState())
                    )
                    content()
                    BaseDialogBtn(cancelBtnText, confirmBtnText, isShowCancelBtn, onCancelBtnClick, onConfirmBtnClick)
                }
            }
        }
    }
}

@Composable
fun BaseDialogBtn(
    cancelBtnText: String,
    confirmBtnText: String,
    isShowCancelBtn: Boolean,
    onCancelBtnClick: () -> Unit,
    onConfirmBtnClick: () -> Unit,
) {
    Spacer(modifier = Modifier.height(15.dpFromDesign()))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isShowCancelBtn) {
            TextButton(onClick = onCancelBtnClick) {
                Text(
                    text = cancelBtnText,
                    fontSize = 15.spFromDesign()
                )
            }
            Spacer(modifier = Modifier.width(8.dpFromDesign()))
        }
        Button(onClick = onConfirmBtnClick) {
            Text(
                text = confirmBtnText,
                fontSize = 15.spFromDesign()
            )
        }
    }
}