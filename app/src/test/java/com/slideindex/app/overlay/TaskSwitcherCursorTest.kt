package com.slideindex.app.overlay

import android.graphics.RectF
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class TaskSwitcherCursorTest {

    private val panel = RectF(100f, 200f, 400f, 600f)

    @Test
    fun resolve_movesCursorByScaledFingerDelta() {
        val point = resolveTaskSwitcherCursorPoint(
            anchorX = 200f,
            anchorY = 300f,
            fingerDeltaX = 10f,
            fingerDeltaY = -15f,
            scale = 2f,
            panelRect = panel,
        )
        assertEquals(220f, point.x, 0.01f)
        assertEquals(270f, point.y, 0.01f)
    }

    @Test
    fun resolve_scaleOneTracksFingerOneToOne() {
        val point = resolveTaskSwitcherCursorPoint(
            anchorX = 250f,
            anchorY = 400f,
            fingerDeltaX = 30f,
            fingerDeltaY = 20f,
            scale = 1f,
            panelRect = panel,
        )
        assertEquals(280f, point.x, 0.01f)
        assertEquals(420f, point.y, 0.01f)
    }

    @Test
    fun resolve_clampsCursorInsidePanel() {
        val rightBottom = resolveTaskSwitcherCursorPoint(
            anchorX = 200f,
            anchorY = 300f,
            fingerDeltaX = 500f,
            fingerDeltaY = 500f,
            scale = 3f,
            panelRect = panel,
        )
        assertEquals(panel.right, rightBottom.x, 0.01f)
        assertEquals(panel.bottom, rightBottom.y, 0.01f)

        val leftTop = resolveTaskSwitcherCursorPoint(
            anchorX = 200f,
            anchorY = 300f,
            fingerDeltaX = -500f,
            fingerDeltaY = -500f,
            scale = 3f,
            panelRect = panel,
        )
        assertEquals(panel.left, leftTop.x, 0.01f)
        assertEquals(panel.top, leftTop.y, 0.01f)
    }

    @Test
    fun resolve_clampsCursorWithInset() {
        val point = resolveTaskSwitcherCursorPoint(
            anchorX = 200f,
            anchorY = 300f,
            fingerDeltaX = 500f,
            fingerDeltaY = 500f,
            scale = 2f,
            panelRect = panel,
            inset = 14f,
        )
        assertEquals(panel.right - 14f, point.x, 0.01f)
        assertEquals(panel.bottom - 14f, point.y, 0.01f)
    }

    @Test
    fun resolve_fallsBackToPanelCenterWhenInsetCollapsesArea() {
        val tiny = RectF(100f, 200f, 110f, 205f)
        val point = resolveTaskSwitcherCursorPoint(
            anchorX = 105f,
            anchorY = 202f,
            fingerDeltaX = 100f,
            fingerDeltaY = 100f,
            scale = 2f,
            panelRect = tiny,
            inset = 14f,
        )
        assertEquals(tiny.centerX(), point.x, 0.01f)
        assertEquals(tiny.centerY(), point.y, 0.01f)
    }
    @Test
    fun clampPoint_keepsPointInsidePanel() {
        val inside = clampTaskSwitcherCursorPoint(200f, 300f, panel)
        assertEquals(200f, inside.x, 0.01f)
        assertEquals(300f, inside.y, 0.01f)

        val outside = clampTaskSwitcherCursorPoint(-50f, 900f, panel)
        assertEquals(panel.left, outside.x, 0.01f)
        assertEquals(panel.bottom, outside.y, 0.01f)
    }

    @Test
    fun triggerPoint_mapsRawFingerPositionToLocalAndClampsIntoPanel() {
        // 视图在屏幕上的偏移 (0, 100)：raw (260, 460) → local (260, 360)，落在面板内。
        val inside = resolveTaskSwitcherCursorTriggerPoint(
            rawX = 260f,
            rawY = 460f,
            viewLocationX = 0f,
            viewLocationY = 100f,
            panelRect = panel,
        )
        assertEquals(260f, inside.x, 0.01f)
        assertEquals(360f, inside.y, 0.01f)

        // 触发点在屏幕左缘（面板左侧外）：夹到面板左边，纵向保持手指高度。
        val edge = resolveTaskSwitcherCursorTriggerPoint(
            rawX = 10f,
            rawY = 500f,
            viewLocationX = 0f,
            viewLocationY = 100f,
            panelRect = panel,
        )
        assertEquals(panel.left, edge.x, 0.01f)
        assertEquals(400f, edge.y, 0.01f)
    }
}
