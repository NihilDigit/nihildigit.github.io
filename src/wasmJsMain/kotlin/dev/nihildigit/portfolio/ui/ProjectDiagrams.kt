@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package dev.nihildigit.portfolio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nihildigit.portfolio.AppLocale
import dev.nihildigit.portfolio.theme.EditorialText
import dev.nihildigit.portfolio.theme.LocalMonoFontFamily
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

@Composable
private fun DiagramCanvasFrame(
    caption: String,
    minWidth: Dp,
    height: Dp,
    draw: DrawScope.(TextMeasurer) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val textMeasurer = rememberTextMeasurer(cacheSize = 64)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(cardSurfaceColor())
                .border(1.dp, cs.outlineVariant.copy(alpha = 0.55f), shape),
        ) {
            val canvasWidth = if (maxWidth < minWidth) minWidth else maxWidth
            val hScroll = rememberScrollState()
            Box(
                modifier = Modifier
                    .horizontalScroll(hScroll)
                    .width(canvasWidth)
                    .padding(14.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height),
                ) {
                    draw(textMeasurer)
                }
            }
        }
        EditorialText(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
        )
    }
}

private fun DrawScope.drawArrow(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 1.6.dp.toPx(),
    dashed: Boolean = false,
    headSize: Float = 6.5.dp.toPx(),
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(7f, 5f)) else null,
    )
    val angle = atan2(end.y - start.y, end.x - start.x)
    val p1 = Offset(
        end.x - headSize * cos(angle - 0.45f),
        end.y - headSize * sin(angle - 0.45f),
    )
    val p2 = Offset(
        end.x - headSize * cos(angle + 0.45f),
        end.y - headSize * sin(angle + 0.45f),
    )
    val head = Path().apply {
        moveTo(end.x, end.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
    }
    drawPath(head, color = color)
}

private fun DrawScope.drawRoundedBox(
    topLeft: Offset,
    size: Size,
    fill: Color,
    stroke: Color,
    radius: Float = 8.dp.toPx(),
    strokeWidth: Float = 1.2.dp.toPx(),
    dashed: Boolean = false,
) {
    drawRoundRect(
        color = fill,
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(radius, radius),
    )
    drawRoundRect(
        color = stroke,
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(
            width = strokeWidth,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6f, 5f)) else null,
        ),
    )
}

/**
 * Draws a stacked multi-layer neural network feature-map block (classic layered sheets)
 * with centered title and subtitle on the front sheet.
 */
private fun DrawScope.drawStackedBlock(
    topLeft: Offset,
    size: Size,
    layers: Int,
    fill: Color,
    backFill: Color,
    stroke: Color,
    tm: TextMeasurer,
    title: String,
    subtitle: String? = null,
    titleStyle: TextStyle,
    subStyle: TextStyle,
) {
    val step = 3.2.dp.toPx()
    val r = 6.dp.toPx()
    for (i in (layers - 1) downTo 1) {
        val dx = i * step
        val dy = -i * step
        drawRoundedBox(
            topLeft = Offset(topLeft.x + dx, topLeft.y + dy),
            size = size,
            fill = backFill,
            stroke = stroke.copy(alpha = 0.55f),
            radius = r,
            strokeWidth = 1.dp.toPx(),
        )
    }
    drawRoundedBox(
        topLeft = topLeft,
        size = size,
        fill = fill,
        stroke = stroke,
        radius = r,
        strokeWidth = 1.3.dp.toPx(),
    )
    drawCenteredLabels(
        center = Offset(topLeft.x + size.width / 2f, topLeft.y + size.height / 2f),
        tm = tm,
        title = title,
        subtitle = subtitle,
        titleStyle = titleStyle,
        subStyle = subStyle,
    )
}

private fun DrawScope.drawCenteredLabels(
    center: Offset,
    tm: TextMeasurer,
    title: String,
    subtitle: String? = null,
    titleStyle: TextStyle,
    subStyle: TextStyle,
) {
    val tLayout = tm.measure(title, style = titleStyle)
    if (subtitle.isNullOrBlank()) {
        drawText(
            textLayoutResult = tLayout,
            topLeft = Offset(center.x - tLayout.size.width / 2f, center.y - tLayout.size.height / 2f),
        )
    } else {
        val sLayout = tm.measure(subtitle, style = subStyle)
        val gap = 2.dp.toPx()
        val totalH = tLayout.size.height + gap + sLayout.size.height
        val topY = center.y - totalH / 2f
        drawText(
            textLayoutResult = tLayout,
            topLeft = Offset(center.x - tLayout.size.width / 2f, topY),
        )
        drawText(
            textLayoutResult = sLayout,
            topLeft = Offset(center.x - sLayout.size.width / 2f, topY + tLayout.size.height + gap),
        )
    }
}

private fun DrawScope.drawPlusNode(
    center: Offset,
    radius: Float,
    fill: Color,
    stroke: Color,
) {
    drawCircle(color = fill, radius = radius, center = center)
    drawCircle(color = stroke, radius = radius, center = center, style = Stroke(width = 1.4.dp.toPx()))
    val arm = radius * 0.48f
    drawLine(stroke, Offset(center.x - arm, center.y), Offset(center.x + arm, center.y), 1.6.dp.toPx(), StrokeCap.Round)
    drawLine(stroke, Offset(center.x, center.y - arm), Offset(center.x, center.y + arm), 1.6.dp.toPx(), StrokeCap.Round)
}

// ============================================================================
// TongXing Native Diagrams (inspired by 4C2026 Defense Slides 18, 21, 22)
// ============================================================================

