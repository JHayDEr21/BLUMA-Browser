package com.frostbrowser.app.adblock

import android.net.Uri
import android.webkit.*
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.frostbrowser.app.browser.BrowserTab
import com.frostbrowser.app.settings.AdBlockLevel
import com.frostbrowser.app.settings.BrowserSettingsStore

/** Mobile YouTube ad pruner, MutationObserver accelerator & CSS shield (< 6 KB). */
object YouTubeAdShield {
    private val origins = setOf("https://*.youtube.com", "https://youtube.com")

    fun isYouTubeHost(h: String?) = h?.lowercase()?.removePrefix("www.")?.let { it == "youtube.com" || it.endsWith(".youtube.com") } ?: false

    fun isActiveFor(url: String?, s: BrowserSettingsStore): Boolean {
        if (!s.adBlockerEnabled || s.adBlockLevel != AdBlockLevel.HIGH) return false
        val host = runCatching { Uri.parse(url).host }.getOrNull() ?: return false
        return isYouTubeHost(host) && !UBOLiteEngine.isSiteWhitelisted(host, s.whitelistedSites)
    }

    fun attachToWebView(webView: WebView, tab: BrowserTab, settings: BrowserSettingsStore) {
        webView.addJavascriptInterface(object {
            @JavascriptInterface fun isActive() = isActiveFor(tab.url, settings)
            @JavascriptInterface fun onPruned(count: Int) {
                val d = count.coerceIn(1, 16)
                webView.post { tab.blockedAdsCount += d; settings.incrementTotalBlockedCount(d) }
            }
        }, "__bYt")
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            runCatching { WebViewCompat.addDocumentStartJavaScript(webView, JS, origins) }
        }
    }

    fun injectFallbackIfNeeded(webView: WebView?, url: String?, settings: BrowserSettingsStore) {
        if (webView != null && settings.javaScriptEnabled && isActiveFor(url, settings)) webView.evaluateJavascript(JS, null)
    }

    private const val CSS = "ytm-companion-ad-renderer,ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer,ytm-in-feed-ad-layout-renderer,ytm-statement-banner-renderer,ad-slot-renderer,ytd-ad-slot-renderer,.ytp-ad-module,.ytp-ad-overlay-container,#player-ads{display:none!important;height:0!important;}"

    private const val JS = "(function(){try{if(window.__bYt&&!window.__bYt.isActive())return;" +
        "var ic=function(){if(!document.getElementById('b-yt-c')){var s=document.createElement('style');s.id='b-yt-c';s.textContent='$CSS';(document.head||document.documentElement).appendChild(s);}};ic();" +
        "if(window.__bYtOn)return;window.__bYtOn=1;" +
        "var AK={adPlacements:1,playerAds:1,adSlots:1,adBreakHeartbeatParams:1},AR={adSlotRenderer:1,inFeedAdLayoutRenderer:1,promotedSparklesWebRenderer:1,companionAdRenderer:1,promotedVideoRenderer:1,statementBannerRenderer:1},lr=0," +
        "rp=function(n){var t=Date.now();if(n>0&&t-lr>350){lr=t;try{window.__bYt&&window.__bYt.onPruned(n);}catch(e){}}}," +
        "hr=function(o){if(o&&typeof o=='object')for(var k in o)if(AR[k])return 1;return 0;}," +
        "pr=function(r){var n=0,q=[r],sn=typeof WeakSet!='undefined'?new WeakSet():0;" +
        "while(q.length){var c=q.pop();if(!c||typeof c!='object')continue;if(sn){if(sn.has(c))continue;sn.add(c);}" +
        "if(Array.isArray(c))for(var i=c.length-1;i>=0;i--)hr(c[i])?(c.splice(i,1),n++):typeof c[i]=='object'&&q.push(c[i]);" +
        "else for(var k in c)if(Object.prototype.hasOwnProperty.call(c,k))AK[k]?(c[k]&&(!Array.isArray(c[k])||c[k].length)&&n++,c[k]=Array.isArray(c[k])?[]:undefined):AR[k]?(delete c[k],n++):c[k]&&typeof c[k]=='object'&&q.push(c[k]);}return n;}," +
        "hk=function(p){var s=window[p];s&&typeof s=='object'&&rp(pr(s));try{Object.defineProperty(window,p,{configurable:1,get:function(){return s;},set:function(v){v&&typeof v=='object'&&rp(pr(v));s=v;}});}catch(e){}};" +
        "hk('ytInitialPlayerResponse');hk('ytInitialData');" +
        "var iy=function(u){return typeof u=='string'&&u.indexOf('/youtubei/v1/')>-1&&(u.indexOf('player')>-1||u.indexOf('next')>-1||u.indexOf('browse')>-1);};" +
        "if(window.fetch){var of=window.fetch;window.fetch=function(i){var u=typeof i=='string'?i:(i&&i.url)||'';return of.apply(this,arguments).then(function(r){return r&&r.ok&&iy(u)?r.clone().json().then(function(d){var c=pr(d);c&&rp(c);return new Response(JSON.stringify(d),{status:r.status,statusText:r.statusText,headers:r.headers});}).catch(function(){return r;}):r;});};}" +
        "if(window.XMLHttpRequest){var oo=XMLHttpRequest.prototype.open,os=XMLHttpRequest.prototype.send;XMLHttpRequest.prototype.open=function(m,u){this.__bu=u||'';return oo.apply(this,arguments);};" +
        "XMLHttpRequest.prototype.send=function(){var x=this;iy(x.__bu)&&x.addEventListener('readystatechange',function(){if(x.readyState==4&&x.status==200)try{var o=JSON.parse(x.responseText),c=pr(o);if(c){rp(c);var cl=JSON.stringify(o);Object.defineProperty(x,'responseText',{configurable:1,get:function(){return cl;}});Object.defineProperty(x,'response',{configurable:1,get:function(){return cl;}});}}catch(e){}});return os.apply(this,arguments);};}" +
        "var sm=null,ha=function(){ic();var p=document.querySelector('.html5-video-player'),v=document.querySelector('video.html5-main-video,#movie_player video,video');if(!p||!v)return;" +
        "if(p.classList.contains('ad-showing')||p.classList.contains('ad-interrupting')){sm===null&&(sm=v.muted);v.muted=true;isFinite(v.duration)&&v.duration>0&&v.currentTime<v.duration-.1&&(v.currentTime=v.duration);" +
        "var b=document.querySelector('.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-skip-ad-button,.ytp-ad-skip-button-slot button');b&&b.click&&b.click();rp(1);}else if(sm!==null){v.muted=sm;sm=null;}};" +
        "var so=function(){ha();var t=document.documentElement||document.body;t&&!window.__bYtOb&&((window.__bYtOb=new MutationObserver(ha)).observe(t,{childList:1,subtree:1,attributes:1,attributeFilter:['class']}));};" +
        "document.documentElement?so():document.addEventListener('DOMContentLoaded',so,{once:1});window.addEventListener('yt-navigate-finish',ha);}catch(e){}})();"
}