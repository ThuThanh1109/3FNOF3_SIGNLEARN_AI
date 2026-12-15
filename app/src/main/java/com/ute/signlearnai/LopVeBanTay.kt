package com.ute.signlearnai

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import kotlin.math.min

class HandOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var result: HandLandmarkerResult? = null
    private var imageWidth: Int = 0
    private var imageHeight: Int = 0
    private var mirrorHorizontally: Boolean = false

    private val pointPaint = Paint().apply {
        color = Color.YELLOW
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val linePaint = Paint().apply {
        color = Color.CYAN
        strokeWidth = 6f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    // 21 đường nối chuẩn giữa các khớp xương bàn tay
    private val handConnections = listOf(
        0 to 1, 0 to 5, 5 to 9, 9 to 13, 13 to 17, 0 to 17,
        1 to 2, 2 to 3, 3 to 4,
        5 to 6, 6 to 7, 7 to 8,
        9 to 10, 10 to 11, 11 to 12,
        13 to 14, 14 to 15, 15 to 16,
        17 to 18, 18 to 19, 19 to 20
    )

    fun setResults(handResult: HandLandmarkerResult, imgWidth: Int, imgHeight: Int, mirrorHorizontally: Boolean = false) {
        result = handResult
        imageWidth = imgWidth
        imageHeight = imgHeight
        this.mirrorHorizontally = mirrorHorizontally
        invalidate()
    }

    fun clear() {
        result = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val currentResult = result ?: return
        if (imageWidth == 0 || imageHeight == 0) return

        // Căn tỉ lệ fitCenter và phần viền đen đệm để vẽ khớp trùng khít với bàn tay trên ImageView
        val scaleFactor = min(
            width.toFloat() / imageWidth,
            height.toFloat() / imageHeight
        )
        val scaledWidth = imageWidth * scaleFactor
        val scaledHeight = imageHeight * scaleFactor
        val offsetX = (width - scaledWidth) / 2f
        val offsetY = (height - scaledHeight) / 2f

        for (handLandmarks in currentResult.landmarks()) {
            // Vẽ các đường nối khớp xương
            for ((startIdx, endIdx) in handConnections) {
                if (startIdx < handLandmarks.size && endIdx < handLandmarks.size) {
                    val start = handLandmarks[startIdx]
                    val end = handLandmarks[endIdx]
                    canvas.drawLine(
                        offsetX + (if (mirrorHorizontally) 1f - start.x() else start.x()) * scaledWidth,
                        offsetY + start.y() * scaledHeight,
                        offsetX + (if (mirrorHorizontally) 1f - end.x() else end.x()) * scaledWidth,
                        offsetY + end.y() * scaledHeight,
                        linePaint
                    )
                }
            }

            // Vẽ 21 chấm khớp tay
            for (landmark in handLandmarks) {
                canvas.drawCircle(
                    offsetX + (if (mirrorHorizontally) 1f - landmark.x() else landmark.x()) * scaledWidth,
                    offsetY + landmark.y() * scaledHeight,
                    10f,
                    pointPaint
                )
            }
        }
    }
}