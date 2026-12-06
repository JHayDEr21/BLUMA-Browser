package com.frostbrowser.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.BuildConfig
import com.frostbrowser.app.R
import com.frostbrowser.app.adblock.UBOLiteEngine
import com.frostbrowser.app.browser.FaviconLoader
import com.frostbrowser.app.diagnostics.KiriLogger
import com.frostbrowser.app.i18n.LocalLocaleManager
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.AdBlockLevel
import com.frostbrowser.app.settings.AppIconStyle
import com.frostbrowser.app.settings.AppThemeMode
import com.frostbrowser.app.settings.BlumaAccentStyle
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.ColorSourceMode
import com.frostbrowser.app.settings.HomeBackgroundStyle
import com.frostbrowser.app.settings.SearchEngine
import com.frostbrowser.app.settings.ShortcutsDisplayMode
import com.frostbrowser.app.settings.ShortcutsPosition
import com.frostbrowser.app.settings.StartPageMode
import com.frostbrowser.app.settings.TabCloseFocusMode
import com.frostbrowser.app.settings.UpdateChannel
import com.frostbrowser.app.settings.UserAgentProfile
import com.frostbrowser.app.ui.theme.CustomHsvColorPicker
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.LocalIsAmoledMode
import com.frostbrowser.app.update.AppUpdater
import com.frostbrowser.app.update.UpdateCheckStatus
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class SettingsRoute(val titleKey: String, val titleRes: Int, val crumbKey: String, val crumbRes: Int) {
    HUB("settings_title", R.string.settings_title, "settings_title", R.string.settings_title),
    APPEARANCE("settings_appearance", R.string.settings_appearance, "settings_appearance_crumb", R.string.settings_appearance_crumb),
    HOME("settings_home", R.string.settings_home, "settings_home_crumb", R.string.settings_home_crumb),
    SEARCH("settings_search", R.string.settings_search, "settings_search_crumb", R.string.settings_search_crumb),
    TABS_GENERAL("settings_tabs_general", R.string.settings_tabs_general, "settings_tabs_general_crumb", R.string.settings_tabs_general_crumb),
    PRIVACY("settings_privacy", R.string.settings_privacy, "settings_privacy_crumb", R.string.settings_privacy_crumb),
    WEB("settings_web", R.string.settings_web, "settings_web_crumb", R.string.settings_web_crumb),
    ADVANCED("settings_advanced", R.string.settings_advanced, "settings_advanced_crumb", R.string.settings_advanced_crumb),
    LOGS("logs_title", R.string.logs_title, "logs_crumb", R.string.logs_crumb),
    CONTRIBUTE("settings_contribute", R.string.settings_contribute, "settings_contribute_crumb", R.string.settings_contribute_crumb),
    ABOUT("settings_about", R.string.settings_about, "settings_about_crumb", R.string.settings_about_crumb)
}

