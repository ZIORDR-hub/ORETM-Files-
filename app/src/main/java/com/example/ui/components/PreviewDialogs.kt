package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.FilterVintage
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import com.example.data.ApkDetails
import com.example.data.AudioTagMetadata
import com.example.data.FileItem
import com.example.data.PreviewTarget
import com.example.data.ZipEntryItem
import com.example.data.buildImageColorMatrix
import com.example.data.formatBytes
import com.example.i18n.AppStrings
import com.example.ui.theme.CatApkColor
import com.example.ui.theme.CatArchiveColor
import com.example.ui.theme.CatAudioColor
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun PreviewModalHost(
    target: PreviewTarget,
    strings: AppStrings,
    onClose: () -> Unit,
    onShare: (FileItem) -> Unit,
    onExtractZip: (String) -> Unit,
    onCopiedToast: () -> Unit,
    onSaveEditedImage: (path: String, rotation: Float, brightness: Float, contrast: Float, filterId: String, cropRatio: Float?) -> Unit = { _, _, _, _, _, _ -> },
    onCaptureVideoFrame: (path: String, positionMs: Long) -> Unit = { _, _ -> },
    onSaveTextFile: (path: String, content: String) -> Unit = { _, _ -> },
    onNotify: (String) -> Unit = {},
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // Explicit Surface guarantees proper LocalContentColor (never black-on-dark!) inside Dialog windows
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            when (target) {
                is PreviewTarget.ImagePreview -> ImageViewer(
                    file = target.file,
                    strings = strings,
                    onClose = onClose,
                    onShare = { onShare(target.file) },
                    onSaveEdited = { rot, br, ct, filter, ratio ->
                        onSaveEditedImage(target.file.path, rot, br, ct, filter, ratio)
                    },
                )
                is PreviewTarget.VideoPreview -> VideoViewer(
                    file = target.file,
                    strings = strings,
                    onClose = onClose,
                    onCaptureFrame = { pos -> onCaptureVideoFrame(target.file.path, pos) },
                )
                is PreviewTarget.AudioPreview -> AudioViewer(
                    file = target.file,
                    strings = strings,
                    onClose = onClose,
                    onShare = { onShare(target.file) },
                    onNotify = onNotify,
                )
                is PreviewTarget.TextPreview -> TextCodeViewer(
                    file = target.file,
                    content = target.content,
                    strings = strings,
                    onClose = onClose,
                    onCopied = onCopiedToast,
                    onSave = { updated -> onSaveTextFile(target.file.path, updated) },
                    onNotify = onNotify,
                )
                is PreviewTarget.ZipPreview -> ZipInspectorView(
                    file = target.file,
                    entries = target.entries,
                    strings = strings,
                    onClose = onClose,
                    onExtract = { onExtractZip(target.file.path) },
                )
                is PreviewTarget.ApkPreview -> ApkInspectorView(
                    details = target.details,
                    strings = strings,
                    onClose = onClose,
                )
            }
        }
    }
}

// ============================================================
// 1. PHOTO VIEWER + BUILT-IN EDITOR (Crop, Rotate, Filters, Brightness/Contrast, EXIF)
// ============================================================
private enum class PhotoTool { NONE, CROP, FILTER, ADJUST }

private data class PhotoFilterPreset(val id: String, val label: String)

private val photoFilters = listOf(
    PhotoFilterPreset("none", "Оригинал"),
    PhotoFilterPreset("vivid", "Яркий"),
    PhotoFilterPreset("bw", "Ч/Б"),
    PhotoFilterPreset("sepia", "Сепия"),
    PhotoFilterPreset("warm", "Тёплый"),
    PhotoFilterPreset("cool", "Холодный"),
    PhotoFilterPreset("contrast", "Контраст"),
)

