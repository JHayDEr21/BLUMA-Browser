package com.frostbrowser.app.adblock

import android.content.Context
import android.net.Uri
import android.webkit.WebResourceResponse
import com.frostbrowser.app.diagnostics.KiriLogger
import com.frostbrowser.app.settings.AdBlockLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

/**
 * uBlock Origin Lite inspired filtering engine:
 * - O(1) HashSet domain matching
 * - Static filter list cache in filesDir/filters/
 * - Three filter levels (Basic, Balanced, Strict + cosmetic CSS)
 * - Per-site whitelist support
 */
object UBOLiteEngine {

    private val builtInDomains: HashSet<String> = hashSetOf(
        "doubleclick.net",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "tpc.googlesyndication.com",
        "googleadservices.com",
        "www.googleadservices.com",
        "googletagmanager.com",
        "www.googletagmanager.com",
        "google-analytics.com",
        "www.google-analytics.com",
        "ssl.google-analytics.com",
        "ads.google.com",
        "adclick.g.doubleclick.net",
        "pubads.g.doubleclick.net",
        "securepubads.g.doubleclick.net",
        "stats.g.doubleclick.net",
        "connect.facebook.net",
        "an.facebook.com",
        "pixel.facebook.com",
        "ads.youtube.com",
        "ad.doubleclick.net",
        "amazon-adsystem.com",
        "aax.amazon-adsystem.com",
        "c.amazon-adsystem.com",
        "adnxs.com",
        "ib.adnxs.com",
        "criteo.com",
        "static.criteo.net",
        "bidder.criteo.com",
        "taboola.com",
        "cdn.taboola.com",
        "trc.taboola.com",
        "outbrain.com",
        "widgets.outbrain.com",
        "scorecardresearch.com",
        "sb.scorecardresearch.com",
        "quantserve.com",
        "pixel.quantserve.com",
        "rubiconproject.com",
        "fastlane.rubiconproject.com",
        "pubmatic.com",
        "ads.pubmatic.com",
        "openx.net",
        "us-u.openx.net",
        "casalemedia.com",
        "applovin.com",
        "d.applovin.com",
        "adcolony.com",
        "unityads.unity3d.com",
        "mopub.com",
        "ads.mopub.com",
        "chartboost.com",
        "vungle.com",
        "inmobi.com",
        "ads.inmobi.com",
        "flurry.com",
        "data.flurry.com",
        "branch.io",
        "api2.branch.io",
        "appsflyer.com",
        "adjust.com",
        "app.adjust.com",
        "mixpanel.com",
        "api.mixpanel.com",
        "amplitude.com",
        "api.amplitude.com",
        "segment.io",
        "api.segment.io",
        "cdn.segment.com",
        "hotjar.com",
        "static.hotjar.com",
        "clarity.ms",
        "www.clarity.ms",
        "mc.yandex.ru",
        "an.yandex.ru",
        "ads.twitter.com",
        "analytics.twitter.com",
        "ads-api.twitter.com",
        "ads.tiktok.com",
        "analytics.tiktok.com",
        "ads.pinterest.com",
        "ct.pinterest.com",
        "ads.linkedin.com",
        "px.ads.linkedin.com",
        "bat.bing.com",
        "adform.net",
        "track.adform.net",
        "mediavine.com",
        "scripts.mediavine.com",
        "mgid.com",
        "jsc.mgid.com",
        "revcontent.com",
        "trends.revcontent.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "exoclick.com",
        "syndication.exoclick.com",
        "zedo.com",
        "serving-sys.com",
        "bs.serving-sys.com",
        "smartadserver.com",
        "teads.tv",
        "a.teads.tv",
        "bidswitch.net",
        "demdex.net",
        "omtrdc.net",
        "krxd.net",
        "bluekai.com",
        "rlcdn.com",
        "sharethrough.com",
        "triplelift.com",
        "indexww.com",
        "33across.com",
        "advertising.com",
        "yieldmo.com",
        "zemanta.com",
        "moatads.com",
        "z.moatads.com",
        "doubleverify.com",
        "cdn.doubleverify.com",
        "adsafeprotected.com",
        "sentry.io",
        "bugsnag.com",
        "newrelic.com",
        "bam.nr-data.net",
        "cookielaw.org",
        "cdn.cookielaw.org",
        "onetrust.com",
        "consensu.org"
    )

    private val dynamicDomains: MutableSet<String> = Collections.newSetFromMap(ConcurrentHashMap())

