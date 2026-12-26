package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.FileItem
import com.example.ui.OretmUiState
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProtonGreenLock
import com.example.ui.theme.ProtonPurplePrimary
import java.io.File

/**
 * Proton Drive-inspired "Фото | Альбомы" screen featuring a rich 3D-layered encrypted photo
 * card illustration with glowing emerald padlock beam & rotating purple sync badge,
 * backed by real AES-256-GCM encryption!
 */
@Composable
fun PhotosBackupScreen(
    state: OretmUiState,
    onOpenDrawer: () -> Unit,
    onEnableBackup: () -> Unit,
    onImportPhoto: () -> Unit,
    onPhotoClick: (FileItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.strings
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Фото, 1 = Альбомы

    Column(modifier = modifier.fillMaxSize()) {
        // Proton Drive-style Top Header: [=] Фото | Альбомы   [folder+]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("photos_drawer_btn")) {
                Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(Modifier.width(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(
                    text = s.photosTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = if (selectedSubTab == 0) FontWeight.Bold else FontWeight.Normal,
                    color = if (selectedSubTab == 0) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { selectedSubTab = 0 }.padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(MaterialTheme.colorScheme.outline),
                )
                Text(
                    text = s.albumsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = if (selectedSubTab == 1) FontWeight.Bold else FontWeight.Normal,
                    color = if (selectedSubTab == 1) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { selectedSubTab = 1 }.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            IconButton(onClick = onImportPhoto, modifier = Modifier.testTag("photos_import_btn")) {
                Box(
                    modifier = Modifier
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                ) {
                    Icon(Icons.Outlined.CreateNewFolder, contentDescription = s.importPhoto, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 3D Encrypted Photo Card Illustration (matching Proton Drive screenshot!)
            item {
                Spacer(Modifier.height(10.dp))
                EncryptedPhotoHeroIllustration(isSyncing = state.isBackingUpPhotos)
                Spacer(Modifier.height(24.dp))
            }

            // Title & Encrypted Memories Row
            item {
                Text(
                    text = s.backupHeroTitle,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.backupFeatureTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = s.backupFeatureDesc,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp,
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Purple CTA Sync / Enable Backup Button
            item {
                Button(
                    onClick = onEnableBackup,
                    enabled = !state.isBackingUpPhotos,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProtonPurplePrimary,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("enable_photo_backup_btn"),
                ) {
                    if (state.isBackingUpPhotos) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = if (state.photoBackupEnabled) s.backupEnabledBtn else s.backupEnableBtn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                if (state.encryptedBackupCount > 0 || state.photoBackupEnabled) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ProtonGreenLock.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = ProtonGreenLock, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = String.format(s.backupCountLabel, state.encryptedBackupCount),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = ProtonGreenLock,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Real Photos Thumbnail Grid below
            if (state.photoItems.isNotEmpty()) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Text(
                            text = if (selectedSubTab == 0) s.photosTitle else s.albumsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    }
                }
                state.photoItems.chunked(3).forEach { rowItems ->
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowItems.forEach { photo ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onPhotoClick(photo) },
                                ) {
                                    AsyncImage(
                                        model = File(photo.path),
                                        contentDescription = photo.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EncryptedPhotoHeroIllustration(isSyncing: Boolean) {
    val infinite = rememberInfiniteTransition(label = "proton_hero")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSyncing) 900 else 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sync_spin",
    )
    val floatY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "card_float",
    )

    Box(
        modifier = Modifier
            .size(width = 248.dp, height = 200.dp)
            .offset(y = floatY.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Right encrypted cipher panel
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp)
                .size(width = 122.dp, height = 148.dp)
                .clip(RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF342B4F), Color(0xFF1F1A2E))
                    )
                )
                .border(
                    1.dp,
                    Color(0xFF6754A8).copy(alpha = 0.4f),
                    RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
                )
                .padding(start = 14.dp, top = 16.dp, end = 8.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val cipherLines = listOf(
                    "M+vKgwj+D5", "D52oAoj2qqK", "MrYQUN1bY", "0k8gEDa9FM",
                    "faY1oHQx4P", "4ramHyuq1o", "guC1ACwbK", "3Ow7LuYMuL",
                    "eZkNhScQVk", "MahkWlz6hE",
                )
                cipherLines.forEachIndexed { idx, line ->
                    Text(
                        text = line,
                        fontSize = 8.5.sp,
                        fontFamily = MonoFontFamily,
                        color = if (idx % 3 == 0) ProtonGreenLock.copy(alpha = 0.72f)
                        else Color(0xFF8A72FF).copy(alpha = 0.65f),
                        maxLines = 1,
                    )
                }
            }
        }

        // Left luminous 3D photo card
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp)
                .size(width = 114.dp, height = 148.dp)
                .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
                .clip(RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFD9CCFF), Color(0xFFB39DFF), Color(0xFF8B72FF))
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Image,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(66.dp),
            )
        }

        // Center glowing emerald vertical encryption beam
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(190.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF39F2B8), ProtonGreenLock, Color(0xFF0A9D75))
                    )
                ),
        )

        // Center raised emerald circular padlock badge
        Box(
            modifier = Modifier
                .size(58.dp)
                .shadow(16.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF42F0BC), ProtonGreenLock))
                )
                .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }

        // Top-right floating purple sync circle
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-2).dp, y = 4.dp)
                .size(52.dp)
                .shadow(12.dp, CircleShape),
            shape = CircleShape,
            color = ProtonPurplePrimary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp).rotate(spin),
                )
            }
        }
    }
}
