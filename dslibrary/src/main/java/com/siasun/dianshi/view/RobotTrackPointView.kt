package com.siasun.dianshi.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import java.lang.ref.WeakReference

/**
 * 车体坐标轨迹点视图
 * 调用 startRecording() 后，按与上一个记录点的直线距离每 50cm 记录一个车体坐标点并绘制，
 * 点位只保存在内存中，跟随当前页面生命周期
 */
@SuppressLint("ViewConstructor")
class RobotTrackPointView(context: Context?, val parent: WeakReference<MapView>) :
    SlamWareBaseView<MapView>(context, parent) {

    companion object {
        // 记录间距：50cm
        private const val RECORD_DISTANCE_METERS = 0.5f
        private const val RECORD_DISTANCE_SQ =
            RECORD_DISTANCE_METERS * RECORD_DISTANCE_METERS
        // 最大点数上限（50cm 一点约 25km），超出后覆盖最老的点，防止无限增长
        private const val MAX_POINTS = 50_000
        // 关键帧绿点样式：屏幕点径 = BASE * scale / REF，再钳制上下限
        private const val POINT_SIZE_BASE = 8f
        private const val POINT_SIZE_REF_SCALE = 3f
        private const val POINT_SIZE_MIN = 3f
        private const val POINT_SIZE_MAX = 12f
    }

    // 世界坐标环形缓冲区 [x0, y0, x1, y1, ...]
    private val worldPosArray = FloatArray(MAX_POINTS * 2)
    // 预分配屏幕坐标数组用于批量转换
    private val screenPosArray = FloatArray(MAX_POINTS * 2)
    private var headIndex = 0
    private var pointCount = 0

    // 是否处于记录状态
    private var isRecording = false
    // 上一个已记录点
    private var lastX = 0f
    private var lastY = 0f
    private var hasLastPoint = false

    private val lock = Any()

    // 矩阵映射相关预分配对象，防止内存抖动
    private val transformMatrix = Matrix()
    private val srcPoints = floatArrayOf(0f, 0f, 1f, 0f, 0f, 1f)
    private val dstPoints = FloatArray(6)

    private val mPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = Color.GREEN
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val mapView = parent.get() ?: return

        var currentCount = 0
        synchronized(lock) {
            currentCount = pointCount
            if (currentCount == 0) return

            // 将环形缓冲区的数据按顺序拷入屏幕坐标数组
            val firstPartCount = minOf(currentCount, MAX_POINTS - headIndex)
            System.arraycopy(
                worldPosArray, headIndex * 2, screenPosArray, 0, firstPartCount * 2
            )
            val secondPartCount = currentCount - firstPartCount
            if (secondPartCount > 0) {
                System.arraycopy(
                    worldPosArray, 0, screenPosArray, firstPartCount * 2, secondPartCount * 2
                )
            }
        }

        // 用三个参考点构建世界坐标 -> 屏幕坐标的仿射变换矩阵
        val p0 = mapView.worldToScreen(0f, 0f)
        val p1 = mapView.worldToScreen(1f, 0f)
        val p2 = mapView.worldToScreen(0f, 1f)
        dstPoints[0] = p0.x
        dstPoints[1] = p0.y
        dstPoints[2] = p1.x
        dstPoints[3] = p1.y
        dstPoints[4] = p2.x
        dstPoints[5] = p2.y
        transformMatrix.setPolyToPoly(srcPoints, 0, dstPoints, 0, 3)

        // 批量转换所有世界坐标到屏幕坐标
        transformMatrix.mapPoints(screenPosArray, 0, screenPosArray, 0, currentCount)

        // 沿用关键帧绿点的屏幕点径规则
        mPaint.strokeWidth = (POINT_SIZE_BASE * scale / POINT_SIZE_REF_SCALE)
            .coerceIn(POINT_SIZE_MIN, POINT_SIZE_MAX)
        canvas.drawPoints(screenPosArray, 0, currentCount * 2, mPaint)
    }

    /**
     * 开始记录车体坐标点
     */
    fun startRecording() {
        synchronized(lock) {
            isRecording = true
            hasLastPoint = false
        }
    }

    /**
     * 停止记录车体坐标点
     */
    fun stopRecording() {
        synchronized(lock) {
            isRecording = false
        }
    }

    /**
     * 添加车体世界坐标
     * 未开始记录时忽略；与上一个记录点直线距离 >= 50cm 时才记录并绘制
     */
    fun addPose(x: Float, y: Float) {
        if (!x.isFinite() || !y.isFinite()) return
        var added = false
        synchronized(lock) {
            if (!isRecording) return
            if (hasLastPoint) {
                val dx = x - lastX
                val dy = y - lastY
                if (dx * dx + dy * dy < RECORD_DISTANCE_SQ) return
            }
            lastX = x
            lastY = y
            hasLastPoint = true

            val insertIndex = (headIndex + pointCount) % MAX_POINTS
            worldPosArray[insertIndex * 2] = x
            worldPosArray[insertIndex * 2 + 1] = y
            if (pointCount < MAX_POINTS) {
                pointCount++
            } else {
                // 数组已满，覆盖最老的数据
                headIndex = (headIndex + 1) % MAX_POINTS
            }
            added = true
        }
        if (added) {
            postInvalidate()
        }
    }

    /**
     * 清空已记录的点
     */
    fun clear() {
        synchronized(lock) {
            pointCount = 0
            headIndex = 0
            hasLastPoint = false
        }
        postInvalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        synchronized(lock) {
            isRecording = false
            pointCount = 0
            headIndex = 0
            hasLastPoint = false
        }
    }
}
