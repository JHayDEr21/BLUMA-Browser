package com.frostbrowser.app.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class AppThemeMode(val label: String) {
    SYSTEM("Seguir sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

enum class FrostIntensity(
    val label: String,
    val blurRadius: Dp,
    val surfaceAlpha: Float,
    val menuAlpha: Float
) {
    SUBTLE("Sutil", 12.dp, 0.62f, 0.70f),
    BALANCED("Equilibrado", 20.dp, 0.74f, 0.78f),
    INTENSE("Intenso", 28.dp, 0.86f, 0.88f)
}

enum class ToolbarBehavior(val label: String) {
    FIXED("Fija"),
    HIDE_ON_SCROLL("Ocultar al hacer scroll")
}

enum class SearchEngine(val label: String, val searchUrlTemplate: String) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    GOOGLE("Google", "https://www.google.com/search?q=%s"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=%s"),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?query=%s"),
    ECOSIA("Ecosia", "https://www.ecosia.org/search?q=%s")
}

enum class StartPageMode(val label: String) {
    FROST_HOME("Inicio Frost (nativo)"),
    CUSTOM_URL("URL personalizada")
}

enum class HomeBackgroundStyle(val label: String) {
    DYNAMIC_GRADIENT("Degradado Material You"),
    MINIMAL("Minimalista")
}

enum class TabSwitcherLayout(val label: String) {
    GRID("Cuadrícula"),
    LIST("Lista compacta")
}

@Immutable
data class QuickShortcut(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String
)

/**
 * Almacenamiento reactivo y ligero de preferencias mediante SharedPreferences nativo.
 */
@Stable
class BrowserSettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("frost_settings", Context.MODE_PRIVATE)

    // Apariencia y Cristal
    var themeMode by mutableStateOf(
        readEnum(KEY_THEME_MODE, AppThemeMode.SYSTEM)
    )
        private set

    var dynamicColors by mutableStateOf(
        prefs.getBoolean(KEY_DYNAMIC_COLORS, true)
    )
        private set

    var frostIntensity by mutableStateOf(
        readEnum(KEY_FROST_INTENSITY, FrostIntensity.BALANCED)
    )
        private set

    var toolbarBehavior by mutableStateOf(
        readEnum(KEY_TOOLBAR_BEHAVIOR, ToolbarBehavior.HIDE_ON_SCROLL)
    )
        private set

    // Inicio y Busqueda
    var searchEngine by mutableStateOf(
        readEnum(KEY_SEARCH_ENGINE, SearchEngine.DUCKDUCKGO)
    )
        private set

    var startPageMode by mutableStateOf(
        readEnum(KEY_START_PAGE_MODE, StartPageMode.FROST_HOME)
    )
        private set

    var customHomeUrl by mutableStateOf(
        prefs.getString(KEY_CUSTOM_HOME_URL, "https://duckduckgo.com") ?: "https://duckduckgo.com"
    )
        private set

    var homeShowGreeting by mutableStateOf(
        prefs.getBoolean(KEY_HOME_SHOW_GREETING, true)
    )
        private set

    var homeShowSearchBar by mutableStateOf(
        prefs.getBoolean(KEY_HOME_SHOW_SEARCH, true)
    )
        private set

    var homeShowShortcuts by mutableStateOf(
        prefs.getBoolean(KEY_HOME_SHOW_SHORTCUTS, true)
    )
        private set

    var homeBackgroundStyle by mutableStateOf(
        readEnum(KEY_HOME_BG_STYLE, HomeBackgroundStyle.DYNAMIC_GRADIENT)
    )
        private set

    val shortcuts = mutableStateListOf<QuickShortcut>().apply {
        addAll(loadShortcuts())
    }

    // Privacidad y Escudos
    var adBlockerEnabled by mutableStateOf(
        prefs.getBoolean(KEY_AD_BLOCKER, true)
    )
        private set

    var totalBlockedCount by mutableIntStateOf(
        prefs.getInt(KEY_TOTAL_BLOCKED, 0)
    )
        private set

    var httpsOnlyMode by mutableStateOf(
        prefs.getBoolean(KEY_HTTPS_ONLY, true)
    )
        private set

    var blockThirdPartyCookies by mutableStateOf(
        prefs.getBoolean(KEY_BLOCK_THIRD_PARTY_COOKIES, true)
    )
        private set

    var sendDoNotTrack by mutableStateOf(
        prefs.getBoolean(KEY_SEND_DNT, true)
    )
        private set

    var clearDataOnExit by mutableStateOf(
        prefs.getBoolean(KEY_CLEAR_ON_EXIT, false)
    )
        private set

    // Web y Accesibilidad
    var webDarkeningEnabled by mutableStateOf(
        prefs.getBoolean(KEY_WEB_DARKENING, true)
    )
        private set

    var webTextZoom by mutableIntStateOf(
        prefs.getInt(KEY_WEB_TEXT_ZOOM, 100).coerceIn(75, 150)
    )
        private set

    var javaScriptEnabled by mutableStateOf(
        prefs.getBoolean(KEY_JS_ENABLED, true)
    )
        private set

    var blockPopups by mutableStateOf(
        prefs.getBoolean(KEY_BLOCK_POPUPS, true)
    )
        private set

    // Gestor de pestanas
    var tabSwitcherLayout by mutableStateOf(
        readEnum(KEY_TAB_LAYOUT, TabSwitcherLayout.GRID)
    )
        private set

    fun updateThemeMode(value: AppThemeMode) {
        themeMode = value
        prefs.edit().putString(KEY_THEME_MODE, value.name).apply()
    }

    fun updateDynamicColors(value: Boolean) {
        dynamicColors = value
        prefs.edit().putBoolean(KEY_DYNAMIC_COLORS, value).apply()
    }

    fun updateFrostIntensity(value: FrostIntensity) {
        frostIntensity = value
        prefs.edit().putString(KEY_FROST_INTENSITY, value.name).apply()
    }

    fun updateToolbarBehavior(value: ToolbarBehavior) {
        toolbarBehavior = value
        prefs.edit().putString(KEY_TOOLBAR_BEHAVIOR, value.name).apply()
    }

    fun updateSearchEngine(value: SearchEngine) {
        searchEngine = value
        prefs.edit().putString(KEY_SEARCH_ENGINE, value.name).apply()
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

    fun updateAdBlockerEnabled(value: Boolean) {
        adBlockerEnabled = value
        prefs.edit().putBoolean(KEY_AD_BLOCKER, value).apply()
    }

    fun incrementTotalBlockedCount() {
        totalBlockedCount += 1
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

    fun updateTabSwitcherLayout(value: TabSwitcherLayout) {
        tabSwitcherLayout = value
        prefs.edit().putString(KEY_TAB_LAYOUT, value.name).apply()
    }

    private inline fun <reified T : Enum<T>> readEnum(key: String, default: T): T {
        val raw = prefs.getString(key, null) ?: return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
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

    private fun saveShortcuts() {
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
        prefs.edit().putString(KEY_SHORTCUTS, array.toString()).apply()
    }

    private fun defaultShortcuts(): List<QuickShortcut> = listOf(
        QuickShortcut(title = "YouTube", url = "https://m.youtube.com"),
        QuickShortcut(title = "Wikipedia", url = "https://es.wikipedia.org"),
        QuickShortcut(title = "GitHub", url = "https://github.com"),
        QuickShortcut(title = "Reddit", url = "https://www.reddit.com"),
        QuickShortcut(title = "DuckDuckGo", url = "https://duckduckgo.com"),
        QuickShortcut(title = "News", url = "https://news.ycombinator.com")
    )

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLORS = "dynamic_colors"
        private const val KEY_FROST_INTENSITY = "frost_intensity"
        private const val KEY_TOOLBAR_BEHAVIOR = "toolbar_behavior"
        private const val KEY_SEARCH_ENGINE = "search_engine"
        private const val KEY_START_PAGE_MODE = "start_page_mode"
        private const val KEY_CUSTOM_HOME_URL = "custom_home_url"
        private const val KEY_HOME_SHOW_GREETING = "home_show_greeting"
        private const val KEY_HOME_SHOW_SEARCH = "home_show_search"
        private const val KEY_HOME_SHOW_SHORTCUTS = "home_show_shortcuts"
        private const val KEY_HOME_BG_STYLE = "home_bg_style"
        private const val KEY_SHORTCUTS = "home_shortcuts"
        private const val KEY_AD_BLOCKER = "ad_blocker"
        private const val KEY_TOTAL_BLOCKED = "total_blocked"
        private const val KEY_HTTPS_ONLY = "https_only"
        private const val KEY_BLOCK_THIRD_PARTY_COOKIES = "block_third_party_cookies"
        private const val KEY_SEND_DNT = "send_dnt"
        private const val KEY_CLEAR_ON_EXIT = "clear_on_exit"
        private const val KEY_WEB_DARKENING = "web_darkening"
        private const val KEY_WEB_TEXT_ZOOM = "web_text_zoom"
        private const val KEY_JS_ENABLED = "js_enabled"
        private const val KEY_BLOCK_POPUPS = "block_popups"
        private const val KEY_TAB_LAYOUT = "tab_layout"
    }
}
