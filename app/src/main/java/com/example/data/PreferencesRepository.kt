package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.FolderIconStyle
import com.example.ui.theme.FontScaleOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.oretmDataStore by preferencesDataStore(name = "oretm_files_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode_v2")
        val FOLDER_STYLE = stringPreferencesKey("folder_style")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val FONT_SCALE = stringPreferencesKey("font_scale")
        val DEFAULT_TAB = stringPreferencesKey("default_tab")
        val SORT_OPTION = stringPreferencesKey("sort_option")
        val SORT_ASCENDING = booleanPreferencesKey("sort_ascending")
        val VIEW_MODE = stringPreferencesKey("view_mode")
        val SHOW_HIDDEN = booleanPreferencesKey("show_hidden_files")
        val GRID_VIEW = booleanPreferencesKey("grid_view")
        val VAULT_PIN_HASH = stringPreferencesKey("vault_pin_hash")
        val VAULT_PIN_SALT = stringPreferencesKey("vault_pin_salt")
        val WORKSPACE_SEEDED = booleanPreferencesKey("workspace_seeded_v2")
        val PERMISSION_PROMPT_SHOWN = booleanPreferencesKey("permission_prompt_shown")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed_v1")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val VAULT_E2E_ENABLED = booleanPreferencesKey("vault_e2e_enabled")
        val PRIVACY_HIDE_IP = booleanPreferencesKey("privacy_hide_ip")
        val METADATA_STRIP = booleanPreferencesKey("metadata_strip")
        val TELEMETRY_ENABLED = booleanPreferencesKey("telemetry_enabled")
        val CRASH_REPORTS_ENABLED = booleanPreferencesKey("crash_reports_enabled")
        val PHOTO_BACKUP_ENABLED = booleanPreferencesKey("photo_backup_enabled")
        val FAVORITES = stringSetPreferencesKey("favorites_paths")
        val EVENT_LOGS = stringPreferencesKey("event_logs_raw")
        val BACKUP_KEY_B64 = stringPreferencesKey("backup_aes_key")
        val CUSTOM_ACCENT_ARGB = longPreferencesKey("custom_accent_argb")
        val CUSTOM_BG_ARGB = longPreferencesKey("custom_bg_argb")
        val HIDE_SYSTEM_FILES = booleanPreferencesKey("hide_system_files")
        val HIDE_ALBUMS_SCREENSHOTS = booleanPreferencesKey("hide_albums_screenshots")
        val PRIVACY_CONSENT = booleanPreferencesKey("privacy_consent_accepted")
        val DEVELOPER_UNLOCKED = booleanPreferencesKey("developer_unlocked")
        val FPS_OVERLAY = booleanPreferencesKey("fps_overlay_enabled")

        // Explorer settings (ZArchiver-organized)
        val DUAL_PANE = booleanPreferencesKey("exp_dual_pane")
        val DYNAMIC_TOOLBAR = booleanPreferencesKey("exp_dynamic_toolbar")
        val SHOW_FAB = booleanPreferencesKey("exp_show_fab")
        val TRANSLUCENT_FAB = booleanPreferencesKey("exp_translucent_fab")
        val SHOW_PARENT_DOTDOT = booleanPreferencesKey("exp_show_dotdot")
        val SHOW_FILE_SIZE = booleanPreferencesKey("exp_show_size")
        val SHOW_MOD_DATE = booleanPreferencesKey("exp_show_date")
        val SHOW_MOD_TIME = booleanPreferencesKey("exp_show_time")
        val THUMB_IMAGES = booleanPreferencesKey("exp_thumb_images")
        val THUMB_PDF = booleanPreferencesKey("exp_thumb_pdf")
        val THUMB_VIDEO = booleanPreferencesKey("exp_thumb_video")
        val THUMB_AUDIO = booleanPreferencesKey("exp_thumb_audio")
        val THUMB_APK = booleanPreferencesKey("exp_thumb_apk")
        val THUMB_ARCHIVES = booleanPreferencesKey("exp_thumb_archives")
        val SQUARE_THUMBS = booleanPreferencesKey("exp_square_thumbs")
        val DIRECT_ARCHIVE_OPEN = booleanPreferencesKey("exp_direct_archive")
        val ZIP_LEVEL = stringPreferencesKey("exp_zip_level")
        val SEVENZ_LEVEL = stringPreferencesKey("exp_7z_level")
        val ZIP_CHARSET = stringPreferencesKey("exp_zip_charset")
        val SEVENZ_METHOD = stringPreferencesKey("exp_7z_method")
        val SOLID_7Z = booleanPreferencesKey("exp_solid_7z")

        // Developer settings (20+ options)
        val DEV_CPU_RAM_HUD = booleanPreferencesKey("dev_cpu_ram_hud")
        val DEV_LAYOUT_BOUNDS = booleanPreferencesKey("dev_layout_bounds")
        val DEV_LOG_FILTER = stringPreferencesKey("dev_log_filter")
        val DEV_FAST_ANDROID_DATA = booleanPreferencesKey("dev_fast_android_data")
        val DEV_EMULATE_ROOT = booleanPreferencesKey("dev_emulate_root")
        val DEV_FIX_SELINUX = booleanPreferencesKey("dev_fix_selinux")
        val DEV_ARCHIVE_THREADS = intPreferencesKey("dev_archive_threads")
        val DEV_ULTRA_COMP = booleanPreferencesKey("dev_ultra_comp")
        val DEV_PARALLEL_TARGZ = booleanPreferencesKey("dev_parallel_targz")
        val DEV_SHOW_HIDDEN_SYS = booleanPreferencesKey("dev_show_hidden_sys")
        val DEV_SIM_DISK_FULL = booleanPreferencesKey("dev_sim_disk_full")
    }

    val languageCode: Flow<String> = context.oretmDataStore.data.map { it[Keys.LANGUAGE] ?: "ru" }

    val themeMode: Flow<AppThemeMode> = context.oretmDataStore.data.map { prefs ->
        AppThemeMode.entries.firstOrNull { it.id == prefs[Keys.THEME_MODE] } ?: AppThemeMode.PROTON_PURPLE
    }

    val folderStyle: Flow<FolderIconStyle> = context.oretmDataStore.data.map { prefs ->
        FolderIconStyle.entries.firstOrNull { it.id == prefs[Keys.FOLDER_STYLE] } ?: FolderIconStyle.CLASSIC_YELLOW
    }

    val accentOption: Flow<AccentColorOption> = context.oretmDataStore.data.map { prefs ->
        AccentColorOption.entries.firstOrNull { it.id == prefs[Keys.ACCENT_COLOR] } ?: AccentColorOption.PROTON_PURPLE
    }

    val fontScale: Flow<FontScaleOption> = context.oretmDataStore.data.map { prefs ->
        FontScaleOption.entries.firstOrNull { it.id == prefs[Keys.FONT_SCALE] } ?: FontScaleOption.NORMAL
    }

    val defaultTab: Flow<MainTab> = context.oretmDataStore.data.map { prefs ->
        when (prefs[Keys.DEFAULT_TAB]) {
            "recent" -> MainTab.RECENT
            "photos" -> MainTab.PHOTOS
            "files" -> MainTab.FILES
            else -> MainTab.OVERVIEW
        }
    }

    val sortOption: Flow<SortOption> = context.oretmDataStore.data.map { prefs ->
        SortOption.entries.firstOrNull { it.id == prefs[Keys.SORT_OPTION] } ?: SortOption.DATE_DESC
    }

    val sortAscending: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.SORT_ASCENDING] ?: false }

    val viewMode: Flow<ViewMode> = context.oretmDataStore.data.map { prefs ->
        ViewMode.entries.firstOrNull { it.id == prefs[Keys.VIEW_MODE] } ?: ViewMode.COMPACT
    }

    val showHiddenFiles: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.SHOW_HIDDEN] ?: false }
    val isGridView: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.GRID_VIEW] ?: false }
    val hasVaultPin: Flow<Boolean> = context.oretmDataStore.data.map {
        !it[Keys.VAULT_PIN_HASH].isNullOrEmpty() && !it[Keys.VAULT_PIN_SALT].isNullOrEmpty()
    }
    val permissionPromptShown: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.PERMISSION_PROMPT_SHOWN] ?: false }
    val onboardingCompleted: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.ONBOARDING_COMPLETED] ?: false }
    val appLockEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.APP_LOCK_ENABLED] ?: false }
    val biometricEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.BIOMETRIC_ENABLED] ?: true }
    val vaultE2eEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.VAULT_E2E_ENABLED] ?: true }
    val hideIpEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.PRIVACY_HIDE_IP] ?: true }
    val metadataStripEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.METADATA_STRIP] ?: true }
    val telemetryEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.TELEMETRY_ENABLED] ?: false }
    val crashReportsEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.CRASH_REPORTS_ENABLED] ?: false }
    val photoBackupEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.PHOTO_BACKUP_ENABLED] ?: false }
    val favorites: Flow<Set<String>> = context.oretmDataStore.data.map { it[Keys.FAVORITES] ?: emptySet() }

    val eventLogs: Flow<List<String>> = context.oretmDataStore.data.map { prefs ->
        val raw = prefs[Keys.EVENT_LOGS].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("||").filter { it.isNotBlank() }
    }
    val customAccentArgb: Flow<Long?> = context.oretmDataStore.data.map { it[Keys.CUSTOM_ACCENT_ARGB] }
    val customBgArgb: Flow<Long?> = context.oretmDataStore.data.map { it[Keys.CUSTOM_BG_ARGB] }
    val hideSystemFiles: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.HIDE_SYSTEM_FILES] ?: false }
    val hideAlbumsScreenshots: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.HIDE_ALBUMS_SCREENSHOTS] ?: false }
    val privacyConsentAccepted: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.PRIVACY_CONSENT] ?: true }
    val developerUnlocked: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.DEVELOPER_UNLOCKED] ?: false }
    val fpsOverlayEnabled: Flow<Boolean> = context.oretmDataStore.data.map { it[Keys.FPS_OVERLAY] ?: false }

    val explorerSettings: Flow<ExplorerSettings> = context.oretmDataStore.data.map { p ->
        ExplorerSettings(
            dualPaneMode = p[Keys.DUAL_PANE] ?: false,
            dynamicToolbarColor = p[Keys.DYNAMIC_TOOLBAR] ?: false,
            showFab = p[Keys.SHOW_FAB] ?: true,
            translucentFab = p[Keys.TRANSLUCENT_FAB] ?: false,
            showParentDotDot = p[Keys.SHOW_PARENT_DOTDOT] ?: true,
            showFileSize = p[Keys.SHOW_FILE_SIZE] ?: true,
            showModifiedDate = p[Keys.SHOW_MOD_DATE] ?: true,
            showModifiedTime = p[Keys.SHOW_MOD_TIME] ?: true,
            thumbImages = p[Keys.THUMB_IMAGES] ?: true,
            thumbPdf = p[Keys.THUMB_PDF] ?: true,
            thumbVideo = p[Keys.THUMB_VIDEO] ?: true,
            thumbAudioCovers = p[Keys.THUMB_AUDIO] ?: true,
            thumbApkIcons = p[Keys.THUMB_APK] ?: true,
            thumbInArchives = p[Keys.THUMB_ARCHIVES] ?: false,
            squareThumbnails = p[Keys.SQUARE_THUMBS] ?: false,
            directArchiveOpen = p[Keys.DIRECT_ARCHIVE_OPEN] ?: true,
            zipCompressionLevel = ZipCompressionLevel.entries.firstOrNull { it.id == p[Keys.ZIP_LEVEL] } ?: ZipCompressionLevel.NORMAL,
            sevenZipLevel = ZipCompressionLevel.entries.firstOrNull { it.id == p[Keys.SEVENZ_LEVEL] } ?: ZipCompressionLevel.NORMAL,
            zipCharset = ZipCharset.entries.firstOrNull { it.id == p[Keys.ZIP_CHARSET] } ?: ZipCharset.UTF8,
            sevenZipMethod = SevenZipMethod.entries.firstOrNull { it.id == p[Keys.SEVENZ_METHOD] } ?: SevenZipMethod.LZMA2,
            solidArchive7z = p[Keys.SOLID_7Z] ?: true,
        )
    }

    val developerSettings: Flow<DeveloperSettings> = context.oretmDataStore.data.map { p ->
        DeveloperSettings(
            fpsOverlay = p[Keys.FPS_OVERLAY] ?: false,
            cpuRamOverlay = p[Keys.DEV_CPU_RAM_HUD] ?: false,
            layoutBoundsOverlay = p[Keys.DEV_LAYOUT_BOUNDS] ?: false,
            logFilter = LogSeverity.entries.firstOrNull { it.tag == p[Keys.DEV_LOG_FILTER] } ?: LogSeverity.ALL,
            fastAndroidDataMode = p[Keys.DEV_FAST_ANDROID_DATA] ?: false,
            emulateRootSu = p[Keys.DEV_EMULATE_ROOT] ?: false,
            fixSelinuxContext = p[Keys.DEV_FIX_SELINUX] ?: false,
            archiveCpuThreads = (p[Keys.DEV_ARCHIVE_THREADS] ?: 4).coerceIn(1, 8),
            experimentalUltraCompression = p[Keys.DEV_ULTRA_COMP] ?: false,
            parallelTarGzOps = p[Keys.DEV_PARALLEL_TARGZ] ?: false,
            showHiddenSystemFiles = p[Keys.DEV_SHOW_HIDDEN_SYS] ?: false,
            simulateDiskFull99 = p[Keys.DEV_SIM_DISK_FULL] ?: false,
        )
    }

    suspend fun updateExplorerSettings(transform: (ExplorerSettings) -> ExplorerSettings) {
        val current = explorerSettings.first()
        val next = transform(current)
        context.oretmDataStore.edit { p ->
            p[Keys.DUAL_PANE] = next.dualPaneMode
            p[Keys.DYNAMIC_TOOLBAR] = next.dynamicToolbarColor
            p[Keys.SHOW_FAB] = next.showFab
            p[Keys.TRANSLUCENT_FAB] = next.translucentFab
            p[Keys.SHOW_PARENT_DOTDOT] = next.showParentDotDot
            p[Keys.SHOW_FILE_SIZE] = next.showFileSize
            p[Keys.SHOW_MOD_DATE] = next.showModifiedDate
            p[Keys.SHOW_MOD_TIME] = next.showModifiedTime
            p[Keys.THUMB_IMAGES] = next.thumbImages
            p[Keys.THUMB_PDF] = next.thumbPdf
            p[Keys.THUMB_VIDEO] = next.thumbVideo
            p[Keys.THUMB_AUDIO] = next.thumbAudioCovers
            p[Keys.THUMB_APK] = next.thumbApkIcons
            p[Keys.THUMB_ARCHIVES] = next.thumbInArchives
            p[Keys.SQUARE_THUMBS] = next.squareThumbnails
            p[Keys.DIRECT_ARCHIVE_OPEN] = next.directArchiveOpen
            p[Keys.ZIP_LEVEL] = next.zipCompressionLevel.id
            p[Keys.SEVENZ_LEVEL] = next.sevenZipLevel.id
            p[Keys.ZIP_CHARSET] = next.zipCharset.id
            p[Keys.SEVENZ_METHOD] = next.sevenZipMethod.id
            p[Keys.SOLID_7Z] = next.solidArchive7z
        }
    }

    suspend fun updateDeveloperSettings(transform: (DeveloperSettings) -> DeveloperSettings) {
        val current = developerSettings.first()
        val next = transform(current)
        context.oretmDataStore.edit { p ->
            p[Keys.FPS_OVERLAY] = next.fpsOverlay
            p[Keys.DEV_CPU_RAM_HUD] = next.cpuRamOverlay
            p[Keys.DEV_LAYOUT_BOUNDS] = next.layoutBoundsOverlay
            p[Keys.DEV_LOG_FILTER] = next.logFilter.tag
            p[Keys.DEV_FAST_ANDROID_DATA] = next.fastAndroidDataMode
            p[Keys.DEV_EMULATE_ROOT] = next.emulateRootSu
            p[Keys.DEV_FIX_SELINUX] = next.fixSelinuxContext
            p[Keys.DEV_ARCHIVE_THREADS] = next.archiveCpuThreads.coerceIn(1, 8)
            p[Keys.DEV_ULTRA_COMP] = next.experimentalUltraCompression
            p[Keys.DEV_PARALLEL_TARGZ] = next.parallelTarGzOps
            p[Keys.DEV_SHOW_HIDDEN_SYS] = next.showHiddenSystemFiles
            p[Keys.DEV_SIM_DISK_FULL] = next.simulateDiskFull99
        }
    }

    suspend fun resetDeveloperSettings() {
        context.oretmDataStore.edit { p ->
            p[Keys.FPS_OVERLAY] = false
            p[Keys.DEV_CPU_RAM_HUD] = false
            p[Keys.DEV_LAYOUT_BOUNDS] = false
            p[Keys.DEV_LOG_FILTER] = LogSeverity.ALL.tag
            p[Keys.DEV_FAST_ANDROID_DATA] = false
            p[Keys.DEV_EMULATE_ROOT] = false
            p[Keys.DEV_FIX_SELINUX] = false
            p[Keys.DEV_ARCHIVE_THREADS] = 4
            p[Keys.DEV_ULTRA_COMP] = false
            p[Keys.DEV_PARALLEL_TARGZ] = false
            p[Keys.DEV_SHOW_HIDDEN_SYS] = false
            p[Keys.DEV_SIM_DISK_FULL] = false
        }
    }

    suspend fun exportRawConfigJson(): String {
        val prefs = context.oretmDataStore.data.first()
        val json = JSONObject()
        prefs.asMap().forEach { (k, v) ->
            // Exclude secret vault hash/salt/backup key from raw JSON editor
            if (k.name !in setOf("vault_pin_hash", "vault_pin_salt", "backup_aes_key")) {
                json.put(k.name, v.toString())
            }
        }
        return json.toString(2)
    }

    suspend fun importRawConfigJson(raw: String): Result<Int> = runCatching {
        val obj = JSONObject(raw)
        var updated = 0
        context.oretmDataStore.edit { p ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val valStr = obj.optString(key)
                when (key) {
                    "language_code" -> { p[Keys.LANGUAGE] = valStr; updated++ }
                    "theme_mode_v2" -> { p[Keys.THEME_MODE] = valStr; updated++ }
                    "accent_color" -> { p[Keys.ACCENT_COLOR] = valStr; updated++ }
                    "font_scale" -> { p[Keys.FONT_SCALE] = valStr; updated++ }
                    "exp_dual_pane" -> { p[Keys.DUAL_PANE] = valStr.toBoolean(); updated++ }
                    "exp_show_fab" -> { p[Keys.SHOW_FAB] = valStr.toBoolean(); updated++ }
                    "exp_square_thumbs" -> { p[Keys.SQUARE_THUMBS] = valStr.toBoolean(); updated++ }
                    "exp_zip_charset" -> { p[Keys.ZIP_CHARSET] = valStr; updated++ }
                    "dev_archive_threads" -> { valStr.toIntOrNull()?.let { p[Keys.DEV_ARCHIVE_THREADS] = it.coerceIn(1, 8); updated++ } }
                    "fps_overlay_enabled" -> { p[Keys.FPS_OVERLAY] = valStr.toBoolean(); updated++ }
                    "dev_cpu_ram_hud" -> { p[Keys.DEV_CPU_RAM_HUD] = valStr.toBoolean(); updated++ }
                    "dev_layout_bounds" -> { p[Keys.DEV_LAYOUT_BOUNDS] = valStr.toBoolean(); updated++ }
                    "dev_sim_disk_full" -> { p[Keys.DEV_SIM_DISK_FULL] = valStr.toBoolean(); updated++ }
                    "show_hidden_files" -> { p[Keys.SHOW_HIDDEN] = valStr.toBoolean(); updated++ }
                }
            }
        }
        updated
    }

    suspend fun setLanguage(code: String) { context.oretmDataStore.edit { it[Keys.LANGUAGE] = code } }
    suspend fun setThemeMode(mode: AppThemeMode) { context.oretmDataStore.edit { it[Keys.THEME_MODE] = mode.id } }
    suspend fun setFolderStyle(style: FolderIconStyle) { context.oretmDataStore.edit { it[Keys.FOLDER_STYLE] = style.id } }
    suspend fun setAccentOption(opt: AccentColorOption) { context.oretmDataStore.edit { it[Keys.ACCENT_COLOR] = opt.id } }
    suspend fun setFontScale(opt: FontScaleOption) { context.oretmDataStore.edit { it[Keys.FONT_SCALE] = opt.id } }
    suspend fun setDefaultTab(tab: MainTab) { context.oretmDataStore.edit { it[Keys.DEFAULT_TAB] = tab.id } }
    suspend fun setSortOption(option: SortOption) { context.oretmDataStore.edit { it[Keys.SORT_OPTION] = option.id } }
    suspend fun setSortAscending(asc: Boolean) { context.oretmDataStore.edit { it[Keys.SORT_ASCENDING] = asc } }
    suspend fun setViewMode(mode: ViewMode) { context.oretmDataStore.edit { it[Keys.VIEW_MODE] = mode.id; it[Keys.GRID_VIEW] = (mode == ViewMode.GRID) } }
    suspend fun setShowHiddenFiles(show: Boolean) { context.oretmDataStore.edit { it[Keys.SHOW_HIDDEN] = show } }
    suspend fun setGridView(grid: Boolean) { context.oretmDataStore.edit { it[Keys.GRID_VIEW] = grid } }
    suspend fun setPermissionPromptShown(shown: Boolean) { context.oretmDataStore.edit { it[Keys.PERMISSION_PROMPT_SHOWN] = shown } }
    suspend fun setOnboardingCompleted(done: Boolean) { context.oretmDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = done } }
    suspend fun setAppLockEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled } }
    suspend fun setBiometricEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled } }
    suspend fun setVaultE2eEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.VAULT_E2E_ENABLED] = enabled } }
    suspend fun setHideIpEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.PRIVACY_HIDE_IP] = enabled } }
    suspend fun setMetadataStripEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.METADATA_STRIP] = enabled } }
    suspend fun setTelemetryEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.TELEMETRY_ENABLED] = enabled } }
    suspend fun setCrashReportsEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.CRASH_REPORTS_ENABLED] = enabled } }
    suspend fun setPhotoBackupEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.PHOTO_BACKUP_ENABLED] = enabled } }
    suspend fun setCustomAccentArgb(argb: Long?) {
        context.oretmDataStore.edit { if (argb == null) it.remove(Keys.CUSTOM_ACCENT_ARGB) else it[Keys.CUSTOM_ACCENT_ARGB] = argb }
    }
    suspend fun setCustomBgArgb(argb: Long?) {
        context.oretmDataStore.edit { if (argb == null) it.remove(Keys.CUSTOM_BG_ARGB) else it[Keys.CUSTOM_BG_ARGB] = argb }
    }
    suspend fun setHideSystemFiles(hide: Boolean) { context.oretmDataStore.edit { it[Keys.HIDE_SYSTEM_FILES] = hide } }
    suspend fun setHideAlbumsScreenshots(hide: Boolean) { context.oretmDataStore.edit { it[Keys.HIDE_ALBUMS_SCREENSHOTS] = hide } }
    suspend fun setPrivacyConsentAccepted(accepted: Boolean) { context.oretmDataStore.edit { it[Keys.PRIVACY_CONSENT] = accepted } }
    suspend fun setDeveloperUnlocked(unlocked: Boolean) { context.oretmDataStore.edit { it[Keys.DEVELOPER_UNLOCKED] = unlocked } }
    suspend fun setFpsOverlayEnabled(enabled: Boolean) { context.oretmDataStore.edit { it[Keys.FPS_OVERLAY] = enabled } }

    suspend fun toggleFavorite(path: String): Boolean {
        var isNowFav = false
        context.oretmDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: emptySet()
            if (path in current) {
                prefs[Keys.FAVORITES] = current - path
                isNowFav = false
            } else {
                prefs[Keys.FAVORITES] = current + path
                isNowFav = true
            }
        }
        return isNowFav
    }

    suspend fun appendEventLog(message: String, severity: LogSeverity = LogSeverity.INFO) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val entry = "[$ts] [${severity.tag}] $message"
        context.oretmDataStore.edit { prefs ->
            val current = prefs[Keys.EVENT_LOGS].orEmpty()
                .split("||")
                .filter { it.isNotBlank() }
                .toMutableList()
            current.add(0, entry)
            prefs[Keys.EVENT_LOGS] = current.take(120).joinToString("||")
        }
    }

    suspend fun clearEventLogs() {
        context.oretmDataStore.edit { it[Keys.EVENT_LOGS] = "" }
    }

    suspend fun getOrCreateBackupKey(): ByteArray {
        val existing = context.oretmDataStore.data.first()[Keys.BACKUP_KEY_B64]
        if (!existing.isNullOrEmpty()) return Base64.decode(existing, Base64.NO_WRAP)
        val key = ByteArray(32).also { SecureRandom().nextBytes(it) }
        context.oretmDataStore.edit { it[Keys.BACKUP_KEY_B64] = Base64.encodeToString(key, Base64.NO_WRAP) }
        return key
    }

    suspend fun isWorkspaceSeeded(): Boolean =
        context.oretmDataStore.data.first()[Keys.WORKSPACE_SEEDED] ?: false

    suspend fun markWorkspaceSeeded() {
        context.oretmDataStore.edit { it[Keys.WORKSPACE_SEEDED] = true }
    }

    suspend fun setVaultPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = hashPin(pin, salt)
        context.oretmDataStore.edit { prefs ->
            prefs[Keys.VAULT_PIN_SALT] = Base64.encodeToString(salt, Base64.NO_WRAP)
            prefs[Keys.VAULT_PIN_HASH] = Base64.encodeToString(hash, Base64.NO_WRAP)
        }
    }

    suspend fun verifyVaultPin(pin: String): Boolean {
        val prefs = context.oretmDataStore.data.first()
        val saltB64 = prefs[Keys.VAULT_PIN_SALT] ?: return false
        val hashB64 = prefs[Keys.VAULT_PIN_HASH] ?: return false
        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expectedHash = Base64.decode(hashB64, Base64.NO_WRAP)
        return constantTimeEquals(expectedHash, hashPin(pin, salt))
    }

    private fun hashPin(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 65536, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var result = 0
        for (i in a.indices) result = result or (a[i].toInt() xor b[i].toInt())
        return result == 0
    }
}
