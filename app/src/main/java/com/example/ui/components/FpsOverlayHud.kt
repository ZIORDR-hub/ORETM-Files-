package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

/** Real-time frame-rate overlay HUD driven directly by Compose Choreographer withFrameNanos. */
@Composable
fun FpsOverlayHud(modifier: Modifier = Modifier) {
    var fps by remember { mutableIntStateOf(60) }

    LaunchedEffect(Unit) {
        var frames = 0
        var lastTime = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            frames++
            val elapsedNs = now - lastTime
            if (elapsedNs >= 500_000_000L) {
                fps = ((frames * 1_000_000_000L) / elapsedNs).toInt().coerceIn(1, 144)
                frames = 0
                lastTime = now
            }
        }
    }

    val dotColor = when {
        fps >= 55 -> Color(0xFF10B981)
        fps >= 35 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xDC0A0D12))
            .border(1.dp, dotColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$fps FPS",
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

/** Real-time CPU load & RAM MB sparkline overlay HUD. */
@Composable
fun CpuRamGraphHud(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val am = remember { context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager }
    var ramUsedMb by remember { mutableIntStateOf(0) }
    var ramTotalMb by remember { mutableIntStateOf(1) }
    var cpuLoadPct by remember { mutableFloatStateOf(0f) }
    val ramSamples = remember { mutableStateListOf<Float>() }
    val cpuSamples = remember { mutableStateListOf<Float>() }

    LaunchedEffect(Unit) {
        var prevCpuMs = android.os.Process.getElapsedCpuTime()
        var prevWallMs = System.currentTimeMillis()
        while (true) {
            val info = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(info)
            val usedMb = ((info.totalMem - info.availMem) / (1024L * 1024L)).toInt().coerceAtLeast(0)
            val totalMb = (info.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1)
            ramUsedMb = usedMb
            ramTotalMb = totalMb
            val ramFrac = (usedMb.toFloat() / totalMb.toFloat()).coerceIn(0f, 1f)

            val nowCpuMs = android.os.Process.getElapsedCpuTime()
            val nowWallMs = System.currentTimeMillis()
            val wallDelta = (nowWallMs - prevWallMs).coerceAtLeast(1L)
            val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
            val cpuFrac = ((nowCpuMs - prevCpuMs).toFloat() / (wallDelta * cores)).coerceIn(0.02f, 1f)
            prevCpuMs = nowCpuMs
            prevWallMs = nowWallMs
            cpuLoadPct = cpuFrac * 100f

            ramSamples.add(ramFrac)
            if (ramSamples.size > 24) ramSamples.removeAt(0)
            cpuSamples.add(cpuFrac)
            if (cpuSamples.size > 24) cpuSamples.removeAt(0)

            delay(750L)
        }
    }

    Column(
        modifier = modifier
            .width(156.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xDC0A0D12))
            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "CPU ${cpuLoadPct.toInt()}%",
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF38BDF8),
            )
            Text(
                text = "RAM ${ramUsedMb}MB",
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFA78BFA),
            )
        }
        Canvas(modifier = Modifier.width(136.dp).height(26.dp)) {
            if (ramSamples.size > 1) {
                val ramPath = Path()
                ramSamples.forEachIndexed { idx, v ->
                    val x = (idx.toFloat() / (ramSamples.size - 1).coerceAtLeast(1)) * size.width
                    val y = size.height - (v * size.height)
                    if (idx == 0) ramPath.moveTo(x, y) else ramPath.lineTo(x, y)
                }
                drawPath(ramPath, color = Color(0xFFA78BFA), style = Stroke(width = 2.5f))
            }
            if (cpuSamples.size > 1) {
                val cpuPath = Path()
                cpuSamples.forEachIndexed { idx, v ->
                    val x = (idx.toFloat() / (cpuSamples.size - 1).coerceAtLeast(1)) * size.width
                    val y = size.height - (v * size.height)
                    if (idx == 0) cpuPath.moveTo(x, y) else cpuPath.lineTo(x, y)
                }
                drawPath(cpuPath, color = Color(0xFF38BDF8), style = Stroke(width = 2.5f))
            }
        }
        Text(
            text = "Total ${ramTotalMb}MB · ${Runtime.getRuntime().availableProcessors()}c",
            fontFamily = MonoFontFamily,
            fontSize = 9.sp,
            color = Color(0xFF94A3B8),
        )
    }
}

/** Transparent wireframe Layout Bounds inspector overlay for UI alignment debugging. */
@Composable
fun LayoutBoundsOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val gridStep = 48.dp.toPx()
        val cyan = Color(0x5500E5FF)
        val magenta = Color(0x44FF00E5)

        var x = 0f
        while (x <= size.width) {
            drawLine(cyan, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += gridStep
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(cyan, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += gridStep
        }
        // Safe screen edges & center crosshairs
        drawLine(magenta, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 1.5f)
        drawLine(magenta, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.5f)
        drawRect(magenta, topLeft = Offset(16.dp.toPx(), 16.dp.toPx()), size = androidx.compose.ui.geometry.Size(size.width - 32.dp.toPx(), size.height - 32.dp.toPx()), style = Stroke(width = 1.5f))
    }
}
