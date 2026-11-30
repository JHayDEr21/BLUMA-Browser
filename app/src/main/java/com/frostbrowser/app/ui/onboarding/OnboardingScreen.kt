package com.frostbrowser.app.ui.onboarding

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.LocaleDownloadState
import com.frostbrowser.app.i18n.LocaleEntry
import com.frostbrowser.app.i18n.LocaleManager
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.settings.NavBarStyle
import com.frostbrowser.app.settings.SearchEngine
import com.frostbrowser.app.ui.theme.LocalCustomFontFamily
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

/**
 * First-run interactive onboarding for Kiri.
 * 4-page HorizontalPager with Frosted Glass cards and spring() physics.
 * Shown on first launch (onboardingCompleted = false in prefs), or from About > View Onboarding.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    settings: BrowserSettingsStore,
    localeManager: LocaleManager,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })
    val hazeState = remember { HazeState() }
    val fontFamily = LocalCustomFontFamily.current

    // Mist animated background gradient
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
        )
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(bgBrush)
            .hazeSource(hazeState)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> OnboardingPage1(settings, localeManager, hazeState)
                1 -> OnboardingPage2(settings, hazeState)
                2 -> OnboardingPage3(settings, hazeState)
                3 -> OnboardingPage4(hazeState, onSetDefault = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                })
            }
        }

        // Bottom controls: dots + Skip/Next/Start
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pager dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(4) { i ->
                    val selected = pagerState.currentPage == i
                    val width by animateFloatAsState(
                        targetValue = if (selected) 24f else 8f,
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f),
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
                // Skip (pages 0–2) or empty space (page 3)
                if (pagerState.currentPage < 3) {
                    TextButton(onClick = onFinished) {
                        Text(kiriStr("onboarding_skip", R.string.onboarding_skip), fontFamily = fontFamily)
                    }
                } else {
                    Spacer(Modifier.width(60.dp))
                }

                // Next / Start Browsing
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
                        text = if (isLast) kiriStr("onboarding_start", R.string.onboarding_start)
                        else kiriStr("onboarding_next", R.string.onboarding_next),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if (isLast) Icons.Default.Check else Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ─── Page 1 — Presentation ───────────────────────────────────────────────────

@Composable
private fun OnboardingPage1(
    settings: BrowserSettingsStore,
    localeManager: LocaleManager,
    hazeState: HazeState
) {
    val scope = rememberCoroutineScope()
    var langEntries by remember { mutableStateOf<List<LocaleEntry>>(emptyList()) }
    val downloadStates = remember { mutableStateMapOf<String, LocaleDownloadState>() }
    val fontFamily = LocalCustomFontFamily.current

    LaunchedEffect(Unit) {
        langEntries = fetchManifestEntries()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(32.dp))

        // Kiri icon — animated scale entrance
        var iconVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { iconVisible = true }
        val iconScale by animateFloatAsState(
            targetValue = if (iconVisible) 1f else 0.5f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "icon_scale"
        )
        Box(
            Modifier
                .size(96.dp)
                .scale(iconScale)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0F172A)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = "Kiri",
                modifier = Modifier.size(118.dp)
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

        // 3 feature pills
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "~2.5 MB" to "Ultra-light",
                "🌫️ Glass" to "Real-time blur",
                "🛡️ O(1)" to "AdBlock"
            ).forEach { (icon, label) ->
                FrostedPill(hazeState = hazeState, icon = icon, label = label)
            }
        }

        // Creator credit
        Text(
            text = "Jhayder · @JHayDEr21",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )

        // Language quick-picker
        if (langEntries.isNotEmpty()) {
            FrostedCard(hazeState) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🌐", fontSize = 15.sp)
                        Text(kiriStr("onboarding_p1_choose_language", R.string.onboarding_p1_choose_language), style = MaterialTheme.typography.labelLarge, fontFamily = fontFamily)
                    }
                    langEntries.take(5).forEach { entry ->
                        val dlState = downloadStates[entry.code] ?: LocaleDownloadState.IDLE
                        val isActive = localeManager.activeLocale == entry.code
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !isActive && dlState != LocaleDownloadState.DOWNLOADING) {
                                    if (entry.builtin) {
                                        localeManager.applyBuiltIn()
                                    } else {
                                        downloadStates[entry.code] = LocaleDownloadState.DOWNLOADING
                                        localeManager.downloadAndApply(entry.code,
                                            "${LocaleManager.LOCALES_BASE_URL}${entry.file}", scope
                                        ) { downloadStates[entry.code] = it }
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${entry.nativeName}  (${entry.name})", style = MaterialTheme.typography.bodyMedium, fontFamily = fontFamily)
                            when {
                                isActive -> Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                dlState == LocaleDownloadState.DOWNLOADING -> CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                                entry.builtin -> Text("Built-in", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                else -> Text("↓", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(100.dp)) // bottom nav clearance
    }
}

// ─── Page 2 — Style & Navigation ─────────────────────────────────────────────

@Composable
private fun OnboardingPage2(settings: BrowserSettingsStore, hazeState: HazeState) {
    val fontFamily = LocalCustomFontFamily.current
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Text("Style & Navigation", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold, fontFamily = fontFamily, textAlign = TextAlign.Center)
        Text("Make it yours.", style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = fontFamily, textAlign = TextAlign.Center)

        FrostedCard(hazeState) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Bar Style
                Text("Bar style", style = MaterialTheme.typography.labelLarge, fontFamily = fontFamily, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(NavBarStyle.PILL to "Floating Pill", NavBarStyle.CLASSIC to "Classic").forEach { (style, label) ->
                        val selected = settings.navBarStyle == style
                        FilterChip(
                            selected = selected,
                            onClick = { settings.updateNavBarStyle(style) },
                            label = { Text(label, fontFamily = fontFamily, fontSize = 12.sp) }
                        )
                    }
                }
                // Position
                Text("Position", style = MaterialTheme.typography.labelLarge, fontFamily = fontFamily, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(NavBarPosition.BOTTOM to "Bottom", NavBarPosition.TOP to "Top").forEach { (pos, label) ->
                        val selected = settings.navBarPosition == pos
                        FilterChip(
                            selected = selected,
                            onClick = { settings.updateNavBarPosition(pos) },
                            label = { Text(label, fontFamily = fontFamily, fontSize = 12.sp) }
                        )
                    }
                }
                // Dynamic colors
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Dynamic colors (Material You)", style = MaterialTheme.typography.bodyMedium, fontFamily = fontFamily)
                    Switch(checked = settings.dynamicColors, onCheckedChange = { settings.updateDynamicColors(it) })
                }
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}

// ─── Page 3 — Search & Privacy ───────────────────────────────────────────────

@Composable
private fun OnboardingPage3(settings: BrowserSettingsStore, hazeState: HazeState) {
    val fontFamily = LocalCustomFontFamily.current
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Text("Search & Privacy", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold, fontFamily = fontFamily, textAlign = TextAlign.Center)
        Text("Your data, your rules.", style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = fontFamily, textAlign = TextAlign.Center)

        // Search engine
        FrostedCard(hazeState) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Default search engine", style = MaterialTheme.typography.labelLarge, fontFamily = fontFamily, fontWeight = FontWeight.SemiBold)
                listOf(SearchEngine.DUCKDUCKGO, SearchEngine.GOOGLE, SearchEngine.BRAVE,
                    SearchEngine.STARTPAGE, SearchEngine.ECOSIA).forEach { engine ->
                    Row(
                        Modifier.fillMaxWidth()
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

        // Privacy toggles
        FrostedCard(hazeState) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("AdBlock Shield", style = MaterialTheme.typography.bodyMedium, fontFamily = fontFamily)
                    Switch(checked = settings.adBlockerEnabled, onCheckedChange = { settings.updateAdBlockerEnabled(it) })
                }
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(0.3f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("HTTPS-Only mode", style = MaterialTheme.typography.bodyMedium, fontFamily = fontFamily)
                    Switch(checked = settings.httpsOnlyMode, onCheckedChange = { settings.updateHttpsOnlyMode(it) })
                }
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}

// ─── Page 4 — All set! ───────────────────────────────────────────────────────

@Composable
private fun OnboardingPage4(hazeState: HazeState, onSetDefault: () -> Unit) {
    val fontFamily = LocalCustomFontFamily.current
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        var visible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { visible = true }

        AnimatedVisibility(visible, enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(tween(400))) {
            Text("🌫️", fontSize = 72.sp, modifier = Modifier.padding(bottom = 16.dp))
        }
        AnimatedVisibility(visible, enter = slideInVertically(spring(dampingRatio = 0.82f, stiffness = 380f)) { it / 2 } + fadeIn(tween(500))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(kiriStr("onboarding_p4_title", R.string.onboarding_p4_title), style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, fontFamily = fontFamily, textAlign = TextAlign.Center)
                Text(kiriStr("onboarding_p4_subtitle", R.string.onboarding_p4_subtitle),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = fontFamily, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                OutlinedButton(
                    onClick = onSetDefault,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(kiriStr("onboarding_set_default", R.string.onboarding_set_default), fontFamily = fontFamily)
                }
            }
        }
    }
}

// ─── Shared helpers ───────────────────────────────────────────────────────────

@Composable
private fun FrostedCard(hazeState: HazeState, content: @Composable ColumnScope.() -> Unit) {
    val cardBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .hazeEffect(state = hazeState) {
                backgroundColor = cardBg
                blurRadius = 20.dp
                progressive = HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0.85f)
            }
            .border(0.5.dp, borderColor, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp)),
        color = Color.Transparent,
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}

@Composable
private fun FrostedPill(hazeState: HazeState, icon: String, label: String) {
    val fontFamily = LocalCustomFontFamily.current
    val pillBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    Surface(
        modifier = Modifier
            .hazeEffect(state = hazeState) {
                backgroundColor = pillBg
                blurRadius = 16.dp
            }
            .border(0.5.dp, borderColor, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50)),
        color = Color.Transparent
    ) {
        Column(
            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(icon, fontSize = 18.sp)
            Text(label, style = MaterialTheme.typography.labelSmall, fontFamily = fontFamily, textAlign = TextAlign.Center)
        }
    }
}

/** Fetches locales/manifest.json OTA (used on page 1 for the language picker). */
private suspend fun fetchManifestEntries(): List<LocaleEntry> =
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        runCatching {
            val conn = (URL(LocaleManager.MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000; readTimeout = 10_000; requestMethod = "GET"
            }
            try {
                if (conn.responseCode != 200) return@runCatching emptyList()
                val raw = conn.inputStream.bufferedReader().readText()
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(LocaleEntry(
                            code = obj.optString("code"), name = obj.optString("name"),
                            nativeName = obj.optString("nativeName"), file = obj.optString("file"),
                            author = obj.optString("author"), builtin = obj.optBoolean("builtin", false)
                        ))
                    }
                }
            } finally { conn.disconnect() }
        }.getOrElse { emptyList() }
    }