@Composable
internal fun TongXingArchitectureDiagram(locale: AppLocale) {
    val isZh = locale == AppLocale.ZH
    val cs = MaterialTheme.colorScheme
    val sans = MaterialTheme.typography.bodySmall.fontFamily
    val mono = LocalMonoFontFamily.current

    val headingStyle = TextStyle(fontFamily = sans, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
    val badgeStyle = TextStyle(fontFamily = mono, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = cs.onPrimary)
    val nodeTitle = TextStyle(fontFamily = sans, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
    val nodeSub = TextStyle(fontFamily = mono, fontSize = 9.5.sp, color = cs.onSurfaceVariant)
    val whiteTitle = nodeTitle.copy(color = cs.onError)
    val barText = TextStyle(fontFamily = mono, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = cs.error)

    DiagramCanvasFrame(
        caption = if (isZh) {
            "图 1：单机异构硬件隔离架构"
        } else {
            "Fig. 1: On-device heterogeneous hardware architecture"
        },
        minWidth = 740.dp,
        height = 318.dp,
    ) { tm ->
        val w = size.width
        val h = size.height
        val gap = 14.dp.toPx()
        val halfW = (w - gap) / 2f
        val barH = 30.dp.toPx()
        val panelH = h - barH - 14.dp.toPx()

        // Left container: SafetyCore (NPU)
        drawRoundedBox(
            topLeft = Offset(0f, 0f),
            size = Size(halfW, panelH),
            fill = cs.primaryContainer.copy(alpha = 0.16f),
            stroke = cs.primary.copy(alpha = 0.55f),
            radius = 12.dp.toPx(),
            strokeWidth = 1.4.dp.toPx(),
        )
        drawText(
            tm.measure(if (isZh) "实时避障引擎" else "Obstacle Engine", headingStyle.copy(color = cs.primary)),
            topLeft = Offset(14.dp.toPx(), 10.dp.toPx()),
        )
        // NPU badge
        val npuBadge = Size(48.dp.toPx(), 18.dp.toPx())
        drawRoundedBox(
            topLeft = Offset(halfW - npuBadge.width - 12.dp.toPx(), 10.dp.toPx()),
            size = npuBadge,
            fill = cs.primary,
            stroke = Color.Transparent,
            radius = 9.dp.toPx(),
        )
        drawCenteredLabels(
            Offset(halfW - npuBadge.width / 2f - 12.dp.toPx(), 10.dp.toPx() + npuBadge.height / 2f),
            tm, "NPU", null, badgeStyle, nodeSub,
        )

        // Camera box
        val camRect = Size(72.dp.toPx(), 54.dp.toPx())
        val camPos = Offset(14.dp.toPx(), 66.dp.toPx())
        drawRoundedBox(camPos, camRect, cs.surface, cs.primary.copy(alpha = 0.6f))
        drawCenteredLabels(
            Offset(camPos.x + camRect.width / 2f, camPos.y + camRect.height / 2f),
            tm, if (isZh) "胸前相机" else "Camera", "15 Hz", nodeTitle, nodeSub,
        )

        // Three parallel NPU models (stacked visually)
        val mX = camPos.x + camRect.width + 22.dp.toPx()
        val mW = halfW - mX - 28.dp.toPx()
        val mH = 27.dp.toPx()
        val mGap = 7.dp.toPx()
        val models = listOf(
            (if (isZh) "YOLOX 目标检测" else "YOLOX Detection") to "3.12 ms",
            (if (isZh) "MiDaS 相对深度" else "MiDaS Depth") to "3.07 ms",
            (if (isZh) "FFNet 语义分割" else "FFNet Segmentation") to "4.09 ms",
        )
        val mTop = 40.dp.toPx()
        val camMidY = camPos.y + camRect.height / 2f
        val mergeX = mX + mW + 14.dp.toPx()
        val fuseY = mTop + 3 * mH + 2 * mGap + 18.dp.toPx()
        val fuseH = 34.dp.toPx()
        val fuseW = halfW - 28.dp.toPx()

        models.forEachIndexed { idx, (name, ms) ->
            val y = mTop + idx * (mH + mGap)
            val midY = y + mH / 2f
            drawRoundedBox(Offset(mX, y), Size(mW, mH), cs.surface, cs.primary.copy(alpha = 0.45f), radius = 6.dp.toPx())
            drawCenteredLabels(Offset(mX + mW / 2f, midY), tm, "$name  $ms", null, nodeTitle, nodeSub)
            // Fan-out from camera
            val path = Path().apply {
                moveTo(camPos.x + camRect.width, camMidY)
                lineTo(camPos.x + camRect.width + 10.dp.toPx(), camMidY)
                lineTo(camPos.x + camRect.width + 10.dp.toPx(), midY)
                lineTo(mX, midY)
            }
            drawPath(path, cs.primary.copy(alpha = 0.65f), style = Stroke(1.3.dp.toPx(), join = StrokeJoin.Round))
            // Fan-in to fusion
            val outPath = Path().apply {
                moveTo(mX + mW, midY)
                lineTo(mergeX, midY)
                lineTo(mergeX, fuseY + fuseH / 2f)
            }
            drawPath(outPath, cs.primary.copy(alpha = 0.55f), style = Stroke(1.3.dp.toPx(), join = StrokeJoin.Round))
        }

        // Late fusion box
        drawRoundedBox(Offset(14.dp.toPx(), fuseY), Size(fuseW, fuseH), cs.primaryContainer.copy(alpha = 0.65f), cs.primary.copy(alpha = 0.65f))
        drawCenteredLabels(
            Offset(14.dp.toPx() + fuseW / 2f, fuseY + fuseH / 2f),
            tm,
            if (isZh) "后融合：地面尺度恢复 + 双路径障碍提取" else "Late Fusion: Scale Recovery + Dual-Path Extraction",
            null, nodeTitle, nodeSub,
        )

        // Bottom SafetyCore row: DeepSORT -> TTC -> Alert
        val bY = fuseY + fuseH + 18.dp.toPx()
        val bH = 38.dp.toPx()
        val bGap = 14.dp.toPx()
        val bW = (fuseW - 2 * bGap) / 3f

        drawArrow(Offset(14.dp.toPx() + bW / 2f, fuseY + fuseH), Offset(14.dp.toPx() + bW / 2f, bY), cs.primary)

        drawRoundedBox(Offset(14.dp.toPx(), bY), Size(bW, bH), cs.surface, cs.primary.copy(alpha = 0.55f))
        drawCenteredLabels(Offset(14.dp.toPx() + bW / 2f, bY + bH / 2f), tm, "DeepSORT", "MobileNetV2", nodeTitle, nodeSub)

        val ttcX = 14.dp.toPx() + bW + bGap
        drawArrow(Offset(14.dp.toPx() + bW, bY + bH / 2f), Offset(ttcX, bY + bH / 2f), cs.primary)
        drawRoundedBox(Offset(ttcX, bY), Size(bW, bH), cs.surface, cs.primary.copy(alpha = 0.55f))
        drawCenteredLabels(Offset(ttcX + bW / 2f, bY + bH / 2f), tm, if (isZh) "TTC 评估" else "TTC Grading", "5 levels", nodeTitle, nodeSub)

        val alertX = ttcX + bW + bGap
        drawArrow(Offset(ttcX + bW, bY + bH / 2f), Offset(alertX, bY + bH / 2f), cs.error)
        drawRoundedBox(Offset(alertX, bY), Size(bW, bH), cs.error, cs.error)
        drawCenteredLabels(Offset(alertX + bW / 2f, bY + bH / 2f), tm, if (isZh) "安全告警" else "Safety Alert", null, whiteTitle, nodeSub)

        // Preemption arrow from Alert down to bottom audio bar
        val barY = panelH + 14.dp.toPx()
        drawArrow(
            Offset(alertX + bW / 2f, bY + bH),
            Offset(alertX + bW / 2f, barY),
            cs.error,
            dashed = true,
        )

        // Footer stat in SafetyCore
        drawText(
            tm.measure("35.16 ms avg / 47.07 ms P95", nodeSub.copy(color = cs.primary)),
            topLeft = Offset(16.dp.toPx(), panelH - 18.dp.toPx()),
        )

        // Right container: AgentCore (GPU)
        val rX = halfW + gap
        drawRoundedBox(
            topLeft = Offset(rX, 0f),
            size = Size(halfW, panelH),
            fill = cs.secondaryContainer.copy(alpha = 0.22f),
            stroke = cs.secondary.copy(alpha = 0.55f),
            radius = 12.dp.toPx(),
            strokeWidth = 1.4.dp.toPx(),
        )
        drawText(
            tm.measure(if (isZh) "本地语音助理" else "Local Voice Agent", headingStyle.copy(color = cs.secondary)),
            topLeft = Offset(rX + 14.dp.toPx(), 10.dp.toPx()),
        )
        drawRoundedBox(
            topLeft = Offset(rX + halfW - npuBadge.width - 12.dp.toPx(), 10.dp.toPx()),
            size = npuBadge,
            fill = cs.secondary,
            stroke = Color.Transparent,
            radius = 9.dp.toPx(),
        )
        drawCenteredLabels(
            Offset(rX + halfW - npuBadge.width / 2f - 12.dp.toPx(), 10.dp.toPx() + npuBadge.height / 2f),
            tm, "GPU", null, badgeStyle.copy(color = cs.onSecondary), nodeSub,
        )

        val inW = halfW - 28.dp.toPx()
        // Top row: Offline ASR -> Qwen3-1.7B
        val asrW = inW * 0.34f
        val llmW = inW - asrW - 14.dp.toPx()
        val rTopY = 42.dp.toPx()
        val rTopH = 42.dp.toPx()
        drawRoundedBox(Offset(rX + 14.dp.toPx(), rTopY), Size(asrW, rTopH), cs.surface, cs.secondary.copy(alpha = 0.55f))
        drawCenteredLabels(Offset(rX + 14.dp.toPx() + asrW / 2f, rTopY + rTopH / 2f), tm, if (isZh) "离线 ASR" else "Offline ASR", "Paraformer", nodeTitle, nodeSub)

        val llmX = rX + 14.dp.toPx() + asrW + 14.dp.toPx()
        drawArrow(Offset(rX + 14.dp.toPx() + asrW, rTopY + rTopH / 2f), Offset(llmX, rTopY + rTopH / 2f), cs.secondary)
        drawRoundedBox(Offset(llmX, rTopY), Size(llmW, rTopH), cs.secondaryContainer.copy(alpha = 0.75f), cs.secondary.copy(alpha = 0.7f))
        drawCenteredLabels(Offset(llmX + llmW / 2f, rTopY + rTopH / 2f), tm, "Qwen3-1.7B Q4_0", if (isZh) "OpenCL / 预热 KV Cache" else "OpenCL / Pre-warmed KV", nodeTitle, nodeSub)

        // Middle bar: ReAct Router + Response Pruning
        val reactY = rTopY + rTopH + 16.dp.toPx()
        val reactH = 34.dp.toPx()
        drawArrow(Offset(llmX + llmW / 2f, rTopY + rTopH), Offset(llmX + llmW / 2f, reactY), cs.secondary)
        drawRoundedBox(Offset(rX + 14.dp.toPx(), reactY), Size(inW, reactH), cs.surface, cs.secondary.copy(alpha = 0.55f))
        drawCenteredLabels(
            Offset(rX + 14.dp.toPx() + inW / 2f, reactY + reactH / 2f),
            tm,
            if (isZh) "工具路由 + 返回结果裁剪（-90% 上下文）" else "Tool Router + Response Pruning (-90% tokens)",
            null, nodeTitle, nodeSub,
        )

        // Combined tools bar
        val comboY = reactY + reactH + 16.dp.toPx()
        val comboH = 32.dp.toPx()
        drawArrow(Offset(rX + 14.dp.toPx() + inW / 2f, reactY + reactH), Offset(rX + 14.dp.toPx() + inW / 2f, comboY), cs.secondary)
        drawRoundedBox(Offset(rX + 14.dp.toPx(), comboY), Size(inW, comboH), cs.secondaryContainer.copy(alpha = 0.55f), cs.secondary.copy(alpha = 0.6f))
        drawCenteredLabels(
            Offset(rX + 14.dp.toPx() + inW / 2f, comboY + comboH / 2f),
            tm,
            if (isZh) "复合语义工具与短代号映射（L1–L3）" else "Composite Semantic Tools & Short IDs (L1–L3)",
            null, nodeTitle, nodeSub,
        )

        // 4 MCP services row
        val mcpY = comboY + comboH + 16.dp.toPx()
        val mcpH = 30.dp.toPx()
        val mcpGap = 8.dp.toPx()
        val mcpW = (inW - 3 * mcpGap) / 4f
        val services = if (isZh) listOf("高德导航", "滴滴打车", "12306", "屏幕朗读") else listOf("Maps Nav", "Ride Hail", "Rail 12306", "Screen VLM")
        services.forEachIndexed { idx, label ->
            val sx = rX + 14.dp.toPx() + idx * (mcpW + mcpGap)
            drawArrow(Offset(sx + mcpW / 2f, comboY + comboH), Offset(sx + mcpW / 2f, mcpY), cs.secondary.copy(alpha = 0.7f), headSize = 5.dp.toPx())
            drawRoundedBox(Offset(sx, mcpY), Size(mcpW, mcpH), cs.surface, cs.outlineVariant.copy(alpha = 0.75f), radius = 6.dp.toPx())
            drawCenteredLabels(Offset(sx + mcpW / 2f, mcpY + mcpH / 2f), tm, label, null, nodeTitle.copy(fontSize = 10.sp), nodeSub)
        }

        // TTS footer inside AgentCore
        drawText(
            tm.measure(if (isZh) "Android TTS 播报 / MCP 协议" else "Android TTS / MCP protocol", nodeSub.copy(color = cs.secondary)),
            topLeft = Offset(rX + 16.dp.toPx(), panelH - 18.dp.toPx()),
        )

        // Bottom full-width Audio Priority bar
        drawRoundedBox(
            topLeft = Offset(0f, barY),
            size = Size(w, barH),
            fill = cs.errorContainer.copy(alpha = 0.45f),
            stroke = cs.error.copy(alpha = 0.55f),
            radius = 8.dp.toPx(),
        )
        drawCenteredLabels(
            Offset(w / 2f, barY + barH / 2f),
            tm,
            if (isZh) "音频优先级仲裁：SAFETY（安全预警） >  SYSTEM（系统提示） >  ASSISTANT（语音助理）" else "Audio Priority Arbiter:  SAFETY  >  SYSTEM  >  ASSISTANT",
            null, barText, nodeSub,
        )
    }
}

@Composable
internal fun TongXingScaleRecoveryDiagram(locale: AppLocale) {
    val isZh = locale == AppLocale.ZH
    val cs = MaterialTheme.colorScheme
    val sans = MaterialTheme.typography.bodySmall.fontFamily
    val mono = LocalMonoFontFamily.current

    val titleStyle = TextStyle(fontFamily = sans, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
    val subStyle = TextStyle(fontFamily = mono, fontSize = 9.5.sp, color = cs.onSurfaceVariant)
    val eqStyle = TextStyle(fontFamily = mono, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)

    DiagramCanvasFrame(
        caption = if (isZh) {
            "图 2：基于地面语义平面的单目深度尺度恢复"
        } else {
            "Fig. 2: Ground-constrained monocular depth scale recovery"
        },
        minWidth = 700.dp,
        height = 258.dp,
    ) { tm ->
        val w = size.width
        val h = size.height
        val splitX = w * 0.56f

        // Vertical dashed separator
        drawLine(
            color = cs.outlineVariant.copy(alpha = 0.6f),
            start = Offset(splitX, 8.dp.toPx()),
            end = Offset(splitX, h - 8.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)),
        )

        // LEFT: Side-view geometric diagram
        val groundY = h - 34.dp.toPx()
        val camBox = Size(78.dp.toPx(), 34.dp.toPx())
        val camPos = Offset(14.dp.toPx(), 24.dp.toPx())
        val camPivot = Offset(camPos.x + camBox.width, camPos.y + camBox.height * 0.5f)
        val groundHitX = splitX * 0.62f
        val objX = splitX * 0.80f
        val objW = 24.dp.toPx()
        val objTopY = h * 0.42f

        drawText(
            tm.measure(if (isZh) "几何约束（侧视图）" else "Side-view geometry", titleStyle.copy(color = cs.onSurfaceVariant)),
            topLeft = Offset(14.dp.toPx(), 2.dp.toPx()),
        )

        // Ground baseline & FFNet highlight
        drawRoundRect(
            color = cs.primary.copy(alpha = 0.16f),
            topLeft = Offset(splitX * 0.22f, groundY - 4.dp.toPx()),
            size = Size(splitX * 0.56f, 8.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx()),
        )
        drawLine(cs.primary, Offset(14.dp.toPx(), groundY), Offset(splitX - 18.dp.toPx(), groundY), 2.4.dp.toPx(), StrokeCap.Round)
        drawText(
            tm.measure(if (isZh) "地面（FFNet 语义分割识别）" else "Ground plane (FFNet mask)", subStyle.copy(color = cs.primary)),
            topLeft = Offset(splitX * 0.25f, groundY + 8.dp.toPx()),
        )

        // Camera box
        drawRoundedBox(camPos, camBox, cs.surface, cs.outline, radius = 8.dp.toPx())
        drawCenteredLabels(
            Offset(camPos.x + camBox.width / 2f, camPos.y + camBox.height / 2f),
            tm, if (isZh) "胸前支架相机" else "Chest camera", null, titleStyle, subStyle,
        )

        // Height arrow h = 1.2m
        val hLineX = camPos.x + camBox.width * 0.48f
        drawArrow(Offset(hLineX, camPos.y + camBox.height + 2.dp.toPx()), Offset(hLineX, groundY - 2.dp.toPx()), cs.tertiary, headSize = 5.5.dp.toPx())
        drawArrow(Offset(hLineX, groundY - 2.dp.toPx()), Offset(hLineX, camPos.y + camBox.height + 2.dp.toPx()), cs.tertiary, headSize = 5.5.dp.toPx())
        drawText(
            tm.measure(if (isZh) "h = 1.2m\n(已知)" else "h = 1.2m\n(known)", subStyle.copy(color = cs.tertiary)),
            topLeft = Offset(6.dp.toPx(), (camPos.y + camBox.height + groundY) * 0.48f),
        )

        // Horizontal reference dashed line
        drawLine(
            cs.outlineVariant,
            camPivot,
            Offset(splitX - 42.dp.toPx(), camPivot.y),
            1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)),
        )

        // Pitch angle arc
        val arcR = 36.dp.toPx()
        drawArc(
            color = cs.secondary,
            startAngle = 0f,
            sweepAngle = 52f,
            useCenter = false,
            topLeft = Offset(camPivot.x - arcR, camPivot.y - arcR),
            size = Size(arcR * 2, arcR * 2),
            style = Stroke(1.6.dp.toPx()),
        )
        drawText(
            tm.measure(if (isZh) "θ 俯仰角" else "pitch θ", subStyle.copy(color = cs.secondary)),
            topLeft = Offset(camPivot.x + arcR + 6.dp.toPx(), camPivot.y + 4.dp.toPx()),
        )

        // Blue dashed ray to ground anchor (D = h / sin θ)
        drawArrow(camPivot, Offset(groundHitX, groundY - 3.dp.toPx()), cs.primary, dashed = true)
        drawCircle(cs.primary, 4.5.dp.toPx(), Offset(groundHitX, groundY))
        drawText(
            tm.measure("D = h / sin(θ)", subStyle.copy(color = cs.primary, fontWeight = FontWeight.SemiBold)),
            topLeft = Offset(camPivot.x + 2.dp.toPx(), (camPivot.y + groundY) * 0.56f),
        )

        // Obstacle block
        drawRoundedBox(
            Offset(objX, objTopY),
            Size(objW, groundY - objTopY),
            cs.errorContainer.copy(alpha = 0.55f),
            cs.error.copy(alpha = 0.8f),
            radius = 4.dp.toPx(),
        )
        drawText(
            tm.measure(if (isZh) "障碍物" else "Obstacle", subStyle.copy(color = cs.error, fontWeight = FontWeight.SemiBold)),
            topLeft = Offset(objX - 4.dp.toPx(), objTopY - 18.dp.toPx()),
        )

        // Red dashed ray to obstacle (d_rel)
        drawArrow(camPivot, Offset(objX - 2.dp.toPx(), (objTopY + groundY) * 0.48f), cs.error.copy(alpha = 0.85f), dashed = true)
        drawText(
            tm.measure("d_rel", subStyle.copy(color = cs.error)),
            topLeft = Offset((camPivot.x + objX) * 0.56f, camPivot.y + 30.dp.toPx()),
        )

        // RIGHT: 5-step vertical derivation pipeline
        val rLeft = splitX + 18.dp.toPx()
        val rW = w - rLeft - 8.dp.toPx()
        drawText(
            tm.measure(if (isZh) "尺度恢复推导" else "Scale recovery derivation", titleStyle.copy(color = cs.onSurfaceVariant)),
            topLeft = Offset(rLeft, 2.dp.toPx()),
        )

        val steps = listOf(
            Triple(if (isZh) "已知：h = 1.2 m，俯仰角 θ" else "Known: h = 1.2 m, pitch θ", cs.tertiaryContainer.copy(alpha = 0.45f), cs.tertiary),
            Triple(if (isZh) "测得：地面中位深度 d_median (MiDaS)" else "Measure: ground d_median (MiDaS)", cs.primaryContainer.copy(alpha = 0.45f), cs.primary),
            Triple("D_est = h / sin(θ)", cs.secondaryContainer.copy(alpha = 0.55f), cs.secondary),
            Triple("scale = D_est * d_median", cs.surfaceContainerHighest.copy(alpha = 0.7f), cs.outline),
            Triple("d_abs = scale / d_rel", cs.primaryContainer.copy(alpha = 0.85f), cs.primary),
        )
        val stepH = 33.dp.toPx()
        val stepGap = 12.dp.toPx()
        val startY = 26.dp.toPx()
        steps.forEachIndexed { idx, (label, fill, border) ->
            val y = startY + idx * (stepH + stepGap)
            drawRoundedBox(Offset(rLeft, y), Size(rW, stepH), fill, border.copy(alpha = 0.65f), radius = 8.dp.toPx())
            drawCenteredLabels(
                Offset(rLeft + rW / 2f, y + stepH / 2f),
                tm, label, null,
                if (idx >= 2) eqStyle else titleStyle,
                subStyle,
            )
            if (idx < steps.lastIndex) {
                drawArrow(
                    Offset(rLeft + rW / 2f, y + stepH),
                    Offset(rLeft + rW / 2f, y + stepH + stepGap),
                    border.copy(alpha = 0.75f),
                    headSize = 5.dp.toPx(),
                )
            }
        }
    }
}

