package com.frostbrowser.app.settings

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.frostbrowser.app.R
import com.frostbrowser.app.diagnostics.KiriLogger
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class AppThemeMode(val labelKey: String, @StringRes val labelRes: Int) {
    SYSTEM("appearance_theme_system", R.string.appearance_theme_system),
    LIGHT("appearance_theme_light", R.string.appearance_theme_light),
    DARK("appearance_theme_dark", R.string.appearance_theme_dark),
    AMOLED("appearance_theme_amoled", R.string.appearance_theme_amoled)
}

enum class BrowserStyleMode(
    val labelKey: String,
    @StringRes val labelRes: Int,
    val descKey: String,
    @StringRes val descRes: Int
) {
    BLUMA_DESIGN(
        "style_bluma_title",
        R.string.style_bluma_title,
        "style_bluma_sub",
        R.string.style_bluma_sub
    ),
    MATERIAL_CLASSIC(
        "style_chromium_title",
        R.string.style_chromium_title,
        "style_chromium_sub",
        R.string.style_chromium_sub
    ),
    SAFERI_GLASS(
        "style_safari_title",
        R.string.style_safari_title,
        "style_safari_sub",
        R.string.style_safari_sub
    );

    companion object {
        fun fromStored(raw: String?): BrowserStyleMode = when (raw?.uppercase()) {
            "MATERIAL_CLASSIC", "CHROMIUM_CLASSIC" -> MATERIAL_CLASSIC
            "SAFERI_GLASS", "SAFARI_GLASS" -> SAFERI_GLASS
            "BLUMA_DESIGN", null, "" -> BLUMA_DESIGN
            else -> runCatching { valueOf(raw) }.getOrDefault(BLUMA_DESIGN)
        }
    }
}

enum class BlumaAccentStyle(
    val darkPrimaryArgb: Long,
    val lightPrimaryArgb: Long,
    val darkSecondaryArgb: Long,
    val lightSecondaryArgb: Long,
    val labelKey: String,
    @StringRes val labelRes: Int
) {
    TERRACOTA(0xFFD97757, 0xFFC15F3C, 0xFFE8A87C, 0xFFD97757, "bluma_accent_terracota", R.string.bluma_accent_terracota),
    AMBAR(0xFFE8A87C, 0xFFB86A35, 0xFFD97757, 0xFFE8A87C, "bluma_accent_amber", R.string.bluma_accent_amber)
}

enum class SaferiEffectMode(val labelKey: String, @StringRes val labelRes: Int) {
    LIQUID_GLASS("saferi_effect_liquid", R.string.saferi_effect_liquid),
    BLUR("saferi_effect_blur", R.string.saferi_effect_blur)
}

enum class ColorSourceMode(val labelKey: String, @StringRes val labelRes: Int) {
    CLASSIC("color_source_classic", R.string.color_source_classic),
    WALLPAPER("color_source_wallpaper", R.string.color_source_wallpaper),
    CUSTOM("color_source_custom", R.string.color_source_custom)
}

enum class DownloadsViewMode { GRID, LIST }

enum class UpdateChannel(val labelKey: String, @StringRes val labelRes: Int) {
    RELEASE("update_channel_release", R.string.update_channel_release),
    NIGHTLY("update_channel_nightly", R.string.update_channel_nightly)
}

enum class NavBarStyle(val labelKey: String, @StringRes val labelRes: Int) {
    PILL("navbar_style_pill", R.string.navbar_style_pill),
    CLASSIC("navbar_style_classic", R.string.navbar_style_classic)
}

enum class NavBarPosition(val labelKey: String, @StringRes val labelRes: Int) {
    BOTTOM("navbar_position_bottom", R.string.navbar_position_bottom),
    TOP("navbar_position_top", R.string.navbar_position_top)
}

enum class ToolbarBehavior(val labelKey: String, @StringRes val labelRes: Int) {
    FIXED("navbar_behavior_fixed", R.string.navbar_behavior_fixed),
    HIDE_ON_SCROLL("navbar_behavior_hide", R.string.navbar_behavior_hide)
}

enum class SearchEngine(val label: String, val searchUrlTemplate: String) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    GOOGLE("Google", "https://www.google.com/search?q=%s"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=%s"),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?query=%s"),
    ECOSIA("Ecosia", "https://www.ecosia.org/search?q=%s")
}

enum class StartPageMode(val labelKey: String, @StringRes val labelRes: Int) {
    FROST_HOME("home_start_kiri", R.string.home_start_kiri),
    CUSTOM_URL("home_start_custom", R.string.home_start_custom)
}

enum class HomeBackgroundStyle(val labelKey: String, @StringRes val labelRes: Int) {
    DYNAMIC_GRADIENT("home_bg_dynamic", R.string.home_bg_dynamic),
    MINIMAL("home_bg_minimal", R.string.home_bg_minimal),
    CUSTOM_IMAGE("home_bg_image", R.string.home_bg_image)
}

enum class ShortcutsDisplayMode(val labelKey: String, @StringRes val labelRes: Int) {
    GRID("home_shortcuts_grid", R.string.home_shortcuts_grid),
    CAROUSEL("home_shortcuts_carousel", R.string.home_shortcuts_carousel)
}

enum class ShortcutsPosition(val labelKey: String, @StringRes val labelRes: Int) {
    TOP("home_pos_top", R.string.home_pos_top),
    CENTER("home_pos_center", R.string.home_pos_center),
    BOTTOM("home_pos_bottom", R.string.home_pos_bottom),
    CUSTOM("home_pos_custom", R.string.home_pos_custom)
}

enum class TabSwitcherLayout { GRID, LIST }

enum class ReaderTheme(val labelKey: String, @StringRes val labelRes: Int) {
    GLASS("reader_theme_glass", R.string.reader_theme_glass),
    AMOLED("reader_theme_amoled", R.string.reader_theme_amoled),
    SEPIA("reader_theme_sepia", R.string.reader_theme_sepia)
}

enum class AdBlockLevel(
    val labelKey: String,
    @StringRes val labelRes: Int,
    val descKey: String,
    @StringRes val descRes: Int
) {
    LOW("privacy_ubo_low", R.string.privacy_ubo_low, "privacy_ubo_low_desc", R.string.privacy_ubo_low_desc),
    MEDIUM("privacy_ubo_medium", R.string.privacy_ubo_medium, "privacy_ubo_medium_desc", R.string.privacy_ubo_medium_desc),
    HIGH("privacy_ubo_high", R.string.privacy_ubo_high, "privacy_ubo_high_desc", R.string.privacy_ubo_high_desc);

    companion object {
        fun fromStored(raw: String?): AdBlockLevel = when (raw?.uppercase()) {
            "LOW", "BASIC" -> LOW
            "MEDIUM", "BALANCED" -> MEDIUM
            "HIGH", "STRICT", null, "" -> HIGH
            else -> runCatching { valueOf(raw) }.getOrDefault(HIGH)
        }
    }
}

typealias UboFilterLevel = AdBlockLevel

enum class TabCloseFocusMode(val labelKey: String, @StringRes val labelRes: Int) {
    PREVIOUS("tabs_focus_previous", R.string.tabs_focus_previous),
    NEXT("tabs_focus_next", R.string.tabs_focus_next),
    LAST_ACTIVE("tabs_focus_last_active", R.string.tabs_focus_last_active)
}

