package com.frostbrowser.app.browser

import android.util.LruCache
import android.webkit.WebView
import com.frostbrowser.app.diagnostics.KiriLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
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

/**
 * Translates visible DOM text nodes in batches of up to 30 nodes (~2,800 chars)
 * with concurrency capped at 2, 150 ms pacing, per-language LruCache, and HTTP 429 backoff.
 */
object InPageTranslator {

    private const val MAX_NODES = 120
    private const val MAX_NODE_LENGTH = 1_800
    private const val MAX_PAGE_TEXT = 24_000
    private const val MAX_NODES_PER_BATCH = 30
    private const val MAX_CHARS_PER_BATCH = 2_800
    private const val MAX_CONCURRENT_REQUESTS = 2
    private const val BATCH_PACING_MS = 150L
    private const val DELIMITER = "\n⟪§⟫\n"
    private val DELIMITER_SPLIT_REGEX = Regex("""\s*⟪\s*§\s*⟫\s*""")
    private const val TRANSLATION_ENDPOINT = "https://translate.googleapis.com/translate_a/single"

    private val translationCache = object : LruCache<String, String>(450) {}

    private data class NodeEntry(val index: Int, val text: String)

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
                if (text.isNotBlank()) add(NodeEntry(index = index, text = text))
            }
        }
        if (sourceEntries.isEmpty()) return InPageTranslationResult(0, 0)

        val immediateHits = mutableListOf<Pair<Int, String>>()
        val pendingNodes = mutableListOf<NodeEntry>()
        for (entry in sourceEntries) {
            val trimmed = entry.text.trim()
            val cached = translationCache.get(cacheKey(language, trimmed))
            if (cached != null) {
                immediateHits += entry.index to preserveOuterWhitespace(entry.text, cached)
            } else {
                pendingNodes += entry
            }
        }

        var translatedCount = 0
        if (immediateHits.isNotEmpty()) {
            translatedCount += applyReplacements(webView, runId, immediateHits)
        }

        if (pendingNodes.isEmpty()) {
            return InPageTranslationResult(translatedCount, sourceEntries.size)
        }

        val batches = buildBatches(pendingNodes)
        val semaphore = Semaphore(MAX_CONCURRENT_REQUESTS)

        coroutineScope {
            val deferred = batches.mapIndexed { batchIndex, batch ->
                async {
                    semaphore.withPermit {
                        if (batchIndex > 0) delay(BATCH_PACING_MS)
                        translateBatchWithFallback(batch, language)
                    }
                }
            }
            val resolvedPairs = deferred.awaitAll().flatten()
            if (resolvedPairs.isNotEmpty()) {
                translatedCount += applyReplacements(webView, runId, resolvedPairs)
            }
        }

        return InPageTranslationResult(translatedCount, sourceEntries.size)
    }

    private fun buildBatches(entries: List<NodeEntry>): List<List<NodeEntry>> {
        val result = mutableListOf<List<NodeEntry>>()
        var current = mutableListOf<NodeEntry>()
        var currentChars = 0

        for (entry in entries) {
            val trimmedLen = entry.text.trim().length
            val projected = currentChars + trimmedLen + DELIMITER.length
            if (current.isNotEmpty() &&
                (current.size >= MAX_NODES_PER_BATCH || projected > MAX_CHARS_PER_BATCH)
            ) {
                result += current
                current = mutableListOf()
                currentChars = 0
            }
            current += entry
            currentChars += trimmedLen + DELIMITER.length
        }
        if (current.isNotEmpty()) {
            result += current
        }
        return result
    }

    private suspend fun translateBatchWithFallback(
        batch: List<NodeEntry>,
        language: String
    ): List<Pair<Int, String>> = withContext(Dispatchers.IO) {
        if (batch.isEmpty()) return@withContext emptyList()
        if (batch.size == 1) {
            val entry = batch[0]
            val trimmed = entry.text.trim()
            val single = translateTextWithBackoff(trimmed, language) ?: return@withContext emptyList()
            translationCache.put(cacheKey(language, trimmed), single)
            return@withContext listOf(entry.index to preserveOuterWhitespace(entry.text, single))
        }

        val payloadText = batch.joinToString(DELIMITER) { it.text.trim() }
        val translatedPayload = translateTextWithBackoff(payloadText, language)
            ?: return@withContext emptyList()

        val parts = translatedPayload.split(DELIMITER_SPLIT_REGEX)
        if (parts.size == batch.size) {
            return@withContext batch.mapIndexedNotNull { idx, entry ->
                val piece = parts[idx].trim()
                if (piece.isEmpty()) null
                else {
                    translationCache.put(cacheKey(language, entry.text.trim()), piece)
                    entry.index to preserveOuterWhitespace(entry.text, piece)
                }
            }
        }

        // If delimiter count shifted on an unusual page snippet, split batch in half safely
        val mid = batch.size / 2
        delay(BATCH_PACING_MS)
        val left = translateBatchWithFallback(batch.subList(0, mid), language)
        delay(BATCH_PACING_MS)
        val right = translateBatchWithFallback(batch.subList(mid, batch.size), language)
        left + right
    }

    private suspend fun applyReplacements(
        webView: WebView,
        runId: Int,
        pairs: List<Pair<Int, String>>
    ): Int {
        val replacements = JSONArray().apply {
            pairs.forEach { (index, translated) ->
                if (translated.isNotBlank()) {
                    put(JSONObject().put("index", index).put("text", translated))
                }
            }
        }
        if (replacements.length() == 0) return 0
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
        return evaluateJavascript(webView, applyScript)?.toIntOrNull() ?: 0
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
              window.__blumaTranslationShowingOriginal = $showOriginal;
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

    private suspend fun translateTextWithBackoff(text: String, targetLanguage: String): String? {
        val backoffs = longArrayOf(650L, 1_600L)
        for (attempt in 0..backoffs.size) {
            val outcome = executeTranslateRequest(text, targetLanguage)
            if (outcome.text != null) return outcome.text
            if (!outcome.rateLimited || attempt >= backoffs.size) return null
            delay(backoffs[attempt])
        }
        return null
    }

    private data class RequestOutcome(val text: String?, val rateLimited: Boolean)

    private fun executeTranslateRequest(text: String, targetLanguage: String): RequestOutcome {
        val encoded = URLEncoder.encode(text, Charsets.UTF_8.name())
        val url = URL("$TRANSLATION_ENDPOINT?client=gtx&sl=auto&tl=$targetLanguage&dt=t&q=$encoded")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 12_000
            requestMethod = "GET"
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/json")
            useCaches = false
        }
        return try {
            val responseCode = connection.responseCode
            if (responseCode == 429 || responseCode in 300..399) {
                KiriLogger.log("InPageTranslator", "Translation rate-limited (HTTP $responseCode)")
                return RequestOutcome(null, rateLimited = true)
            }
            if (responseCode !in 200..299) {
                KiriLogger.log("InPageTranslator", "Translation request failed (HTTP $responseCode)")
                return RequestOutcome(null, rateLimited = false)
            }
            val payload = connection.inputStream.bufferedReader().use { it.readText() }
            val segments = JSONArray(payload).optJSONArray(0)
                ?: return RequestOutcome(null, rateLimited = false)
            val joined = buildString {
                for (index in 0 until segments.length()) {
                    val segment = segments.optJSONArray(index)?.optString(0).orEmpty()
                    append(segment)
                }
            }.takeIf { it.isNotBlank() }
            RequestOutcome(joined, rateLimited = false)
        } catch (error: IOException) {
            KiriLogger.log("InPageTranslator", "Translation request failed", error)
            RequestOutcome(null, rateLimited = false)
        } catch (error: JSONException) {
            KiriLogger.log("InPageTranslator", "Could not parse translation response", error)
            RequestOutcome(null, rateLimited = false)
        } finally {
            connection.disconnect()
        }
    }

    private fun preserveOuterWhitespace(original: String, translatedTrimmed: String): String {
        val start = original.indexOfFirst { !it.isWhitespace() }
        if (start < 0) return translatedTrimmed
        val end = original.indexOfLast { !it.isWhitespace() } + 1
        return original.substring(0, start) + translatedTrimmed + original.substring(end)
    }

    private fun cacheKey(language: String, text: String): String = "$language\u0000$text"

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
