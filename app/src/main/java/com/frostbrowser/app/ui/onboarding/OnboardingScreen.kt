package com.frostbrowser.app.ui.onboarding

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.LocaleDownloadState
import com.frostbrowser.app.i18n.LocaleEntry
import com.frostbrowser.app.i18n.LocaleManager
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.AppThemeMode
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.ColorSourceMode
import com.frostbrowser.app.ui.components.FrostedIcons
import com.frostbrowser.app.ui.components.fetchLocaleManifest
import com.frostbrowser.app.ui.theme.CalibratedColorCatalog
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.resolveDarkTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    settings: BrowserSettingsStore,
    localeManager: LocaleManager,
    onFinished: () -> Unit,
    onOpenUrl: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 3 })
    val blumaFonts = LocalBlumaFonts.current
    val isDarkTheme = resolveDarkTheme(settings.themeMode)
    val onboardingCanvas = when {
        settings.themeMode == AppThemeMode.AMOLED -> Color.Black
        isDarkTheme -> Color(0xFF12100E)
        else -> Color(0xFFF5F3EE)
    }
    val view = LocalView.current

    SideEffect {
        val window = (context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDarkTheme
    }

    val openRepoUrl: (String) -> Unit = { url ->
        if (onOpenUrl != null) {
            onOpenUrl(url)
        } else {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(onboardingCanvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> OnboardingStepWelcome(
                        localeManager = localeManager,
                        onOpenRepository = { openRepoUrl("https://github.com/JHayDEr21/BLUMA-Browser") }
                    )
                    1 -> OnboardingStepPrivacyAndTranslation()
                    else -> OnboardingStepVisualEnvironment(settings = settings)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { i ->
                        val selected = pagerState.currentPage == i
                        val dotWidth by animateFloatAsState(
                            targetValue = if (selected) 26f else 8f,
                            animationSpec = KiriSpring.Standard,
                            label = "onboardingDotWidth"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pagerState.currentPage < 2) {
                        TextButton(onClick = onFinished) {
                            Text(
                                text = kiriStr("onboarding_skip", R.string.onboarding_skip),
                                fontFamily = blumaFonts.control
                            )
                        }
                    } else {
                        TextButton(
                            onClick = { scope.launch { pagerState.animateScrollToPage(1) } }
                        ) {
                            Text(
                                text = kiriStr("nav_back", R.string.nav_back),
                                fontFamily = blumaFonts.control
                            )
                        }
                    }

                    val isLast = pagerState.currentPage == 2
                    Button(
                        onClick = {
                            if (isLast) {
                                onFinished()
                            } else {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (isLast) {
                                kiriStr("onboarding_start", R.string.onboarding_start)
                            } else {
                                kiriStr("onboarding_next", R.string.onboarding_next)
                            },
                            fontFamily = blumaFonts.control,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLast) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepWelcome(
    localeManager: LocaleManager,
    onOpenRepository: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val blumaFonts = LocalBlumaFonts.current

    val fallbackEntries = remember {
        listOf(
            LocaleEntry("es", "Spanish", "Español", "es.xml", "JHayDEr21", builtin = false),
            LocaleEntry("en", "English", "English", "en.xml", "Bluma Team", builtin = true),
            LocaleEntry("pt", "Portuguese", "Português", "pt.xml", "Community", builtin = false),
            LocaleEntry("ru", "Russian", "Русский", "ru.xml", "Community", builtin = false),
            LocaleEntry("ja", "Japanese", "日本語", "ja.xml", "Community", builtin = false)
        )
    }
    var entries by remember { mutableStateOf(fallbackEntries) }
    val downloadStates = remember { mutableStateMapOf<String, LocaleDownloadState>() }
    val downloadErrMsg = kiriStr("lang_error_download", R.string.lang_error_download)

    LaunchedEffect(Unit) {
        val remote = fetchLocaleManifest()
        if (remote.isNotEmpty()) {
            entries = remote
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Bluma",
            fontFamily = blumaFonts.editorial,
            fontSize = 40.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = kiriStr("onboarding_p1_title", R.string.onboarding_p1_title),
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = blumaFonts.editorial,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = kiriStr("onboarding_p1_subtitle", R.string.onboarding_p1_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = blumaFonts.ui,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OnboardingCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = FrostedIcons.Globe,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = kiriStr("onboarding_p1_choose_language", R.string.onboarding_p1_choose_language),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = blumaFonts.control,
                    fontWeight = FontWeight.SemiBold
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                entries.forEach { entry ->
                    val isActive = localeManager.activeLocale == entry.code
                    val dlState = downloadStates[entry.code] ?: LocaleDownloadState.IDLE
                    FilterChip(
                        selected = isActive,
                        enabled = dlState != LocaleDownloadState.DOWNLOADING,
                        onClick = {
                            when {
                                entry.builtin -> localeManager.applyBuiltIn()
                                localeManager.isCached(entry.code) && localeManager.isCacheFresh(entry.code) -> {
                                    localeManager.applyCached(entry.code)
                                }
                                else -> {
                                    downloadStates[entry.code] = LocaleDownloadState.DOWNLOADING
                                    localeManager.downloadAndApply(
                                        code = entry.code,
                                        rawUrl = "${LocaleManager.LOCALES_BASE_URL}${entry.file}",
                                        scope = scope
                                    ) { state ->
                                        downloadStates[entry.code] = state
                                        if (state == LocaleDownloadState.ERROR) {
                                            Toast.makeText(context, downloadErrMsg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        },
                        leadingIcon = {
                            when {
                                dlState == LocaleDownloadState.DOWNLOADING -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                                isActive -> {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        },
                        label = {
                            Text(
                                text = entry.nativeName,
                                fontFamily = blumaFonts.control,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        }

        OnboardingCard(onClick = onOpenRepository) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = kiriStr("onboarding_dev_title", R.string.onboarding_dev_title),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = blumaFonts.control,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = kiriStr("about_creator", R.string.about_creator),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = blumaFonts.control,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = kiriStr("onboarding_dev_desc", R.string.onboarding_dev_desc),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = blumaFonts.ui,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = FrostedIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun OnboardingStepPrivacyAndTranslation() {
    val blumaFonts = LocalBlumaFonts.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = kiriStr("onboarding_s2_title", R.string.onboarding_s2_title),
            style = MaterialTheme.typography.displaySmall,
            fontFamily = blumaFonts.editorial,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = kiriStr("onboarding_s2_subtitle", R.string.onboarding_s2_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = blumaFonts.ui,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OnboardingFeatureCard(
            icon = FrostedIcons.Shield,
            title = kiriStr("onboarding_s2_ubo_title", R.string.onboarding_s2_ubo_title),
            description = kiriStr("onboarding_s2_ubo_desc", R.string.onboarding_s2_ubo_desc)
        )

        OnboardingFeatureCard(
            icon = FrostedIcons.Translate,
            title = kiriStr("onboarding_s2_translate_title", R.string.onboarding_s2_translate_title),
            description = kiriStr("onboarding_s2_translate_desc", R.string.onboarding_s2_translate_desc)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepVisualEnvironment(settings: BrowserSettingsStore) {
    val blumaFonts = LocalBlumaFonts.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = kiriStr("onboarding_s3_title", R.string.onboarding_s3_title),
            style = MaterialTheme.typography.displaySmall,
            fontFamily = blumaFonts.editorial,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = kiriStr("onboarding_s3_subtitle", R.string.onboarding_s3_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = blumaFonts.ui,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OnboardingCard {
            Text(
                text = kiriStr("appearance_theme", R.string.appearance_theme),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = blumaFonts.control,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { settings.updateThemeMode(mode) },
                        label = {
                            Text(
                                text = kiriStr(mode.labelKey, mode.labelRes),
                                fontFamily = blumaFonts.control
                            )
                        }
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Text(
                text = kiriStr("color_source_title", R.string.color_source_title),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = blumaFonts.control,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ColorSourceMode.entries.forEach { src ->
                    FilterChip(
                        selected = settings.colorSourceMode == src,
                        onClick = { settings.updateColorSourceMode(src) },
                        label = {
                            Text(
                                text = kiriStr(src.labelKey, src.labelRes),
                                fontFamily = blumaFonts.control
                            )
                        }
                    )
                }
            }

            if (settings.colorSourceMode == ColorSourceMode.CUSTOM) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalibratedColorCatalog.swatches.take(16).forEach { swatch ->
                        val isSelected = (settings.customColorArgb and 0xFFFFFFL) == (swatch.argb and 0xFFFFFFL)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(swatch.color)
                                .border(
                                    width = if (isSelected) 2.4.dp else 0.8.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                                .clickable { settings.updateCustomColorArgb(swatch.argb) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingFeatureCard(
    icon: ImageVector,
    title: String,
    description: String
) {
    val blumaFonts = LocalBlumaFonts.current
    OnboardingCard {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = blumaFonts.control,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = blumaFonts.ui,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OnboardingCard(
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}
