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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExplorerSettings
import com.example.data.MainTab
import com.example.data.SevenZipMethod
import com.example.data.SortOption
import com.example.data.ZipCharset
import com.example.data.ZipCompressionLevel
import com.example.data.formatBytes
import com.example.i18n.SupportedLanguages
import com.example.ui.OretmUiState
import com.example.ui.components.OretmBouncySwitch
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.FolderIconStyle
import com.example.ui.theme.FontScaleOption
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.autoContrastOn

private val customBgSwatches = listOf(
    Color(0xFF000000), Color(0xFF0B0F1A), Color(0xFF140E24), Color(0xFF071A18),
    Color(0xFF1C0E15), Color(0xFF1A140B), Color(0xFF0D2137), Color(0xFF1B2430),
    Color(0xFFF1F5F9), Color(0xFFFFF8F1), Color(0xFFF0FDF4), Color(0xFFEEF2FF),
)

private val customAccentSwatches = listOf(
    Color(0xFF7C65FF), Color(0xFF2B7BFF), Color(0xFF00D2BE), Color(0xFF10B981),
    Color(0xFFF5B82E), Color(0xFFFF6B35), Color(0xFFF04452), Color(0xFFEC4899),
    Color(0xFF06B6D4), Color(0xFF6366F1), Color(0xFF84CC16), Color(0xFF14B8A6),
)

