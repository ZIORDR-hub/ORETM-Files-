package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.absoluteValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FileCategory
import com.example.data.MainTab
import com.example.ui.OretmUiState
import com.example.ui.OretmViewModel
import com.example.ui.components.AboutDialog
import com.example.ui.components.AppDrawerContent
import com.example.ui.components.BatchRenameDialog
import com.example.ui.components.CompressOptionsDialog
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.CreatePickerDialog
import com.example.ui.components.EventLogDialog
import com.example.ui.components.FileActionBottomSheet
import com.example.ui.components.FileInfoDialog
import com.example.ui.components.FloatingPillNavigation
import com.example.ui.components.MoveDestinationDialog
import com.example.ui.components.NewNoteDialog
import com.example.ui.components.PreviewModalHost
import com.example.ui.components.TextInputDialog
import com.example.ui.components.CpuRamGraphHud
import com.example.ui.components.FpsOverlayHud
import com.example.ui.components.LayoutBoundsOverlay
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.CleanerScreen
import com.example.ui.screens.DeveloperScreen
import com.example.ui.screens.DuplicateFinderScreen
import com.example.ui.screens.FileTransferScreen
import com.example.ui.screens.FtpServerScreen
import com.example.ui.screens.LargeFilesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PermissionGateScreen
import com.example.ui.screens.PhotosBackupScreen
import com.example.ui.screens.RecentScreen
import com.example.ui.screens.SearchOverlayScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StorageAnalyticsScreen
import com.example.ui.screens.VaultPinGate
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.OretmMotionEasing
import com.example.ui.theme.OretmTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: OretmViewModel = viewModel()
            val state by vm.state.collectAsStateWithLifecycle()

            OretmTheme(
                themeMode = state.themeMode,
                accentOption = state.accentOption,
                customAccentArgb = state.customAccentArgb,
                customBgArgb = state.customBgArgb,
                folderIconStyle = state.folderIconStyle,
                fontScale = state.fontScale,
            ) {
                OretmAppHost(vm = vm, state = state)
            }
        }
    }
}