private data class SettingsSearchEntry(
    val title: String,
    val keywords: String,
    val route: SettingsRoute
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: BrowserSettingsStore,
    openLogsInitially: Boolean = false,
    onSettingsApplied: () -> Unit,
    onClearBrowsingData: () -> Unit,
    onOpenPlaygroundEdit: () -> Unit,
    onOpenUrlInBrowser: (String) -> Unit,
    onOpenOnboarding: () -> Unit = {},
    onOpenReleaseNotes: () -> Unit = {},
    onBack: () -> Unit
) {
    var currentRoute by remember(openLogsInitially) {
        mutableStateOf(if (openLogsInitially) SettingsRoute.LOGS else SettingsRoute.HUB)
    }
    var searchQuery by remember { mutableStateOf("") }
    val settingsHazeState = rememberHazeState()

    BackHandler(enabled = currentRoute != SettingsRoute.HUB) {
        currentRoute = if (currentRoute == SettingsRoute.LOGS && !openLogsInitially) {
            SettingsRoute.ADVANCED
        } else {
            SettingsRoute.HUB
        }
    }

    val density = LocalDensity.current
    val statusBarHeightDp = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
    val topBarContentOffset = (statusBarHeightDp + 72.dp).coerceAtLeast(0.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        AnimatedContent(
            targetState = currentRoute,
            transitionSpec = {
                val forward = targetState != SettingsRoute.HUB
                (fadeIn(KiriSpring.Standard) +
                    slideInHorizontally(
                        initialOffsetX = { if (forward) it / 4 else -it / 4 },
                        animationSpec = KiriSpring.standard()
                    )) togetherWith
                    (fadeOut(KiriSpring.Tight) +
                        slideOutHorizontally(targetOffsetX = { if (forward) -it / 5 else it / 5 }))
            },
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = settingsHazeState),
            label = "settingsNavigation"
        ) { route ->
            when (route) {
                SettingsRoute.HUB -> SettingsHubContent(
                    topContentOffset = topBarContentOffset,
                    developerMode = settings.developerMode,
                    previewFeaturesEnabled = settings.previewFeaturesEnabled,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onNavigate = { target ->
                        searchQuery = ""
                        currentRoute = target
                    }
                )
                SettingsRoute.APPEARANCE -> AppearanceSettingsPage(topBarContentOffset, settings, onSettingsApplied)
                SettingsRoute.HOME -> HomePlaygroundSettingsPage(
                    topContentOffset = topBarContentOffset,
                    settings = settings,
                    onOpenPlaygroundEdit = onOpenPlaygroundEdit,
                    onSettingsApplied = onSettingsApplied
                )
                SettingsRoute.SEARCH -> SearchSettingsPage(topBarContentOffset, settings)
                SettingsRoute.TABS_GENERAL -> TabsGeneralSettingsPage(topBarContentOffset, settings, onSettingsApplied)
                SettingsRoute.PRIVACY -> PrivacySettingsPage(topBarContentOffset, settings, onSettingsApplied, onClearBrowsingData)
                SettingsRoute.WEB -> WebAccessibilitySettingsPage(topBarContentOffset, settings, onSettingsApplied)
                SettingsRoute.ADVANCED -> AdvancedSettingsPage(
                    topContentOffset = topBarContentOffset,
                    settings = settings,
                    onOpenLogs = { currentRoute = SettingsRoute.LOGS }
                )
                SettingsRoute.LOGS -> LogsSettingsPage(
                    topContentOffset = topBarContentOffset,
                    onOpenUrlInBrowser = onOpenUrlInBrowser
                )
                SettingsRoute.CONTRIBUTE -> ContributeSettingsPage(
                    topContentOffset = topBarContentOffset,
                    onOpenUrlInBrowser = onOpenUrlInBrowser
                )
                SettingsRoute.ABOUT -> AboutBlumaPage(
                    topContentOffset = topBarContentOffset,
                    settings = settings,
                    onOpenUrlInBrowser = onOpenUrlInBrowser,
                    onOpenOnboarding = onOpenOnboarding,
                    onOpenReleaseNotes = onOpenReleaseNotes
                )
            }
        }

        val blumaFonts = LocalBlumaFonts.current
        val surfaceColor = MaterialTheme.colorScheme.surface
        val fixedHeaderStyle = remember(surfaceColor, settings.blurRadiusDp) {
            HazeStyle(
                backgroundColor = surfaceColor.copy(alpha = 0.80f),
                tint = HazeTint(surfaceColor.copy(alpha = 0.80f)),
                blurRadius = settings.blurRadiusDp.coerceAtLeast(18f).dp
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .clipToBounds()
                .hazeEffect(state = settingsHazeState, style = fixedHeaderStyle)
        ) {
            TopAppBar(
                title = {
                    if (currentRoute == SettingsRoute.HUB) {
                        Column {
                            Text(
                                text = kiriStr("settings_title", R.string.settings_title),
                                fontFamily = blumaFonts.editorial,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${kiriStr("about_version", R.string.about_version)} · ${kiriStr("about_slogan", R.string.about_slogan)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = blumaFonts.ui,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Column {
                            val headerTitle = if (currentRoute == SettingsRoute.APPEARANCE && !settings.previewFeaturesEnabled) {
                                kiriStr("settings_appearance_clean", R.string.settings_appearance_clean)
                            } else {
                                kiriStr(currentRoute.titleKey, currentRoute.titleRes)
                            }
                            Text(
                                text = headerTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = blumaFonts.editorial,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = kiriStr(currentRoute.crumbKey, currentRoute.crumbRes),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = blumaFonts.ui,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentRoute == SettingsRoute.HUB) onBack() else currentRoute = SettingsRoute.HUB
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = kiriStr("nav_back", R.string.nav_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                ),
                modifier = Modifier.statusBarsPadding()
            )
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@Composable
private fun SettingsHubContent(
    topContentOffset: Dp,
    developerMode: Boolean,
    previewFeaturesEnabled: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNavigate: (SettingsRoute) -> Unit
) {
    val labelAppearance = if (previewFeaturesEnabled) {
        kiriStr("settings_appearance", R.string.settings_appearance)
    } else {
        kiriStr("settings_appearance_clean", R.string.settings_appearance_clean)
    }
    val labelTheme = kiriStr("appearance_theme", R.string.appearance_theme)
    val labelGlass = kiriStr("appearance_glass_section", R.string.appearance_glass_section)
    val labelFont = kiriStr("appearance_font_section", R.string.appearance_font_section)
    val labelLang = kiriStr("lang_title", R.string.lang_title)
    val labelHome = kiriStr("settings_home", R.string.settings_home)
    val labelSearch = kiriStr("settings_search", R.string.settings_search)
    val labelTabs = kiriStr("settings_tabs_general", R.string.settings_tabs_general)
    val labelUa = kiriStr("ua_title", R.string.ua_title)
    val labelPrivacy = kiriStr("settings_privacy", R.string.settings_privacy)
    val labelBackup = kiriStr("privacy_backup_section", R.string.privacy_backup_section)
    val labelWeb = kiriStr("settings_web", R.string.settings_web)
    val labelDevMode = kiriStr("dev_mode_title", R.string.dev_mode_title)
    val labelPreview = kiriStr("dev_preview_title", R.string.dev_preview_title)
    val labelLogs = kiriStr("logs_title", R.string.logs_title)
    val labelContribute = kiriStr("settings_contribute", R.string.settings_contribute)
    val labelAbout = kiriStr("settings_about", R.string.settings_about)
    val labelUpdates = kiriStr("update_section", R.string.update_section)

    val allSearchEntries = remember(
        developerMode, previewFeaturesEnabled,
        labelAppearance, labelTheme, labelGlass, labelFont, labelLang,
        labelHome, labelSearch, labelTabs, labelUa, labelPrivacy, labelBackup,
        labelWeb, labelDevMode, labelPreview, labelLogs, labelContribute, labelAbout, labelUpdates
    ) {
        buildList {
            add(SettingsSearchEntry(labelAppearance, "bluma terracota appearance color custom theme pill reload tabs", SettingsRoute.APPEARANCE))
            add(SettingsSearchEntry(labelTheme, "theme amoled black dark light material you custom", SettingsRoute.APPEARANCE))
            add(SettingsSearchEntry(labelGlass, "blur glass liquid haze opacity frosted gestures refresh", SettingsRoute.APPEARANCE))
            add(SettingsSearchEntry(labelHome, "home wallpaper playground shortcuts carousel grid greeting", SettingsRoute.HOME))
            if (previewFeaturesEnabled) {
                add(SettingsSearchEntry(labelFont, "font typography ttf otf", SettingsRoute.APPEARANCE))
            }
            add(SettingsSearchEntry(labelLang, "language xml ota english spanish russian japanese portuguese", SettingsRoute.APPEARANCE))
            add(SettingsSearchEntry(labelSearch, "search duckduckgo google brave startpage ecosia suggestions", SettingsRoute.SEARCH))
            add(SettingsSearchEntry(labelTabs, "tabs restore background close focus downloads", SettingsRoute.TABS_GENERAL))
            add(SettingsSearchEntry(labelUa, "user agent chrome firefox desktop custom", SettingsRoute.TABS_GENERAL))
            add(SettingsSearchEntry(labelPrivacy, "ublock ubo lite adblock https cookies dnt images", SettingsRoute.PRIVACY))
            add(SettingsSearchEntry(labelBackup, "backup export import json clear data", SettingsRoute.PRIVACY))
            add(SettingsSearchEntry(labelWeb, "dark mode text zoom javascript popups", SettingsRoute.WEB))
            add(SettingsSearchEntry(labelDevMode, "developer mode advanced debug diagnostics", SettingsRoute.ADVANCED))
            if (developerMode) {
                add(SettingsSearchEntry(labelPreview, "preview experimental features playground pill", SettingsRoute.ADVANCED))
                add(SettingsSearchEntry(labelLogs, "logs crash report stacktrace error diagnostics", SettingsRoute.LOGS))
            }
            add(SettingsSearchEntry(labelContribute, "contribute feature bug github issues pull requests translations", SettingsRoute.CONTRIBUTE))
            add(SettingsSearchEntry(labelAbout, "about bluma jhayder github credits version", SettingsRoute.ABOUT))
            add(SettingsSearchEntry(labelUpdates, "update nightly release apk github", SettingsRoute.ABOUT))
        }
    }

    val filteredEntries = remember(searchQuery, allSearchEntries) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else allSearchEntries.filter {
            it.title.lowercase().contains(q) || it.keywords.contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = (topContentOffset + 6.dp).coerceAtLeast(0.dp), bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text(kiriStr("settings_search_hint", R.string.settings_search_hint)) },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (searchQuery.isNotBlank()) {
            item {
                Text(
                    text = kiriStr("settings_search_results", R.string.settings_search_results),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            if (filteredEntries.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = kiriFmt("settings_search_empty", R.string.settings_search_empty, searchQuery),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredEntries) { entry ->
                    SettingsCategoryRow(
                        shape = RoundedCornerShape(20.dp),
                        icon = iconForRoute(entry.route),
                        title = entry.title,
                        subtitle = kiriStr(entry.route.crumbKey, entry.route.crumbRes),
                        onClick = { onNavigate(entry.route) }
                    )
                }
            }
        } else {
            item {
                SettingsSection(title = kiriStr("settings_recommended", R.string.settings_recommended)) {
                    SettingsCategoryRow(
                        shape = topSegmentShape(),
                        icon = FrostedIcons.Palette,
                        title = labelAppearance,
                        subtitle = kiriStr("settings_appearance_crumb", R.string.settings_appearance_crumb),
                        onClick = { onNavigate(SettingsRoute.APPEARANCE) }
                    )
                    SettingsCategoryRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Shield,
                        title = kiriStr("privacy_ubo_section", R.string.privacy_ubo_section),
                        subtitle = kiriStr("settings_privacy_crumb", R.string.settings_privacy_crumb),
                        onClick = { onNavigate(SettingsRoute.PRIVACY) }
                    )
                    SettingsCategoryRow(
                        shape = bottomSegmentShape(),
                        icon = FrostedIcons.Globe,
                        title = kiriStr("lang_title", R.string.lang_title),
                        subtitle = kiriStr("settings_appearance_crumb", R.string.settings_appearance_crumb),
                        onClick = { onNavigate(SettingsRoute.APPEARANCE) }
                    )
                }
            }

            item {
                SettingsSection(title = kiriStr("settings_all_categories", R.string.settings_all_categories)) {
                    SettingsCategoryRow(
                        shape = topSegmentShape(),
                        icon = FrostedIcons.Palette,
                        title = if (previewFeaturesEnabled) {
                            kiriStr("settings_appearance", R.string.settings_appearance)
                        } else {
                            kiriStr("settings_appearance_clean", R.string.settings_appearance_clean)
                        },
                        subtitle = if (previewFeaturesEnabled) {
                            kiriStr("settings_appearance_sub", R.string.settings_appearance_sub)
                        } else {
                            kiriStr("settings_appearance_sub_clean", R.string.settings_appearance_sub_clean)
                        },
                        onClick = { onNavigate(SettingsRoute.APPEARANCE) }
                    )
                    SettingsCategoryRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Home,
                        title = kiriStr("settings_home", R.string.settings_home),
                        subtitle = kiriStr("settings_home_sub", R.string.settings_home_sub),
                        onClick = { onNavigate(SettingsRoute.HOME) }
                    )
                    SettingsCategoryRow(
                        shape = middleSegmentShape(),
                        icon = Icons.Filled.Search,
                        title = kiriStr("settings_search", R.string.settings_search),
                        subtitle = kiriStr("settings_search_sub", R.string.settings_search_sub),
                        onClick = { onNavigate(SettingsRoute.SEARCH) }
                    )
                    SettingsCategoryRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Grid,
                        title = kiriStr("settings_tabs_general", R.string.settings_tabs_general),
                        subtitle = kiriStr("settings_tabs_general_sub", R.string.settings_tabs_general_sub),
                        onClick = { onNavigate(SettingsRoute.TABS_GENERAL) }
                    )
                    SettingsCategoryRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Shield,
                        title = kiriStr("settings_privacy", R.string.settings_privacy),
                        subtitle = kiriStr("settings_privacy_sub", R.string.settings_privacy_sub),
                        onClick = { onNavigate(SettingsRoute.PRIVACY) }
                    )
                    SettingsCategoryRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Accessibility,
                        title = kiriStr("settings_web", R.string.settings_web),
                        subtitle = kiriStr("settings_web_sub", R.string.settings_web_sub),
                        onClick = { onNavigate(SettingsRoute.WEB) }
                    )
                    SettingsCategoryRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Code,
                        title = kiriStr("settings_advanced", R.string.settings_advanced),
                        subtitle = kiriStr("settings_advanced_sub", R.string.settings_advanced_sub),
                        onClick = { onNavigate(SettingsRoute.ADVANCED) }
                    )
                    if (developerMode) {
                        SettingsCategoryRow(
                            shape = middleSegmentShape(),
                            icon = FrostedIcons.Info,
                            title = kiriStr("logs_title", R.string.logs_title),
                            subtitle = kiriStr("logs_sub", R.string.logs_sub),
                            onClick = { onNavigate(SettingsRoute.LOGS) }
                        )
                    }
                    SettingsCategoryRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Share,
                        title = kiriStr("settings_contribute", R.string.settings_contribute),
                        subtitle = kiriStr("settings_contribute_sub", R.string.settings_contribute_sub),
                        onClick = { onNavigate(SettingsRoute.CONTRIBUTE) }
                    )
                    SettingsCategoryRow(
                        shape = bottomSegmentShape(),
                        icon = FrostedIcons.Info,
                        title = kiriStr("settings_about", R.string.settings_about),
                        subtitle = kiriStr("settings_about_sub", R.string.settings_about_sub),
                        onClick = { onNavigate(SettingsRoute.ABOUT) }
                    )
                }
            }
        }
    }
}

private fun iconForRoute(route: SettingsRoute): ImageVector = when (route) {
    SettingsRoute.HUB, SettingsRoute.APPEARANCE -> FrostedIcons.Palette
    SettingsRoute.HOME -> FrostedIcons.Home
    SettingsRoute.SEARCH -> Icons.Filled.Search
    SettingsRoute.TABS_GENERAL -> FrostedIcons.Grid
    SettingsRoute.PRIVACY -> FrostedIcons.Shield
    SettingsRoute.WEB -> FrostedIcons.Accessibility
    SettingsRoute.ADVANCED -> FrostedIcons.Code
    SettingsRoute.LOGS -> FrostedIcons.Info
    SettingsRoute.CONTRIBUTE -> FrostedIcons.Share
    SettingsRoute.ABOUT -> FrostedIcons.Info
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit
) {
    val context = LocalContext.current
    val previewHaze = rememberHazeState()
    val fontImportedMsg = kiriStr("appearance_font_imported", R.string.appearance_font_imported)
    val fontImportErrMsg = kiriStr("appearance_font_import_error", R.string.appearance_font_import_error)
    val fontRestoredMsg = kiriStr("appearance_font_restored", R.string.appearance_font_restored)
    val iconUpdatedMsg = kiriStr("appearance_icon_updated", R.string.appearance_icon_updated)
    val iconErrorMsg = kiriStr("appearance_icon_error", R.string.appearance_icon_error)

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val ok = settings.importFontFromUri(uri)
            Toast.makeText(context, if (ok) fontImportedMsg else fontImportErrMsg, Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = (topContentOffset + 6.dp).coerceAtLeast(0.dp), bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(previewHaze)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        )
                )
                val previewColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = settings.glassOpacity)
                val previewStyle = remember(previewColor, settings.blurRadiusDp) {
                    HazeStyle(
                        backgroundColor = previewColor,
                        tint = HazeTint(previewColor),
                        blurRadius = settings.blurRadiusDp.dp
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(12.dp)
                        .height(50.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .hazeEffect(previewHaze, previewStyle)
                        .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(kiriStr("appearance_preview_pill", R.string.appearance_preview_pill), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${settings.blurRadiusDp.roundToInt()}dp · ${(settings.glassOpacity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("appearance_theme_section", R.string.appearance_theme_section)) {
                SegmentedChoiceCard(
                    shape = topSegmentShape(),
                    title = kiriStr("appearance_theme", R.string.appearance_theme),
                    subtitle = kiriStr(settings.themeMode.labelKey, settings.themeMode.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { settings.updateThemeMode(mode) },
                                label = { Text(kiriStr(mode.labelKey, mode.labelRes)) }
                            )
                        }
                    }
                }
                SegmentedChoiceCard(
                    shape = if (settings.colorSourceMode == ColorSourceMode.CLASSIC) middleSegmentShape() else bottomSegmentShape(),
                    title = kiriStr("color_source_title", R.string.color_source_title),
                    subtitle = kiriStr(settings.colorSourceMode.labelKey, settings.colorSourceMode.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorSourceMode.entries.forEach { src ->
                            FilterChip(
                                selected = settings.colorSourceMode == src,
                                onClick = { settings.updateColorSourceMode(src) },
                                label = { Text(kiriStr(src.labelKey, src.labelRes)) }
                            )
                        }
                    }
                    if (settings.colorSourceMode == ColorSourceMode.CUSTOM) {
                        Spacer(modifier = Modifier.height(12.dp))
                        CustomHsvColorPicker(
                            selectedColorArgb = settings.customColorArgb,
                            snapToCurated = settings.snapToCuratedTone,
                            snapTitle = kiriStr("color_curated_snap", R.string.color_curated_snap),
                            hueLabel = kiriStr("color_hue_label", R.string.color_hue_label),
                            onSnapToCuratedChange = { settings.updateSnapToCuratedTone(it) },
                            onColorSelected = { settings.updateCustomColorArgb(it) }
                        )
                    }
                }
                if (settings.colorSourceMode == ColorSourceMode.CLASSIC) {
                    SegmentedChoiceCard(
                        shape = bottomSegmentShape(),
                        title = kiriStr("bluma_accent_title", R.string.bluma_accent_title),
                        subtitle = kiriStr(settings.blumaAccentStyle.labelKey, settings.blumaAccentStyle.labelRes)
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BlumaAccentStyle.entries.forEach { accent ->
                                FilterChip(
                                    selected = settings.blumaAccentStyle == accent,
                                    onClick = { settings.updateBlumaAccentStyle(accent) },
                                    label = { Text(kiriStr(accent.labelKey, accent.labelRes)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("appearance_icon_section", R.string.appearance_icon_section)) {
                Text(
                    text = kiriStr("appearance_icon_title", R.string.appearance_icon_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppIconStyle.entries.forEach { style ->
                        val selected = settings.appIconStyle == style
                        val cardShape = RoundedCornerShape(18.dp)
                        Column(
                            modifier = Modifier
                                .width(150.dp)
                                .clip(cardShape)
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = cardShape
                                )
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        val updated = settings.updateAppIconStyle(style)
                                        Toast.makeText(
                                            context,
                                            if (updated) iconUpdatedMsg else iconErrorMsg,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppIconPreview(style = style)
                            Text(
                                text = kiriStr(style.labelKey, style.labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("appearance_glass_section", R.string.appearance_glass_section)) {
                SegmentedChoiceCard(
                    shape = topSegmentShape(),
                    title = kiriStr("appearance_blur_radius", R.string.appearance_blur_radius),
                    subtitle = "${settings.blurRadiusDp.roundToInt()} dp"
                ) {
                    Slider(
                        value = settings.blurRadiusDp,
                        onValueChange = { settings.updateBlurRadiusDp(it) },
                        valueRange = 0f..40f
                    )
                }
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("appearance_glass_opacity", R.string.appearance_glass_opacity),
                    subtitle = "${(settings.glassOpacity * 100).roundToInt()}%"
                ) {
                    Slider(
                        value = settings.glassOpacity,
                        onValueChange = { settings.updateGlassOpacity(it) },
                        valueRange = 0.10f..0.95f
                    )
                }
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("appearance_top_fade", R.string.appearance_top_fade),
                    subtitle = "${(settings.topFadeIntensity * 100).roundToInt()}%"
                ) {
                    Slider(
                        value = settings.topFadeIntensity,
                        onValueChange = { settings.updateTopFadeIntensity(it) },
                        valueRange = 0.10f..1.0f
                    )
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("pill_controls_section", R.string.pill_controls_section)) {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = kiriStr("pill_show_reload", R.string.pill_show_reload),
                    subtitle = kiriStr("pill_show_reload_sub", R.string.pill_show_reload_sub),
                    checked = settings.showPillReloadButton,
                    onCheckedChange = { settings.updateShowPillReloadButton(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("pill_show_tabs", R.string.pill_show_tabs),
                    subtitle = kiriStr("pill_show_tabs_sub", R.string.pill_show_tabs_sub),
                    checked = settings.showPillTabsButton,
                    onCheckedChange = { settings.updateShowPillTabsButton(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("navbar_chameleon", R.string.navbar_chameleon),
                    subtitle = kiriStr("navbar_chameleon_sub", R.string.navbar_chameleon_sub),
                    checked = settings.chameleonTopBarEnabled,
                    onCheckedChange = { settings.updateChameleonTopBarEnabled(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("navbar_pull_refresh", R.string.navbar_pull_refresh),
                    subtitle = kiriStr("navbar_pull_refresh_sub", R.string.navbar_pull_refresh_sub),
                    checked = settings.pullToRefreshEnabled,
                    onCheckedChange = {
                        settings.updatePullToRefreshEnabled(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("navbar_swipe_tabs", R.string.navbar_swipe_tabs),
                    subtitle = kiriStr("navbar_swipe_tabs_sub", R.string.navbar_swipe_tabs_sub),
                    checked = settings.swipeBarToSwitchTabs,
                    onCheckedChange = { settings.updateSwipeBarToSwitchTabs(it) }
                )
            }
        }

        item {
            SettingsSection(title = kiriStr("home_elements_section", R.string.home_elements_section)) {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = kiriStr("home_show_greeting", R.string.home_show_greeting),
                    subtitle = kiriStr("home_show_greeting_sub", R.string.home_show_greeting_sub),
                    checked = settings.homeShowGreeting,
                    onCheckedChange = { settings.updateHomeShowGreeting(it) }
                )
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("home_show_shortcuts", R.string.home_show_shortcuts),
                    subtitle = kiriStr("home_show_shortcuts_sub", R.string.home_show_shortcuts_sub),
                    checked = settings.homeShowShortcuts,
                    onCheckedChange = { settings.updateHomeShowShortcuts(it) }
                )
            }
        }

        if (settings.previewFeaturesEnabled) {
            item {
                SettingsSection(title = kiriStr("appearance_font_section", R.string.appearance_font_section)) {
                    SegmentedChoiceCard(
                        shape = RoundedCornerShape(24.dp),
                        title = kiriStr("appearance_font_active", R.string.appearance_font_active),
                        subtitle = settings.customFontName ?: kiriStr("appearance_font_system", R.string.appearance_font_system)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*")) }) {
                                Text(kiriStr("appearance_import_font", R.string.appearance_import_font))
                            }
                            if (settings.customFontPath != null) {
                                FilledTonalButton(onClick = {
                                    settings.resetCustomFont()
                                    Toast.makeText(context, fontRestoredMsg, Toast.LENGTH_SHORT).show()
                                }) {
                                    Text(kiriStr("appearance_reset_font", R.string.appearance_reset_font))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            val localeManager = LocalLocaleManager.current
            if (localeManager != null) {
                SettingsSection(title = kiriStr("lang_title", R.string.lang_title)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(vertical = 8.dp)
                    ) {
                        LanguageSettingsSection(localeManager = localeManager)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIconPreview(style: AppIconStyle) {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Image(
            painter = painterResource(style.previewBackgroundRes),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(style.previewForegroundRes),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun HomePlaygroundSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onOpenPlaygroundEdit: () -> Unit,
    onSettingsApplied: () -> Unit
) {
    val context = LocalContext.current
    var homeUrlDraft by remember(settings.customHomeUrl) { mutableStateOf(settings.customHomeUrl) }
    val wallAppliedMsg = kiriStr("home_wallpaper_applied", R.string.home_wallpaper_applied)
    val wallErrMsg = kiriStr("home_wallpaper_error", R.string.home_wallpaper_error)

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val ok = settings.importHomeWallpaper(uri)
            Toast.makeText(context, if (ok) wallAppliedMsg else wallErrMsg, Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = (topContentOffset + 6.dp).coerceAtLeast(0.dp), bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = kiriStr("home_set_section", R.string.home_set_section)) {
                SegmentedChoiceCard(
                    topSegmentShape(),
                    kiriStr("home_start_page", R.string.home_start_page),
                    kiriStr(settings.startPageMode.labelKey, settings.startPageMode.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StartPageMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.startPageMode == mode,
                                onClick = { settings.updateStartPageMode(mode) },
                                label = { Text(kiriStr(mode.labelKey, mode.labelRes)) }
                            )
                        }
                    }
                    if (settings.startPageMode == StartPageMode.CUSTOM_URL) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = homeUrlDraft,
                                onValueChange = { homeUrlDraft = it },
                                label = { Text(kiriStr("home_custom_url_label", R.string.home_custom_url_label)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(onClick = { settings.updateCustomHomeUrl(homeUrlDraft) }) {
                                Text(kiriStr("save", R.string.save))
                            }
                        }
                    }
                }

                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("home_bg_style", R.string.home_bg_style),
                    subtitle = kiriStr(settings.homeBackgroundStyle.labelKey, settings.homeBackgroundStyle.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HomeBackgroundStyle.entries.forEach { bg ->
                            FilterChip(
                                selected = settings.homeBackgroundStyle == bg,
                                onClick = {
                                    if (bg == HomeBackgroundStyle.CUSTOM_IMAGE && settings.homeWallpaperPath == null) {
                                        wallpaperPicker.launch(arrayOf("image/*"))
                                    } else {
                                        settings.updateHomeBackgroundStyle(bg)
                                    }
                                },
                                label = { Text(kiriStr(bg.labelKey, bg.labelRes)) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { wallpaperPicker.launch(arrayOf("image/*")) }) {
                            Text(kiriStr("home_pick_wallpaper", R.string.home_pick_wallpaper))
                        }
                        if (settings.homeWallpaperPath != null) {
                            OutlinedButton(onClick = { settings.clearHomeWallpaper() }) {
                                Text(kiriStr("home_remove_wallpaper", R.string.home_remove_wallpaper))
                            }
                        }
                    }
                    if (settings.homeBackgroundStyle == HomeBackgroundStyle.CUSTOM_IMAGE && settings.homeWallpaperPath != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("${kiriStr("home_wallpaper_dim", R.string.home_wallpaper_dim)}: ${(settings.homeWallpaperDim * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                        Slider(value = settings.homeWallpaperDim, onValueChange = { settings.updateHomeWallpaperDim(it) }, valueRange = 0f..0.85f)
                        Text("${kiriStr("home_wallpaper_blur", R.string.home_wallpaper_blur)}: ${settings.homeWallpaperBlurDp.roundToInt()} dp", style = MaterialTheme.typography.labelSmall)
                        Slider(value = settings.homeWallpaperBlurDp, onValueChange = { settings.updateHomeWallpaperBlurDp(it) }, valueRange = 0f..32f)
                    }
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("pill_controls_section", R.string.pill_controls_section)) {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = kiriStr("pill_show_reload", R.string.pill_show_reload),
                    subtitle = kiriStr("pill_show_reload_sub", R.string.pill_show_reload_sub),
                    checked = settings.showPillReloadButton,
                    onCheckedChange = { settings.updateShowPillReloadButton(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("pill_show_tabs", R.string.pill_show_tabs),
                    subtitle = kiriStr("pill_show_tabs_sub", R.string.pill_show_tabs_sub),
                    checked = settings.showPillTabsButton,
                    onCheckedChange = { settings.updateShowPillTabsButton(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("navbar_chameleon", R.string.navbar_chameleon),
                    subtitle = kiriStr("navbar_chameleon_sub", R.string.navbar_chameleon_sub),
                    checked = settings.chameleonTopBarEnabled,
                    onCheckedChange = { settings.updateChameleonTopBarEnabled(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("navbar_pull_refresh", R.string.navbar_pull_refresh),
                    subtitle = kiriStr("navbar_pull_refresh_sub", R.string.navbar_pull_refresh_sub),
                    checked = settings.pullToRefreshEnabled,
                    onCheckedChange = {
                        settings.updatePullToRefreshEnabled(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("navbar_swipe_tabs", R.string.navbar_swipe_tabs),
                    subtitle = kiriStr("navbar_swipe_tabs_sub", R.string.navbar_swipe_tabs_sub),
                    checked = settings.swipeBarToSwitchTabs,
                    onCheckedChange = { settings.updateSwipeBarToSwitchTabs(it) }
                )
            }
        }

        item {
            SettingsSection(title = kiriStr("home_elements_section", R.string.home_elements_section)) {
                if (settings.previewFeaturesEnabled) {
                    SettingsCategoryRow(
                        shape = topSegmentShape(),
                        icon = FrostedIcons.Edit,
                        title = kiriStr("home_open_playground", R.string.home_open_playground),
                        subtitle = kiriStr("home_open_playground_sub", R.string.home_open_playground_sub),
                        onClick = onOpenPlaygroundEdit
                    )
                }
                SegmentedSwitchCard(
                    shape = if (settings.previewFeaturesEnabled) middleSegmentShape() else topSegmentShape(),
                    title = kiriStr("home_show_greeting", R.string.home_show_greeting),
                    subtitle = kiriStr("home_show_greeting_sub", R.string.home_show_greeting_sub),
                    checked = settings.homeShowGreeting,
                    onCheckedChange = { settings.updateHomeShowGreeting(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("home_show_shortcuts", R.string.home_show_shortcuts),
                    subtitle = kiriStr("home_show_shortcuts_sub", R.string.home_show_shortcuts_sub),
                    checked = settings.homeShowShortcuts,
                    onCheckedChange = { settings.updateHomeShowShortcuts(it) }
                )
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("home_shortcuts_style", R.string.home_shortcuts_style),
                    subtitle = kiriStr(settings.shortcutsDisplayMode.labelKey, settings.shortcutsDisplayMode.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShortcutsDisplayMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.shortcutsDisplayMode == mode,
                                onClick = { settings.updateShortcutsDisplayMode(mode) },
                                label = { Text(kiriStr(mode.labelKey, mode.labelRes)) }
                            )
                        }
                    }
                }
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("home_shortcuts_pos", R.string.home_shortcuts_pos),
                    subtitle = kiriStr(settings.shortcutsPosition.labelKey, settings.shortcutsPosition.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShortcutsPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = settings.shortcutsPosition == pos,
                                onClick = { settings.updateShortcutsPosition(pos) },
                                label = { Text(kiriStr(pos.labelKey, pos.labelRes)) }
                            )
                        }
                    }
                    if (settings.shortcutsPosition == ShortcutsPosition.CUSTOM) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${kiriStr("home_vertical_bias", R.string.home_vertical_bias)}: ${(settings.shortcutsVerticalBias * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                        Slider(value = settings.shortcutsVerticalBias, onValueChange = { settings.updateShortcutsVerticalBias(it) }, valueRange = 0.05f..0.78f)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = (topContentOffset + 6.dp).coerceAtLeast(0.dp), bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = kiriStr("search_engine_section", R.string.search_engine_section)) {
                SegmentedChoiceCard(
                    shape = topSegmentShape(),
                    title = kiriStr("search_engine", R.string.search_engine),
                    subtitle = settings.searchEngine.label
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SearchEngine.entries.forEach { engine ->
                            FilterChip(
                                selected = settings.searchEngine == engine,
                                onClick = { settings.updateSearchEngine(engine) },
                                label = { Text(engine.label) }
                            )
                        }
                    }
                }
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("search_suggestions_toggle", R.string.search_suggestions_toggle),
                    subtitle = kiriStr("search_suggestions_sub", R.string.search_suggestions_sub),
                    checked = settings.searchSuggestionsEnabled,
                    onCheckedChange = { settings.updateSearchSuggestionsEnabled(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TabsGeneralSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit
) {
    var uaDraft by remember(settings.customUserAgent) { mutableStateOf(settings.customUserAgent) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = (topContentOffset + 6.dp).coerceAtLeast(0.dp), bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = kiriStr("tabs_behavior_section", R.string.tabs_behavior_section)) {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = kiriStr("tabs_restore_startup", R.string.tabs_restore_startup),
                    subtitle = kiriStr("tabs_restore_startup_sub", R.string.tabs_restore_startup_sub),
                    checked = settings.restoreTabsOnStartup,
                    onCheckedChange = { settings.updateRestoreTabsOnStartup(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("tabs_open_background", R.string.tabs_open_background),
                    subtitle = kiriStr("tabs_open_background_sub", R.string.tabs_open_background_sub),
                    checked = settings.openLinksInBackground,
                    onCheckedChange = { settings.updateOpenLinksInBackground(it) }
                )
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("tabs_close_focus", R.string.tabs_close_focus),
                    subtitle = kiriStr(settings.onCloseTabFocus.labelKey, settings.onCloseTabFocus.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TabCloseFocusMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.onCloseTabFocus == mode,
                                onClick = { settings.updateOnCloseTabFocus(mode) },
                                label = { Text(kiriStr(mode.labelKey, mode.labelRes)) }
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("general_section", R.string.general_section)) {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = kiriStr("general_external_downloads", R.string.general_external_downloads),
                    subtitle = kiriStr("general_external_downloads_sub", R.string.general_external_downloads_sub),
                    checked = settings.openDownloadsExternally,
                    onCheckedChange = { settings.updateOpenDownloadsExternally(it) }
                )
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("ua_title", R.string.ua_title),
                    subtitle = kiriStr(settings.userAgentProfile.labelKey, settings.userAgentProfile.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserAgentProfile.entries.forEach { profile ->
                            FilterChip(
                                selected = settings.userAgentProfile == profile,
                                onClick = {
                                    settings.updateUserAgentProfile(profile)
                                    onSettingsApplied()
                                },
                                label = { Text(kiriStr(profile.labelKey, profile.labelRes)) }
                            )
                        }
                    }
                    if (settings.userAgentProfile == UserAgentProfile.CUSTOM) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uaDraft,
                                onValueChange = { uaDraft = it },
                                label = { Text(kiriStr("ua_custom_hint", R.string.ua_custom_hint)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(onClick = {
                                settings.updateCustomUserAgent(uaDraft)
                                onSettingsApplied()
                            }) {
                                Text(kiriStr("save", R.string.save))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrivacySettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit,
    onClearBrowsingData: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cachedRuleCount by remember { mutableIntStateOf(UBOLiteEngine.cachedRuleCount(context)) }
    var updatingLists by remember { mutableStateOf(false) }

    val exportedMsg = kiriStr("backup_exported", R.string.backup_exported)
    val exportErrMsg = kiriStr("backup_export_error", R.string.backup_export_error)
    val importedMsg = kiriStr("backup_imported", R.string.backup_imported)
    val importErrMsg = kiriStr("backup_import_error", R.string.backup_import_error)
    val listUpdatedTemplate = kiriStr("privacy_ubo_update_ok", R.string.privacy_ubo_update_ok)
    val listErrMsg = kiriStr("privacy_ubo_update_err", R.string.privacy_ubo_update_err)

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = settings.exportBackupToUri(uri)
            Toast.makeText(context, if (ok) exportedMsg else exportErrMsg, Toast.LENGTH_SHORT).show()
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val ok = settings.importBackupFromUri(uri)
            if (ok) onSettingsApplied()
            Toast.makeText(context, if (ok) importedMsg else importErrMsg, Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = (topContentOffset + 6.dp).coerceAtLeast(0.dp), bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = kiriStr("privacy_ubo_section", R.string.privacy_ubo_section)) {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = kiriStr("privacy_adblock", R.string.privacy_adblock),
                    subtitle = kiriFmt("privacy_blocked_count", R.string.privacy_blocked_count, settings.totalBlockedCount),
                    checked = settings.adBlockerEnabled,
                    onCheckedChange = { settings.updateAdBlockerEnabled(it) }
                )
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("privacy_ubo_level", R.string.privacy_ubo_level),
                    subtitle = kiriStr(settings.adBlockLevel.labelKey, settings.adBlockLevel.labelRes)
                ) {
                    AdBlockLevelSelector(settings = settings)
                }
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("privacy_ubo_update_lists", R.string.privacy_ubo_update_lists),
                    subtitle = kiriFmt("privacy_ubo_lists_status", R.string.privacy_ubo_lists_status, cachedRuleCount)
                ) {
                    FilledTonalButton(
                        enabled = !updatingLists,
                        onClick = {
                            updatingLists = true
                            scope.launch {
                                val count = UBOLiteEngine.updateFilterLists(context)
                                cachedRuleCount = count
                                updatingLists = false
                                val msg = if (count > 0) String.format(listUpdatedTemplate, count) else listErrMsg
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text(
                            if (updatingLists) kiriStr("privacy_ubo_updating", R.string.privacy_ubo_updating)
                            else kiriStr("privacy_ubo_update_lists", R.string.privacy_ubo_update_lists)
                        )
                    }
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("privacy_protection_section", R.string.privacy_protection_section)) {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = kiriStr("privacy_https_only", R.string.privacy_https_only),
                    subtitle = kiriStr("privacy_https_only_sub", R.string.privacy_https_only_sub),
                    checked = settings.httpsOnlyMode,
                    onCheckedChange = { settings.updateHttpsOnlyMode(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("privacy_third_party_cookies", R.string.privacy_third_party_cookies),
                    subtitle = kiriStr("privacy_third_party_cookies_sub", R.string.privacy_third_party_cookies_sub),
                    checked = settings.blockThirdPartyCookies,
                    onCheckedChange = {
                        settings.updateBlockThirdPartyCookies(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("privacy_dnt", R.string.privacy_dnt),
                    subtitle = kiriStr("privacy_dnt_sub", R.string.privacy_dnt_sub),
                    checked = settings.sendDoNotTrack,
                    onCheckedChange = { settings.updateSendDoNotTrack(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("privacy_no_images", R.string.privacy_no_images),
                    subtitle = kiriStr("privacy_no_images_sub", R.string.privacy_no_images_sub),
                    checked = settings.blockImagesMode,
                    onCheckedChange = {
                        settings.updateBlockImagesMode(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("privacy_clear_on_exit", R.string.privacy_clear_on_exit),
                    subtitle = kiriStr("privacy_clear_on_exit_sub", R.string.privacy_clear_on_exit_sub),
                    checked = settings.clearDataOnExit,
                    onCheckedChange = { settings.updateClearDataOnExit(it) }
                )
            }
        }

        item {
            SettingsSection(title = kiriStr("privacy_backup_section", R.string.privacy_backup_section)) {
                SegmentedChoiceCard(
                    shape = topSegmentShape(),
                    title = kiriStr("privacy_backup_section", R.string.privacy_backup_section),
                    subtitle = "bluma_backup.json"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(onClick = { exportBackupLauncher.launch("bluma_backup.json") }) {
                            Text(kiriStr("settings_backup_export", R.string.settings_backup_export))
                        }
                        OutlinedButton(onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) }) {
                            Text(kiriStr("settings_backup_import", R.string.settings_backup_import))
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(bottomSegmentShape())
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = onClearBrowsingData,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(kiriStr("privacy_clear_all_now", R.string.privacy_clear_all_now), fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = kiriStr("privacy_clear_all_sub", R.string.privacy_clear_all_sub),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun WebAccessibilitySettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = (topContentOffset + 6.dp).coerceAtLeast(0.dp), bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = kiriStr("web_section", R.string.web_section)) {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = kiriStr("web_dark_mode", R.string.web_dark_mode),
                    subtitle = kiriStr("web_dark_mode_sub", R.string.web_dark_mode_sub),
                    checked = settings.webDarkeningEnabled,
                    onCheckedChange = {
                        settings.updateWebDarkeningEnabled(it)
                        onSettingsApplied()
                    }
                )
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = kiriFmt("web_text_zoom", R.string.web_text_zoom, settings.webTextZoom),
                    subtitle = "${settings.webTextZoom}%"
                ) {
                    Slider(
                        value = settings.webTextZoom.toFloat(),
                        onValueChange = {
                            settings.updateWebTextZoom(it.roundToInt())
                            onSettingsApplied()
                        },
                        valueRange = 75f..150f,
                        steps = 14
                    )
                }
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("web_javascript", R.string.web_javascript),
                    subtitle = kiriStr("web_javascript_sub", R.string.web_javascript_sub),
                    checked = settings.javaScriptEnabled,
                    onCheckedChange = {
                        settings.updateJavaScriptEnabled(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("web_block_popups", R.string.web_block_popups),
                    subtitle = kiriStr("web_block_popups_sub", R.string.web_block_popups_sub),
                    checked = settings.blockPopups,
                    onCheckedChange = {
                        settings.updateBlockPopups(it)
                        onSettingsApplied()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutBlumaPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onOpenUrlInBrowser: (String) -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenReleaseNotes: () -> Unit
) {
    val context = LocalContext.current
    val localeManager = LocalLocaleManager.current
    val scope = rememberCoroutineScope()
    val avatarBitmap by produceState<Bitmap?>(initialValue = null) {
        value = FaviconLoader.loadGithubAvatar(context, "JHayDEr21")
    }
    val deviceAbi = remember { AppUpdater.detectDeviceAbi() }
    val status = AppUpdater.status
    val release = AppUpdater.availableRelease
    val unknownSourcesMsg = kiriStr("update_permission_prompt", R.string.update_permission_prompt)

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = (topContentOffset + 6.dp).coerceAtLeast(0.dp), bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = avatarBitmap
                    if (bmp != null && !bmp.isRecycled) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Avatar JHayDEr21",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = "J",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "BLUMA v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = kiriStr("about_slogan", R.string.about_slogan),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = kiriStr("about_creator", R.string.about_creator),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onOpenUrlInBrowser("https://github.com/JHayDEr21") }) {
                        Text(kiriStr("about_github_profile", R.string.about_github_profile))
                    }
                    FilledTonalButton(onClick = { onOpenUrlInBrowser("https://github.com/JHayDEr21/KIRI-Browser") }) {
                        Text(kiriStr("about_github_repo", R.string.about_github_repo))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onOpenReleaseNotes) {
                        Text(kiriStr("about_release_notes", R.string.about_release_notes))
                    }
                    OutlinedButton(onClick = onOpenOnboarding) {
                        Text(kiriStr("about_view_onboarding", R.string.about_view_onboarding))
                    }
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("update_section", R.string.update_section)) {
                SegmentedChoiceCard(
                    shape = topSegmentShape(),
                    title = kiriStr("update_channel_title", R.string.update_channel_title),
                    subtitle = kiriStr(settings.updateChannel.labelKey, settings.updateChannel.labelRes)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UpdateChannel.entries.forEach { channel ->
                            FilterChip(
                                selected = settings.updateChannel == channel,
                                onClick = {
                                    if (settings.updateChannel != channel) {
                                        settings.updateUpdateChannel(channel)
                                        AppUpdater.onChannelChanged()
                                        scope.launch { AppUpdater.checkForUpdates(context, settings) }
                                    }
                                },
                                label = { Text(kiriStr(channel.labelKey, channel.labelRes)) }
                            )
                        }
                    }
                }
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = kiriStr("update_auto_check", R.string.update_auto_check),
                    subtitle = kiriStr("update_auto_check_sub", R.string.update_auto_check_sub),
                    checked = settings.autoCheckUpdates,
                    onCheckedChange = { settings.updateAutoCheckUpdates(it) }
                )
                val statusSubtitle = when (status) {
                    UpdateCheckStatus.IDLE -> kiriFmt("update_current_abi", R.string.update_current_abi, BuildConfig.VERSION_NAME, deviceAbi)
                    UpdateCheckStatus.CHECKING -> kiriStr("update_status_checking", R.string.update_status_checking)
                    UpdateCheckStatus.UP_TO_DATE -> kiriFmt("update_status_latest", R.string.update_status_latest, release?.versionDisplay ?: BuildConfig.VERSION_NAME)
                    UpdateCheckStatus.UPDATE_AVAILABLE -> kiriFmt("update_status_available", R.string.update_status_available, release?.versionDisplay ?: "")
                    UpdateCheckStatus.DOWNLOADING -> kiriFmt("update_status_downloading", R.string.update_status_downloading, (AppUpdater.downloadProgress * 100).roundToInt())
                    UpdateCheckStatus.READY_TO_INSTALL -> kiriStr("update_status_ready", R.string.update_status_ready)
                    UpdateCheckStatus.ERROR -> kiriStr("update_status_error", R.string.update_status_error)
                }
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("update_card_title", R.string.update_card_title),
                    subtitle = statusSubtitle
                ) {
                    if (status == UpdateCheckStatus.DOWNLOADING) {
                        LinearProgressIndicator(
                            progress = { AppUpdater.downloadProgress },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        )
                    }
                    val targetRelease = release
                    val activeLocale = localeManager?.activeLocale ?: "en"
                    val localizedNotes = targetRelease?.localizedNotes(activeLocale).orEmpty()
                    if (status == UpdateCheckStatus.UPDATE_AVAILABLE && localizedNotes.isNotBlank()) {
                        Text(
                            text = cleanReleaseMarkdown(localizedNotes).take(320),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            enabled = status != UpdateCheckStatus.CHECKING && status != UpdateCheckStatus.DOWNLOADING,
                            onClick = { scope.launch { AppUpdater.checkForUpdates(context, settings) } },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(kiriStr("update_check_now", R.string.update_check_now), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        val readyFile = AppUpdater.downloadedApkFile
                        if (status == UpdateCheckStatus.READY_TO_INSTALL && readyFile != null && readyFile.exists()) {
                            Button(
                                onClick = {
                                    if (!AppUpdater.launchApkInstaller(context, readyFile)) {
                                        Toast.makeText(context, unknownSourcesMsg, Toast.LENGTH_LONG).show()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(kiriStr("update_install_apk", R.string.update_install_apk), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        } else if (status == UpdateCheckStatus.UPDATE_AVAILABLE && targetRelease != null) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        val launched = AppUpdater.downloadAndInstall(context, settings, targetRelease)
                                        if (!launched && AppUpdater.status == UpdateCheckStatus.READY_TO_INSTALL) {
                                            Toast.makeText(context, unknownSourcesMsg, Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(kiriStr("update_download_install", R.string.update_download_install), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsSection(title = kiriStr("about_oss_credits", R.string.about_oss_credits)) {
                CreditRow(topSegmentShape(), "Jetpack Compose + Material 3 Expressive", kiriStr("about_credit_compose", R.string.about_credit_compose))
                CreditRow(middleSegmentShape(), "Haze (dev.chrisbanes.haze)", kiriStr("about_credit_haze", R.string.about_credit_haze))
                CreditRow(middleSegmentShape(), "AndroidX WebKit", kiriStr("about_credit_webkit", R.string.about_credit_webkit))
                CreditRow(bottomSegmentShape(), "Android System WebView", kiriStr("about_credit_webview", R.string.about_credit_webview))
            }
        }
    }
}

@Composable
private fun AdvancedSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onOpenLogs: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset.coerceAtLeast(0.dp), bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = kiriStr("settings_advanced", R.string.settings_advanced)) {
                SegmentedSwitchCard(
                    shape = if (settings.developerMode) topSegmentShape() else RoundedCornerShape(22.dp),
                    title = kiriStr("dev_mode_title", R.string.dev_mode_title),
                    subtitle = kiriStr("dev_mode_sub", R.string.dev_mode_sub),
                    checked = settings.developerMode,
                    onCheckedChange = { settings.updateDeveloperMode(it) }
                )
                if (settings.developerMode) {
                    SegmentedSwitchCard(
                        shape = middleSegmentShape(),
                        title = kiriStr("dev_preview_title", R.string.dev_preview_title),
                        subtitle = kiriStr("dev_preview_sub", R.string.dev_preview_sub),
                        checked = settings.previewFeaturesEnabled,
                        onCheckedChange = { settings.updatePreviewFeaturesEnabled(it) }
                    )
                    SettingsCategoryRow(
                        shape = bottomSegmentShape(),
                        icon = FrostedIcons.Code,
                        title = kiriStr("logs_title", R.string.logs_title),
                        subtitle = kiriStr("logs_sub", R.string.logs_sub),
                        onClick = onOpenLogs
                    )
                }
            }
        }
    }
}

@Composable
private fun LogsSettingsPage(
    topContentOffset: Dp,
    onOpenUrlInBrowser: (String) -> Unit
) {
    val context = LocalContext.current
    val logTick = KiriLogger.versionCounter
    val logsText = remember(logTick) { KiriLogger.readLogs() }
    val copiedMsg = kiriStr("logs_copied", R.string.logs_copied)
    val clearedMsg = kiriStr("logs_cleared", R.string.logs_cleared)
    val emptyMsg = kiriStr("logs_empty", R.string.logs_empty)

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset.coerceAtLeast(0.dp), bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        val content = logsText.ifBlank { emptyMsg }
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Bluma Logs", content))
                        Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(kiriStr("logs_copy", R.string.logs_copy), maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        KiriLogger.clearLogs()
                        Toast.makeText(context, clearedMsg, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(kiriStr("logs_clear", R.string.logs_clear), maxLines = 1)
                }
            }
        }
        item {
            Button(
                onClick = { onOpenUrlInBrowser(KiriLogger.buildGitHubIssueUrl()) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(kiriStr("logs_report_github", R.string.logs_report_github))
            }
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = logsText.ifBlank { emptyMsg },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = if (logsText.isBlank()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContributeSettingsPage(
    topContentOffset: Dp,
    onOpenUrlInBrowser: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset.coerceAtLeast(0.dp), bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = kiriStr("settings_contribute", R.string.settings_contribute)) {
                SettingsCategoryRow(
                    shape = topSegmentShape(),
                    icon = FrostedIcons.Info,
                    title = kiriStr("contribute_feature_title", R.string.contribute_feature_title),
                    subtitle = kiriStr("contribute_feature_sub", R.string.contribute_feature_sub),
                    onClick = {
                        onOpenUrlInBrowser("https://github.com/JHayDEr21/KIRI-Browser/issues/new?labels=enhancement")
                    }
                )
                SettingsCategoryRow(
                    shape = middleSegmentShape(),
                    icon = FrostedIcons.Shield,
                    title = kiriStr("contribute_bug_title", R.string.contribute_bug_title),
                    subtitle = kiriStr("contribute_bug_sub", R.string.contribute_bug_sub),
                    onClick = {
                        onOpenUrlInBrowser("https://github.com/JHayDEr21/KIRI-Browser/issues/new?labels=bug")
                    }
                )
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = kiriStr("contribute_code_title", R.string.contribute_code_title),
                    subtitle = kiriStr("contribute_code_sub", R.string.contribute_code_sub)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onOpenUrlInBrowser("https://github.com/JHayDEr21/KIRI-Browser/pulls") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(kiriStr("contribute_open_prs", R.string.contribute_open_prs), maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { onOpenUrlInBrowser("https://github.com/JHayDEr21/KIRI-Browser/tree/main/locales") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(kiriStr("contribute_open_locales", R.string.contribute_open_locales), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditRow(shape: Shape, title: String, subtitle: String) {
    val isAmoled = LocalIsAmoledMode.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(if (isAmoled) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
        )
        content()
    }
}

@Composable
private fun SettingsCategoryRow(
    shape: Shape,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val isAmoled = LocalIsAmoledMode.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(if (isAmoled) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = FrostedIcons.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SegmentedSwitchCard(
    shape: Shape,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val isAmoled = LocalIsAmoledMode.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(if (isAmoled) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape) else Modifier)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SegmentedChoiceCard(
    shape: Shape,
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val isAmoled = LocalIsAmoledMode.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(if (isAmoled) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

private fun topSegmentShape() = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
private fun middleSegmentShape() = RoundedCornerShape(6.dp)
private fun bottomSegmentShape() = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 22.dp, bottomEnd = 22.dp)

/** Strip raw Markdown syntax (# headings, bold/code markers, bullet dashes) from GitHub release notes. */
private fun cleanReleaseMarkdown(raw: String): String {
    return raw.lineSequence()
        .map { line ->
            line.trim()
                .replace(Regex("^#{1,6}\\s*"), "")
                .replace(Regex("^[-*]\\s+"), "• ")
                .replace("**", "")
                .replace("__", "")
                .replace("`", "")
                .trim()
        }
        .filter { it.isNotEmpty() }
        .joinToString("\n")
}