    @Volatile
    private var initialized = false

    private val heavyAdDomains: HashSet<String> = hashSetOf(
        "doubleclick.net",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "tpc.googlesyndication.com",
        "googleadservices.com",
        "adclick.g.doubleclick.net",
        "pubads.g.doubleclick.net",
        "securepubads.g.doubleclick.net",
        "ads.youtube.com",
        "ad.doubleclick.net",
        "amazon-adsystem.com",
        "adnxs.com",
        "criteo.com",
        "taboola.com",
        "outbrain.com",
        "mgid.com",
        "revcontent.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "exoclick.com",
        "zedo.com",
        "adform.net",
        "moatads.com"
    )

    private val lowIntrusivePatterns = listOf(
        "/popunder", "/popup_ad", "/pagead/js/adsbygoogle", "exoclick.com", "popads.net", "popcash.net"
    )

    private val balancedPathPatterns = listOf(
        "/pagead/", "/adsid/", "/adserver/", "/adservice/", "/banner_ads/",
        "/analytics.js", "/gtm.js", "/gtag/js", "/fbevents.js", "/pixel.",
        "doubleclick.net", "googlesyndication.com", "amazon-adsystem.com"
    )

    private val strictPathPatterns = listOf(
        "/telemetry", "/beacon", "/collect?", "/tr?", "/metrics/",
        "fingerprintjs", "cookie-consent", "cookiebot.com", "quantcast"
    )

    private val filterFeedUrls = listOf(
        "peterlowe.txt" to "https://pgl.yoyo.org/adservers/serverlist.php?hostformat=hosts&showintro=0&mimetype=plaintext",
        "stevenblack_ads.txt" to "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts"
    )

    fun initialize(context: Context) {
        if (initialized) return
        initialized = true
        loadCachedFilters(context.applicationContext)
    }

    fun cachedRuleCount(context: Context): Int {
        initialize(context)
        return dynamicDomains.size
    }

    fun isSiteWhitelisted(pageHost: String?, whitelist: Collection<String>): Boolean {
        if (whitelist.isEmpty()) return false
        val clean = pageHost?.lowercase()?.removePrefix("www.") ?: return false
        if (clean.isEmpty()) return false
        for (entry in whitelist) {
            val target = entry.lowercase().removePrefix("www.")
            if (clean == target || clean.endsWith(".$target")) return true
        }
        return false
    }

    /**
     * Fast O(1) host + parent-domain lookup against in-memory HashSets before evaluating
     * substring path rules.
     */
    fun isBlocked(
        url: String?,
        pageHost: String? = null,
        level: AdBlockLevel = AdBlockLevel.HIGH,
        whitelist: Collection<String> = emptyList(),
        requestHost: String? = null
    ): Boolean {
        if (url.isNullOrBlank()) return false
        if (isSiteWhitelisted(pageHost, whitelist)) return false

        val host = (requestHost ?: extractHostFast(url))?.lowercase() ?: return false
        if (host.isEmpty()) return false

        var candidate = host
        while (true) {
            if (level == AdBlockLevel.LOW) {
                if (heavyAdDomains.contains(candidate)) return true
            } else {
                if (builtInDomains.contains(candidate) || dynamicDomains.contains(candidate)) {
                    return true
                }
            }
            val dotIndex = candidate.indexOf('.')
            if (dotIndex < 0 || dotIndex + 1 >= candidate.length) {
                break
            }
            candidate = candidate.substring(dotIndex + 1)
        }

        val lowerUrl = url.lowercase()
        if (level == AdBlockLevel.LOW) {
            return lowIntrusivePatterns.any { lowerUrl.contains(it) }
        }
        if (balancedPathPatterns.any { lowerUrl.contains(it) }) {
            return true
        }
        if (level == AdBlockLevel.HIGH && strictPathPatterns.any { lowerUrl.contains(it) }) {
            return true
        }
        return false
    }

    private fun extractHostFast(rawUrl: String): String? {
        val schemeIdx = rawUrl.indexOf("://")
        if (schemeIdx < 0) {
            return runCatching { Uri.parse(rawUrl).host }.getOrNull()
        }
        val hostStart = schemeIdx + 3
        if (hostStart >= rawUrl.length) return null
        var hostEnd = rawUrl.length
        for (i in hostStart until rawUrl.length) {
            when (rawUrl[i]) {
                '/', '?', '#', ':' -> {
                    hostEnd = i
                    break
                }
            }
        }
        if (hostEnd <= hostStart) return null
        val authority = rawUrl.substring(hostStart, hostEnd)
        val atIdx = authority.lastIndexOf('@')
        return if (atIdx >= 0 && atIdx + 1 < authority.length) {
            authority.substring(atIdx + 1)
        } else {
            authority
        }
    }