@Composable
private fun OretmAppHost(vm: OretmViewModel, state: OretmUiState) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val s = state.strings

    LaunchedEffect(Unit) {
        vm.toast.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    // Re-check MANAGE_EXTERNAL_STORAGE when returning from Android Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (vm.engine.hasAllFilesAccess() && state.showPermissionGate) {
                    vm.onPermissionResult()
                } else {
                    vm.refreshAll()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Runtime media permission launcher (Android 13+ / 10-)
    val mediaPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { vm.onPermissionResult() }

    val allFilesSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { vm.onPermissionResult() }

    fun launchAllFilesAccessRequest() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                allFilesSettingsLauncher.launch(intent)
            }.onFailure {
                val fallback = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                allFilesSettingsLauncher.launch(fallback)
            }
        } else {
            mediaPermLauncher.launch(
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            )
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { vm.importFromUri(it) } }

    val docPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { vm.importFromUri(it) } }

    // App Lock PIN Gate (if enabled in Security settings)
    if (state.isAppLockedNow && state.vaultHasPin) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            VaultPinGate(
                isSettingUp = false,
                title = s.appTitle,
                subtitle = s.vaultEnterPin,
                confirmPrompt = s.vaultConfirmPin,
                wrongPinText = s.vaultWrongPin,
                mismatchText = s.vaultPinMismatch,
                onPinConfirmed = { vm.setVaultPinAndUnlock(it) },
                onVerifyPin = { vm.verifyVaultPin(it) },
            )
        }
        return
    }

    // 7-Slide Onboarding / Welcome Walkthrough (first launch OR replayed from Settings)
    if (state.showOnboarding) {
        OnboardingScreen(
            isRu = state.languageCode == "ru",
            isReplay = state.isOnboardingReplay,
            onSkipOrFinish = { vm.completeOnboarding() },
            onGrantAccessAndFinish = {
                vm.completeOnboarding()
                if (!vm.engine.hasAllFilesAccess()) {
                    launchAllFilesAccessRequest()
                }
            },
        )
        return
    }

    // First-launch All Files Access Onboarding Screen (fallback if needed later)
    if (state.showPermissionGate) {
        PermissionGateScreen(
            strings = s,
            onRequestAllFiles = { launchAllFilesAccessRequest() },
            onContinueSandbox = { vm.dismissPermissionGate() },
        )
        return
    }

    val primaryTabs = remember { listOf(MainTab.RECENT, MainTab.OVERVIEW, MainTab.PHOTOS, MainTab.FILES) }
    val initialPagerIdx = primaryTabs.indexOf(state.activeTab).coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = initialPagerIdx, pageCount = { primaryTabs.size })
    var isSearchOverlayOpen by remember { mutableStateOf(false) }

    // Keep ViewModel activeTab in sync when user swipes pager with finger
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val tab = primaryTabs[page]
            if (state.activeTab in primaryTabs && state.activeTab != tab) {
                vm.selectTab(tab)
            }
        }
    }

    // Smoothly scroll pager when activeTab changes programmatically (e.g. clicking a category or My Phone)
    LaunchedEffect(state.activeTab) {
        val idx = primaryTabs.indexOf(state.activeTab)
        if (idx >= 0 && pagerState.currentPage != idx) {
            pagerState.animateScrollToPage(idx, animationSpec = tween(320, easing = OretmMotionEasing))
        }
    }

    val isOnPrimaryTab = state.activeTab in primaryTabs
    val showFloatingNav = isOnPrimaryTab && !state.isMultiSelectActive && !isSearchOverlayOpen

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                strings = s,
                analytics = state.analytics,
                onMyFiles = { scope.launch { drawerState.close() }; vm.openMyFilesRoot() },
                onRecycleBin = { scope.launch { drawerState.close() }; vm.openRecycleBin() },
                onFavorites = { scope.launch { drawerState.close() }; vm.openFavorites() },
                onVault = { scope.launch { drawerState.close() }; vm.selectTab(MainTab.VAULT) },
                onSettings = { scope.launch { drawerState.close() }; vm.selectTab(MainTab.SETTINGS) },
                onEventLog = { scope.launch { drawerState.close() }; vm.showEventLog() },
                onCleanCache = { scope.launch { drawerState.close() }; vm.openCleanerScreen() },
            )
        },
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (showFloatingNav) 82.dp else 12.dp),
                )
            },
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // Primary Tabs use real 60 FPS GPU HorizontalPager with finger swipe + parallax fade!
                if (isOnPrimaryTab) {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        flingBehavior = PagerDefaults.flingBehavior(
                            state = pagerState,
                            snapPositionalThreshold = 0.3f,
                        ),
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = 1f - (pageOffset * 0.35f)
                                    val sc = 1f - (pageOffset * 0.03f)
                                    scaleX = sc
                                    scaleY = sc
                                },
                        ) {
                            when (primaryTabs[page]) {
                                MainTab.RECENT -> RecentScreen(
                                    state = state,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onFileClick = { vm.onFileTapped(it) },
                                    onFileLongClick = { vm.showItemActions(it) },
                                )
                                MainTab.OVERVIEW -> OverviewScreen(
                                    state = state,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onCategoryClick = { vm.openCategory(it) },
                                    onOpenDownloads = { vm.openCategory(FileCategory.DOWNLOADS) },
                                    onOpenFavorites = { vm.openFavorites() },
                                    onOpenMyPhone = { vm.openMyFilesRoot() },
                                    onSourceClick = { vm.openSource(it) },
                                    onOpenVault = { vm.selectTab(MainTab.VAULT) },
                                    onOpenSettings = { vm.selectTab(MainTab.SETTINGS) },
                                    onOpenCleaner = { vm.openCleanerScreen() },
                                    onOpenFtp = { vm.selectTab(MainTab.FTP) },
                                    onOpenTransfer = { vm.selectTab(MainTab.TRANSFER) },
                                    onOpenTrash = { vm.openRecycleBin() },
                                    onOpenStorage = { vm.selectTab(MainTab.STORAGE) },
                                    onOpenDuplicates = { vm.openDuplicatesScreen() },
                                    onOpenLargeFiles = { vm.openLargeFilesScreen() },
                                    onRequestAccess = { vm.reopenPermissionGate() },
                                )
                                MainTab.PHOTOS -> PhotosBackupScreen(
                                    state = state,
                                    hasMediaAccess = vm.engine.hasAnyMediaPermission() || vm.engine.hasAllFilesAccess(),
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onEnableBackup = { vm.runEncryptedPhotoBackup() },
                                    onImportPhoto = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                        )
                                    },
                                    onRequestMediaPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            mediaPermLauncher.launch(arrayOf(Manifest.permission.READ_MEDIA_IMAGES))
                                        } else {
                                            mediaPermLauncher.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE))
                                        }
                                    },
                                    onRefreshPhotos = { vm.refreshAll() },
                                    onPhotoClick = { vm.onFileTapped(it) },
                                    onPhotoLongClick = { vm.showItemActions(it) },
                                )
                                MainTab.FILES -> {
                                    if (state.explorerSettings.dualPaneMode) {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            BrowseScreen(
                                                state = state,
                                                activeRootPath = vm.activeRootPath,
                                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                                onNavigateUp = { vm.navigateUpDirectory() },
                                                onOpenDirectory = { vm.openDirectory(it) },
                                                onSearchQueryChange = { vm.updateSearchQuery(it) },
                                                onClearSearch = { vm.clearSearch() },
                                                onCategoryFilter = { vm.setSearchCategoryFilter(it) },
                                                onSizeFilter = { vm.setSearchSizeFilter(it) },
                                                onDateFilter = { vm.setSearchDateFilter(it) },
                                                onSortChange = { vm.setSortOption(it) },
                                                onSortDirectionChange = { vm.setSortAscending(it) },
                                                onViewModeChange = { vm.setViewMode(it) },
                                                onToggleShowHidden = { vm.setShowHiddenFiles(it) },
                                                onOpenCreatePicker = { vm.showCreatePicker() },
                                                onStartMultiSelect = { vm.startMultiSelectFirst() },
                                                onOpenCleaner = { vm.openCleanerScreen() },
                                                onOpenSettings = { vm.selectTab(MainTab.SETTINGS) },
                                                onOpenAbout = { vm.showAboutDialog() },
                                                onExitApp = { (context as? ComponentActivity)?.finish() },
                                                onPasteClipboard = { vm.pasteClipboardHere() },
                                                onCancelClipboard = { vm.clearClipboard() },
                                                onImportClick = { docPickerLauncher.launch(arrayOf("*/*")) },
                                                onFileClick = { vm.onFileTapped(it) },
                                                onFileLongClick = { vm.enterMultiSelect(it.path) },
                                                onFileMoreClick = { vm.showItemActions(it) },
                                                onInspectCurrentApk = { vm.inspectCurrentAppApk() },
                                                onEmptyTrash = { vm.emptyTrash() },
                                                onSelectAll = { vm.selectAll(it) },
                                                onMultiShare = { vm.shareSelectedFiles() },
                                                onMultiZip = { vm.requestCompress(state.selectedPaths.toList()) },
                                                onMultiCopy = { vm.copyToClipboard(state.selectedPaths.toList()) },
                                                onMultiCut = { vm.cutToClipboard(state.selectedPaths.toList()) },
                                                onMultiFavorite = { vm.favoriteSelectedFiles() },
                                                onMultiRename = {
                                                    val single = state.directoryItems.firstOrNull { it.path in state.selectedPaths }
                                                    if (single != null) vm.requestRename(single)
                                                },
                                                onMultiInfo = { vm.showMultiSelectionInfo() },
                                                onMultiMove = { vm.requestMove(state.selectedPaths.toList()) },
                                                onMultiBatchRename = { vm.requestBatchRename(state.selectedPaths.toList()) },
                                                onMultiDelete = { vm.requestDelete(state.selectedPaths.toList()) },
                                                onClearSelection = { vm.clearSelection() },
                                                modifier = Modifier.weight(1.35f),
                                            )
                                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            Column(
                                                modifier = Modifier
                                                    .weight(0.65f)
                                                    .fillMaxHeight()
                                                    .background(MaterialTheme.colorScheme.surface)
                                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = if (state.languageCode == "ru") "Быстрый доступ" else "Quick Pane",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 4.dp),
                                                )
                                                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    items(state.recentFiles.take(15), key = { "dp_${it.path}" }) { rf ->
                                                        Column(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable { vm.onFileTapped(rf) }
                                                                .padding(horizontal = 6.dp, vertical = 6.dp),
                                                        ) {
                                                            Text(
                                                                text = rf.name,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        BrowseScreen(
                                            state = state,
                                            activeRootPath = vm.activeRootPath,
                                            onOpenDrawer = { scope.launch { drawerState.open() } },
                                            onNavigateUp = { vm.navigateUpDirectory() },
                                            onOpenDirectory = { vm.openDirectory(it) },
                                            onSearchQueryChange = { vm.updateSearchQuery(it) },
                                            onClearSearch = { vm.clearSearch() },
                                            onCategoryFilter = { vm.setSearchCategoryFilter(it) },
                                            onSizeFilter = { vm.setSearchSizeFilter(it) },
                                            onDateFilter = { vm.setSearchDateFilter(it) },
                                            onSortChange = { vm.setSortOption(it) },
                                            onSortDirectionChange = { vm.setSortAscending(it) },
                                            onViewModeChange = { vm.setViewMode(it) },
                                            onToggleShowHidden = { vm.setShowHiddenFiles(it) },
                                            onOpenCreatePicker = { vm.showCreatePicker() },
                                            onStartMultiSelect = { vm.startMultiSelectFirst() },
                                            onOpenCleaner = { vm.openCleanerScreen() },
                                            onOpenSettings = { vm.selectTab(MainTab.SETTINGS) },
                                            onOpenAbout = { vm.showAboutDialog() },
                                            onExitApp = { (context as? ComponentActivity)?.finish() },
                                            onPasteClipboard = { vm.pasteClipboardHere() },
                                            onCancelClipboard = { vm.clearClipboard() },
                                            onImportClick = { docPickerLauncher.launch(arrayOf("*/*")) },
                                            onFileClick = { vm.onFileTapped(it) },
                                            onFileLongClick = { vm.enterMultiSelect(it.path) },
                                            onFileMoreClick = { vm.showItemActions(it) },
                                            onInspectCurrentApk = { vm.inspectCurrentAppApk() },
                                            onEmptyTrash = { vm.emptyTrash() },
                                            onSelectAll = { vm.selectAll(it) },
                                            onMultiShare = { vm.shareSelectedFiles() },
                                            onMultiZip = { vm.requestCompress(state.selectedPaths.toList()) },
                                            onMultiCopy = { vm.copyToClipboard(state.selectedPaths.toList()) },
                                            onMultiCut = { vm.cutToClipboard(state.selectedPaths.toList()) },
                                            onMultiFavorite = { vm.favoriteSelectedFiles() },
                                            onMultiRename = {
                                                val single = state.directoryItems.firstOrNull { it.path in state.selectedPaths }
                                                if (single != null) vm.requestRename(single)
                                            },
                                            onMultiInfo = { vm.showMultiSelectionInfo() },
                                            onMultiMove = { vm.requestMove(state.selectedPaths.toList()) },
                                            onMultiBatchRename = { vm.requestBatchRename(state.selectedPaths.toList()) },
                                            onMultiDelete = { vm.requestDelete(state.selectedPaths.toList()) },
                                            onClearSelection = { vm.clearSelection() },
                                        )
                                    }
                                }
                                else -> Unit
                            }
                        }
                    }
                } else {
                    AnimatedContent(
                        targetState = state.activeTab,
                        transitionSpec = {
                            (fadeIn(tween(240, easing = OretmMotionEasing)) +
                                slideInHorizontally(tween(260, easing = OretmMotionEasing)) { it / 12 })
                                .togetherWith(
                                    fadeOut(tween(180, easing = OretmMotionEasing)) +
                                        slideOutHorizontally(tween(220, easing = OretmMotionEasing)) { -it / 14 }
                                )
                        },
                        label = "secondary_tab_nav",
                        modifier = Modifier.fillMaxSize(),
                    ) { tab ->
                        when (tab) {
                            MainTab.VAULT -> VaultScreen(
                                state = state,
                                onSetupPin = { vm.setVaultPinAndUnlock(it) },
                                onVerifyPin = { vm.verifyVaultPin(it) },
                                onLockVault = { vm.lockVault() },
                                onChangePin = { vm.showChangePin() },
                                onFileClick = { vm.onFileTapped(it) },
                                onFileLongClick = { vm.showItemActions(it) },
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onBack = { vm.selectTab(state.defaultTab) },
                                onToggleAppLock = { vm.setAppLockEnabled(it) },
                                onToggleBiometric = { vm.setBiometricEnabled(it) },
                                onToggleVaultE2e = { vm.setVaultE2eEnabled(it) },
                                onToggleHideIp = { vm.setHideIpEnabled(it) },
                                onToggleMetadataStrip = { vm.setMetadataStripEnabled(it) },
                                onToggleHideSystemFiles = { vm.setHideSystemFiles(it) },
                                onToggleHideAlbums = { vm.setHideAlbumsScreenshots(it) },
                                onToggleShowHidden = { vm.setShowHiddenFiles(it) },
                                onTogglePrivacyConsent = { vm.setPrivacyConsentAccepted(it) },
                                onToggleTelemetry = { vm.setTelemetryEnabled(it) },
                                onToggleCrashReports = { vm.setCrashReportsEnabled(it) },
                                onSelectTheme = { vm.setThemeMode(it) },
                                onSelectFolderStyle = { vm.setFolderStyle(it) },
                                onSelectAccent = { vm.setAccentOption(it) },
                                onSetCustomAccent = { vm.setCustomAccentArgb(it) },
                                onSetCustomBg = { vm.setCustomBgArgb(it) },
                                onSelectDefaultTab = { vm.setDefaultTab(it) },
                                onSelectFontScale = { vm.setFontScale(it) },
                                onSelectSortOption = { vm.setSortOption(it) },
                                onToggleSortAscending = { vm.setSortAscending(it) },
                                onUpdateExplorer = { vm.updateExplorerSettings(it) },
                                onSelectLanguage = { vm.setLanguage(it) },
                                onCleanJunk = { vm.cleanJunkAndCache() },
                                onShowEventLog = { vm.showEventLog() },
                                onOpenVaultPinSetup = { vm.showChangePin() },
                                onReplayOnboarding = { vm.replayOnboarding() },
                                onOpenAbout = { vm.selectTab(MainTab.ABOUT) },
                                onOpenDeveloperMenu = { vm.selectTab(MainTab.DEVELOPER) },
                            )
                            MainTab.FTP -> {
                                val ftpSt by vm.ftpState.collectAsStateWithLifecycle()
                                FtpServerScreen(
                                    ftpState = ftpSt,
                                    onBack = { vm.selectTab(MainTab.OVERVIEW) },
                                    onToggleServer = { vm.toggleFpsServer(it) },
                                    onCopied = { vm.notifyMessage(it) },
                                )
                            }
                            MainTab.TRANSFER -> FileTransferScreen(
                                recentFiles = state.recentFiles,
                                localIpAddress = vm.localWifiIpAddress,
                                onBack = { vm.selectTab(MainTab.OVERVIEW) },
                                onShareFile = { vm.shareItem(it) },
                                onPickSystemFile = { docPickerLauncher.launch(arrayOf("*/*")) },
                                onCopied = { vm.notifyMessage(it) },
                            )
                            MainTab.STORAGE -> StorageAnalyticsScreen(
                                analytics = state.analytics,
                                simulateDiskFull99 = state.developerSettings.simulateDiskFull99,
                                onBack = { vm.selectTab(MainTab.OVERVIEW) },
                                onCategoryClick = { vm.openCategory(it) },
                                onOpenCleaner = { vm.openCleanerScreen() },
                            )
                            MainTab.DUPLICATES -> DuplicateFinderScreen(
                                groups = state.duplicateGroups,
                                isScanning = state.isScanningDuplicates,
                                onBack = { vm.selectTab(MainTab.OVERVIEW) },
                                onRescan = { vm.scanDuplicates() },
                                onDeleteAllCopies = { vm.deleteAllDuplicateCopies() },
                                onDeleteSingleFile = { vm.deleteSingleUtilityFile(it, refreshDuplicates = true) },
                                onOpenFile = { vm.onFileTapped(it) },
                            )
                            MainTab.LARGE_FILES -> LargeFilesScreen(
                                files = state.largeFiles,
                                thresholdMb = state.largeFilesThresholdMb,
                                isScanning = state.isScanningLargeFiles,
                                onBack = { vm.selectTab(MainTab.OVERVIEW) },
                                onSelectThreshold = { vm.scanLargeFiles(it) },
                                onOpenFile = { vm.onFileTapped(it) },
                                onDeleteFile = { vm.deleteSingleUtilityFile(it, refreshLarge = true) },
                            )
                            MainTab.ABOUT -> AboutScreen(
                                developerUnlocked = state.developerUnlocked,
                                onBack = { vm.selectTab(MainTab.SETTINGS) },
                                onUnlockDeveloper = { vm.unlockDeveloperMode() },
                                onOpenDeveloperMenu = { vm.selectTab(MainTab.DEVELOPER) },
                            )
                            MainTab.DEVELOPER -> DeveloperScreen(
                                devSettings = state.developerSettings,
                                hasAllFilesAccess = vm.engine.hasAllFilesAccess(),
                                simulatedFillBytes = state.simulatedFillBytes,
                                benchmarkResult = state.benchmarkResult,
                                diskBenchmark = state.diskBenchmark,
                                compressionBenchmark = state.compressionBenchmark,
                                checksumReport = state.checksumReport,
                                partitionProbe = state.partitionProbe,
                                recentFiles = state.recentFiles,
                                rawConfigJson = state.rawConfigJson,
                                isBenchmarking = state.isBenchmarking,
                                eventLogs = state.eventLogs,
                                onBack = { vm.selectTab(MainTab.SETTINGS) },
                                onUpdateDev = { vm.updateDeveloperSettings(it) },
                                onSimulateFill = { vm.simulateMemoryFill(it) },
                                onGenerateSmallFiles = { vm.generateSmallFilesBatch(50) },
                                onClearSimulatedFill = { vm.clearSimulatedFill() },
                                onRunDiskBenchmark = { vm.runDiskBenchmark() },
                                onRunCryptoBenchmark = { vm.runCryptoBenchmark() },
                                onRunCompressionBenchmark = { vm.runCompressionBenchmark() },
                                onProbePartitions = { vm.probeSystemPartitions() },
                                onComputeChecksums = { vm.computeFileChecksums(it) },
                                onRequestAllFilesAccess = { launchAllFilesAccessRequest() },
                                onExportLogsTxt = { vm.exportLogsToTxt() },
                                onClearLogs = { vm.clearEventLogs() },
                                onLoadRawJson = { vm.loadRawConfigJson() },
                                onSaveRawJson = { vm.saveRawConfigJson(it) },
                                onResetOnboarding = { vm.resetOnboarding() },
                                onResetDevSettings = { vm.resetDeveloperSettings() },
                            )
                            else -> Unit
                        }
                    }
                }

                // Floating Pill Navigation Bar with live continuous Touch Drag Tracking
                if (showFloatingNav && !state.showCleanerScreen) {
                    FloatingPillNavigation(
                        activeTab = primaryTabs[pagerState.currentPage],
                        pagerPositionProvider = {
                            (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                .coerceIn(0f, (primaryTabs.size - 1).toFloat())
                        },
                        strings = s,
                        onSelectTab = { tab ->
                            val idx = primaryTabs.indexOf(tab)
                            if (idx >= 0) {
                                scope.launch {
                                    pagerState.animateScrollToPage(idx, animationSpec = tween(320, easing = OretmMotionEasing))
                                }
                            }
                            vm.selectTab(tab)
                        },
                        onSearchClick = { isSearchOverlayOpen = true },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }

                // Full-screen Morphing Search Overlay with staggered cascading tags
                SearchOverlayScreen(
                    visible = isSearchOverlayOpen,
                    state = state,
                    onClose = {
                        isSearchOverlayOpen = false
                        vm.clearSearch()
                    },
                    onQueryChange = { vm.updateSearchQuery(it) },
                    onPickCategory = { cat ->
                        isSearchOverlayOpen = false
                        vm.openCategory(cat)
                    },
                    onPickSource = { src ->
                        isSearchOverlayOpen = false
                        vm.openSource(src)
                    },
                    onPickTrash = {
                        isSearchOverlayOpen = false
                        vm.openRecycleBin()
                    },
                    onPickMyFiles = {
                        isSearchOverlayOpen = false
                        vm.openMyFilesRoot()
                    },
                    onFileClick = { item ->
                        vm.onFileTapped(item)
                    },
                    onFileLongClick = { item ->
                        vm.showItemActions(item)
                    },
                )
                // Animated Deep Junk Cleaner Screen (Xiaomi Security style)
                CleanerScreen(
                    visible = state.showCleanerScreen,
                    state = state,
                    ramUsedBytes = state.ramUsedBytes,
                    ramTotalBytes = state.ramTotalBytes,
                    onClose = { vm.closeCleanerScreen() },
                    onRescan = { vm.startDeepCleanScan() },
                    onToggleCategory = { vm.toggleCleanCategory(it) },
                    onCleanSelected = { vm.runDeepClean() },
                    onOpenSettings = { vm.selectTab(MainTab.SETTINGS) },
                )

                // Layout Bounds Inspector wireframe overlay
                if (state.developerSettings.layoutBoundsOverlay) {
                    LayoutBoundsOverlay(modifier = Modifier.fillMaxSize())
                }

                // Live Real-Time FPS & CPU/RAM HUD Overlays (unlocked via Developer Options!)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 12.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (state.fpsOverlayEnabled || state.developerSettings.fpsOverlay) {
                        FpsOverlayHud()
                    }
                    if (state.developerSettings.cpuRamOverlay) {
                        CpuRamGraphHud()
                    }
                }
            }
        }
    }

    val isRu = state.languageCode == "ru"

    // --- ZArchiver Long-Press Quick Action Sheet (Folder / File distinct) ---
    state.actionTargetItem?.let { target ->
        FileActionBottomSheet(
            item = target,
            strings = s,
            isRu = isRu,
            onDismiss = { vm.dismissItemActions() },
            onCompressQuickZip = { vm.compressQuickZip(target) },
            onCompressOptions = { vm.requestCompress(listOf(target.path)) },
            onExtractZip = { vm.dismissItemActions(); vm.extractZipArchive(target.path) },
            onCopy = { vm.copyToClipboard(listOf(target.path)) },
            onCut = { vm.cutToClipboard(listOf(target.path)) },
            onRename = { vm.requestRename(target) },
            onMove = { vm.requestMove(listOf(target.path)) },
            onInfo = { vm.showFileInfo(target) },
            onToggleFavorite = { vm.toggleFavorite(target) },
            onRestoreFromTrash = { vm.restoreFromTrash(target) },
            onSendToAi = { vm.sendToOretmAi(target) },
            onOpenInBrowser = { vm.openInOretmBrowser(target) },
            onToggleVault = { if (target.isInVault) vm.restoreFromVault(target) else vm.moveItemToVault(target) },
            onShare = { vm.shareItem(target) },
            onSelect = { vm.dismissItemActions(); vm.toggleSelection(target.path) },
            onDelete = { vm.requestDelete(listOf(target.path)) },
        )
    }

    // --- Dialogs ---
    state.showRenameDialogFor?.let { item ->
        TextInputDialog(s.renameTitle, item.name, s.save, s.cancel, { vm.confirmRename(item, it) }, { vm.dismissRename() })
    }
    if (state.showZipDialogFor.isNotEmpty()) {
        val initName = if (state.showZipDialogFor.size == 1) {
            state.showZipDialogFor.first().substringAfterLast('/').substringBeforeLast('.')
        } else "ORETM_Bundle"
        CompressOptionsDialog(
            initialName = initName,
            isRu = isRu,
            confirmLabel = s.create,
            cancelLabel = s.cancel,
            onConfirm = { name, pw -> vm.confirmCompress(name, pw) },
            onDismiss = { vm.dismissCompress() },
        )
    }
    if (state.showBatchRenameFor.isNotEmpty()) {
        BatchRenameDialog(
            sampleNames = state.showBatchRenameFor.map { it.substringAfterLast('/') },
            isRu = isRu,
            onConfirm = { prefix, startIndex, padWidth -> vm.confirmBatchRename(prefix, startIndex, padWidth) },
            onDismiss = { vm.dismissBatchRename() },
        )
    }
    state.fileInfoReport?.let { info ->
        FileInfoDialog(
            info = info,
            isRu = isRu,
            closeLabel = s.close,
            onDismiss = { vm.dismissFileInfo() },
        )
    }
    if (state.showCreatePickerDialog) {
        CreatePickerDialog(
            isRu = isRu,
            cancelLabel = s.cancel,
            onNewFolder = { vm.showNewFolderDialog() },
            onNewFile = { vm.showNewNoteDialog() },
            onNewArchive = { vm.createArchiveOfCurrentFolder() },
            onDismiss = { vm.dismissCreatePicker() },
        )
    }
    if (state.showAboutDialog) {
        AboutDialog(
            isRu = isRu,
            closeLabel = s.close,
            onDismiss = { vm.dismissAboutDialog() },
        )
    }
    if (state.showMoveDialogFor.isNotEmpty()) {
        MoveDestinationDialog(s.moveTitle, state.allFoldersForMove, s.cancel, { vm.confirmMove(it) }, { vm.dismissMove() })
    }
    if (state.showDeleteConfirmFor.isNotEmpty()) {
        ConfirmDeleteDialog(s.deleteConfirmTitle, s.deleteConfirmMsg, s.actionDelete, s.cancel, { vm.confirmDelete() }, { vm.dismissDelete() })
    }
    if (state.showNewFolderDialog) {
        TextInputDialog(s.newFolder, "", s.create, s.cancel, { vm.createFolder(it) }, { vm.dismissNewFolderDialog() })
    }
    if (state.showNewNoteDialog) {
        NewNoteDialog(s.newNote, s.save, s.cancel, { n, c -> vm.createTextFile(n, c) }, { vm.dismissNewNoteDialog() })
    }
    if (state.showEventLogDialog) {
        EventLogDialog(
            title = s.eventLogTitle,
            logs = state.eventLogs,
            emptyText = s.eventLogEmpty,
            clearLabel = s.eventLogClear,
            closeLabel = s.close,
            onClear = { vm.clearEventLogs() },
            onDismiss = { vm.dismissEventLog() },
        )
    }
    if (state.showChangePinDialog) {
        Dialog(
            onDismissRequest = { vm.dismissChangePin() },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                VaultPinGate(
                    isSettingUp = true,
                    title = s.vaultChangePin,
                    subtitle = s.vaultSetPin,
                    confirmPrompt = s.vaultConfirmPin,
                    wrongPinText = s.vaultWrongPin,
                    mismatchText = s.vaultPinMismatch,
                    onPinConfirmed = { vm.setVaultPinAndUnlock(it) },
                    onVerifyPin = { false },
                )
            }
        }
    }
    state.previewTarget?.let { target ->
        PreviewModalHost(
            target = target,
            strings = s,
            onClose = { vm.closePreview() },
            onShare = { vm.shareItem(it) },
            onExtractZip = { vm.extractZipArchive(it) },
            onCopiedToast = { vm.notifyMessage(s.copied) },
            onSaveEditedImage = { path, rot, br, ct, filter, ratio ->
                vm.saveEditedImage(path, rot, br, ct, filter, ratio)
            },
            onCaptureVideoFrame = { path, posMs -> vm.captureVideoFrame(path, posMs) },
            onSaveTextFile = { path, content -> vm.saveEditedTextFile(path, content) },
            onNotify = { vm.notifyMessage(it) },
        )
    }
}
