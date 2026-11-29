package com.frostbrowser.app.adblock

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

/**
 * Bloqueador nativo de anuncios y rastreadores con busqueda O(1) mediante HashSet en memoria.
 */
object AdBlocker {

    private val blockedDomains: HashSet<String> = hashSetOf(
        // Redes publicitarias y tracking comunes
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
        "bam.nr-data.net"
    )

    /**
     * Comprueba en O(1) promedio por segmento de dominio si la URL pertenece a publicidad o rastreo.
     */
    fun isBlocked(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: return false
        if (host.isEmpty()) return false

        var candidate = host
        while (true) {
            if (blockedDomains.contains(candidate)) {
                return true
            }
            val dotIndex = candidate.indexOf('.')
            if (dotIndex < 0 || dotIndex + 1 >= candidate.length) {
                return false
            }
            candidate = candidate.substring(dotIndex + 1)
        }
    }

    /**
     * Respuesta vacia ligera para interceptar peticiones bloqueadas sin romper la carga de la pagina.
     */
    fun emptyResponse(): WebResourceResponse =
        WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
}
