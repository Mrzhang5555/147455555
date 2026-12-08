package com.atomic.workbench

import android.content.Intent
import android.os.Bundle
import android.view.Surface
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity

class AtomicWorkbenchActivity : AppCompatActivity() {

    private lateinit var sideViewport: AtomicTextureViewport
    private lateinit var mainContainer: View
    private lateinit var workbenchManager: AtomicWorkbenchManager

    private var isExpandedToMain = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_atomic_workbench)

        sideViewport = findViewById(R.id.side_viewport)
        mainContainer = findViewById(R.id.main_stage_container)
        workbenchManager = AtomicWorkbenchManager(this)

        // 统一设置逻辑基准分辨率（例如 1080x2400）
        sideViewport.setTargetVirtualResolution(1080, 2400)

        sideViewport.onSurfaceReadyListener = { surfaceTexture ->
            // 将副窗口 SurfaceTexture 绑定至 VirtualDisplay
            val surface = Surface(surfaceTexture)
            workbenchManager.setupVirtualDisplay(1080, 2400, 420, surface)

            // 在侧边悬浮窗启动独立任务
            val intent = Intent(this, TargetTaskActivity::class.java)
            workbenchManager.launchTaskToSideWindow(intent)
        }

        // 点击小窗触发主/副窗口平滑过渡切换
        sideViewport.setOnClickListener {
            toggleWindowTransform()
        }
    }

    /**
     * 丝滑平移动画：小窗展开至全屏，避免直接重构 View 造成的黑屏或卡顿
     */
    private fun toggleWindowTransform() {
        isExpandedToMain = !isExpandedToMain

        val targetScaleX = if (isExpandedToMain) 2.5f else 1.0f
        val targetScaleY = if (isExpandedToMain) 2.5f else 1.0f
        val targetTransX = if (isExpandedToMain) -300f else 0f
        val targetTransY = if (isExpandedToMain) -200f else 0f

        sideViewport.animate()
            .scaleX(targetScaleX)
            .scaleY(targetScaleY)
            .translationX(targetTransX)
            .translationY(targetTransY)
            .setDuration(320)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    override fun onDestroy() {
        super.onDestroy()
        workbenchManager.release()
    }
}