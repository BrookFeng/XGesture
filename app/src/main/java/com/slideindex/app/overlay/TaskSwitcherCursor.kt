package com.slideindex.app.overlay

import android.graphics.RectF

/** 触控光标半径（dp）：绘制与命中区域共用一把尺。 */
internal const val TASK_SWITCHER_CURSOR_RADIUS_DP = 14f

/**
 * 触控光标位置：
 * - [x] / [y] 是面板坐标系（已抵消进场动画的横向位移）的圆心；
 * - 位移从按下时的锚点算起，手指移动多少就乘上 [scale]（1.0–3.0），
 *   因而短距离滑动可跨越多行；
 * - 圆心夹在面板矩形内，手指滑出面板后光标也不会丢。
 */
internal data class TaskSwitcherCursorPoint(
    val x: Float,
    val y: Float
)

/** 交给命中测试的 raw local 坐标（与 MotionEvent 的局部坐标同一坐标系）。 */
internal data class TaskSwitcherPointer(
    val x: Float,
    val y: Float
)

internal fun resolveTaskSwitcherCursorPoint(
    anchorX: Float,
    anchorY: Float,
    fingerDeltaX: Float,
    fingerDeltaY: Float,
    scale: Float,
    panelRect: RectF,
    inset: Float = 0f
): TaskSwitcherCursorPoint {
    val minX = panelRect.left + inset
    val maxX = panelRect.right - inset
    val minY = panelRect.top + inset
    val maxY = panelRect.bottom - inset
    val rawX = anchorX + fingerDeltaX * scale
    val rawY = anchorY + fingerDeltaY * scale
    val x = if (minX <= maxX) rawX.coerceIn(minX, maxX) else panelRect.centerX()
    val y = if (minY <= maxY) rawY.coerceIn(minY, maxY) else panelRect.centerY()
    return TaskSwitcherCursorPoint(x, y)
}

/** 把任意坐标夹进面板矩形，作为光标位置（区间塌缩时取中心）。 */
internal fun clampTaskSwitcherCursorPoint(
    x: Float,
    y: Float,
    panelRect: RectF
): TaskSwitcherCursorPoint {
    val cx = if (panelRect.left <= panelRect.right) x.coerceIn(panelRect.left, panelRect.right) else panelRect.centerX()
    val cy = if (panelRect.top <= panelRect.bottom) y.coerceIn(panelRect.top, panelRect.bottom) else panelRect.centerY()
    return TaskSwitcherCursorPoint(cx, cy)
}

/**
 * 触发手势时手指所在位置（raw 屏幕坐标）换算成视图本地坐标，并夹进面板矩形，
 * 作为触控光标的初始出现位置（不用面板进场动画偏移换算，避免动画期间被甩到面板另一侧）。
 */
internal fun resolveTaskSwitcherCursorTriggerPoint(
    rawX: Float,
    rawY: Float,
    viewLocationX: Float,
    viewLocationY: Float,
    panelRect: RectF
): TaskSwitcherCursorPoint =
    clampTaskSwitcherCursorPoint(rawX - viewLocationX, rawY - viewLocationY, panelRect)
