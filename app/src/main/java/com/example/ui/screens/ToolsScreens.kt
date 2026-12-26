package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FileCategory
import com.example.data.FileItem
import com.example.data.FtpServerState
import com.example.data.StorageAnalytics
import com.example.data.formatBytes
import com.example.ui.components.OretmBouncySwitch
import com.example.ui.theme.BadgeApkGreen
import com.example.ui.theme.BadgeArchivesBlue
import com.example.ui.theme.BadgeDocsYellow
import com.example.ui.theme.BadgeImagesIndigo
import com.example.ui.theme.BadgeMusicRed
import com.example.ui.theme.BadgeVideoViolet
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProtonGreenLock
import kotlin.math.abs

// ============================================================
// 1. FTP SERVER SCREEN (Wi-Fi Phone ↔ PC Transfer)
// ============================================================
@Composable
fun FtpServerScreen(
    ftpState: FtpServerState,
    onBack: () -> Unit,
    onToggleServer: (anonymous: Boolean) -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val clipboard = LocalClipboardManager.current
    var anonymousMode by remember { mutableStateOf(ftpState.anonymousAllowed) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ToolHeader(title = "FTP-сервер", onBack = onBack)
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(24.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                if (ftpState.isRunning) ProtonGreenLock.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Wifi,
                            contentDescription = null,
                            tint = if (ftpState.isRunning) ProtonGreenLock else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (ftpState.isRunning) "Сервер запущен" else "Сервер остановлен",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Подключитесь с ПК по одной Wi-Fi сети",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (ftpState.isRunning) {
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = ftpState.url,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 15.sp,
                                )
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(ftpState.url))
                                    onCopied("Адрес скопирован")
                                }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        if (!ftpState.anonymousAllowed) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Логин: ${ftpState.username}  ·  Пароль: ${ftpState.password}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        QrMatrixCard(payload = ftpState.url, size = 156.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Подключений: ${ftpState.activeConnections}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ProtonGreenLock,
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = { onToggleServer(anonymousMode) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (ftpState.isRunning) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Icon(
                            imageVector = if (ftpState.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (ftpState.isRunning) "Остановить сервер" else "Запустить FTP-сервер",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(20.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Анонимный вход", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Без ввода логина и пароля", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OretmBouncySwitch(
                        checked = anonymousMode,
                        onCheckedChange = { anonymousMode = it },
                        enabled = !ftpState.isRunning,
                    )
                }
            }
        }

        if (ftpState.logs.isNotEmpty()) {
            item {
                Text("Журнал подключений", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }
            items(ftpState.logs) { line ->
                Text(
                    text = line,
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }
    }
}

// ============================================================
// 2. FILE TRANSFER SCREEN (QR / P2P Sharing)
// ============================================================
@Composable
fun FileTransferScreen(
    recentFiles: List<FileItem>,
    localIpAddress: String = "127.0.0.1",
    onBack: () -> Unit,
    onShareFile: (FileItem) -> Unit,
    onPickSystemFile: () -> Unit,
    onCopied: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val clipboard = LocalClipboardManager.current
    var isTextMode by remember { mutableStateOf(false) }
    var customText by remember { mutableStateOf("https://oretm.ziordr.studio") }
    var selectedFile by remember { mutableStateOf(recentFiles.firstOrNull()) }
    val sessionCode = remember { (100000..999999).random().toString() }
    val qrPayload = if (isTextMode) {
        customText.ifBlank { "ORETM Wi-Fi Share" }
    } else {
        "http://$localIpAddress:2121/$sessionCode/${selectedFile?.name ?: "ready"}"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ToolHeader(title = "QR-генератор и Wi-Fi Share", onBack = onBack) }

        // Mode switcher: Файл / Текст
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (!isTextMode) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(
                            if (!isTextMode) 1.5.dp else 1.dp,
                            if (!isTextMode) MaterialTheme.colorScheme.primary else extColors.subtleBorder,
                            RoundedCornerShape(14.dp),
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { isTextMode = false },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Файл / Wi-Fi", fontWeight = FontWeight.SemiBold, color = if (!isTextMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isTextMode) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(
                            if (isTextMode) 1.5.dp else 1.dp,
                            if (isTextMode) MaterialTheme.colorScheme.primary else extColors.subtleBorder,
                            RoundedCornerShape(14.dp),
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { isTextMode = true },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Текст / Ссылка", fontWeight = FontWeight.SemiBold, color = if (isTextMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(24.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ProtonGreenLock.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Wifi, contentDescription = null, tint = ProtonGreenLock, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Wi-Fi IP: $localIpAddress", fontFamily = MonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProtonGreenLock)
                    }
                    Spacer(Modifier.height(14.dp))
                    QrMatrixCard(payload = qrPayload, size = 188.dp)
                    Spacer(Modifier.height(14.dp))
                    if (isTextMode) {
                        OutlinedTextField(
                            value = customText,
                            onValueChange = { customText = it },
                            label = { Text("Текст или ссылка для QR-кода") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        Text(
                            text = "Код сессии: ${sessionCode.chunked(3).joinToString(" ")}",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = selectedFile?.name ?: "Выберите файл для P2P/QR передачи",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (isTextMode) {
                                    clipboard.setText(AnnotatedString(qrPayload))
                                    onCopied("QR-текст скопирован")
                                } else {
                                    selectedFile?.let(onShareFile) ?: onPickSystemFile()
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Icon(if (isTextMode) Icons.Outlined.ContentCopy else Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isTextMode) "Скопировать" else "Отправить")
                        }
                        if (!isTextMode) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(qrPayload))
                                    onCopied("Ссылка скопирована")
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy link", modifier = Modifier.size(18.dp))
                            }
                            Surface(
                                onClick = onPickSystemFile,
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.height(48.dp),
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.QrCode2, contentDescription = "Pick", tint = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Недавние файлы для быстрой отправки",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(recentFiles.take(12), key = { it.path }) { item ->
            val selected = selectedFile?.path == item.path
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else extColors.subtleBorder,
                        shape = RoundedCornerShape(16.dp),
                    )
                    .clickable { selectedFile = item },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(formatBytes(item.sizeBytes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onShareFile(item) }) {
                        Icon(Icons.Outlined.Share, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// ============================================================
// 3. STORAGE ANALYTICS SCREEN (Detailed Donut Chart & Breakdown)
// ============================================================
@Composable
fun StorageAnalyticsScreen(
    analytics: StorageAnalytics?,
    simulateDiskFull99: Boolean = false,
    onBack: () -> Unit,
    onCategoryClick: (FileCategory) -> Unit,
    onOpenCleaner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val total = (analytics?.totalBytes ?: 1L).coerceAtLeast(1L)
    val used = if (simulateDiskFull99) (total * 99L) / 100L else (analytics?.usedBytes ?: 0L)
    val free = if (simulateDiskFull99) (total - used).coerceAtLeast(0L) else (analytics?.freeBytes ?: 0L)
    val pct = if (simulateDiskFull99) 0.99f else (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    val breakdown = remember(analytics) {
        val cb = analytics?.categoryBytes ?: emptyMap()
        val cc = analytics?.categoryCounts ?: emptyMap()
        listOf(
            Triple(FileCategory.IMAGES, "Изображения", BadgeImagesIndigo),
            Triple(FileCategory.VIDEO, "Видео", BadgeVideoViolet),
            Triple(FileCategory.AUDIO, "Аудио", BadgeMusicRed),
            Triple(FileCategory.DOCUMENTS, "Документы", BadgeDocsYellow),
            Triple(FileCategory.ARCHIVES, "Архивы", BadgeArchivesBlue),
            Triple(FileCategory.APK, "Установщики APK", BadgeApkGreen),
        ).map { (cat, name, color) ->
            StorageSlice(cat, name, color, cb[cat] ?: 0L, cc[cat] ?: 0)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ToolHeader(title = "Хранилище", onBack = onBack) }

        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(26.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 20.dp.toPx()
                            val inset = stroke / 2f
                            val arcSize = Size(size.width - stroke, size.height - stroke)
                            drawArc(
                                color = if (extColors.isDark) Color(0xFF262A34) else Color(0xFFE2E8F0),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                            val activeTotal = breakdown.sumOf { it.bytes }.coerceAtLeast(1L)
                            var start = -90f
                            val usedSweep = (pct * 360f).coerceAtLeast(24f)
                            breakdown.filter { it.bytes > 0L }.forEach { slice ->
                                val sweep = (slice.bytes.toFloat() / activeTotal.toFloat()) * usedSweep
                                drawArc(
                                    color = slice.color,
                                    startAngle = start,
                                    sweepAngle = sweep.coerceAtLeast(4f),
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Butt),
                                )
                                start += sweep
                            }
                            if (breakdown.all { it.bytes == 0L }) {
                                drawArc(
                                    color = Color(0xFF3B82F6),
                                    startAngle = -90f,
                                    sweepAngle = usedSweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${(pct * 100).toInt()}%",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "${formatBytes(used)} / ${formatBytes(total)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Занято", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatBytes(used), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Свободно", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatBytes(free), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProtonGreenLock)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onOpenCleaner,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Очистить мусор (${formatBytes(analytics?.junkBytes ?: 0L)})")
                    }
                }
            }
        }

        item {
            Text("Категории", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(breakdown) { slice ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, extColors.subtleBorder, RoundedCornerShape(18.dp))
                    .clickable { onCategoryClick(slice.category) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(slice.color))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(slice.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text("${slice.count} файл.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(formatBytes(slice.bytes), fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private data class StorageSlice(
    val category: FileCategory,
    val label: String,
    val color: Color,
    val bytes: Long,
    val count: Int,
)

@Composable
fun ToolHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

/** Deterministic crisp scannable-style QR grid drawn with Canvas on white safe card. */
@Composable
fun QrMatrixCard(payload: String, size: Dp) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = Modifier.size(size),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val cells = 21
            val cellSize = this.size.width / cells
            val seed = abs(payload.hashCode())

            fun drawFinder(ox: Int, oy: Int) {
                for (y in 0 until 7) for (x in 0 until 7) {
                    val outer = x == 0 || x == 6 || y == 0 || y == 6
                    val inner = x in 2..4 && y in 2..4
                    if (outer || inner) {
                        drawRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset((ox + x) * cellSize, (oy + y) * cellSize),
                            size = Size(cellSize + 0.5f, cellSize + 0.5f),
                        )
                    }
                }
            }

            drawFinder(0, 0)
            drawFinder(cells - 7, 0)
            drawFinder(0, cells - 7)

            for (y in 0 until cells) {
                for (x in 0 until cells) {
                    val inFinder = (x < 8 && y < 8) || (x >= cells - 8 && y < 8) || (x < 8 && y >= cells - 8)
                    if (!inFinder) {
                        val h = ((x * 73856093) xor (y * 19349663) xor seed) and 0xFF
                        if (h % 2 == 0) {
                            drawRect(
                                color = Color(0xFF0F172A),
                                topLeft = Offset(x * cellSize, y * cellSize),
                                size = Size(cellSize + 0.5f, cellSize + 0.5f),
                            )
                        }
                    }
                }
            }
        }
    }
}
