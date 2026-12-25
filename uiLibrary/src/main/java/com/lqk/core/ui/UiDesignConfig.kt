package com.lqk.core.ui

object UiDesignConfig {
    /**
     * 横屏设计稿基准宽度（默认 960dp，适用于车机/平板横屏）
     */
    @Volatile
    var landscapeDesignWidthDp: Float = 960f

    /**
     * 竖屏设计稿基准宽度（默认 480dp，适用于手机竖屏）
     */
    @Volatile
    var portraitDesignWidthDp: Float = 480f

    /**
     * 提供一个便捷的初始化方法，供外部 App 在 Application 中调用
     */
    fun init(
        landscapeWidthDp: Float = 960f,
        portraitWidthDp: Float = 480f
    ) {
        this.landscapeDesignWidthDp = landscapeWidthDp
        this.portraitDesignWidthDp = portraitWidthDp
    }
}
