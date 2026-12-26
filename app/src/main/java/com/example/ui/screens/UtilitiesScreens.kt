package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoDelete
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DuplicateGroup
import com.example.data.FileItem
import com.example.data.formatBytes
import com.example.ui.theme.DangerColor
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProtonGreenLock

// ============================================================
// 1. DUPLICATE FINDER (SHA-256 + Size Matching)
// ============================================================
@Composable
fun DuplicateFinderScreen(
    groups: List<DuplicateGroup>,
    isScanning: Boolean,
    onBack: () -> Unit,
    onRescan: () -> Unit,
    onDeleteAllCopies: () -> Unit,
    onDeleteSingleFile: (FileItem) -> Unit,
    onOpenFile: (FileItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val totalWasted = groups.sumOf { it.wastedBytes }
    val totalCopies = groups.sumOf { (it.files.size - 1).coerceAtLeast(0) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ToolHeader(title = "Поиск дубликатов", onBack = onBack) }

        // Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, extColors.subtleBorder.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (groups.isEmpty() && !isScanning) ProtonGreenLock.copy(alpha = 0.16f)
                                    else Color(0xFF3B82F6).copy(alpha = 0.16f)
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            } else {
                                Icon(
                                    imageVector = if (groups.isEmpty()) Icons.Rounded.CheckCircle else Icons.Outlined.FileCopy,
                                    contentDescription = null,
                                    tint = if (groups.isEmpty()) ProtonGreenLock else Color(0xFF3B82F6),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    isScanning -> "Проверка по SHA-256..."
                                    groups.isEmpty() -> "Дубликатов не найдено"
                                    else -> "Найдено групп: ${groups.size} ($totalCopies копий)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (totalWasted > 0L) "Можно освободить: ${formatBytes(totalWasted)}"
                                else "Одинаковые фото, видео и .apk по размеру и хэшу",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (totalWasted > 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (groups.isNotEmpty() && !isScanning) {
                            Button(
                                onClick = onDeleteAllCopies,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DangerColor, contentColor = Color.White),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("dup_delete_all_btn"),
                            ) {
                                Icon(Icons.Outlined.AutoDelete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Удалить копии", maxLines = 1, softWrap = false)
                            }
                        }
                        OutlinedButton(
                            onClick = onRescan,
                            enabled = !isScanning,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.then(if (groups.isEmpty()) Modifier.fillMaxWidth() else Modifier).height(48.dp),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Scan", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (groups.isEmpty()) "Сканировать память" else "Ещё раз", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        items(groups, key = { "${it.hashShort}_${it.sizeBytes}" }) { group ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, extColors.subtleBorder.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "SHA-256: ${group.hashShort}",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${formatBytes(group.sizeBytes)} × ${group.files.size}",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    group.files.forEachIndexed { idx, file ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = extColors.subtleBorder.copy(alpha = 0.3f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFile(file) }
                                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (idx == 0) {
                                        Text(
                                            text = "Оригинал",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ProtonGreenLock,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(ProtonGreenLock.copy(alpha = 0.14f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    } else {
                                        Text(
                                            text = "Копия",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DangerColor,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(DangerColor.copy(alpha = 0.14f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = file.path.substringBeforeLast('/'),
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (idx > 0) {
                                IconButton(onClick = { onDeleteSingleFile(file) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete copy", tint = DangerColor)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// 2. LARGE FILES ANALYZER (> 50 MB + adjustable threshold)
// ============================================================
@Composable
fun LargeFilesScreen(
    files: List<FileItem>,
    thresholdMb: Int,
    isScanning: Boolean,
    onBack: () -> Unit,
    onSelectThreshold: (Int) -> Unit,
    onOpenFile: (FileItem) -> Unit,
    onDeleteFile: (FileItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val totalBytes = files.sumOf { it.sizeBytes }
    val maxBytes = (files.maxOfOrNull { it.sizeBytes } ?: 1L).coerceAtLeast(1L)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ToolHeader(title = "Большие файлы", onBack = onBack) }

        // Threshold Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(0 to "Все топ", 1 to "> 1 МБ", 10 to "> 10 МБ", 50 to "> 50 МБ", 100 to "> 100 МБ").forEach { (mb, label) ->
                    val selected = thresholdMb == mb
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .height(48.dp)
                            .border(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else extColors.subtleBorder,
                                RoundedCornerShape(14.dp),
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectThreshold(mb) }
                            .testTag("large_threshold_$mb"),
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }

        // Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, extColors.subtleBorder.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                        } else {
                            Icon(Icons.Outlined.Storage, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isScanning) "Анализ памяти..." else "${files.size} файл. · ${formatBytes(totalBytes)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (thresholdMb == 0) "Самые тяжёлые файлы на устройстве" else "Файлы размером больше $thresholdMb МБ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (!isScanning && files.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ProtonGreenLock, modifier = Modifier.size(42.dp))
                        Text("Отлично! Таких тяжёлых файлов нет.", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        if (thresholdMb > 0) {
                            OutlinedButton(onClick = { onSelectThreshold(0) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.height(48.dp)) {
                                Text("Показать топ файлов")
                            }
                        }
                    }
                }
            }
        }

        items(files, key = { it.path }) { item ->
            val fraction = (item.sizeBytes.toFloat() / maxBytes.toFloat()).coerceIn(0.06f, 1f)
            val barColor = when {
                fraction >= 0.7f -> DangerColor
                fraction >= 0.35f -> Color(0xFFF59E0B)
                else -> MaterialTheme.colorScheme.primary
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, extColors.subtleBorder.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .clickable { onOpenFile(item) },
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = formatBytes(item.sizeBytes) + " · " + item.extension.uppercase().ifEmpty { "FILE" },
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                color = barColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        IconButton(onClick = { onDeleteFile(item) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = DangerColor)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 10.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(barColor),
                        )
                    }
                }
            }
        }
    }
}