@Composable
private fun ImageViewer(
    file: FileItem,
    strings: AppStrings,
    onClose: () -> Unit,
    onShare: () -> Unit,
    onSaveEdited: (rotation: Float, brightness: Float, contrast: Float, filterId: String, cropRatio: Float?) -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    var rotation by remember { mutableFloatStateOf(0f) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var activeFilter by remember { mutableStateOf("none") }
    var cropRatio by remember { mutableStateOf<Float?>(null) }
    var activeTool by remember { mutableStateOf(PhotoTool.NONE) }
    var showExif by remember { mutableStateOf(false) }

    val hasChanges = rotation != 0f || brightness != 0f || contrast != 1f || activeFilter != "none" || cropRatio != null

    val colorFilter = remember(brightness, contrast, activeFilter) {
        val cm = buildImageColorMatrix(brightness, contrast, activeFilter)
        ColorFilter.colorMatrix(ColorMatrix(cm.array))
    }

    val exifData = remember(file.path, showExif) {
        if (!showExif) emptyList() else readExifSummary(file)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05070A))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Preview canvas with optional crop aspect frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 62.dp, bottom = if (activeTool == PhotoTool.NONE) 82.dp else 188.dp),
            contentAlignment = Alignment.Center,
        ) {
            val cropModifier = if (cropRatio != null) {
                Modifier
                    .padding(horizontal = 24.dp)
                    .aspectRatio(cropRatio!!)
                    .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                    .clip(RoundedCornerShape(4.dp))
            } else {
                Modifier.fillMaxSize()
            }

            Box(modifier = cropModifier, contentAlignment = Alignment.Center) {
                val imageModel = remember(file.path, file.contentUri) {
                    val f = File(file.path)
                    when {
                        file.path.startsWith("content://") -> Uri.parse(file.path)
                        f.exists() && f.canRead() -> f
                        !file.contentUri.isNullOrBlank() -> Uri.parse(file.contentUri)
                        else -> f
                    }
                }
                AsyncImage(
                    model = imageModel,
                    contentDescription = file.name,
                    contentScale = if (cropRatio != null) ContentScale.Crop else ContentScale.Fit,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(cropRatio) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 4.5f)
                                scale = nextScale
                                if (nextScale > 1f) {
                                    offsetX += pan.x
                                    offsetY += pan.y
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        }
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY,
                            rotationZ = rotation,
                        ),
                )
            }
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("preview_close_btn")) {
                Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(file.name, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(formatBytes(file.sizeBytes), style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
            }
            IconButton(onClick = { showExif = true }) {
                Icon(Icons.Outlined.Info, contentDescription = "EXIF", tint = Color.White)
            }
            if (hasChanges) {
                IconButton(onClick = {
                    onSaveEdited(rotation, brightness, contrast, activeFilter, cropRatio)
                }) {
                    Icon(Icons.Outlined.Save, contentDescription = "Save", tint = Color(0xFF34D399))
                }
            }
            IconButton(onClick = onShare) {
                Icon(Icons.Outlined.Share, contentDescription = strings.actionShare, tint = Color.White)
            }
        }

        // Bottom Editor Dock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xE60B0D12))
                .padding(top = 8.dp, bottom = 10.dp),
        ) {
            AnimatedVisibility(visible = activeTool == PhotoTool.CROP) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val ratios = listOf(
                        null to "Свободно",
                        1f to "1:1",
                        4f / 3f to "4:3",
                        3f / 4f to "3:4",
                        16f / 9f to "16:9",
                    )
                    ratios.forEach { (r, label) ->
                        val selected = cropRatio == r
                        DarkChoiceChip(label, selected) { cropRatio = r }
                    }
                }
            }

            AnimatedVisibility(visible = activeTool == PhotoTool.FILTER) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    photoFilters.forEach { preset ->
                        DarkChoiceChip(preset.label, activeFilter == preset.id) {
                            activeFilter = preset.id
                        }
                    }
                }
            }

            AnimatedVisibility(visible = activeTool == PhotoTool.ADJUST) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Яркость", color = Color(0xFFCBD5E1), fontSize = 12.sp, modifier = Modifier.width(78.dp))
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            valueRange = -0.6f..0.6f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF38BDF8)),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Контраст", color = Color(0xFFCBD5E1), fontSize = 12.sp, modifier = Modifier.width(78.dp))
                        Slider(
                            value = contrast,
                            onValueChange = { contrast = it },
                            valueRange = 0.5f..1.8f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF8B5CF6)),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                PhotoToolBtn(Icons.Outlined.Crop, "Обрезка", activeTool == PhotoTool.CROP) {
                    activeTool = if (activeTool == PhotoTool.CROP) PhotoTool.NONE else PhotoTool.CROP
                }
                PhotoToolBtn(Icons.AutoMirrored.Rounded.RotateRight, "Поворот", false) {
                    rotation = (rotation + 90f) % 360f
                }
                PhotoToolBtn(Icons.Outlined.FilterVintage, "Фильтры", activeTool == PhotoTool.FILTER) {
                    activeTool = if (activeTool == PhotoTool.FILTER) PhotoTool.NONE else PhotoTool.FILTER
                }
                PhotoToolBtn(Icons.Outlined.Tune, "Свет", activeTool == PhotoTool.ADJUST) {
                    activeTool = if (activeTool == PhotoTool.ADJUST) PhotoTool.NONE else PhotoTool.ADJUST
                }
                PhotoToolBtn(Icons.Outlined.Info, "EXIF", false) { showExif = true }
            }
        }
    }

    if (showExif) {
        AlertDialog(
            onDismissRequest = { showExif = false },
            containerColor = Color(0xFF14171F),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCBD5E1),
            title = { Text("EXIF-данные фото", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exifData.forEach { (k, v) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(k, color = Color(0xFF94A3B8), style = MaterialTheme.typography.bodySmall)
                            Text(v, color = Color.White, style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExif = false }) { Text(strings.close, color = Color(0xFF38BDF8)) }
            },
        )
    }
}