enum class UserAgentProfile(
    val labelKey: String,
    @StringRes val labelRes: Int,
    val uaString: String?
) {
    DEFAULT("ua_default", R.string.ua_default, null),
    CHROME_MOBILE(
        "ua_chrome_mobile",
        R.string.ua_chrome_mobile,
        "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    ),
    FIREFOX_MOBILE(
        "ua_firefox_mobile",
        R.string.ua_firefox_mobile,
        "Mozilla/5.0 (Android 15; Mobile; rv:132.0) Gecko/132.0 Firefox/132.0"
    ),
    DESKTOP_CHROME(
        "ua_desktop",
        R.string.ua_desktop,
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    ),
    CUSTOM("ua_custom", R.string.ua_custom, null)
}

enum class KiriIconStyle(
    val aliasSuffix: String,
    val labelKey: String,
    @StringRes val labelRes: Int,
    val previewColorHex: Long
) {
    MIST(".LauncherMist", "appearance_icon_mist", R.string.appearance_icon_mist, 0xFF38BDF8),
    EMERALD(".LauncherEmerald", "appearance_icon_emerald", R.string.appearance_icon_emerald, 0xFF10B981),
    OCEAN(".LauncherOcean", "appearance_icon_ocean", R.string.appearance_icon_ocean, 0xFFA855F7),
    SUNSET(".LauncherSunset", "appearance_icon_sunset", R.string.appearance_icon_sunset, 0xFFF43F5E),
    MONOLITH(".LauncherMonolith", "appearance_icon_monolith", R.string.appearance_icon_monolith, 0xFFF59E0B)
}

enum class PlaygroundItemType { CLOCK, TEXT, STICKER }

enum class ClockVisualStyle(val labelKey: String, @StringRes val labelRes: Int) {
    MINIMAL("pg_clock_minimal", R.string.pg_clock_minimal),
    FROST_CAPSULE("pg_clock_capsule", R.string.pg_clock_capsule),
    BOLD("pg_clock_bold", R.string.pg_clock_bold)
}

@Immutable
data class QuickShortcut(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String
)

@Immutable
data class PlaygroundItem(
    val id: String = UUID.randomUUID().toString(),
    val type: PlaygroundItemType,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.25f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val alpha: Float = 1f,
    val text: String = "",
    val colorArgb: Long = 0L,
    val imagePath: String? = null,
    val hasPillBackground: Boolean = false,
    val useCustomFont: Boolean = true,
    val showDate: Boolean = true,
    val is24Hour: Boolean = true,
    val flippedHorizontally: Boolean = false
)

@Stable
class BrowserSettingsStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("frost_settings", Context.MODE_PRIVATE)

    // Appearance, Glass & Typography
    var browserStyleMode by mutableStateOf(BrowserStyleMode.fromStored(prefs.getString(KEY_STYLE_MODE, null)))
        private set
    var blumaAccentStyle by mutableStateOf(readEnum(KEY_BLUMA_ACCENT, BlumaAccentStyle.TERRACOTA))
        private set
    var saferiEffectMode by mutableStateOf(readEnum(KEY_SAFERI_EFFECT, SaferiEffectMode.LIQUID_GLASS))
        private set
    var saferiShowPrivacyReport by mutableStateOf(prefs.getBoolean(KEY_SAFERI_PRIVACY_REPORT, true))
        private set
    var hasCompletedStyleOnboarding by mutableStateOf(prefs.getBoolean(KEY_STYLE_ONBOARDING, false))
        private set
    var colorSourceMode by mutableStateOf(readEnum(KEY_COLOR_SOURCE, ColorSourceMode.CLASSIC))
        private set
    var customColorArgb by mutableStateOf(prefs.getLong(KEY_CUSTOM_COLOR_ARGB, 0xFFD97757L))
        private set
    var snapToPantone by mutableStateOf(prefs.getBoolean(KEY_SNAP_PANTONE, true))
        private set
    var downloadsViewMode by mutableStateOf(readEnum(KEY_DOWNLOADS_VIEW, DownloadsViewMode.GRID))
        private set
    var themeMode by mutableStateOf(readEnum(KEY_THEME_MODE, AppThemeMode.DARK))
        private set
    var dynamicColors by mutableStateOf(prefs.getBoolean(KEY_DYNAMIC_COLORS, true))
        private set
    var blurRadiusDp by mutableFloatStateOf(prefs.getFloat(KEY_BLUR_RADIUS, 22f).coerceIn(0f, 40f))
        private set
    var glassOpacity by mutableFloatStateOf(prefs.getFloat(KEY_GLASS_OPACITY, 0.78f).coerceIn(0.10f, 0.95f))
        private set
    var topFadeIntensity by mutableFloatStateOf(prefs.getFloat(KEY_TOP_FADE, 0.65f).coerceIn(0.10f, 1.0f))
        private set
    var customFontPath by mutableStateOf(prefs.getString(KEY_CUSTOM_FONT_PATH, null))
        private set
    var customFontName by mutableStateOf(prefs.getString(KEY_CUSTOM_FONT_NAME, null))
        private set
    var appIconStyle by mutableStateOf(readEnum(KEY_APP_ICON, KiriIconStyle.MIST))
        private set

    // Navigation Bar & Gestures
    var navBarStyle by mutableStateOf(readEnum(KEY_NAV_STYLE, NavBarStyle.PILL))
        private set
    var navBarPosition by mutableStateOf(readEnum(KEY_NAV_POSITION, NavBarPosition.BOTTOM))
        private set
    var toolbarBehavior by mutableStateOf(readEnum(KEY_TOOLBAR_BEHAVIOR, ToolbarBehavior.HIDE_ON_SCROLL))
        private set
    var chameleonTopBarEnabled by mutableStateOf(prefs.getBoolean(KEY_CHAMELEON_TOP, true))
        private set
    var pullToRefreshEnabled by mutableStateOf(prefs.getBoolean(KEY_PULL_TO_REFRESH, true))
        private set
    var swipeBarToSwitchTabs by mutableStateOf(prefs.getBoolean(KEY_SWIPE_BAR_TABS, true))
        private set

    // Home Page & Playground
    var startPageMode by mutableStateOf(readEnum(KEY_START_PAGE_MODE, StartPageMode.FROST_HOME))
        private set
    var customHomeUrl by mutableStateOf(
        prefs.getString(KEY_CUSTOM_HOME_URL, "https://duckduckgo.com") ?: "https://duckduckgo.com"
    )
        private set
    var homeShowGreeting by mutableStateOf(prefs.getBoolean(KEY_HOME_SHOW_GREETING, true))
        private set
    var homeShowSearchBar by mutableStateOf(prefs.getBoolean(KEY_HOME_SHOW_SEARCH, true))
        private set
    var homeShowShortcuts by mutableStateOf(prefs.getBoolean(KEY_HOME_SHOW_SHORTCUTS, true))
        private set
    var homeBackgroundStyle by mutableStateOf(readEnum(KEY_HOME_BG_STYLE, HomeBackgroundStyle.DYNAMIC_GRADIENT))
        private set
    var homeWallpaperPath by mutableStateOf(prefs.getString(KEY_HOME_WALLPAPER_PATH, null))
        private set
    var homeWallpaperDim by mutableFloatStateOf(prefs.getFloat(KEY_HOME_WALLPAPER_DIM, 0.35f).coerceIn(0f, 0.85f))
        private set
    var homeWallpaperBlurDp by mutableFloatStateOf(prefs.getFloat(KEY_HOME_WALLPAPER_BLUR, 0f).coerceIn(0f, 32f))
        private set
    var shortcutsDisplayMode by mutableStateOf(readEnum(KEY_SHORTCUTS_MODE, ShortcutsDisplayMode.CAROUSEL))
        private set
    var shortcutsPosition by mutableStateOf(readEnum(KEY_SHORTCUTS_POSITION, ShortcutsPosition.CENTER))
        private set
    var shortcutsVerticalBias by mutableFloatStateOf(prefs.getFloat(KEY_SHORTCUTS_BIAS, 0.45f).coerceIn(0.05f, 0.78f))
        private set

    val shortcuts = mutableStateListOf<QuickShortcut>().apply {
        addAll(loadShortcuts())
    }
    val playgroundItems = mutableStateListOf<PlaygroundItem>().apply {
        addAll(loadPlaygroundItems())
    }

    // Search
    var searchEngine by mutableStateOf(readEnum(KEY_SEARCH_ENGINE, SearchEngine.DUCKDUCKGO))
        private set
    var searchSuggestionsEnabled by mutableStateOf(prefs.getBoolean(KEY_SEARCH_SUGGESTIONS, true))
        private set

    // Tabs, User-Agent & General
    var restoreTabsOnStartup by mutableStateOf(prefs.getBoolean(KEY_RESTORE_TABS, true))
        private set
    var openLinksInBackground by mutableStateOf(prefs.getBoolean(KEY_OPEN_IN_BG, false))
        private set
    var onCloseTabFocus by mutableStateOf(readEnum(KEY_CLOSE_TAB_FOCUS, TabCloseFocusMode.PREVIOUS))
        private set
    var userAgentProfile by mutableStateOf(readEnum(KEY_UA_PROFILE, UserAgentProfile.DEFAULT))
        private set
    var customUserAgent by mutableStateOf(prefs.getString(KEY_CUSTOM_UA, "") ?: "")
        private set
    var openDownloadsExternally by mutableStateOf(prefs.getBoolean(KEY_EXTERNAL_DOWNLOADS, false))
        private set

    // Privacy, uBO Lite & Data Saver
    var adBlockerEnabled by mutableStateOf(prefs.getBoolean(KEY_AD_BLOCKER, true))
        private set
    var adBlockLevel by mutableStateOf(
        AdBlockLevel.fromStored(
            prefs.getString(KEY_AD_BLOCK_LEVEL, null) ?: prefs.getString(KEY_UBO_LEVEL, null)
        )
    )
        private set
    val uboFilterLevel: AdBlockLevel
        get() = adBlockLevel
    val whitelistedSites = mutableStateListOf<String>().apply {
        addAll(loadWhitelist())
    }
    var totalBlockedCount by mutableIntStateOf(prefs.getInt(KEY_TOTAL_BLOCKED, 0))
        private set
    var httpsOnlyMode by mutableStateOf(prefs.getBoolean(KEY_HTTPS_ONLY, true))
        private set
    var blockThirdPartyCookies by mutableStateOf(prefs.getBoolean(KEY_BLOCK_THIRD_PARTY_COOKIES, true))
        private set
    var sendDoNotTrack by mutableStateOf(prefs.getBoolean(KEY_SEND_DNT, true))
        private set
    var clearDataOnExit by mutableStateOf(prefs.getBoolean(KEY_CLEAR_ON_EXIT, false))
        private set
    var blockImagesMode by mutableStateOf(prefs.getBoolean(KEY_BLOCK_IMAGES, false))
        private set

    // Web, Accessibility & Reader Mode
    var webDarkeningEnabled by mutableStateOf(prefs.getBoolean(KEY_WEB_DARKENING, true))
        private set
    var webTextZoom by mutableIntStateOf(prefs.getInt(KEY_WEB_TEXT_ZOOM, 100).coerceIn(75, 150))
        private set
    var javaScriptEnabled by mutableStateOf(prefs.getBoolean(KEY_JS_ENABLED, true))
        private set
    var blockPopups by mutableStateOf(prefs.getBoolean(KEY_BLOCK_POPUPS, true))
        private set
    var readerTheme by mutableStateOf(readEnum(KEY_READER_THEME, ReaderTheme.GLASS))
        private set
    var readerFontSizeSp by mutableFloatStateOf(prefs.getFloat(KEY_READER_FONT_SIZE, 17.5f).coerceIn(14f, 26f))
        private set

    // Tab Switcher
    var tabSwitcherLayout by mutableStateOf(readEnum(KEY_TAB_LAYOUT, TabSwitcherLayout.GRID))
        private set

    // Advanced / Diagnostics & Updates
    var developerMode by mutableStateOf(prefs.getBoolean(KEY_DEV_MODE, false))
        private set
    var previewFeaturesEnabled by mutableStateOf(prefs.getBoolean(KEY_PREVIEW_FEATURES, false))
        private set
    var blumaGestureHintDismissed by mutableStateOf(prefs.getBoolean(KEY_BLUMA_HINT_DISMISSED, false))
        private set
    var updateChannel by mutableStateOf(readEnum(KEY_UPDATE_CHANNEL, UpdateChannel.RELEASE))
        private set
    var autoCheckUpdates by mutableStateOf(prefs.getBoolean(KEY_AUTO_CHECK_UPDATES, true))
        private set
    var installedNightlyStamp by mutableStateOf(prefs.getString(KEY_NIGHTLY_STAMP, "") ?: "")
        private set

    fun updateBrowserStyleMode(value: BrowserStyleMode) {
        browserStyleMode = value
        prefs.edit().putString(KEY_STYLE_MODE, value.name).apply()
    }

    fun updateBlumaAccentStyle(value: BlumaAccentStyle) {
        blumaAccentStyle = value
        prefs.edit().putString(KEY_BLUMA_ACCENT, value.name).apply()
    }

    fun updateSaferiEffectMode(value: SaferiEffectMode) {
        saferiEffectMode = value
        prefs.edit().putString(KEY_SAFERI_EFFECT, value.name).apply()
    }

    fun updateSaferiShowPrivacyReport(value: Boolean) {
        saferiShowPrivacyReport = value
        prefs.edit().putBoolean(KEY_SAFERI_PRIVACY_REPORT, value).apply()
    }

    fun completeStyleOnboarding() {
        hasCompletedStyleOnboarding = true
        prefs.edit().putBoolean(KEY_STYLE_ONBOARDING, true).apply()
    }

    fun reopenStyleOnboarding() {
        hasCompletedStyleOnboarding = false
        prefs.edit().putBoolean(KEY_STYLE_ONBOARDING, false).apply()
    }

    fun updateThemeMode(value: AppThemeMode) {
        themeMode = value
        prefs.edit().putString(KEY_THEME_MODE, value.name).apply()
    }

    fun updateDynamicColors(value: Boolean) {
        dynamicColors = value
        prefs.edit().putBoolean(KEY_DYNAMIC_COLORS, value).apply()
        if (value) {
            updateColorSourceMode(ColorSourceMode.WALLPAPER)
        } else if (colorSourceMode == ColorSourceMode.WALLPAPER) {
            updateColorSourceMode(ColorSourceMode.CLASSIC)
        }
    }

    fun updateColorSourceMode(value: ColorSourceMode) {
        colorSourceMode = value
        prefs.edit().putString(KEY_COLOR_SOURCE, value.name).apply()
    }

    fun updateCustomColorArgb(value: Long) {
        customColorArgb = value
        prefs.edit().putLong(KEY_CUSTOM_COLOR_ARGB, value).apply()
    }

    fun updateSnapToPantone(value: Boolean) {
        snapToPantone = value
        prefs.edit().putBoolean(KEY_SNAP_PANTONE, value).apply()
    }

    fun updateDownloadsViewMode(value: DownloadsViewMode) {
        downloadsViewMode = value
        prefs.edit().putString(KEY_DOWNLOADS_VIEW, value.name).apply()
    }

    fun updateBlurRadiusDp(value: Float) {
        val clamped = value.coerceIn(0f, 40f)
        blurRadiusDp = clamped
        prefs.edit().putFloat(KEY_BLUR_RADIUS, clamped).apply()
    }

    fun updateGlassOpacity(value: Float) {
        val clamped = value.coerceIn(0.10f, 0.95f)
        glassOpacity = clamped
        prefs.edit().putFloat(KEY_GLASS_OPACITY, clamped).apply()
    }

    fun updateTopFadeIntensity(value: Float) {
        val clamped = value.coerceIn(0.10f, 1.0f)
        topFadeIntensity = clamped
        prefs.edit().putFloat(KEY_TOP_FADE, clamped).apply()
    }

    fun updateAppIconStyle(style: KiriIconStyle): Boolean {
        val pm = appContext.packageManager
        val pkg = appContext.packageName
        val success = runCatching {
            KiriIconStyle.entries.forEach { entry ->
                val component = ComponentName(pkg, "$pkg${entry.aliasSuffix}")
                val state = if (entry == style) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
            true
        }.getOrDefault(false)
        if (success) {
            appIconStyle = style
            prefs.edit().putString(KEY_APP_ICON, style.name).apply()
        }
        return success
    }

    fun importFontFromUri(uri: Uri): Boolean {
        return runCatching {
            val fontsDir = File(appContext.filesDir, "fonts").apply { mkdirs() }
            val destFile = File(fontsDir, "custom_font.ttf")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return false
            val displayName = resolveDisplayName(uri) ?: "custom_font.ttf"
            customFontPath = destFile.absolutePath
            customFontName = displayName
            prefs.edit()
                .putString(KEY_CUSTOM_FONT_PATH, destFile.absolutePath)
                .putString(KEY_CUSTOM_FONT_NAME, displayName)
                .apply()
            true
        }.getOrDefault(false)
    }

    fun resetCustomFont() {
        runCatching { customFontPath?.let { File(it).delete() } }
        customFontPath = null
        customFontName = null
        prefs.edit().remove(KEY_CUSTOM_FONT_PATH).remove(KEY_CUSTOM_FONT_NAME).apply()
    }

    fun updateNavBarStyle(value: NavBarStyle) {
        navBarStyle = value
        prefs.edit().putString(KEY_NAV_STYLE, value.name).apply()
    }

    fun updateNavBarPosition(value: NavBarPosition) {
        navBarPosition = value
        prefs.edit().putString(KEY_NAV_POSITION, value.name).apply()
    }

    fun updateToolbarBehavior(value: ToolbarBehavior) {
        toolbarBehavior = value
        prefs.edit().putString(KEY_TOOLBAR_BEHAVIOR, value.name).apply()
    }

    fun updateChameleonTopBarEnabled(value: Boolean) {
        chameleonTopBarEnabled = value
        prefs.edit().putBoolean(KEY_CHAMELEON_TOP, value).apply()
    }

    fun updatePullToRefreshEnabled(value: Boolean) {
        pullToRefreshEnabled = value
        prefs.edit().putBoolean(KEY_PULL_TO_REFRESH, value).apply()
    }

    fun updateSwipeBarToSwitchTabs(value: Boolean) {
        swipeBarToSwitchTabs = value
        prefs.edit().putBoolean(KEY_SWIPE_BAR_TABS, value).apply()
    }

    fun updateSearchEngine(value: SearchEngine) {
        searchEngine = value
        prefs.edit().putString(KEY_SEARCH_ENGINE, value.name).apply()
    }

    fun updateSearchSuggestionsEnabled(value: Boolean) {
        searchSuggestionsEnabled = value
        prefs.edit().putBoolean(KEY_SEARCH_SUGGESTIONS, value).apply()
    }

    fun updateRestoreTabsOnStartup(value: Boolean) {
        restoreTabsOnStartup = value
        prefs.edit().putBoolean(KEY_RESTORE_TABS, value).apply()
    }

    fun updateOpenLinksInBackground(value: Boolean) {
        openLinksInBackground = value
        prefs.edit().putBoolean(KEY_OPEN_IN_BG, value).apply()
    }

    fun updateOnCloseTabFocus(value: TabCloseFocusMode) {
        onCloseTabFocus = value
        prefs.edit().putString(KEY_CLOSE_TAB_FOCUS, value.name).apply()
    }

    fun updateUserAgentProfile(value: UserAgentProfile) {
        userAgentProfile = value
        prefs.edit().putString(KEY_UA_PROFILE, value.name).apply()
    }

    fun updateCustomUserAgent(value: String) {
        customUserAgent = value.trim()
        prefs.edit().putString(KEY_CUSTOM_UA, customUserAgent).apply()
    }

    fun effectiveUserAgent(desktopMode: Boolean): String? {
        if (desktopMode) {
            return UserAgentProfile.DESKTOP_CHROME.uaString
        }
        return when (userAgentProfile) {
            UserAgentProfile.DEFAULT -> null
            UserAgentProfile.CUSTOM -> customUserAgent.takeIf { it.isNotBlank() }
            else -> userAgentProfile.uaString
        }
    }

    fun updateOpenDownloadsExternally(value: Boolean) {
        openDownloadsExternally = value
        prefs.edit().putBoolean(KEY_EXTERNAL_DOWNLOADS, value).apply()
    }

    fun updateStartPageMode(value: StartPageMode) {
        startPageMode = value
        prefs.edit().putString(KEY_START_PAGE_MODE, value.name).apply()
    }

    fun updateCustomHomeUrl(value: String) {
        val clean = value.trim().ifEmpty { "https://duckduckgo.com" }
        customHomeUrl = clean
        prefs.edit().putString(KEY_CUSTOM_HOME_URL, clean).apply()
    }

    fun updateHomeShowGreeting(value: Boolean) {
        homeShowGreeting = value
        prefs.edit().putBoolean(KEY_HOME_SHOW_GREETING, value).apply()
    }

    fun updateHomeShowSearchBar(value: Boolean) {
        homeShowSearchBar = value
        prefs.edit().putBoolean(KEY_HOME_SHOW_SEARCH, value).apply()
    }

    fun updateHomeShowShortcuts(value: Boolean) {
        homeShowShortcuts = value
        prefs.edit().putBoolean(KEY_HOME_SHOW_SHORTCUTS, value).apply()
    }

    fun updateHomeBackgroundStyle(value: HomeBackgroundStyle) {
        homeBackgroundStyle = value
        prefs.edit().putString(KEY_HOME_BG_STYLE, value.name).apply()
    }

    fun importHomeWallpaper(uri: Uri): Boolean {
        return runCatching {
            val dir = File(appContext.filesDir, "wallpapers").apply { mkdirs() }
            val dest = File(dir, "home_wallpaper_${System.currentTimeMillis()}.jpg")
            dir.listFiles()?.forEach { it.delete() }
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return false
            homeWallpaperPath = dest.absolutePath
            homeBackgroundStyle = HomeBackgroundStyle.CUSTOM_IMAGE
            prefs.edit()
                .putString(KEY_HOME_WALLPAPER_PATH, dest.absolutePath)
                .putString(KEY_HOME_BG_STYLE, HomeBackgroundStyle.CUSTOM_IMAGE.name)
                .apply()
            true
        }.getOrDefault(false)
    }

    fun clearHomeWallpaper() {
        runCatching { homeWallpaperPath?.let { File(it).delete() } }
        homeWallpaperPath = null
        if (homeBackgroundStyle == HomeBackgroundStyle.CUSTOM_IMAGE) {
            homeBackgroundStyle = HomeBackgroundStyle.DYNAMIC_GRADIENT
        }
        prefs.edit()
            .remove(KEY_HOME_WALLPAPER_PATH)
            .putString(KEY_HOME_BG_STYLE, homeBackgroundStyle.name)
            .apply()
    }

    fun updateHomeWallpaperDim(value: Float) {
        val clamped = value.coerceIn(0f, 0.85f)
        homeWallpaperDim = clamped
        prefs.edit().putFloat(KEY_HOME_WALLPAPER_DIM, clamped).apply()
    }

    fun updateHomeWallpaperBlurDp(value: Float) {
        val clamped = value.coerceIn(0f, 32f)
        homeWallpaperBlurDp = clamped
        prefs.edit().putFloat(KEY_HOME_WALLPAPER_BLUR, clamped).apply()
    }

    fun updateShortcutsDisplayMode(value: ShortcutsDisplayMode) {
        shortcutsDisplayMode = value
        prefs.edit().putString(KEY_SHORTCUTS_MODE, value.name).apply()
    }

    fun updateShortcutsPosition(value: ShortcutsPosition) {
        shortcutsPosition = value
        prefs.edit().putString(KEY_SHORTCUTS_POSITION, value.name).apply()
    }

    fun updateShortcutsVerticalBias(value: Float) {
        val clamped = value.coerceIn(0.05f, 0.78f)
        shortcutsVerticalBias = clamped
        prefs.edit().putFloat(KEY_SHORTCUTS_BIAS, clamped).apply()
    }

    fun addShortcut(title: String, rawUrl: String) {
        val cleanTitle = title.trim()
        val cleanUrl = rawUrl.trim()
        if (cleanTitle.isEmpty() || cleanUrl.isEmpty()) return
        val normalizedUrl = if (
            cleanUrl.startsWith("http://", ignoreCase = true) ||
            cleanUrl.startsWith("https://", ignoreCase = true)
        ) {
            cleanUrl
        } else {
            "https://$cleanUrl"
        }
        shortcuts.add(QuickShortcut(title = cleanTitle, url = normalizedUrl))
        saveShortcuts()
    }

    fun removeShortcut(id: String) {
        if (shortcuts.removeAll { it.id == id }) {
            saveShortcuts()
        }
    }

    fun addPlaygroundClock(style: ClockVisualStyle = ClockVisualStyle.MINIMAL): PlaygroundItem {
        val created = PlaygroundItem(
            type = PlaygroundItemType.CLOCK,
            xFraction = 0.5f,
            yFraction = 0.18f,
            scale = 1f,
            text = style.name,
            useCustomFont = customFontPath != null
        )
        playgroundItems.add(created)
        savePlaygroundItems()
        return created
    }

    fun addPlaygroundText(text: String, colorArgb: Long = 0L): PlaygroundItem? {
        if (text.isBlank()) return null
        val created = PlaygroundItem(
            type = PlaygroundItemType.TEXT,
            xFraction = 0.5f,
            yFraction = 0.34f,
            scale = 1f,
            text = text.trim(),
            colorArgb = colorArgb,
            useCustomFont = customFontPath != null
        )
        playgroundItems.add(created)
        savePlaygroundItems()
        return created
    }

    fun addPlaygroundSticker(uri: Uri): PlaygroundItem? {
        return runCatching {
            val dir = File(appContext.filesDir, "stickers").apply { mkdirs() }
            val id = UUID.randomUUID().toString()
            val dest = File(dir, "$id.png")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            val created = PlaygroundItem(
                id = id,
                type = PlaygroundItemType.STICKER,
                xFraction = 0.5f,
                yFraction = 0.44f,
                scale = 1f,
                imagePath = dest.absolutePath
            )
            playgroundItems.add(created)
            savePlaygroundItems()
            created
        }.getOrNull()
    }

    fun updatePlaygroundItem(updated: PlaygroundItem) {
        val index = playgroundItems.indexOfFirst { it.id == updated.id }
        if (index >= 0) {
            playgroundItems[index] = updated
            savePlaygroundItems()
        }
    }

    fun bringPlaygroundItemToFront(id: String) {
        val idx = playgroundItems.indexOfFirst { it.id == id }
        if (idx >= 0 && idx < playgroundItems.lastIndex) {
            val item = playgroundItems.removeAt(idx)
            playgroundItems.add(item)
            savePlaygroundItems()
        }
    }

    fun sendPlaygroundItemToBack(id: String) {
        val idx = playgroundItems.indexOfFirst { it.id == id }
        if (idx > 0) {
            val item = playgroundItems.removeAt(idx)
            playgroundItems.add(0, item)
            savePlaygroundItems()
        }
    }

    fun resetPlaygroundItemPosition(id: String) {
        val item = playgroundItems.firstOrNull { it.id == id } ?: return
        updatePlaygroundItem(
            item.copy(
                xFraction = 0.5f,
                yFraction = 0.32f,
                rotation = 0f,
                scale = 1f,
                flippedHorizontally = false
            )
        )
    }

    fun removePlaygroundItem(id: String) {
        val item = playgroundItems.firstOrNull { it.id == id } ?: return
        item.imagePath?.let { runCatching { File(it).delete() } }
        playgroundItems.removeAll { it.id == id }
        savePlaygroundItems()
    }

    fun updateAdBlockerEnabled(value: Boolean) {
        adBlockerEnabled = value
        prefs.edit().putBoolean(KEY_AD_BLOCKER, value).apply()
    }

    fun updateAdBlockLevel(level: AdBlockLevel) {
        adBlockLevel = level
        prefs.edit()
            .putString(KEY_AD_BLOCK_LEVEL, level.name)
            .putString(KEY_UBO_LEVEL, level.name)
            .apply()
    }

    fun updateUboFilterLevel(level: AdBlockLevel) = updateAdBlockLevel(level)

    fun isSiteWhitelisted(host: String?): Boolean {
        val clean = host?.lowercase()?.removePrefix("www.") ?: return false
        return whitelistedSites.any { it.equals(clean, ignoreCase = true) }
    }

    fun toggleSiteWhitelist(host: String?): Boolean {
        val clean = host?.lowercase()?.removePrefix("www.") ?: return false
        if (clean.isEmpty()) return false
        val idx = whitelistedSites.indexOfFirst { it.equals(clean, ignoreCase = true) }
        val whitelisted = if (idx >= 0) {
            whitelistedSites.removeAt(idx)
            false
        } else {
            whitelistedSites.add(clean)
            true
        }
        saveWhitelist()
        return whitelisted
    }

    fun incrementTotalBlockedCount(delta: Int = 1) {
        if (delta <= 0) return
        totalBlockedCount += delta
        prefs.edit().putInt(KEY_TOTAL_BLOCKED, totalBlockedCount).apply()
    }

    fun updateHttpsOnlyMode(value: Boolean) {
        httpsOnlyMode = value
        prefs.edit().putBoolean(KEY_HTTPS_ONLY, value).apply()
    }

    fun updateBlockThirdPartyCookies(value: Boolean) {
        blockThirdPartyCookies = value
        prefs.edit().putBoolean(KEY_BLOCK_THIRD_PARTY_COOKIES, value).apply()
    }

    fun updateSendDoNotTrack(value: Boolean) {
        sendDoNotTrack = value
        prefs.edit().putBoolean(KEY_SEND_DNT, value).apply()
    }

    fun updateClearDataOnExit(value: Boolean) {
        clearDataOnExit = value
        prefs.edit().putBoolean(KEY_CLEAR_ON_EXIT, value).apply()
    }

    fun updateBlockImagesMode(value: Boolean) {
        blockImagesMode = value
        prefs.edit().putBoolean(KEY_BLOCK_IMAGES, value).apply()
    }

    fun updateWebDarkeningEnabled(value: Boolean) {
        webDarkeningEnabled = value
        prefs.edit().putBoolean(KEY_WEB_DARKENING, value).apply()
    }

    fun updateWebTextZoom(value: Int) {
        val clamped = value.coerceIn(75, 150)
        webTextZoom = clamped
        prefs.edit().putInt(KEY_WEB_TEXT_ZOOM, clamped).apply()
    }

    fun updateJavaScriptEnabled(value: Boolean) {
        javaScriptEnabled = value
        prefs.edit().putBoolean(KEY_JS_ENABLED, value).apply()
    }

    fun updateBlockPopups(value: Boolean) {
        blockPopups = value
        prefs.edit().putBoolean(KEY_BLOCK_POPUPS, value).apply()
    }

    fun updateReaderTheme(value: ReaderTheme) {
        readerTheme = value
        prefs.edit().putString(KEY_READER_THEME, value.name).apply()
    }

    fun updateReaderFontSizeSp(value: Float) {
        val clamped = value.coerceIn(14f, 26f)
        readerFontSizeSp = clamped
        prefs.edit().putFloat(KEY_READER_FONT_SIZE, clamped).apply()
    }

    fun updateTabSwitcherLayout(value: TabSwitcherLayout) {
        tabSwitcherLayout = value
        prefs.edit().putString(KEY_TAB_LAYOUT, value.name).apply()
    }

    fun updateDeveloperMode(value: Boolean) {
        developerMode = value
        prefs.edit().putBoolean(KEY_DEV_MODE, value).apply()
        KiriLogger.setDeveloperMode(value)
    }

    fun updatePreviewFeaturesEnabled(value: Boolean) {
        previewFeaturesEnabled = value
        prefs.edit().putBoolean(KEY_PREVIEW_FEATURES, value).apply()
    }

    fun dismissBlumaGestureHint() {
        blumaGestureHintDismissed = true
        prefs.edit().putBoolean(KEY_BLUMA_HINT_DISMISSED, true).apply()
    }

    fun updateUpdateChannel(value: UpdateChannel) {
        updateChannel = value
        prefs.edit().putString(KEY_UPDATE_CHANNEL, value.name).apply()
    }

    fun updateAutoCheckUpdates(value: Boolean) {
        autoCheckUpdates = value
        prefs.edit().putBoolean(KEY_AUTO_CHECK_UPDATES, value).apply()
    }

    fun updateInstalledNightlyStamp(value: String) {
        installedNightlyStamp = value
        prefs.edit().putString(KEY_NIGHTLY_STAMP, value).apply()
    }

    fun saveOpenTabsSession(urls: List<String>, activeIndex: Int) {
        if (!restoreTabsOnStartup) {
            prefs.edit().remove(KEY_SAVED_SESSION).apply()
            return
        }
        val obj = JSONObject().apply {
            put("activeIndex", activeIndex)
            put("urls", JSONArray(urls))
        }
        prefs.edit().putString(KEY_SAVED_SESSION, obj.toString()).apply()
    }

    fun loadSavedTabsSession(): Pair<List<String>, Int>? {
        if (!restoreTabsOnStartup) return null
        val raw = prefs.getString(KEY_SAVED_SESSION, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("urls") ?: return null
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val u = arr.optString(i)
                    if (u.isNotBlank()) add(u)
                }
            }
            if (list.isEmpty()) null else list to obj.optInt("activeIndex", 0).coerceIn(0, list.lastIndex)
        }.getOrNull()
    }

    fun exportBackupToUri(uri: Uri): Boolean {
        return runCatching {
            val json = exportBackupJson()
            appContext.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: return false
            true
        }.getOrDefault(false)
    }

    fun importBackupFromUri(uri: Uri): Boolean {
        return runCatching {
            val json = appContext.contentResolver.openInputStream(uri)?.use { input ->
                input.readBytes().toString(Charsets.UTF_8)
            } ?: return false
            importBackupJson(json)
        }.getOrDefault(false)
    }

    private fun exportBackupJson(): String {
        val root = JSONObject().apply {
            put("app", "Bluma")
            put("version", 2)
            put(KEY_STYLE_MODE, browserStyleMode.name)
            put(KEY_THEME_MODE, themeMode.name)
            put(KEY_DYNAMIC_COLORS, dynamicColors)
            put(KEY_BLUR_RADIUS, blurRadiusDp.toDouble())
            put(KEY_GLASS_OPACITY, glassOpacity.toDouble())
            put(KEY_TOP_FADE, topFadeIntensity.toDouble())
            put(KEY_NAV_STYLE, navBarStyle.name)
            put(KEY_NAV_POSITION, navBarPosition.name)
            put(KEY_TOOLBAR_BEHAVIOR, toolbarBehavior.name)
            put(KEY_CHAMELEON_TOP, chameleonTopBarEnabled)
            put(KEY_PULL_TO_REFRESH, pullToRefreshEnabled)
            put(KEY_SWIPE_BAR_TABS, swipeBarToSwitchTabs)
            put(KEY_SEARCH_ENGINE, searchEngine.name)
            put(KEY_SEARCH_SUGGESTIONS, searchSuggestionsEnabled)
            put(KEY_RESTORE_TABS, restoreTabsOnStartup)
            put(KEY_OPEN_IN_BG, openLinksInBackground)
            put(KEY_CLOSE_TAB_FOCUS, onCloseTabFocus.name)
            put(KEY_UA_PROFILE, userAgentProfile.name)
            put(KEY_CUSTOM_UA, customUserAgent)
            put(KEY_EXTERNAL_DOWNLOADS, openDownloadsExternally)
            put(KEY_START_PAGE_MODE, startPageMode.name)
            put(KEY_CUSTOM_HOME_URL, customHomeUrl)
            put(KEY_HOME_SHOW_GREETING, homeShowGreeting)
            put(KEY_HOME_SHOW_SEARCH, homeShowSearchBar)
            put(KEY_HOME_SHOW_SHORTCUTS, homeShowShortcuts)
            put(KEY_HOME_BG_STYLE, homeBackgroundStyle.name)
            put(KEY_HOME_WALLPAPER_DIM, homeWallpaperDim.toDouble())
            put(KEY_HOME_WALLPAPER_BLUR, homeWallpaperBlurDp.toDouble())
            put(KEY_SHORTCUTS_MODE, shortcutsDisplayMode.name)
            put(KEY_SHORTCUTS_POSITION, shortcutsPosition.name)
            put(KEY_SHORTCUTS_BIAS, shortcutsVerticalBias.toDouble())
            put(KEY_AD_BLOCKER, adBlockerEnabled)
            put(KEY_AD_BLOCK_LEVEL, adBlockLevel.name)
            put(KEY_UBO_LEVEL, adBlockLevel.name)
            put(KEY_WHITELIST, JSONArray(whitelistedSites))
            put(KEY_HTTPS_ONLY, httpsOnlyMode)
            put(KEY_BLOCK_THIRD_PARTY_COOKIES, blockThirdPartyCookies)
            put(KEY_SEND_DNT, sendDoNotTrack)
            put(KEY_CLEAR_ON_EXIT, clearDataOnExit)
            put(KEY_BLOCK_IMAGES, blockImagesMode)
            put(KEY_WEB_DARKENING, webDarkeningEnabled)
            put(KEY_WEB_TEXT_ZOOM, webTextZoom)
            put(KEY_JS_ENABLED, javaScriptEnabled)
            put(KEY_BLOCK_POPUPS, blockPopups)
            put(KEY_READER_THEME, readerTheme.name)
            put(KEY_READER_FONT_SIZE, readerFontSizeSp.toDouble())
            put(KEY_TAB_LAYOUT, tabSwitcherLayout.name)
            put(KEY_DEV_MODE, developerMode)
            put(KEY_PREVIEW_FEATURES, previewFeaturesEnabled)
            put(KEY_UPDATE_CHANNEL, updateChannel.name)
            put(KEY_AUTO_CHECK_UPDATES, autoCheckUpdates)
            put(KEY_SHORTCUTS, shortcutsToJsonArray())
            put(KEY_PLAYGROUND_ITEMS, playgroundToJsonArray())
        }
        return root.toString(2)
    }

    private fun importBackupJson(raw: String): Boolean {
        val obj = JSONObject(raw)
        val appName = obj.optString("app")
        if (appName != "Bluma" && appName != "Kiri" && !obj.has(KEY_THEME_MODE)) return false

        obj.optString(KEY_STYLE_MODE).takeIf { it.isNotBlank() }?.let {
            updateBrowserStyleMode(BrowserStyleMode.fromStored(it))
        }
        obj.optString(KEY_THEME_MODE).takeIf { it.isNotBlank() }?.let {
            runCatching { updateThemeMode(AppThemeMode.valueOf(it)) }
        }
        if (obj.has(KEY_DYNAMIC_COLORS)) updateDynamicColors(obj.optBoolean(KEY_DYNAMIC_COLORS, true))
        if (obj.has(KEY_BLUR_RADIUS)) updateBlurRadiusDp(obj.optDouble(KEY_BLUR_RADIUS, 20.0).toFloat())
        if (obj.has(KEY_GLASS_OPACITY)) updateGlassOpacity(obj.optDouble(KEY_GLASS_OPACITY, 0.72).toFloat())
        if (obj.has(KEY_TOP_FADE)) updateTopFadeIntensity(obj.optDouble(KEY_TOP_FADE, 0.65).toFloat())
        obj.optString(KEY_NAV_STYLE).takeIf { it.isNotBlank() }?.let {
            runCatching { updateNavBarStyle(NavBarStyle.valueOf(it)) }
        }
        obj.optString(KEY_NAV_POSITION).takeIf { it.isNotBlank() }?.let {
            runCatching { updateNavBarPosition(NavBarPosition.valueOf(it)) }
        }
        obj.optString(KEY_TOOLBAR_BEHAVIOR).takeIf { it.isNotBlank() }?.let {
            runCatching { updateToolbarBehavior(ToolbarBehavior.valueOf(it)) }
        }
        if (obj.has(KEY_CHAMELEON_TOP)) updateChameleonTopBarEnabled(obj.optBoolean(KEY_CHAMELEON_TOP, true))
        if (obj.has(KEY_PULL_TO_REFRESH)) updatePullToRefreshEnabled(obj.optBoolean(KEY_PULL_TO_REFRESH, true))
        if (obj.has(KEY_SWIPE_BAR_TABS)) updateSwipeBarToSwitchTabs(obj.optBoolean(KEY_SWIPE_BAR_TABS, true))
        obj.optString(KEY_SEARCH_ENGINE).takeIf { it.isNotBlank() }?.let {
            runCatching { updateSearchEngine(SearchEngine.valueOf(it)) }
        }
        if (obj.has(KEY_SEARCH_SUGGESTIONS)) updateSearchSuggestionsEnabled(obj.optBoolean(KEY_SEARCH_SUGGESTIONS, true))
        if (obj.has(KEY_RESTORE_TABS)) updateRestoreTabsOnStartup(obj.optBoolean(KEY_RESTORE_TABS, true))
        if (obj.has(KEY_OPEN_IN_BG)) updateOpenLinksInBackground(obj.optBoolean(KEY_OPEN_IN_BG, false))
        obj.optString(KEY_CLOSE_TAB_FOCUS).takeIf { it.isNotBlank() }?.let {
            runCatching { updateOnCloseTabFocus(TabCloseFocusMode.valueOf(it)) }
        }
        obj.optString(KEY_UA_PROFILE).takeIf { it.isNotBlank() }?.let {
            runCatching { updateUserAgentProfile(UserAgentProfile.valueOf(it)) }
        }
        if (obj.has(KEY_CUSTOM_UA)) updateCustomUserAgent(obj.optString(KEY_CUSTOM_UA))
        if (obj.has(KEY_EXTERNAL_DOWNLOADS)) updateOpenDownloadsExternally(obj.optBoolean(KEY_EXTERNAL_DOWNLOADS, false))
        obj.optString(KEY_START_PAGE_MODE).takeIf { it.isNotBlank() }?.let {
            runCatching { updateStartPageMode(StartPageMode.valueOf(it)) }
        }
        obj.optString(KEY_CUSTOM_HOME_URL).takeIf { it.isNotBlank() }?.let { updateCustomHomeUrl(it) }
        if (obj.has(KEY_HOME_SHOW_GREETING)) updateHomeShowGreeting(obj.optBoolean(KEY_HOME_SHOW_GREETING, true))
        if (obj.has(KEY_HOME_SHOW_SEARCH)) updateHomeShowSearchBar(obj.optBoolean(KEY_HOME_SHOW_SEARCH, true))
        if (obj.has(KEY_HOME_SHOW_SHORTCUTS)) updateHomeShowShortcuts(obj.optBoolean(KEY_HOME_SHOW_SHORTCUTS, true))
        obj.optString(KEY_HOME_BG_STYLE).takeIf { it.isNotBlank() }?.let {
            runCatching { updateHomeBackgroundStyle(HomeBackgroundStyle.valueOf(it)) }
        }
        if (obj.has(KEY_HOME_WALLPAPER_DIM)) updateHomeWallpaperDim(obj.optDouble(KEY_HOME_WALLPAPER_DIM, 0.35).toFloat())
        if (obj.has(KEY_HOME_WALLPAPER_BLUR)) updateHomeWallpaperBlurDp(obj.optDouble(KEY_HOME_WALLPAPER_BLUR, 0.0).toFloat())
        obj.optString(KEY_SHORTCUTS_MODE).takeIf { it.isNotBlank() }?.let {
            runCatching { updateShortcutsDisplayMode(ShortcutsDisplayMode.valueOf(it)) }
        }
        obj.optString(KEY_SHORTCUTS_POSITION).takeIf { it.isNotBlank() }?.let {
            runCatching { updateShortcutsPosition(ShortcutsPosition.valueOf(it)) }
        }
        if (obj.has(KEY_SHORTCUTS_BIAS)) updateShortcutsVerticalBias(obj.optDouble(KEY_SHORTCUTS_BIAS, 0.45).toFloat())
        if (obj.has(KEY_AD_BLOCKER)) updateAdBlockerEnabled(obj.optBoolean(KEY_AD_BLOCKER, true))
        val rawLevel = obj.optString(KEY_AD_BLOCK_LEVEL).takeIf { it.isNotBlank() }
            ?: obj.optString(KEY_UBO_LEVEL).takeIf { it.isNotBlank() }
        if (rawLevel != null) {
            updateAdBlockLevel(AdBlockLevel.fromStored(rawLevel))
        }
        obj.optJSONArray(KEY_WHITELIST)?.let { arr ->
            whitelistedSites.clear()
            for (i in 0 until arr.length()) {
                val h = arr.optString(i).trim()
                if (h.isNotEmpty()) whitelistedSites.add(h)
            }
            saveWhitelist()
        }
        if (obj.has(KEY_HTTPS_ONLY)) updateHttpsOnlyMode(obj.optBoolean(KEY_HTTPS_ONLY, true))
        if (obj.has(KEY_BLOCK_THIRD_PARTY_COOKIES)) updateBlockThirdPartyCookies(obj.optBoolean(KEY_BLOCK_THIRD_PARTY_COOKIES, true))
        if (obj.has(KEY_SEND_DNT)) updateSendDoNotTrack(obj.optBoolean(KEY_SEND_DNT, true))
        if (obj.has(KEY_CLEAR_ON_EXIT)) updateClearDataOnExit(obj.optBoolean(KEY_CLEAR_ON_EXIT, false))
        if (obj.has(KEY_BLOCK_IMAGES)) updateBlockImagesMode(obj.optBoolean(KEY_BLOCK_IMAGES, false))
        if (obj.has(KEY_WEB_DARKENING)) updateWebDarkeningEnabled(obj.optBoolean(KEY_WEB_DARKENING, true))
        if (obj.has(KEY_WEB_TEXT_ZOOM)) updateWebTextZoom(obj.optInt(KEY_WEB_TEXT_ZOOM, 100))
        if (obj.has(KEY_JS_ENABLED)) updateJavaScriptEnabled(obj.optBoolean(KEY_JS_ENABLED, true))
        if (obj.has(KEY_BLOCK_POPUPS)) updateBlockPopups(obj.optBoolean(KEY_BLOCK_POPUPS, true))
        obj.optString(KEY_READER_THEME).takeIf { it.isNotBlank() }?.let {
            runCatching { updateReaderTheme(ReaderTheme.valueOf(it)) }
        }
        if (obj.has(KEY_READER_FONT_SIZE)) updateReaderFontSizeSp(obj.optDouble(KEY_READER_FONT_SIZE, 18.0).toFloat())
        obj.optString(KEY_TAB_LAYOUT).takeIf { it.isNotBlank() }?.let {
            runCatching { updateTabSwitcherLayout(TabSwitcherLayout.valueOf(it)) }
        }
        if (obj.has(KEY_DEV_MODE)) updateDeveloperMode(obj.optBoolean(KEY_DEV_MODE, false))
        if (obj.has(KEY_PREVIEW_FEATURES)) updatePreviewFeaturesEnabled(obj.optBoolean(KEY_PREVIEW_FEATURES, false))
        obj.optString(KEY_UPDATE_CHANNEL).takeIf { it.isNotBlank() }?.let {
            runCatching { updateUpdateChannel(UpdateChannel.valueOf(it)) }
        }
        if (obj.has(KEY_AUTO_CHECK_UPDATES)) updateAutoCheckUpdates(obj.optBoolean(KEY_AUTO_CHECK_UPDATES, true))
        obj.optJSONArray(KEY_SHORTCUTS)?.let { arr ->
            prefs.edit().putString(KEY_SHORTCUTS, arr.toString()).apply()
            shortcuts.clear()
            shortcuts.addAll(loadShortcuts())
        }
        obj.optJSONArray(KEY_PLAYGROUND_ITEMS)?.let { arr ->
            prefs.edit().putString(KEY_PLAYGROUND_ITEMS, arr.toString()).apply()
            playgroundItems.clear()
            playgroundItems.addAll(loadPlaygroundItems())
        }
        return true
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull() ?: uri.lastPathSegment
    }

    private inline fun <reified T : Enum<T>> readEnum(key: String, default: T): T {
        val raw = prefs.getString(key, null) ?: return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }

    private fun loadWhitelist(): List<String> {
        val raw = prefs.getString(KEY_WHITELIST, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveWhitelist() {
        prefs.edit().putString(KEY_WHITELIST, JSONArray(whitelistedSites).toString()).apply()
    }

    private fun loadShortcuts(): List<QuickShortcut> {
        val raw = prefs.getString(KEY_SHORTCUTS, null) ?: return defaultShortcuts()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    if (title.isNotBlank() && url.isNotBlank()) {
                        add(
                            QuickShortcut(
                                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                title = title,
                                url = url
                            )
                        )
                    }
                }
            }.ifEmpty { defaultShortcuts() }
        }.getOrElse { defaultShortcuts() }
    }

    private fun shortcutsToJsonArray(): JSONArray {
        val array = JSONArray()
        shortcuts.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                }
            )
        }
        return array
    }

    private fun saveShortcuts() {
        prefs.edit().putString(KEY_SHORTCUTS, shortcutsToJsonArray().toString()).apply()
    }

    private fun loadPlaygroundItems(): List<PlaygroundItem> {
        val raw = prefs.getString(KEY_PLAYGROUND_ITEMS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val typeName = obj.optString("type")
                    val type = runCatching { PlaygroundItemType.valueOf(typeName) }.getOrNull()
                        ?: continue
                    val imagePath = obj.optString("imagePath").takeIf { it.isNotBlank() }
                    if (type == PlaygroundItemType.STICKER && (imagePath == null || !File(imagePath).exists())) {
                        continue
                    }
                    add(
                        PlaygroundItem(
                            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                            type = type,
                            xFraction = obj.optDouble("xFraction", 0.5).toFloat().coerceIn(0.04f, 0.96f),
                            yFraction = obj.optDouble("yFraction", 0.25).toFloat().coerceIn(0.04f, 0.92f),
                            scale = obj.optDouble("scale", 1.0).toFloat().coerceIn(0.30f, 2.50f),
                            rotation = obj.optDouble("rotation", 0.0).toFloat().coerceIn(-180f, 180f),
                            alpha = obj.optDouble("alpha", 1.0).toFloat().coerceIn(0.20f, 1.0f),
                            text = obj.optString("text"),
                            colorArgb = obj.optLong("colorArgb", 0L),
                            imagePath = imagePath,
                            hasPillBackground = obj.optBoolean("hasPillBackground", false),
                            useCustomFont = obj.optBoolean("useCustomFont", true),
                            showDate = obj.optBoolean("showDate", true),
                            is24Hour = obj.optBoolean("is24Hour", true),
                            flippedHorizontally = obj.optBoolean("flippedHorizontally", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun playgroundToJsonArray(): JSONArray {
        val array = JSONArray()
        playgroundItems.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("type", item.type.name)
                    put("xFraction", item.xFraction.toDouble())
                    put("yFraction", item.yFraction.toDouble())
                    put("scale", item.scale.toDouble())
                    put("rotation", item.rotation.toDouble())
                    put("alpha", item.alpha.toDouble())
                    put("text", item.text)
                    put("colorArgb", item.colorArgb)
                    put("imagePath", item.imagePath ?: "")
                    put("hasPillBackground", item.hasPillBackground)
                    put("useCustomFont", item.useCustomFont)
                    put("showDate", item.showDate)
                    put("is24Hour", item.is24Hour)
                    put("flippedHorizontally", item.flippedHorizontally)
                }
            )
        }
        return array
    }

    private fun savePlaygroundItems() {
        prefs.edit().putString(KEY_PLAYGROUND_ITEMS, playgroundToJsonArray().toString()).apply()
    }

    private fun defaultShortcuts(): List<QuickShortcut> = listOf(
        QuickShortcut(title = "YouTube", url = "https://m.youtube.com"),
        QuickShortcut(title = "Wikipedia", url = "https://en.wikipedia.org"),
        QuickShortcut(title = "GitHub", url = "https://github.com"),
        QuickShortcut(title = "Reddit", url = "https://www.reddit.com"),
        QuickShortcut(title = "DuckDuckGo", url = "https://duckduckgo.com"),
        QuickShortcut(title = "News", url = "https://news.ycombinator.com")
    )

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLORS = "dynamic_colors"
        private const val KEY_BLUR_RADIUS = "blur_radius_dp"
        private const val KEY_GLASS_OPACITY = "glass_opacity"
        private const val KEY_TOP_FADE = "top_fade_intensity"
        private const val KEY_CUSTOM_FONT_PATH = "custom_font_path"
        private const val KEY_CUSTOM_FONT_NAME = "custom_font_name"
        private const val KEY_APP_ICON = "app_icon_style"
        private const val KEY_NAV_STYLE = "nav_bar_style"
        private const val KEY_NAV_POSITION = "nav_bar_position"
        private const val KEY_TOOLBAR_BEHAVIOR = "toolbar_behavior"
        private const val KEY_CHAMELEON_TOP = "chameleon_top_bar"
        private const val KEY_PULL_TO_REFRESH = "pull_to_refresh"
        private const val KEY_SWIPE_BAR_TABS = "swipe_bar_tabs"
        private const val KEY_SEARCH_ENGINE = "search_engine"
        private const val KEY_SEARCH_SUGGESTIONS = "search_suggestions"
        private const val KEY_RESTORE_TABS = "restore_tabs"
        private const val KEY_OPEN_IN_BG = "open_links_in_bg"
        private const val KEY_CLOSE_TAB_FOCUS = "close_tab_focus"
        private const val KEY_UA_PROFILE = "ua_profile"
        private const val KEY_CUSTOM_UA = "custom_ua"
        private const val KEY_EXTERNAL_DOWNLOADS = "external_downloads"
        private const val KEY_SAVED_SESSION = "saved_tabs_session"
        private const val KEY_START_PAGE_MODE = "start_page_mode"
        private const val KEY_CUSTOM_HOME_URL = "custom_home_url"
        private const val KEY_HOME_SHOW_GREETING = "home_show_greeting"
        private const val KEY_HOME_SHOW_SEARCH = "home_show_search"
        private const val KEY_HOME_SHOW_SHORTCUTS = "home_show_shortcuts"
        private const val KEY_HOME_BG_STYLE = "home_bg_style"
        private const val KEY_HOME_WALLPAPER_PATH = "home_wallpaper_path"
        private const val KEY_HOME_WALLPAPER_DIM = "home_wallpaper_dim"
        private const val KEY_HOME_WALLPAPER_BLUR = "home_wallpaper_blur"
        private const val KEY_SHORTCUTS_MODE = "shortcuts_display_mode"
        private const val KEY_SHORTCUTS_POSITION = "shortcuts_position"
        private const val KEY_SHORTCUTS_BIAS = "shortcuts_vertical_bias"
        private const val KEY_SHORTCUTS = "home_shortcuts"
        private const val KEY_PLAYGROUND_ITEMS = "playground_items"
        private const val KEY_AD_BLOCKER = "ad_blocker"
        private const val KEY_AD_BLOCK_LEVEL = "ad_block_level"
        private const val KEY_UBO_LEVEL = "ubo_filter_level"
        private const val KEY_WHITELIST = "ubo_whitelisted_sites"
        private const val KEY_TOTAL_BLOCKED = "total_blocked"
        private const val KEY_HTTPS_ONLY = "https_only"
        private const val KEY_BLOCK_THIRD_PARTY_COOKIES = "block_third_party_cookies"
        private const val KEY_SEND_DNT = "send_dnt"
        private const val KEY_CLEAR_ON_EXIT = "clear_on_exit"
        private const val KEY_BLOCK_IMAGES = "block_images_mode"
        private const val KEY_WEB_DARKENING = "web_darkening"
        private const val KEY_WEB_TEXT_ZOOM = "web_text_zoom"
        private const val KEY_JS_ENABLED = "js_enabled"
        private const val KEY_BLOCK_POPUPS = "block_popups"
        private const val KEY_READER_THEME = "reader_theme"
        private const val KEY_READER_FONT_SIZE = "reader_font_size"
        private const val KEY_TAB_LAYOUT = "tab_layout"
        private const val KEY_DEV_MODE = "developer_mode"
        private const val KEY_STYLE_MODE = "browser_style_mode"
        private const val KEY_BLUMA_ACCENT = "bluma_accent_style"
        private const val KEY_SAFERI_EFFECT = "saferi_effect_mode"
        private const val KEY_SAFERI_PRIVACY_REPORT = "saferi_privacy_report"
        private const val KEY_STYLE_ONBOARDING = "style_onboarding_completed"
        private const val KEY_COLOR_SOURCE = "color_source_mode"
        private const val KEY_CUSTOM_COLOR_ARGB = "custom_color_argb"
        private const val KEY_SNAP_PANTONE = "snap_to_pantone"
        private const val KEY_DOWNLOADS_VIEW = "downloads_view_mode"
        private const val KEY_PREVIEW_FEATURES = "preview_features_enabled"
        private const val KEY_UPDATE_CHANNEL = "update_channel"
        private const val KEY_AUTO_CHECK_UPDATES = "auto_check_updates"
        private const val KEY_NIGHTLY_STAMP = "installed_nightly_stamp"
        private const val KEY_BLUMA_HINT_DISMISSED = "bluma_gesture_hint_dismissed"
    }
}
