package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.FileItem
import com.example.ui.OretmUiState
import com.example.ui.theme.GraphiteCornflower
import com.example.ui.theme.GraphiteSky
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OretmMotionEasing
import com.example.ui.theme.ProtonGreenLock
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class PhotoDateSection(
    val title: String,
    val photos: List<FileItem>,
)

private data class PhotoAlbumGroup(
    val name: String,
    val photos: List<FileItem>,
) {
    val cover: FileItem get() = photos.first()
}

@Composable
fun PhotosBackupScreen(
    state: OretmUiState,
    hasMediaAccess: Boolean = true,
    onOpenDrawer: () -> Unit,
    onEnableBackup: () -> Unit,
    onImportPhoto: () -> Unit,
    onRequestMediaPermission: () -> Unit = {},
    onRefreshPhotos: () -> Unit = {},
    onPhotoClick: (FileItem) -> Unit,
    onPhotoLongClick: (FileItem) -> Unit = onPhotoClick,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val isRu = state.languageCode == "ru"
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Все фото, 1 = По альбомам
    var openedAlbumName by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = openedAlbumName != null) {
        openedAlbumName = null
    }

    val allPhotos = remember(state.photoItems) {
        state.photoItems.sortedByDescending { it.lastModified }
    }

    val albums = remember(allPhotos) {
        allPhotos.groupBy { photo ->
            photo.albumName.ifBlank {
                photo.path.substringBeforeLast('/').substringAfterLast('/').ifBlank { "Фото" }
            }
        }.entries
            .map { (name, list) -> PhotoAlbumGroup(name = name, photos = list.sortedByDescending { it.lastModified }) }
            .sortedByDescending { it.photos.size }
    }

    val activeAlbumPhotos = remember(openedAlbumName, albums) {
        openedAlbumName?.let { target -> albums.firstOrNull { it.name == target }?.photos }
    }

    val groupedSections = remember(allPhotos, isRu) {
        groupPhotosByDate(allPhotos, isRu)
    }

    val activeAlbumSections = remember(activeAlbumPhotos, isRu) {
        activeAlbumPhotos?.let { groupPhotosByDate(it, isRu) }.orEmpty()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top Header: Menu | Title + Count | Refresh | Add Photo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (openedAlbumName != null) {
                IconButton(
                    onClick = { openedAlbumName = null },
                    modifier = Modifier.testTag("photos_album_back_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            } else {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("photos_drawer_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Menu,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                Text(
                    text = openedAlbumName ?: if (isRu) "Галерея" else "Gallery",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val countNum = activeAlbumPhotos?.size ?: allPhotos.size
                Text(
                    text = if (isRu) "$countNum фото · ${albums.size} альб." else "$countNum photos · ${albums.size} albums",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }

            IconButton(
                onClick = onRefreshPhotos,
                modifier = Modifier.testTag("photos_refresh_btn"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onImportPhoto,
                modifier = Modifier.testTag("photos_import_btn"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddPhotoAlternate,
                    contentDescription = if (isRu) "Добавить фото" else "Add photo",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // Segmented Toggle Pill: Все фото | По альбомам (hidden when inside an album)
        if (openedAlbumName == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, extColors.subtleBorder, RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        GalleryModeTab(
                            label = if (isRu) "Все фото (${allPhotos.size})" else "All (${allPhotos.size})",
                            selected = selectedSubTab == 0,
                            onClick = { selectedSubTab = 0 },
                            modifier = Modifier.weight(1f).testTag("photos_tab_all"),
                        )
                        GalleryModeTab(
                            label = if (isRu) "По альбомам (${albums.size})" else "Albums (${albums.size})",
                            selected = selectedSubTab == 1,
                            onClick = { selectedSubTab = 1 },
                            modifier = Modifier.weight(1f).testTag("photos_tab_albums"),
                        )
                    }
                }
            }
        }

        // Main content with smooth 60 FPS crossfade
        AnimatedContent(
            targetState = Triple(openedAlbumName != null, selectedSubTab, openedAlbumName),
            transitionSpec = {
                fadeIn(tween(220, easing = OretmMotionEasing)) togetherWith
                    fadeOut(tween(160, easing = OretmMotionEasing))
            },
            label = "photos_view_switch",
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { (inAlbum, subTab, _) ->
            when {
                inAlbum -> {
                    DateGroupedPhotosList(
                        sections = activeAlbumSections,
                        isRu = isRu,
                        headerContent = null,
                        onPhotoClick = onPhotoClick,
                        onPhotoLongClick = onPhotoLongClick,
                    )
                }
                subTab == 0 -> {
                    DateGroupedPhotosList(
                        sections = groupedSections,
                        isRu = isRu,
                        headerContent = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (!hasMediaAccess) {
                                    MediaPermissionBannerCard(
                                        isRu = isRu,
                                        onGrant = onRequestMediaPermission,
                                    )
                                }
                                CompactEncryptedBackupCard(
                                    isRu = isRu,
                                    isSyncing = state.isBackingUpPhotos,
                                    isEnabled = state.photoBackupEnabled,
                                    encryptedCount = state.encryptedBackupCount,
                                    onEnableBackup = onEnableBackup,
                                )
                            }
                        },
                        onPhotoClick = onPhotoClick,
                        onPhotoLongClick = onPhotoLongClick,
                    )
                }
                else -> {
                    AlbumsGridList(
                        albums = albums,
                        isRu = isRu,
                        hasMediaAccess = hasMediaAccess,
                        onRequestMediaPermission = onRequestMediaPermission,
                        onSelectAlbum = { openedAlbumName = it.name },
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(220, easing = OretmMotionEasing),
        label = "gallery_tab_bg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220, easing = OretmMotionEasing),
        label = "gallery_tab_fg",
    )
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun MediaPermissionBannerCard(
    isRu: Boolean,
    onGrant: () -> Unit,
) {
    val extColors = LocalOretmColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GraphiteCornflower.copy(alpha = 0.2f))
                    .border(1.dp, extColors.subtleBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    tint = GraphiteSky,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isRu) "Доступ ко всем фото" else "Access all photos",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (isRu) "Показать снимки из DCIM, Telegram, WhatsApp и Загрузок" else "Load DCIM, Telegram, WhatsApp & Downloads",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Button(
                onClick = onGrant,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.height(48.dp).testTag("photos_grant_perm_btn"),
            ) {
                Text(if (isRu) "Открыть" else "Allow", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CompactEncryptedBackupCard(
    isRu: Boolean,
    isSyncing: Boolean,
    isEnabled: Boolean,
    encryptedCount: Int,
    onEnableBackup: () -> Unit,
) {
    val extColors = LocalOretmColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, extColors.subtleBorder, RoundedCornerShape(20.dp)),
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            Color.Transparent,
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(GraphiteCornflower, Color(0xFF3A67C7)))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Rounded.VerifiedUser else Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isRu) "Сейф AES-256 для фото" else "AES-256 Photo Vault",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (encryptedCount > 0) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = ProtonGreenLock, modifier = Modifier.size(12.dp))
                        Text(
                            text = if (isRu) "Защищено: $encryptedCount" else "Encrypted: $encryptedCount",
                            fontSize = 11.sp,
                            fontFamily = MonoFontFamily,
                            color = ProtonGreenLock,
                            fontWeight = FontWeight.Medium,
                        )
                    } else {
                        Text(
                            text = if (isRu) "Локальное E2E-копирование в 1 тап" else "1-tap local E2E photo backup",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Button(
                onClick = onEnableBackup,
                enabled = !isSyncing,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.height(48.dp).testTag("enable_photo_backup_btn"),
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isEnabled) (if (isRu) "Обновить" else "Sync") else (if (isRu) "Копия" else "Backup"),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun DateGroupedPhotosList(
    sections: List<PhotoDateSection>,
    isRu: Boolean,
    headerContent: (@Composable () -> Unit)?,
    onPhotoClick: (FileItem) -> Unit,
    onPhotoLongClick: (FileItem) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        if (headerContent != null) {
            item(key = "gallery_header_banner") { headerContent() }
        }

        if (sections.isEmpty()) {
            item(key = "gallery_empty_state") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, LocalOretmColors.current.subtleBorder, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Text(
                        text = if (isRu) "Фотографии не найдены" else "No photos found",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isRu) "Разрешите доступ к медиафайлам или добавьте фото кнопкой сверху" else "Allow media access or add photos from the top bar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        sections.forEach { section ->
            item(key = "hdr_${section.title}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${section.photos.size}",
                        fontSize = 11.5.sp,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            val rows = section.photos.chunked(3)
            items(
                items = rows,
                key = { row -> "row_${section.title}_${row.first().path}" },
            ) { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    rowItems.forEach { photo ->
                        PhotoThumbnailTile(
                            photo = photo,
                            onClick = { onPhotoClick(photo) },
                            onLongClick = { onPhotoLongClick(photo) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumsGridList(
    albums: List<PhotoAlbumGroup>,
    isRu: Boolean,
    hasMediaAccess: Boolean,
    onRequestMediaPermission: () -> Unit,
    onSelectAlbum: (PhotoAlbumGroup) -> Unit,
) {
    val extColors = LocalOretmColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!hasMediaAccess) {
            item {
                MediaPermissionBannerCard(isRu = isRu, onGrant = onRequestMediaPermission)
            }
        }

        if (albums.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Outlined.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(36.dp))
                    Text(
                        text = if (isRu) "Альбомы пока пусты" else "No albums yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        items(
            items = albums.chunked(2),
            key = { row -> "album_row_${row.first().name}" },
        ) { rowAlbums ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowAlbums.forEach { album ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, extColors.subtleBorder, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectAlbum(album) }
                            .testTag("album_card_${album.name}"),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.15f)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                AsyncImage(
                                    model = buildPhotoImageRequest(album.cover, 420),
                                    contentDescription = album.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                // Count pill overlay
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xB81E222B))
                                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = "${album.photos.size}",
                                        fontSize = 11.sp,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = GraphiteSky,
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Text(
                                    text = album.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (isRu) "${album.photos.size} фото" else "${album.photos.size} items",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                if (rowAlbums.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoThumbnailTile(
    photo: FileItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val extUpper = photo.extension.uppercase()
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(0.75.dp, extColors.subtleBorder, RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        AsyncImage(
            model = buildPhotoImageRequest(photo, 320),
            contentDescription = photo.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (photo.isFavorite) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xA61E222B)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(12.dp),
                )
            }
        }
        if (extUpper in setOf("PNG", "WEBP", "GIF", "HEIC", "SVG")) {
            Text(
                text = extUpper,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MonoFontFamily,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xAD1E222B))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
    }
}

@Composable
private fun buildPhotoImageRequest(photo: FileItem, targetPx: Int): ImageRequest {
    val context = LocalContext.current
    val data: Any = remember(photo.path, photo.contentUri) {
        val f = File(photo.path)
        when {
            photo.path.startsWith("content://") -> Uri.parse(photo.path)
            f.exists() && f.canRead() -> f
            !photo.contentUri.isNullOrBlank() -> Uri.parse(photo.contentUri)
            else -> f
        }
    }
    return remember(data, targetPx) {
        ImageRequest.Builder(context)
            .data(data)
            .size(targetPx)
            .crossfade(180)
            .build()
    }
}

private fun groupPhotosByDate(photos: List<FileItem>, isRu: Boolean): List<PhotoDateSection> {
    if (photos.isEmpty()) return emptyList()
    val todayCal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayStart = todayCal.timeInMillis
    val yesterdayStart = todayStart - 86_400_000L
    val monthFmt = SimpleDateFormat("LLLL yyyy", if (isRu) Locale("ru") else Locale.ENGLISH)

    val grouped = LinkedHashMap<String, MutableList<FileItem>>()
    for (p in photos) {
        val ts = p.lastModified
        val label = when {
            ts >= todayStart -> if (isRu) "Сегодня" else "Today"
            ts >= yesterdayStart -> if (isRu) "Вчера" else "Yesterday"
            ts > 0L -> monthFmt.format(Date(ts)).replaceFirstChar { it.uppercase() }
            else -> if (isRu) "Ранее" else "Earlier"
        }
        grouped.getOrPut(label) { mutableListOf() }.add(p)
    }
    return grouped.map { PhotoDateSection(it.key, it.value) }
}
