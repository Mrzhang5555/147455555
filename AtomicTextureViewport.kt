package com.atomic.workbench

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.util.AttributeSet
import android.view.TextureView

class AtomicTextureViewport @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : TextureView(context, attrs, defStyleAttr), TextureView.SurfaceTextureListener {

    private var contentWidth = 1080
    private var contentHeight = 2400
    var onSurfaceReadyListener: ((SurfaceTexture) -> Unit)? = null

    init {
        surfaceTextureListener = this
    }

    fun setTargetVirtualResolution(w: Int, h: Int) {
        this.contentWidth = w
        this.contentHeight = h
        adjustAspectRatio(width, height)
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        adjustAspectRatio(width, height)
        onSurfaceReadyListener?.invoke(surface)
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        adjustAspectRatio(width, height)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean = true
    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}

    /**
     * 保持原始宽高比等比缩放居中，杜绝任何形变与拉伸
     */
    private fun adjustAspectRatio(viewWidth: Int, viewHeight: Int) {
        if (viewWidth == 0 || viewHeight == 0) return

        val viewRatio = viewWidth.toFloat() / viewHeight
        val contentRatio = contentWidth.toFloat() / contentHeight
        val matrix = Matrix()

        var sx = 1.0f
        var sy = 1.0f

        if (viewRatio > contentRatio) {
            // 视口过宽，以高度为基准缩放宽度
            sx = contentRatio / viewRatio
        } else {
            // 视口过窄，以宽度为基准缩放高度
            sy = viewRatio / contentRatio
        }

        matrix.setScale(sx, sy, viewWidth / 2f, viewHeight / 2f)
        setTransform(matrix)
    }
}