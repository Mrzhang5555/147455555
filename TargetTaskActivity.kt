package com.atomic.workbench

import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * 运行在独立 VirtualDisplay 副窗口中的任务示例
 * 持续进行高帧率实时动画渲染，验证后台不卡顿、多任务不冻结
 */
class TargetTaskActivity : AppCompatActivity() {

    private lateinit var rotatingBox: View
    private var animator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#1E1E24"))
        }

        val title = TextView(this).apply {
            text = "原子任务实时渲染"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER_HORIZONTAL
        }

        rotatingBox = View(this).apply {
            setBackgroundColor(Color.parseColor("#00E5FF"))
            layoutParams = FrameLayout.LayoutParams(240, 240).apply {
                gravity = Gravity.CENTER
            }
        }

        root.addView(title)
        root.addView(rotatingBox)
        setContentView(root)

        startContinuousAnimation()
    }

    private fun startContinuousAnimation() {
        animator = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 3000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { animation ->
                val angle = animation.animatedValue as Float
                rotatingBox.rotation = angle
            }
            start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        animator?.cancel()
    }
}