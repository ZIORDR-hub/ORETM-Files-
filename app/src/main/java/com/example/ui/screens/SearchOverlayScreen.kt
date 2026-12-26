package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FileCategory
import com.example.data.FileItem
import com.example.data.SourceType
import com.example.ui.OretmUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileRowItem
import com.example.ui.components.HyperOsDecelEasing
import com.example.ui.components.hyperOsScaleForInteraction
import com.example.ui.theme.BadgeApkGreen
import com.example.ui.theme.BadgeArchivesBlue
import com.example.ui.theme.BadgeCameraGray
import com.example.ui.theme.BadgeDocsYellow
import com.example.ui.theme.BadgeImagesIndigo
import com.example.ui.theme.BadgeMusicRed
import com.example.ui.theme.BadgeScreenPurple
import com.example.ui.theme.BadgeVideoViolet
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.XiaomiFolderYellow
import kotlinx.coroutines.delay

/**
 * Full-screen morphing "Поиск файлов" overlay inspired by Xiaomi HyperOS / Xiaomi Files:
 * - Expands upward smoothly from the bottom circular Search button with GPU transforms
 * - Auto-focuses "< Q Поиск файлов" input
 * - Staggered fade-up cascade (25ms per tag!) for "Поиск по категории" & "Приложения и папки"
 * - Collapses smoothly back to the previous tab on '<' arrow or system Back
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchOverlayScreen(
    visible: Boolean,
    state: OretmUiState,
    onClose: () -> Unit,
    onQueryChange: (String) -> Unit,
    onPickCategory: (FileCategory) -> Unit,
    onPickSource: (SourceType) -> Unit,
    onPickTrash: () -> Unit,
    onPickMyFiles: () -> Unit,
    onFileClick: (FileItem) -> Unit,
    onFileLongClick: (FileItem) -> Unit,
) {
    val s = state.strings
    val extColors = LocalOretmColors.current
    val focusRequester = remember { FocusRequester() }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240, easing = HyperOsDecelEasing)) +
            slideInVertically(tween(320, easing = HyperOsDecelEasing)) { it / 6 } +
            scaleIn(tween(300, easing = HyperOsDecelEasing), initialScale = 0.94f),
        exit = fadeOut(tween(200, easing = HyperOsDecelEasing)) +
            slideOutVertically(tween(240, easing = HyperOsDecelEasing)) { it / 6 } +
            scaleOut(tween(220, easing = HyperOsDecelEasing), targetScale = 0.95f),
    ) {
        BackHandler(enabled = visible) { onClose() }

        LaunchedEffect(visible) {
            if (visible) {
                delay(140L)
                runCatching { focusRequester.requestFocus() }
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize().testTag("search_overlay_root"),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                // Top Morphing Search Bar: < [ Q Поиск файлов ]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("search_back_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .border(1.dp, extColors.subtleBorder, RoundedCornerShape(25.dp)),
                        shape = RoundedCornerShape(25.dp),
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (state.searchFilters.query.isEmpty()) {
                                    Text(
                                        text = s.searchPlaceholder,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                BasicTextField(
                                    value = state.searchFilters.query,
                                    onValueChange = onQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                        .testTag("overlay_search_input"),
                                )
                            }
                            if (state.searchFilters.query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // If query empty -> show Staggered Cascading Tags!
                if (state.searchFilters.query.isBlank()) {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(22.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        // Section 1: "Поиск по категории"
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = if (state.languageCode == "ru") "Поиск по категории" else "Search by category",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                val categoryTags = listOf(
                                    Triple(s.catDocuments, Icons.Rounded.Description, BadgeDocsYellow) to { onPickCategory(FileCategory.DOCUMENTS) },
                                    Triple(s.catImages, Icons.Rounded.Image, BadgeImagesIndigo) to { onPickCategory(FileCategory.IMAGES) },
                                    Triple(s.catVideo, Icons.Rounded.Videocam, BadgeVideoViolet) to { onPickCategory(FileCategory.VIDEO) },
                                    Triple(s.catAudio, Icons.Rounded.MusicNote, BadgeMusicRed) to { onPickCategory(FileCategory.AUDIO) },
                                    Triple(s.catArchives, Icons.Rounded.FolderZip, BadgeArchivesBlue) to { onPickCategory(FileCategory.ARCHIVES) },
                                    Triple(s.catApk, Icons.Rounded.Android, BadgeApkGreen) to { onPickCategory(FileCategory.APK) },
                                    Triple(if (state.languageCode == "ru") "Папки" else "Folders", Icons.Rounded.Folder, XiaomiFolderYellow) to { onPickMyFiles() },
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    categoryTags.forEachIndexed { idx, (meta, action) ->
                                        StaggeredSearchTag(
                                            label = meta.first,
                                            icon = meta.second,
                                            tint = meta.third,
                                            delayMs = idx * 25L,
                                            visible = visible,
                                            onClick = action,
                                        )
                                    }
                                }
                            }
                        }

                        // Section 2: "Приложения и папки"
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = if (state.languageCode == "ru") "Приложения и папки" else "Apps and folders",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                val folderTags = listOf(
                                    Triple("Download", Icons.Rounded.Download, BadgeArchivesBlue) to { onPickCategory(FileCategory.DOWNLOADS) },
                                    Triple(s.sourceCamera, Icons.Rounded.CameraAlt, BadgeCameraGray) to { onPickSource(SourceType.CAMERA) },
                                    Triple(s.sourceScreenshots, Icons.Rounded.Screenshot, BadgeScreenPurple) to { onPickSource(SourceType.SCREENSHOTS) },
                                    Triple(s.sourceRecorder, Icons.Rounded.GraphicEq, BadgeMusicRed) to { onPickSource(SourceType.RECORDER) },
                                    Triple(s.recycleBin, Icons.Rounded.DeleteOutline, BadgeVideoViolet) to { onPickTrash() },
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    folderTags.forEachIndexed { idx, (meta, action) ->
                                        StaggeredSearchTag(
                                            label = meta.first,
                                            icon = meta.second,
                                            tint = meta.third,
                                            delayMs = (idx + 7) * 25L,
                                            visible = visible,
                                            onClick = action,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Instant Live Search Results
                    if (state.searchResults.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Outlined.Search,
                            title = s.emptyFolderTitle,
                            subtitle = state.searchFilters.query,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            items(state.searchResults, key = { it.path }) { item ->
                                FileRowItem(
                                    item = item,
                                    isSelected = false,
                                    isMultiSelectActive = false,
                                    itemsLabel = String.format(s.itemsCount, item.childCount),
                                    onClick = { onFileClick(item) },
                                    onLongClick = { onFileLongClick(item) },
                                    onMoreClick = { onFileLongClick(item) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual capsule tag that fades up smoothly with a 25ms staggered cascade
 * and reacts with HyperOS 0.96f press scale.
 */
@Composable
private fun StaggeredSearchTag(
    label: String,
    icon: ImageVector,
    tint: Color,
    delayMs: Long,
    visible: Boolean,
    onClick: () -> Unit,
) {
    val extColors = LocalOretmColors.current
    var started by remember(visible) { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(visible) {
        if (visible) {
            delay(delayMs)
            started = true
        } else {
            started = false
        }
    }

    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = HyperOsDecelEasing),
        label = "tag_fade_up",
    )

    Surface(
        modifier = Modifier
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 28f
            }
            .hyperOsScaleForInteraction(interactionSource, pressedScale = 0.96f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, extColors.subtleBorder.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