@Composable
private fun PhotoToolBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (active) Color(0xFF38BDF8) else Color.White
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = tint, fontSize = 11.sp, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun DarkChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(19.dp))
            .clickable(onClick = onClick)
            .border(
                width = 1.dp,
                color = if (selected) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(19.dp),
            ),
        color = if (selected) Color(0xFF38BDF8).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(19.dp),
    ) {
        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
            Text(label, color = if (selected) Color(0xFFBAE6FD) else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun readExifSummary(file: FileItem): List<Pair<String, String>> {
    val result = mutableListOf<Pair<String, String>>()
    result.add("Файл" to file.name)
    result.add("Размер" to formatBytes(file.sizeBytes))
    result.add("Дата" to SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(file.lastModified)))
    runCatching {
        val exif = ExifInterface(file.path)
        val w = exif.getAttribute(ExifInterface.TAG_IMAGE_WIDTH)
        val h = exif.getAttribute(ExifInterface.TAG_IMAGE_LENGTH)
        if (!w.isNullOrBlank() && !h.isNullOrBlank() && w != "0") result.add("Разрешение" to "${w} × ${h}")
        exif.getAttribute(ExifInterface.TAG_MAKE)?.let { result.add("Производитель" to it) }
        exif.getAttribute(ExifInterface.TAG_MODEL)?.let { result.add("Камера" to it) }
        exif.getAttribute(ExifInterface.TAG_F_NUMBER)?.let { result.add("Диафрагма" to "f/$it") }
        exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS)?.let { result.add("ISO" to it) }
        exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH)?.let { result.add("Фокусное" to it) }
        val lat = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE)
        result.add("GPS" to if (lat != null) "Есть координаты" else "Отсутствует")
    }
    return result
}

