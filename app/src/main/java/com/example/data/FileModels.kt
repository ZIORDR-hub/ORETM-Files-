package com.example.data

import android.graphics.drawable.Drawable

enum class FileCategory(val id: String) {
    DOCUMENTS("documents"),
    IMAGES("images"),
    VIDEO("video"),
    AUDIO("audio"),
    ARCHIVES("archives"),
    APK("apk"),
    DOWNLOADS("downloads"),
    RECENT("recent"),
}

enum class SourceType(val id: String) {
    CAMERA("camera"),
    SCREENSHOTS("screenshots"),
    RECORDER("recorder"),
}

enum class SortOption(val id: String) {
    NAME_ASC("name_asc"),
    SIZE_DESC("size_desc"),
    DATE_DESC("date_desc"),
    TYPE_ASC("type_asc"),
}

enum class ViewMode(val id: String) {
    DETAILED("detailed"),
    COMPACT("compact"),
    GRID("grid"),
}

data class ClipboardState(
    val paths: List<String>,
    val isCut: Boolean,
)

data class FileInfoReport(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val totalSizeBytes: Long,
    val filesCount: Int,
    val foldersCount: Int,
    val lastModified: Long,
    val mimeType: String,
    val sha256Short: String,
)

enum class CleanCategoryId { APP_CACHE, TEMP_FILES, EMPTY_FOLDERS, APK_FILES }

data class CleanCategoryItem(
    val id: CleanCategoryId,
    val bytes: Long,
    val count: Int,
    val paths: List<String>,
    val selected: Boolean = true,
)

data class DeepCleanScanResult(
    val categories: List<CleanCategoryItem>,
    val totalBytes: Long,
)

enum class SizeFilter(val id: String) {
    ALL("all"),
    SMALL("small"),
    MEDIUM("medium"),
    LARGE("large"),
}

enum class DateFilter(val id: String) {
    ALL("all"),
    TODAY("today"),
    WEEK("week"),
    MONTH("month"),
}

enum class MainTab(val id: String) {
    RECENT("recent"),
    OVERVIEW("overview"),
    PHOTOS("photos"),
    FILES("files"),
    VAULT("vault"),
    SETTINGS("settings"),
    FTP("ftp"),
    TRANSFER("transfer"),
    STORAGE("storage"),
    ABOUT("about"),
    DEVELOPER("developer"),
    DUPLICATES("duplicates"),
    LARGE_FILES("large_files"),
}

data class CryptoBenchmarkResult(
    val payloadBytes: Int,
    val encryptMs: Long,
    val decryptMs: Long,
    val throughputMbPerSec: Float,
    val integrityMatch: Boolean,
    val sha256Preview: String,
)

data class DuplicateGroup(
    val hashShort: String,
    val sizeBytes: Long,
    val files: List<FileItem>,
) {
    val wastedBytes: Long get() = sizeBytes * (files.size - 1).coerceAtLeast(0)
}

data class AudioTagMetadata(
    val title: String,
    val artist: String,
    val album: String,
)

data class FileItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val extension: String,
    val childCount: Int = 0,
    val isInVault: Boolean = false,
    val isInTrash: Boolean = false,
    val isFavorite: Boolean = false,
    val albumName: String = "",
    val contentUri: String? = null,
) {
    val category: FileCategory?
        get() = if (isDirectory) null else extensionToCategory(extension)
}

data class ZipEntryItem(
    val name: String,
    val fullName: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val compressedSizeBytes: Long,
    val lastModified: Long,
)

data class ApkDetails(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val fileSizeBytes: Long,
    val permissions: List<String>,
    val icon: Drawable?,
    val filePath: String,
    val isCurrentApp: Boolean = false,
)

data class StorageAnalytics(
    val totalBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long,
    val workspaceBytes: Long,
    val junkBytes: Long,
    val hasAllFilesAccess: Boolean,
    val categoryBytes: Map<FileCategory, Long>,
    val categoryCounts: Map<FileCategory, Int>,
)

