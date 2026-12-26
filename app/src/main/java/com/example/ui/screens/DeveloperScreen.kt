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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompressionBenchmarkResult
import com.example.data.CryptoBenchmarkResult
import com.example.data.DeveloperSettings
import com.example.data.DiskBenchmarkResult
import com.example.data.FileChecksumReport
import com.example.data.FileItem
import com.example.data.LogSeverity
import com.example.data.formatBytes
import com.example.ui.components.OretmBouncySwitch
import com.example.ui.theme.DangerColor
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProtonGreenLock

@Composable
fun DeveloperScreen(
    devSettings: DeveloperSettings,
    hasAllFilesAccess: Boolean,
    simulatedFillBytes: Long,
    benchmarkResult: CryptoBenchmarkResult?,
    diskBenchmark: DiskBenchmarkResult?,
    compressionBenchmark: CompressionBenchmarkResult?,
    checksumReport: FileChecksumReport?,
    partitionProbe: List<Pair<String, String>>,
    recentFiles: List<FileItem>,
    rawConfigJson: String,
    isBenchmarking: Boolean,
    eventLogs: List<String>,
    onBack: () -> Unit,
    onUpdateDev: ((DeveloperSettings) -> DeveloperSettings) -> Unit,
    onSimulateFill: (Int) -> Unit,
    onGenerateSmallFiles: () -> Unit,
    onClearSimulatedFill: () -> Unit,
    onRunDiskBenchmark: () -> Unit,
    onRunCryptoBenchmark: () -> Unit,
    onRunCompressionBenchmark: () -> Unit,
    onProbePartitions: () -> Unit,
    onComputeChecksums: (String) -> Unit,
    onRequestAllFilesAccess: () -> Unit,
    onExportLogsTxt: () -> Unit,
    onClearLogs: () -> Unit,
    onLoadRawJson: () -> Unit,
    onSaveRawJson: (String) -> Unit,
    onResetOnboarding: () -> Unit,
    onResetDevSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    var showJsonDialog by remember { mutableStateOf(false) }
    var showChecksumPicker by remember { mutableStateOf(false) }
    var editableJson by remember(rawConfigJson) { mutableStateOf(rawConfigJson) }

    val filteredLogs = remember(eventLogs, devSettings.logFilter) {
        if (devSettings.logFilter == LogSeverity.ALL) eventLogs
        else eventLogs.filter { it.contains("[${devSettings.logFilter.tag}]") }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ToolHeader(title = "⚙️ Для разработчиков", onBack = onBack) }

        // ============================================================
        // 1. МОНИТОРИНГ И ОТЛАДКА (HUD)
        // ============================================================
        item { DevSectionTitle("Мониторинг и Отладка (HUD)") }
        item {
            DevCard {
                DevSwitchRow(
                    icon = Icons.Outlined.Speed,
                    tint = ProtonGreenLock,
                    title = "1. FPS-счётчик в реальном времени",
                    subtitle = "Живой HUD частоты кадров поверх интерфейса",
                    checked = devSettings.fpsOverlay,
                    onCheckedChange = { v -> onUpdateDev { it.copy(fpsOverlay = v) } },
                    testTag = "dev_fps_toggle",
                )
                DevDivider()
                DevSwitchRow(
                    icon = Icons.Outlined.Memory,
                    tint = Color(0xFF38BDF8),
                    title = "2. График CPU и RAM (МБ)",
                    subtitle = "Спарклайн нагрузки процессора и занятой памяти",
                    checked = devSettings.cpuRamOverlay,
                    onCheckedChange = { v -> onUpdateDev { it.copy(cpuRamOverlay = v) } },
                    testTag = "dev_cpuram_toggle",
                )
                DevDivider()
                DevSwitchRow(
                    icon = Icons.Outlined.GridOn,
                    tint = Color(0xFFE879F9),
                    title = "3. Инспектор границ (Layout Bounds)",
                    subtitle = "Сетка 48dp и безопасные отступы поверх экрана",
                    checked = devSettings.layoutBoundsOverlay,
                    onCheckedChange = { v -> onUpdateDev { it.copy(layoutBoundsOverlay = v) } },
                    testTag = "dev_bounds_toggle",
                )
            }
        }

        // 5. Android Permissions Inspector
        item {
            DevCard {
                Column(modifier = Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Security, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "5. Инспектор прав доступа Android",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Режим хранения:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (hasAllFilesAccess) "All Files Access ✓" else "SAF / Sandbox",
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasAllFilesAccess) ProtonGreenLock else Color(0xFFF59E0B),
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("API Android:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("SDK ${android.os.Build.VERSION.SDK_INT} (${android.os.Build.MODEL})", fontFamily = MonoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (!hasAllFilesAccess) {
                        OutlinedButton(onClick = onRequestAllFilesAccess, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text("Запросить All Files Access")
                        }
                    }
                }
            }
        }

        // ============================================================
        // 2. СИСТЕМНЫЕ И ФАЙЛОВЫЕ ОПЦИИ (ZArchiver)
        // ============================================================
        item { DevSectionTitle("Системные и Файловые опции (ZArchiver)") }
        item {
            DevCard {
                DevSwitchRow(
                    icon = Icons.Outlined.FolderSpecial,
                    tint = Color(0xFFF59E0B),
                    title = "6. Ускоренный Android/data и obb",
                    subtitle = "Приоритетный режим сканирования системных папок",
                    checked = devSettings.fastAndroidDataMode,
                    onCheckedChange = { v -> onUpdateDev { it.copy(fastAndroidDataMode = v) } },
                )
                DevDivider()
                DevSwitchRow(
                    icon = Icons.Outlined.Code,
                    tint = Color(0xFFEF4444),
                    title = "7. Эмуляция Root-операций (SU)",
                    subtitle = "Проверка прав чтения /system, /data и /vendor",
                    checked = devSettings.emulateRootSu,
                    onCheckedChange = { v ->
                        onUpdateDev { it.copy(emulateRootSu = v) }
                        if (v) onProbePartitions()
                    },
                )
                if (devSettings.emulateRootSu) {
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onProbePartitions,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Проверить разделы (/system, /data, /vendor)")
                    }
                    if (partitionProbe.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            partitionProbe.forEach { (path, status) ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(path, fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text(status, fontFamily = MonoFontFamily, fontSize = 11.sp, color = if (status.contains("Доступен")) ProtonGreenLock else Color(0xFFF59E0B))
                                }
                            }
                        }
                    }
                }
                DevDivider()
                DevSwitchRow(
                    icon = Icons.Outlined.Security,
                    tint = Color(0xFF06B6D4),
                    title = "8. Исправлять контекст SELinux",
                    subtitle = "Восстанавливать метки безопасности после копирования",
                    checked = devSettings.fixSelinuxContext,
                    onCheckedChange = { v -> onUpdateDev { it.copy(fixSelinuxContext = v) } },
                )
                DevDivider()
                // 9. Archive CPU Threads (1..8)
                Column(modifier = Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("9. Потоки CPU для архиватора", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Text("${devSettings.archiveCpuThreads} поток(ов)", fontFamily = MonoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 2, 4, 6, 8).forEach { t ->
                            val selected = devSettings.archiveCpuThreads == t
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onUpdateDev { it.copy(archiveCpuThreads = t) } },
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                                    Text("$t", fontWeight = FontWeight.Bold, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
                DevDivider()
                DevSwitchRow(
                    icon = Icons.Outlined.Archive,
                    tint = Color(0xFF8B5CF6),
                    title = "10. Экспериментальный Ultra 7z/ZIP",
                    subtitle = "Разрешить максимальные уровни словаря и сжатия",
                    checked = devSettings.experimentalUltraCompression,
                    onCheckedChange = { v -> onUpdateDev { it.copy(experimentalUltraCompression = v) } },
                )
                DevDivider()
                DevSwitchRow(
                    icon = Icons.Outlined.Archive,
                    tint = Color(0xFF14B8A6),
                    title = "11. Параллельный .tar.gz режим",
                    subtitle = "Совмещать операции архивации и сжатия в 1 проход",
                    checked = devSettings.parallelTarGzOps,
                    onCheckedChange = { v -> onUpdateDev { it.copy(parallelTarGzOps = v) } },
                )
                DevDivider()
                DevSwitchRow(
                    icon = Icons.Outlined.Visibility,
                    tint = Color(0xFF94A3B8),
                    title = "12. Скрытые системные файлы",
                    subtitle = "Показывать .nomedia, .\$recycle_bin\$ и dot-файлы",
                    checked = devSettings.showHiddenSystemFiles,
                    onCheckedChange = { v -> onUpdateDev { it.copy(showHiddenSystemFiles = v) } },
                )
            }
        }

        // ============================================================
        // 3. ТЕСТИРОВАНИЕ, ГЕНЕРАТОРЫ И СБРОС
        // ============================================================
        item { DevSectionTitle("Тестирование, Генераторы и Сброс") }

        // 13. Test File Generator
        item {
            DevCard {
                Column(modifier = Modifier.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Storage, contentDescription = null, tint = Color(0xFFF59E0B))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("13. Генератор тестовых файлов", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Создано в кэше: ${formatBytes(simulatedFillBytes)}", style = MaterialTheme.typography.bodySmall, fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { onSimulateFill(10) }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text("+10 MB", fontSize = 12.sp, maxLines = 1)
                        }
                        Button(onClick = { onSimulateFill(50) }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text("+50 MB", fontSize = 12.sp, maxLines = 1)
                        }
                        Button(onClick = { onSimulateFill(500) }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text("+500 MB", fontSize = 12.sp, maxLines = 1)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onGenerateSmallFiles, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                            Text("Пакет 50 мелких", fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(onClick = onClearSimulatedFill, shape = RoundedCornerShape(12.dp), modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Outlined.DeleteSweep, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Сброс", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 14, 15, 16. Benchmarks Card
        item {
            DevCard {
                Column(modifier = Modifier.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // 14. Disk Benchmark
                    Text("14. Бенчмарк диска (чтение / запись)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Button(onClick = onRunDiskBenchmark, enabled = !isBenchmarking, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text(if (isBenchmarking) "Выполняется..." else "Запустить тест R/W (8 MB)")
                    }
                    diskBenchmark?.let { r ->
                        BenchmarkResultBox(
                            "Запись: ${String.format("%.1f", r.writeMbPerSec)} MB/s (${r.writeMs} мс)\n" +
                                "Чтение: ${String.format("%.1f", r.readMbPerSec)} MB/s (${r.readMs} мс)",
                        )
                    }

                    DevDivider()

                    // 15. AES-256-GCM Benchmark
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("15. Бенчмарк AES-256-GCM", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Button(
                        onClick = onRunCryptoBenchmark,
                        enabled = !isBenchmarking,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6), contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Тест шифрования (1 MB буфер)")
                    }
                    benchmarkResult?.let { res ->
                        BenchmarkResultBox(
                            "Шифр: ${res.encryptMs} мс (${String.format("%.1f", res.throughputMbPerSec)} MB/s) · Расшифр: ${res.decryptMs} мс\n" +
                                "SHA-256: ${res.sha256Preview} · ${if (res.integrityMatch) "OK ✓" else "FAIL"}",
                        )
                    }

                    DevDivider()

                    // 16. ZIP/LZMA Compression Benchmark
                    Text("16. Тест скорости сжатия ZIP/LZMA", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Button(onClick = onRunCompressionBenchmark, enabled = !isBenchmarking, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Запустить тест сжатия (${devSettings.archiveCpuThreads} поток.)")
                    }
                    compressionBenchmark?.let { cb ->
                        BenchmarkResultBox(
                            "Скорость: ${String.format("%.1f", cb.speedMbPerSec)} MB/s (${cb.elapsedMs} мс)\n" +
                                "Сжатие: ${formatBytes(cb.rawBytes.toLong())} → ${formatBytes(cb.compressedBytes.toLong())} (-${cb.ratioPercent}%)",
                        )
                    }
                }
            }
        }

        // 17. Simulate Disk Full 99% & 18. Checksums & 19. Raw JSON
        item {
            DevCard {
                DevSwitchRow(
                    icon = Icons.Outlined.Warning,
                    tint = DangerColor,
                    title = "17. Симуляция «Память заполнена 99%»",
                    subtitle = "Показать критический индикатор на экране Хранилища",
                    checked = devSettings.simulateDiskFull99,
                    onCheckedChange = { v -> onUpdateDev { it.copy(simulateDiskFull99 = v) } },
                    testTag = "dev_sim_99_toggle",
                )
                DevDivider()
                Column(modifier = Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("18. Контрольные суммы (MD5 / SHA-1 / SHA-256)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    OutlinedButton(
                        onClick = { showChecksumPicker = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Выбрать файл для расчёта хэшей")
                    }
                    checksumReport?.let { rep ->
                        BenchmarkResultBox(
                            "${rep.fileName} (${formatBytes(rep.sizeBytes)})\n" +
                                "MD5: ${rep.md5}\nSHA-1: ${rep.sha1}\nSHA-256: ${rep.sha256.take(32)}...",
                        )
                    }
                }
                DevDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable {
                            onLoadRawJson()
                            showJsonDialog = true
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.DataObject, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("19. Редактор JSON конфигурации", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Просмотр и изменение параметров DataStore", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // 20. Restart Onboarding & Full Dev Reset
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onResetOnboarding,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("20. Заставка (8)", fontSize = 12.sp, maxLines = 1)
                }
                Button(
                    onClick = onResetDevSettings,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DangerColor, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(50.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Text("Сброс Dev-опций", fontSize = 12.sp, maxLines = 1)
                }
            }
        }

        // 4. Live Filesystem Console Logs with severity filter chips + .txt export
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.BugReport, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("4. Консоль логов (${filteredLogs.size})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = onExportLogsTxt, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp), modifier = Modifier.height(40.dp)) {
                            Icon(Icons.Outlined.Download, contentDescription = "Export", modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(".txt", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = onClearLogs, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp), modifier = Modifier.height(40.dp)) {
                            Text("Очистить", fontSize = 11.sp)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LogSeverity.entries.forEach { sev ->
                        val selected = devSettings.logFilter == sev
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else extColors.subtleBorder, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onUpdateDev { it.copy(logFilter = sev) } },
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = sev.tag,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredLogs.isEmpty()) {
            item {
                Text("Нет записей для выбранного фильтра", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(filteredLogs.take(40)) { entry ->
                val tagColor = when {
                    entry.contains("[ERROR]") -> DangerColor
                    entry.contains("[WARN]") -> Color(0xFFF59E0B)
                    else -> MaterialTheme.colorScheme.onSurface
                }
                Text(
                    text = entry,
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = tagColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, extColors.subtleBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }

    if (showChecksumPicker) {
        AlertDialog(
            onDismissRequest = { showChecksumPicker = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("Выберите файл", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (recentFiles.isEmpty()) {
                        Text("Нет недавних файлов", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        recentFiles.take(8).forEach { file ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onComputeChecksums(file.path)
                                        showChecksumPicker = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(file.name, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.width(8.dp))
                                Text(formatBytes(file.sizeBytes), fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showChecksumPicker = false }) { Text("Отмена") } },
        )
    }

    if (showJsonDialog) {
        AlertDialog(
            onDismissRequest = { showJsonDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("JSON конфигурации", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editableJson,
                    onValueChange = { editableJson = it },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.fillMaxWidth().height(260.dp),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveRawJson(editableJson)
                    showJsonDialog = false
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showJsonDialog = false }) { Text("Закрыть") }
            },
        )
    }
}

@Composable
private fun DevSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = LocalOretmColors.current.sectionHeaderPurple,
        modifier = Modifier.padding(top = 6.dp, start = 4.dp),
    )
}

@Composable
private fun DevCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val extColors = LocalOretmColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, extColors.subtleBorder.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), content = content)
    }
}

@Composable
private fun DevDivider() {
    HorizontalDivider(color = LocalOretmColors.current.subtleBorder.copy(alpha = 0.35f))
}

@Composable
private fun DevSwitchRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
        }
        OretmBouncySwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun BenchmarkResultBox(text: String) {
    Text(
        text = text,
        fontFamily = MonoFontFamily,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(10.dp),
    )
}
