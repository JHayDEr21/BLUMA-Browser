package com.frostbrowser.app.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.frostbrowser.app.diagnostics.KiriLogger
import com.frostbrowser.app.settings.BrowserStyleMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Immutable
data class ThemePaletteTokens(
    val bgBase: Color,
    val surfaceGlass: Color,
    val surfaceElevated: Color,
    val surfaceTint: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val borderGlass: Color
)

@Immutable
data class ThemePackTokens(
    val id: String,
    val allowDynamicColors: Boolean,
    val defaultBlurRadiusDp: Float,
    val defaultGlassOpacity: Float,
    val cornerRadiusDp: Float,
    val dark: ThemePaletteTokens,
    val light: ThemePaletteTokens
)

@Immutable
data class BlumaFontBundle(
    val editorial: FontFamily = FontFamily.Serif,
    val ui: FontFamily = FontFamily.SansSerif,
    val control: FontFamily = FontFamily.SansSerif
)

val LocalBlumaFonts = compositionLocalOf { BlumaFontBundle() }
val LocalThemePackTokens = compositionLocalOf { ThemePackManager.builtInTokens(BrowserStyleMode.BLUMA_DESIGN) }
val LocalThemePackManager = compositionLocalOf<ThemePackManager?> { null }

/**
 * Downloads active theme JSON & font assets from GitHub on demand into filesDir/themes/<slug>/
 * and deletes unused theme folders immediately to keep disk usage & APK footprint minimal.
 */
