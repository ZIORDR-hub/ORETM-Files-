package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DateFilter
import com.example.data.FileCategory
import com.example.data.FileItem
import com.example.data.SizeFilter
import com.example.data.SortOption
import com.example.data.SourceType
import com.example.data.ViewMode
import com.example.ui.OretmUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileGridCard
import com.example.ui.components.FileRowItem
import com.example.ui.theme.BadgeApkGreen
import com.example.ui.theme.DangerColor
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.MonoFontFamily
import java.io.File

/**
 * Proton Drive × ZArchiver "Мои файлы" screen with:
 * - Two crisp top menus (no single-letter wrapping!):
 *   1) «Вид и Сортировка» bottom sheet (Подробно / Компактно / Сетка, Скрытые файлы, Sort & Direction)
 *   2) `⋮` overflow menu (Мультивыделение, Создать ▸, Очистка мусора, Настройки, О программе, Выход)
 * - Volumetric gradient folders & icons
 * - Clipboard Paste bar for Copy / Cut operations
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    state: OretmUiState,
    activeRootPath: String,
    onOpenDrawer: () -> Unit,
    onNavigateUp: () -> Boolean,
    onOpenDirectory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onCategoryFilter: (FileCategory?) -> Unit,
    onSizeFilter: (SizeFilter) -> Unit,
    onDateFilter: (DateFilter) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onSortDirectionChange: (Boolean) -> Unit,
    onViewModeChange: (ViewMode) -> Unit,
    onToggleShowHidden: (Boolean) -> Unit,
    onOpenCreatePicker: () -> Unit,
    onStartMultiSelect: () -> Unit,
    onOpenCleaner: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onExitApp: () -> Unit,
    onPasteClipboard: () -> Unit,
    onCancelClipboard: () -> Unit,
    onImportClick: () -> Unit,
    onFileClick: (FileItem) -> Unit,
    onFileLongClick: (FileItem) -> Unit,
    onFileMoreClick: (FileItem) -> Unit,
    onInspectCurrentApk: () -> Unit,
    onEmptyTrash: () -> Unit,
    onSelectAll: (List<String>) -> Unit,
    onMultiShare: () -> Unit,
    onMultiZip: () -> Unit,
    onMultiCopy: () -> Unit,
    onMultiCut: () -> Unit,
    onMultiFavorite: () -> Unit,
    onMultiRename: () -> Unit,
    onMultiInfo: () -> Unit,
    onMultiMove: () -> Unit,
    onMultiDelete: () -> Unit,
    onMultiBatchRename: () -> Unit = {},
    onClearSelection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.strings
    val extColors = LocalOretmColors.current
    val haptic = LocalHapticFeedback.current
    val isRu = state.languageCode == "ru"
    var showFilters by remember { mutableStateOf(false) }
    var showViewSortSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showMultiMoreMenu by remember { mutableStateOf(false) }

    val isNested = state.activeCategory != null ||
        state.activeSource != null ||
        state.isViewingFavorites ||
        state.isViewingTrash ||
        (state.currentDirPath.isNotEmpty() && state.currentDirPath != activeRootPath)

    val canHandleBack = state.isMultiSelectActive || state.isSearchActive || isNested
    BackHandler(enabled = canHandleBack) { onNavigateUp() }

    val titleText = when {
        state.isViewingTrash -> s.recycleBin
        state.isViewingFavorites -> s.favorites
        state.activeSource == SourceType.CAMERA -> s.sourceCamera
        state.activeSource == SourceType.SCREENSHOTS -> s.sourceScreenshots
        state.activeSource == SourceType.RECORDER -> s.sourceRecorder
        state.activeCategory != null -> categoryLabel(state.activeCategory, s)
        else -> s.myFilesTitle
    }

    val sortLabel = when (state.sortOption) {
        SortOption.DATE_DESC -> if (isRu) "Дата" else s.sortDateLong
        SortOption.NAME_ASC -> if (isRu) "Имя (A–Z)" else s.sortName
        SortOption.SIZE_DESC -> if (isRu) "Размер" else s.sortSize
        SortOption.TYPE_ASC -> if (isRu) "Тип" else s.sortType
    }

    val displayedItems = if (state.isSearchActive) state.searchResults else state.directoryItems
    val allDisplayedSelected = displayedItems.isNotEmpty() && displayedItems.all { it.path in state.selectedPaths }

    Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Header or Xiaomi HyperOS Multi-Select Header
        if (state.isMultiSelectActive) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onClearSelection, modifier = Modifier.testTag("multiselect_close_btn")) {
                        Icon(Icons.Outlined.Close, contentDescription = s.cancel, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(28.dp))
                    }
                    IconButton(
                        onClick = {
                            if (allDisplayedSelected) onClearSelection()
                            else onSelectAll(displayedItems.map { it.path })
                        },
                        modifier = Modifier.testTag("multiselect_toggle_all_icon"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Checklist,
                            contentDescription = if (isRu) "Выбрать все" else "Select all",
                            tint = if (allDisplayedSelected) Color(0xFF2B7BFF) else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Text(
                    text = formatSelectedTitle(state.selectedPaths.size, isRu),
                    fontSize = 30.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (isRu) "Всего  |  ${displayedItems.size} объ." else "Total  |  ${displayedItems.size} items",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                if (allDisplayedSelected) onClearSelection()
                                else onSelectAll(displayedItems.map { it.path })
                            }
                            .testTag("multiselect_pill_all"),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = if (allDisplayedSelected) {
                                    if (isRu) "Отменить выбор" else "Deselect all"
                                } else {
                                    if (isRu) "Выбрать все" else "Select all"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        } else {
            val toolbarBg = if (state.explorerSettings.dynamicToolbarColor) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                Color.Transparent
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(toolbarBg)
                    .padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isNested) {
                    IconButton(onClick = { onNavigateUp() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                } else {
                    IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("files_drawer_btn")) {
                        Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!state.isViewingTrash) {
                    IconButton(onClick = onImportClick, modifier = Modifier.testTag("files_import_btn")) {
                        Box(
                            modifier = Modifier
                                .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        ) {
                            Icon(Icons.Outlined.CreateNewFolder, contentDescription = s.importFiles, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onOpenCreatePicker, modifier = Modifier.testTag("files_create_btn")) {
                        Icon(Icons.Outlined.Add, contentDescription = if (isRu) "Создать" else "Create", tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(25.dp))
                    }
                }
                // Menu 2: Crisp `⋮` Overflow Menu (wide enough so zero single-letter wraps!)
                Box {
                    IconButton(onClick = { showOverflowMenu = true }, modifier = Modifier.testTag("browse_overflow_menu")) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                        modifier = Modifier.widthIn(min = 230.dp),
                    ) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null) },
                            text = { Text(if (isRu) "Мультивыделение" else "Multi-select", maxLines = 1, softWrap = false) },
                            onClick = { showOverflowMenu = false; onStartMultiSelect() },
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                            text = { Text(if (isRu) "Создать ▸" else "Create ▸", maxLines = 1, softWrap = false) },
                            onClick = { showOverflowMenu = false; onOpenCreatePicker() },
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.CleaningServices, contentDescription = null) },
                            text = { Text(if (isRu) "Очистка мусора" else "Deep Cleaner", maxLines = 1, softWrap = false) },
                            onClick = { showOverflowMenu = false; onOpenCleaner() },
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                            text = { Text(s.settingsTitle, maxLines = 1, softWrap = false) },
                            onClick = { showOverflowMenu = false; onOpenSettings() },
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                            text = { Text(if (isRu) "О программе" else "About", maxLines = 1, softWrap = false) },
                            onClick = { showOverflowMenu = false; onOpenAbout() },
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, tint = DangerColor) },
                            text = { Text(if (isRu) "Выход" else "Exit", color = DangerColor, maxLines = 1, softWrap = false) },
                            onClick = { showOverflowMenu = false; onExitApp() },
                        )
                    }
                }
            }
        }

        // Clipboard Paste Banner when Copy / Cut is active
        AnimatedVisibility(visible = state.clipboard != null) {
            state.clipboard?.let { clip ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.ContentPaste, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (clip.isCut) {
                            if (isRu) "Вырезано: ${clip.paths.size}" else "Cut: ${clip.paths.size}"
                        } else {
                            if (isRu) "Скопировано: ${clip.paths.size}" else "Copied: ${clip.paths.size}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    TextButton(onClick = onCancelClipboard) {
                        Text(s.cancel, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = onPasteClipboard,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp).testTag("clipboard_paste_btn"),
                    ) {
                        Text(if (isRu) "Вставить" else "Paste", fontSize = 12.sp, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        // Collapsible Search Bar when active
        AnimatedVisibility(visible = state.isSearchActive || showFilters) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(46.dp).border(1.dp, extColors.subtleBorder, RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (state.searchFilters.query.isEmpty()) {
                                Text(s.searchPlaceholder, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            BasicTextField(
                                value = state.searchFilters.query,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth().testTag("search_input"),
                            )
                        }
                        IconButton(onClick = { showFilters = !showFilters }) {
                            Icon(Icons.Rounded.FilterList, contentDescription = "Filters", tint = if (showFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onClearSearch) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (showFilters) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SizeFilter.entries.forEach { sf ->
                            val lbl = when (sf) { SizeFilter.ALL -> s.filterAll; SizeFilter.SMALL -> s.filterSmall; SizeFilter.MEDIUM -> s.filterMedium; SizeFilter.LARGE -> s.filterLarge }
                            FilterChip(selected = state.searchFilters.sizeFilter == sf, onClick = { onSizeFilter(sf) }, label = { Text(lbl, maxLines = 1, softWrap = false) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DateFilter.entries.forEach { df ->
                            val lbl = when (df) { DateFilter.ALL -> s.filterAll; DateFilter.TODAY -> s.filterToday; DateFilter.WEEK -> s.filterWeek; DateFilter.MONTH -> s.filterMonth }
                            FilterChip(selected = state.searchFilters.dateFilter == df, onClick = { onDateFilter(df) }, label = { Text(lbl, maxLines = 1, softWrap = false) })
                        }
                    }
                }
            }
        }

        // Menu 1 Trigger Row: «Вид и Сортировка» (opens spacious non-wrapping Bottom Sheet) + quick cycle button
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showViewSortSheet = true }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("browse_view_sort_button"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${if (isRu) "Вид" else "View"} · $sortLabel",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = if (state.sortAscending) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }

            IconButton(
                onClick = {
                    val next = when (state.viewMode) {
                        ViewMode.COMPACT -> ViewMode.DETAILED
                        ViewMode.DETAILED -> ViewMode.GRID
                        ViewMode.GRID -> ViewMode.COMPACT
                    }
                    onViewModeChange(next)
                },
                modifier = Modifier.testTag("browse_layout_toggle"),
            ) {
                Icon(
                    imageVector = when (state.viewMode) {
                        ViewMode.GRID -> Icons.AutoMirrored.Rounded.ViewList
                        ViewMode.DETAILED -> Icons.Outlined.GridView
                        ViewMode.COMPACT -> Icons.Rounded.ViewAgenda
                    },
                    contentDescription = "Cycle View Mode",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Empty Trash CTA
        if (state.isViewingTrash && displayedItems.isNotEmpty()) {
            Button(
                onClick = onEmptyTrash,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DangerColor.copy(alpha = 0.16f), contentColor = DangerColor),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).height(46.dp),
            ) {
                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.emptyTrash, maxLines = 1, softWrap = false)
            }
        }

        // APK Inspector banner inside APK category
        if (state.activeCategory == FileCategory.APK && !state.isSearchActive) {
            Button(
                onClick = onInspectCurrentApk,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BadgeApkGreen.copy(alpha = 0.16f), contentColor = BadgeApkGreen),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).height(48.dp),
            ) {
                Icon(Icons.Rounded.Android, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.inspectCurrentApk, maxLines = 1, softWrap = false)
            }
        }

        // Breadcrumbs
        if (!state.isSearchActive && state.activeCategory == null && state.activeSource == null && !state.isViewingFavorites && !state.isViewingTrash && state.currentDirPath != activeRootPath) {
            val rel = state.currentDirPath.removePrefix(activeRootPath).trimStart(File.separatorChar)
            val parts = if (rel.isEmpty()) emptyList() else rel.split(File.separatorChar)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s.myPhone,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { onOpenDirectory(activeRootPath) }.padding(horizontal = 6.dp, vertical = 4.dp),
                )
                var acc = activeRootPath
                parts.forEachIndexed { idx, seg ->
                    acc = "$acc${File.separator}$seg"
                    val target = acc
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = seg,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = if (idx == parts.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (idx == parts.lastIndex) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.clickable { onOpenDirectory(target) }.padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // File List / Grid supporting ViewMode.DETAILED, COMPACT, GRID + Xiaomi Multi-Select
        if (displayedItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.FolderOpen,
                title = s.emptyFolderTitle,
                subtitle = s.emptyFolderHint,
                illustrationResId = R.drawable.onb_cabinet,
                modifier = Modifier.weight(1f),
            )
        } else if (state.viewMode == ViewMode.GRID) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 112.dp),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(displayedItems, key = { it.path }) { item ->
                    FileGridCard(
                        item = item,
                        isSelected = item.path in state.selectedPaths,
                        itemsLabel = String.format(s.itemsCount, item.childCount),
                        isMultiSelectActive = state.isMultiSelectActive,
                        explorerSettings = state.explorerSettings,
                        onClick = { onFileClick(item) },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onFileLongClick(item)
                        },
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 4.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(if (state.viewMode == ViewMode.DETAILED) 4.dp else 1.dp),
                modifier = Modifier.weight(1f),
            ) {
                if (state.explorerSettings.showParentDotDot && isNested && !state.isSearchActive && !state.isMultiSelectActive) {
                    item(key = "parent_dot_dot") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateUp() }
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .testTag("parent_dotdot_row"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("..", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text(if (isRu) "На уровень выше" else "Parent folder", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                items(displayedItems, key = { it.path }) { item ->
                    FileRowItem(
                        item = item,
                        isSelected = item.path in state.selectedPaths,
                        isMultiSelectActive = state.isMultiSelectActive,
                        itemsLabel = String.format(s.itemsCount, item.childCount),
                        modifiedPrefix = s.modifiedPrefix,
                        compactStyle = state.viewMode == ViewMode.COMPACT,
                        explorerSettings = state.explorerSettings,
                        onClick = { onFileClick(item) },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onFileLongClick(item)
                        },
                        onMoreClick = { onFileMoreClick(item) },
                    )
                }
            }
        }
    }

    // Floating Quick Action Button (+) respecting showFab & translucentFab
    if (state.explorerSettings.showFab && !state.isMultiSelectActive && !state.isViewingTrash) {
        val fabAlpha = if (state.explorerSettings.translucentFab) 0.65f else 1f
        androidx.compose.material3.FloatingActionButton(
            onClick = onOpenCreatePicker,
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = fabAlpha),
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 18.dp, bottom = 92.dp)
                .testTag("browse_quick_fab"),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = if (isRu) "Создать" else "Create")
        }
    }

    // Floating Dark Glass Bottom Action Bar for Xiaomi Multi-Select Mode
    AnimatedVisibility(
        visible = state.isMultiSelectActive,
        enter = slideInVertically(tween(260)) { it } + fadeIn(tween(200)),
        exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(150)),
        modifier = Modifier.align(Alignment.BottomCenter),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .shadow(20.dp, RoundedCornerShape(28.dp), ambientColor = Color.Black.copy(alpha = 0.6f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xE61C1D22),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MultiBarActionButton(
                    icon = Icons.Outlined.Share,
                    label = if (isRu) "Отправить" else "Send",
                    onClick = onMultiShare,
                    modifier = Modifier.weight(1f).testTag("multi_action_share"),
                )
                MultiBarActionButton(
                    icon = Icons.Outlined.DriveFileMove,
                    label = if (isRu) "Переместить" else "Move",
                    onClick = onMultiMove,
                    modifier = Modifier.weight(1f).testTag("multi_action_move"),
                )
                MultiBarActionButton(
                    icon = Icons.Outlined.DeleteOutline,
                    label = if (isRu) "Удалить" else "Delete",
                    onClick = onMultiDelete,
                    tint = Color(0xFFFF6B6B),
                    modifier = Modifier.weight(1f).testTag("multi_action_delete"),
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    MultiBarActionButton(
                        icon = Icons.Outlined.MoreHoriz,
                        label = if (isRu) "Ещё" else "More",
                        onClick = { showMultiMoreMenu = true },
                        modifier = Modifier.fillMaxWidth().testTag("multi_action_more"),
                    )
                    DropdownMenu(
                        expanded = showMultiMoreMenu,
                        onDismissRequest = { showMultiMoreMenu = false },
                        modifier = Modifier.widthIn(min = 220.dp),
                    ) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.FolderZip, contentDescription = null) },
                            text = { Text(if (isRu) "Сжать в .zip" else "Compress to .zip", maxLines = 1, softWrap = false) },
                            onClick = { showMultiMoreMenu = false; onMultiZip() },
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                            text = { Text(if (isRu) "Копировать" else "Copy", maxLines = 1, softWrap = false) },
                            onClick = { showMultiMoreMenu = false; onMultiCopy() },
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.ContentCut, contentDescription = null) },
                            text = { Text(if (isRu) "Вырезать" else "Cut", maxLines = 1, softWrap = false) },
                            onClick = { showMultiMoreMenu = false; onMultiCut() },
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.FavoriteBorder, contentDescription = null) },
                            text = { Text(if (isRu) "В Избранное" else "Add to Favorites", maxLines = 1, softWrap = false) },
                            onClick = { showMultiMoreMenu = false; onMultiFavorite() },
                        )
                        if (state.selectedPaths.size == 1) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Outlined.DriveFileRenameOutline, contentDescription = null) },
                                text = { Text(if (isRu) "Переименовать" else "Rename", maxLines = 1, softWrap = false) },
                                onClick = { showMultiMoreMenu = false; onMultiRename() },
                            )
                        } else if (state.selectedPaths.size >= 2) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Outlined.DriveFileRenameOutline, contentDescription = null) },
                                text = { Text(if (isRu) "Пакетное переименование" else "Batch rename", maxLines = 1, softWrap = false) },
                                onClick = { showMultiMoreMenu = false; onMultiBatchRename() },
                            )
                        }
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                            text = { Text(if (isRu) "Свойства / Размер" else "Properties / Size", maxLines = 1, softWrap = false) },
                            onClick = { showMultiMoreMenu = false; onMultiInfo() },
                        )
                    }
                }
            }
        }
    }
    }

    // Menu 1: «Вид и Сортировка» Spacious Bottom Sheet (Zero wrapping!)
    if (showViewSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showViewSortSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = if (isRu) "Вид и Сортировка" else "View & Sort",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )

                // View mode segmented pills
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ViewModePill(
                        label = if (isRu) "Подробно" else "Detailed",
                        selected = state.viewMode == ViewMode.DETAILED,
                        onClick = { onViewModeChange(ViewMode.DETAILED) },
                        modifier = Modifier.weight(1f),
                    )
                    ViewModePill(
                        label = if (isRu) "Компактно" else "Compact",
                        selected = state.viewMode == ViewMode.COMPACT,
                        onClick = { onViewModeChange(ViewMode.COMPACT) },
                        modifier = Modifier.weight(1f),
                    )
                    ViewModePill(
                        label = if (isRu) "Сетка" else "Grid",
                        selected = state.viewMode == ViewMode.GRID,
                        onClick = { onViewModeChange(ViewMode.GRID) },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Hidden files switch
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleShowHidden(!state.showHiddenFiles) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (state.showHiddenFiles) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isRu) "Скрытые файлы" else "Hidden files",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                            Text(
                                text = ".nomedia, .\$recycle_bin\$",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Switch(
                            checked = state.showHiddenFiles,
                            onCheckedChange = onToggleShowHidden,
                        )
                    }
                }

                // Sort options
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isRu) "Сортировка" else "Sort by",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                    SortOption.entries.forEach { opt ->
                        val lbl = when (opt) {
                            SortOption.NAME_ASC -> if (isRu) "Имя (A–Z)" else "Name (A–Z)"
                            SortOption.SIZE_DESC -> if (isRu) "Размер" else "Size"
                            SortOption.DATE_DESC -> if (isRu) "Дата изменения" else "Date modified"
                            SortOption.TYPE_ASC -> if (isRu) "Тип файла" else "File type"
                        }
                        val selected = state.sortOption == opt
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else androidx.compose.ui.graphics.Color.Transparent)
                                .clickable { onSortChange(opt) }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                            )
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                // Direction toggle pills
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ViewModePill(
                        label = if (isRu) "По возрастанию" else "Ascending",
                        selected = state.sortAscending,
                        onClick = { onSortDirectionChange(true) },
                        modifier = Modifier.weight(1f),
                    )
                    ViewModePill(
                        label = if (isRu) "По убыванию" else "Descending",
                        selected = !state.sortAscending,
                        onClick = { onSortDirectionChange(false) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ViewModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else LocalOretmColors.current.subtleBorder,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(14.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MultiBarActionButton(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = tint,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatSelectedTitle(count: Int, isRu: Boolean): String {
    if (!isRu) return if (count == 1) "1 item selected" else "$count items selected"
    val mod100 = count % 100
    val mod10 = count % 10
    return when {
        count == 1 -> "Выбран 1 объект"
        mod100 in 11..19 -> "Выбрано $count объектов"
        mod10 == 1 -> "Выбран $count объект"
        mod10 in 2..4 -> "Выбрано $count объекта"
        else -> "Выбрано $count объектов"
    }
}