// ============================================================
// 2. PRO VIDEO PLAYER (Speed 0.5x–2x, Brightness/Volume Gestures, Screenshot, Screen Lock)
// ============================================================
@Composable
private fun VideoViewer(
    file: FileItem,
    strings: AppStrings,
    onClose: () -> Unit,
    onCaptureFrame: (positionMs: Long) -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var posMs by remember { mutableIntStateOf(0) }
    var durMs by remember { mutableIntStateOf(1) }

    var brightnessLevel by remember { mutableFloatStateOf(0.65f) }
    var volumeLevel by remember {
        mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume)
    }
    var gestureHudText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(gestureHudText) {
        if (gestureHudText != null) {
            delay(1100L)
            gestureHudText = null
        }
    }

    LaunchedEffect(isPlaying, videoViewRef) {
        while (true) {
            videoViewRef?.let { vv ->
                runCatching {
                    posMs = vv.currentPosition
                    if (vv.duration > 0) durMs = vv.duration
                }
            }
            delay(250L)
        }
    }

    fun applySpeed(speed: Float) {
        playbackSpeed = speed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mediaPlayerRef?.let { mp ->
                    mp.playbackParams = mp.playbackParams.setSpeed(speed)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AndroidView(
            factory = {
                VideoView(context).apply {
                    videoViewRef = this
                    setVideoURI(Uri.fromFile(File(file.path)))
                    setOnPreparedListener { mp ->
                        mediaPlayerRef = mp
                        durMs = mp.duration.coerceAtLeast(1)
                        mp.start()
                        isPlaying = true
                    }
                    setOnCompletionListener { isPlaying = false }
                }
            },
            modifier = Modifier.fillMaxSize().align(Alignment.Center),
        )

        // Gesture overlay: left vertical drag = Brightness, right vertical drag = Volume, tap = show/hide HUD
        if (!isLocked) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { controlsVisible = !controlsVisible }
                        }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                val delta = -dragAmount / 500f
                                brightnessLevel = (brightnessLevel + delta).coerceIn(0.05f, 1f)
                                activity?.window?.let { win ->
                                    val lp = win.attributes
                                    lp.screenBrightness = brightnessLevel
                                    win.attributes = lp
                                }
                                gestureHudText = "Яркость ${(brightnessLevel * 100).toInt()}%"
                            }
                        },
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { controlsVisible = !controlsVisible }
                        }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                val delta = -dragAmount / 500f
                                volumeLevel = (volumeLevel + delta).coerceIn(0f, 1f)
                                val volInt = (volumeLevel * maxVolume).toInt().coerceIn(0, maxVolume)
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volInt, 0)
                                gestureHudText = "Громкость ${(volumeLevel * 100).toInt()}%"
                            }
                        },
                )
            }
        }

        // Floating Brightness / Volume Gesture HUD
        AnimatedVisibility(
            visible = gestureHudText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                color = Color(0xCC111318),
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val isBrightness = gestureHudText?.startsWith("Яркость") == true
                    Icon(
                        imageVector = if (isBrightness) Icons.Outlined.Brightness6 else Icons.Outlined.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(gestureHudText.orEmpty(), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Locked floating unlock button
        if (isLocked) {
            IconButton(
                onClick = { isLocked = false; controlsVisible = true },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xBB111318)),
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = "Unlock", tint = Color(0xFF34D399))
            }
        }

        // Top Bar
        AnimatedVisibility(
            visible = controlsVisible && !isLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("preview_close_btn")) {
                    Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = Color.White)
                }
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onCaptureFrame(posMs.toLong()) }) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = "Screenshot", tint = Color.White)
                }
                IconButton(onClick = { isLocked = true }) {
                    Icon(Icons.Outlined.LockOpen, contentDescription = "Lock screen", tint = Color.White)
                }
            }
        }

        // Bottom Transport & Speed Bar
        AnimatedVisibility(
            visible = controlsVisible && !isLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Slider(
                    value = posMs.toFloat().coerceIn(0f, durMs.toFloat()),
                    onValueChange = {
                        posMs = it.toInt()
                        videoViewRef?.seekTo(posMs)
                    },
                    valueRange = 0f..durMs.toFloat().coerceAtLeast(1f),
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF8B5CF6)),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatDurationMs(posMs), color = Color(0xFFCBD5E1), fontSize = 11.sp, fontFamily = MonoFontFamily)
                    Text("Свайп слева: яркость · справа: звук", color = Color(0xFF94A3B8), fontSize = 10.sp)
                    Text(formatDurationMs(durMs), color = Color(0xFFCBD5E1), fontSize = 11.sp, fontFamily = MonoFontFamily)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { spd ->
                            val selected = abs(playbackSpeed - spd) < 0.01f
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) Color(0xFF8B5CF6) else Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { applySpeed(spd) },
                            ) {
                                Text(
                                    text = if (spd == 1f) "1x" else "${spd}x",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            videoViewRef?.let { vv ->
                                if (vv.isPlaying) { vv.pause(); isPlaying = false }
                                else { vv.start(); isPlaying = true }
                            }
                        },
                        shape = CircleShape,
                        color = Color(0xFF8B5CF6),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// 3. PRO MUSIC PLAYER (Crystal White Dark Text, Live Equalizer, Sleep Timer, Repeat, Tag Editor)
// ============================================================
@Composable
private fun AudioViewer(
    file: FileItem,
    strings: AppStrings,
    onClose: () -> Unit,
    onShare: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val extColors = LocalOretmColors.current
    val primaryText = if (extColors.isDark) Color.White else MaterialTheme.colorScheme.onBackground
    val secondaryText = if (extColors.isDark) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant

    var isPlaying by remember { mutableStateOf(false) }
    var isLooping by remember { mutableStateOf(false) }
    var positionMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(1) }
    var sleepSecondsLeft by remember { mutableIntStateOf(0) }
    var eqPreset by remember { mutableStateOf("Норма") }
    var showEqRow by remember { mutableStateOf(false) }
    var showTagDialog by remember { mutableStateOf(false) }

    var tagMeta by remember(file.path) {
        mutableStateOf(readAudioTags(file))
    }

    var equalizerRef by remember { mutableStateOf<Equalizer?>(null) }

    val player = remember(file.path) {
        runCatching {
            MediaPlayer.create(context, Uri.fromFile(File(file.path)))?.apply {
                durationMs = duration.coerceAtLeast(1)
                setOnCompletionListener { if (!isLooping) isPlaying = false }
                runCatching {
                    equalizerRef = Equalizer(0, audioSessionId).apply { enabled = true }
                }
            }
        }.getOrNull()
    }

    DisposableEffect(player) {
        onDispose {
            runCatching {
                equalizerRef?.release()
                player?.stop()
                player?.release()
            }
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying && player != null) {
            positionMs = runCatching { player.currentPosition }.getOrDefault(0)
            delay(150L)
        }
    }

    LaunchedEffect(sleepSecondsLeft) {
        if (sleepSecondsLeft > 0) {
            delay(1000L)
            sleepSecondsLeft -= 1
            if (sleepSecondsLeft == 0) {
                runCatching { player?.pause() }
                isPlaying = false
                onNotify("Таймер сна: воспроизведение остановлено")
            }
        }
    }

    val eqPhase by rememberInfiniteTransition(label = "eq_anim").animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "eq_phase",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (extColors.isDark) Brush.verticalGradient(listOf(Color(0xFF1A1025), MaterialTheme.colorScheme.background))
                else Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f), MaterialTheme.colorScheme.background))
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("preview_close_btn")) {
                Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = primaryText)
            }
            Text("Аудиоплеер", style = MaterialTheme.typography.titleMedium, color = primaryText, fontWeight = FontWeight.SemiBold)
            Row {
                IconButton(onClick = { showTagDialog = true }) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Tags", tint = primaryText)
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = strings.actionShare, tint = primaryText)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Album Art + Live Equalizer Overlay
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .background(CatAudioColor.copy(alpha = 0.16f))
                    .border(1.5.dp, CatAudioColor.copy(alpha = 0.35f), RoundedCornerShape(36.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.AudioFile, contentDescription = null, tint = CatAudioColor, modifier = Modifier.size(68.dp))
            }

            Spacer(Modifier.height(20.dp))

            // Animated Live Equalizer Bars
            Canvas(modifier = Modifier.fillMaxWidth(0.72f).height(34.dp)) {
                val barCount = 18
                val gap = 6.dp.toPx()
                val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(3f)
                for (i in 0 until barCount) {
                    val activeBoost = when (eqPreset) {
                        "Бас" -> if (i < 6) 1.0f else 0.65f
                        "Рок" -> if (i < 5 || i > 12) 0.95f else 0.6f
                        "Поп" -> if (i in 5..12) 0.95f else 0.6f
                        else -> 0.85f
                    }
                    val factor = if (isPlaying) {
                        (0.28f + 0.72f * abs(sin(eqPhase + i * 0.55f)) * activeBoost).coerceIn(0.18f, 1f)
                    } else 0.18f
                    val barH = size.height * factor
                    drawRoundRect(
                        color = if (i % 3 == 0) Color(0xFF8B5CF6) else CatAudioColor,
                        topLeft = Offset(i * (barW + gap), size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = tagMeta.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = primaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${tagMeta.artist} · ${tagMeta.album}",
                style = MaterialTheme.typography.bodySmall,
                color = secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(formatBytes(file.sizeBytes), style = MaterialTheme.typography.labelSmall, color = secondaryText.copy(alpha = 0.8f))

            Spacer(Modifier.height(22.dp))
            Slider(
                value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                onValueChange = { value ->
                    positionMs = value.toInt()
                    player?.seekTo(positionMs)
                },
                valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(thumbColor = CatAudioColor, activeTrackColor = CatAudioColor),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDurationMs(positionMs), style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = secondaryText)
                if (sleepSecondsLeft > 0) {
                    Text("Сон: ${formatDurationMs(sleepSecondsLeft * 1000)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                }
                Text(formatDurationMs(durationMs), style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = secondaryText)
            }

            Spacer(Modifier.height(18.dp))

            // Controls Row: EQ / Play-Pause / Repeat / Sleep Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { showEqRow = !showEqRow }) {
                    Icon(
                        Icons.Outlined.Equalizer,
                        contentDescription = "Equalizer",
                        tint = if (showEqRow) CatAudioColor else primaryText,
                    )
                }
                Surface(
                    onClick = {
                        player?.let { mp ->
                            if (mp.isPlaying) { mp.pause(); isPlaying = false }
                            else { mp.start(); isPlaying = true }
                        }
                    },
                    shape = CircleShape,
                    color = CatAudioColor,
                    modifier = Modifier.size(68.dp).testTag("audio_play_pause_btn"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
                IconButton(onClick = {
                    isLooping = !isLooping
                    player?.isLooping = isLooping
                    onNotify(if (isLooping) "Повтор трека включён" else "Повтор выключен")
                }) {
                    Icon(
                        imageVector = if (isLooping) Icons.Outlined.RepeatOne else Icons.Outlined.Repeat,
                        contentDescription = "Repeat",
                        tint = if (isLooping) CatAudioColor else primaryText,
                    )
                }
                IconButton(onClick = {
                    val next = when {
                        sleepSecondsLeft == 0 -> 60
                        sleepSecondsLeft <= 60 -> 300
                        sleepSecondsLeft <= 300 -> 900
                        sleepSecondsLeft <= 900 -> 1800
                        else -> 0
                    }
                    sleepSecondsLeft = next
                    onNotify(if (next == 0) "Таймер сна выключен" else "Таймер сна: ${next / 60} мин")
                }) {
                    Icon(
                        Icons.Outlined.Bedtime,
                        contentDescription = "Sleep Timer",
                        tint = if (sleepSecondsLeft > 0) Color(0xFF34D399) else primaryText,
                    )
                }
            }

            AnimatedVisibility(visible = showEqRow) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Норма", "Бас", "Рок", "Поп", "Джаз", "Классика").forEachIndexed { idx, preset ->
                        val selected = eqPreset == preset
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) CatAudioColor else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable {
                                eqPreset = preset
                                runCatching {
                                    equalizerRef?.let { eq ->
                                        if (eq.numberOfPresets > idx) eq.usePreset(idx.toShort())
                                    }
                                }
                            },
                        ) {
                            Text(
                                text = preset,
                                color = if (selected) Color.White else primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTagDialog) {
        var titleInput by remember { mutableStateOf(tagMeta.title) }
        var artistInput by remember { mutableStateOf(tagMeta.artist) }
        var albumInput by remember { mutableStateOf(tagMeta.album) }
        AlertDialog(
            onDismissRequest = { showTagDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = primaryText,
            textContentColor = secondaryText,
            title = { Text("Редактировать теги", color = primaryText, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = titleInput, onValueChange = { titleInput = it }, label = { Text("Название") }, singleLine = true)
                    OutlinedTextField(value = artistInput, onValueChange = { artistInput = it }, label = { Text("Исполнитель") }, singleLine = true)
                    OutlinedTextField(value = albumInput, onValueChange = { albumInput = it }, label = { Text("Альбом") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    tagMeta = AudioTagMetadata(
                        title = titleInput.ifBlank { file.name },
                        artist = artistInput.ifBlank { "Неизвестный" },
                        album = albumInput.ifBlank { "ORETM Audio" },
                    )
                    showTagDialog = false
                    onNotify("Теги обновлены")
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showTagDialog = false }) { Text(strings.cancel) } },
        )
    }
}

private fun readAudioTags(file: FileItem): AudioTagMetadata {
    var title = file.name.substringBeforeLast('.')
    var artist = "ORETM Audio"
    var album = "Локальная библиотека"
    runCatching {
        val mmr = MediaMetadataRetriever()
        mmr.setDataSource(file.path)
        mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }?.let { title = it }
        mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }?.let { artist = it }
        mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.takeIf { it.isNotBlank() }?.let { album = it }
        mmr.release()
    }
    return AudioTagMetadata(title, artist, album)
}

private fun formatDurationMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}

// ============================================================
// 4. BUILT-IN CODE EDITOR & JSON/TXT VIEWER (Syntax Highlighting, Line Numbers, Search, Edit & Save)
// ============================================================
@Composable
private fun TextCodeViewer(
    file: FileItem,
    content: String,
    strings: AppStrings,
    onClose: () -> Unit,
    onCopied: () -> Unit,
    onSave: (String) -> Unit = {},
    onNotify: (String) -> Unit = {},
) {
    val extColors = LocalOretmColors.current
    val primaryText = if (extColors.isDark) Color.White else MaterialTheme.colorScheme.onBackground
    val secondaryText = if (extColors.isDark) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
    val clipboard = LocalClipboardManager.current

    var editableText by remember(content) { mutableStateOf(content) }
    var isEditing by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val ext = file.extension.lowercase()
    val lines = remember(editableText) { editableText.lines() }
    val isDirty = editableText != content
    val matchCount = remember(editableText, searchQuery) {
        if (searchQuery.isBlank()) 0
        else Regex(Regex.escape(searchQuery), RegexOption.IGNORE_CASE).findAll(editableText).count()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("preview_close_btn")) {
                Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = primaryText)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name + if (isDirty) " *" else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${lines.size} строк · ${ext.uppercase().ifEmpty { "TXT" }} · ${formatBytes(file.sizeBytes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryText,
                )
            }
            IconButton(onClick = { showSearch = !showSearch }) {
                Icon(Icons.Outlined.Search, contentDescription = "Search in file", tint = if (showSearch) MaterialTheme.colorScheme.primary else primaryText)
            }
            if (ext == "json") {
                TextButton(onClick = {
                    runCatching {
                        val trimmed = editableText.trim()
                        val pretty = if (trimmed.startsWith("[")) org.json.JSONArray(trimmed).toString(2)
                        else org.json.JSONObject(trimmed).toString(2)
                        editableText = pretty
                        onNotify("JSON отформатирован")
                    }.onFailure {
                        onNotify("Ошибка JSON: ${it.message}")
                    }
                }) {
                    Text("{ }", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = { isEditing = !isEditing }) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = if (isEditing) MaterialTheme.colorScheme.primary else primaryText)
            }
            if (isDirty) {
                IconButton(onClick = {
                    onSave(editableText)
                    isEditing = false
                }) {
                    Icon(Icons.Outlined.Save, contentDescription = "Save", tint = Color(0xFF10B981))
                }
            } else {
                IconButton(onClick = {
                    clipboard.setText(AnnotatedString(editableText))
                    onCopied()
                }) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = strings.copy, tint = primaryText)
                }
            }
        }

        // Inline Search Bar
        AnimatedVisibility(visible = showSearch) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Поиск внутри файла...", color = secondaryText) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                if (searchQuery.isNotBlank()) {
                    Text(
                        text = "$matchCount",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (matchCount > 0) Color(0xFF10B981) else Color(0xFFEF4444),
                    )
                }
            }
        }

        if (isEditing) {
            OutlinedTextField(
                value = editableText,
                onValueChange = { editableText = it },
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = MonoFontFamily,
                    color = primaryText,
                    lineHeight = 19.sp,
                ),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp),
            )
        } else {
            val isDark = extColors.isDark
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .horizontalScroll(rememberScrollState())
                    .padding(14.dp),
            ) {
                // Line numbers column
                Column(modifier = Modifier.padding(end = 14.dp)) {
                    lines.indices.forEach { i ->
                        Text(
                            text = (i + 1).toString().padStart(lines.size.toString().length, ' '),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = MonoFontFamily,
                            color = secondaryText.copy(alpha = 0.5f),
                            lineHeight = 19.sp,
                        )
                    }
                }
                // Syntax-highlighted code lines
                Column {
                    lines.forEach { line ->
                        val annotated = remember(line, ext, isDark, searchQuery) {
                            highlightCodeLine(line, ext, isDark, primaryText, searchQuery)
                        }
                        Text(
                            text = annotated,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = MonoFontFamily,
                            lineHeight = 19.sp,
                        )
                    }
                }
            }
        }
    }
}

