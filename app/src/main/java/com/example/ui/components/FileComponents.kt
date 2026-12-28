package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ExplorerSettings
import com.example.data.FileCategory
import com.example.data.FileItem
import com.example.data.formatBytes
import com.example.data.isImageExtension
import com.example.ui.theme.BadgeApkGreen
import com.example.ui.theme.BadgeArchivesBlue
import com.example.ui.theme.BadgeDocsYellow
import com.example.ui.theme.BadgeImagesIndigo
import com.example.ui.theme.BadgeMusicRed
import com.example.ui.theme.BadgeVideoViolet
import com.example.ui.theme.CatDownloadColor
import com.example.ui.theme.CatRecentColor
import com.example.ui.theme.FolderIconStyle
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.XiaomiFolderYellow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CategoryVisual(val icon: ImageVector, val color: Color)

fun categoryVisual(category: FileCategory): CategoryVisual = when (category) {
    FileCategory.DOCUMENTS -> CategoryVisual(Icons.Rounded.Description, BadgeDocsYellow)
    FileCategory.IMAGES -> CategoryVisual(Icons.Rounded.Image, BadgeImagesIndigo)
    FileCategory.VIDEO -> CategoryVisual(Icons.Rounded.Movie, BadgeVideoViolet)
    FileCategory.AUDIO -> CategoryVisual(Icons.Rounded.AudioFile, BadgeMusicRed)
    FileCategory.ARCHIVES -> CategoryVisual(Icons.Rounded.FolderZip, BadgeArchivesBlue)
    FileCategory.APK -> CategoryVisual(Icons.Rounded.Android, BadgeApkGreen)
    FileCategory.DOWNLOADS -> CategoryVisual(Icons.Rounded.Download, CatDownloadColor)
    FileCategory.RECENT -> CategoryVisual(Icons.Rounded.History, CatRecentColor)
}

