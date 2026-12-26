package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Hexagon
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CleanCategoryId
import com.example.data.formatBytes
import com.example.ui.OretmUiState
import com.example.ui.components.HyperOsDecelEasing
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class CleanerStepState { PENDING, SCANNING, DONE }

private data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val radius: Float,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleanerScreen(
    visible: Boolean,
    state: OretmUiState,
    ramUsedBytes: Long = 0L,
    ramTotalBytes: Long = 0L,
    onClose: () -> Unit,
    onRescan: () -> Unit,
    onToggleCategory: (CleanCategoryId) -> Unit,
    onCleanSelected: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(300, easing = HyperOsDecelEasing)) { it / 8 } + fadeIn(tween(240)),
        exit = slideOutVertically(tween(240, easing = HyperOsDecelEasing)) { it / 8 } + fadeOut(tween(180)),
    ) {
        BackHandler(enabled = visible) { onClose() }
        val isRu = state.languageCode == "ru"
        val haptic = LocalHapticFeedback.current

        var scanStepIndex by remember(visible) { mutableIntStateOf(0) }
        var scanStopped by remember(visible) { mutableStateOf(false) }
        var justCleaned by remember(visible) { mutableStateOf(false) }
        var showCleanerSettings by remember { mutableStateOf(false) }
        var autoDeleteApks by remember { mutableStateOf(false) }
        var confettiProgress by remember { mutableStateOf(Animatable(0f)) }

        val scan = state.deepCleanScan
        val cacheItem = scan?.categories?.firstOrNull { it.id == CleanCategoryId.APP_CACHE }
        val tempItem = scan?.categories?.firstOrNull { it.id == CleanCategoryId.TEMP_FILES }
        val apkItem = scan?.categories?.firstOrNull { it.id == CleanCategoryId.APK_FILES }
        val emptyItem = scan?.categories?.firstOrNull { it.id == CleanCategoryId.EMPTY_FOLDERS }

        val realSelectedBytes = scan?.categories?.filter { it.selected }?.sumOf { it.bytes } ?: 0L
        val realTotalJunkBytes = (cacheItem?.bytes ?: 0L) + (tempItem?.bytes ?: 0L) + (apkItem?.bytes ?: 0L)
        val hasLeftoversCount = emptyItem?.count ?: 0

        // Progressive 5-step Xiaomi Security scan sequence
        val isActivelyScanning = !scanStopped && !justCleaned && scanStepIndex < 5

        LaunchedEffect(visible, state.isScanningClean, scanStopped) {
            if (!visible || scanStopped || justCleaned) return@LaunchedEffect
            if (state.isScanningClean) {
                scanStepIndex = 0
                return@LaunchedEffect
            }
            for (i in 0..4) {
                if (scanStopped) break
                scanStepIndex = i
                delay(420L)
            }
            if (!scanStopped) scanStepIndex = 5
        }

        // Animated counter dropping smoothly to 0 after cleanup
        val targetDisplayBytes = when {
            justCleaned -> 0L
            isActivelyScanning -> (realTotalJunkBytes * ((scanStepIndex + 1).coerceAtMost(5) / 5f)).toLong()
            else -> realSelectedBytes
        }
        var animatedBytes by remember { mutableLongStateOf(0L) }
        LaunchedEffect(targetDisplayBytes, justCleaned) {
            if (justCleaned) {
                val start = animatedBytes
                val steps = 20
                for (s in 1..steps) {
                    val p = s.toFloat() / steps
                    animatedBytes = (start * (1f - FastOutSlowInEasing.transform(p))).toLong()
                    delay(18L)
                }
                animatedBytes = 0L
            } else {
                animatedBytes = targetDisplayBytes
            }
        }

        // Smooth orange-red -> emerald green transition matching Xiaomi Security
        val targetRingColor = if (justCleaned || (!isActivelyScanning && realSelectedBytes == 0L && hasLeftoversCount == 0)) {
            Color(0xFF10B981) // Emerald green
        } else {
            Color(0xFFE84A24) // Xiaomi fiery orange-red
        }
        val ringColor by animateColorAsState(
            targetValue = targetRingColor,
            animationSpec = tween(650, easing = FastOutSlowInEasing),
            label = "cleaner_ring_color",
        )

        val scanMessages = if (isRu) {
            listOf(
                "Проверка файлов данных и кэша...",
                "Поиск .tmp, .log и пустых папок...",
                "Проверка пакетов .apk...",
                "Анализ остатков данных...",
                "Проверка оперативной памяти...",
                if (justCleaned) "Память оптимизирована!" else "Готово к очистке",
            )
        } else {
            listOf(
                "Scanning data files & cache...",
                "Finding .tmp, .log & empty folders...",
                "Inspecting .apk packages...",
                "Checking leftover data...",
                "Analyzing RAM memory...",
                if (justCleaned) "Storage optimized!" else "Ready to clean",
            )
        }
        val currentStatusText = when {
            justCleaned -> if (isRu) "Очистка завершена · 0 МБ" else "Clean complete · 0 MB"
            scanStopped -> if (isRu) "Сканирование остановлено" else "Scan stopped"
            else -> scanMessages[scanStepIndex.coerceIn(0, scanMessages.lastIndex)]
        }

        val confettiParticles = remember {
            val colors = listOf(Color(0xFF10B981), Color(0xFF34D399), Color(0xFF2B7BFF), Color(0xFFFFD659), Color(0xFF9C6BFF))
            List(36) {
                val angle = Random.nextFloat() * Math.PI.toFloat() * 2f
                val speed = 0.25f + Random.nextFloat() * 0.65f
                ConfettiParticle(
                    x = 0.5f,
                    y = 0.35f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 0.35f,
                    color = colors[it % colors.size],
                    radius = 4f + Random.nextFloat() * 5f,
                )
            }
        }

        // Authentic Xiaomi Security dark charcoal-black background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0A0C))
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar: < back arrow, settings hexagon right
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("cleaner_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    IconButton(onClick = { showCleanerSettings = true }, modifier = Modifier.testTag("cleaner_settings_btn")) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Hexagon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            Icon(Icons.Outlined.Settings, contentDescription = "Cleaner settings", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                ) {
                    // Large headline "Очистка"
                    Text(
                        text = if (isRu) "Очистка" else "Cleaner",
                        fontFamily = DisplayFontFamily,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
                    )

                    // Iconic glowing Xiaomi Security concentric ring
                    XiaomiGlowingRing(
                        bytes = animatedBytes,
                        statusText = currentStatusText,
                        ringColor = ringColor,
                        isSpinning = isActivelyScanning || state.isCleaning,
                    )

                    Spacer(Modifier.height(22.dp))

                    // 5-Step Sequential Scan List matching reference
                    val ramText = if (ramTotalBytes > 0L) {
                        "${formatBytes(ramUsedBytes)} / ${formatBytes(ramTotalBytes)}"
                    } else "—"

                    fun stepState(idx: Int): CleanerStepState = when {
                        justCleaned -> CleanerStepState.DONE
                        scanStopped -> if (idx <= scanStepIndex) CleanerStepState.DONE else CleanerStepState.PENDING
                        idx < scanStepIndex -> CleanerStepState.DONE
                        idx == scanStepIndex && isActivelyScanning -> CleanerStepState.SCANNING
                        else -> CleanerStepState.PENDING
                    }

                    CleanerScanRow(
                        label = if (isRu) "Файлы данных" else "Data files",
                        sizeText = if (cacheItem != null && cacheItem.bytes > 0L) formatBytes(cacheItem.bytes) else null,
                        state = stepState(0),
                        accent = ringColor,
                        isSelected = cacheItem?.selected == true,
                        onClick = { onToggleCategory(CleanCategoryId.APP_CACHE) },
                    )
                    CleanerScanRow(
                        label = if (isRu) "Бесполезные файлы" else "Junk files",
                        sizeText = if (tempItem != null && tempItem.bytes > 0L) formatBytes(tempItem.bytes) else null,
                        state = stepState(1),
                        accent = ringColor,
                        isSelected = tempItem?.selected == true,
                        onClick = { onToggleCategory(CleanCategoryId.TEMP_FILES) },
                    )
                    CleanerScanRow(
                        label = if (isRu) "Пакеты" else "Packages (.apk)",
                        sizeText = if (apkItem != null && apkItem.bytes > 0L) formatBytes(apkItem.bytes) else null,
                        state = stepState(2),
                        accent = ringColor,
                        isSelected = apkItem?.selected == true,
                        onClick = { onToggleCategory(CleanCategoryId.APK_FILES) },
                    )
                    CleanerScanRow(
                        label = if (isRu) "Остатки данных" else "Leftover data",
                        sizeText = if (hasLeftoversCount > 0) (if (isRu) "$hasLeftoversCount папок" else "$hasLeftoversCount folders") else null,
                        state = stepState(3),
                        accent = ringColor,
                        isSelected = emptyItem?.selected == true,
                        onClick = { onToggleCategory(CleanCategoryId.EMPTY_FOLDERS) },
                    )
                    CleanerScanRow(
                        label = if (isRu) "Память" else "Memory",
                        sizeText = ramText,
                        state = stepState(4),
                        accent = ringColor,
                        isSelected = true,
                        onClick = {},
                    )
                }

                // Bottom Pill Button ("Остановить" / "Очистить X" / "Готово")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                ) {
                    val buttonBg = when {
                        isActivelyScanning -> Color(0xFF232428)
                        justCleaned -> Color(0xFF10B981)
                        else -> ringColor
                    }
                    val buttonText = when {
                        isActivelyScanning -> if (isRu) "Остановить" else "Stop"
                        state.isCleaning -> if (isRu) "Очистка..." else "Cleaning..."
                        justCleaned -> if (isRu) "Готово" else "Done"
                        realSelectedBytes > 0L -> if (isRu) "Очистить ${formatBytes(realSelectedBytes)}" else "Clean ${formatBytes(realSelectedBytes)}"
                        hasLeftoversCount > 0 -> if (isRu) "Удалить ($hasLeftoversCount)" else "Clean ($hasLeftoversCount)"
                        else -> if (isRu) "Сканировать заново" else "Scan again"
                    }

                    Button(
                        onClick = {
                            when {
                                isActivelyScanning -> scanStopped = true
                                justCleaned -> onClose()
                                realSelectedBytes > 0L || hasLeftoversCount > 0 -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onCleanSelected()
                                    justCleaned = true
                                }
                                else -> {
                                    justCleaned = false
                                    scanStopped = false
                                    scanStepIndex = 0
                                    onRescan()
                                }
                            }
                        },
                        enabled = !state.isCleaning,
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonBg,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("cleaner_run_btn"),
                    ) {
                        Text(
                            text = buttonText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Celebratory Confetti Overlay upon cleanup completion
            LaunchedEffect(justCleaned) {
                if (justCleaned) {
                    confettiProgress.snapTo(0f)
                    confettiProgress.animateTo(1f, animationSpec = tween(1400, easing = LinearEasing))
                }
            }
            if (justCleaned && confettiProgress.value < 0.99f) {
                val t = confettiProgress.value
                Canvas(modifier = Modifier.fillMaxSize()) {
                    confettiParticles.forEach { p ->
                        val cx = size.width * (p.x + p.vx * t)
                        val cy = size.height * (p.y + p.vy * t + 0.75f * t * t)
                        drawCircle(
                            color = p.color.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                            radius = p.radius.dp.toPx() * (1f - t * 0.35f),
                            center = Offset(cx, cy),
                        )
                    }
                }
            }
        }

        // Cleaner Settings Bottom Sheet (also displays R.drawable.onb_cleaner artwork)
        if (showCleanerSettings) {
            ModalBottomSheet(
                onDismissRequest = { showCleanerSettings = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(126.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.onb_cleaner),
                            contentDescription = "ORETM Cleaner",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                        )
                    }
                    Text(
                        text = if (isRu) "Настройки очистки" else "Cleaner Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { autoDeleteApks = !autoDeleteApks }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isRu) "Выделять старые .APK" else "Auto-select .APK files", style = MaterialTheme.typography.titleSmall)
                            Text(if (isRu) "Автоматически предлагать удаление установщиков" else "Suggest removing installer APKs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = autoDeleteApks,
                            onCheckedChange = {
                                autoDeleteApks = it
                                onToggleCategory(CleanCategoryId.APK_FILES)
                            },
                        )
                    }
                    Button(
                        onClick = { showCleanerSettings = false; onClose(); onOpenSettings() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(if (isRu) "Все настройки ORETM" else "All ORETM Settings")
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun XiaomiGlowingRing(
    bytes: Long,
    statusText: String,
    ringColor: Color,
    isSpinning: Boolean,
) {
    val infinite = rememberInfiniteTransition(label = "xiaomi_ring")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_spin",
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ring_pulse",
    )

    val formatted = formatBytes(bytes)
    val numberPart = formatted.substringBefore(" ")
    val unitPart = formatted.substringAfter(" ", "B")

    Box(
        modifier = Modifier.fillMaxWidth().height(258.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(258.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f - 10.dp.toPx())
            val outerR = size.minDimension / 2f - 16.dp.toPx()

            // Soft reflection glow underneath the orb
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(ringColor.copy(alpha = 0.35f * glowPulse), Color.Transparent),
                    center = Offset(center.x, center.y + outerR + 12.dp.toPx()),
                    radius = outerR * 0.9f,
                ),
                topLeft = Offset(center.x - outerR * 0.8f, center.y + outerR - 8.dp.toPx()),
                size = Size(outerR * 1.6f, 44.dp.toPx()),
            )

            // Outer ambient halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ringColor.copy(alpha = 0.24f * glowPulse), Color.Transparent),
                    center = center,
                    radius = outerR + 16.dp.toPx(),
                ),
                radius = outerR + 16.dp.toPx(),
                center = center,
            )

            // Dark inner glossy disc
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1F1C1B), Color(0xFF0E0D0D)),
                    center = Offset(center.x, center.y - outerR * 0.2f),
                    radius = outerR,
                ),
                radius = outerR,
                center = center,
            )

            // Layered concentric neon textured ring
            drawCircle(
                color = ringColor.copy(alpha = 0.42f),
                radius = outerR,
                center = center,
                style = Stroke(width = 14.dp.toPx()),
            )
            drawCircle(
                color = ringColor.copy(alpha = 0.78f),
                radius = outerR,
                center = center,
                style = Stroke(width = 6.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = outerR - 3.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )

            if (isSpinning) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(Color.Transparent, ringColor, Color.White.copy(alpha = 0.9f), ringColor),
                    ),
                    startAngle = spin,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(center.x - outerR, center.y - outerR),
                    size = Size(outerR * 2f, outerR * 2f),
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 18.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = numberPart,
                    fontFamily = DisplayFontFamily,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White,
                    letterSpacing = (-1).sp,
                )
                Text(
                    text = unitPart,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.padding(top = 12.dp, start = 4.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CleanerScanRow(
    label: String,
    sizeText: String?,
    state: CleanerStepState,
    accent: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "row_spin")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Restart),
        label = "spinner_angle",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.45f),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (sizeText != null && state == CleanerStepState.DONE) {
            Text(
                text = sizeText,
                fontFamily = MonoFontFamily,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(end = 12.dp),
            )
        }
        Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            when (state) {
                CleanerStepState.PENDING -> {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.16f),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
                CleanerStepState.SCANNING -> {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        drawCircle(color = Color.White.copy(alpha = 0.12f), style = Stroke(width = 2.dp.toPx()))
                        drawArc(
                            color = accent,
                            startAngle = angle,
                            sweepAngle = 100f,
                            useCenter = false,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
                CleanerStepState.DONE -> {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Done",
                        tint = if (isSelected) accent else Color.White.copy(alpha = 0.35f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}