private val codeKeywords = setOf(
    "fun", "val", "var", "class", "object", "interface", "return", "if", "else", "when", "for", "while",
    "import", "package", "private", "public", "override", "suspend", "true", "false", "null",
    "function", "const", "let", "export", "def", "from", "async", "await", "SELECT", "FROM", "WHERE",
)

private fun highlightCodeLine(
    line: String,
    ext: String,
    isDark: Boolean,
    defaultColor: Color,
    searchQuery: String,
): AnnotatedString {
    if (line.isEmpty()) return AnnotatedString(" ")
    val keyColor = if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
    val kwColor = if (isDark) Color(0xFFC084FC) else Color(0xFF7E22CE)
    val strColor = if (isDark) Color(0xFF86EFAC) else Color(0xFF15803D)
    val numColor = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
    val commentColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val hitBg = Color(0x66FACC15)

    return androidx.compose.ui.text.buildAnnotatedString {
        append(line)
        addStyle(androidx.compose.ui.text.SpanStyle(color = defaultColor), 0, line.length)

        val trimmed = line.trimStart()
        if (trimmed.startsWith("//") || trimmed.startsWith("#") || trimmed.startsWith("<!--")) {
            addStyle(androidx.compose.ui.text.SpanStyle(color = commentColor), 0, line.length)
        } else {
            // Strings
            Regex("\"[^\"]*\"|'[^']*'").findAll(line).forEach { m ->
                val isJsonKey = ext == "json" && line.substring(m.range.last + 1).trimStart().startsWith(":")
                addStyle(
                    androidx.compose.ui.text.SpanStyle(color = if (isJsonKey) keyColor else strColor),
                    m.range.first,
                    m.range.last + 1,
                )
            }
            // Numbers
            Regex("\\b\\d+(\\.\\d+)?\\b").findAll(line).forEach { m ->
                addStyle(androidx.compose.ui.text.SpanStyle(color = numColor), m.range.first, m.range.last + 1)
            }
            // Keywords
            Regex("\\b[A-Za-z_]+\\b").findAll(line).forEach { m ->
                if (m.value in codeKeywords) {
                    addStyle(
                        androidx.compose.ui.text.SpanStyle(color = kwColor, fontWeight = FontWeight.SemiBold),
                        m.range.first,
                        m.range.last + 1,
                    )
                }
            }
            // XML/HTML tags
            if (ext in setOf("xml", "html", "htm")) {
                Regex("</?[A-Za-z0-9_:-]+/?>").findAll(line).forEach { m ->
                    addStyle(androidx.compose.ui.text.SpanStyle(color = keyColor), m.range.first, m.range.last + 1)
                }
            }
        }
        // Highlight search matches
        if (searchQuery.isNotBlank()) {
            Regex(Regex.escape(searchQuery), RegexOption.IGNORE_CASE).findAll(line).forEach { m ->
                addStyle(
                    androidx.compose.ui.text.SpanStyle(background = hitBg, fontWeight = FontWeight.Bold),
                    m.range.first,
                    m.range.last + 1,
                )
            }
        }
    }
}

