package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FileItem
import com.example.ui.OretmUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileRowItem
import com.example.ui.components.VaultShield3D
import com.example.ui.theme.DangerColor
import com.example.ui.theme.LocalOretmColors
import kotlinx.coroutines.launch

@Composable
fun VaultScreen(
    state: OretmUiState,
    onSetupPin: (String) -> Unit,
    onVerifyPin: suspend (String) -> Boolean,
    onLockVault: () -> Unit,
    onChangePin: () -> Unit,
    onFileClick: (FileItem) -> Unit,
    onFileLongClick: (FileItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.strings

    if (!state.isVaultUnlocked) {
        VaultPinGate(
            isSettingUp = !state.vaultHasPin,
            title = s.vaultTitle,
            subtitle = when {
                !state.vaultHasPin -> s.vaultSetPin
                else -> s.vaultEnterPin
            },
            confirmPrompt = s.vaultConfirmPin,
            wrongPinText = s.vaultWrongPin,
            mismatchText = s.vaultPinMismatch,
            onPinConfirmed = onSetupPin,
            onVerifyPin = onVerifyPin,
            modifier = modifier,
        )
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.vaultTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = String.format(s.itemsCount, state.vaultItems.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                IconButton(
                    onClick = onChangePin,
                    modifier = Modifier.testTag("vault_change_pin_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Password,
                        contentDescription = s.vaultChangePin,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onLockVault,
                    modifier = Modifier.testTag("vault_lock_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = s.vaultLock,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            if (state.vaultItems.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Shield,
                    title = s.vaultEmpty,
                    subtitle = s.vaultEmptyHint,
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(state.vaultItems, key = { it.path }) { item ->
                        FileRowItem(
                            item = item,
                            isSelected = false,
                            isMultiSelectActive = false,
                            itemsLabel = String.format(s.itemsCount, item.childCount),
                            onClick = { onFileClick(item) },
                            onLongClick = { onFileLongClick(item) },
                            onMoreClick = { onFileLongClick(item) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VaultPinGate(
    isSettingUp: Boolean,
    title: String,
    subtitle: String,
    confirmPrompt: String,
    wrongPinText: String,
    mismatchText: String,
    onPinConfirmed: (String) -> Unit,
    onVerifyPin: suspend (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val extColors = LocalOretmColors.current
    var entered by remember { mutableStateOf("") }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val promptText = when {
        isSettingUp && firstSetupPin != null -> confirmPrompt
        else -> subtitle
    }

    fun handleDigit(d: String) {
        if (entered.length >= 4) return
        errorMsg = null
        val next = entered + d
        entered = next
        if (next.length == 4) {
            if (isSettingUp) {
                if (firstSetupPin == null) {
                    firstSetupPin = next
                    entered = ""
                } else if (firstSetupPin == next) {
                    onPinConfirmed(next)
                    entered = ""
                    firstSetupPin = null
                } else {
                    errorMsg = mismatchText
                    firstSetupPin = null
                    entered = ""
                }
            } else {
                scope.launch {
                    val ok = onVerifyPin(next)
                    if (!ok) {
                        errorMsg = wrongPinText
                        entered = ""
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            VaultShield3D(size = 160.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = errorMsg ?: promptText,
                style = MaterialTheme.typography.bodyMedium,
                color = if (errorMsg != null) DangerColor else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                repeat(4) { idx ->
                    val filled = idx < entered.length
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            errorMsg != null -> DangerColor
                            filled -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.outline
                        },
                        label = "pin_dot",
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) dotColor else dotColor.copy(alpha = 0.25f))
                            .border(1.5.dp, dotColor, CircleShape),
                    )
                }
            }
        }

        // Tactile Numeric Keypad
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "DEL"),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    row.forEach { key ->
                        when (key) {
                            "" -> Box(Modifier.size(72.dp))
                            "DEL" -> {
                                Surface(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                            errorMsg = null
                                        }
                                        .testTag("pin_key_del"),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = CircleShape,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Backspace",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                            else -> {
                                Surface(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, extColors.subtleBorder, CircleShape)
                                        .clickable { handleDigit(key) }
                                        .testTag("pin_key_$key"),
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = CircleShape,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
