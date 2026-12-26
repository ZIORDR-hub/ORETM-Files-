package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CleanCategoryId
import com.example.data.ClipboardState
import com.example.data.CompressionBenchmarkResult
import com.example.data.CryptoBenchmarkResult
import com.example.data.DateFilter
import com.example.data.DeepCleanScanResult
import com.example.data.DeveloperSettings
import com.example.data.DiskBenchmarkResult
import com.example.data.DuplicateGroup
import com.example.data.ExplorerSettings
import com.example.data.FileCategory
import com.example.data.FileChecksumReport
import com.example.data.FileEngine
import com.example.data.FileInfoReport
import com.example.data.FileItem
import com.example.data.FtpServerManager
import com.example.data.FtpServerState
import com.example.data.LogSeverity
import com.example.data.MainTab
import com.example.data.PreferencesRepository
import com.example.data.PreviewTarget
import com.example.data.SearchFilters
import com.example.data.SizeFilter
import com.example.data.SortOption
import com.example.data.SourceType
import com.example.data.StorageAnalytics
import com.example.data.ViewMode
import com.example.data.formatBytes
import com.example.data.isAudioExtension
import com.example.data.isImageExtension
import com.example.data.isTextExtension
import com.example.data.isVideoExtension
import com.example.i18n.AppStrings
import com.example.i18n.stringsForLanguage
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.FolderIconStyle
import com.example.ui.theme.FontScaleOption
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class OretmUiState(
    val isLoading: Boolean = true,
    val isCleaning: Boolean = false,
    val isBackingUpPhotos: Boolean = false,
    val showPermissionGate: Boolean = false,
    val showOnboarding: Boolean = false,
    val isOnboardingReplay: Boolean = false,
    val activeTab: MainTab = MainTab.OVERVIEW,
    val defaultTab: MainTab = MainTab.OVERVIEW,
    val languageCode: String = "ru",
    val themeMode: AppThemeMode = AppThemeMode.PROTON_PURPLE,
    val folderIconStyle: FolderIconStyle = FolderIconStyle.CLASSIC_YELLOW,
    val accentOption: AccentColorOption = AccentColorOption.PROTON_PURPLE,
    val customAccentArgb: Long? = null,
    val customBgArgb: Long? = null,
    val fontScale: FontScaleOption = FontScaleOption.NORMAL,
    val sortOption: SortOption = SortOption.DATE_DESC,
    val sortAscending: Boolean = false,
    val viewMode: ViewMode = ViewMode.COMPACT,
    val showHiddenFiles: Boolean = false,
    val hideSystemFiles: Boolean = false,
    val hideAlbumsScreenshots: Boolean = false,
    val privacyConsentAccepted: Boolean = true,
    val developerUnlocked: Boolean = false,
    val fpsOverlayEnabled: Boolean = false,
    val explorerSettings: ExplorerSettings = ExplorerSettings(),
    val developerSettings: DeveloperSettings = DeveloperSettings(),
    val simulatedFillBytes: Long = 0L,
    val benchmarkResult: CryptoBenchmarkResult? = null,
    val diskBenchmark: DiskBenchmarkResult? = null,
    val compressionBenchmark: CompressionBenchmarkResult? = null,
    val checksumReport: FileChecksumReport? = null,
    val partitionProbe: List<Pair<String, String>> = emptyList(),
    val rawConfigJson: String = "",
    val isBenchmarking: Boolean = false,
    val isGridView: Boolean = false,
    val clipboard: ClipboardState? = null,
    val isScanningClean: Boolean = false,
    val deepCleanScan: DeepCleanScanResult? = null,
    val ramUsedBytes: Long = 0L,
    val ramTotalBytes: Long = 0L,
    val showCleanerScreen: Boolean = false,
    val showAboutDialog: Boolean = false,
    val showCreatePickerDialog: Boolean = false,
    val fileInfoReport: FileInfoReport? = null,
    val appLockEnabled: Boolean = false,
    val isAppLockedNow: Boolean = false,
    val biometricEnabled: Boolean = true,
    val vaultE2eEnabled: Boolean = true,
    val hideIpEnabled: Boolean = true,
    val metadataStripEnabled: Boolean = true,
    val telemetryEnabled: Boolean = false,
    val crashReportsEnabled: Boolean = false,
    val photoBackupEnabled: Boolean = false,
    val encryptedBackupCount: Int = 0,
    val favorites: Set<String> = emptySet(),
    val eventLogs: List<String> = emptyList(),
    val analytics: StorageAnalytics? = null,
    val currentDirPath: String = "",
    val activeCategory: FileCategory? = null,
    val activeSource: SourceType? = null,
    val isViewingFavorites: Boolean = false,
    val isViewingTrash: Boolean = false,
    val directoryItems: List<FileItem> = emptyList(),
    val recentFiles: List<FileItem> = emptyList(),
    val photoItems: List<FileItem> = emptyList(),
    val searchFilters: SearchFilters = SearchFilters(),
    val isSearchActive: Boolean = false,
    val searchResults: List<FileItem> = emptyList(),
    val selectedPaths: Set<String> = emptySet(),
    val vaultHasPin: Boolean = false,
    val isVaultUnlocked: Boolean = false,
    val vaultItems: List<FileItem> = emptyList(),
    val previewTarget: PreviewTarget? = null,
    val actionTargetItem: FileItem? = null,
    val allFoldersForMove: List<FileItem> = emptyList(),
    val showMoveDialogFor: List<String> = emptyList(),
    val showRenameDialogFor: FileItem? = null,
    val showZipDialogFor: List<String> = emptyList(),
    val showDeleteConfirmFor: List<String> = emptyList(),
    val showNewFolderDialog: Boolean = false,
    val showNewNoteDialog: Boolean = false,
    val showChangePinDialog: Boolean = false,
    val showEventLogDialog: Boolean = false,
    val duplicateGroups: List<DuplicateGroup> = emptyList(),
    val isScanningDuplicates: Boolean = false,
    val largeFiles: List<FileItem> = emptyList(),
    val largeFilesThresholdMb: Int = 50,
    val isScanningLargeFiles: Boolean = false,
    val showBatchRenameFor: List<String> = emptyList(),
) {
    val strings: AppStrings get() = stringsForLanguage(languageCode)
    val isMultiSelectActive: Boolean get() = selectedPaths.isNotEmpty()
}

class OretmViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesRepository(application)
    val engine = FileEngine(application)
    val ftpServer = FtpServerManager { engine.activeRoot }
    val ftpState: StateFlow<FtpServerState> get() = ftpServer.state

    private val _state = MutableStateFlow(OretmUiState())
    val state: StateFlow<OretmUiState> = _state.asStateFlow()

    private val _toast = MutableSharedFlow<String>()
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    val activeRootPath: String get() = engine.activeRoot.absolutePath

    init {
        viewModelScope.launch {
            // Collect reactive settings
            launch { prefs.languageCode.collect { v -> _state.update { it.copy(languageCode = v) } } }
            launch { prefs.themeMode.collect { v -> _state.update { it.copy(themeMode = v) } } }
            launch { prefs.folderStyle.collect { v -> _state.update { it.copy(folderIconStyle = v) } } }
            launch { prefs.accentOption.collect { v -> _state.update { it.copy(accentOption = v) } } }
            launch { prefs.fontScale.collect { v -> _state.update { it.copy(fontScale = v) } } }
            launch { prefs.defaultTab.collect { v -> _state.update { it.copy(defaultTab = v) } } }
            launch { prefs.sortOption.collect { v -> _state.update { it.copy(sortOption = v) } } }
            launch { prefs.sortAscending.collect { v -> _state.update { it.copy(sortAscending = v) } } }
            launch { prefs.viewMode.collect { v -> _state.update { it.copy(viewMode = v, isGridView = v == ViewMode.GRID) } } }
            launch { prefs.showHiddenFiles.collect { v -> _state.update { it.copy(showHiddenFiles = v) } } }
            launch { prefs.isGridView.collect { v -> _state.update { it.copy(isGridView = v) } } }
            launch { prefs.hasVaultPin.collect { v -> _state.update { it.copy(vaultHasPin = v) } } }
            launch { prefs.appLockEnabled.collect { v -> _state.update { it.copy(appLockEnabled = v) } } }
            launch { prefs.biometricEnabled.collect { v -> _state.update { it.copy(biometricEnabled = v) } } }
            launch { prefs.vaultE2eEnabled.collect { v -> _state.update { it.copy(vaultE2eEnabled = v) } } }
            launch { prefs.hideIpEnabled.collect { v -> _state.update { it.copy(hideIpEnabled = v) } } }
            launch { prefs.metadataStripEnabled.collect { v -> _state.update { it.copy(metadataStripEnabled = v) } } }
            launch { prefs.telemetryEnabled.collect { v -> _state.update { it.copy(telemetryEnabled = v) } } }
            launch { prefs.crashReportsEnabled.collect { v -> _state.update { it.copy(crashReportsEnabled = v) } } }
            launch { prefs.photoBackupEnabled.collect { v -> _state.update { it.copy(photoBackupEnabled = v) } } }
            launch { prefs.favorites.collect { v -> _state.update { it.copy(favorites = v) } } }
            launch { prefs.eventLogs.collect { v -> _state.update { it.copy(eventLogs = v) } } }
            launch { prefs.customAccentArgb.collect { v -> _state.update { it.copy(customAccentArgb = v) } } }
            launch { prefs.customBgArgb.collect { v -> _state.update { it.copy(customBgArgb = v) } } }
            launch { prefs.hideSystemFiles.collect { v -> _state.update { it.copy(hideSystemFiles = v) } } }
            launch { prefs.hideAlbumsScreenshots.collect { v -> _state.update { it.copy(hideAlbumsScreenshots = v) } } }
            launch { prefs.privacyConsentAccepted.collect { v -> _state.update { it.copy(privacyConsentAccepted = v) } } }
            launch { prefs.developerUnlocked.collect { v -> _state.update { it.copy(developerUnlocked = v) } } }
            launch { prefs.fpsOverlayEnabled.collect { v -> _state.update { it.copy(fpsOverlayEnabled = v) } } }
            launch { prefs.explorerSettings.collect { v -> _state.update { it.copy(explorerSettings = v) } } }
            launch { prefs.developerSettings.collect { v -> _state.update { it.copy(developerSettings = v, fpsOverlayEnabled = v.fpsOverlay) } } }

            engine.ensureWorkspaceSeeded(prefs)

            val initialTab = prefs.defaultTab.first()
            val lockOn = prefs.appLockEnabled.first() && prefs.hasVaultPin.first()
            val onboardingDone = prefs.onboardingCompleted.first()
            val promptShown = prefs.permissionPromptShown.first()
            val needsGate = onboardingDone && !promptShown && !engine.hasAllFilesAccess()

            _state.update {
                it.copy(
                    activeTab = initialTab,
                    isAppLockedNow = lockOn,
                    showOnboarding = !onboardingDone,
                    isOnboardingReplay = false,
                    showPermissionGate = needsGate,
                    currentDirPath = engine.activeRoot.absolutePath,
                )
            }
            refreshAll()
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefs.setOnboardingCompleted(true)
            prefs.setPermissionPromptShown(true)
            _state.update {
                it.copy(
                    showOnboarding = false,
                    isOnboardingReplay = false,
                    showPermissionGate = false,
                    currentDirPath = engine.activeRoot.absolutePath,
                )
            }
            refreshAll()
        }
    }

    fun replayOnboarding() {
        _state.update { it.copy(showOnboarding = true, isOnboardingReplay = true) }
    }

    fun onPermissionResult() {
        viewModelScope.launch {
            prefs.setPermissionPromptShown(true)
            val granted = engine.hasAllFilesAccess()
            prefs.appendEventLog(if (granted) "All files access granted" else "Continuing in workspace mode")
            _state.update {
                it.copy(
                    showPermissionGate = false,
                    currentDirPath = engine.activeRoot.absolutePath,
                )
            }
            refreshAll()
        }
    }

    fun dismissPermissionGate() {
        viewModelScope.launch {
            prefs.setPermissionPromptShown(true)
            _state.update { it.copy(showPermissionGate = false) }
            refreshAll()
        }
    }

    fun reopenPermissionGate() {
        _state.update { it.copy(showPermissionGate = true) }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val s = _state.value
            val favs = s.favorites
            val analytics = engine.getStorageAnalytics()
            val recent = engine.getFilesForCategory(FileCategory.RECENT, SortOption.DATE_DESC, favs).take(30)
            val photos = engine.getFilesForCategory(FileCategory.IMAGES, SortOption.DATE_DESC, favs).take(60)
            val encCount = engine.getEncryptedBackupCount()
            val currentItems = when {
                s.isViewingTrash -> engine.listTrashFiles(s.sortOption, s.sortAscending)
                s.isViewingFavorites -> engine.getFavoriteFiles(favs, s.sortOption)
                s.activeSource != null -> engine.getFilesForSource(s.activeSource, s.sortOption, favs)
                s.activeCategory != null -> engine.getFilesForCategory(s.activeCategory, s.sortOption, favs, s.sortAscending, s.showHiddenFiles)
                else -> engine.listDirectory(
                    dirPath = s.currentDirPath.ifEmpty { engine.activeRoot.absolutePath },
                    sort = s.sortOption,
                    ascending = s.sortAscending,
                    showHidden = s.showHiddenFiles,
                    favorites = favs,
                    hideSystemFiles = s.hideSystemFiles,
                    hideAlbumsScreenshots = s.hideAlbumsScreenshots,
                    showHiddenSystemFiles = s.developerSettings.showHiddenSystemFiles,
                )
            }
            val simBytes = engine.getSimulatedFillBytes()
            val vaultFiles = if (s.isVaultUnlocked) engine.listVaultFiles(s.sortOption, s.sortAscending) else emptyList()
            val searchRes = if (s.isSearchActive) {
                engine.searchFiles(s.searchFilters, s.sortOption, favs, s.sortAscending, s.showHiddenFiles)
            } else emptyList()

            _state.update {
                it.copy(
                    isLoading = false,
                    analytics = analytics,
                    recentFiles = recent,
                    photoItems = photos,
                    encryptedBackupCount = encCount,
                    directoryItems = currentItems,
                    vaultItems = vaultFiles,
                    searchResults = searchRes,
                    simulatedFillBytes = simBytes,
                )
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _state.update { it.copy(activeTab = tab, selectedPaths = emptySet()) }
        if (tab == MainTab.FILES && _state.value.currentDirPath.isEmpty()) {
            _state.update { it.copy(currentDirPath = engine.activeRoot.absolutePath) }
        }
        refreshAll()
    }

    fun openMyFilesRoot() {
        _state.update {
            it.copy(
                activeTab = MainTab.FILES,
                currentDirPath = engine.activeRoot.absolutePath,
                activeCategory = null,
                activeSource = null,
                isViewingFavorites = false,
                isViewingTrash = false,
                isSearchActive = false,
                selectedPaths = emptySet(),
            )
        }
        refreshAll()
    }

    fun openCategory(category: FileCategory) {
        _state.update {
            it.copy(
                activeTab = MainTab.FILES,
                activeCategory = category,
                activeSource = null,
                isViewingFavorites = false,
                isViewingTrash = false,
                isSearchActive = false,
                selectedPaths = emptySet(),
            )
        }
        refreshAll()
    }

    fun openSource(source: SourceType) {
        _state.update {
            it.copy(
                activeTab = MainTab.FILES,
                activeSource = source,
                activeCategory = null,
                isViewingFavorites = false,
                isViewingTrash = false,
                isSearchActive = false,
                selectedPaths = emptySet(),
            )
        }
        refreshAll()
    }

    fun openFavorites() {
        _state.update {
            it.copy(
                activeTab = MainTab.FILES,
                isViewingFavorites = true,
                isViewingTrash = false,
                activeCategory = null,
                activeSource = null,
                isSearchActive = false,
                selectedPaths = emptySet(),
            )
        }
        refreshAll()
    }

    fun openRecycleBin() {
        _state.update {
            it.copy(
                activeTab = MainTab.FILES,
                isViewingTrash = true,
                isViewingFavorites = false,
                activeCategory = null,
                activeSource = null,
                isSearchActive = false,
                selectedPaths = emptySet(),
            )
        }
        refreshAll()
    }

    fun openDirectory(path: String) {
        if (File(path).name == ".\$recycle_bin\$") {
            openRecycleBin()
            return
        }
        _state.update {
            it.copy(
                activeTab = MainTab.FILES,
                activeCategory = null,
                activeSource = null,
                isViewingFavorites = false,
                isViewingTrash = false,
                currentDirPath = path,
                isSearchActive = false,
                selectedPaths = emptySet(),
            )
        }
        refreshAll()
    }

    fun navigateUpDirectory(): Boolean {
        val s = _state.value
        if (s.isMultiSelectActive) { _state.update { it.copy(selectedPaths = emptySet()) }; return true }
        if (s.isSearchActive) { clearSearch(); return true }
        if (s.activeCategory != null || s.activeSource != null || s.isViewingFavorites || s.isViewingTrash) {
            openMyFilesRoot(); return true
        }
        val current = File(s.currentDirPath)
        val root = engine.activeRoot
        if (current.canonicalPath != root.canonicalPath && current.parentFile != null) {
            openDirectory(current.parentFile!!.absolutePath); return true
        }
        return false
    }

    fun activateSearch() {
        _state.update { it.copy(activeTab = MainTab.FILES, isSearchActive = true) }
        runSearch(_state.value.searchFilters)
    }

    fun updateSearchQuery(q: String) {
        val next = _state.value.searchFilters.copy(query = q)
        _state.update { it.copy(searchFilters = next, isSearchActive = true) }
        runSearch(next)
    }

    fun setSearchCategoryFilter(c: FileCategory?) {
        val next = _state.value.searchFilters.copy(category = c)
        _state.update { it.copy(searchFilters = next, isSearchActive = true) }
        runSearch(next)
    }

    fun setSearchSizeFilter(sf: SizeFilter) {
        val next = _state.value.searchFilters.copy(sizeFilter = sf)
        _state.update { it.copy(searchFilters = next, isSearchActive = true) }
        runSearch(next)
    }

    fun setSearchDateFilter(df: DateFilter) {
        val next = _state.value.searchFilters.copy(dateFilter = df)
        _state.update { it.copy(searchFilters = next, isSearchActive = true) }
        runSearch(next)
    }

    fun clearSearch() {
        _state.update { it.copy(searchFilters = SearchFilters(), isSearchActive = false, searchResults = emptyList()) }
    }

    private fun runSearch(filters: SearchFilters) {
        viewModelScope.launch {
            val res = engine.searchFiles(filters, _state.value.sortOption, _state.value.favorites)
            _state.update { it.copy(searchResults = res) }
        }
    }

    // --- Encrypted Photo Backup (AES-256-GCM) ---

    fun runEncryptedPhotoBackup() {
        if (_state.value.isBackingUpPhotos) return
        viewModelScope.launch {
            _state.update { it.copy(isBackingUpPhotos = true) }
            val key = prefs.getOrCreateBackupKey()
            engine.backupPhotosEncrypted(key)
                .onSuccess { count ->
                    prefs.setPhotoBackupEnabled(true)
                    val totalEnc = engine.getEncryptedBackupCount()
                    prefs.appendEventLog("E2E photo backup: +$count encrypted (total $totalEnc)")
                    emitToast(String.format(_state.value.strings.backupCountLabel, totalEnc))
                    _state.update { it.copy(encryptedBackupCount = totalEnc, photoBackupEnabled = true) }
                }
                .onFailure {
                    emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: ""))
                }
            _state.update { it.copy(isBackingUpPhotos = false) }
        }
    }

    // --- Preferences Setters ---
    fun setLanguage(code: String) { viewModelScope.launch { prefs.setLanguage(code); prefs.appendEventLog("Language -> $code") } }
    fun setThemeMode(mode: AppThemeMode) { viewModelScope.launch { prefs.setThemeMode(mode); prefs.appendEventLog("Theme -> ${mode.id}") } }
    fun setFolderStyle(style: FolderIconStyle) { viewModelScope.launch { prefs.setFolderStyle(style) } }
    fun setAccentOption(opt: AccentColorOption) { viewModelScope.launch { prefs.setAccentOption(opt) } }
    fun setFontScale(opt: FontScaleOption) { viewModelScope.launch { prefs.setFontScale(opt) } }
    fun setDefaultTab(tab: MainTab) { viewModelScope.launch { prefs.setDefaultTab(tab) } }
    fun setSortOption(option: SortOption) { viewModelScope.launch { prefs.setSortOption(option); refreshAll() } }
    fun setSortAscending(asc: Boolean) { viewModelScope.launch { prefs.setSortAscending(asc); refreshAll() } }
    fun setViewMode(mode: ViewMode) {
        viewModelScope.launch {
            prefs.setViewMode(mode)
            prefs.setGridView(mode == ViewMode.GRID)
        }
    }
    fun setShowHiddenFiles(show: Boolean) { viewModelScope.launch { prefs.setShowHiddenFiles(show); refreshAll() } }
    fun toggleGridView() {
        val next = if (_state.value.viewMode == ViewMode.GRID) ViewMode.COMPACT else ViewMode.GRID
        setViewMode(next)
    }
    fun setAppLockEnabled(enabled: Boolean) { viewModelScope.launch { prefs.setAppLockEnabled(enabled) } }
    fun setBiometricEnabled(enabled: Boolean) { viewModelScope.launch { prefs.setBiometricEnabled(enabled) } }
    fun setVaultE2eEnabled(enabled: Boolean) { viewModelScope.launch { prefs.setVaultE2eEnabled(enabled) } }
    fun setHideIpEnabled(enabled: Boolean) { viewModelScope.launch { prefs.setHideIpEnabled(enabled) } }
    fun setMetadataStripEnabled(enabled: Boolean) { viewModelScope.launch { prefs.setMetadataStripEnabled(enabled) } }
    fun setTelemetryEnabled(enabled: Boolean) { viewModelScope.launch { prefs.setTelemetryEnabled(enabled) } }
    fun setCrashReportsEnabled(enabled: Boolean) { viewModelScope.launch { prefs.setCrashReportsEnabled(enabled) } }
    fun setCustomAccentArgb(argb: Long?) { viewModelScope.launch { prefs.setCustomAccentArgb(argb) } }
    fun setCustomBgArgb(argb: Long?) { viewModelScope.launch { prefs.setCustomBgArgb(argb) } }
    fun setHideSystemFiles(hide: Boolean) { viewModelScope.launch { prefs.setHideSystemFiles(hide); refreshAll() } }
    fun setHideAlbumsScreenshots(hide: Boolean) { viewModelScope.launch { prefs.setHideAlbumsScreenshots(hide); refreshAll() } }
    fun setPrivacyConsentAccepted(accepted: Boolean) {
        viewModelScope.launch {
            prefs.setPrivacyConsentAccepted(accepted)
            prefs.appendEventLog(if (accepted) "Privacy consent accepted" else "Privacy consent revoked")
        }
    }
    fun setFpsOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setFpsOverlayEnabled(enabled)
            prefs.updateDeveloperSettings { it.copy(fpsOverlay = enabled) }
        }
    }

    fun updateExplorerSettings(transform: (ExplorerSettings) -> ExplorerSettings) {
        viewModelScope.launch {
            prefs.updateExplorerSettings(transform)
            refreshAll()
        }
    }

    fun updateDeveloperSettings(transform: (DeveloperSettings) -> DeveloperSettings) {
        viewModelScope.launch {
            prefs.updateDeveloperSettings(transform)
            refreshAll()
        }
    }

    fun resetDeveloperSettings() {
        viewModelScope.launch {
            prefs.resetDeveloperSettings()
            prefs.appendEventLog("Developer settings reset to defaults", LogSeverity.WARN)
            emitToast("Настройки разработчика сброшены")
            refreshAll()
        }
    }

    fun unlockDeveloperMode() {
        viewModelScope.launch {
            prefs.setDeveloperUnlocked(true)
            prefs.appendEventLog("Developer options unlocked!")
            emitToast("Вы стали разработчиком ORETM!")
        }
    }

    fun resetOnboarding() {
        viewModelScope.launch {
            prefs.setOnboardingCompleted(false)
            _state.update { it.copy(showOnboarding = true, isOnboardingReplay = true) }
        }
    }

    fun toggleFpsServer(anonymous: Boolean) {
        if (ftpServer.state.value.isRunning) {
            ftpServer.stop()
            viewModelScope.launch { prefs.appendEventLog("FTP server stopped") }
        } else {
            ftpServer.start(anonymous = anonymous)
            viewModelScope.launch { prefs.appendEventLog("FTP server started: ${ftpServer.state.value.url}") }
        }
    }

    fun simulateMemoryFill(sizeMb: Int) {
        viewModelScope.launch {
            engine.simulateMemoryFill(sizeMb)
                .onSuccess { total ->
                    prefs.appendEventLog("Dev sim fill: +${sizeMb} MB (total ${formatBytes(total)})")
                    emitToast("Создано +${sizeMb} MB тестовых данных")
                    refreshAll()
                }
                .onFailure {
                    prefs.appendEventLog("Sim fill error: ${it.message}", LogSeverity.ERROR)
                    emitToast("Ошибка: ${it.message}")
                }
        }
    }

    fun generateSmallFilesBatch(count: Int = 50) {
        viewModelScope.launch {
            engine.generateSmallFilesBatch(count)
                .onSuccess { total ->
                    prefs.appendEventLog("Generated $count small test files (total ${formatBytes(total)})")
                    emitToast("Создано $count тестовых файлов")
                    refreshAll()
                }
                .onFailure {
                    prefs.appendEventLog("Small files gen error: ${it.message}", LogSeverity.ERROR)
                    emitToast("Ошибка: ${it.message}")
                }
        }
    }

    fun clearSimulatedFill() {
        viewModelScope.launch {
            val reclaimed = engine.clearSimulatedFill()
            prefs.appendEventLog("Dev sim fill cleared: ${formatBytes(reclaimed)}")
            emitToast("Очищено: ${formatBytes(reclaimed)}")
            refreshAll()
        }
    }

    fun runDiskBenchmark() {
        if (_state.value.isBenchmarking) return
        viewModelScope.launch {
            _state.update { it.copy(isBenchmarking = true) }
            engine.runDiskBenchmark(sizeMb = 8)
                .onSuccess { res ->
                    prefs.appendEventLog("Disk bench: W=${String.format("%.1f", res.writeMbPerSec)} MB/s R=${String.format("%.1f", res.readMbPerSec)} MB/s")
                    _state.update { it.copy(diskBenchmark = res) }
                }
                .onFailure {
                    prefs.appendEventLog("Disk bench error: ${it.message}", LogSeverity.ERROR)
                    emitToast("Ошибка теста диска: ${it.message}")
                }
            _state.update { it.copy(isBenchmarking = false) }
        }
    }

    fun runCryptoBenchmark() {
        if (_state.value.isBenchmarking) return
        viewModelScope.launch {
            _state.update { it.copy(isBenchmarking = true) }
            val result = engine.runCryptoBenchmark()
            prefs.appendEventLog("AES-256-GCM bench: ${result.encryptMs}ms (${String.format("%.1f", result.throughputMbPerSec)} MB/s)")
            _state.update { it.copy(isBenchmarking = false, benchmarkResult = result) }
        }
    }

    fun runCompressionBenchmark() {
        if (_state.value.isBenchmarking) return
        viewModelScope.launch {
            _state.update { it.copy(isBenchmarking = true) }
            val s = _state.value
            val res = engine.runCompressionBenchmark(s.explorerSettings.zipCompressionLevel, s.developerSettings.archiveCpuThreads)
            prefs.appendEventLog("ZIP bench (${res.levelLabel}): ${String.format("%.1f", res.speedMbPerSec)} MB/s (-${res.ratioPercent}%)")
            _state.update { it.copy(isBenchmarking = false, compressionBenchmark = res) }
        }
    }

    fun probeSystemPartitions() {
        val probe = engine.probeSystemPartitions()
        _state.update { it.copy(partitionProbe = probe) }
        viewModelScope.launch {
            prefs.appendEventLog("SU probe completed (${probe.size} partitions)")
        }
    }

    fun computeFileChecksums(path: String) {
        viewModelScope.launch {
            engine.computeChecksums(path)
                .onSuccess { rep ->
                    prefs.appendEventLog("Checksums computed: ${rep.fileName}")
                    _state.update { it.copy(checksumReport = rep) }
                }
                .onFailure {
                    prefs.appendEventLog("Checksum error: ${it.message}", LogSeverity.ERROR)
                    emitToast("Ошибка хэша: ${it.message}")
                }
        }
    }

    fun exportLogsToTxt() {
        viewModelScope.launch {
            engine.exportLogsToTxt(_state.value.eventLogs)
                .onSuccess { file ->
                    prefs.appendEventLog("Logs exported -> ${file.name}")
                    emitToast("Сохранено в Download/${file.name}")
                    refreshAll()
                }
                .onFailure { emitToast("Ошибка экспорта: ${it.message}") }
        }
    }

    fun loadRawConfigJson() {
        viewModelScope.launch {
            val raw = prefs.exportRawConfigJson()
            _state.update { it.copy(rawConfigJson = raw) }
        }
    }

    fun saveRawConfigJson(raw: String) {
        viewModelScope.launch {
            prefs.importRawConfigJson(raw)
                .onSuccess { cnt ->
                    prefs.appendEventLog("Raw JSON imported ($cnt keys updated)")
                    emitToast("Обновлено параметров: $cnt")
                    refreshAll()
                }
                .onFailure {
                    prefs.appendEventLog("JSON parse error: ${it.message}", LogSeverity.ERROR)
                    emitToast("Неверный JSON: ${it.message}")
                }
        }
    }

    fun saveEditedImage(
        path: String,
        rotation: Float,
        brightness: Float,
        contrast: Float,
        filterId: String,
        cropRatio: Float?,
    ) {
        viewModelScope.launch {
            engine.saveEditedImage(path, rotation, brightness, contrast, filterId, cropRatio)
                .onSuccess { saved ->
                    prefs.appendEventLog("Edited photo saved: ${saved.name}")
                    emitToast("Сохранено: ${saved.name}")
                    refreshAll()
                }
                .onFailure { emitToast("Ошибка сохранения: ${it.message}") }
        }
    }

    fun captureVideoFrame(path: String, positionMs: Long) {
        viewModelScope.launch {
            engine.captureVideoFrame(path, positionMs)
                .onSuccess { saved ->
                    prefs.appendEventLog("Video frame saved: ${saved.name}")
                    emitToast("Скриншот кадра сохранён: ${saved.name}")
                    refreshAll()
                }
                .onFailure { emitToast("Не удалось снять кадр") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ftpServer.stop()
    }

    fun showEventLog() { _state.update { it.copy(showEventLogDialog = true) } }
    fun dismissEventLog() { _state.update { it.copy(showEventLogDialog = false) } }
    fun clearEventLogs() { viewModelScope.launch { prefs.clearEventLogs() } }

    // --- Junk Cleaner ---
    fun cleanJunkAndCache() {
        if (_state.value.isCleaning) return
        viewModelScope.launch {
            _state.update { it.copy(isCleaning = true) }
            val report = engine.cleanJunkAndCache()
            val s = _state.value.strings
            if (report.reclaimedBytes > 0L) {
                prefs.appendEventLog("Cache cleaned: ${formatBytes(report.reclaimedBytes)}")
                emitToast(String.format(s.junkCleaned, formatBytes(report.reclaimedBytes)))
            } else emitToast(s.noJunkFound)
            _state.update { it.copy(isCleaning = false) }
            refreshAll()
        }
    }

    // --- Favorites ---
    fun toggleFavorite(item: FileItem) {
        dismissItemActions()
        viewModelScope.launch {
            val nowFav = prefs.toggleFavorite(item.path)
            prefs.appendEventLog(if (nowFav) "Starred: ${item.name}" else "Unstarred: ${item.name}")
            refreshAll()
        }
    }

    // --- Selection & File Opening ---
    fun toggleSelection(path: String) {
        _state.update { s ->
            val next = if (path in s.selectedPaths) s.selectedPaths - path else s.selectedPaths + path
            s.copy(selectedPaths = next)
        }
    }
    fun clearSelection() { _state.update { it.copy(selectedPaths = emptySet()) } }

    fun enterMultiSelect(path: String) {
        _state.update { s -> s.copy(selectedPaths = s.selectedPaths + path) }
    }

    fun selectAll(paths: List<String>) {
        _state.update { s -> s.copy(selectedPaths = paths.toSet()) }
    }

    fun shareSelectedFiles() {
        val paths = _state.value.selectedPaths.toList()
        if (paths.isEmpty()) return
        engine.shareMultipleFiles(paths)
    }

    fun favoriteSelectedFiles() {
        val paths = _state.value.selectedPaths.toList()
        if (paths.isEmpty()) return
        viewModelScope.launch {
            var added = 0
            paths.forEach { p ->
                if (p !in _state.value.favorites) {
                    prefs.toggleFavorite(p)
                    added++
                }
            }
            val isRu = _state.value.languageCode == "ru"
            emitToast(if (isRu) "Добавлено в избранное: $added" else "Added to favorites: $added")
            clearSelection()
            refreshAll()
        }
    }

    fun showMultiSelectionInfo() {
        val selected = _state.value.directoryItems.filter { it.path in _state.value.selectedPaths }
        if (selected.isEmpty()) return
        val totalSize = selected.filter { !it.isDirectory }.sumOf { it.sizeBytes }
        val folders = selected.count { it.isDirectory }
        val files = selected.count { !it.isDirectory }
        val isRu = _state.value.languageCode == "ru"
        _state.update {
            it.copy(
                fileInfoReport = FileInfoReport(
                    name = if (isRu) "Выбрано: ${selected.size} объектов" else "Selected: ${selected.size} items",
                    path = _state.value.currentDirPath,
                    isDirectory = true,
                    totalSizeBytes = totalSize,
                    filesCount = files,
                    foldersCount = folders,
                    lastModified = selected.maxOfOrNull { f -> f.lastModified } ?: 0L,
                    mimeType = "multi/selection",
                    sha256Short = "—",
                )
            )
        }
    }

    fun onFileTapped(item: FileItem) {
        if (_state.value.isMultiSelectActive) { toggleSelection(item.path); return }
        if (item.isDirectory) { openDirectory(item.path); return }
        val ext = item.extension.lowercase()
        viewModelScope.launch {
            when {
                ext == "zip" -> engine.inspectZip(item.path)
                    .onSuccess { entries -> _state.update { it.copy(previewTarget = PreviewTarget.ZipPreview(item, entries)) } }
                    .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
                ext == "apk" -> engine.inspectApk(item.path)
                    .onSuccess { details -> _state.update { it.copy(previewTarget = PreviewTarget.ApkPreview(details)) } }
                    .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
                isImageExtension(ext) -> _state.update { it.copy(previewTarget = PreviewTarget.ImagePreview(item)) }
                isVideoExtension(ext) -> _state.update { it.copy(previewTarget = PreviewTarget.VideoPreview(item)) }
                isAudioExtension(ext) -> _state.update { it.copy(previewTarget = PreviewTarget.AudioPreview(item)) }
                isTextExtension(ext) -> engine.readTextPreview(item.path)
                    .onSuccess { content -> _state.update { it.copy(previewTarget = PreviewTarget.TextPreview(item, content)) } }
                    .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
                else -> showItemActions(item)
            }
        }
    }

    fun inspectCurrentAppApk() {
        viewModelScope.launch {
            val sourceDir = getApplication<Application>().applicationInfo.sourceDir
            engine.inspectApk(sourceDir, isCurrentApp = true)
                .onSuccess { _state.update { s -> s.copy(previewTarget = PreviewTarget.ApkPreview(it)) } }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
        }
    }
    fun closePreview() { _state.update { it.copy(previewTarget = null) } }

    // --- Dialogs & CRUD ---
    fun showItemActions(item: FileItem) { _state.update { it.copy(actionTargetItem = item) } }
    fun dismissItemActions() { _state.update { it.copy(actionTargetItem = null) } }
    fun requestRename(item: FileItem) { _state.update { it.copy(actionTargetItem = null, showRenameDialogFor = item) } }
    fun dismissRename() { _state.update { it.copy(showRenameDialogFor = null) } }

    fun confirmRename(item: FileItem, newName: String) {
        viewModelScope.launch {
            engine.renameFile(item.path, newName)
                .onSuccess { prefs.appendEventLog("Renamed: ${item.name} -> $newName"); emitToast(_state.value.strings.fileRenamed) }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            _state.update { it.copy(showRenameDialogFor = null) }
            refreshAll()
        }
    }

    fun requestMove(paths: List<String>) {
        viewModelScope.launch {
            val folders = engine.getAllFolders()
            _state.update { it.copy(actionTargetItem = null, allFoldersForMove = folders, showMoveDialogFor = paths) }
        }
    }
    fun dismissMove() { _state.update { it.copy(showMoveDialogFor = emptyList()) } }

    fun confirmMove(dstDirPath: String) {
        val targets = _state.value.showMoveDialogFor
        viewModelScope.launch {
            var ok = 0
            targets.forEach { engine.moveFile(it, dstDirPath).onSuccess { ok++ } }
            if (ok > 0) { prefs.appendEventLog("Moved $ok item(s)"); emitToast(_state.value.strings.fileMoved) }
            _state.update { it.copy(showMoveDialogFor = emptyList(), selectedPaths = emptySet()) }
            refreshAll()
        }
    }

    fun requestCompress(paths: List<String>) { _state.update { it.copy(actionTargetItem = null, showZipDialogFor = paths) } }
    fun dismissCompress() { _state.update { it.copy(showZipDialogFor = emptyList()) } }

    fun compressQuickZip(item: FileItem) {
        dismissItemActions()
        viewModelScope.launch {
            val dstDir = File(item.path).parentFile ?: engine.workspaceRoot
            val exp = _state.value.explorerSettings
            engine.compressWithOptions(
                sources = listOf(File(item.path)),
                outputName = item.name,
                dstDir = dstDir,
                password = null,
                compressionLevel = exp.zipCompressionLevel.level,
                charsetName = exp.zipCharset.id,
            )
                .onSuccess {
                    prefs.appendEventLog("Compressed: ${it.name}")
                    emitToast(String.format(_state.value.strings.archiveCreated, it.name))
                }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            refreshAll()
        }
    }

    fun confirmCompress(archiveBaseName: String, password: String? = null) {
        val paths = _state.value.showZipDialogFor
        if (paths.isEmpty()) return
        viewModelScope.launch {
            val dstDir = File(_state.value.currentDirPath.ifEmpty { engine.workspaceRoot.absolutePath })
            val exp = _state.value.explorerSettings
            engine.compressWithOptions(
                sources = paths.map { File(it) },
                outputName = archiveBaseName,
                dstDir = dstDir,
                password = password,
                compressionLevel = exp.zipCompressionLevel.level,
                charsetName = exp.zipCharset.id,
            )
                .onSuccess {
                    prefs.appendEventLog("Created archive: ${it.name}")
                    emitToast(String.format(_state.value.strings.archiveCreated, it.name))
                }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            _state.update { it.copy(showZipDialogFor = emptyList(), selectedPaths = emptySet()) }
            refreshAll()
        }
    }

    // --- Clipboard Copy / Cut / Paste ---
    fun copyToClipboard(paths: List<String>) {
        dismissItemActions()
        _state.update { it.copy(clipboard = ClipboardState(paths, isCut = false), selectedPaths = emptySet()) }
        val isRu = _state.value.languageCode == "ru"
        notifyMessage(if (isRu) "Скопировано в буфер (${paths.size})" else "Copied to clipboard (${paths.size})")
    }

    fun cutToClipboard(paths: List<String>) {
        dismissItemActions()
        _state.update { it.copy(clipboard = ClipboardState(paths, isCut = true), selectedPaths = emptySet()) }
        val isRu = _state.value.languageCode == "ru"
        notifyMessage(if (isRu) "Вырезано в буфер (${paths.size})" else "Cut to clipboard (${paths.size})")
    }

    fun clearClipboard() { _state.update { it.copy(clipboard = null) } }

    fun pasteClipboardHere() {
        val clip = _state.value.clipboard ?: return
        val dst = _state.value.currentDirPath.ifEmpty { engine.activeRoot.absolutePath }
        viewModelScope.launch {
            if (clip.isCut) {
                var moved = 0
                clip.paths.forEach { engine.moveFile(it, dst).onSuccess { moved++ } }
                prefs.appendEventLog("Moved $moved item(s) via clipboard")
                emitToast(_state.value.strings.fileMoved)
            } else {
                engine.copyFiles(clip.paths, dst)
                    .onSuccess { cnt ->
                        prefs.appendEventLog("Copied $cnt item(s)")
                        val isRu = _state.value.languageCode == "ru"
                        emitToast(if (isRu) "Скопировано: $cnt" else "Copied: $cnt")
                    }
                    .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            }
            _state.update { it.copy(clipboard = null) }
            refreshAll()
        }
    }

    // --- File / Folder Info (uses APK Inspector automatically for .apk) ---
    fun showFileInfo(item: FileItem) {
        dismissItemActions()
        if (!item.isDirectory && item.extension.equals("apk", ignoreCase = true)) {
            viewModelScope.launch {
                engine.inspectApk(item.path)
                    .onSuccess { details -> _state.update { it.copy(previewTarget = PreviewTarget.ApkPreview(details)) } }
                    .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            }
            return
        }
        viewModelScope.launch {
            engine.computeFileInfo(item.path)
                .onSuccess { report -> _state.update { it.copy(fileInfoReport = report) } }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
        }
    }
    fun dismissFileInfo() { _state.update { it.copy(fileInfoReport = null) } }

    // --- Deep Cleaner Screen ---
    fun openCleanerScreen() {
        val (ramUsed, ramTotal) = engine.getAvailableRamBytes()
        _state.update { it.copy(showCleanerScreen = true, ramUsedBytes = ramUsed, ramTotalBytes = ramTotal) }
        startDeepCleanScan()
    }
    fun closeCleanerScreen() { _state.update { it.copy(showCleanerScreen = false) } }

    fun startDeepCleanScan() {
        if (_state.value.isScanningClean) return
        viewModelScope.launch {
            _state.update { it.copy(isScanningClean = true) }
            val result = engine.scanDeepClean()
            _state.update { it.copy(isScanningClean = false, deepCleanScan = result) }
        }
    }

    fun toggleCleanCategory(id: CleanCategoryId) {
        _state.update { s ->
            val scan = s.deepCleanScan ?: return@update s
            val updated = scan.categories.map { if (it.id == id) it.copy(selected = !it.selected) else it }
            s.copy(deepCleanScan = scan.copy(categories = updated))
        }
    }

    fun runDeepClean() {
        val scan = _state.value.deepCleanScan ?: return
        if (_state.value.isCleaning) return
        viewModelScope.launch {
            _state.update { it.copy(isCleaning = true) }
            val report = engine.executeDeepClean(scan.categories)
            val isRu = _state.value.languageCode == "ru"
            prefs.appendEventLog("Deep clean: ${formatBytes(report.reclaimedBytes)}, ${report.deletedFilesCount} items")
            val msg = if (report.reclaimedBytes > 0L) {
                String.format(_state.value.strings.junkCleaned, formatBytes(report.reclaimedBytes))
            } else if (report.deletedFilesCount > 0) {
                if (isRu) "Удалено объектов: ${report.deletedFilesCount}" else "Removed ${report.deletedFilesCount} items"
            } else {
                _state.value.strings.noJunkFound
            }
            emitToast(msg)
            val refreshed = engine.scanDeepClean()
            _state.update { it.copy(isCleaning = false, deepCleanScan = refreshed) }
            refreshAll()
        }
    }

    // --- Overflow Helpers ---
    fun showCreatePicker() { _state.update { it.copy(showCreatePickerDialog = true) } }
    fun dismissCreatePicker() { _state.update { it.copy(showCreatePickerDialog = false) } }
    fun showAboutDialog() { _state.update { it.copy(showAboutDialog = true) } }
    fun dismissAboutDialog() { _state.update { it.copy(showAboutDialog = false) } }
    fun startMultiSelectFirst() {
        val first = _state.value.directoryItems.firstOrNull()
        if (first != null) {
            toggleSelection(first.path)
        } else {
            val isRu = _state.value.languageCode == "ru"
            notifyMessage(if (isRu) "Папка пуста" else "Folder is empty")
        }
    }
    fun createArchiveOfCurrentFolder() {
        val items = _state.value.directoryItems.filter { it.name != ".\$recycle_bin\$" }.map { it.path }
        if (items.isNotEmpty()) {
            requestCompress(items)
        } else {
            val isRu = _state.value.languageCode == "ru"
            notifyMessage(if (isRu) "Нет файлов для упаковки" else "No files to archive")
        }
    }

    fun extractZipArchive(zipPath: String) {
        viewModelScope.launch {
            val parent = File(zipPath).parentFile?.absolutePath ?: engine.workspaceRoot.absolutePath
            engine.extractZip(zipPath, parent)
                .onSuccess { dest ->
                    prefs.appendEventLog("Extracted ZIP: ${dest.name}")
                    emitToast(String.format(_state.value.strings.extractedTo, dest.name))
                    closePreview()
                    openDirectory(dest.absolutePath)
                }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
        }
    }

    fun requestDelete(paths: List<String>) { _state.update { it.copy(actionTargetItem = null, showDeleteConfirmFor = paths) } }
    fun dismissDelete() { _state.update { it.copy(showDeleteConfirmFor = emptyList()) } }

    fun confirmDelete() {
        val paths = _state.value.showDeleteConfirmFor
        val inTrash = _state.value.isViewingTrash
        viewModelScope.launch {
            val res = if (inTrash) engine.deleteFilesPermanently(paths) else engine.moveToTrash(paths)
            res.onSuccess { cnt ->
                prefs.appendEventLog(if (inTrash) "Deleted $cnt permanently" else "Moved $cnt to recycle bin")
                emitToast(_state.value.strings.fileDeleted)
            }.onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            _state.update { it.copy(showDeleteConfirmFor = emptyList(), selectedPaths = emptySet()) }
            refreshAll()
        }
    }

    fun restoreFromTrash(item: FileItem) {
        dismissItemActions()
        viewModelScope.launch {
            engine.restoreFromTrash(item.path)
                .onSuccess { prefs.appendEventLog("Restored: ${item.name}"); emitToast(_state.value.strings.vaultRestored) }
            refreshAll()
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            engine.emptyTrash().onSuccess { cnt ->
                prefs.appendEventLog("Emptied recycle bin ($cnt items)")
                emitToast(_state.value.strings.fileDeleted)
            }
            refreshAll()
        }
    }

    fun showNewFolderDialog() { _state.update { it.copy(showNewFolderDialog = true) } }
    fun dismissNewFolderDialog() { _state.update { it.copy(showNewFolderDialog = false) } }
    fun createFolder(name: String) {
        viewModelScope.launch {
            val targetDir = _state.value.currentDirPath.ifEmpty { engine.activeRoot.absolutePath }
            engine.createFolder(targetDir, name)
                .onSuccess { prefs.appendEventLog("Folder created: $name"); emitToast(_state.value.strings.folderCreated) }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            _state.update { it.copy(showNewFolderDialog = false) }
            refreshAll()
        }
    }

    fun showNewNoteDialog() { _state.update { it.copy(showNewNoteDialog = true) } }
    fun dismissNewNoteDialog() { _state.update { it.copy(showNewNoteDialog = false) } }
    fun createTextFile(name: String, content: String) {
        viewModelScope.launch {
            val targetDir = _state.value.currentDirPath.ifEmpty { engine.activeRoot.absolutePath }
            val finalName = if ('.' in name) name else "$name.txt"
            engine.createTextFile(targetDir, finalName, content)
                .onSuccess { prefs.appendEventLog("File created: ${it.name}"); emitToast(String.format(_state.value.strings.fileImported, it.name)) }
            _state.update { it.copy(showNewNoteDialog = false) }
            refreshAll()
        }
    }

    fun importFromUri(uri: Uri) {
        viewModelScope.launch {
            val targetDir = if (_state.value.activeTab == MainTab.VAULT && _state.value.isVaultUnlocked) {
                engine.vaultRoot.absolutePath
            } else {
                _state.value.currentDirPath.ifEmpty { File(engine.workspaceRoot, "Download").absolutePath }
            }
            engine.importUriToDir(uri, targetDir)
                .onSuccess { prefs.appendEventLog("Imported: ${it.name}"); emitToast(String.format(_state.value.strings.fileImported, it.name)) }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            refreshAll()
        }
    }

    // --- Ecosystem & Vault ---
    fun shareItem(item: FileItem) { dismissItemActions(); engine.shareFile(item.path) }
    fun sendToOretmAi(item: FileItem) {
        dismissItemActions()
        if (!engine.sendToOretmAi(item.path)) viewModelScope.launch { emitToast(_state.value.strings.oretmAiFallback) }
    }
    fun openInOretmBrowser(item: FileItem) {
        dismissItemActions()
        if (!engine.openInOretmBrowser(item.path)) viewModelScope.launch { emitToast(_state.value.strings.oretmBrowserFallback) }
    }
    fun moveItemToVault(item: FileItem) {
        dismissItemActions()
        viewModelScope.launch {
            engine.moveToVault(item.path).onSuccess {
                prefs.appendEventLog("Moved to Vault: ${item.name}")
                emitToast(_state.value.strings.vaultMovedIn)
            }
            refreshAll()
        }
    }
    fun restoreFromVault(item: FileItem) {
        dismissItemActions()
        viewModelScope.launch {
            engine.restoreFromVault(item.path).onSuccess { emitToast(_state.value.strings.vaultRestored) }
            refreshAll()
        }
    }
    fun setVaultPinAndUnlock(pin: String) {
        viewModelScope.launch {
            prefs.setVaultPin(pin)
            _state.update { it.copy(vaultHasPin = true, isVaultUnlocked = true, isAppLockedNow = false, showChangePinDialog = false) }
            refreshAll()
        }
    }
    suspend fun verifyVaultPin(pin: String): Boolean {
        val ok = prefs.verifyVaultPin(pin)
        if (ok) {
            _state.update { it.copy(isVaultUnlocked = true, isAppLockedNow = false) }
            refreshAll()
        }
        return ok
    }
    fun lockVault() { _state.update { it.copy(isVaultUnlocked = false, vaultItems = emptyList()) } }
    fun showChangePin() { _state.update { it.copy(showChangePinDialog = true) } }
    fun dismissChangePin() { _state.update { it.copy(showChangePinDialog = false) } }

    // --- ZIORDR Studio Power Tools ---
    val localWifiIpAddress: String get() = engine.getLocalWifiIpAddress()

    fun openDuplicatesScreen() {
        _state.update { it.copy(activeTab = MainTab.DUPLICATES, selectedPaths = emptySet()) }
        scanDuplicates()
    }

    fun scanDuplicates() {
        if (_state.value.isScanningDuplicates) return
        viewModelScope.launch {
            _state.update { it.copy(isScanningDuplicates = true) }
            val groups = engine.findDuplicates(minSizeBytes = 1L)
            val copies = groups.sumOf { (it.files.size - 1).coerceAtLeast(0) }
            prefs.appendEventLog("Duplicate scan: ${groups.size} groups ($copies copies)")
            _state.update { it.copy(isScanningDuplicates = false, duplicateGroups = groups) }
        }
    }

    fun deleteAllDuplicateCopies() {
        val groups = _state.value.duplicateGroups
        if (groups.isEmpty()) return
        val toDelete = groups.flatMap { it.files.drop(1).map { f -> f.path } }
        val wasted = groups.sumOf { it.wastedBytes }
        if (toDelete.isEmpty()) return
        viewModelScope.launch {
            engine.deleteFilesPermanently(toDelete)
                .onSuccess { count ->
                    prefs.appendEventLog("Deleted $count duplicate copies (${formatBytes(wasted)})")
                    emitToast(
                        if (_state.value.languageCode == "ru") {
                            "Удалено копий: $count (${formatBytes(wasted)})"
                        } else {
                            "Deleted $count copies (${formatBytes(wasted)})"
                        }
                    )
                }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            scanDuplicates()
            refreshAll()
        }
    }

    fun deleteSingleUtilityFile(
        item: FileItem,
        refreshDuplicates: Boolean = false,
        refreshLarge: Boolean = false,
    ) {
        viewModelScope.launch {
            engine.moveToTrash(listOf(item.path))
                .onSuccess {
                    prefs.appendEventLog("Moved to trash: ${item.name}")
                    emitToast(_state.value.strings.fileDeleted)
                }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            if (refreshDuplicates) scanDuplicates()
            if (refreshLarge) scanLargeFiles(_state.value.largeFilesThresholdMb)
            refreshAll()
        }
    }

    fun openLargeFilesScreen() {
        _state.update { it.copy(activeTab = MainTab.LARGE_FILES, selectedPaths = emptySet()) }
        scanLargeFiles(_state.value.largeFilesThresholdMb)
    }

    fun scanLargeFiles(thresholdMb: Int) {
        viewModelScope.launch {
            _state.update { it.copy(largeFilesThresholdMb = thresholdMb, isScanningLargeFiles = true) }
            val minBytes = if (thresholdMb <= 0) 1L else thresholdMb * 1024L * 1024L
            val found = engine.findLargeFiles(minSizeBytes = minBytes)
            prefs.appendEventLog("Large files scan (>$thresholdMb MB): ${found.size} items")
            _state.update { it.copy(isScanningLargeFiles = false, largeFiles = found) }
        }
    }

    fun requestBatchRename(paths: List<String>) {
        if (paths.isEmpty()) return
        _state.update { it.copy(actionTargetItem = null, showBatchRenameFor = paths) }
    }

    fun dismissBatchRename() {
        _state.update { it.copy(showBatchRenameFor = emptyList()) }
    }

    fun confirmBatchRename(prefix: String, startIndex: Int, padWidth: Int) {
        val paths = _state.value.showBatchRenameFor
        if (paths.isEmpty()) return
        viewModelScope.launch {
            engine.batchRenameFiles(paths, prefix, startIndex, padWidth)
                .onSuccess { count ->
                    prefs.appendEventLog("Batch renamed $count file(s) with prefix '$prefix'")
                    emitToast(
                        if (_state.value.languageCode == "ru") {
                            "Переименовано файлов: $count"
                        } else {
                            "Renamed $count files"
                        }
                    )
                }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
            _state.update { it.copy(showBatchRenameFor = emptyList(), selectedPaths = emptySet()) }
            refreshAll()
        }
    }

    fun saveEditedTextFile(path: String, content: String) {
        viewModelScope.launch {
            engine.saveTextFile(path, content)
                .onSuccess {
                    prefs.appendEventLog("Text file saved: ${File(path).name}")
                    emitToast(if (_state.value.languageCode == "ru") "Файл сохранён" else "File saved")
                    val currentPreview = _state.value.previewTarget
                    if (currentPreview is PreviewTarget.TextPreview && currentPreview.file.path == path) {
                        val updatedItem = currentPreview.file.copy(
                            sizeBytes = File(path).length(),
                            lastModified = File(path).lastModified(),
                        )
                        _state.update { it.copy(previewTarget = PreviewTarget.TextPreview(updatedItem, content)) }
                    }
                    refreshAll()
                }
                .onFailure { emitToast(String.format(_state.value.strings.errorGeneric, it.message ?: "")) }
        }
    }

    fun notifyMessage(msg: String) { viewModelScope.launch { emitToast(msg) } }
    private suspend fun emitToast(msg: String) { _toast.emit(msg) }
}