    fun cosmeticCssScript(level: AdBlockLevel): String? {
        if (level == AdBlockLevel.LOW) return null
        val baseSelectors = "[id^=\"google_ads\"],[id^=\"div-gpt-ad\"],.adsbygoogle,ins.adsbygoogle,[data-ad-slot],[data-ad-unit],.ad-banner,.ad-container,.sponsored-content"
        val strictSelectors = ",#onetrust-banner-sdk,#onetrust-consent-sdk,.qc-cmp2-container,.fc-consent-root,#CybotCookiebotDialog,[class*=\"cookie-banner\"],[id*=\"cookie-notice\"],[class*=\"consent-banner\"]"
        val css = if (level == AdBlockLevel.HIGH) {
            "$baseSelectors$strictSelectors{display:none!important;visibility:hidden!important;height:0!important;}"
        } else {
            "$baseSelectors{display:none!important;visibility:hidden!important;}"
        }
        return "(function(){try{if(document.getElementById('bluma-ubo-style'))return;var s=document.createElement('style');s.id='bluma-ubo-style';s.textContent='$css';(document.head||document.documentElement).appendChild(s);}catch(e){}})();"
    }

    suspend fun updateFilterLists(context: Context): Int = withContext(Dispatchers.IO) {
        val dir = File(context.applicationContext.filesDir, "filters").apply { mkdirs() }
        val collected = HashSet<String>(16_384)

        filterFeedUrls.forEach { (filename, feedUrl) ->
            runCatching {
                val conn = (URL(feedUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 15_000
                    instanceFollowRedirects = true
                    requestMethod = "GET"
                }
                try {
                    if (conn.responseCode == 200) {
                        val target = File(dir, filename)
                        conn.inputStream.bufferedReader().useLines { lines ->
                            target.bufferedWriter().use { out ->
                                var count = 0
                                for (line in lines) {
                                    if (count >= 40_000) break
                                    val domain = parseFilterDomain(line)
                                    if (domain != null && collected.add(domain)) {
                                        out.write(domain)
                                        out.newLine()
                                        count++
                                    }
                                }
                            }
                        }
                    } else {
                        KiriLogger.log("UBOLite", "Filter feed $filename returned HTTP ${conn.responseCode}")
                    }
                } finally {
                    conn.disconnect()
                }
            }.onFailure { err ->
                KiriLogger.log("UBOLite", "Failed refreshing filter feed $filename", err)
            }
        }

        if (collected.isNotEmpty()) {
            dynamicDomains.clear()
            dynamicDomains.addAll(collected)
        } else {
            loadCachedFilters(context.applicationContext)
        }
        dynamicDomains.size
    }

    private fun loadCachedFilters(appContext: Context) {
        val dir = File(appContext.filesDir, "filters")
        if (!dir.exists()) return
        dir.listFiles()?.forEach { file ->
            if (!file.isFile) return@forEach
            runCatching {
                file.bufferedReader().useLines { lines ->
                    lines.forEach { line ->
                        val domain = parseFilterDomain(line)
                        if (domain != null) dynamicDomains.add(domain)
                    }
                }
            }
        }
    }

    private fun parseFilterDomain(rawLine: String): String? {
        val line = rawLine.trim()
        if (line.isEmpty() || line.startsWith("#") || line.startsWith("!")) return null
        val cleaned = when {
            line.startsWith("0.0.0.0 ") -> line.removePrefix("0.0.0.0 ").substringBefore('#').trim()
            line.startsWith("127.0.0.1 ") -> line.removePrefix("127.0.0.1 ").substringBefore('#').trim()
            line.startsWith("||") && line.endsWith("^") -> line.removePrefix("||").removeSuffix("^").trim()
            else -> line.substringBefore('#').trim()
        }
        if (cleaned.isEmpty() || cleaned == "localhost" || !cleaned.contains('.') || cleaned.contains(' ') || cleaned.contains('/')) {
            return null
        }
        return cleaned.lowercase()
    }

    fun emptyResponse(): WebResourceResponse =
        WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
}
