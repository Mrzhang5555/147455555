package com.atomic.workbench

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.view.Surface

class AtomicWorkbenchManager(private val context: Context) {

    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private var virtualDisplay: VirtualDisplay? = null
    private var renderSurface: Surface? = null

    /**
     * 初始化虚拟工作台管线
     * @param width 目标渲染物理基准宽度（例如 1080）
     * @param height 目标渲染物理基准高度（例如 2400）
     * @param densityDpi 逻辑屏幕像素密度
     * @param surface 接收渲染帧的目标 Surface
     */
    fun setupVirtualDisplay(width: Int, height: Int, densityDpi: Int, surface: Surface) {
        renderSurface = surface
        // 挂载公共独立虚拟显示，避免被系统冻结
        val flags = DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC or
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_PRESENTATION or
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY

        virtualDisplay = displayManager.createVirtualDisplay(
            "AtomicSideViewport",
            width,
            height,
            densityDpi,
            surface,
            flags,
            null,
            null
        )
    }

    /**
     * 在原子工作台副屏上无缝启动/切换目标应用任务
     */
    fun launchTaskToSideWindow(intent: Intent) {
        val targetDisplay = virtualDisplay?.display ?: return

        val options = ActivityOptions.makeBasic()
        // 将目标 Activity 路由至创建好的虚拟工作台显示通道
        options.launchDisplayId = targetDisplay.displayId

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        context.startActivity(intent, options.toBundle())
    }

    fun release() {
        virtualDisplay?.release()
        virtualDisplay = null
        renderSurface?.release()
        renderSurface = null
    }
}