package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FileInfoReport
import com.example.data.FileItem
import com.example.data.formatBytes
import com.example.i18n.AppStrings
import com.example.ui.theme.BadgeArchivesBlue
import com.example.ui.theme.BadgeImagesIndigo
import com.example.ui.theme.BadgeMusicRed
import com.example.ui.theme.DangerColor
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProtonGreenLock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileActionBottomSheet(
    item: FileItem,
    strings: AppStrings,
    isRu: Boolean,
    onDismiss: () -> Unit,
    onCompressQuickZip: () -> Unit,
    onCompressOptions: () -> Unit,
    onExtractZip: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onRename: () -> Unit,
    onMove: () -> Unit,
    onInfo: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRestoreFromTrash: () -> Unit,
    onSendToAi: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onToggleVault: () -> Unit,
    onShare: () -> Unit,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
) {
    val extColors = LocalOretmColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sendExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
            // Header with volumetric icon + name + metadata
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val visual = fileVisual(item)
                val isTrashFolder = item.isDirectory && item.name == ".\$recycle_bin\$"
                Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    if (item.isDirectory) {
                        VolumetricFolderIcon(
                            style = extColors.folderIconStyle,
                            accentColor = if (isTrashFolder) Color(0xFF9E6BFF) else MaterialTheme.colorScheme.primary,
                            isTrash = isTrashFolder,
                            size = 44.dp,
                        )
                    } else {
                        VolumetricCategoryBadge(
                            icon = visual.icon,
                            baseColor = visual.color,
                            size = 42.dp,
                            iconSize = 22.dp,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (item.isDirectory) {
                            String.format(strings.itemsCount, item.childCount)
                        } else {
                            "${formatBytes(item.sizeBytes)} · ${formatTimestamp(item.lastModified)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            HorizontalDivider(color = extColors.subtleBorder)
            Spacer(Modifier.height(6.dp))

            if (item.isInTrash) {
                SheetActionRow(Icons.Outlined.RestoreFromTrash, strings.restore, tint = MaterialTheme.colorScheme.secondary, onClick = onRestoreFromTrash)
                SheetActionRow(Icons.Outlined.Info, if (isRu) "Информация" else "Info", onClick = onInfo)
                SheetActionRow(Icons.Outlined.DeleteOutline, strings.actionDelete, tint = DangerColor, onClick = onDelete)
            } else if (item.isDirectory) {
                // --- ZArchiver-style FOLDER Bottom Sheet ---
                SheetActionRow(
                    Icons.Outlined.FolderZip,
                    if (isRu) "Сжать в ${item.name}.zip" else "Compress to ${item.name}.zip",
                    tint = BadgeArchivesBlue,
                    onClick = onCompressQuickZip,
                )
                SheetActionRow(
                    Icons.Outlined.Archive,
                    if (isRu) "Сжать (имя / пароль)..." else "Compress (name / password)...",
                    tint = BadgeArchivesBlue,
                    onClick = onCompressOptions,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = extColors.subtleBorder.copy(alpha = 0.55f))
                SheetActionRow(Icons.Outlined.ContentCopy, if (isRu) "Копировать" else "Copy", onClick = onCopy)
                SheetActionRow(Icons.Outlined.ContentCut, if (isRu) "Вырезать" else "Cut", onClick = onCut)
                SheetActionRow(Icons.Outlined.DriveFileMove, strings.actionMove, onClick = onMove)
                SheetActionRow(Icons.Outlined.DriveFileRenameOutline, strings.actionRename, onClick = onRename)
                SheetActionRow(Icons.Outlined.DeleteOutline, strings.actionDelete, tint = DangerColor, onClick = onDelete)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = extColors.subtleBorder.copy(alpha = 0.55f))
                SheetActionRow(Icons.Outlined.Info, if (isRu) "Информация" else "Information", onClick = onInfo)
                SheetActionRow(
                    icon = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    label = if (item.isFavorite) strings.actionUnfavorite else (if (isRu) "Добавить в закладки" else strings.actionFavorite),
                    tint = if (item.isFavorite) BadgeMusicRed else MaterialTheme.colorScheme.onSurface,
                    onClick = onToggleFavorite,
                )
                SheetActionRow(Icons.Outlined.CheckCircle, strings.actionSelect, onClick = onSelect)
            } else {
                // --- ZArchiver-style FILE Bottom Sheet (.apk, photo, doc, archive) ---
                if (item.extension.equals("zip", ignoreCase = true)) {
                    SheetActionRow(Icons.Outlined.Unarchive, strings.actionExtract, tint = BadgeArchivesBlue, onClick = onExtractZip)
                }
                SheetActionRow(
                    Icons.Outlined.Archive,
                    if (isRu) "Сжать..." else "Compress...",
                    tint = BadgeArchivesBlue,
                    onClick = onCompressOptions,
                )
                SheetActionRow(
                    Icons.Outlined.Info,
                    if (item.extension.equals("apk", true)) {
                        if (isRu) "Информация об APK (пакет, версия)" else "APK Info (package, version)"
                    } else {
                        if (isRu) "Информация" else "Information"
                    },
                    onClick = onInfo,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = extColors.subtleBorder.copy(alpha = 0.55f))
                SheetActionRow(Icons.Outlined.ContentCopy, if (isRu) "Копировать" else "Copy", onClick = onCopy)
                SheetActionRow(Icons.Outlined.ContentCut, if (isRu) "Вырезать" else "Cut", onClick = onCut)
                SheetActionRow(Icons.Outlined.DriveFileRenameOutline, strings.actionRename, onClick = onRename)
                SheetActionRow(Icons.Outlined.DeleteOutline, strings.actionDelete, tint = DangerColor, onClick = onDelete)

                // Expandable "Отправить" group (ORETM AI / ORETM Browser / Поделиться)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { sendExpanded = !sendExpanded }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = if (isRu) "Отправить" else "Send to",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (sendExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AnimatedVisibility(visible = sendExpanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SendTargetChip(Icons.Outlined.AutoAwesome, "ORETM AI", BadgeImagesIndigo, onSendToAi, Modifier.weight(1f))
                        SendTargetChip(Icons.Outlined.Public, "Browser", BadgeArchivesBlue, onOpenInBrowser, Modifier.weight(1f))
                        SendTargetChip(Icons.Outlined.Share, if (isRu) "Ещё" else "Share", MaterialTheme.colorScheme.primary, onShare, Modifier.weight(1f))
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = extColors.subtleBorder.copy(alpha = 0.55f))
                SheetActionRow(
                    icon = if (item.isInVault) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                    label = if (item.isInVault) strings.actionRestore else strings.actionVault,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = onToggleVault,
                )
                SheetActionRow(
                    icon = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    label = if (item.isFavorite) strings.actionUnfavorite else (if (isRu) "Добавить в закладки" else strings.actionFavorite),
                    tint = if (item.isFavorite) BadgeMusicRed else MaterialTheme.colorScheme.onSurface,
                    onClick = onToggleFavorite,
                )
                if (!item.isInVault) {
                    SheetActionRow(Icons.Outlined.CheckCircle, strings.actionSelect, onClick = onSelect)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SendTargetChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tint, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CompressOptionsDialog(
    initialName: String,
    isRu: Boolean,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: (name: String, password: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var password by remember { mutableStateOf("") }
    var useEncryption by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.FolderZip, contentDescription = null, tint = BadgeArchivesBlue) },
        title = { Text(if (isRu) "Создать архив" else "Create Archive", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(if (isRu) "Имя архива" else "Archive name") },
                    modifier = Modifier.fillMaxWidth().testTag("compress_name_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FormatChoicePill(
                        label = "ZIP",
                        selected = !useEncryption,
                        onClick = { useEncryption = false },
                        modifier = Modifier.weight(1f),
                    )
                    FormatChoicePill(
                        label = "AES-256 ZIP",
                        selected = useEncryption,
                        onClick = { useEncryption = true },
                        modifier = Modifier.weight(1f),
                    )
                }
                AnimatedVisibility(visible = useEncryption) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text(if (isRu) "Пароль шифрования" else "Encryption password") },
                        modifier = Modifier.fillMaxWidth().testTag("compress_password_input"),
                    )
                }
                Text(
                    text = if (useEncryption) {
                        if (isRu) "Шифруется PBKDF2-SHA256 + AES-256-GCM (.oretm.zip)" else "Encrypted via PBKDF2-SHA256 + AES-256-GCM (.oretm.zip)"
                    } else {
                        if (isRu) "Стандартный .zip, совместимый со всеми ОС" else "Standard .zip compatible across all platforms"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pw = if (useEncryption) password.ifBlank { null } else null
                    if (name.isNotBlank()) onConfirm(name.trim(), pw)
                },
                enabled = name.isNotBlank() && (!useEncryption || password.length >= 4),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
    )
}

