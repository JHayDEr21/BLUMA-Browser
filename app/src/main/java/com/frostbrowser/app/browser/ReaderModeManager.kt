package com.frostbrowser.app.browser

import android.webkit.WebView
import androidx.compose.runtime.Immutable
import org.json.JSONObject

enum class ReaderFontStyle { EDITORIAL, CLEAN }

enum class ReaderTextSize(val sizeSp: Float, val label: String) {
    SMALL(15f, "15"),
    MEDIUM(17f, "17"),
    LARGE(19f, "19"),
    XLARGE(22f, "22")
}

enum class ReaderBackground(
    val bgHex: Long,
    val inkHex: Long,
    val mutedHex: Long,
    val labelKey: String
) {
    PARCHMENT(0xFFF5F3EE, 0xFF1C1B19, 0xFF6B655E, "reader_bg_parchment"),
    SEPIA(0xFFEFE6D5, 0xFF2B2118, 0xFF756757, "reader_bg_sepia"),
    CHARCOAL(0xFF12100E, 0xFFF4F1EA, 0xFFA8A095, "reader_bg_charcoal"),
    AMOLED(0xFF000000, 0xFFF4F1EA, 0xFF9C948A, "reader_bg_amoled")
}

enum class ReaderLineSpacing(val multiplier: Float) {
    NORMAL(1.55f),
    WIDE(1.85f)
}

@Immutable
data class ReaderBlock(
    val kind: String, // "h", "q", "p"
    val text: String
)

@Immutable
data class ReaderArticle(
    val title: String,
    val siteName: String,
    val blocks: List<ReaderBlock>
)

/**
 * Extracts clean main-article content from any WebView page using a lightweight (< 3 KB)
 * text-density DOM extractor that strips navigation, ads, and sidebars.
 */
object ReaderModeManager {

    fun extractArticle(
        webView: WebView?,
        fallbackTitle: String,
        onResult: (ReaderArticle) -> Unit
    ) {
        if (webView == null) {
            onResult(ReaderArticle(title = fallbackTitle, siteName = "", blocks = emptyList()))
            return
        }
        webView.evaluateJavascript(EXTRACT_ARTICLE_JS) { raw ->
            val parsed = runCatching {
                val clean = raw?.takeIf { it != "null" && it.isNotBlank() } ?: return@runCatching null
                val jsonString = if (clean.startsWith("\"")) {
                    JSONObject("{\"v\":$clean}").getString("v")
                } else {
                    clean
                }
                val obj = JSONObject(jsonString)
                val title = obj.optString("title").trim().ifBlank { fallbackTitle }
                val siteName = obj.optString("site").trim()
                val arr = obj.optJSONArray("blocks")
                val blocks = buildList {
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val item = arr.optJSONObject(i) ?: continue
                            val text = item.optString("t").trim()
                            if (text.isNotEmpty()) {
                                add(ReaderBlock(kind = item.optString("k", "p"), text = text))
                            }
                        }
                    }
                }
                ReaderArticle(title = title, siteName = siteName, blocks = blocks)
            }.getOrNull()

            onResult(parsed ?: ReaderArticle(title = fallbackTitle, siteName = "", blocks = emptyList()))
        }
    }

    // Lightweight (< 2.2 KB) DOM readability extractor isolating <article>/<main> or highest-density block.
    private val EXTRACT_ARTICLE_JS = """
        (function(){
          try{
            var bad='nav,aside,footer,header,form,menu,[role="navigation"],[role="banner"],[role="complementary"],[class*="sidebar"],[class*="menu"],[class*="cookie"],[class*="consent"],[class*="promo"],[class*="advert"],[id*="ad-"],[class*="social"],[class*="comment"]';
            function score(el){
              if(!el)return 0;
              var ps=el.querySelectorAll('p');
              var s=0;
              for(var i=0;i<ps.length;i++){
                if(ps[i].closest&&ps[i].closest(bad))continue;
                var l=(ps[i].innerText||'').trim().length;
                if(l>=35)s+=l;
              }
              return s;
            }
            var root=document.querySelector('article')||document.querySelector('[role="main"]')||document.querySelector('main');
            if(!root||score(root)<240){
              var cands=document.querySelectorAll('article,main,section,div');
              var best=document.body,bestScore=score(document.body)*0.3;
              for(var i=0;i<cands.length&&i<140;i++){
                var c=cands[i];
                if(c.matches&&c.matches(bad))continue;
                var sc=score(c);
                if(sc>bestScore){bestScore=sc;best=c;}
              }
              root=best||document.body;
            }
            var h1=document.querySelector('h1');
            var title=(h1&&h1.innerText?h1.innerText.trim():'')||(document.title||'');
            var site=location.hostname.replace(/^www\./,'');
            var nodes=root?root.querySelectorAll('h2,h3,p,blockquote,li'):[];
            var out=[],seen={};
            for(var j=0;j<nodes.length&&out.length<220;j++){
              var n=nodes[j];
              if(n.closest&&n.closest(bad))continue;
              var t=(n.innerText||'').replace(/\s+/g,' ').trim();
              var tag=n.tagName;
              var minLen=(tag==='H2'||tag==='H3')?8:28;
              if(t.length>=minLen&&!seen[t]){
                seen[t]=true;
                var k=(tag==='H2'||tag==='H3')?'h':(tag==='BLOCKQUOTE'?'q':'p');
                out.push({k:k,t:t});
              }
            }
            return JSON.stringify({title:title,site:site,blocks:out});
          }catch(e){return null;}
        })();
    """.trimIndent()
}
