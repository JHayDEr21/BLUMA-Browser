package com.frostbrowser.app.browser

import android.webkit.WebView
import com.frostbrowser.app.diagnostics.KiriLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.coroutines.resume

data class InPageTranslationResult(
    val translatedCount: Int,
    val totalCount: Int
)

object InPageTranslator {

    private const val MAX_NODES = 80
    private const val MAX_NODE_LENGTH = 2_000
    private const val MAX_PAGE_TEXT = 20_000
    private const val MAX_CONCURRENT_REQUESTS = 4
    private const val TRANSLATION_ENDPOINT = "https://translate.googleapis.com/translate_a/single"

    suspend fun translate(webView: WebView, targetLanguage: String): InPageTranslationResult {
        val language = targetLanguage
            .replace('_', '-')
            .takeIf { it.matches(Regex("[a-zA-Z]{2,3}(-[a-zA-Z]{2,4})?")) }
            ?.lowercase()
            ?: "en"
        val collected = evaluateJavascript(webView, COLLECT_VISIBLE_TEXT_JS)
            ?.let(::JSONArray)
            ?: return InPageTranslationResult(0, 0)
        val runId = collected.optInt(0, -1)
        val entries = collected.optJSONArray(1) ?: return InPageTranslationResult(0, 0)
        if (runId < 0 || entries.length() == 0) return InPageTranslationResult(0, 0)

        val sourceEntries = buildList {
            for (index in 0 until entries.length()) {
                val item = entries.optJSONObject(index) ?: continue
                val text = item.optString("text")
                if (text.isNotBlank()) add(index to text)
            }
        }
        if (sourceEntries.isEmpty()) return InPageTranslationResult(0, 0)

        var translatedCount = 0
        for (batch in sourceEntries.chunked(MAX_CONCURRENT_REQUESTS)) {
            val translations = coroutineScope {
                batch.map { (index, text) ->
                    async {
                        index to withContext(Dispatchers.IO) {
                            translateNodeText(text, language)
                        }
                    }
                }.awaitAll()
            }
            val replacements = JSONArray().apply {
                translations.forEach { (index, translated) ->
                    if (!translated.isNullOrBlank()) {
                        put(JSONObject().put("index", index).put("text", translated))
                    }
                }
            }
            if (replacements.length() == 0) continue

            val applyScript = """
                (() => {
                  if (window.__blumaTranslationRunId !== $runId) return 0;
                  const nodes = window.__blumaTranslationNodes || [];
                  const originals = window.__blumaTranslationOriginals;
                  const translated = window.__blumaTranslationTranslated;
                  const replacements = $replacements;
                  let count = 0;
                  for (const item of replacements) {
                    const target = nodes[item.index];
                    if (!target || !target.node || typeof item.text !== 'string') continue;
                    originals.set(target.node, target.original);
                    translated.set(target.node, item.text);
                    target.node.nodeValue = item.text;
                    count++;
                  }
                  window.__blumaTranslationShowingOriginal = false;
                  return count;
                })()
            """.trimIndent()
            translatedCount += evaluateJavascript(webView, applyScript)?.toIntOrNull() ?: 0
        }
        return InPageTranslationResult(translatedCount, sourceEntries.size)
    }