@Stable
class ThemePackManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("bluma_theme_packs", Context.MODE_PRIVATE)
    private val themesRoot: File
        get() = File(appContext.filesDir, "themes").apply { mkdirs() }

    var activePack by mutableStateOf(builtInTokens(BrowserStyleMode.BLUMA_DESIGN))
        private set
    var fontBundle by mutableStateOf(BlumaFontBundle())
        private set
    var isSyncing by mutableStateOf(false)
        private set

    fun themeSlug(mode: BrowserStyleMode): String = when (mode) {
        BrowserStyleMode.BLUMA_DESIGN -> SLUG_BLUMA
        BrowserStyleMode.MATERIAL_CLASSIC -> SLUG_CLASSIC
        BrowserStyleMode.SAFERI_GLASS -> SLUG_SAFERI
    }

    fun activateTheme(mode: BrowserStyleMode, scope: CoroutineScope) {
        val slug = themeSlug(mode)
        cleanupUnusedThemes(slug)
        val cachedFile = File(File(themesRoot, slug), "$slug.json")
        if (cachedFile.exists() && cachedFile.length() > 0L) {
            val loaded = runCatching { parsePackJson(cachedFile.readText(), mode) }.getOrNull()
            activePack = loaded ?: builtInTokens(mode)
        } else {
            activePack = builtInTokens(mode)
        }
        fontBundle = loadFontsForSlug(slug)

        scope.launch {
            installAndPrune(mode)
        }
    }

    suspend fun installAndPrune(mode: BrowserStyleMode): Boolean {
        val slug = themeSlug(mode)
        cleanupUnusedThemes(slug)
        isSyncing = true
        val parsed: ThemePackTokens? = withContext(Dispatchers.IO) {
            runCatching {
                val manifestRaw = downloadText(MANIFEST_URL) ?: return@runCatching null
                val manifestObj = JSONObject(manifestRaw)
                val themeEntry = manifestObj.optJSONObject("themes")?.optJSONObject(slug)
                    ?: return@runCatching null
                val packFileName = themeEntry.optString("packFile").ifBlank { "$slug.json" }
                val packJsonRaw = downloadText("$THEMES_BASE_URL$packFileName") ?: return@runCatching null
                val parsedTokens = parsePackJson(packJsonRaw, mode) ?: return@runCatching null

                val destDir = File(themesRoot, slug).apply { mkdirs() }
                File(destDir, "$slug.json").writeText(packJsonRaw)

                val fontArray = themeEntry.optJSONArray("fonts")
                if (fontArray != null) {
                    for (i in 0 until fontArray.length()) {
                        val relPath = fontArray.optString(i).trim()
                        if (relPath.isEmpty()) continue
                        val fileName = relPath.substringAfterLast('/')
                        val fontDest = File(destDir, fileName)
                        if (!fontDest.exists() || fontDest.length() == 0L) {
                            downloadFile("$THEMES_BASE_URL$relPath", fontDest)
                        }
                    }
                }
                prefs.edit().remove(KEY_PENDING_SYNC_SLUG).apply()
                parsedTokens
            }.onFailure { err ->
                KiriLogger.log("ThemePackManager", "Deferred theme sync for '$slug' (using built-in fallback)", err)
            }.getOrNull()
        }

        if (parsed != null) {
            activePack = parsed
            fontBundle = loadFontsForSlug(slug)
            isSyncing = false
            return true
        } else {
            prefs.edit().putString(KEY_PENDING_SYNC_SLUG, slug).apply()
            isSyncing = false
            return false
        }
    }

    suspend fun syncPendingIfNeeded(currentMode: BrowserStyleMode) {
        val currentSlug = themeSlug(currentMode)
        val pending = prefs.getString(KEY_PENDING_SYNC_SLUG, null)
        val missingPack = !File(File(themesRoot, currentSlug), "$currentSlug.json").exists()
        if (pending == currentSlug || missingPack) {
            installAndPrune(currentMode)
        }
    }

    fun cleanupUnusedThemes(keepSlug: String) {
        runCatching {
            themesRoot.listFiles()?.forEach { child ->
                if (child.name != keepSlug) {
                    child.deleteRecursively()
                }
            }
        }
    }

    private fun loadFontsForSlug(slug: String): BlumaFontBundle {
        if (slug != SLUG_BLUMA) return BlumaFontBundle(FontFamily.SansSerif, FontFamily.SansSerif, FontFamily.SansSerif)
        val dir = File(themesRoot, slug)
        val nrFile = File(dir, "Newsreader.ttf").takeIf { it.exists() && it.length() > 0L }
        val nrItalicFile = File(dir, "Newsreader-Italic.ttf").takeIf { it.exists() && it.length() > 0L }
        val interFile = File(dir, "Inter.ttf").takeIf { it.exists() && it.length() > 0L }
        val plusFile = File(dir, "PlusJakartaSans.ttf").takeIf { it.exists() && it.length() > 0L }

        val editorialFamily = if (nrFile != null) {
            runCatching {
                val list = buildList {
                    add(Font(nrFile, FontWeight.Normal))
                    add(Font(nrFile, FontWeight.Medium))
                    add(Font(nrFile, FontWeight.SemiBold))
                    if (nrItalicFile != null) add(Font(nrItalicFile, FontWeight.Normal, FontStyle.Italic))
                }
                FontFamily(list)
            }.getOrDefault(FontFamily.Serif)
        } else {
            FontFamily.Serif
        }

        val uiFamily = if (interFile != null) {
            runCatching {
                FontFamily(Font(interFile, FontWeight.Normal), Font(interFile, FontWeight.SemiBold))
            }.getOrDefault(FontFamily.SansSerif)
        } else {
            FontFamily.SansSerif
        }

        val controlFamily = if (plusFile != null) {
            runCatching {
                FontFamily(Font(plusFile, FontWeight.Medium), Font(plusFile, FontWeight.SemiBold))
            }.getOrDefault(FontFamily.SansSerif)
        } else {
            FontFamily.SansSerif
        }

        return BlumaFontBundle(editorial = editorialFamily, ui = uiFamily, control = controlFamily)
    }

    private fun downloadText(rawUrl: String): String? {
        return runCatching {
            val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7_000
                readTimeout = 12_000
                instanceFollowRedirects = true
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
            }
            try {
                if (conn.responseCode != 200) return@runCatching null
                conn.inputStream.bufferedReader().readText()
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun downloadFile(rawUrl: String, dest: File): Boolean {
        val temp = File(dest.parentFile, "${dest.name}.tmp")
        val ok = runCatching {
            val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 20_000
                instanceFollowRedirects = true
            }
            try {
                if (conn.responseCode != 200) return@runCatching false
                conn.inputStream.use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
                true
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(false)
        if (ok && temp.exists() && temp.length() > 0L) {
            temp.copyTo(dest, overwrite = true)
            temp.delete()
            return true
        }
        temp.delete()
        return false
    }

    private fun parsePackJson(raw: String, fallbackMode: BrowserStyleMode): ThemePackTokens? {
        return runCatching {
            val obj = JSONObject(raw)
            val fallback = builtInTokens(fallbackMode)
            val darkObj = obj.optJSONObject("dark")
            val lightObj = obj.optJSONObject("light")
            ThemePackTokens(
                id = obj.optString("id").ifBlank { fallback.id },
                allowDynamicColors = obj.optBoolean("allowDynamicColors", fallback.allowDynamicColors),
                defaultBlurRadiusDp = obj.optDouble("blurRadiusDp", fallback.defaultBlurRadiusDp.toDouble()).toFloat(),
                defaultGlassOpacity = obj.optDouble("glassOpacity", fallback.defaultGlassOpacity.toDouble()).toFloat(),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", fallback.cornerRadiusDp.toDouble()).toFloat(),
                dark = parsePalette(darkObj, fallback.dark),
                light = parsePalette(lightObj, fallback.light)
            )
        }.getOrNull()
    }

    private fun parsePalette(obj: JSONObject?, fallback: ThemePaletteTokens): ThemePaletteTokens {
        if (obj == null) return fallback
        return ThemePaletteTokens(
            bgBase = parseHex(obj.optString("bgBase"), fallback.bgBase),
            surfaceGlass = parseHex(obj.optString("surfaceGlass"), fallback.surfaceGlass),
            surfaceElevated = parseHex(obj.optString("surfaceElevated"), fallback.surfaceElevated),
            surfaceTint = parseHex(obj.optString("surfaceTint"), fallback.surfaceTint),
            accentPrimary = parseHex(obj.optString("accentPrimary"), fallback.accentPrimary),
            accentSecondary = parseHex(obj.optString("accentSecondary"), fallback.accentSecondary),
            textPrimary = parseHex(obj.optString("textPrimary"), fallback.textPrimary),
            textSecondary = parseHex(obj.optString("textSecondary"), fallback.textSecondary),
            borderGlass = parseHex(obj.optString("borderGlass"), fallback.borderGlass)
        )
    }

    private fun parseHex(raw: String, fallback: Color): Color {
        val hex = raw.trim().removePrefix("#")
        if (hex.isEmpty()) return fallback
        return runCatching {
            val value = when (hex.length) {
                6 -> (0xFF000000L or hex.toLong(16)).toInt()
                8 -> hex.toLong(16).toInt()
                else -> return fallback
            }
            Color(value)
        }.getOrDefault(fallback)
    }

    companion object {
        private const val SLUG_BLUMA = "bluma"
        private const val SLUG_CLASSIC = "material_classic"
        private const val SLUG_SAFERI = "saferi"
        private const val KEY_PENDING_SYNC_SLUG = "pending_sync_slug"
        private const val THEMES_BASE_URL =
            "https://raw.githubusercontent.com/JHayDEr21/KIRI-Browser/main/themes/"
        private const val MANIFEST_URL = "${THEMES_BASE_URL}manifest.json"

        fun builtInTokens(mode: BrowserStyleMode): ThemePackTokens = when (mode) {
            BrowserStyleMode.BLUMA_DESIGN -> ThemePackTokens(
                id = SLUG_BLUMA,
                allowDynamicColors = true,
                defaultBlurRadiusDp = 22f,
                defaultGlassOpacity = 0.78f,
                cornerRadiusDp = 24f,
                dark = ThemePaletteTokens(
                    bgBase = Color(0xFF000000),
                    surfaceGlass = Color(0xC7161210),
                    surfaceElevated = Color(0xE6221B18),
                    surfaceTint = Color(0x1FD97757),
                    accentPrimary = Color(0xFFD97757),
                    accentSecondary = Color(0xFFE8A87C),
                    textPrimary = Color(0xFFF4F1EA),
                    textSecondary = Color(0xFFA69E95),
                    borderGlass = Color(0x24E8A87C)
                ),
                light = ThemePaletteTokens(
                    bgBase = Color(0xFFF5F3EE),
                    surfaceGlass = Color(0xD1FAF9F5),
                    surfaceElevated = Color(0xF2EAE6DD),
                    surfaceTint = Color(0x1FC15F3C),
                    accentPrimary = Color(0xFFC15F3C),
                    accentSecondary = Color(0xFFD97757),
                    textPrimary = Color(0xFF1C1B19),
                    textSecondary = Color(0xFF6B665E),
                    borderGlass = Color(0x141C1B19)
                )
            )
            BrowserStyleMode.MATERIAL_CLASSIC -> ThemePackTokens(
                id = SLUG_CLASSIC,
                allowDynamicColors = true,
                defaultBlurRadiusDp = 0f,
                defaultGlassOpacity = 1f,
                cornerRadiusDp = 18f,
                dark = ThemePaletteTokens(
                    bgBase = Color(0xFF121316),
                    surfaceGlass = Color(0xFF1E2025),
                    surfaceElevated = Color(0xFF282A30),
                    surfaceTint = Color(0x228AB4F8),
                    accentPrimary = Color(0xFF8AB4F8),
                    accentSecondary = Color(0xFFAECBFA),
                    textPrimary = Color(0xFFE8EAED),
                    textSecondary = Color(0xFF9AA0A6),
                    borderGlass = Color(0x339AA0A6)
                ),
                light = ThemePaletteTokens(
                    bgBase = Color(0xFFFFFFFF),
                    surfaceGlass = Color(0xFFF1F3F4),
                    surfaceElevated = Color(0xFFFFFFFF),
                    surfaceTint = Color(0x1A1A73E8),
                    accentPrimary = Color(0xFF1A73E8),
                    accentSecondary = Color(0xFF4285F4),
                    textPrimary = Color(0xFF202124),
                    textSecondary = Color(0xFF5F6368),
                    borderGlass = Color(0x265F6368)
                )
            )
            BrowserStyleMode.SAFERI_GLASS -> ThemePackTokens(
                id = SLUG_SAFERI,
                allowDynamicColors = false,
                defaultBlurRadiusDp = 26f,
                defaultGlassOpacity = 0.80f,
                cornerRadiusDp = 26f,
                dark = ThemePaletteTokens(
                    bgBase = Color(0xFF0A0A0C),
                    surfaceGlass = Color(0xCC1C1C1E),
                    surfaceElevated = Color(0xE62C2C2E),
                    surfaceTint = Color(0x240A84FF),
                    accentPrimary = Color(0xFF0A84FF),
                    accentSecondary = Color(0xFF64D2FF),
                    textPrimary = Color(0xFFFFFFFF),
                    textSecondary = Color(0xFFAEAEB2),
                    borderGlass = Color(0x40FFFFFF)
                ),
                light = ThemePaletteTokens(
                    bgBase = Color(0xFFF2F2F7),
                    surfaceGlass = Color(0xD6FFFFFF),
                    surfaceElevated = Color(0xF2FFFFFF),
                    surfaceTint = Color(0x1F007AFF),
                    accentPrimary = Color(0xFF007AFF),
                    accentSecondary = Color(0xFF5AC8FA),
                    textPrimary = Color(0xFF000000),
                    textSecondary = Color(0xFF6C6C70),
                    borderGlass = Color(0x55FFFFFF)
                )
            )
        }
    }
}