@Composable
fun fileVisual(item: FileItem): CategoryVisual {
    val extColors = LocalOretmColors.current
    if (item.isDirectory) {
        val isTrashFolder = item.name == ".\$recycle_bin\$"
        return when (extColors.folderIconStyle) {
            FolderIconStyle.CLASSIC_YELLOW -> CategoryVisual(
                icon = if (isTrashFolder) Icons.Rounded.Folder else Icons.Rounded.Folder,
                color = XiaomiFolderYellow,
            )
            FolderIconStyle.NEON_ORETM -> CategoryVisual(
                icon = if (isTrashFolder) Icons.Rounded.Delete else Icons.Rounded.Folder,
                color = MaterialTheme.colorScheme.primary,
            )
            FolderIconStyle.MINIMAL -> CategoryVisual(
                icon = if (isTrashFolder) Icons.Outlined.DeleteOutline else Icons.Outlined.Folder,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    return when (item.extension.lowercase()) {
        "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic" -> CategoryVisual(Icons.Outlined.Image, BadgeImagesIndigo)
        "mp4", "mkv", "mov", "avi", "webm" -> CategoryVisual(Icons.Outlined.VideoFile, BadgeVideoViolet)
        "mp3", "wav", "flac", "aac", "ogg", "m4a", "amr" -> CategoryVisual(Icons.Outlined.AudioFile, BadgeMusicRed)
        "zip", "rar", "7z", "tar", "gz" -> CategoryVisual(Icons.Outlined.FolderZip, BadgeArchivesBlue)
        "apk", "apks", "xapk" -> CategoryVisual(Icons.Outlined.Android, BadgeApkGreen)
        "kt", "java", "js", "ts", "py", "json", "xml", "html", "css", "yml", "yaml", "sh" ->
            CategoryVisual(Icons.Outlined.Code, BadgeDocsYellow)
        "pdf", "doc", "docx", "txt", "md", "csv" -> CategoryVisual(Icons.Outlined.Description, BadgeDocsYellow)
        else -> CategoryVisual(Icons.Outlined.InsertDriveFile, Color(0xFF94A3B8))
    }
}

private val shortDateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
private val onlyDateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
private val shortTimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

fun formatTimestamp(ms: Long, showDate: Boolean = true, showTime: Boolean = true): String {
    if (ms <= 0L) return "—"
    if (!showDate && !showTime) return ""
    if (!showDate) return shortTimeFormat.format(Date(ms))
    if (!showTime) return onlyDateFormat.format(Date(ms))
    val now = System.currentTimeMillis()
    return if (now - ms < 86_400_000L) shortTimeFormat.format(Date(ms))
    else shortDateFormat.format(Date(ms))
}

private fun resolveThumbnailModel(item: FileItem): Any {
    val f = File(item.path)
    return when {
        item.path.startsWith("content://") -> android.net.Uri.parse(item.path)
        f.exists() && f.canRead() -> f
        !item.contentUri.isNullOrBlank() -> android.net.Uri.parse(item.contentUri)
        else -> f
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileRowItem(
    item: FileItem,
    isSelected: Boolean,
    isMultiSelectActive: Boolean,
    itemsLabel: String,
    modifiedPrefix: String = "",
    compactStyle: Boolean = false,
    explorerSettings: ExplorerSettings = ExplorerSettings(),
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            compactStyle -> Color.Transparent
            else -> MaterialTheme.colorScheme.surface
        },
        label = "file_row_bg",
    )
    val visual = fileVisual(item)
    val isTrashFolder = item.isDirectory && item.name == ".\$recycle_bin\$"
    val rowMod = if (compactStyle) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 14.dp, end = 4.dp, top = 7.dp, bottom = 7.dp)
            .testTag("file_item_${item.name}")
    } else {
        modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else extColors.subtleBorder, RoundedCornerShape(18.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 12.dp, end = 4.dp, top = 11.dp, bottom = 11.dp)
            .testTag("file_item_${item.name}")
    }

    val iconBoxSize = if (compactStyle) 42.dp else 48.dp

    Row(modifier = rowMod, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(iconBoxSize),
            contentAlignment = Alignment.Center,
        ) {
            when {
                item.isDirectory -> {
                    VolumetricFolderIcon(
                        style = extColors.folderIconStyle,
                        accentColor = if (isTrashFolder) Color(0xFF9E6BFF) else MaterialTheme.colorScheme.primary,
                        isTrash = isTrashFolder,
                        size = if (compactStyle) 40.dp else 44.dp,
                    )
                }
                isImageExtension(item.extension) && explorerSettings.thumbImages -> {
                    AsyncImage(
                        model = resolveThumbnailModel(item),
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(iconBoxSize)
                            .clip(RoundedCornerShape(if (explorerSettings.squareThumbnails) 4.dp else 13.dp)),
                    )
                }
                else -> {
                    VolumetricCategoryBadge(
                        icon = visual.icon,
                        baseColor = visual.color,
                        size = if (compactStyle) 38.dp else 42.dp,
                        iconSize = if (compactStyle) 20.dp else 22.dp,
                    )
                }
            }
            if (item.isInVault) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(10.dp))
                }
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (item.isFavorite) {
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = BadgeMusicRed, modifier = Modifier.size(14.dp))
                }
                if (!compactStyle && !item.isDirectory && item.extension.isNotEmpty()) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = item.extension.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = visual.color,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(visual.color.copy(alpha = 0.14f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            val timeStr = formatTimestamp(
                item.lastModified,
                showDate = explorerSettings.showModifiedDate,
                showTime = explorerSettings.showModifiedTime,
            )
            val subtitleParts = buildList {
                if (item.isDirectory) {
                    if (compactStyle && modifiedPrefix.isNotEmpty() && timeStr.isNotEmpty()) {
                        add("$modifiedPrefix $timeStr")
                    } else {
                        add(itemsLabel)
                        if (timeStr.isNotEmpty()) add(timeStr)
                    }
                } else {
                    if (explorerSettings.showFileSize) add(formatBytes(item.sizeBytes))
                    if (timeStr.isNotEmpty()) add(timeStr)
                }
            }
            val subtitle = subtitleParts.joinToString(" · ")
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (isMultiSelectActive) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                XiaomiSelectionCircle(selected = isSelected, sizeDp = 24)
            }
        } else {
            IconButton(onClick = onMoreClick, modifier = Modifier.testTag("file_more_${item.name}")) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "File actions",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileGridCard(
    item: FileItem,
    isSelected: Boolean,
    itemsLabel: String,
    isMultiSelectActive: Boolean = false,
    explorerSettings: ExplorerSettings = ExplorerSettings(),
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val visual = fileVisual(item)
    val isTrashFolder = item.isDirectory && item.name == ".\$recycle_bin\$"
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else extColors.subtleBorder,
                shape = RoundedCornerShape(18.dp),
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (item.isDirectory) Color.Transparent else visual.color.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    item.isDirectory -> {
                        VolumetricFolderIcon(
                            style = extColors.folderIconStyle,
                            accentColor = if (isTrashFolder) Color(0xFF9E6BFF) else MaterialTheme.colorScheme.primary,
                            isTrash = isTrashFolder,
                            size = 62.dp,
                        )
                    }
                    isImageExtension(item.extension) && explorerSettings.thumbImages -> {
                        AsyncImage(
                            model = resolveThumbnailModel(item),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                                .clip(RoundedCornerShape(if (explorerSettings.squareThumbnails) 4.dp else 12.dp)),
                        )
                    }
                    else -> {
                        VolumetricCategoryBadge(
                            icon = visual.icon,
                            baseColor = visual.color,
                            size = 48.dp,
                            iconSize = 26.dp,
                        )
                    }
                }
                if (item.extension.isNotEmpty() && !isImageExtension(item.extension) && !isMultiSelectActive) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(item.extension.uppercase(), style = MaterialTheme.typography.labelSmall, color = visual.color, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (isMultiSelectActive) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                    ) {
                        XiaomiSelectionCircle(selected = isSelected, sizeDp = 26)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(item.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            val gridMeta = when {
                item.isDirectory -> itemsLabel
                explorerSettings.showFileSize -> formatBytes(item.sizeBytes)
                else -> item.extension.uppercase()
            }
            Text(
                text = gridMeta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = MonoFontFamily,
            )
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    illustrationResId: Int? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (illustrationResId != null) {
            Surface(
                modifier = Modifier
                    .size(180.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
            ) {
                Image(
                    painter = painterResource(illustrationResId),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            Box(
                modifier = Modifier.size(68.dp).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/**
 * Xiaomi HyperOS circular multi-select checkbox:
 * - Unselected: crisp white-outlined translucent ring
 * - Selected: bright HyperOS blue (#2B7BFF) circle with white checkmark & white rim
 */
@Composable
fun XiaomiSelectionCircle(selected: Boolean, sizeDp: Int = 24) {
    val bg by animateColorAsState(
        targetValue = if (selected) Color(0xFF2B7BFF) else Color.Black.copy(alpha = 0.35f),
        label = "xiaomi_check_bg",
    )
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bg)
            .border(width = 1.8.dp, color = Color.White, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier.size((sizeDp - 9).dp),
            )
        }
    }
}