// ============================================================
// 5. ZIP INSPECTOR (FIXED: All titles, headings, and entries crystal white in dark themes!)
// ============================================================
@Composable
private fun ZipInspectorView(
    file: FileItem,
    entries: List<ZipEntryItem>,
    strings: AppStrings,
    onClose: () -> Unit,
    onExtract: () -> Unit,
) {
    val extColors = LocalOretmColors.current
    val primaryText = if (extColors.isDark) Color.White else MaterialTheme.colorScheme.onBackground
    val secondaryText = if (extColors.isDark) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("preview_close_btn")) {
                Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = primaryText)
            }
            Icon(Icons.Rounded.FolderZip, contentDescription = null, tint = CatArchiveColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(file.name, style = MaterialTheme.typography.titleMedium, color = primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${entries.size} entries · ${formatBytes(file.sizeBytes)}", style = MaterialTheme.typography.labelSmall, color = secondaryText)
            }
        }

        Button(
            onClick = onExtract,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CatArchiveColor, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(48.dp)
                .testTag("extract_zip_btn"),
        ) {
            Icon(Icons.Outlined.Unarchive, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.extractHere, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }

        Text(
            text = strings.archiveContents,
            style = MaterialTheme.typography.labelLarge,
            color = secondaryText,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(entries, key = { it.fullName }) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, extColors.subtleBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (entry.isDirectory) Icons.Outlined.Folder else Icons.Outlined.InsertDriveFile,
                        contentDescription = null,
                        tint = if (entry.isDirectory) MaterialTheme.colorScheme.primary else CatArchiveColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.fullName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!entry.isDirectory) {
                            Text(
                                text = "${formatBytes(entry.sizeBytes)} → ${formatBytes(entry.compressedSizeBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = secondaryText,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// 6. APK INSPECTOR (Fixed crisp dark-mode contrast)
// ============================================================
@Composable
private fun ApkInspectorView(
    details: ApkDetails,
    strings: AppStrings,
    onClose: () -> Unit,
) {
    val extColors = LocalOretmColors.current
    val primaryText = if (extColors.isDark) Color.White else MaterialTheme.colorScheme.onBackground
    val secondaryText = if (extColors.isDark) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("preview_close_btn")) {
                Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = primaryText)
            }
            Text("APK Inspector", style = MaterialTheme.typography.titleLarge, color = primaryText)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(20.dp)),
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        val iconBitmap = remember(details.filePath) {
                            runCatching { details.icon?.toBitmap(128, 128)?.asImageBitmap() }.getOrNull()
                        }
                        if (iconBitmap != null) {
                            Image(
                                bitmap = iconBitmap,
                                contentDescription = details.appName,
                                modifier = Modifier.size(62.dp).clip(RoundedCornerShape(16.dp)),
                            )
                        } else {
                            Box(
                                modifier = Modifier.size(62.dp).clip(RoundedCornerShape(16.dp)).background(CatApkColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.Android, contentDescription = null, tint = CatApkColor, modifier = Modifier.size(34.dp))
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(details.appName, style = MaterialTheme.typography.headlineSmall, color = primaryText, fontWeight = FontWeight.Bold)
                            Text(details.packageName, style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = secondaryText)
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(18.dp)),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ApkMetaRow(strings.apkPackage, details.packageName, primaryText, secondaryText)
                        ApkMetaRow(strings.apkVersion, "${details.versionName} (${details.versionCode})", primaryText, secondaryText)
                        ApkMetaRow(strings.apkSdk, "API ${details.minSdk} / API ${details.targetSdk}", primaryText, secondaryText)
                        ApkMetaRow(strings.apkSize, formatBytes(details.fileSizeBytes), primaryText, secondaryText)
                    }
                }
            }

            item {
                Text(
                    text = "${strings.apkPermissions} (${details.permissions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryText,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            if (details.permissions.isEmpty()) {
                item {
                    Text(strings.apkNoPermissions, style = MaterialTheme.typography.bodyMedium, color = secondaryText)
                }
            } else {
                items(details.permissions) { perm ->
                    Text(
                        text = perm.removePrefix("android.permission."),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = primaryText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, extColors.subtleBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ApkMetaRow(label: String, value: String, primaryText: Color, secondaryText: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = secondaryText)
        Text(value, style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, fontWeight = FontWeight.SemiBold, color = primaryText)
    }
}