@Composable
private fun FormatChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else LocalOretmColors.current.subtleBorder,
                shape = RoundedCornerShape(14.dp),
            ),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(14.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun FileInfoDialog(
    info: FileInfoReport,
    isRu: Boolean,
    closeLabel: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = {
            Text(info.name, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow(if (isRu) "Размер" else "Size", formatBytes(info.totalSizeBytes))
                if (info.isDirectory) {
                    InfoRow(if (isRu) "Файлов" else "Files", info.filesCount.toString())
                    InfoRow(if (isRu) "Папок" else "Folders", info.foldersCount.toString())
                } else {
                    InfoRow("MIME", info.mimeType)
                    InfoRow("SHA-256", info.sha256Short)
                }
                InfoRow(if (isRu) "Изменён" else "Modified", formatTimestamp(info.lastModified))
                InfoRow(if (isRu) "Путь" else "Path", info.path)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(closeLabel) } },
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun CreatePickerDialog(
    isRu: Boolean,
    cancelLabel: String,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    onNewArchive: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isRu) "Создать" else "Create", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SheetActionRow(Icons.Outlined.CreateNewFolder, if (isRu) "Новая папка" else "New folder", tint = MaterialTheme.colorScheme.primary) {
                    onDismiss(); onNewFolder()
                }
                SheetActionRow(Icons.Outlined.NoteAdd, if (isRu) "Новый файл" else "New file", tint = MaterialTheme.colorScheme.onSurface) {
                    onDismiss(); onNewFile()
                }
                SheetActionRow(Icons.Outlined.FolderZip, if (isRu) "Новый архив .zip" else "New .zip archive", tint = BadgeArchivesBlue) {
                    onDismiss(); onNewArchive()
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
    )
}

@Composable
fun AboutDialog(
    isRu: Boolean,
    closeLabel: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.app_logo_oretm),
                contentDescription = "ORETM Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
        },
        title = {
            Text(
                text = "ORETM Files Conductor",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isRu) "Версия 2.5 · ZIORDR Studio Edition" else "Version 2.5 · ZIORDR Studio Edition",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (isRu) "Поиск дубликатов, анализатор больших файлов, QR-генератор, редактор кода с подсветкой, пакетное переименование и AES-256-GCM сейф." else "Duplicate finder, large files analyzer, QR generator, syntax-highlighted code editor, batch rename, and AES-256-GCM vault.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(closeLabel) } },
    )
}

