package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MainTab
import com.example.i18n.AppStrings
import com.example.ui.theme.LocalOretmColors

private val PrimaryPillTabs = listOf(MainTab.RECENT, MainTab.OVERVIEW, MainTab.PHOTOS, MainTab.FILES)

/**
 * Xiaomi HyperOS / Xiaomi Files Floating Pill Navigation Bar:
 * - Single physical sliding indicator pill rendered via GPU graphicsLayer translationX
 *   with exact overshoot spring curve (350ms cubic-bezier(0.34, 1.56, 0.64, 1))
 * - Also tracks live finger swipe progress from HorizontalPager!
 * - Tactile active scale (0.96f, 150ms) on every button and the circular Search button.
 */
@Composable
fun FloatingPillNavigation(
    activeTab: MainTab,
    pagerPositionProvider: (() -> Float?)? = null,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extColors = LocalOretmColors.current
    val density = LocalDensity.current

    val targetIndex = PrimaryPillTabs.indexOf(activeTab).coerceAtLeast(0).toFloat()
    val animatedIndex by animateFloatAsState(
        targetValue = targetIndex,
        animationSpec = tween(durationMillis = 350, easing = HyperOsSpringEasing),
        label = "sliding_pill_index",
    )

    val searchInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(62.dp)
                .shadow(16.dp, RoundedCornerShape(32.dp), ambientColor = Color.Black.copy(alpha = 0.45f))
                .border(1.dp, extColors.subtleBorder, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            color = extColors.floatingPillBg,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 5.dp),
            ) {
                val tabWidthDp = maxWidth / PrimaryPillTabs.size
                val tabWidthPx = with(density) { tabWidthDp.toPx() }

                // SINGLE physical sliding pill indicator with continuous Touch Drag Tracking + HyperOS overshoot!
                Box(
                    modifier = Modifier
                        .width(tabWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val livePos = pagerPositionProvider?.invoke()
                            val displayPos = livePos ?: animatedIndex
                            translationX = displayPos * tabWidthPx
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(26.dp)),
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PillNavTabButton(
                        selected = activeTab == MainTab.RECENT,
                        activeIcon = Icons.Rounded.Schedule,
                        inactiveIcon = Icons.Outlined.Schedule,
                        label = strings.tabRecent,
                        onClick = { onSelectTab(MainTab.RECENT) },
                        modifier = Modifier.weight(1f).testTag("nav_recent"),
                    )
                    PillNavTabButton(
                        selected = activeTab == MainTab.OVERVIEW,
                        activeIcon = Icons.Rounded.Folder,
                        inactiveIcon = Icons.Outlined.Folder,
                        label = strings.tabOverview,
                        onClick = { onSelectTab(MainTab.OVERVIEW) },
                        modifier = Modifier.weight(1f).testTag("nav_overview"),
                    )
                    PillNavTabButton(
                        selected = activeTab == MainTab.PHOTOS,
                        activeIcon = Icons.Rounded.PhotoLibrary,
                        inactiveIcon = Icons.Outlined.PhotoLibrary,
                        label = strings.tabPhotos,
                        onClick = { onSelectTab(MainTab.PHOTOS) },
                        modifier = Modifier.weight(1f).testTag("nav_photos"),
                    )
                    PillNavTabButton(
                        selected = activeTab == MainTab.FILES,
                        activeIcon = Icons.Rounded.FolderOpen,
                        inactiveIcon = Icons.Outlined.FolderOpen,
                        label = strings.tabFiles,
                        onClick = { onSelectTab(MainTab.FILES) },
                        modifier = Modifier.weight(1f).testTag("nav_files"),
                    )
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        // Separate circular floating Search button with tactile press-scale
        Surface(
            modifier = Modifier
                .size(60.dp)
                .hyperOsScaleForInteraction(searchInteraction, pressedScale = 0.92f)
                .shadow(16.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.45f))
                .clip(CircleShape)
                .border(1.dp, extColors.subtleBorder, CircleShape)
                .clickable(
                    interactionSource = searchInteraction,
                    indication = null,
                    onClick = onSearchClick,
                )
                .testTag("floating_search_btn"),
            shape = CircleShape,
            color = extColors.floatingPillBg,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = strings.searchPlaceholder,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(25.dp),
                )
            }
        }
    }
}

@Composable
private fun PillNavTabButton(
    selected: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220, easing = HyperOsDecelEasing),
        label = "pill_tab_fg",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .hyperOsScaleForInteraction(interactionSource, pressedScale = 0.93f)
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) activeIcon else inactiveIcon,
            contentDescription = label,
            tint = if (selected) MaterialTheme.colorScheme.primary else contentColor,
            modifier = Modifier.size(21.dp),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