    fun showOriginal(webView: WebView, showOriginal: Boolean) {
        val script = """
            (() => {
              const nodes = window.__blumaTranslationNodes || [];
              const originals = window.__blumaTranslationOriginals;
              const translated = window.__blumaTranslationTranslated;
              if (!originals || !translated) return false;
              for (const item of nodes) {
                if (!item || !item.node) continue;
                const value = ${if (showOriginal) "originals.get(item.node)" else "translated.get(item.node)"};
                if (typeof value === 'string') item.node.nodeValue = value;
              }
              window.__blumaTranslationShowingOriginal = ${showOriginal};
              return true;
            })()
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    fun clearTranslation(webView: WebView) {
        webView.evaluateJavascript(
            """
                (() => {
                  const nodes = window.__blumaTranslationNodes || [];
                  const originals = window.__blumaTranslationOriginals;
                  if (originals) {
                    for (const item of nodes) {
                      const value = item && item.node ? originals.get(item.node) : null;
                      if (typeof value === 'string') item.node.nodeValue = value;
                    }
                  }
                  window.__blumaTranslationNodes = [];
                  window.__blumaTranslationOriginals = new WeakMap();
                  window.__blumaTranslationTranslated = new WeakMap();
                  window.__blumaTranslationShowingOriginal = false;
                  return true;
                })()
            """.trimIndent(),
            null
        )
    }

    private suspend fun evaluateJavascript(webView: WebView, script: String): String? =
        suspendCancellableCoroutine { continuation ->
            webView.post {
                if (!continuation.isActive) return@post
                webView.evaluateJavascript(script) { raw ->
                    if (continuation.isActive && raw != null && raw != "null") {
                        val decoded = if (raw.startsWith('"')) {
                            JSONArray("[$raw]").optString(0)
                        } else {
                            raw
                        }
                        continuation.resume(decoded)
                    } else if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }
            }
        }

    private fun translateText(text: String, targetLanguage: String): String? {
        val encoded = URLEncoder.encode(text, Charsets.UTF_8.name())
        val url = URL("$TRANSLATION_ENDPOINT?client=gtx&sl=auto&tl=$targetLanguage&dt=t&q=$encoded")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 12_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            useCaches = false
        }
        return try {
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                KiriLogger.log("InPageTranslator", "Translation request failed (HTTP $responseCode)")
                return null
            }
            val payload = connection.inputStream.bufferedReader().use { it.readText() }
            val segments = JSONArray(payload).optJSONArray(0) ?: return null
            buildString {
                for (index in 0 until segments.length()) {
                    val segment = segments.optJSONArray(index)?.optString(0).orEmpty()
                    append(segment)
                }
            }.takeIf { it.isNotBlank() }
        } catch (error: IOException) {
            KiriLogger.log("InPageTranslator", "Translation request failed", error)
            null
        } catch (error: JSONException) {
            KiriLogger.log("InPageTranslator", "Could not parse translation response", error)
            null
        } finally {
            connection.disconnect()
        }
    }

    private fun translateNodeText(text: String, targetLanguage: String): String? {
        val start = text.indexOfFirst { !it.isWhitespace() }
        if (start < 0) return null
        val end = text.indexOfLast { !it.isWhitespace() } + 1
        val translated = translateText(text.substring(start, end), targetLanguage) ?: return null
        return text.substring(0, start) + translated + text.substring(end)
    }

    private val COLLECT_VISIBLE_TEXT_JS = """
        (() => {
          const previousNodes = window.__blumaTranslationNodes || [];
          const previousOriginals = window.__blumaTranslationOriginals;
          if (previousOriginals) {
            for (const item of previousNodes) {
              const value = item && item.node ? previousOriginals.get(item.node) : null;
              if (typeof value === 'string') item.node.nodeValue = value;
            }
          }
          const runId = (window.__blumaTranslationRunId || 0) + 1;
          window.__blumaTranslationRunId = runId;
          window.__blumaTranslationOriginals = new WeakMap();
          window.__blumaTranslationTranslated = new WeakMap();
          window.__blumaTranslationNodes = [];

          const excluded = new Set([
            'CODE', 'PRE', 'SCRIPT', 'STYLE', 'NOSCRIPT', 'TEXTAREA', 'INPUT',
            'SELECT', 'OPTION', 'BUTTON', 'SVG', 'CANVAS'
          ]);
          const candidates = [];
          const walker = document.createTreeWalker(document.body || document.documentElement, NodeFilter.SHOW_TEXT);
          let node;
          while ((node = walker.nextNode())) {
            const text = node.nodeValue || '';
            if (text.trim().length < 2 || text.length > $MAX_NODE_LENGTH) continue;
            let parent = node.parentElement;
            let skip = false;
            while (parent) {
              if (excluded.has(parent.tagName) || parent.isContentEditable ||
                  parent.getAttribute('aria-hidden') === 'true') {
                skip = true;
                break;
              }
              parent = parent.parentElement;
            }
            if (skip) continue;
            const style = getComputedStyle(node.parentElement || document.documentElement);
            if (style.display === 'none' || style.visibility === 'hidden' ||
                Number.parseFloat(style.opacity || '1') === 0) continue;
            const range = document.createRange();
            range.selectNodeContents(node);
            const rect = range.getBoundingClientRect();
            if (rect.width <= 0 || rect.height <= 0) continue;
            const inViewport = rect.bottom >= 0 && rect.top <= innerHeight &&
              rect.right >= 0 && rect.left <= innerWidth;
            candidates.push({ node, text, inViewport });
          }
          candidates.sort((a, b) => Number(b.inViewport) - Number(a.inViewport));
          const entries = [];
          let totalLength = 0;
          for (const candidate of candidates) {
            if (entries.length >= $MAX_NODES || totalLength + candidate.text.length > $MAX_PAGE_TEXT) break;
            const index = window.__blumaTranslationNodes.length;
            window.__blumaTranslationNodes.push({
              node: candidate.node,
              original: candidate.text
            });
            entries.push({ index, text: candidate.text });
            totalLength += candidate.text.length;
          }
          return JSON.stringify([runId, entries]);
        })()
    """.trimIndent()
}