@Composable
internal fun TongXingLatencyChart(locale: AppLocale) {
    val isZh = locale == AppLocale.ZH
    val cs = MaterialTheme.colorScheme
    val sans = MaterialTheme.typography.bodySmall.fontFamily
    val mono = LocalMonoFontFamily.current

    val labelStyle = TextStyle(fontFamily = sans, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
    val valStyle = TextStyle(fontFamily = mono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = cs.onSurface)
    val subStyle = TextStyle(fontFamily = sans, fontSize = 9.5.sp, color = cs.onSurfaceVariant)
    val tickStyle = TextStyle(fontFamily = mono, fontSize = 9.5.sp, color = cs.onSurfaceVariant)

    DiagramCanvasFrame(
        caption = if (isZh) {
            "图 3：典型避障方案端到端延迟与 320 ms 安全基准对比"
        } else {
            "Fig. 3: End-to-end obstacle warning latency vs. 320 ms threshold"
        },
        minWidth = 720.dp,
        height = 236.dp,
    ) { tm ->
        val w = size.width
        val h = size.height
        val padL = 18.dp.toPx()
        val padR = 18.dp.toPx()
        val axisY = h * 0.50f
        val plotW = w - padL - padR

        // Piecewise non-linear mapping so 0..320ms takes 66% of axis and 320..1400ms takes 34%
        fun xOf(ms: Float): Float {
            val frac = if (ms <= 320f) {
                (ms / 320f) * 0.66f
            } else {
                0.66f + ((ms - 320f) / 1080f).coerceIn(0f, 1f) * 0.34f
            }
            return padL + frac * plotW
        }

        val threshX = xOf(320f)

        // Safe zone (left) & unsafe zone (right) subtle tinted bands
        drawRoundRect(
            color = cs.primaryContainer.copy(alpha = 0.18f),
            topLeft = Offset(padL, 6.dp.toPx()),
            size = Size(threshX - padL, h - 12.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx()),
        )
        drawRoundRect(
            color = cs.errorContainer.copy(alpha = 0.22f),
            topLeft = Offset(threshX, 6.dp.toPx()),
            size = Size(w - padR - threshX, h - 12.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx()),
        )

        // Zone headers
        drawText(
            tm.measure(if (isZh) "安全区 (< 320 ms)" else "Safe zone (< 320 ms)", subStyle.copy(color = cs.primary, fontWeight = FontWeight.SemiBold)),
            topLeft = Offset(padL + 8.dp.toPx(), 10.dp.toPx()),
        )
        drawText(
            tm.measure(if (isZh) "超出安全基准" else "Above threshold", subStyle.copy(color = cs.error, fontWeight = FontWeight.SemiBold)),
            topLeft = Offset(threshX + 8.dp.toPx(), 10.dp.toPx()),
        )

        // 320 ms vertical dashed threshold
        drawLine(
            color = cs.error,
            start = Offset(threshX, 6.dp.toPx()),
            end = Offset(threshX, h - 6.dp.toPx()),
            strokeWidth = 1.6.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f)),
        )

        // Horizontal main axis
        drawLine(cs.onSurface.copy(alpha = 0.55f), Offset(padL, axisY), Offset(w - padR, axisY), 1.8.dp.toPx())

        // Axis ticks
        listOf(0f to "0", 100f to "100ms", 200f to "200ms", 320f to "320ms", 500f to "500ms", 1000f to "1s").forEach { (ms, txt) ->
            val x = xOf(ms)
            drawLine(cs.onSurfaceVariant, Offset(x, axisY - 4.dp.toPx()), Offset(x, axisY + 4.dp.toPx()), 1.2.dp.toPx())
            val lay = tm.measure(txt, tickStyle.copy(color = if (ms == 320f) cs.error else cs.onSurfaceVariant))
            drawText(lay, topLeft = Offset(x - lay.size.width / 2f, axisY + 7.dp.toPx()))
        }

        // Data points alternating top / bottom
        data class LatencyPoint(val ms: Float, val top: Boolean, val title: String, val value: String, val note: String, val color: Color, val cardCenterX: Float)
        val pts = listOf(
            LatencyPoint(35f, true, if (isZh) "同行" else "TongXing", "35.16 ms", if (isZh) "三路融合，离线" else "3-model fusion", cs.primary, xOf(52f)),
            LatencyPoint(50f, false, if (isZh) "超声盲杖" else "Ultrasonic cane", "~50 ms", if (isZh) "仅距离，无语义" else "Distance only", cs.outline, xOf(64f)),
            LatencyPoint(125f, true, if (isZh) "智能眼镜" else "Smart glasses", "~125 ms", if (isZh) "轻量嵌入式外设" else "Wearable", cs.secondary, xOf(148f)),
            LatencyPoint(175f, false, if (isZh) "CV 智能手杖" else "CV smart cane", "150–200 ms", if (isZh) "边缘检测外设" else "Edge cane", cs.secondary, xOf(184f)),
            LatencyPoint(275f, true, if (isZh) "可穿戴预警" else "Wearable vest", "250–300 ms", "NOA / Biped", cs.tertiary, xOf(262f)),
            LatencyPoint(850f, true, if (isZh) "手机 + 云端视觉" else "Phone + Cloud VLM", "377–1332 ms", if (isZh) "远超安全基准" else "Exceeds budget", cs.error, (threshX + w - padR) * 0.52f),
        )

        val cardW = 122.dp.toPx()
        val cardH = 56.dp.toPx()

        pts.forEach { pt ->
            val px = xOf(pt.ms)
            val cardY = if (pt.top) 30.dp.toPx() else axisY + 28.dp.toPx()
            val cardX = (pt.cardCenterX - cardW / 2f).coerceIn(padL + 2.dp.toPx(), w - padR - cardW - 2.dp.toPx())
            val stemY = if (pt.top) cardY + cardH else cardY

            // Connector stem
            drawLine(pt.color.copy(alpha = 0.7f), Offset(px, axisY), Offset(px, stemY), 1.4.dp.toPx())
            drawCircle(pt.color, 5.dp.toPx(), Offset(px, axisY))

            // Card
            drawRoundedBox(
                Offset(cardX, cardY),
                Size(cardW, cardH),
                fill = if (pt.ms == 35f) cs.primaryContainer.copy(alpha = 0.75f) else cs.surface,
                stroke = pt.color.copy(alpha = 0.75f),
                radius = 8.dp.toPx(),
            )
            val tLay = tm.measure(pt.title, labelStyle.copy(color = pt.color))
            val vLay = tm.measure(pt.value, valStyle.copy(color = pt.color))
            val nLay = tm.measure(pt.note, subStyle)
            val cx = cardX + cardW / 2f
            drawText(tLay, topLeft = Offset(cx - tLay.size.width / 2f, cardY + 6.dp.toPx()))
            drawText(vLay, topLeft = Offset(cx - vLay.size.width / 2f, cardY + 21.dp.toPx()))
            drawText(nLay, topLeft = Offset(cx - nLay.size.width / 2f, cardY + 38.dp.toPx()))
        }
    }
}

