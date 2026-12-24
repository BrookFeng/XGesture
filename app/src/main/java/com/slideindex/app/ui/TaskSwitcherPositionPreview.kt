package com.slideindex.app.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slideindex.app.R
import com.slideindex.app.overlay.OverlayPanelTheme

private const val PREVIEW_ROW_COUNT = 4

/**
 * 任务切换器「位置设置」的页内示意预览：外观仿真实任务切换器面板，
 * 位置 = 可用区域居中 + 当前水平 / 垂直偏移（dp），并被夹在页面边距内。
 * 仅用于观察参数效果，不承载任何真实交互；点面板外空白处收起。
 */
@Composable
fun TaskSwitcherPositionPreview(
    panelWidthDp: Int,
    offsetXDp: Int,
    offsetYDp: Int,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val colors = remember(context) { OverlayPanelTheme.colors(context) }
    val closeAllLabel = stringResource(R.string.task_switcher_close_all)
    val footerTextPaint = remember(colors.accent) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.accent
            textAlign = Paint.Align.CENTER
        }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val margin = 16.dp
        val rowHeight = 42.dp
        val footerHeight = 36.dp
        val panelWidth: Dp = minOf(
            panelWidthDp.dp,
            (maxWidth - margin * 2).coerceAtLeast(120.dp),
        )
        val panelHeight: Dp = rowHeight * PREVIEW_ROW_COUNT + footerHeight
        val baseLeft = (maxWidth - panelWidth) / 2
        val baseTop = (maxHeight - panelHeight) / 2
        val maxLeft = (maxWidth - panelWidth - margin).coerceAtLeast(margin)
        val maxTop = (maxHeight - panelHeight - margin).coerceAtLeast(margin)
        val left = (baseLeft + offsetXDp.dp).coerceIn(margin, maxLeft)
        val top = (baseTop + offsetYDp.dp).coerceIn(margin, maxTop)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(left, top, panelWidth, panelHeight, onDismiss) {
                    detectTapGestures { position ->
                        val leftPx = left.toPx()
                        val topPx = top.toPx()
                        val rightPx = leftPx + panelWidth.toPx()
                        val bottomPx = topPx + panelHeight.toPx()
                        if (position.x !in leftPx..rightPx || position.y !in topPx..bottomPx) {
                            onDismiss()
                        }
                    }
                },
        )

        Box(
            modifier = Modifier
                .offset(x = left, y = top)
                .size(panelWidth, panelHeight)
                .shadow(14.dp, RoundedCornerShape(22.dp), clip = false)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(colors.panelBackground)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val rowPx = rowHeight.toPx()
                val footerPx = footerHeight.toPx()
                val panelPx = size.width
                val corner = 22.dp.toPx()
                footerTextPaint.textSize = 13.sp.toPx()
                for (index in 0 until PREVIEW_ROW_COUNT) {
                    val rowTop = index * rowPx
                    if (index == 0) {
                        drawRoundRect(
                            color = Color(colors.rowHighlight),
                            topLeft = Offset(0f, rowTop),
                            size = Size(panelPx, rowPx),
                            cornerRadius = CornerRadius(corner, corner),
                        )
                    }
                    val centerY = rowTop + rowPx / 2f
                    val closeCenterX = 15.dp.toPx()
                    val xHalf = 4.5.dp.toPx()
                    val iconStroke = 1.6.dp.toPx()
                    drawLine(
                        color = Color(colors.iconMuted),
                        start = Offset(closeCenterX - xHalf, centerY - xHalf),
                        end = Offset(closeCenterX + xHalf, centerY + xHalf),
                        strokeWidth = iconStroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color(colors.iconMuted),
                        start = Offset(closeCenterX + xHalf, centerY - xHalf),
                        end = Offset(closeCenterX - xHalf, centerY + xHalf),
                        strokeWidth = iconStroke,
                        cap = StrokeCap.Round,
                    )
                    val iconSize = 28.dp.toPx()
                    drawRoundRect(
                        color = Color(colors.accentSoft),
                        topLeft = Offset(40.dp.toPx(), centerY - iconSize / 2f),
                        size = Size(iconSize, iconSize),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    )
                    val barLeft = 76.dp.toPx()
                    val barMaxWidth = (panelPx - barLeft - 36.dp.toPx()).coerceAtLeast(24.dp.toPx())
                    val barFraction = when (index) {
                        0 -> 0.62f
                        1 -> 0.48f
                        else -> 0.55f
                    }
                    drawRoundRect(
                        color = Color(colors.textMuted).copy(alpha = 0.35f),
                        topLeft = Offset(barLeft, centerY - 4.5.dp.toPx()),
                        size = Size(barMaxWidth * barFraction, 9.dp.toPx()),
                        cornerRadius = CornerRadius(4.5.dp.toPx(), 4.5.dp.toPx()),
                    )
                    val gripRight = panelPx - 14.dp.toPx()
                    val dotRadius = 1.6.dp.toPx()
                    val dotGapX = 3.dp.toPx()
                    val dotGapY = 3.6.dp.toPx()
                    for (column in 0..1) {
                        for (row in -1..1) {
                            drawCircle(
                                color = Color(colors.grip),
                                radius = dotRadius,
                                center = Offset(
                                    gripRight - dotGapX - dotRadius + column * dotGapX,
                                    centerY + row * dotGapY,
                                ),
                            )
                        }
                    }
                    if (index < PREVIEW_ROW_COUNT - 1) {
                        drawLine(
                            color = Color(colors.divider),
                            start = Offset(10.dp.toPx(), rowTop + rowPx),
                            end = Offset(panelPx - 10.dp.toPx(), rowTop + rowPx),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                }
                val footerCenterY = size.height - footerPx / 2f
                drawContext.canvas.nativeCanvas.drawText(
                    closeAllLabel,
                    panelPx / 2f,
                    footerCenterY - (footerTextPaint.descent() + footerTextPaint.ascent()) / 2f,
                    footerTextPaint,
                )
            }
        }
    }
}
