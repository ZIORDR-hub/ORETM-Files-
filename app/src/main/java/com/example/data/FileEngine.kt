package com.example.data

import android.Manifest
import android.app.ActivityManager
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.PI
import kotlin.math.sin

class FileEngine(private val context: Context) {

    val workspaceRoot: File
        get() {
            val base = context.getExternalFilesDir(null) ?: context.filesDir
            return File(base, "ORETM_Workspace").apply { if (!exists()) mkdirs() }
        }

    val recycleBinDir: File
        get() = File(workspaceRoot, ".\$recycle_bin\$").apply { if (!exists()) mkdirs() }

    val vaultRoot: File
        get() = File(context.filesDir, ".oretm_vault").apply {
            if (!exists()) mkdirs()
            val noMedia = File(this, ".nomedia")
            if (!noMedia.exists()) noMedia.createNewFile()
        }

    val encryptedBackupDir: File
        get() = File(context.filesDir, ".oretm_e2e_backup").apply {
            if (!exists()) mkdirs()
            val noMedia = File(this, ".nomedia")
            if (!noMedia.exists()) noMedia.createNewFile()
        }

    private val junkExtensions = setOf("tmp", "bak", "old", "part", "chk", "log")

    fun hasAllFilesAccess(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }

    fun hasAnyMediaPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            hasAllFilesAccess()
        }

    /** Returns real device root when permission is granted, else ORETM_Workspace */
    val activeRoot: File
        get() = if (hasAllFilesAccess()) Environment.getExternalStorageDirectory() else workspaceRoot

    private fun scanRoots(): List<File> {
        val list = mutableListOf<File>()
        if (hasAllFilesAccess()) {
            val ext = Environment.getExternalStorageDirectory()
            listOf(
                "DCIM",
                "Pictures",
                "Download",
                "Documents",
                "Movies",
                "Music",
                "Recordings",
                "Telegram",
                "WhatsApp",
                "Screenshots",
                "Bluetooth",
                "MIUI/Gallery",
                "Android/media/com.whatsapp/WhatsApp/Media",
                "Android/media/com.whatsapp.w4b/WhatsApp Business/Media",
                "Android/media/org.telegram.messenger/Telegram",
                "Android/media/org.telegram.plus/Telegram",
            ).forEach { rel ->
                val f = File(ext, rel)
                if (f.exists() && f.isDirectory) list.add(f)
            }
        }
        list.add(workspaceRoot)
        return list.distinctBy { it.absolutePath }
    }

    suspend fun ensureWorkspaceSeeded(prefs: PreferencesRepository) = withContext(Dispatchers.IO) {
        if (prefs.isWorkspaceSeeded()) return@withContext
        val root = workspaceRoot
        recycleBinDir // Ensure .$recycle_bin$ exists right away as shown in My Files design!
        val docs = File(root, "Documents").apply { mkdirs() }
        val images = File(root, "Images").apply { mkdirs() }
        val camera = File(root, "DCIM/Camera").apply { mkdirs() }
        val screenshots = File(root, "Pictures/Screenshots").apply { mkdirs() }
        val recordings = File(root, "Recordings").apply { mkdirs() }
        val audio = File(root, "Audio").apply { mkdirs() }
        val archives = File(root, "Archives").apply { mkdirs() }
        val downloads = File(root, "Download").apply { mkdirs() }
        val project = File(root, "Projects/ORETM_Conductor").apply { mkdirs() }
        val debugFolder = File(root, "app-debug").apply { mkdirs() }

        File(docs, "ORETM_Ecosystem_Overview.md").writeText(
            """
            # ORETM Files Conductor
            **Studio:** ZIORDR Studio
            **Edition:** Xiaomi Files × Proton Drive Fusion

            ## Core Capabilities
            - Full real Android device storage access (Download, DCIM, Documents, Music, Pictures)
            - AES-256-GCM End-to-End Encrypted Photo & Video Backup
            - Hidden Recoverable Recycle Bin (.${'$'}recycle_bin${'$'})
            - PIN-protected ORETM Vault with PBKDF2-SHA256 hashing
            - Built-in ZIP archive inspector, extractor & compressor
            - Real APK Inspector, Image/Video/Audio/Code Viewers
            - 5 Themes: Xiaomi Dark, Proton Purple, Obsidian, Light, Petronas Malaysia
            - 11 Interface Languages & smooth 60 FPS cubic-bezier transitions
            """.trimIndent()
        )

        File(project, "MainConfig.json").writeText(
            """
            {
              "app": "ORETM Files Conductor",
              "studio": "ZIORDR Studio",
              "themes": ["xiaomi_dark", "proton_purple", "obsidian", "light", "petronas"],
              "e2eCipher": "AES-256-GCM",
              "languages": ["ru", "en", "de", "ms", "zh", "fr", "es", "pt", "ja", "ko", "tr"]
            }
            """.trimIndent()
        )

        File(downloads, "build-apk.yml").writeText(
            """
            name: Build ORETM Files APK
            on:
              push:
                branches: [ main, master ]
              workflow_dispatch:
            jobs:
              build:
                runs-on: ubuntu-latest
                steps:
                  - uses: actions/checkout@v4
                  - uses: actions/setup-java@v4
                    with:
                      distribution: 'temurin'
                      java-version: '21'
                  - run: ./gradlew assembleDebug
                  - uses: actions/upload-artifact@v4
                    with:
                      name: oretm-files-debug-apk
                      path: app/build/outputs/apk/debug/app-debug.apk
            """.trimIndent()
        )

        File(debugFolder, "release_manifest.txt").writeText("ORETM Files Conductor Debug Build • ZIORDR Studio")

        // Real bundled images copied to workspace folders for immediate thumbnail preview
        copyRawDrawableToFile(R.drawable.img_oretm_banner_1798214276080, File(images, "ORETM_Glass_Waves_4K.jpg"))
        copyRawDrawableToFile(R.drawable.img_vault_emblem_1798214273772, File(camera, "ORETM_Vault_Titanium.jpg"))
        copyRawDrawableToFile(R.drawable.oretm_icon_fg_1798214273158, File(screenshots, "ORETM_Brand_Mark.jpg"))

        // Real playable PCM WAV audio chime
        writeChimeWav(File(audio, "ORETM_Startup_Chime.wav"))
        writeChimeWav(File(recordings, "Voice_Note_001.wav"))

        // Real nested ZIP archive
        compressFilesToZip(listOf(docs, project), File(archives, "ORETM_UI_Starter_Kit.zip"))

        // Seed tiny real temp cache so 1-tap cleanup reports real MB reclaimed
        val tempDir = File(context.cacheDir, "oretm_thumbnails").apply { mkdirs() }
        File(tempDir, "thumb_cache_01.tmp").writeBytes(ByteArray(180 * 1024) { (it % 127).toByte() })
        File(tempDir, "thumb_cache_02.tmp").writeBytes(ByteArray(240 * 1024) { (it % 97).toByte() })
        File(context.cacheDir, "index_buffer.log").writeText("ORETM Indexer warmup entry\n".repeat(900))

        prefs.markWorkspaceSeeded()
        prefs.appendEventLog("ORETM Workspace initialized")
    }

    private fun copyRawDrawableToFile(resId: Int, target: File) {
        if (target.exists()) return
        context.resources.openRawResource(resId).use { input ->
            FileOutputStream(target).use { output -> input.copyTo(output) }
        }
    }

    private fun writeChimeWav(target: File) {
        if (target.exists()) return
        val sampleRate = 22050
        val durationSec = 1.6
        val numSamples = (sampleRate * durationSec).toInt()
        val dataSize = numSamples * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }
        val samples = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = when {
                t < 0.04 -> t / 0.04
                else -> (1.0 - (t - 0.04) / (durationSec - 0.04)).coerceAtLeast(0.0)
            }
            val freq = if (t < 0.45) 523.25 else if (t < 0.9) 659.25 else 783.99
            val value = (sin(2.0 * PI * freq * t) * 0.45 + sin(2.0 * PI * freq * 2.0 * t) * 0.12) * env
            samples.putShort((value * Short.MAX_VALUE).toInt().toShort())
        }
        FileOutputStream(target).use { out ->
            out.write(header.array())
            out.write(samples.array())
        }
    }

    suspend fun getStorageAnalytics(): StorageAnalytics = withContext(Dispatchers.IO) {
        val statPath = Environment.getExternalStorageDirectory()?.absolutePath
            ?: context.getExternalFilesDir(null)?.absolutePath
            ?: Environment.getDataDirectory().absolutePath
        val stat = StatFs(statPath)
        val total = stat.totalBytes
        val free = stat.availableBytes
        val used = (total - free).coerceAtLeast(0L)

        val allFiles = collectAllFilesLimited(scanRoots(), maxFiles = 2000)
        val catBytes = mutableMapOf<FileCategory, Long>()
        val catCounts = mutableMapOf<FileCategory, Int>()
        FileCategory.entries.forEach { catBytes[it] = 0L; catCounts[it] = 0 }

        val weekAgo = System.currentTimeMillis() - 7L * 86_400_000L
        var workspaceBytes = 0L
        for (file in allFiles) {
            workspaceBytes += file.sizeBytes
            file.category?.let { cat ->
                catBytes[cat] = (catBytes[cat] ?: 0L) + file.sizeBytes
                catCounts[cat] = (catCounts[cat] ?: 0) + 1
            }
            if (file.path.contains("/Download", ignoreCase = true)) {
                catBytes[FileCategory.DOWNLOADS] = (catBytes[FileCategory.DOWNLOADS] ?: 0L) + file.sizeBytes
                catCounts[FileCategory.DOWNLOADS] = (catCounts[FileCategory.DOWNLOADS] ?: 0) + 1
            }
            if (file.lastModified >= weekAgo) {
                catBytes[FileCategory.RECENT] = (catBytes[FileCategory.RECENT] ?: 0L) + file.sizeBytes
                catCounts[FileCategory.RECENT] = (catCounts[FileCategory.RECENT] ?: 0) + 1
            }
        }
        catCounts[FileCategory.APK] = (catCounts[FileCategory.APK] ?: 0) + 1

        StorageAnalytics(
            totalBytes = total,
            usedBytes = used,
            freeBytes = free,
            workspaceBytes = workspaceBytes,
            junkBytes = calculateJunkBytes(),
            hasAllFilesAccess = hasAllFilesAccess(),
            categoryBytes = catBytes,
            categoryCounts = catCounts,
        )
    }

    private fun calculateJunkBytes(): Long {
        var total = 0L
        listOfNotNull(context.cacheDir, context.externalCacheDir).forEach { total += dirSize(it) }
        workspaceRoot.walkTopDown().maxDepth(4).forEach { f ->
            if (f.isFile && (f.extension.lowercase() in junkExtensions || (f.name.endsWith(".log") && f.length() > 1024))) {
                total += f.length()
            }
        }
        return total
    }

    private fun dirSize(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun cleanJunkAndCache(): JunkCleanupReport = withContext(Dispatchers.IO) {
        var reclaimed = 0L
        var deletedCount = 0
        listOfNotNull(context.cacheDir, context.externalCacheDir).forEach { cacheDir ->
            cacheDir.walkBottomUp().forEach { f ->
                if (f != cacheDir && f.exists()) {
                    val len = if (f.isFile) f.length() else 0L
                    if (f.delete() && len > 0) {
                        reclaimed += len
                        deletedCount++
                    }
                }
            }
        }
        workspaceRoot.walkBottomUp().forEach { f ->
            if (f != workspaceRoot && f.isFile && f.extension.lowercase() in junkExtensions) {
                val len = f.length()
                if (f.delete()) { reclaimed += len; deletedCount++ }
            }
        }
        JunkCleanupReport(reclaimedBytes = reclaimed, deletedFilesCount = deletedCount)
    }

    suspend fun scanDeepClean(): DeepCleanScanResult = withContext(Dispatchers.IO) {
        // 1. App Cache (cacheDir + externalCacheDir)
        val cachePaths = mutableListOf<String>()
        var cacheBytes = 0L
        listOfNotNull(context.cacheDir, context.externalCacheDir).forEach { cacheDir ->
            if (!cacheDir.exists()) return@forEach
            cacheDir.walkTopDown().filter { it.isFile }.forEach { f ->
                cacheBytes += f.length()
                cachePaths.add(f.absolutePath)
            }
        }

        // 2. Temporary / Log files (.tmp, .bak, .old, .part, .chk, .log)
        val tempPaths = mutableListOf<String>()
        var tempBytes = 0L
        scanRoots().distinctBy { it.absolutePath }.forEach { root ->
            runCatching {
                root.walkTopDown().maxDepth(4).forEach { f ->
                    if (f.isFile && !f.absolutePath.contains(".\$recycle_bin\$") && f.extension.lowercase() in junkExtensions) {
                        tempBytes += f.length()
                        tempPaths.add(f.absolutePath)
                    }
                }
            }
        }

        // 3. Empty folders inside workspaceRoot (excluding recycle bin and top system folders)
        val emptyDirPaths = mutableListOf<String>()
        runCatching {
            workspaceRoot.walkBottomUp().forEach { f ->
                if (f != workspaceRoot && f.isDirectory && f.name != ".\$recycle_bin\$" && !f.name.startsWith(".")) {
                    val children = f.listFiles()
                    if (children == null || children.isEmpty()) {
                        emptyDirPaths.add(f.absolutePath)
                    }
                }
            }
        }

        // 4. APK installer files found across storage
        val apkPaths = mutableListOf<String>()
        var apkBytes = 0L
        collectAllFilesLimited(scanRoots(), maxFiles = 2500).forEach { item ->
            if (item.extension.lowercase() in setOf("apk", "apks", "xapk")) {
                apkBytes += item.sizeBytes
                apkPaths.add(item.path)
            }
        }

        val categories = listOf(
            CleanCategoryItem(CleanCategoryId.APP_CACHE, cacheBytes, cachePaths.size, cachePaths, selected = cachePaths.isNotEmpty()),
            CleanCategoryItem(CleanCategoryId.TEMP_FILES, tempBytes, tempPaths.size, tempPaths, selected = tempPaths.isNotEmpty()),
            CleanCategoryItem(CleanCategoryId.EMPTY_FOLDERS, 0L, emptyDirPaths.size, emptyDirPaths, selected = emptyDirPaths.isNotEmpty()),
            CleanCategoryItem(CleanCategoryId.APK_FILES, apkBytes, apkPaths.size, apkPaths, selected = false),
        )
        DeepCleanScanResult(
            categories = categories,
            totalBytes = categories.sumOf { it.bytes },
        )
    }

    suspend fun executeDeepClean(selectedCategories: List<CleanCategoryItem>): JunkCleanupReport =
        withContext(Dispatchers.IO) {
            var reclaimed = 0L
            var deletedCount = 0
            selectedCategories.filter { it.selected }.forEach { cat ->
                cat.paths.forEach { path ->
                    val f = File(path)
                    if (!f.exists()) return@forEach
                    val len = if (f.isFile) f.length() else 0L
                    val deleted = if (f.isDirectory) {
                        f.listFiles().isNullOrEmpty() && f.delete()
                    } else {
                        f.delete()
                    }
                    if (deleted) {
                        reclaimed += len
                        deletedCount++
                    }
                }
            }
            JunkCleanupReport(reclaimedBytes = reclaimed, deletedFilesCount = deletedCount)
        }

    suspend fun listDirectory(
        dirPath: String,
        sort: SortOption,
        ascending: Boolean = true,
        showHidden: Boolean = false,
        favorites: Set<String> = emptySet(),
        inVault: Boolean = false,
        inTrash: Boolean = false,
        hideSystemFiles: Boolean = false,
        hideAlbumsScreenshots: Boolean = false,
        showHiddenSystemFiles: Boolean = false,
    ): List<FileItem> = withContext(Dispatchers.IO) {
        val dir = File(dirPath)
        if (!dir.exists() || !dir.isDirectory) return@withContext emptyList()
        val systemDirNames = setOf("android", "obb", "data", "cache", "lost.dir", "system", "app-debug")
        val albumDirNames = setOf("dcim", "pictures", "screenshots", "albums", "camera")
        val items = dir.listFiles()
            ?.filter { f ->
                val lower = f.name.lowercase()
                when {
                    inVault || inTrash -> !lower.equals(".nomedia", ignoreCase = true)
                    showHiddenSystemFiles -> true
                    hideSystemFiles && (lower in systemDirNames || f.name == ".\$recycle_bin\$" || lower.endsWith(".sys") || lower.endsWith(".tmp") || lower.endsWith(".log")) -> false
                    hideAlbumsScreenshots && f.isDirectory && lower in albumDirNames -> false
                    showHidden -> true
                    f.name == ".\$recycle_bin\$" -> true
                    lower == ".nomedia" -> false
                    else -> !f.name.startsWith(".")
                }
            }
            ?.map { it.toFileItem(inVault, inTrash || dir.name == ".\$recycle_bin\$", it.absolutePath in favorites) }
            ?: emptyList()
        sortItems(items, sort, ascending)
    }

    suspend fun listVaultFiles(sort: SortOption, ascending: Boolean = true): List<FileItem> =
        listDirectory(vaultRoot.absolutePath, sort, ascending = ascending, showHidden = true, inVault = true)

    suspend fun listTrashFiles(sort: SortOption, ascending: Boolean = true): List<FileItem> =
        listDirectory(recycleBinDir.absolutePath, sort, ascending = ascending, showHidden = true, inTrash = true)

    suspend fun getFilesForCategory(
        category: FileCategory,
        sort: SortOption,
        favorites: Set<String> = emptySet(),
        ascending: Boolean = true,
        showHidden: Boolean = false,
    ): List<FileItem> = withContext(Dispatchers.IO) {
        if (category == FileCategory.IMAGES) {
            return@withContext getAllPhotosFromDevice(
                favorites = favorites,
                sort = sort,
                ascending = ascending,
                showHidden = showHidden,
            )
        }
        val all = collectAllFilesLimited(scanRoots(), maxFiles = 3000, favorites = favorites, showHidden = showHidden)
        val weekAgo = System.currentTimeMillis() - 7L * 86_400_000L
        val filtered = when (category) {
            FileCategory.DOWNLOADS -> all.filter { it.path.contains("/Download", ignoreCase = true) }
            FileCategory.RECENT -> all.filter { it.lastModified >= weekAgo }
            else -> all.filter { it.category == category }
        }
        sortItems(filtered, sort, ascending)
    }

    /**
     * Loads ALL photos/images from the Android device by combining:
     * 1. Native MediaStore.Images.Media.EXTERNAL_CONTENT_URI query (fast, Scoped Storage ready)
     * 2. Recursive scan of DCIM, Pictures, Download, Telegram, WhatsApp, Screenshots & workspaceRoot
     * Deduplicates by path so every single picture on the phone appears with album & date metadata.
     */
    suspend fun getAllPhotosFromDevice(
        favorites: Set<String> = emptySet(),
        sort: SortOption = SortOption.DATE_DESC,
        ascending: Boolean = false,
        showHidden: Boolean = false,
        maxItems: Int = 5000,
    ): List<FileItem> = withContext(Dispatchers.IO) {
        val resultMap = LinkedHashMap<String, FileItem>()

        // 1. Query Android MediaStore.Images.Media.EXTERNAL_CONTENT_URI (works with READ_MEDIA_IMAGES or MANAGE_EXTERNAL_STORAGE)
        if (hasAnyMediaPermission() || hasAllFilesAccess()) {
            runCatching {
                val projection = mutableListOf(
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.SIZE,
                    MediaStore.Images.Media.DATE_MODIFIED,
                    MediaStore.Images.Media.DATE_ADDED,
                    MediaStore.Images.Media.DATA,
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    projection.add(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                }
                val sortOrder = "${MediaStore.Images.Media.DATE_MODIFIED} DESC"
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection.toTypedArray(),
                    null,
                    null,
                    sortOrder,
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndex(MediaStore.Images.Media._ID)
                    val nameCol = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndex(MediaStore.Images.Media.SIZE)
                    val modCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED)
                    val addCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                    val dataCol = cursor.getColumnIndex(MediaStore.Images.Media.DATA)
                    val bucketCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                    } else -1

                    while (cursor.moveToNext() && resultMap.size < maxItems) {
                        val id = if (idCol >= 0) cursor.getLong(idCol) else continue
                        val uriStr = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id).toString()
                        val rawPath = if (dataCol >= 0) cursor.getString(dataCol).orEmpty() else ""
                        val name = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else File(rawPath).name
                        if (name.isBlank()) continue
                        if (!showHidden && (name.startsWith(".") || name.equals(".nomedia", true))) continue

                        val ext = name.substringAfterLast('.', "").lowercase()
                        val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                        val modSec = if (modCol >= 0) cursor.getLong(modCol) else 0L
                        val addSec = if (addCol >= 0) cursor.getLong(addCol) else 0L
                        val modifiedMs = when {
                            modSec > 0L -> modSec * 1000L
                            addSec > 0L -> addSec * 1000L
                            else -> if (rawPath.isNotEmpty()) File(rawPath).lastModified() else System.currentTimeMillis()
                        }
                        val bucket = if (bucketCol >= 0) cursor.getString(bucketCol).orEmpty() else ""
                        val album = bucket.ifBlank {
                            if (rawPath.isNotEmpty()) File(rawPath).parentFile?.name.orEmpty() else "Галерея"
                        }.ifBlank { "Галерея" }

                        val keyPath = rawPath.ifBlank { uriStr }
                        if (keyPath !in resultMap) {
                            resultMap[keyPath] = FileItem(
                                path = keyPath,
                                name = name,
                                isDirectory = false,
                                sizeBytes = if (size > 0L) size else if (rawPath.isNotEmpty()) File(rawPath).length() else 0L,
                                lastModified = modifiedMs,
                                extension = ext,
                                isFavorite = keyPath in favorites,
                                albumName = album,
                                contentUri = uriStr,
                            )
                        }
                    }
                }
            }
        }

        // 2. Recursive filesystem scan across DCIM, Pictures, Download, Telegram, WhatsApp, Screenshots & ORETM Workspace
        val rootsToScan = scanRoots().toMutableList()
        if (hasAllFilesAccess()) {
            val extRoot = Environment.getExternalStorageDirectory()
            if (extRoot.exists() && extRoot.isDirectory) {
                extRoot.listFiles()?.forEach { topDir ->
                    if (topDir.isDirectory && !topDir.name.equals("Android", true) && !topDir.name.startsWith(".")) {
                        rootsToScan.add(topDir)
                    }
                }
            }
        }

        val skippedDirNames = setOf(".thumbnails", "thumbnails", ".\$recycle_bin\$", ".oretm_vault", ".trash")
        for (root in rootsToScan.distinctBy { it.absolutePath }) {
            if (!root.exists() || resultMap.size >= maxItems) continue
            runCatching {
                root.walkTopDown()
                    .maxDepth(6)
                    .onEnter { dir ->
                        val lower = dir.name.lowercase()
                        when {
                            lower in skippedDirNames -> false
                            !showHidden && lower.startsWith(".") && dir != root -> false
                            else -> true
                        }
                    }
                    .forEach { f ->
                        if (resultMap.size >= maxItems) return@forEach
                        if (!f.isFile) return@forEach
                        val ext = f.extension.lowercase()
                        if (!isImageExtension(ext)) return@forEach
                        if (!showHidden && (f.name.startsWith(".") || f.name.equals(".nomedia", true))) return@forEach
                        val key = f.absolutePath
                        if (key !in resultMap) {
                            val parentAlbum = f.parentFile?.name?.ifBlank { "Фото" } ?: "Фото"
                            resultMap[key] = FileItem(
                                path = key,
                                name = f.name,
                                isDirectory = false,
                                sizeBytes = f.length(),
                                lastModified = f.lastModified(),
                                extension = ext,
                                isFavorite = key in favorites,
                                albumName = parentAlbum,
                                contentUri = null,
                            )
                        }
                    }
            }
        }

        sortItems(resultMap.values.toList(), sort, ascending)
    }

    suspend fun getFilesForSource(
        source: SourceType,
        sort: SortOption,
        favorites: Set<String> = emptySet(),
    ): List<FileItem> = withContext(Dispatchers.IO) {
        val candidateDirs = when (source) {
            SourceType.CAMERA -> listOfNotNull(
                File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Camera"),
                File(workspaceRoot, "DCIM/Camera"),
            )
            SourceType.SCREENSHOTS -> listOfNotNull(
                File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Screenshots"),
                File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "Screenshots"),
                File(workspaceRoot, "Pictures/Screenshots"),
            )
            SourceType.RECORDER -> listOfNotNull(
                File(Environment.getExternalStorageDirectory(), "Recordings"),
                File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "Recordings"),
                File(workspaceRoot, "Recordings"),
                File(workspaceRoot, "Audio"),
            )
        }
        val items = candidateDirs
            .filter { it.exists() && it.isDirectory }
            .flatMap { dir ->
                runCatching {
                    dir.walkTopDown().maxDepth(2)
                        .filter { it.isFile && !it.name.equals(".nomedia", true) }
                        .map { it.toFileItem(false, false, it.absolutePath in favorites) }
                        .toList()
                }.getOrDefault(emptyList())
            }
            .distinctBy { it.path }
        sortItems(items, sort)
    }

    suspend fun getFavoriteFiles(favorites: Set<String>, sort: SortOption): List<FileItem> =
        withContext(Dispatchers.IO) {
            val items = favorites.mapNotNull { path ->
                val f = File(path)
                if (f.exists()) f.toFileItem(false, false, true) else null
            }
            sortItems(items, sort)
        }

    suspend fun searchFiles(
        filters: SearchFilters,
        sort: SortOption,
        favorites: Set<String> = emptySet(),
        ascending: Boolean = true,
        showHidden: Boolean = false,
    ): List<FileItem> = withContext(Dispatchers.IO) {
        val all = collectAllFilesAndDirsLimited(scanRoots(), maxItems = 2500, favorites = favorites, showHidden = showHidden)
        val now = System.currentTimeMillis()
        val q = filters.query.trim().lowercase()

        val matched = all.filter { item ->
            val matchesQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.extension.lowercase().contains(q)

            val matchesCategory = when (filters.category) {
                null -> true
                FileCategory.DOWNLOADS -> item.path.contains("/Download", ignoreCase = true)
                FileCategory.RECENT -> !item.isDirectory && item.lastModified >= now - 7L * 86_400_000L
                else -> !item.isDirectory && item.category == filters.category
            }

            val matchesSize = if (item.isDirectory) {
                filters.sizeFilter == SizeFilter.ALL
            } else {
                when (filters.sizeFilter) {
                    SizeFilter.ALL -> true
                    SizeFilter.SMALL -> item.sizeBytes < 100L * 1024L
                    SizeFilter.MEDIUM -> item.sizeBytes in (100L * 1024L)..(10L * 1024L * 1024L)
                    SizeFilter.LARGE -> item.sizeBytes > 10L * 1024L * 1024L
                }
            }

            val matchesDate = when (filters.dateFilter) {
                DateFilter.ALL -> true
                DateFilter.TODAY -> item.lastModified >= now - 86_400_000L
                DateFilter.WEEK -> item.lastModified >= now - 7L * 86_400_000L
                DateFilter.MONTH -> item.lastModified >= now - 30L * 86_400_000L
            }

            matchesQuery && matchesCategory && matchesSize && matchesDate
        }
        sortItems(matched, sort, ascending)
    }

    suspend fun getAllFolders(): List<FileItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf(activeRoot.toFileItem(false, false, false))
        val roots = scanRoots().distinctBy { it.absolutePath }
        roots.forEach { root ->
            runCatching {
                root.walkTopDown().maxDepth(2)
                    .filter { it.isDirectory && it.name != ".\$recycle_bin\$" }
                    .forEach { result.add(it.toFileItem(false, false, false)) }
            }
        }
        result.distinctBy { it.path }.sortedBy { it.name.lowercase() }
    }

    private fun collectAllFilesLimited(
        roots: List<File>,
        maxFiles: Int,
        favorites: Set<String> = emptySet(),
        showHidden: Boolean = false,
    ): List<FileItem> {
        val out = mutableListOf<FileItem>()
        for (root in roots.distinctBy { it.absolutePath }) {
            if (!root.exists()) continue
            runCatching {
                for (f in root.walkTopDown().maxDepth(4)) {
                    if (out.size >= maxFiles) break
                    if (f.absolutePath.contains(".\$recycle_bin\$")) continue
                    val visible = showHidden || (!f.name.equals(".nomedia", true) && !f.name.startsWith("."))
                    if (f.isFile && visible) {
                        out.add(f.toFileItem(false, false, f.absolutePath in favorites))
                    }
                }
            }
        }
        return out.distinctBy { it.path }
    }

    private fun collectAllFilesAndDirsLimited(
        roots: List<File>,
        maxItems: Int,
        favorites: Set<String> = emptySet(),
        showHidden: Boolean = false,
    ): List<FileItem> {
        val out = mutableListOf<FileItem>()
        for (root in roots.distinctBy { it.absolutePath }) {
            if (!root.exists()) continue
            runCatching {
                for (f in root.walkTopDown().maxDepth(4)) {
                    if (out.size >= maxItems) break
                    if (f == root || f.absolutePath.contains(".\$recycle_bin\$")) continue
                    if (!showHidden && (f.name.equals(".nomedia", true) || f.name.startsWith("."))) continue
                    out.add(f.toFileItem(false, false, f.absolutePath in favorites))
                }
            }
        }
        return out.distinctBy { it.path }
    }

    private fun sortItems(items: List<FileItem>, sort: SortOption, ascending: Boolean = true): List<FileItem> {
        val (dirs, files) = items.partition { it.isDirectory }
        val fileComp: Comparator<FileItem> = when (sort) {
            SortOption.NAME_ASC -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
            SortOption.DATE_DESC -> compareBy { it.lastModified }
            SortOption.SIZE_DESC -> compareBy { it.sizeBytes }
            SortOption.TYPE_ASC -> compareBy<FileItem> { it.extension.lowercase() }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
        }
        val dirComp: Comparator<FileItem> = when (sort) {
            SortOption.DATE_DESC -> compareBy { it.lastModified }
            else -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
        }
        val sortedDirs = if (ascending) dirs.sortedWith(dirComp) else dirs.sortedWith(dirComp.reversed())
        val sortedFiles = if (ascending) files.sortedWith(fileComp) else files.sortedWith(fileComp.reversed())
        return sortedDirs + sortedFiles
    }

    private fun File.toFileItem(inVault: Boolean, inTrash: Boolean, isFav: Boolean): FileItem {
        val children = if (isDirectory) runCatching {
            listFiles()?.count { !it.name.equals(".nomedia", true) } ?: 0
        }.getOrDefault(0) else 0
        return FileItem(
            path = absolutePath,
            name = name,
            isDirectory = isDirectory,
            sizeBytes = if (isFile) length() else children.toLong(),
            lastModified = lastModified(),
            extension = if (isDirectory) "" else extension.lowercase(),
            childCount = children,
            isInVault = inVault,
            isInTrash = inTrash,
            isFavorite = isFav,
        )
    }

    // --- Real AES-256-GCM Encrypted Photo & Video Backup ---

    suspend fun getEncryptedBackupCount(): Int = withContext(Dispatchers.IO) {
        encryptedBackupDir.listFiles()?.count { it.extension == "enc" } ?: 0
    }

    suspend fun backupPhotosEncrypted(keyBytes: ByteArray): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val media = getFilesForCategory(FileCategory.IMAGES, SortOption.DATE_DESC)
                .take(40) + getFilesForCategory(FileCategory.VIDEO, SortOption.DATE_DESC).take(10)
            val keySpec = SecretKeySpec(keyBytes, "AES")
            var backedUp = 0
            for (item in media) {
                val src = File(item.path)
                if (!src.exists() || src.length() > 25L * 1024 * 1024) continue
                val encFile = File(encryptedBackupDir, "${src.name}.enc")
                if (encFile.exists()) continue
                val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(128, iv))
                val encrypted = cipher.doFinal(src.readBytes())
                FileOutputStream(encFile).use { out ->
                    out.write(iv)
                    out.write(encrypted)
                }
                backedUp++
            }
            backedUp
        }
    }

    // --- CRUD & Recycle Bin ---

    suspend fun createFolder(parentDirPath: String, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = sanitizeFileName(name)
            require(clean.isNotEmpty()) { "Invalid folder name" }
            val target = File(parentDirPath, clean)
            if (target.exists()) error("Already exists")
            if (!target.mkdirs()) error("Could not create folder")
            target
        }
    }

    suspend fun createTextFile(parentDirPath: String, name: String, content: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val clean = sanitizeFileName(name)
                require(clean.isNotEmpty()) { "Invalid file name" }
                val target = resolveUniqueFile(File(parentDirPath), clean)
                target.writeText(content)
                target
            }
        }

    suspend fun renameFile(path: String, newName: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val src = File(path)
            val clean = sanitizeFileName(newName)
            require(clean.isNotEmpty()) { "Invalid name" }
            val dst = File(src.parentFile, clean)
            if (dst.exists()) error("Name already exists")
            if (!src.renameTo(dst)) error("Rename failed")
            dst
        }
    }

    suspend fun moveFile(srcPath: String, dstDirPath: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val src = File(srcPath)
            val dstDir = File(dstDirPath).apply { if (!exists()) mkdirs() }
            val dst = resolveUniqueFile(dstDir, src.name)
            if (src.canonicalPath == dst.canonicalPath) return@runCatching src
            if (src.renameTo(dst)) return@runCatching dst
            if (src.isDirectory) {
                src.copyRecursively(dst, overwrite = true)
                src.deleteRecursively()
            } else {
                src.copyTo(dst, overwrite = true)
                src.delete()
            }
            dst
        }
    }

    suspend fun copyFiles(srcPaths: List<String>, dstDirPath: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val dstDir = File(dstDirPath).apply { if (!exists()) mkdirs() }
            var copied = 0
            for (path in srcPaths) {
                val src = File(path)
                if (!src.exists()) continue
                val dst = resolveUniqueFile(dstDir, src.name)
                if (src.isDirectory) {
                    if (dst.canonicalPath.startsWith(src.canonicalPath + File.separator)) continue
                    src.copyRecursively(dst, overwrite = false)
                } else {
                    src.copyTo(dst, overwrite = false)
                }
                copied++
            }
            copied
        }
    }

    suspend fun computeFileInfo(path: String): Result<FileInfoReport> = withContext(Dispatchers.IO) {
        runCatching {
            val target = File(path)
            require(target.exists()) { "File not found" }
            var totalBytes = 0L
            var filesCount = 0
            var foldersCount = 0
            if (target.isDirectory) {
                target.walkTopDown().forEach { child ->
                    if (child == target) return@forEach
                    if (child.isDirectory) foldersCount++
                    else {
                        filesCount++
                        totalBytes += child.length()
                    }
                }
            } else {
                filesCount = 1
                totalBytes = target.length()
            }

            val shaShort = if (target.isFile && target.length() <= 50L * 1024L * 1024L) {
                runCatching {
                    val md = MessageDigest.getInstance("SHA-256")
                    FileInputStream(target).use { fis ->
                        val buf = ByteArray(8192)
                        var read: Int
                        while (fis.read(buf).also { read = it } != -1) md.update(buf, 0, read)
                    }
                    md.digest().take(8).joinToString("") { "%02x".format(it) }
                }.getOrDefault("—")
            } else {
                "—"
            }

            FileInfoReport(
                name = target.name,
                path = target.absolutePath,
                isDirectory = target.isDirectory,
                totalSizeBytes = totalBytes,
                filesCount = filesCount,
                foldersCount = foldersCount,
                lastModified = target.lastModified(),
                mimeType = if (target.isDirectory) "inode/directory" else mimeTypeForExtension(target.extension),
                sha256Short = shaShort,
            )
        }
    }

    suspend fun moveToTrash(paths: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            for (p in paths) {
                val f = File(p)
                if (f.exists() && f.name != ".\$recycle_bin\$") {
                    if (f.absolutePath.startsWith(recycleBinDir.absolutePath)) {
                        val ok = if (f.isDirectory) f.deleteRecursively() else f.delete()
                        if (ok) count++
                    } else {
                        moveFile(p, recycleBinDir.absolutePath).onSuccess { count++ }
                    }
                }
            }
            count
        }
    }

    suspend fun restoreFromTrash(path: String): Result<File> =
        moveFile(path, File(workspaceRoot, "Download").apply { mkdirs() }.absolutePath)

    suspend fun emptyTrash(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            recycleBinDir.listFiles()?.forEach { f ->
                val ok = if (f.isDirectory) f.deleteRecursively() else f.delete()
                if (ok) count++
            }
            count
        }
    }

    suspend fun moveToVault(srcPath: String): Result<File> = moveFile(srcPath, vaultRoot.absolutePath)

    suspend fun restoreFromVault(vaultFilePath: String): Result<File> =
        moveFile(vaultFilePath, File(workspaceRoot, "Download").apply { mkdirs() }.absolutePath)

    suspend fun deleteFilesPermanently(paths: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            for (p in paths) {
                val f = File(p)
                if (f.exists() && f.name != ".\$recycle_bin\$") {
                    val ok = if (f.isDirectory) f.deleteRecursively() else f.delete()
                    if (ok) count++
                }
            }
            count
        }
    }

    suspend fun importUriToDir(uri: Uri, dstDirPath: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val name = queryDisplayName(uri) ?: "imported_${System.currentTimeMillis()}"
            val dstDir = File(dstDirPath).apply { if (!exists()) mkdirs() }
            val dst = resolveUniqueFile(dstDir, sanitizeFileName(name))
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dst).use { output -> input.copyTo(output) }
            } ?: error("Cannot open stream")
            dst
        }
    }

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }.getOrNull()

    suspend fun readTextPreview(path: String, maxChars: Int = 60_000): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val text = File(path).readText()
            if (text.length > maxChars) text.take(maxChars) + "\n\n... [truncated]" else text
        }
    }

    // --- ZIP Engine (Zip Slip Safe) ---

    suspend fun inspectZip(zipPath: String): Result<List<ZipEntryItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val result = mutableListOf<ZipEntryItem>()
            ZipFile(File(zipPath)).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val e = entries.nextElement()
                    val display = e.name.trimEnd('/').substringAfterLast('/').ifEmpty { e.name }
                    result.add(
                        ZipEntryItem(
                            name = display,
                            fullName = e.name,
                            isDirectory = e.isDirectory,
                            sizeBytes = e.size.coerceAtLeast(0L),
                            compressedSizeBytes = e.compressedSize.coerceAtLeast(0L),
                            lastModified = e.time.coerceAtLeast(0L),
                        )
                    )
                }
            }
            result.sortedWith(compareByDescending<ZipEntryItem> { it.isDirectory }.thenBy { it.fullName })
        }
    }

    suspend fun extractZip(zipPath: String, destinationDirPath: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val zipFile = File(zipPath)
                val folderName = zipFile.nameWithoutExtension.ifEmpty { "extracted" }
                val destRoot = resolveUniqueFile(File(destinationDirPath), folderName).apply { mkdirs() }
                val canonicalDest = destRoot.canonicalPath + File.separator

                ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
                    var entry: ZipEntry? = zis.nextEntry
                    val buffer = ByteArray(8192)
                    while (entry != null) {
                        val outFile = File(destRoot, entry.name)
                        val canonicalOut = outFile.canonicalPath
                        if (!canonicalOut.startsWith(canonicalDest) && canonicalOut != destRoot.canonicalPath) {
                            throw SecurityException("Blocked unsafe ZIP entry: ${entry.name}")
                        }
                        if (entry.isDirectory) {
                            outFile.mkdirs()
                        } else {
                            outFile.parentFile?.mkdirs()
                            BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                                var read: Int
                                while (zis.read(buffer).also { read = it } != -1) bos.write(buffer, 0, read)
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
                destRoot
            }
        }

    suspend fun compressFilesToZip(
        sources: List<File>,
        outputZipFile: File,
        compressionLevel: Int = 5,
        charsetName: String = "UTF-8",
    ): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputZipFile.parentFile?.mkdirs()
                val charset = runCatching { java.nio.charset.Charset.forName(charsetName) }.getOrDefault(Charsets.UTF_8)
                val zosStream = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    ZipOutputStream(BufferedOutputStream(FileOutputStream(outputZipFile)), charset)
                } else {
                    ZipOutputStream(BufferedOutputStream(FileOutputStream(outputZipFile)))
                }
                zosStream.setLevel(compressionLevel.coerceIn(0, 9))
                zosStream.use { zos ->
                    val buffer = ByteArray(8192)
                    for (src in sources) {
                        if (!src.exists()) continue
                        if (src.isDirectory) {
                            val baseLen = src.parentFile?.absolutePath?.length?.plus(1) ?: 0
                            src.walkTopDown().forEach { child ->
                                if (child == outputZipFile) return@forEach
                                val rel = child.absolutePath.substring(baseLen).replace('\\', '/')
                                if (child.isDirectory) {
                                    zos.putNextEntry(ZipEntry("$rel/"))
                                    zos.closeEntry()
                                } else {
                                    zos.putNextEntry(ZipEntry(rel))
                                    FileInputStream(child).use { fis ->
                                        var len: Int
                                        while (fis.read(buffer).also { len = it } != -1) zos.write(buffer, 0, len)
                                    }
                                    zos.closeEntry()
                                }
                            }
                        } else {
                            if (src == outputZipFile) continue
                            zos.putNextEntry(ZipEntry(src.name))
                            FileInputStream(src).use { fis ->
                                var len: Int
                                while (fis.read(buffer).also { len = it } != -1) zos.write(buffer, 0, len)
                            }
                            zos.closeEntry()
                        }
                    }
                }
                outputZipFile
            }
        }

    /**
     * Compresses files/folders into a real .zip archive.
     * If password is non-blank, wraps the ZIP bytes with AES-256-GCM (PBKDF2-SHA256)
     * into an authentic encrypted .oretm.zip container (no fake .7z headers).
     */
    suspend fun compressWithOptions(
        sources: List<File>,
        outputName: String,
        dstDir: File,
        password: String? = null,
        compressionLevel: Int = 5,
        charsetName: String = "UTF-8",
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanBase = sanitizeFileName(outputName)
                .removeSuffix(".oretm.zip")
                .removeSuffix(".zip")
                .ifEmpty { "ORETM_Archive" }

            if (password.isNullOrBlank()) {
                val outZip = resolveUniqueFile(dstDir, "$cleanBase.zip")
                compressFilesToZip(sources, outZip, compressionLevel, charsetName).getOrThrow()
            } else {
                val tempZip = File(context.cacheDir, "tmp_${System.currentTimeMillis()}.zip")
                try {
                    compressFilesToZip(sources, tempZip, compressionLevel, charsetName).getOrThrow()
                    val plainBytes = tempZip.readBytes()
                    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                    val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
                    val spec = PBEKeySpec(password.toCharArray(), salt, 65_536, 256)
                    val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
                    val encrypted = cipher.doFinal(plainBytes)

                    val outEnc = resolveUniqueFile(dstDir, "$cleanBase.oretm.zip")
                    FileOutputStream(outEnc).use { fos ->
                        fos.write("ORETMZ1".toByteArray())
                        fos.write(salt)
                        fos.write(iv)
                        fos.write(encrypted)
                    }
                    outEnc
                } finally {
                    tempZip.delete()
                }
            }
        }
    }

    // --- APK Inspector ---

    suspend fun inspectApk(apkPath: String, isCurrentApp: Boolean = false): Result<ApkDetails> =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(apkPath)
                val pm = context.packageManager
                val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageArchiveInfo(apkPath, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageArchiveInfo(apkPath, PackageManager.GET_PERMISSIONS)
                } ?: error("Invalid APK file")

                val appInfo = pkgInfo.applicationInfo
                appInfo?.sourceDir = apkPath
                appInfo?.publicSourceDir = apkPath
                val label = appInfo?.let { pm.getApplicationLabel(it).toString() } ?: file.nameWithoutExtension
                val icon = appInfo?.let { runCatching { pm.getApplicationIcon(it) }.getOrNull() }
                val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pkgInfo.longVersionCode
                else @Suppress("DEPRECATION") pkgInfo.versionCode.toLong()

                ApkDetails(
                    appName = label,
                    packageName = pkgInfo.packageName ?: "unknown",
                    versionName = pkgInfo.versionName ?: "1.0",
                    versionCode = versionCode,
                    minSdk = appInfo?.minSdkVersion ?: 24,
                    targetSdk = appInfo?.targetSdkVersion ?: 36,
                    fileSizeBytes = file.length(),
                    permissions = pkgInfo.requestedPermissions?.toList()?.sorted() ?: emptyList(),
                    icon = icon,
                    filePath = apkPath,
                    isCurrentApp = isCurrentApp,
                )
            }
        }

    // --- Ecosystem Intents ---

    fun shareFile(filePath: String) {
        val file = File(filePath)
        if (!file.exists()) return
        val uri = fileProviderUri(file)
        val mime = mimeTypeForExtension(file.extension)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, file.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun shareMultipleFiles(paths: List<String>) {
        val files = paths.map { File(it) }.filter { it.exists() && it.isFile }
        if (files.isEmpty()) return
        if (files.size == 1) { shareFile(files.first().absolutePath); return }
        val uris = ArrayList<Uri>(files.map { fileProviderUri(it) })
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "*/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "${files.size} files").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun getAvailableRamBytes(): Pair<Long, Long> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        return if (am != null) {
            am.getMemoryInfo(info)
            (info.totalMem - info.availMem).coerceAtLeast(0L) to info.totalMem
        } else 0L to 0L
    }

    fun sendToOretmAi(filePath: String): Boolean {
        val file = File(filePath)
        if (!file.exists()) return false
        val uri = fileProviderUri(file)
        val mime = mimeTypeForExtension(file.extension)
        val directIntent = Intent(Intent.ACTION_SEND).apply {
            setPackage("com.ziordr.oretmai")
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Analyze file: ${file.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(directIntent); true
        } catch (_: ActivityNotFoundException) {
            val chooser = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = mime
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "ORETM AI • ${file.name}")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }, "ORETM AI"
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser); false
        }
    }

    fun openInOretmBrowser(filePath: String): Boolean {
        val file = File(filePath)
        if (!file.exists()) return false
        val uri = fileProviderUri(file)
        val mime = mimeTypeForExtension(file.extension)
        val directIntent = Intent(Intent.ACTION_VIEW).apply {
            setPackage("com.ziordr.oretmbrowser")
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(directIntent); true
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, mime)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                ); true
            } catch (_: ActivityNotFoundException) { false }
        }
    }

    private fun fileProviderUri(file: File): Uri = try {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (_: IllegalArgumentException) {
        // Fallback for real device files outside FileProvider root: copy to cache first
        val copy = File(context.cacheDir, "share_${file.name}")
        file.copyTo(copy, overwrite = true)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", copy)
    }

    fun resolveUniqueFile(dir: File, desiredName: String): File {
        var candidate = File(dir, desiredName)
        if (!candidate.exists()) return candidate
        val base = desiredName.substringBeforeLast('.', desiredName)
        val ext = if ('.' in desiredName && !desiredName.startsWith('.')) "." + desiredName.substringAfterLast('.') else ""
        var counter = 1
        while (candidate.exists()) { candidate = File(dir, "${base}_$counter$ext"); counter++ }
        return candidate
    }

    private fun sanitizeFileName(raw: String): String =
        raw.trim().replace(Regex("[\\\\/:*?\"<>|]"), "_").trim('.')

    suspend fun saveEditedImage(
        sourcePath: String,
        rotationDegrees: Float,
        brightness: Float,
        contrast: Float,
        filterId: String,
        cropRatio: Float?,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val srcFile = File(sourcePath)
            val original = android.graphics.BitmapFactory.decodeFile(srcFile.absolutePath)
                ?: throw IllegalStateException("Cannot decode image")

            // Optional center crop by aspect ratio
            val cropped = if (cropRatio != null && cropRatio > 0f) {
                val w = original.width
                val h = original.height
                val currentRatio = w.toFloat() / h.toFloat()
                if (currentRatio > cropRatio) {
                    val newW = (h * cropRatio).toInt().coerceAtLeast(1)
                    android.graphics.Bitmap.createBitmap(original, (w - newW) / 2, 0, newW, h)
                } else {
                    val newH = (w / cropRatio).toInt().coerceAtLeast(1)
                    android.graphics.Bitmap.createBitmap(original, 0, (h - newH) / 2, w, newH)
                }
            } else original

            val matrix = android.graphics.Matrix().apply { postRotate(rotationDegrees) }
            val rotated = android.graphics.Bitmap.createBitmap(cropped, 0, 0, cropped.width, cropped.height, matrix, true)
            val out = android.graphics.Bitmap.createBitmap(rotated.width, rotated.height, android.graphics.Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(out)
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            paint.colorFilter = android.graphics.ColorMatrixColorFilter(buildImageColorMatrix(brightness, contrast, filterId))
            canvas.drawBitmap(rotated, 0f, 0f, paint)

            val outDir = srcFile.parentFile ?: workspaceRoot
            val outName = "${srcFile.nameWithoutExtension}_edited.jpg"
            val dest = resolveUniqueFile(outDir, outName)
            FileOutputStream(dest).use { fos ->
                out.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, fos)
            }
            if (cropped !== original) cropped.recycle()
            if (rotated !== cropped) rotated.recycle()
            out.recycle()
            original.recycle()
            dest
        }
    }

    suspend fun captureVideoFrame(videoPath: String, positionMs: Long): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val retriever = android.media.MediaMetadataRetriever()
            try {
                retriever.setDataSource(videoPath)
                val frame = retriever.getFrameAtTime(positionMs * 1000L, android.media.MediaMetadataRetriever.OPTION_CLOSEST)
                    ?: throw IllegalStateException("Frame capture unavailable")
                val shotDir = File(workspaceRoot, "Pictures/Screenshots").apply { mkdirs() }
                val base = File(videoPath).nameWithoutExtension
                val dest = resolveUniqueFile(shotDir, "${base}_frame_${positionMs / 1000}s.png")
                FileOutputStream(dest).use { fos ->
                    frame.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, fos)
                }
                frame.recycle()
                dest
            } finally {
                retriever.release()
            }
        }
    }

    suspend fun simulateMemoryFill(sizeMb: Int): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val simDir = File(context.cacheDir, "dev_sim_fill").apply { mkdirs() }
            val target = resolveUniqueFile(simDir, "oretm_sim_${sizeMb}MB.tmp")
            val chunk = ByteArray(1024 * 1024) { (it % 127).toByte() }
            FileOutputStream(target).use { out ->
                repeat(sizeMb.coerceIn(1, 200)) { out.write(chunk) }
            }
            dirSize(simDir)
        }
    }

    suspend fun clearSimulatedFill(): Long = withContext(Dispatchers.IO) {
        val simDir = File(context.cacheDir, "dev_sim_fill")
        val reclaimed = dirSize(simDir)
        runCatching { simDir.deleteRecursively() }
        reclaimed
    }

    suspend fun getSimulatedFillBytes(): Long = withContext(Dispatchers.IO) {
        dirSize(File(context.cacheDir, "dev_sim_fill"))
    }

    suspend fun runCryptoBenchmark(): CryptoBenchmarkResult = withContext(Dispatchers.IO) {
        val size = 1024 * 1024 // 1 MB real buffer
        val payload = ByteArray(size).also { SecureRandom().nextBytes(it) }
        val keyBytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val key = SecretKeySpec(keyBytes, "AES")

        val encStart = System.nanoTime()
        val encCipher = Cipher.getInstance("AES/GCM/NoPadding")
        encCipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val encrypted = encCipher.doFinal(payload)
        val encMs = ((System.nanoTime() - encStart) / 1_000_000L).coerceAtLeast(1L)

        val decStart = System.nanoTime()
        val decCipher = Cipher.getInstance("AES/GCM/NoPadding")
        decCipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        val decrypted = decCipher.doFinal(encrypted)
        val decMs = ((System.nanoTime() - decStart) / 1_000_000L).coerceAtLeast(1L)

        val sha = MessageDigest.getInstance("SHA-256")
        val hashA = sha.digest(payload)
        val hashB = sha.digest(decrypted)
        val match = hashA.contentEquals(hashB)
        val hex = hashA.take(6).joinToString("") { "%02x".format(it) }.uppercase()
        val throughput = (1.0f / (encMs / 1000f))

        CryptoBenchmarkResult(
            payloadBytes = size,
            encryptMs = encMs,
            decryptMs = decMs,
            throughputMbPerSec = throughput,
            integrityMatch = match,
            sha256Preview = hex,
        )
    }

    suspend fun generateSmallFilesBatch(count: Int = 50): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val batchDir = File(context.cacheDir, "dev_sim_fill/batch_${System.currentTimeMillis()}").apply { mkdirs() }
            repeat(count.coerceIn(1, 200)) { idx ->
                val f = File(batchDir, "test_file_${idx + 1}.txt")
                f.writeText("ORETM Dev Generator • File #${idx + 1} • ${System.currentTimeMillis()}\n".repeat(40))
            }
            dirSize(File(context.cacheDir, "dev_sim_fill"))
        }
    }

    suspend fun runDiskBenchmark(sizeMb: Int = 8): Result<DiskBenchmarkResult> = withContext(Dispatchers.IO) {
        runCatching {
            val safeMb = sizeMb.coerceIn(2, 32)
            val chunk = ByteArray(1024 * 1024) { (it * 31 % 127).toByte() }
            val benchFile = File(context.cacheDir, "oretm_disk_bench.tmp")
            val writeStart = System.nanoTime()
            FileOutputStream(benchFile).use { fos ->
                repeat(safeMb) { fos.write(chunk) }
                fos.fd.sync()
            }
            val writeMs = ((System.nanoTime() - writeStart) / 1_000_000L).coerceAtLeast(1L)

            val readBuf = ByteArray(1024 * 1024)
            val readStart = System.nanoTime()
            FileInputStream(benchFile).use { fis ->
                while (fis.read(readBuf) != -1) { /* read sequentially */ }
            }
            val readMs = ((System.nanoTime() - readStart) / 1_000_000L).coerceAtLeast(1L)
            benchFile.delete()

            DiskBenchmarkResult(
                sizeMb = safeMb,
                writeMs = writeMs,
                readMs = readMs,
                writeMbPerSec = safeMb.toFloat() / (writeMs / 1000f),
                readMbPerSec = safeMb.toFloat() / (readMs / 1000f),
            )
        }
    }

    suspend fun runCompressionBenchmark(level: ZipCompressionLevel, threads: Int): CompressionBenchmarkResult =
        withContext(Dispatchers.IO) {
            val rawStr = ("ORETM Files Conductor • ZIORDR Studio • Benchmark payload line 0123456789ABCDEF\n").repeat(24_000)
            val rawBytes = rawStr.toByteArray(Charsets.UTF_8)
            val outZip = java.io.ByteArrayOutputStream()
            val start = System.nanoTime()
            ZipOutputStream(outZip).use { zos ->
                zos.setLevel(level.level.coerceIn(0, 9))
                zos.putNextEntry(ZipEntry("bench.txt"))
                zos.write(rawBytes)
                zos.closeEntry()
            }
            val elapsedMs = ((System.nanoTime() - start) / 1_000_000L).coerceAtLeast(1L)
            val compressedSize = outZip.size()
            val ratio = ((1f - (compressedSize.toFloat() / rawBytes.size.toFloat())) * 100f).toInt().coerceIn(0, 99)
            val mb = rawBytes.size.toFloat() / (1024f * 1024f)
            CompressionBenchmarkResult(
                levelLabel = level.labelRu,
                threads = threads,
                rawBytes = rawBytes.size,
                compressedBytes = compressedSize,
                elapsedMs = elapsedMs,
                speedMbPerSec = mb / (elapsedMs / 1000f),
                ratioPercent = ratio,
            )
        }

    suspend fun computeChecksums(filePath: String): Result<FileChecksumReport> = withContext(Dispatchers.IO) {
        runCatching {
            val f = File(filePath)
            val md5 = MessageDigest.getInstance("MD5")
            val sha1 = MessageDigest.getInstance("SHA-1")
            val sha256 = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(16 * 1024)
            FileInputStream(f).use { fis ->
                var read: Int
                while (fis.read(buf).also { read = it } != -1) {
                    md5.update(buf, 0, read)
                    sha1.update(buf, 0, read)
                    sha256.update(buf, 0, read)
                }
            }
            fun ByteArray.hex() = joinToString("") { "%02x".format(it) }.uppercase()
            FileChecksumReport(
                fileName = f.name,
                sizeBytes = f.length(),
                md5 = md5.digest().hex(),
                sha1 = sha1.digest().hex(),
                sha256 = sha256.digest().hex(),
            )
        }
    }

    suspend fun exportLogsToTxt(logs: List<String>): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dlDir = File(workspaceRoot, "Download").apply { mkdirs() }
            val dest = resolveUniqueFile(dlDir, "ORETM_Logs_${System.currentTimeMillis() / 1000}.txt")
            val body = buildString {
                appendLine("=== ORETM Files Conductor · FS Console Logs ===")
                appendLine("Exported: ${java.util.Date()}")
                appendLine()
                logs.forEach { appendLine(it) }
            }
            dest.writeText(body)
            dest
        }
    }

    fun probeSystemPartitions(): List<Pair<String, String>> {
        val paths = listOf("/system", "/data", "/vendor", "/sdcard/Android/data", "/sdcard/Android/obb")
        return paths.map { p ->
            val f = File(p)
            val status = when {
                !f.exists() -> "Нет доступа"
                f.canRead() -> "Доступен (R)"
                else -> "Защищён (root/SU)"
            }
            p to status
        }
    }

    // --- ZIORDR Studio Power Tools ---

    suspend fun findDuplicates(minSizeBytes: Long = 1L): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val bySize = mutableMapOf<Long, MutableList<File>>()
        val root = activeRoot
        var visited = 0
        root.walkTopDown()
            .onEnter { dir ->
                val name = dir.name
                name != ".\$recycle_bin\$" && name != ".oretm_vault" && name != "dev_sim_fill" && visited < 4_000
            }
            .forEach { file ->
                if (file.isFile && file.length() >= minSizeBytes && visited < 4_000) {
                    visited++
                    bySize.getOrPut(file.length()) { mutableListOf() }.add(file)
                }
            }

        val groups = mutableListOf<DuplicateGroup>()
        for ((size, candidates) in bySize) {
            if (candidates.size < 2) continue
            val byHash = mutableMapOf<String, MutableList<File>>()
            for (f in candidates) {
                val hash = runCatching { computeQuickSha256(f) }.getOrNull() ?: continue
                byHash.getOrPut(hash) { mutableListOf() }.add(f)
            }
            for ((hash, matches) in byHash) {
                if (matches.size >= 2) {
                    val items = matches.sortedBy { it.lastModified() }.map { f ->
                        FileItem(
                            path = f.absolutePath,
                            name = f.name,
                            isDirectory = false,
                            sizeBytes = f.length(),
                            lastModified = f.lastModified(),
                            extension = f.extension,
                        )
                    }
                    groups.add(DuplicateGroup(hashShort = hash.take(10).uppercase(), sizeBytes = size, files = items))
                }
            }
        }
        groups.sortedByDescending { it.wastedBytes }
    }

    private fun computeQuickSha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(16 * 1024)
        FileInputStream(file).use { fis ->
            var total = 0L
            // Hash up to 4 MB per file for blazing fast duplicate detection on huge videos
            val maxBytes = 4L * 1024L * 1024L
            while (total < maxBytes) {
                val readCount = fis.read(buf)
                if (readCount == -1) break
                md.update(buf, 0, readCount)
                total += readCount
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    suspend fun findLargeFiles(minSizeBytes: Long = 50L * 1024L * 1024L, maxResults: Int = 80): List<FileItem> =
        withContext(Dispatchers.IO) {
            val found = mutableListOf<File>()
            var visited = 0
            activeRoot.walkTopDown()
                .onEnter { dir ->
                    val name = dir.name
                    name != ".\$recycle_bin\$" && name != ".oretm_vault" && visited < 5_000
                }
                .forEach { file ->
                    if (file.isFile && visited < 5_000) {
                        visited++
                        if (file.length() >= minSizeBytes) {
                            found.add(file)
                        }
                    }
                }
            found.sortByDescending { it.length() }
            found.take(maxResults).map { f ->
                FileItem(
                    path = f.absolutePath,
                    name = f.name,
                    isDirectory = false,
                    sizeBytes = f.length(),
                    lastModified = f.lastModified(),
                    extension = f.extension,
                )
            }
        }

    suspend fun batchRenameFiles(
        paths: List<String>,
        prefix: String,
        startIndex: Int = 1,
        padWidth: Int = 2,
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val safePrefix = sanitizeFileName(prefix).ifBlank { "File" }
            val safePad = padWidth.coerceIn(1, 5)
            var renamed = 0
            paths.forEachIndexed { idx, path ->
                val src = File(path)
                if (!src.exists()) return@forEachIndexed
                val parent = src.parentFile ?: return@forEachIndexed
                val ext = if (!src.isDirectory && src.extension.isNotEmpty()) ".${src.extension}" else ""
                val num = (startIndex + idx).toString().padStart(safePad, '0')
                val targetName = "${safePrefix}_$num$ext"
                if (src.name == targetName) {
                    renamed++
                    return@forEachIndexed
                }
                val dst = resolveUniqueFile(parent, targetName)
                if (src.renameTo(dst)) {
                    renamed++
                }
            }
            renamed
        }
    }

    suspend fun saveTextFile(path: String, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            File(path).writeText(content)
        }
    }

    fun getLocalWifiIpAddress(): String {
        return runCatching {
            val interfaces = java.net.NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            for (intf in interfaces) {
                if (!intf.isUp || intf.isLoopback) continue
                for (addr in intf.inetAddresses.toList()) {
                    if (addr is java.net.Inet4Address && !addr.isLoopbackAddress) {
                        return addr.hostAddress ?: continue
                    }
                }
            }
            "127.0.0.1"
        }.getOrDefault("127.0.0.1")
    }
}