// ============================================================================
// ANVIL Native Diagrams (inspired by arXiv:2603.26835 Figures 1, 2, 4)
// ============================================================================

@Composable
internal fun AnvilPipelineDiagram(locale: AppLocale) {
    val isZh = locale == AppLocale.ZH
    val cs = MaterialTheme.colorScheme
    val sans = MaterialTheme.typography.bodySmall.fontFamily
    val mono = LocalMonoFontFamily.current

    val hwStyle = TextStyle(fontFamily = mono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = cs.primary)
    val boxTitle = TextStyle(fontFamily = sans, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
    val boxSub = TextStyle(fontFamily = mono, fontSize = 9.5.sp, color = cs.onSurfaceVariant)
    val tinyStyle = TextStyle(fontFamily = mono, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)

    DiagramCanvasFrame(
        caption = if (isZh) {
            "图 1：ANVIL 三处理器异步流水线"
        } else {
            "Fig. 1: ANVIL three-processor asynchronous pipeline"
        },
        minWidth = 760.dp,
        height = 178.dp,
    ) { tm ->
        val w = size.width
        val topY = 28.dp.toPx()
        val boxH = 82.dp.toPx()
        val midY = topY + boxH / 2f

        // Compute horizontal layout proportions
        val x0 = 6.dp.toPx()
        val wDecode = w * 0.145f
        val xCpu = x0 + wDecode + 22.dp.toPx()
        val wCpu = w * 0.145f
        val xGpu1 = xCpu + wCpu + 18.dp.toPx()
        val wGpu1 = w * 0.175f
        val xT6 = xGpu1 + wGpu1 + 26.dp.toPx()
        val wT6 = 34.dp.toPx()
        val xHtp = xT6 + wT6 + 22.dp.toPx()
        val wHtp = w * 0.145f
        val xT3 = xHtp + wHtp + 16.dp.toPx()
        val wT3 = 28.dp.toPx()
        val xGpu2 = xT3 + wT3 + 16.dp.toPx()
        val wGpu2 = w - xGpu2 - 48.dp.toPx()
        val xOut = xGpu2 + wGpu2 + 14.dp.toPx()
        val wOut = 30.dp.toPx()

        // 1. H.264 Decode
        drawRoundedBox(Offset(x0, topY), Size(wDecode, boxH), cs.tertiaryContainer.copy(alpha = 0.45f), cs.tertiary.copy(alpha = 0.7f))
        drawCenteredLabels(Offset(x0 + wDecode / 2f, midY), tm, "H.264 Decode", "export_mvs\nI_0, I_1, MV", boxTitle, boxSub)

        // 2. CPU Prealign
        drawArrow(Offset(x0 + wDecode, midY), Offset(xCpu, midY), cs.onSurfaceVariant)
        val cpuHdr = tm.measure("CPU", hwStyle.copy(color = cs.primary))
        drawText(cpuHdr, topLeft = Offset(xCpu + wCpu / 2f - cpuHdr.size.width / 2f, 6.dp.toPx()))
        drawRoundedBox(Offset(xCpu, topY), Size(wCpu, boxH), cs.primaryContainer.copy(alpha = 0.45f), cs.primary.copy(alpha = 0.7f))
        drawCenteredLabels(Offset(xCpu + wCpu / 2f, midY), tm, if (isZh) "运动场稠密化" else "Prealign", "ZOH + 4x↓\n2.9 ms", boxTitle, boxSub)

        // 3. GPU Smooth + Warp + Quant
        drawArrow(Offset(xCpu + wCpu, midY), Offset(xGpu1, midY), cs.onSurfaceVariant)
        val g1Hdr = tm.measure("GPU (Vulkan)", hwStyle.copy(color = cs.secondary))
        drawText(g1Hdr, topLeft = Offset(xGpu1 + wGpu1 / 2f - g1Hdr.size.width / 2f, 6.dp.toPx()))
        drawRoundedBox(Offset(xGpu1, topY), Size(wGpu1, boxH), cs.secondaryContainer.copy(alpha = 0.55f), cs.secondary.copy(alpha = 0.75f))
        drawCenteredLabels(Offset(xGpu1 + wGpu1 / 2f, midY), tm, if (isZh) "平滑 + 重映射" else "Smooth + Warp", "med5 + Gauss\n+ quant 3.7 ms", boxTitle, boxSub)

        // Copy arrow + Stacked 6ch tensor
        drawArrow(Offset(xGpu1 + wGpu1, midY), Offset(xT6 - 2.dp.toPx(), midY), cs.onSurfaceVariant)
        val cpLay = tm.measure("0.9ms", tinyStyle.copy(color = cs.onSurfaceVariant))
        drawText(cpLay, topLeft = Offset((xGpu1 + wGpu1 + xT6) / 2f - cpLay.size.width / 2f, midY - 15.dp.toPx()))
        drawStackedBlock(
            topLeft = Offset(xT6, midY - 16.dp.toPx()),
            size = Size(wT6, 32.dp.toPx()),
            layers = 3,
            fill = cs.primaryContainer,
            backFill = cs.primaryContainer.copy(alpha = 0.6f),
            stroke = cs.primary,
            tm = tm,
            title = "6ch",
            titleStyle = tinyStyle,
            subStyle = boxSub,
        )

        // 4. HTP ANVIL
        drawArrow(Offset(xT6 + wT6 + 6.dp.toPx(), midY), Offset(xHtp, midY), cs.primary)
        val htpHdr = tm.measure("HTP (INT8)", hwStyle.copy(color = cs.primary))
        drawText(htpHdr, topLeft = Offset(xHtp + wHtp / 2f - htpHdr.size.width / 2f, 6.dp.toPx()))
        drawRoundedBox(Offset(xHtp, topY), Size(wHtp, boxH), cs.primary.copy(alpha = 0.14f), cs.primary, strokeWidth = 1.6.dp.toPx())
        drawCenteredLabels(Offset(xHtp + wHtp / 2f, midY), tm, "ANVIL", "Conv + ReLU\n13–17 ms", boxTitle.copy(color = cs.primary), boxSub)

        // 3ch tensor
        drawArrow(Offset(xHtp + wHtp, midY), Offset(xT3, midY), cs.onSurfaceVariant)
        drawStackedBlock(
            topLeft = Offset(xT3, midY - 14.dp.toPx()),
            size = Size(wT3, 28.dp.toPx()),
            layers = 2,
            fill = cs.secondaryContainer,
            backFill = cs.secondaryContainer.copy(alpha = 0.6f),
            stroke = cs.secondary,
            tm = tm,
            title = "3ch",
            titleStyle = tinyStyle,
            subStyle = boxSub,
        )

        // 5. GPU Post-process
        drawArrow(Offset(xT3 + wT3 + 4.dp.toPx(), midY), Offset(xGpu2, midY), cs.onSurfaceVariant)
        val g2Hdr = tm.measure("GPU (Vulkan)", hwStyle.copy(color = cs.secondary))
        drawText(g2Hdr, topLeft = Offset(xGpu2 + wGpu2 / 2f - g2Hdr.size.width / 2f, 6.dp.toPx()))
        drawRoundedBox(Offset(xGpu2, topY), Size(wGpu2, boxH), cs.secondaryContainer.copy(alpha = 0.55f), cs.secondary.copy(alpha = 0.75f))
        drawCenteredLabels(Offset(xGpu2 + wGpu2 / 2f, midY), tm, if (isZh) "后处理" else "Post-process", "dequant + res\nYUV420 3.3 ms", boxTitle, boxSub)

        // 6. Output Î_0.5
        drawArrow(Offset(xGpu2 + wGpu2, midY), Offset(xOut, midY), cs.onSurfaceVariant, headSize = 5.dp.toPx())
        drawRoundedBox(Offset(xOut, midY - 18.dp.toPx()), Size(wOut, 36.dp.toPx()), cs.primary, cs.primary, radius = 6.dp.toPx())
        drawCenteredLabels(Offset(xOut + wOut / 2f, midY), tm, "Î_0.5", null, tinyStyle.copy(color = cs.onPrimary), boxSub)

        // Double-buffered overlap bracket along the bottom
        val brY = topY + boxH + 22.dp.toPx()
        drawLine(cs.primary.copy(alpha = 0.6f), Offset(xCpu, brY), Offset(xHtp + wHtp, brY), 1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
        drawLine(cs.primary.copy(alpha = 0.6f), Offset(xCpu, brY - 6.dp.toPx()), Offset(xCpu, brY), 1.4.dp.toPx())
        drawLine(cs.primary.copy(alpha = 0.6f), Offset(xHtp + wHtp, brY - 6.dp.toPx()), Offset(xHtp + wHtp, brY), 1.4.dp.toPx())
        val ovLay = tm.measure(
            if (isZh) "双缓冲异步流水线：第 N+1 帧 CPU/GPU 准备与第 N 帧 HTP 推理重叠（中位总耗时 28.4 ms）"
            else "Double-buffered async pipeline: Frame N+1 CPU/GPU prep overlaps Frame N HTP inference (28.4 ms median)",
            boxSub.copy(color = cs.primary),
        )
        drawText(ovLay, topLeft = Offset((xCpu + xHtp + wHtp) / 2f - ovLay.size.width / 2f, brY + 6.dp.toPx()))
    }
}

@Composable
internal fun AnvilUNetDiagram(locale: AppLocale) {
    val isZh = locale == AppLocale.ZH
    val cs = MaterialTheme.colorScheme
    val sans = MaterialTheme.typography.bodySmall.fontFamily
    val mono = LocalMonoFontFamily.current

    val titleStyle = TextStyle(fontFamily = sans, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
    val subStyle = TextStyle(fontFamily = mono, fontSize = 9.sp, color = cs.onSurfaceVariant)
    val scaleStyle = TextStyle(fontFamily = mono, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurfaceVariant)

    DiagramCanvasFrame(
        caption = if (isZh) {
            "图 2：UNet-v3b 非对称通道与加法跳连架构"
        } else {
            "Fig. 2: UNet-v3b asymmetric channel and additive-skip architecture"
        },
        minWidth = 780.dp,
        height = 266.dp,
    ) { tm ->
        val w = size.width
        val topRowY = 30.dp.toPx()
        val botRowY = 152.dp.toPx()

        // 6 horizontal columns: Input/Head, Level1(1x), Level2(1/2x), Level3(1/4x), Level4(1/8x), Bottleneck(1/16x)
        val colX = listOf(
            w * 0.04f,
            w * 0.20f,
            w * 0.36f,
            w * 0.52f,
            w * 0.68f,
            w * 0.84f,
        )
        val colW = w * 0.125f

        // Column 0 top: 6ch Input
        val inH = 58.dp.toPx()
        drawStackedBlock(
            topLeft = Offset(colX[0], topRowY),
            size = Size(colW * 0.88f, inH),
            layers = 2,
            fill = cs.tertiaryContainer.copy(alpha = 0.65f),
            backFill = cs.tertiaryContainer.copy(alpha = 0.35f),
            stroke = cs.tertiary,
            tm = tm,
            title = "6ch Input",
            subtitle = "Conv 3x3\n6 -> 16",
            titleStyle = titleStyle,
            subStyle = subStyle,
        )
        val hwLay = tm.measure("H x W", scaleStyle)
        drawText(hwLay, topLeft = Offset(colX[0] + colW * 0.44f - hwLay.size.width / 2f, 8.dp.toPx()))

        // Encoder & Decoder 4 levels with progressively shorter height & deeper stacked sheets
        data class StageSpec(val scale: String, val ch: String, val encBlocks: String, val layers: Int, val heightDp: Float)
        val stages = listOf(
            StageSpec("H x W", "ch=16", "x1", 2, 58f),
            StageSpec("H/2", "ch=32", "x1", 3, 52f),
            StageSpec("H/4", "ch=64/96", "x1/2", 4, 46f),
            StageSpec("H/8", "ch=64/96", "x2", 4, 42f),
        )

        val encTopCenterY = topRowY + 29.dp.toPx()
        val decBotCenterY = botRowY + 29.dp.toPx()
        val plusY = (encTopCenterY + decBotCenterY) / 2f

        // Arrow Input -> Enc 0
        drawArrow(Offset(colX[0] + colW * 0.88f + 4.dp.toPx(), encTopCenterY), Offset(colX[1] - 2.dp.toPx(), encTopCenterY), cs.onSurfaceVariant)

        stages.forEachIndexed { idx, st ->
            val x = colX[idx + 1]
            val bh = st.heightDp.dp.toPx()
            val ey = encTopCenterY - bh / 2f
            val dy = decBotCenterY - bh / 2f

            // Scale label above
            val sLay = tm.measure(st.scale, scaleStyle)
            drawText(sLay, topLeft = Offset(x + colW / 2f - sLay.size.width / 2f, 8.dp.toPx()))

            // Encoder stacked block
            drawStackedBlock(
                topLeft = Offset(x, ey),
                size = Size(colW, bh),
                layers = st.layers,
                fill = cs.primaryContainer.copy(alpha = 0.72f),
                backFill = cs.primaryContainer.copy(alpha = 0.32f),
                stroke = cs.primary,
                tm = tm,
                title = "ResBlock",
                subtitle = "${st.encBlocks}, ${st.ch}",
                titleStyle = titleStyle,
                subStyle = subStyle,
            )

            // Decoder stacked block
            drawStackedBlock(
                topLeft = Offset(x, dy),
                size = Size(colW, bh),
                layers = st.layers,
                fill = cs.surface,
                backFill = cs.surfaceContainerHighest.copy(alpha = 0.55f),
                stroke = cs.secondary,
                tm = tm,
                title = "ResBlock",
                subtitle = "x1, ${st.ch}",
                titleStyle = titleStyle,
                subStyle = subStyle,
            )

            // Vertical Additive Skip Connection with encircled +
            val cx = x + colW / 2f
            val rPlus = 9.dp.toPx()
            drawLine(cs.primary, Offset(cx, ey + bh), Offset(cx, plusY - rPlus), 1.4.dp.toPx())
            drawPlusNode(Offset(cx, plusY), rPlus, cs.surface, cs.primary)
            drawArrow(Offset(cx, plusY + rPlus), Offset(cx, dy - st.layers * 3.dp.toPx()), cs.primary, headSize = 5.5.dp.toPx())

            // Horizontal Conv ↓2 arrow to next encoder / bottleneck
            val nextX = colX[idx + 2]
            val arrowStartX = x + colW + (st.layers - 1) * 3.2.dp.toPx() + 2.dp.toPx()
            drawArrow(Offset(arrowStartX, encTopCenterY), Offset(nextX - 2.dp.toPx(), encTopCenterY), cs.onSurfaceVariant, headSize = 5.5.dp.toPx())
            val dLay = tm.measure("↓2", subStyle)
            drawText(dLay, topLeft = Offset((arrowStartX + nextX) / 2f - dLay.size.width / 2f, encTopCenterY - 15.dp.toPx()))

            // Horizontal ConvT ↑2 arrow from next decoder (except idx==3 which comes from Bottleneck)
            if (idx < 3) {
                val prevEndX = x + colW + (st.layers - 1) * 3.2.dp.toPx() + 2.dp.toPx()
                drawArrow(Offset(nextX - 2.dp.toPx(), decBotCenterY), Offset(prevEndX, decBotCenterY), cs.secondary, headSize = 5.5.dp.toPx())
                val uLay = tm.measure("↑2", subStyle.copy(color = cs.secondary))
                drawText(uLay, topLeft = Offset((prevEndX + nextX) / 2f - uLay.size.width / 2f, decBotCenterY + 6.dp.toPx()))
            }
        }

        // Bottleneck (Column 5, H/16)
        val bnX = colX[5]
        val bnW = colW * 1.08f
        val bnH = 44.dp.toPx()
        val bnY = encTopCenterY - bnH / 2f
        val bnScaleLay = tm.measure("H/16", scaleStyle)
        drawText(bnScaleLay, topLeft = Offset(bnX + bnW / 2f - bnScaleLay.size.width / 2f, 8.dp.toPx()))
        drawStackedBlock(
            topLeft = Offset(bnX, bnY),
            size = Size(bnW, bnH),
            layers = 5,
            fill = cs.primary.copy(alpha = 0.22f),
            backFill = cs.primaryContainer.copy(alpha = 0.45f),
            stroke = cs.primary,
            tm = tm,
            title = "Bottleneck",
            subtitle = "x4/8, 64/96",
            titleStyle = titleStyle.copy(color = cs.primary),
            subStyle = subStyle,
        )

        // Elbow arrow from Bottleneck down into Dec H/8 (ConvT ↑2)
        val bnBottom = Offset(bnX + bnW / 2f, bnY + bnH)
        val dec4Right = colX[4] + colW + 3 * 3.2.dp.toPx() + 2.dp.toPx()
        val elbow = Path().apply {
            moveTo(bnBottom.x, bnBottom.y)
            lineTo(bnBottom.x, decBotCenterY)
            lineTo(dec4Right, decBotCenterY)
        }
        drawPath(elbow, cs.secondary, style = Stroke(1.6.dp.toPx(), join = StrokeJoin.Round))
        drawArrow(Offset(dec4Right + 12.dp.toPx(), decBotCenterY), Offset(dec4Right, decBotCenterY), cs.secondary, headSize = 5.5.dp.toPx())
        val upBnLay = tm.measure("ConvT ↑2", subStyle.copy(color = cs.secondary))
        drawText(upBnLay, topLeft = Offset((dec4Right + bnBottom.x) / 2f - upBnLay.size.width / 2f, decBotCenterY + 6.dp.toPx()))

        // Column 0 bottom: Conv 1x1 (3ch, zero-init) + final residual Add -> Î_0.5
        val headH = 46.dp.toPx()
        val headY = decBotCenterY - headH / 2f
        drawArrow(Offset(colX[1] - 2.dp.toPx(), decBotCenterY), Offset(colX[0] + colW * 0.88f + 2.dp.toPx(), decBotCenterY), cs.secondary, headSize = 5.5.dp.toPx())
        drawRoundedBox(
            Offset(colX[0], headY),
            Size(colW * 0.88f, headH),
            cs.secondaryContainer.copy(alpha = 0.75f),
            cs.secondary,
        )
        drawCenteredLabels(
            Offset(colX[0] + colW * 0.44f, decBotCenterY),
            tm, "Conv 1x1", "3ch, zero-init", titleStyle, subStyle,
        )

        // Final residual + node below Conv 1x1
        val outPlusCenter = Offset(colX[0] + colW * 0.44f, headY + headH + 24.dp.toPx())
        val rOut = 9.dp.toPx()
        drawArrow(Offset(outPlusCenter.x, headY + headH), Offset(outPlusCenter.x, outPlusCenter.y - rOut), cs.secondary, headSize = 5.dp.toPx())
        drawPlusNode(outPlusCenter, rOut, cs.secondaryContainer, cs.secondary)

        // Outer dashed residual bypass from 6ch Input left edge down to final + node
        val bypassX = colX[0] - 18.dp.toPx()
        val bypass = Path().apply {
            moveTo(colX[0], encTopCenterY)
            lineTo(bypassX, encTopCenterY)
            lineTo(bypassX, outPlusCenter.y)
            lineTo(outPlusCenter.x - rOut, outPlusCenter.y)
        }
        drawPath(
            bypass,
            cs.onSurfaceVariant,
            style = Stroke(1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)), join = StrokeJoin.Round),
        )
        drawArrow(Offset(outPlusCenter.x - rOut - 8.dp.toPx(), outPlusCenter.y), Offset(outPlusCenter.x - rOut, outPlusCenter.y), cs.onSurfaceVariant, headSize = 5.dp.toPx())
        drawText(
            tm.measure("avg(Ĩ_0, Ĩ_1)", subStyle),
            topLeft = Offset(bypassX + 4.dp.toPx(), plusY - 6.dp.toPx()),
        )

        // Output arrow Î_0.5
        drawArrow(Offset(outPlusCenter.x + rOut, outPlusCenter.y), Offset(outPlusCenter.x + rOut + 26.dp.toPx(), outPlusCenter.y), cs.primary, headSize = 5.5.dp.toPx())
        drawText(
            tm.measure("Î_0.5", titleStyle.copy(color = cs.primary)),
            topLeft = Offset(outPlusCenter.x + rOut + 30.dp.toPx(), outPlusCenter.y - 7.dp.toPx()),
        )

        // Deploy note box at bottom right
        val noteW = w * 0.36f
        val noteH = 26.dp.toPx()
        val noteX = w - noteW - 10.dp.toPx()
        val noteY = size.height - noteH - 4.dp.toPx()
        drawRoundedBox(Offset(noteX, noteY), Size(noteW, noteH), cs.surfaceContainerHighest.copy(alpha = 0.45f), cs.outlineVariant, radius = 6.dp.toPx(), dashed = true)
        drawCenteredLabels(
            Offset(noteX + noteW / 2f, noteY + noteH / 2f),
            tm,
            if (isZh) "部署期优化：BN 折叠入卷积 + 加法跳连（92 -> 84 算子）" else "Deploy: BN fused into Conv + Add skips (92 -> 84 ops)",
            null, subStyle, subStyle,
        )
    }
}

@Composable
internal fun AnvilScalingChart(locale: AppLocale) {
    val isZh = locale == AppLocale.ZH
    val cs = MaterialTheme.colorScheme
    val sans = MaterialTheme.typography.bodySmall.fontFamily
    val mono = LocalMonoFontFamily.current

    val axisStyle = TextStyle(fontFamily = mono, fontSize = 9.5.sp, color = cs.onSurfaceVariant)
    val labelStyle = TextStyle(fontFamily = sans, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
    val ptStyle = TextStyle(fontFamily = mono, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)

    val minLog = ln(1000f)
    val maxLog = ln(25_000_000f)
    val minPsnr = 30.0f
    val maxPsnr = 35.2f

    val basicSeries = listOf(
        1800f to 30.67f,
        10600f to 31.08f,
        33000f to 31.38f,
        129000f to 31.83f,
        289000f to 32.49f,
    )
    val smoothedSeries = listOf(
        855_000f to 33.45f,
        2_660_000f to 33.66f,
    )

    DiagramCanvasFrame(
        caption = if (isZh) {
            "图 4：Vimeo90K 画质随模型参数量缩放曲线"
        } else {
            "Fig. 4: Vimeo90K PSNR scaling with model parameters"
        },
        minWidth = 560.dp,
        height = 252.dp,
    ) { tm ->
        val padL = 52.dp.toPx()
        val padR = 20.dp.toPx()
        val padT = 14.dp.toPx()
        val padB = 40.dp.toPx()
        val plotW = size.width - padL - padR
        val plotH = size.height - padT - padB

        fun xOf(params: Float): Float = padL + ((ln(params) - minLog) / (maxLog - minLog)) * plotW
        fun yOf(psnr: Float): Float = padT + (1f - (psnr - minPsnr) / (maxPsnr - minPsnr)) * plotH

        // Plot border box
        drawRect(
            color = cs.outlineVariant.copy(alpha = 0.7f),
            topLeft = Offset(padL, padT),
            size = Size(plotW, plotH),
            style = Stroke(1.dp.toPx()),
        )

        // Y-axis ticks & subtle grid (30..35 dB)
        (30..35).forEach { db ->
            val y = yOf(db.toFloat())
            drawLine(cs.outlineVariant.copy(alpha = 0.25f), Offset(padL, y), Offset(padL + plotW, y), 1.dp.toPx())
            drawLine(cs.onSurfaceVariant, Offset(padL - 4.dp.toPx(), y), Offset(padL, y), 1.dp.toPx())
            val lay = tm.measure("$db", axisStyle)
            drawText(lay, topLeft = Offset(padL - lay.size.width - 8.dp.toPx(), y - lay.size.height / 2f))
        }
        val yTitle = tm.measure("PSNR (dB)", labelStyle.copy(color = cs.onSurfaceVariant))
        drawText(yTitle, topLeft = Offset(4.dp.toPx(), padT - 2.dp.toPx()))

        // X-axis log ticks (1K, 10K, 100K, 1M, 10M)
        listOf(1_000f to "1K", 10_000f to "10K", 100_000f to "100K", 1_000_000f to "1M", 10_000_000f to "10M").forEach { (p, txt) ->
            val x = xOf(p)
            drawLine(cs.outlineVariant.copy(alpha = 0.22f), Offset(x, padT), Offset(x, padT + plotH), 1.dp.toPx())
            drawLine(cs.onSurfaceVariant, Offset(x, padT + plotH), Offset(x, padT + plotH + 4.dp.toPx()), 1.dp.toPx())
            val lay = tm.measure(txt, axisStyle)
            drawText(lay, topLeft = Offset(x - lay.size.width / 2f, padT + plotH + 7.dp.toPx()))
        }
        val xTitle = tm.measure(if (isZh) "参数量 (对数坐标)" else "Parameters (log scale)", labelStyle.copy(color = cs.onSurfaceVariant))
        drawText(xTitle, topLeft = Offset(padL + plotW / 2f - xTitle.size.width / 2f, size.height - xTitle.size.height))

        // Horizontal reference lines: RIFE (34.26) & NAFNet ceiling (34.58)
        val yRife = yOf(34.26f)
        drawLine(cs.tertiary, Offset(padL, yRife), Offset(padL + plotW, yRife), 1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
        val yNaf = yOf(34.58f)
        drawLine(cs.secondary, Offset(padL, yNaf), Offset(padL + plotW, yNaf), 1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))

        // Basic prealignment dashed line + circles
        val basicPath = Path().apply {
            basicSeries.forEachIndexed { idx, (p, db) ->
                val pt = Offset(xOf(p), yOf(db))
                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
        }
        drawPath(basicPath, cs.secondary, style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f))))
        basicSeries.forEach { (p, db) ->
            drawCircle(cs.secondary, 4.2.dp.toPx(), Offset(xOf(p), yOf(db)))
        }
        drawText(
            tm.measure("D-unet-l (32.49)", ptStyle.copy(color = cs.secondary)),
            topLeft = Offset(xOf(289_000f) + 8.dp.toPx(), yOf(32.49f) - 2.dp.toPx()),
        )

        // Smoothed prealignment solid line + square markers (ANVIL-S, ANVIL-M)
        val pS = Offset(xOf(smoothedSeries[0].first), yOf(smoothedSeries[0].second))
        val pM = Offset(xOf(smoothedSeries[1].first), yOf(smoothedSeries[1].second))
        drawLine(cs.primary, pS, pM, 3.dp.toPx(), StrokeCap.Round)
        listOf(pS, pM).forEach { pt ->
            val r = 5.dp.toPx()
            drawRect(cs.primary, Offset(pt.x - r, pt.y - r), Size(r * 2, r * 2))
        }
        val sLbl = tm.measure("ANVIL-S (33.45)", ptStyle.copy(color = cs.primary))
        drawText(sLbl, topLeft = Offset(pS.x - sLbl.size.width - 8.dp.toPx(), pS.y + 4.dp.toPx()))
        drawText(
            tm.measure("ANVIL-M (33.66)", ptStyle.copy(color = cs.primary)),
            topLeft = Offset(pM.x + 8.dp.toPx(), pM.y + 4.dp.toPx()),
        )

        // RIFE HDv3 diamond marker (3.04M, 34.26)
        val pRife = Offset(xOf(3_040_000f), yRife)
        val dR = 6.dp.toPx()
        val diamond = Path().apply {
            moveTo(pRife.x, pRife.y - dR)
            lineTo(pRife.x + dR, pRife.y)
            lineTo(pRife.x, pRife.y + dR)
            lineTo(pRife.x - dR, pRife.y)
            close()
        }
        drawPath(diamond, cs.tertiary)
        val rLbl = tm.measure("RIFE HDv3 (34.26)", ptStyle.copy(color = cs.tertiary))
        drawText(rLbl, topLeft = Offset(pRife.x - rLbl.size.width - 10.dp.toPx(), pRife.y + 4.dp.toPx()))

        // NAFNet ceiling triangle marker (17.1M, 34.58)
        val pNaf = Offset(xOf(17_100_000f), yNaf)
        val tR = 6.dp.toPx()
        val tri = Path().apply {
            moveTo(pNaf.x, pNaf.y - tR)
            lineTo(pNaf.x + tR, pNaf.y + tR * 0.8f)
            lineTo(pNaf.x - tR, pNaf.y + tR * 0.8f)
            close()
        }
        drawPath(tri, cs.secondary)
        val nLbl = tm.measure("NAFNet ceiling (34.58)", ptStyle.copy(color = cs.secondary))
        drawText(nLbl, topLeft = Offset(pNaf.x - nLbl.size.width - 8.dp.toPx(), pNaf.y - nLbl.size.height - 2.dp.toPx()))
    }
}