@Composable
fun BatchRenameDialog(
    sampleNames: List<String>,
    isRu: Boolean,
    onConfirm: (prefix: String, startIndex: Int, padWidth: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var prefix by remember { mutableStateOf("ZIORDR_File") }
    var startStr by remember { mutableStateOf("1") }
    var padWidth by remember { mutableStateOf(2) }
    val startIndex = startStr.toIntOrNull()?.coerceAtLeast(0) ?: 1

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text(if (isRu) "Пакетное переименование (${sampleNames.size})" else "Batch Rename (${sampleNames.size})", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = prefix,
                    onValueChange = { prefix = it },
                    label = { Text(if (isRu) "Шаблон / Префикс" else "Prefix") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("batch_prefix_input"),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startStr,
                        onValueChange = { startStr = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(if (isRu) "Начать с" else "Start #") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = padWidth.toString(),
                        onValueChange = { v -> v.toIntOrNull()?.let { padWidth = it.coerceIn(1, 5) } },
                        label = { Text(if (isRu) "Цифр (01)" else "Digits") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                val cleanPrefix = prefix.trim().ifEmpty { "File" }
                val previewLines = sampleNames.take(3).mapIndexed { idx, oldName ->
                    val ext = if (oldName.contains('.')) ".${oldName.substringAfterLast('.')}" else ""
                    val num = (startIndex + idx).toString().padStart(padWidth, '0')
                    "$oldName  →  ${cleanPrefix}_$num$ext"
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (isRu) "Предпросмотр:" else "Preview:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        previewLines.forEach { line ->
                            Text(line, style = MaterialTheme.typography.bodySmall, fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(prefix.trim().ifEmpty { "File" }, startIndex, padWidth) },
                modifier = Modifier.testTag("batch_rename_confirm"),
            ) {
                Text(if (isRu) "Переименовать" else "Rename all")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isRu) "Отмена" else "Cancel") }
        },
    )
}

@Composable
fun TextInputDialog(
    title: String,
    initialValue: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember(initialValue) { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("dialog_text_input"),
            )
        },
        confirmButton = {
            TextButton(onClick = { if (value.isNotBlank()) onConfirm(value.trim()) }, modifier = Modifier.testTag("dialog_confirm_btn")) {
                Text(confirmLabel)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
    )
}

@Composable
fun NewNoteDialog(
    title: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("note.txt") }
    var content by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onConfirm(name.trim(), content) }) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
    )
}

@Composable
fun MoveDestinationDialog(
    title: String,
    folders: List<FileItem>,
    cancelLabel: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val extColors = LocalOretmColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            LazyColumn(modifier = Modifier.height(280.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(folders, key = { it.path }) { folder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, extColors.subtleBorder, RoundedCornerShape(12.dp))
                            .clickable { onPick(folder.path) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(folder.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.testTag("confirm_delete_btn")) {
                Text(confirmLabel, color = DangerColor, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
    )
}

@Composable
fun EventLogDialog(
    title: String,
    logs: List<String>,
    emptyText: String,
    clearLabel: String,
    closeLabel: String,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            if (logs.isEmpty()) {
                Text(emptyText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(modifier = Modifier.height(280.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(logs) { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(closeLabel) } },
        dismissButton = { if (logs.isNotEmpty()) TextButton(onClick = onClear) { Text(clearLabel, color = DangerColor) } },
    )
}
