package com.frostbrowser.app.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.LocaleDownloadState
import com.frostbrowser.app.i18n.LocaleEntry
import com.frostbrowser.app.i18n.LocaleManager
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.AppThemeMode
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.settings.NavBarStyle
import com.frostbrowser.app.settings.SearchEngine
import com.frostbrowser.app.ui.components.FrostedIcons
import com.frostbrowser.app.ui.components.fetchLocaleManifest
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalCustomFontFamily
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val pagerState = rememberPagerState(pageCount = { 4 })
    val hazeState = remember { HazeState() }
    val fontFamily = LocalCustomFontFamily.current

    val openExternalOrInApp: (String) -> Unit = { url ->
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
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        DynamicMorphingBackground(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> OnboardingPage1(localeManager, hazeState)
                1 -> OnboardingPage2(settings, hazeState)
                2 -> OnboardingPage3(settings, hazeState)
                3 -> OnboardingPage4(
                    hazeState = hazeState,
                    onSetDefault = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    },
                    onOpenIssues = {
                        openExternalOrInApp("https://github.com/JHayDEr21/KIRI-Browser/issues/new")
                    },
                    onOpenPullRequests = {
                        openExternalOrInApp("https://github.com/JHayDEr21/KIRI-Browser/pulls")
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(4) { i ->
                    val selected = pagerState.currentPage == i
                    val width by animateFloatAsState(
                        targetValue = if (selected) 24f else 8f,
                        animationSpec = KiriSpring.Standard,
                        label = "dot_width"
                    )
                    Box(
                        Modifier
                            .height(8.dp)
                            .width(width.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pagerState.currentPage < 3) {
                    TextButton(onClick = onFinished) {
                        Text(kiriStr("onboarding_skip", R.string.onboarding_skip), fontFamily = fontFamily)
                    }
                } else {
                    Spacer(Modifier.width(60.dp))
                }

                val isLast = pagerState.currentPage == 3
                FilledTonalButton(
                    onClick = {
                        if (isLast) {
                            onFinished()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = if (isLast) {
                            kiriStr("onboarding_start", R.string.onboarding_start)
                        } else {
                            kiriStr("onboarding_next", R.string.onboarding_next)
                        },
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(6.dp))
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

@Composable
private fun DynamicMorphingBackground(modifier: Modifier = Modifier) {
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.70f)
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.58f)
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
    val transition = rememberInfiniteTransition(label = "md3eBlobs")

    val phase1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
        label = "blobPhase1"
    )
    val phase2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(19_000, easing = LinearEasing), RepeatMode.Restart),
        label = "blobPhase2"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawOrganicBlob(
            center = Offset(w * (0.24f + 0.08f * cos(phase1)), h * (0.22f + 0.06f * sin(phase1))),
            baseRadius = w * 0.44f,
            phase = phase1,
            lobes = 5,
            color = primaryContainer
        )
        drawOrganicBlob(
            center = Offset(w * (0.78f + 0.07f * sin(phase2)), h * (0.46f + 0.07f * cos(phase2))),
            baseRadius = w * 0.38f,
            phase = phase2 * 1.3f,
            lobes = 6,
            color = tertiaryContainer
        )
        drawOrganicBlob(
            center = Offset(w * (0.35f + 0.09f * cos(phase2)), h * (0.78f + 0.05f * sin(phase1))),
            baseRadius = w * 0.40f,
            phase = phase1 + 1.2f,
            lobes = 4,
            color = secondaryContainer
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOrganicBlob(
    center: Offset,
    baseRadius: Float,
    phase: Float,
    lobes: Int,
    color: Color
) {
    val steps = 36
    val points = Array(steps) { idx ->
        val angle = (idx.toFloat() / steps) * (2f * PI.toFloat())
        val wave = 1f + 0.14f * sin(angle * lobes + phase) + 0.07f * cos(angle * (lobes - 1) - phase)
        val r = baseRadius * wave
        Offset(center.x + r * cos(angle), center.y + r * sin(angle))
    }
    val path = Path().apply {
        val firstMid = Offset((points.last().x + points[0].x) / 2f, (points.last().y + points[0].y) / 2f)
        moveTo(firstMid.x, firstMid.y)
        for (i in points.indices) {
            val curr = points[i]
            val next = points[(i + 1) % points.size]
            val mid = Offset((curr.x + next.x) / 2f, (curr.y + next.y) / 2f)
            quadraticTo(curr.x, curr.y, mid.x, mid.y)
        }
        close()
    }
    drawPath(path, color = color)
}

@Composable
private fun OnboardingPage1(
    localeManager: LocaleManager,
    hazeState: HazeState
) {
    val scope = rememberCoroutineScope()
    var langEntries by remember { mutableStateOf<List<LocaleEntry>>(emptyList()) }
    var loadingManifest by remember { mutableStateOf(true) }
    val downloadStates = remember { mutableStateMapOf<String, LocaleDownloadState>() }
    val fontFamily = LocalCustomFontFamily.current

    LaunchedEffect(Unit) {
        langEntries = fetchLocaleManifest().ifEmpty {
            listOf(LocaleEntry("en", "English", "English", "en.xml", "Bluma Team", builtin = true))
        }
        loadingManifest = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(28.dp))

        var iconVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { iconVisible = true }
        val iconScale by animateFloatAsState(
            targetValue = if (iconVisible) 1f else 0.6f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "icon_scale"
        )
        Box(
            Modifier
                .size(92.dp)
                .scale(iconScale)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF0F172A)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = "Bluma",
                modifier = Modifier.size(114.dp)
            )
        }

        Text(
            text = kiriStr("onboarding_p1_title", R.string.onboarding_p1_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )
        Text(
            text = kiriStr("onboarding_p1_subtitle", R.string.onboarding_p1_subtitle),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )

        Text(
            text = kiriStr("about_creator", R.string.about_creator),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )

        FrostedOnboardingCard(hazeState) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(FrostedIcons.Globe, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        kiriStr("onboarding_p1_choose_language", R.string.onboarding_p1_choose_language),
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (loadingManifest) {
                    Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    }
                } else {
                    langEntries.take(6).forEach { entry ->
                        val dlState = downloadStates[entry.code] ?: LocaleDownloadState.IDLE
                        val isActive = localeManager.activeLocale == entry.code
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isActive && dlState != LocaleDownloadState.DOWNLOADING) {
                                    when {
                                        entry.builtin -> localeManager.applyBuiltIn()
                                        localeManager.isCached(entry.code) -> localeManager.applyCached(entry.code)
                                        else -> {
                                            downloadStates[entry.code] = LocaleDownloadState.DOWNLOADING
                                            localeManager.downloadAndApply(
                                                entry.code,
                                                "${LocaleManager.LOCALES_BASE_URL}${entry.file}",
                                                scope
                                            ) { downloadStates[entry.code] = it }
                                        }
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${entry.nativeName} · ${entry.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = fontFamily,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                            )
                            when {
                                isActive -> Icon(Icons.Default.Check, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                dlState == LocaleDownloadState.DOWNLOADING -> CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                                entry.builtin -> Text(kiriStr("lang_builtin", R.string.lang_builtin), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                else -> Text(kiriStr("lang_download", R.string.lang_download), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingPage2(settings: BrowserSettingsStore, hazeState: HazeState) {
    val fontFamily = LocalCustomFontFamily.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(34.dp))
        Text(
            kiriStr("onboarding_p2_title", R.string.onboarding_p2_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )
        Text(
            kiriStr("onboarding_p2_subtitle", R.string.onboarding_p2_subtitle),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )

        FrostedOnboardingCard(hazeState) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    kiriStr("onboarding_p2_bar_style", R.string.onboarding_p2_bar_style),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NavBarStyle.entries.forEach { style ->
                        FilterChip(
                            selected = settings.navBarStyle == style,
                            onClick = { settings.updateNavBarStyle(style) },
                            label = { Text(kiriStr(style.labelKey, style.labelRes), fontFamily = fontFamily, fontSize = 12.sp) }
                        )
                    }
                }

                Text(
                    kiriStr("onboarding_p2_position", R.string.onboarding_p2_position),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NavBarPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = settings.navBarPosition == pos,
                            onClick = { settings.updateNavBarPosition(pos) },
                            label = { Text(kiriStr(pos.labelKey, pos.labelRes), fontFamily = fontFamily, fontSize = 12.sp) }
                        )
                    }
                }

                Text(
                    kiriStr("onboarding_p2_theme", R.string.onboarding_p2_theme),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { settings.updateThemeMode(mode) },
                            label = { Text(kiriStr(mode.labelKey, mode.labelRes), fontFamily = fontFamily, fontSize = 12.sp) }
                        )
                    }
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        kiriStr("onboarding_p2_dynamic_colors", R.string.onboarding_p2_dynamic_colors),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = settings.dynamicColors, onCheckedChange = { settings.updateDynamicColors(it) })
                }
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun OnboardingPage3(settings: BrowserSettingsStore, hazeState: HazeState) {
    val fontFamily = LocalCustomFontFamily.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(34.dp))
        Text(
            kiriStr("onboarding_p3_title", R.string.onboarding_p3_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )
        Text(
            kiriStr("onboarding_p3_subtitle", R.string.onboarding_p3_subtitle),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )

        FrostedOnboardingCard(hazeState) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    kiriStr("onboarding_p3_engine", R.string.onboarding_p3_engine),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold
                )
                SearchEngine.entries.forEach { engine ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { settings.updateSearchEngine(engine) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(engine.label, style = MaterialTheme.typography.bodyMedium, fontFamily = fontFamily)
                        if (settings.searchEngine == engine) {
                            Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        FrostedOnboardingCard(hazeState) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(kiriStr("onboarding_p3_adblock", R.string.onboarding_p3_adblock), style = MaterialTheme.typography.bodyMedium, fontFamily = fontFamily)
                    Switch(checked = settings.adBlockerEnabled, onCheckedChange = { settings.updateAdBlockerEnabled(it) })
                }
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(0.3f))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(kiriStr("onboarding_p3_https", R.string.onboarding_p3_https), style = MaterialTheme.typography.bodyMedium, fontFamily = fontFamily)
                    Switch(checked = settings.httpsOnlyMode, onCheckedChange = { settings.updateHttpsOnlyMode(it) })
                }
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun OnboardingPage4(
    hazeState: HazeState,
    onSetDefault: () -> Unit,
    onOpenIssues: () -> Unit,
    onOpenPullRequests: () -> Unit
) {
    val fontFamily = LocalCustomFontFamily.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        var visible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { visible = true }

        AnimatedVisibility(visible, enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(tween(400))) {
            Box(
                Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = "Bluma",
                    modifier = Modifier.size(108.dp)
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        AnimatedVisibility(visible, enter = slideInVertically(KiriSpring.standard()) { it / 2 } + fadeIn(tween(450))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    kiriStr("onboarding_p4_title", R.string.onboarding_p4_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    textAlign = TextAlign.Center
                )
                Text(
                    kiriStr("onboarding_p4_subtitle", R.string.onboarding_p4_subtitle),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = fontFamily,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onSetDefault,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(kiriStr("onboarding_set_default", R.string.onboarding_set_default), fontFamily = fontFamily)
                }
                Spacer(Modifier.height(6.dp))
                FrostedOnboardingCard(hazeState) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            kiriStr("onboarding_contribute_title", R.string.onboarding_contribute_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            kiriStr("onboarding_contribute_sub", R.string.onboarding_contribute_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = fontFamily,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenIssues,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    kiriStr("onboarding_contribute_issues", R.string.onboarding_contribute_issues),
                                    fontFamily = fontFamily
                                )
                            }
                            FilledTonalButton(
                                onClick = onOpenPullRequests,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    kiriStr("onboarding_contribute_prs", R.string.onboarding_contribute_prs),
                                    fontFamily = fontFamily
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(84.dp))
            }
        }
    }
}

@Composable
private fun FrostedOnboardingCard(hazeState: HazeState, content: @Composable ColumnScope.() -> Unit) {
    val cardBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .hazeEffect(state = hazeState) {
                backgroundColor = cardBg
                blurRadius = 22.dp
                progressive = HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0.85f)
            }
            .border(0.5.dp, borderColor, RoundedCornerShape(22.dp)),
        color = Color.Transparent,
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}