fun buildImageColorMatrix(brightness: Float, contrast: Float, filterId: String): android.graphics.ColorMatrix {
    val cm = android.graphics.ColorMatrix()
    when (filterId) {
        "bw" -> cm.setSaturation(0f)
        "sepia" -> {
            cm.setSaturation(0f)
            val sepia = android.graphics.ColorMatrix(
                floatArrayOf(
                    1.0f, 0f, 0f, 0f, 22f,
                    0f, 0.9f, 0f, 0f, 10f,
                    0f, 0f, 0.65f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f,
                )
            )
            cm.postConcat(sepia)
        }
        "warm" -> cm.set(
            floatArrayOf(
                1.12f, 0f, 0f, 0f, 12f,
                0f, 1.03f, 0f, 0f, 4f,
                0f, 0f, 0.88f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        "cool" -> cm.set(
            floatArrayOf(
                0.90f, 0f, 0f, 0f, 0f,
                0f, 1.00f, 0f, 0f, 4f,
                0f, 0f, 1.16f, 0f, 14f,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        "vivid" -> cm.setSaturation(1.55f)
        "contrast" -> cm.set(
            floatArrayOf(
                1.28f, 0f, 0f, 0f, -24f,
                0f, 1.28f, 0f, 0f, -24f,
                0f, 0f, 1.28f, 0f, -24f,
                0f, 0f, 0f, 1f, 0f,
            )
        )
    }
    val b = brightness * 100f
    val c = contrast.coerceIn(0.4f, 2.0f)
    val t = (-0.5f * c + 0.5f) * 255f + b
    val bc = android.graphics.ColorMatrix(
        floatArrayOf(
            c, 0f, 0f, 0f, t,
            0f, c, 0f, 0f, t,
            0f, 0f, c, 0f, t,
            0f, 0f, 0f, 1f, 0f,
        )
    )
    cm.postConcat(bc)
    return cm
}
