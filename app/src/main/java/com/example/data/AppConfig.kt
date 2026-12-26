package com.example.data

enum class ZipCompressionLevel(val id: String, val level: Int, val labelRu: String) {
    STORE("store", 0, "Без сжатия"),
    FAST("fast", 1, "Быстрый"),
    NORMAL("normal", 5, "Нормальный"),
    MAX("max", 9, "Максимальный"),
}

enum class ZipCharset(val id: String, val label: String) {
    UTF8("UTF-8", "UTF-8"),
    CP866("CP866", "CP866"),
    WINDOWS_1251("windows-1251", "Windows-1251"),
}

enum class SevenZipMethod(val id: String, val label: String) {
    LZMA("lzma", "LZMA"),
    LZMA2("lzma2", "LZMA2"),
}

enum class LogSeverity(val tag: String) {
    ALL("ALL"),
    INFO("INFO"),
    WARN("WARN"),
    ERROR("ERROR"),
}

data class ExplorerSettings(
    // Section 1: Interface & Customization
    val dualPaneMode: Boolean = false,
    val dynamicToolbarColor: Boolean = false,
    val showFab: Boolean = true,
    val translucentFab: Boolean = false,

    // Section 2: File List & Thumbnails
    val showParentDotDot: Boolean = true,
    val showFileSize: Boolean = true,
    val showModifiedDate: Boolean = true,
    val showModifiedTime: Boolean = true,
    val thumbImages: Boolean = true,
    val thumbPdf: Boolean = true,
    val thumbVideo: Boolean = true,
    val thumbAudioCovers: Boolean = true,
    val thumbApkIcons: Boolean = true,
    val thumbInArchives: Boolean = false,
    val squareThumbnails: Boolean = false,

    // Section 3: Compression & Archives
    val directArchiveOpen: Boolean = true,
    val zipCompressionLevel: ZipCompressionLevel = ZipCompressionLevel.NORMAL,
    val sevenZipLevel: ZipCompressionLevel = ZipCompressionLevel.NORMAL,
    val zipCharset: ZipCharset = ZipCharset.UTF8,
    val sevenZipMethod: SevenZipMethod = SevenZipMethod.LZMA2,
    val solidArchive7z: Boolean = true,
)

data class DeveloperSettings(
    // Monitoring & Debug HUD
    val fpsOverlay: Boolean = false,
    val cpuRamOverlay: Boolean = false,
    val layoutBoundsOverlay: Boolean = false,
    val logFilter: LogSeverity = LogSeverity.ALL,

    // System & File Ops (ZArchiver-inspired)
    val fastAndroidDataMode: Boolean = false,
    val emulateRootSu: Boolean = false,
    val fixSelinuxContext: Boolean = false,
    val archiveCpuThreads: Int = 4,
    val experimentalUltraCompression: Boolean = false,
    val parallelTarGzOps: Boolean = false,
    val showHiddenSystemFiles: Boolean = false,

    // Testing / Simulation
    val simulateDiskFull99: Boolean = false,
)

data class DiskBenchmarkResult(
    val sizeMb: Int,
    val writeMs: Long,
    val readMs: Long,
    val writeMbPerSec: Float,
    val readMbPerSec: Float,
)

data class CompressionBenchmarkResult(
    val levelLabel: String,
    val threads: Int,
    val rawBytes: Int,
    val compressedBytes: Int,
    val elapsedMs: Long,
    val speedMbPerSec: Float,
    val ratioPercent: Int,
)

data class FileChecksumReport(
    val fileName: String,
    val sizeBytes: Long,
    val md5: String,
    val sha1: String,
    val sha256: String,
)