data class JunkCleanupReport(
    val reclaimedBytes: Long,
    val deletedFilesCount: Int,
)

data class SearchFilters(
    val query: String = "",
    val category: FileCategory? = null,
    val sizeFilter: SizeFilter = SizeFilter.ALL,
    val dateFilter: DateFilter = DateFilter.ALL,
)

sealed class PreviewTarget {
    data class ImagePreview(val file: FileItem) : PreviewTarget()
    data class VideoPreview(val file: FileItem) : PreviewTarget()
    data class AudioPreview(val file: FileItem) : PreviewTarget()
    data class TextPreview(val file: FileItem, val content: String) : PreviewTarget()
    data class ZipPreview(val file: FileItem, val entries: List<ZipEntryItem>) : PreviewTarget()
    data class ApkPreview(val details: ApkDetails) : PreviewTarget()
}

fun extensionToCategory(ext: String): FileCategory? = when (ext.lowercase()) {
    "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "svg" -> FileCategory.IMAGES
    "mp4", "mkv", "mov", "avi", "webm", "3gp", "m4v" -> FileCategory.VIDEO
    "mp3", "wav", "flac", "aac", "ogg", "m4a", "opus", "amr" -> FileCategory.AUDIO
    "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "json", "xml",
    "html", "htm", "css", "js", "ts", "kt", "java", "py", "yml", "yaml", "csv", "log",
    "gradle", "kts", "sh", "sql", "ini", "toml" -> FileCategory.DOCUMENTS
    "apk", "apks", "xapk", "aab" -> FileCategory.APK
    "zip", "rar", "7z", "tar", "gz", "bz2", "xz" -> FileCategory.ARCHIVES
    else -> null
}

fun isTextExtension(ext: String): Boolean = ext.lowercase() in setOf(
    "txt", "md", "json", "xml", "html", "htm", "css", "js", "ts", "kt", "java", "py",
    "yml", "yaml", "csv", "log", "gradle", "kts", "sh", "sql", "ini", "toml", "cfg",
    "conf", "properties", "env", "gitignore", "pro",
)

fun isImageExtension(ext: String): Boolean = ext.lowercase() in setOf(
    "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic",
)

fun isVideoExtension(ext: String): Boolean = ext.lowercase() in setOf(
    "mp4", "mkv", "mov", "avi", "webm", "3gp", "m4v",
)

fun isAudioExtension(ext: String): Boolean = ext.lowercase() in setOf(
    "mp3", "wav", "flac", "aac", "ogg", "m4a", "opus", "amr",
)

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var idx = 0
    while (value >= 1024.0 && idx < units.lastIndex) {
        value /= 1024.0
        idx++
    }
    return if (idx == 0) "$bytes B"
    else if (value >= 100) String.format("%.0f %s", value, units[idx])
    else if (value >= 10) String.format("%.1f %s", value, units[idx])
    else String.format("%.2f %s", value, units[idx])
}

fun mimeTypeForExtension(ext: String): String = when (ext.lowercase()) {
    "jpg", "jpeg" -> "image/jpeg"
    "png" -> "image/png"
    "webp" -> "image/webp"
    "gif" -> "image/gif"
    "mp4" -> "video/mp4"
    "webm" -> "video/webm"
    "mkv" -> "video/x-matroska"
    "mp3" -> "audio/mpeg"
    "wav" -> "audio/wav"
    "ogg" -> "audio/ogg"
    "m4a" -> "audio/mp4"
    "pdf" -> "application/pdf"
    "zip" -> "application/zip"
    "rar" -> "application/vnd.rar"
    "7z" -> "application/x-7z-compressed"
    "apk" -> "application/vnd.android.package-archive"
    "json" -> "application/json"
    "html", "htm" -> "text/html"
    "xml" -> "application/xml"
    "txt", "md", "kt", "java", "py", "js", "css", "yml", "yaml", "csv", "log" -> "text/plain"
    else -> "application/octet-stream"
}