@Composable
fun SettingsScreen(
    state: OretmUiState,
    onBack: () -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleVaultE2e: (Boolean) -> Unit,
    onToggleHideIp: (Boolean) -> Unit,
    onToggleMetadataStrip: (Boolean) -> Unit,
    onToggleHideSystemFiles: (Boolean) -> Unit,
    onToggleHideAlbums: (Boolean) -> Unit,
    onToggleShowHidden: (Boolean) -> Unit,
    onTogglePrivacyConsent: (Boolean) -> Unit,
    onToggleTelemetry: (Boolean) -> Unit,
    onToggleCrashReports: (Boolean) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectFolderStyle: (FolderIconStyle) -> Unit,
    onSelectAccent: (AccentColorOption) -> Unit,
    onSetCustomAccent: (Long?) -> Unit,
    onSetCustomBg: (Long?) -> Unit,
    onSelectDefaultTab: (MainTab) -> Unit,
    onSelectFontScale: (FontScaleOption) -> Unit,
    onSelectSortOption: (SortOption) -> Unit,
    onToggleSortAscending: (Boolean) -> Unit,
    onUpdateExplorer: ((ExplorerSettings) -> ExplorerSettings) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onCleanJunk: () -> Unit,
    onShowEventLog: () -> Unit,
    onOpenVaultPinSetup: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenDeveloperMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.strings
    val exp = state.explorerSettings
    val extColors = LocalOretmColors.current
    val headerColor = extColors.sectionHeaderPurple

    var searchQuery by remember { mutableStateOf("") }
    var showCustomBgDialog by remember { mutableStateOf(false) }
    var showCustomAccentDialog by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf<String?>(null) }

    val q = searchQuery.trim().lowercase()
    fun matches(vararg keywords: String): Boolean =
        q.isEmpty() || keywords.any { it.lowercase().contains(q) }

    // Section 1 visibility
    val showDualPane = matches("двухпанельный", "две вкладки", "dual pane", "split")
    val showThemes = matches("тема", "темы", "amoled", "proton", "obsidian", "midnight", "emerald", "light", "paper", "фон", "theme")
    val showAccent = matches("акцент", "цвет", "палитра", "accent", "color")
    val showToolbarColor = matches("панель инструментов", "динамический", "toolbar", "цвет")
    val showFolderStyle = matches("папки", "стиль папок", "жёлтые", "неон", "минимализм", "folder")
    val showFab = matches("плавающая кнопка", "fab", "быстрого действия", "+")
    val showTranslucentFab = matches("полупрозрачная", "прозрачная", "fab", "кнопка")
    val showDefaultTab = matches("вкладка по умолчанию", "tab", "экран", "главная")
    val showFontSize = matches("размер шрифта", "шрифт", "font", "мелкий", "крупный")
    val anySec1 = showDualPane || showThemes || showAccent || showToolbarColor || showFolderStyle || showFab || showTranslucentFab || showDefaultTab || showFontSize

    // Section 2 visibility
    val showSort = matches("сортировка", "убыванию", "возрастанию", "sort", "по умолчанию")
    val showDotDot = matches("..", "уровень выше", "родительская", "parent")
    val showSize = matches("размер файлов", "size", "размер")
    val showDate = matches("дата изменения", "дата", "date")
    val showTime = matches("время изменения", "время", "time")
    val showThumbImg = matches("эскизы изображений", "изображения", "превью", "фото", "thumbnail")
    val showThumbPdf = matches("эскизы pdf", "pdf", "документы")
    val showThumbVideo = matches("эскизы видео", "видео", "video")
    val showThumbAudio = matches("обложки альбомов", "аудио", "музыка", "audio")
    val showThumbApk = matches("значки apk", "apk", "иконки apk")
    val showThumbArch = matches("эскизы внутри архивов", "архивы", "zip", "rar")
    val showSquareThumb = matches("квадратные эскизы", "квадрат", "square")
    val showDisplayFilter = matches("скрыть системные", "альбомы", "снимки экрана", "скрытые файлы")
    val anySec2 = showSort || showDotDot || showSize || showDate || showTime || showThumbImg || showThumbPdf || showThumbVideo || showThumbAudio || showThumbApk || showThumbArch || showSquareThumb || showDisplayFilter

    // Section 3 visibility
    val showDirectOpen = matches("прямое открытие", "без распаковки", "архив", "direct")
    val showZipLevel = matches("уровень сжатия zip", "zip", "сжатие", "store", "быстрый", "максимальный")
    val show7zLevel = matches("уровень сжатия 7z", "7z", "сжатие")
    val showZipCharset = matches("кодировка", "utf-8", "cp866", "windows-1251", "кириллица", "charset")
    val show7zMethod = matches("метод сжатия", "lzma", "lzma2", "7z")
    val showSolid7z = matches("непрерывный архив", "solid", "7z")
    val anySec3 = showDirectOpen || showZipLevel || show7zLevel || showZipCharset || show7zMethod || showSolid7z

    // Section 4 visibility
    val showPinBio = matches("pin", "биометрия", "блокировка", "пароль", "отпечаток", "lock")
    val showVaultE2e = matches("сейф", "шифрование", "aes", "e2e", "vault")
    val showHideIpExif = matches("ip", "exif", "метаданные", "приватность", "скрывать")
    val showConsent = matches("согласие", "отзыв", "телеметрия", "ошибки", "telemetry", "crash")
    val showCache = matches("кэш", "очистка", "мусор", "cache", "логи", "обучение", "onboarding")
    val showLang = matches("язык", "language", "русский", "english", "11")
    val showAboutLegal = matches("о приложении", "ziordr", "политика", "условия", "разработчик", "developer", "about")
    val anySec4 = showPinBio || showVaultE2e || showHideIpExif || showConsent || showCache || showLang || showAboutLegal

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // Instant Search Bar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, extColors.subtleBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = "Search settings",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Поиск по настройкам (ZIP, тема, эскизы...)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().testTag("settings_search_input"),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        if (!anySec1 && !anySec2 && !anySec3 && !anySec4) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "По запросу «$searchQuery» ничего не найдено",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // ============================================================
        // РАЗДЕЛ 1 — ИНТЕРФЕЙС И КАСТОМИЗАЦИЯ
        // ============================================================
        if (anySec1) {
            item { SectionHeader("Интерфейс и Кастомизация", Icons.Outlined.Palette, headerColor) }
            item {
                SettingsCard {
                    var needsDivider = false

                    if (showDualPane) {
                        SettingSwitchRow(
                            title = "Двухпанельный режим",
                            description = "Две вкладки проводника рядом для быстрого переноса",
                            checked = exp.dualPaneMode,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(dualPaneMode = v) } },
                            testTag = "opt_dual_pane",
                        )
                        needsDivider = true
                    }

                    if (showThemes) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = "Темы оформления",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        val themes = listOf(
                            AppThemeMode.GRAPHITE to "Графит (ORETM)",
                            AppThemeMode.XIAOMI_DARK to "AMOLED Black",
                            AppThemeMode.PROTON_PURPLE to "Proton Purple",
                            AppThemeMode.OBSIDIAN to "Obsidian",
                            AppThemeMode.MIDNIGHT_BLUE to "Midnight",
                            AppThemeMode.PETRONAS to "Emerald",
                            AppThemeMode.LIGHT to "Light",
                            AppThemeMode.PAPER_WHITE to "Paper White",
                            AppThemeMode.CUSTOM to "Свой фон",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            themes.forEach { (mode, label) ->
                                val selected = state.themeMode == mode
                                val previewBg = if (mode == AppThemeMode.CUSTOM && state.customBgArgb != null) {
                                    Color(state.customBgArgb.toInt())
                                } else mode.previewBg
                                val previewCard = if (mode == AppThemeMode.CUSTOM && state.customBgArgb != null) {
                                    MaterialTheme.colorScheme.surface
                                } else mode.previewCard
                                ThemePreviewCard(
                                    label = label,
                                    bg = previewBg,
                                    card = previewCard,
                                    accent = MaterialTheme.colorScheme.primary,
                                    selected = selected,
                                    isCustom = mode == AppThemeMode.CUSTOM,
                                    onClick = {
                                        onSelectTheme(mode)
                                        if (mode == AppThemeMode.CUSTOM) showCustomBgDialog = true
                                    },
                                )
                            }
                        }
                        needsDivider = true
                    }

                    if (showAccent) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = s.optAccent,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AccentColorOption.entries.forEach { opt ->
                                val selected = state.customAccentArgb == null && state.accentOption == opt
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable {
                                            onSetCustomAccent(null)
                                            onSelectAccent(opt)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(opt.color)
                                            .border(
                                                if (selected) 3.dp else 1.dp,
                                                if (selected) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.25f),
                                                CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = autoContrastOn(opt.color), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { showCustomAccentDialog = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(if (state.customAccentArgb != null) 2.5.dp else 1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Outlined.Palette, contentDescription = "Custom color", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        needsDivider = true
                    }

                    if (showToolbarColor) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Цвет панели инструментов",
                            description = if (exp.dynamicToolbarColor) "Динамический (под цвет акцента)" else "По теме оформления",
                            checked = exp.dynamicToolbarColor,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(dynamicToolbarColor = v) } },
                        )
                        needsDivider = true
                    }

                    if (showFolderStyle) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = "Цвет и стиль папок",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ChoicePill("Классика", state.folderIconStyle == FolderIconStyle.CLASSIC_YELLOW, { onSelectFolderStyle(FolderIconStyle.CLASSIC_YELLOW) }, Modifier.weight(1f))
                            ChoicePill("Неон ORETM", state.folderIconStyle == FolderIconStyle.NEON_ORETM, { onSelectFolderStyle(FolderIconStyle.NEON_ORETM) }, Modifier.weight(1f))
                            ChoicePill("Минимализм", state.folderIconStyle == FolderIconStyle.MINIMAL, { onSelectFolderStyle(FolderIconStyle.MINIMAL) }, Modifier.weight(1f))
                        }
                        needsDivider = true
                    }

                    if (showFab) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Плавающая кнопка действия (+)",
                            description = "Быстрое создание папки, файла или архива",
                            checked = exp.showFab,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(showFab = v) } },
                        )
                        needsDivider = true
                    }

                    if (showTranslucentFab) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Полупрозрачная плавающая кнопка",
                            checked = exp.translucentFab,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(translucentFab = v) } },
                        )
                        needsDivider = true
                    }

                    if (showDefaultTab) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = "Вкладка по умолчанию",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ChoicePill(s.tabOverview, state.defaultTab == MainTab.OVERVIEW, { onSelectDefaultTab(MainTab.OVERVIEW) })
                            ChoicePill(s.tabRecent, state.defaultTab == MainTab.RECENT, { onSelectDefaultTab(MainTab.RECENT) })
                            ChoicePill(s.tabPhotos, state.defaultTab == MainTab.PHOTOS, { onSelectDefaultTab(MainTab.PHOTOS) })
                            ChoicePill(s.tabFiles, state.defaultTab == MainTab.FILES, { onSelectDefaultTab(MainTab.FILES) })
                        }
                        needsDivider = true
                    }

                    if (showFontSize) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = "Размер шрифта",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        // Fixed non-truncating font scale pills
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ChoicePill("Мелкий", state.fontScale == FontScaleOption.COMPACT, { onSelectFontScale(FontScaleOption.COMPACT) }, Modifier.weight(1f).testTag("font_compact"))
                            ChoicePill("Обычный", state.fontScale == FontScaleOption.NORMAL, { onSelectFontScale(FontScaleOption.NORMAL) }, Modifier.weight(1f).testTag("font_normal"))
                            ChoicePill("Крупный", state.fontScale == FontScaleOption.LARGE, { onSelectFontScale(FontScaleOption.LARGE) }, Modifier.weight(1f).testTag("font_large"))
                        }
                    }
                }
            }
        }

        // ============================================================
        // РАЗДЕЛ 2 — СПИСОК ФАЙЛОВ И ЭСКИЗЫ
        // ============================================================
        if (anySec2) {
            item { SectionHeader("Список файлов и Эскизы", Icons.Outlined.FormatListBulleted, headerColor) }
            item {
                SettingsCard {
                    var needsDivider = false

                    if (showSort) {
                        Text(
                            text = "Сортировка по умолчанию",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ChoicePill("Имя", state.sortOption == SortOption.NAME_ASC, { onSelectSortOption(SortOption.NAME_ASC) })
                            ChoicePill("Дата", state.sortOption == SortOption.DATE_DESC, { onSelectSortOption(SortOption.DATE_DESC) })
                            ChoicePill("Размер", state.sortOption == SortOption.SIZE_DESC, { onSelectSortOption(SortOption.SIZE_DESC) })
                            ChoicePill("Тип", state.sortOption == SortOption.TYPE_ASC, { onSelectSortOption(SortOption.TYPE_ASC) })
                        }
                        SettingSwitchRow(
                            title = "Сортировать по убыванию",
                            checked = !state.sortAscending,
                            onCheckedChange = { desc -> onToggleSortAscending(!desc) },
                        )
                        needsDivider = true
                    }

                    if (showDotDot) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Пункт «..» для перехода выше",
                            checked = exp.showParentDotDot,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(showParentDotDot = v) } },
                        )
                        needsDivider = true
                    }

                    if (showSize) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Показывать размер файлов",
                            checked = exp.showFileSize,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(showFileSize = v) } },
                        )
                        needsDivider = true
                    }

                    if (showDate) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Показывать дату изменения",
                            checked = exp.showModifiedDate,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(showModifiedDate = v) } },
                        )
                        needsDivider = true
                    }

                    if (showTime) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Показывать время изменения",
                            checked = exp.showModifiedTime,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(showModifiedTime = v) } },
                        )
                        needsDivider = true
                    }

                    if (showDisplayFilter) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Скрыть системные файлы и файлы приложений",
                            checked = state.hideSystemFiles,
                            onCheckedChange = onToggleHideSystemFiles,
                        )
                        CardDivider()
                        SettingSwitchRow(
                            title = "Скрыть альбомы и снимки экрана",
                            checked = state.hideAlbumsScreenshots,
                            onCheckedChange = onToggleHideAlbums,
                        )
                        CardDivider()
                        SettingSwitchRow(
                            title = "Показать скрытые файлы (.)",
                            checked = state.showHiddenFiles,
                            onCheckedChange = onToggleShowHidden,
                        )
                        needsDivider = true
                    }

                    if (showThumbImg) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow("Эскизы изображений", checked = exp.thumbImages, onCheckedChange = { v -> onUpdateExplorer { it.copy(thumbImages = v) } })
                        needsDivider = true
                    }
                    if (showThumbPdf) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow("Эскизы PDF-документов", checked = exp.thumbPdf, onCheckedChange = { v -> onUpdateExplorer { it.copy(thumbPdf = v) } })
                        needsDivider = true
                    }
                    if (showThumbVideo) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow("Эскизы видеофрагментов", checked = exp.thumbVideo, onCheckedChange = { v -> onUpdateExplorer { it.copy(thumbVideo = v) } })
                        needsDivider = true
                    }
                    if (showThumbAudio) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow("Обложки альбомов аудио", checked = exp.thumbAudioCovers, onCheckedChange = { v -> onUpdateExplorer { it.copy(thumbAudioCovers = v) } })
                        needsDivider = true
                    }
                    if (showThumbApk) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow("Значки .APK-файлов", checked = exp.thumbApkIcons, onCheckedChange = { v -> onUpdateExplorer { it.copy(thumbApkIcons = v) } })
                        needsDivider = true
                    }
                    if (showThumbArch) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow("Эскизы внутри архивов", checked = exp.thumbInArchives, onCheckedChange = { v -> onUpdateExplorer { it.copy(thumbInArchives = v) } })
                        needsDivider = true
                    }
                    if (showSquareThumb) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow("Квадратные эскизы", checked = exp.squareThumbnails, onCheckedChange = { v -> onUpdateExplorer { it.copy(squareThumbnails = v) } })
                    }
                }
            }
        }

        // ============================================================
        // РАЗДЕЛ 3 — АРХИВАЦИЯ И СЖАТИЕ
        // ============================================================
        if (anySec3) {
            item { SectionHeader("Архивация и Сжатие", Icons.Outlined.Archive, headerColor) }
            item {
                SettingsCard {
                    var needsDivider = false

                    if (showDirectOpen) {
                        SettingSwitchRow(
                            title = "Прямое открытие файлов",
                            description = "Открывать мелкие файлы из архива без распаковки",
                            checked = exp.directArchiveOpen,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(directArchiveOpen = v) } },
                        )
                        needsDivider = true
                    }

                    if (showZipLevel) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = "Уровень сжатия ZIP",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ZipCompressionLevel.entries.forEach { lvl ->
                                ChoicePill(
                                    label = lvl.labelRu,
                                    selected = exp.zipCompressionLevel == lvl,
                                    onClick = { onUpdateExplorer { it.copy(zipCompressionLevel = lvl) } },
                                )
                            }
                        }
                        needsDivider = true
                    }

                    if (show7zLevel) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = "Уровень сжатия 7z",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ZipCompressionLevel.entries.forEach { lvl ->
                                ChoicePill(
                                    label = lvl.labelRu,
                                    selected = exp.sevenZipLevel == lvl,
                                    onClick = { onUpdateExplorer { it.copy(sevenZipLevel = lvl) } },
                                )
                            }
                        }
                        needsDivider = true
                    }

                    if (showZipCharset) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = "Кодировка символов ZIP",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ZipCharset.entries.forEach { cs ->
                                ChoicePill(
                                    label = cs.label,
                                    selected = exp.zipCharset == cs,
                                    onClick = { onUpdateExplorer { it.copy(zipCharset = cs) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        needsDivider = true
                    }

                    if (show7zMethod) {
                        if (needsDivider) CardDivider()
                        Text(
                            text = "Метод сжатия 7z",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SevenZipMethod.entries.forEach { method ->
                                ChoicePill(
                                    label = method.label,
                                    selected = exp.sevenZipMethod == method,
                                    onClick = { onUpdateExplorer { it.copy(sevenZipMethod = method) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        needsDivider = true
                    }

                    if (showSolid7z) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Непрерывный архив 7z (Solid)",
                            description = "Более высокая степень сжатия однотипных файлов",
                            checked = exp.solidArchive7z,
                            onCheckedChange = { v -> onUpdateExplorer { it.copy(solidArchive7z = v) } },
                        )
                    }
                }
            }
        }

        // ============================================================
        // РАЗДЕЛ 4 — БЕЗОПАСНОСТЬ, ПРИВАТНОСТЬ И О ПРИЛОЖЕНИИ
        // ============================================================
        if (anySec4) {
            item { SectionHeader("Безопасность, Приватность и О приложении", Icons.Outlined.Shield, headerColor) }
            item {
                SettingsCard {
                    var needsDivider = false

                    if (showPinBio) {
                        SettingSwitchRow(
                            title = s.optAppLock,
                            description = s.optAppLockDesc,
                            checked = state.appLockEnabled,
                            onCheckedChange = {
                                if (it && !state.vaultHasPin) onOpenVaultPinSetup()
                                else onToggleAppLock(it)
                            },
                        )
                        CardDivider()
                        SettingSwitchRow(title = s.optBiometric, checked = state.biometricEnabled, onCheckedChange = onToggleBiometric)
                        needsDivider = true
                    }

                    if (showVaultE2e) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(title = "Сквозное шифрование Сейфа (AES-256)", checked = state.vaultE2eEnabled, onCheckedChange = onToggleVaultE2e)
                        needsDivider = true
                    }

                    if (showHideIpExif) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(title = "Скрывать IP и метаданные", description = s.optHideIpDesc, checked = state.hideIpEnabled, onCheckedChange = onToggleHideIp)
                        CardDivider()
                        SettingSwitchRow(title = "Удалять EXIF при отправке фото", checked = state.metadataStripEnabled, onCheckedChange = onToggleMetadataStrip)
                        needsDivider = true
                    }

                    if (showConsent) {
                        if (needsDivider) CardDivider()
                        SettingSwitchRow(
                            title = "Отзыв согласия",
                            description = "Отключите, чтобы отозвать согласие с Политикой конфиденциальности.",
                            checked = state.privacyConsentAccepted,
                            onCheckedChange = onTogglePrivacyConsent,
                        )
                        CardDivider()
                        SettingSwitchRow(title = s.optTelemetry, checked = state.telemetryEnabled, onCheckedChange = onToggleTelemetry)
                        CardDivider()
                        SettingSwitchRow(title = s.optCrashReports, checked = state.crashReportsEnabled, onCheckedChange = onToggleCrashReports)
                    }
                }
            }

            if (showCache) {
                item {
                    SettingsCard(horizontalPadding = 0.dp) {
                        val junk = state.analytics?.junkBytes ?: 0L
                        NavRow("Очистка локального кэша · ${formatBytes(junk)}", onClick = onCleanJunk)
                        CardDivider(Modifier.padding(horizontal = 16.dp))
                        NavRow(s.optShowLog, onClick = onShowEventLog)
                        CardDivider(Modifier.padding(horizontal = 16.dp))
                        NavRow("Открыть обучение заново (8 слайдов)", accent = MaterialTheme.colorScheme.primary, onClick = onReplayOnboarding)
                    }
                }
            }

            if (showLang) {
                item {
                    Text(
                        text = "${s.settingsLanguage} (${SupportedLanguages.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = headerColor,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SupportedLanguages.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { lang ->
                                    ChoicePill(
                                        label = "${lang.flag}  ${lang.nativeName}",
                                        selected = state.languageCode == lang.code,
                                        onClick = { onSelectLanguage(lang.code) },
                                        modifier = Modifier.weight(1f).testTag("lang_${lang.code}"),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (showAboutLegal) {
                item {
                    SettingsCard(horizontalPadding = 0.dp) {
                        NavRow("О приложении ZIORDR Studio", onClick = onOpenAbout)
                        CardDivider(Modifier.padding(horizontal = 16.dp))
                        NavRow("Политика конфиденциальности") { showLegalDialog = "privacy" }
                        CardDivider(Modifier.padding(horizontal = 16.dp))
                        NavRow("Условия использования") { showLegalDialog = "terms" }
                        if (state.developerUnlocked) {
                            CardDivider(Modifier.padding(horizontal = 16.dp))
                            NavRow(
                                title = "⚙️ Для разработчиков",
                                accent = MaterialTheme.colorScheme.primary,
                                onClick = onOpenDeveloperMenu,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomBgDialog) {
        ColorPaletteDialog(
            title = "Выберите кастомный фон",
            swatches = customBgSwatches,
            onPick = { color ->
                onSetCustomBg(color.toArgb().toLong() and 0xFFFFFFFFL)
                onSelectTheme(AppThemeMode.CUSTOM)
                showCustomBgDialog = false
            },
            onDismiss = { showCustomBgDialog = false },
        )
    }

    if (showCustomAccentDialog) {
        ColorPaletteDialog(
            title = "Выберите цвет акцента",
            swatches = customAccentSwatches,
            onPick = { color ->
                onSetCustomAccent(color.toArgb().toLong() and 0xFFFFFFFFL)
                showCustomAccentDialog = false
            },
            onDismiss = { showCustomAccentDialog = false },
        )
    }

    showLegalDialog?.let { kind ->
        AlertDialog(
            onDismissRequest = { showLegalDialog = null },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = { Text(if (kind == "privacy") "Политика конфиденциальности" else "Условия использования", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (kind == "privacy") {
                        "Все ваши файлы остаются только на вашем устройстве. ORETM Files Conductor не передаёт пользовательские данные на внешние серверы и защищает Сейф шифрованием AES-256-GCM."
                    } else {
                        "Используя ORETM Files Conductor, вы самостоятельно управляете локальными файлами, архивами и передачами Wi-Fi FTP."
                    }
                )
            },
            confirmButton = { TextButton(onClick = { showLegalDialog = null }) { Text("Закрыть") } },
        )
    }
}

@Composable
private fun SettingsCard(
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val extColors = LocalOretmColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, extColors.subtleBorder.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
    ) {
        Column(modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 4.dp), content = content)
    }
}

@Composable
private fun CardDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        color = LocalOretmColors.current.subtleBorder.copy(alpha = 0.35f),
    )
}

@Composable
private fun SectionHeader(title: String, icon: ImageVector, color: Color) {
    Row(
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(7.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String? = null,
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
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (description != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp,
                )
            }
        }
        OretmBouncySwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun NavRow(
    title: String,
    accent: Color? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = accent ?: MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = accent ?: MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else extColors.subtleBorder,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ColorPaletteDialog(
    title: String,
    swatches: List<Color>,
    onPick: (Color) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                swatches.chunked(4).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { swatch ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    .clickable { onPick(swatch) },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Готово") } },
    )
}

@Composable
private fun ThemePreviewCard(
    label: String,
    bg: Color,
    card: Color,
    accent: Color,
    selected: Boolean,
    isCustom: Boolean,
    onClick: () -> Unit,
) {
    val labelColor = autoContrastOn(bg)
    Column(
        modifier = Modifier
            .width(104.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(card)
                .padding(8.dp),
        ) {
            if (isCustom) {
                Icon(Icons.Outlined.Palette, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp).align(Alignment.Center))
            } else {
                Box(modifier = Modifier.width(34.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(accent).align(Alignment.TopStart))
                Box(modifier = Modifier.fillMaxWidth(0.75f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(labelColor.copy(alpha = 0.35f)).align(Alignment.BottomStart))
            }
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
