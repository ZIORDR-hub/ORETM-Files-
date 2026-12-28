package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.FileCategory
import com.example.data.SourceType
import com.example.i18n.AppStrings
import com.example.ui.OretmUiState
import com.example.ui.components.VolumetricCategoryBadge
import com.example.ui.components.hyperOsScaleForInteraction
import com.example.ui.theme.BadgeApkGreen
import com.example.ui.theme.BadgeArchivesBlue
import com.example.ui.theme.BadgeCameraGray
import com.example.ui.theme.BadgeDocsYellow
import com.example.ui.theme.BadgeImagesIndigo
import com.example.ui.theme.BadgeMusicRed
import com.example.ui.theme.BadgeRecorderDark
import com.example.ui.theme.BadgeScreenPurple
import com.example.ui.theme.BadgeVideoViolet
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.ProtonGreenLock

@Composable
fun OverviewScreen(
    state: OretmUiState,
    onOpenDrawer: () -> Unit,
    onCategoryClick: (FileCategory) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenMyPhone: () -> Unit,
    onSourceClick: (SourceType) -> Unit,
    onOpenVault: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCleaner: () -> Unit,
    onOpenFtp: () -> Unit = {},
    onOpenTransfer: () -> Unit = {},
    onOpenTrash: () -> Unit = {},
    onOpenStorage: () -> Unit = {},
    onOpenDuplicates: () -> Unit = {},
    onOpenLargeFiles: () -> Unit = {},
    onRequestAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.strings
    val extColors = LocalOretmColors.current
    var showMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top minimal header matching Xiaomi Files
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("overview_drawer_btn")) {
                        Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Image(
                        painter = painterResource(R.drawable.app_logo_oretm),
                        contentDescription = "ORETM Files",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp)),
                    )
                    Text(
                        text = "ORETM",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        DropdownMenuItem(
                            text = { Text("Поиск дубликатов", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium) },
                            onClick = { showMenu = false; onOpenDuplicates() },
                        )
                        DropdownMenuItem(
                            text = { Text("Большие файлы (> 50 МБ)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium) },
                            onClick = { showMenu = false; onOpenLargeFiles() },
                        )
                        DropdownMenuItem(
                            text = { Text("FTP", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium) },
                            onClick = { showMenu = false; onOpenFtp() },
                        )
                        DropdownMenuItem(
                            text = { Text("QR и Wi-Fi Share", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium) },
                            onClick = { showMenu = false; onOpenTransfer() },
                        )
                        DropdownMenuItem(
                            text = { Text("Недавно удалённые объекты", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium) },
                            onClick = { showMenu = false; onOpenTrash() },
                        )
                        DropdownMenuItem(
                            text = { Text("Хранилище", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium) },
                            onClick = { showMenu = false; onOpenStorage() },
                        )
                        DropdownMenuItem(
                            text = { Text("Очистка", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium) },
                            onClick = { showMenu = false; onOpenCleaner() },
                        )
                        DropdownMenuItem(
                            text = { Text("Настройки", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium) },
                            onClick = { showMenu = false; onOpenSettings() },
                        )
                    }
                }
            }
        }

        // Bold large "Обзор" title
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = s.tabOverview,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                    letterSpacing = (-0.5).sp,
                )
                if (state.analytics?.hasAllFilesAccess == true) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(ProtonGreenLock.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ProtonGreenLock, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(s.permActiveBadge, style = MaterialTheme.typography.labelSmall, color = ProtonGreenLock)
                    }
                } else {
                    Text(
                        text = s.permGrantBtn.substringBefore(" "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable(onClick = onRequestAccess)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // 2x3 Xiaomi-style Category Capsules (guaranteed single-line text — "Изображения" never wraps!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryCapsule(
                        icon = Icons.Rounded.Description,
                        badgeColor = BadgeDocsYellow,
                        label = s.catDocuments,
                        onClick = { onCategoryClick(FileCategory.DOCUMENTS) },
                        modifier = Modifier.weight(1f).testTag("cap_documents"),
                    )
                    CategoryCapsule(
                        icon = Icons.Rounded.Image,
                        badgeColor = BadgeImagesIndigo,
                        label = s.catImages,
                        onClick = { onCategoryClick(FileCategory.IMAGES) },
                        modifier = Modifier.weight(1f).testTag("cap_images"),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryCapsule(
                        icon = Icons.Rounded.Videocam,
                        badgeColor = BadgeVideoViolet,
                        label = s.catVideo,
                        onClick = { onCategoryClick(FileCategory.VIDEO) },
                        modifier = Modifier.weight(1f).testTag("cap_video"),
                    )
                    CategoryCapsule(
                        icon = Icons.Rounded.MusicNote,
                        badgeColor = BadgeMusicRed,
                        label = s.catAudio,
                        onClick = { onCategoryClick(FileCategory.AUDIO) },
                        modifier = Modifier.weight(1f).testTag("cap_audio"),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryCapsule(
                        icon = Icons.Rounded.FolderZip,
                        badgeColor = BadgeArchivesBlue,
                        label = s.catArchives,
                        onClick = { onCategoryClick(FileCategory.ARCHIVES) },
                        modifier = Modifier.weight(1f).testTag("cap_archives"),
                    )
                    CategoryCapsule(
                        icon = Icons.Rounded.Android,
                        badgeColor = BadgeApkGreen,
                        label = s.catApk,
                        onClick = { onCategoryClick(FileCategory.APK) },
                        modifier = Modifier.weight(1f).testTag("cap_apk"),
                    )
                }
            }
        }

        // Quick Access Grouped Rounded Card (Загрузки / Избранное)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, extColors.subtleBorder, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    OverviewListRow(
                        icon = Icons.Outlined.Download,
                        label = s.catDownloads,
                        onClick = onOpenDownloads,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = extColors.subtleBorder.copy(alpha = 0.45f))
                    OverviewListRow(
                        icon = Icons.Outlined.FavoriteBorder,
                        label = s.favorites,
                        onClick = onOpenFavorites,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = extColors.subtleBorder.copy(alpha = 0.45f))
                    OverviewListRow(
                        icon = Icons.Rounded.CleaningServices,
                        label = s.cleanJunk,
                        iconTint = Color(0xFF22D3EE),
                        onClick = onOpenCleaner,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = extColors.subtleBorder.copy(alpha = 0.45f))
                    OverviewListRow(
                        icon = Icons.Outlined.FileCopy,
                        label = "Поиск дубликатов",
                        iconTint = Color(0xFF3B82F6),
                        onClick = onOpenDuplicates,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = extColors.subtleBorder.copy(alpha = 0.45f))
                    OverviewListRow(
                        icon = Icons.Outlined.Storage,
                        label = "Большие файлы (> 50 МБ)",
                        iconTint = Color(0xFFF59E0B),
                        onClick = onOpenLargeFiles,
                    )
                }
            }
        }

        // My Phone Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, extColors.subtleBorder, RoundedCornerShape(22.dp))
                    .testTag("overview_my_phone"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                OverviewListRow(
                    icon = Icons.Outlined.Smartphone,
                    label = s.myPhone,
                    onClick = onOpenMyPhone,
                )
            }
        }

        // Sources Section ("Источники")
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.sources,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, extColors.subtleBorder, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column {
                        SourceListRow(
                            icon = Icons.Rounded.CameraAlt,
                            badgeColor = BadgeCameraGray,
                            label = s.sourceCamera,
                            onClick = { onSourceClick(SourceType.CAMERA) },
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = extColors.subtleBorder.copy(alpha = 0.45f))
                        SourceListRow(
                            icon = Icons.Rounded.Screenshot,
                            badgeColor = BadgeScreenPurple,
                            label = s.sourceScreenshots,
                            onClick = { onSourceClick(SourceType.SCREENSHOTS) },
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = extColors.subtleBorder.copy(alpha = 0.45f))
                        SourceListRow(
                            icon = Icons.Rounded.GraphicEq,
                            badgeColor = BadgeRecorderDark,
                            iconTint = BadgeMusicRed,
                            label = s.sourceRecorder,
                            onClick = { onSourceClick(SourceType.RECORDER) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCapsule(
    icon: ImageVector,
    badgeColor: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val extColors = LocalOretmColors.current
    Surface(
        modifier = modifier
            .height(60.dp)
            .hyperOsScaleForInteraction(interactionSource, pressedScale = 0.96f)
            .border(1.dp, extColors.subtleBorder, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VolumetricCategoryBadge(
                icon = icon,
                baseColor = badgeColor,
                size = 32.dp,
                iconSize = 18.dp,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun OverviewListRow(
    icon: ImageVector,
    label: String,
    iconTint: Color? = null,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .hyperOsScaleForInteraction(interactionSource, pressedScale = 0.97f)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint ?: MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(23.dp),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun SourceListRow(
    icon: ImageVector,
    badgeColor: Color,
    label: String,
    iconTint: Color = Color.White,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VolumetricCategoryBadge(
            icon = icon,
            baseColor = badgeColor,
            size = 34.dp,
            iconSize = 18.dp,
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(22.dp),
        )
    }
}

fun categoryLabel(category: FileCategory, s: AppStrings): String = when (category) {
    FileCategory.DOCUMENTS -> s.catDocuments
    FileCategory.IMAGES -> s.catImages
    FileCategory.VIDEO -> s.catVideo
    FileCategory.AUDIO -> s.catAudio
    FileCategory.ARCHIVES -> s.catArchives
    FileCategory.APK -> s.catApk
    FileCategory.DOWNLOADS -> s.catDownloads
    FileCategory.RECENT -> s.catRecent
}
