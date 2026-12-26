package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HyperOsDecelEasing
import com.example.ui.components.HyperOsSpringEasing
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingSlide(
    val imageRes: Int,
    val title: String,
    val description: String,
    val accent: Color,
    val darkCard: Boolean = false,
)

@Composable
fun OnboardingScreen(
    isRu: Boolean,
    isReplay: Boolean = false,
    onSkipOrFinish: () -> Unit,
    onGrantAccessAndFinish: () -> Unit,
) {
    val slides = listOf(
        OnboardingSlide(
            imageRes = R.drawable.onb_welcome,
            title = if (isRu) "Добро пожаловать в ORETM Files Conductor" else "Welcome to ORETM Files Conductor",
            description = if (isRu) {
                "Умный, сверхбыстрый и защищённый файловый менеджер нового поколения от ZIORDR Studio."
            } else {
                "Smart, ultra-fast, and secure next-generation file manager by ZIORDR Studio."
            },
            accent = Color(0xFF4F7CFF),
        ),
        OnboardingSlide(
            imageRes = R.drawable.onb_files,
            title = if (isRu) "Все файлы и архивы под полным контролем" else "All files and archives in full control",
            description = if (isRu) {
                "Мгновенный доступ к фото, видео, документам, установщикам .APK и работа с .ZIP-архивами как на ПК."
            } else {
                "Instant access to photos, videos, documents, .APK installers, and desktop-class .ZIP archiving."
            },
            accent = Color(0xFF7B5CFF),
        ),
        OnboardingSlide(
            imageRes = R.drawable.onb_cabinet,
            title = if (isRu) "Идеальный порядок в каждой папке" else "Perfect order in every folder",
            description = if (isRu) {
                "Умная сортировка, быстрый поиск, мультивыделение и удобные меню по долгому нажатию."
            } else {
                "Smart sorting, instant search, multi-select, and rich ZArchiver-style long-press menus."
            },
            accent = Color(0xFF8C6EFF),
        ),
        OnboardingSlide(
            imageRes = R.drawable.onb_vault,
            title = if (isRu) "Защищённый Сейф ORETM" else "Protected ORETM Vault",
            description = if (isRu) {
                "Скрывайте личные фото, видео и важные проекты под надёжным PIN-кодом и шифрованием."
            } else {
                "Hide private photos, videos, and important projects behind a strong PIN code and AES-256 encryption."
            },
            accent = Color(0xFF6D4AFF),
        ),
        OnboardingSlide(
            imageRes = R.drawable.onb_cleaner,
            title = if (isRu) "Глубокая очистка мусора в 1 тап" else "1-tap Deep Junk Cleaner",
            description = if (isRu) {
                "Находите и удаляйте кэш, старые .APK и временные файлы, освобождая гигабайты памяти."
            } else {
                "Find and remove cache, old .APK files, and temp junk to reclaim gigabytes of storage."
            },
            accent = Color(0xFF8A5CF6),
        ),
        OnboardingSlide(
            imageRes = R.drawable.onb_share,
            title = if (isRu) "Мгновенный обмен и мост с экосистемой" else "Instant sharing & ecosystem bridge",
            description = if (isRu) {
                "Отправляйте файлы в ORETM AI, открывайте их в ORETM Browser и делитесь с друзьями за секунду."
            } else {
                "Send files to ORETM AI, open them in ORETM Browser, and share with friends in a second."
            },
            accent = Color(0xFF5D6BFF),
        ),
        OnboardingSlide(
            imageRes = R.drawable.onb_world_map,
            title = if (isRu) "Глобальная облачная сеть и 11+ языков" else "Global cloud network & 11+ languages",
            description = if (isRu) {
                "Мгновенная синхронизация, безопасные узлы по всему миру и полная поддержка языков от Европы до Азии."
            } else {
                "Instant sync, secure nodes worldwide, and full language support from Europe to Asia."
            },
            accent = Color(0xFF2B7BFF),
            darkCard = true,
        ),
        OnboardingSlide(
            imageRes = R.drawable.onb_ready,
            title = if (isRu) "Всё готово к работе!" else "All set and ready to go!",
            description = if (isRu) {
                "Разрешите доступ к хранилищу устройства, чтобы увидеть все ваши папки и файлы."
            } else {
                "Allow storage access so you can browse and manage all your folders and files."
            },
            accent = Color(0xFF22C55E),
        ),
    )

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    val currentSlide = slides[pagerState.currentPage]
    val isLastSlide = pagerState.currentPage == slides.lastIndex
    val animatedAccent by animateColorAsState(
        targetValue = currentSlide.accent,
        animationSpec = tween(320, easing = HyperOsDecelEasing),
        label = "onboarding_accent",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        animatedAccent.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background,
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar with subtle brand label & "Пропустить"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(R.drawable.app_logo_oretm),
                        contentDescription = "ORETM Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Text(
                        text = "ORETM · ZIORDR",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = animatedAccent,
                        letterSpacing = 0.8.sp,
                    )
                }
                if (!isLastSlide) {
                    TextButton(
                        onClick = onSkipOrFinish,
                        modifier = Modifier.testTag("onboarding_skip_btn"),
                    ) {
                        Text(
                            text = if (isRu) "Пропустить" else "Skip",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                } else {
                    Spacer(Modifier.height(48.dp))
                }
            }

            // 7-slide HorizontalPager
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { page ->
                val slide = slides[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .absoluteValue
                    .coerceIn(0f, 1f)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .graphicsLayer {
                            alpha = 1f - (pageOffset * 0.45f)
                            val sc = 1f - (pageOffset * 0.07f)
                            scaleX = sc
                            scaleY = sc
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Clean luminous 3D illustration card matching white-backed PNG art seamlessly
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .shadow(
                                elevation = 22.dp,
                                shape = RoundedCornerShape(32.dp),
                                ambientColor = slide.accent.copy(alpha = 0.35f),
                                spotColor = slide.accent.copy(alpha = 0.25f),
                            )
                            .border(
                                width = 1.dp,
                                color = slide.accent.copy(alpha = if (slide.darkCard) 0.45f else 0.22f),
                                shape = RoundedCornerShape(32.dp),
                            ),
                        shape = RoundedCornerShape(32.dp),
                        color = if (slide.darkCard) Color(0xFF040B1A) else Color(0xFFFFFFFF),
                    ) {
                        Image(
                            painter = painterResource(slide.imageRes),
                            contentDescription = slide.title,
                            contentScale = if (slide.darkCard) ContentScale.Crop else ContentScale.Fit,
                            modifier = if (slide.darkCard) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier.fillMaxSize().padding(14.dp)
                            },
                        )
                    }

                    Spacer(Modifier.height(34.dp))

                    Text(
                        text = slide.title,
                        fontFamily = DisplayFontFamily,
                        fontSize = 25.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 23.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                }
            }

            // Bottom indicator dots + primary CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Animated expanding dot indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(slides.size) { index ->
                        val active = index == pagerState.currentPage
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 26.dp else 8.dp,
                            animationSpec = tween(320, easing = HyperOsSpringEasing),
                            label = "onb_dot_w",
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(
                                    if (active) animatedAccent
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
                                ),
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = {
                        if (isLastSlide) {
                            if (isReplay) onSkipOrFinish() else onGrantAccessAndFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage + 1,
                                    animationSpec = tween(360, easing = HyperOsDecelEasing),
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = animatedAccent,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag(if (isLastSlide) "onboarding_finish_btn" else "onboarding_next_btn"),
                ) {
                    if (isLastSlide && !isReplay) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(
                        text = when {
                            isLastSlide && isReplay -> if (isRu) "Закрыть обучение" else "Close tutorial"
                            isLastSlide -> if (isRu) "Разрешить доступ и начать" else "Allow access & start"
                            else -> if (isRu) "Далее" else "Next"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    if (!isLastSlide) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }

                if (isLastSlide && !isReplay) {
                    TextButton(
                        onClick = onSkipOrFinish,
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Text(
                            text = if (isRu) "Продолжить без полного доступа" else "Continue in sandbox mode",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
