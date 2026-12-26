package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DeveloperMode
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalOretmColors

@Composable
fun AboutScreen(
    developerUnlocked: Boolean,
    onBack: () -> Unit,
    onUnlockDeveloper: () -> Unit,
    onOpenDeveloperMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val haptic = LocalHapticFeedback.current
    var tapCount by remember { mutableIntStateOf(0) }
    var showPolicyDialog by remember { mutableStateOf<String?>(null) }

    fun handleEasterTap() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (developerUnlocked) {
            onOpenDeveloperMenu()
            return
        }
        tapCount += 1
        if (tapCount >= 3) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onUnlockDeveloper()
            tapCount = 0
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ToolHeader(title = "О приложении", onBack = onBack) }

        // Hero Logo Card (3 taps unlocks Developer Options!)
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(28.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_logo_oretm),
                        contentDescription = "ORETM Files Conductor Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable { handleEasterTap() },
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "ORETM Files Conductor",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Версия 2.4 · ZIORDR Studio",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Сверхбыстрый, приватный и визуально совершенный файловый менеджер нового поколения. Объединяет мощь локального проводника, встроенный архиватор, медиа-студию, Wi-Fi FTP-сервер и шифрованный Сейф AES-256-GCM.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.clickable { handleEasterTap() },
                    )
                }
            }
        }

        // Studio Block ("О нас")
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(22.dp)),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "О нас",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "ZIORDR Studio — независимая студия разработки экосистемы ORETM. Мы создаём плавные 60 FPS инструменты с максимальным вниманием к приватности, эстетике и удобству на каждом смартфоне.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 22.sp,
                    )
                }
            }
        }

        // Legal Rows
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, extColors.subtleBorder, RoundedCornerShape(22.dp)),
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPolicyDialog = "privacy" }
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Policy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.size(14.dp))
                        Text(
                            text = "Политика конфиденциальности",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPolicyDialog = "terms" }
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.size(14.dp))
                        Text(
                            text = "Условия использования",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Visible shortcut once unlocked
        if (developerUnlocked) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenDeveloperMenu),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.DeveloperMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.size(14.dp))
                        Text(
                            text = "⚙️ Для разработчиков",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    showPolicyDialog?.let { kind ->
        AlertDialog(
            onDismissRequest = { showPolicyDialog = null },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = {
                Text(
                    if (kind == "privacy") "Политика конфиденциальности" else "Условия использования",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    if (kind == "privacy") {
                        "ORETM Files Conductor обрабатывает все ваши файлы исключительно локально на устройстве. Мы не отправляем личные документы, фото или PIN-коды на сторонние серверы. Сейф и резервные копии шифруются ключами AES-256-GCM с PBKDF2-SHA256."
                    } else {
                        "Используя ORETM Files Conductor (ZIORDR Studio), вы соглашаетесь управлять файлами на собственном устройстве. Все операции удаления, архивации и передачи по Wi-Fi FTP выполняются только по вашему явному действию."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showPolicyDialog = null }) { Text("Понятно") }
            },
        )
    }
}
