package com.example.data

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale

data class NewsItem(
    val id: String,
    val title: String,
    val source: String,
    val link: String,
    val publishedAtMs: Long?,
)

sealed interface NewsFeedState {
    data object Loading : NewsFeedState
    data class Loaded(
        val items: List<NewsItem>,
        val feedLabel: String,
        val updatedAtMs: Long,
    ) : NewsFeedState
    data class Error(val message: String) : NewsFeedState
}

/**
 * Fetches live RSS headlines over HTTPS (zero API key required).
 * Uses Google News Thailand / EN as primary and BBC Thai / World as fallback.
 */
class NewsRepository {

    private data class FeedSource(val url: String, val fallbackLabel: String)

    private val thFeeds = listOf(
        FeedSource("https://news.google.com/rss?hl=th&gl=TH&ceid=TH:th", "Google News TH"),
        FeedSource("https://feeds.bbci.co.uk/thai/rss.xml", "BBC Thai"),
    )

    private val enFeeds = listOf(
        FeedSource("https://news.google.com/rss?hl=en-US&gl=US&ceid=US:en", "Google News"),
        FeedSource("https://feeds.bbci.co.uk/news/world/rss.xml", "BBC World"),
    )

    private val rfc822Formats = listOf(
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "dd MMM yyyy HH:mm:ss zzz",
    )

    suspend fun fetchHeadlines(language: AppLanguage, maxItems: Int = 12): NewsFeedState =
        withContext(Dispatchers.IO) {
            val feeds = if (language == AppLanguage.TH) thFeeds else enFeeds
            var lastError = ""
            for (feed in feeds) {
                val result = runCatching { downloadAndParse(feed, maxItems) }
                if (result.isSuccess) {
                    val items = result.getOrThrow()
                    if (items.isNotEmpty()) {
                        return@withContext NewsFeedState.Loaded(
                            items = items,
                            feedLabel = feed.fallbackLabel,
                            updatedAtMs = System.currentTimeMillis(),
                        )
                    }
                } else {
                    lastError = result.exceptionOrNull()?.localizedMessage ?: "Network error"
                }
            }
            val msg = if (language == AppLanguage.TH) {
                "ไม่สามารถโหลดข่าวได้ กรุณาตรวจสอบอินเทอร์เน็ต"
            } else {
                lastError.ifBlank { "Unable to load news. Check internet." }
            }
            NewsFeedState.Error(msg)
        }

    private fun downloadAndParse(feed: FeedSource, maxItems: Int): List<NewsItem> {
        val conn = (URL(feed.url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 9000
            readTimeout = 9000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "NetaLauncher/1.0 (Android Head Unit)")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            conn.inputStream.use { stream ->
                return parseRss(stream, feed.fallbackLabel, maxItems)
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun parseRss(
        input: InputStream,
        defaultSource: String,
        maxItems: Int,
    ): List<NewsItem> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(input, "UTF-8")

        val items = mutableListOf<NewsItem>()
        var insideItem = false
        var rawTitle = ""
        var rawLink = ""
        var rawSource = ""
        var rawPubDate = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && items.size < maxItems) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name?.lowercase(Locale.US)) {
                        "item" -> {
                            insideItem = true
                            rawTitle = ""
                            rawLink = ""
                            rawSource = ""
                            rawPubDate = ""
                        }
                        "title" -> if (insideItem) rawTitle = readText(parser)
                        "link" -> if (insideItem) rawLink = readText(parser)
                        "source" -> if (insideItem) rawSource = readText(parser)
                        "pubdate" -> if (insideItem) rawPubDate = readText(parser)
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name?.equals("item", ignoreCase = true) == true && insideItem) {
                        insideItem = false
                        val cleanLink = rawLink.trim()
                        val validUrl = cleanLink.startsWith("https://") || cleanLink.startsWith("http://")
                        val decodedTitle = rawTitle.trim()
                        if (decodedTitle.isNotBlank() && validUrl) {
                            val (finalTitle, extractedSource) = splitTitleAndSource(decodedTitle, rawSource, defaultSource)
                            items.add(
                                NewsItem(
                                    id = "${items.size}_${cleanLink.hashCode()}",
                                    title = finalTitle,
                                    source = extractedSource,
                                    link = cleanLink,
                                    publishedAtMs = parsePubDate(rawPubDate),
                                )
                            )
                        }
                    }
                }
            }
            event = parser.next()
        }
        return items
    }

    private fun readText(parser: XmlPullParser): String {
        return runCatching { parser.nextText() }.getOrDefault("")
    }

    private fun splitTitleAndSource(
        rawTitle: String,
        rawSource: String,
        fallbackSource: String,
    ): Pair<String, String> {
        val cleanSource = rawSource.trim()
        if (cleanSource.isNotBlank()) {
            val suffix = " - $cleanSource"
            val title = if (rawTitle.endsWith(suffix)) {
                rawTitle.removeSuffix(suffix).trim()
            } else rawTitle
            return title to cleanSource
        }
        val lastDash = rawTitle.lastIndexOf(" - ")
        return if (lastDash > 16) {
            rawTitle.substring(0, lastDash).trim() to rawTitle.substring(lastDash + 3).trim()
        } else {
            rawTitle to fallbackSource
        }
    }

    private fun parsePubDate(raw: String): Long? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        for (pattern in rfc822Formats) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).parse(trimmed)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }
}

fun formatNewsRelativeTime(publishedAtMs: Long?, nowMillis: Long, language: AppLanguage): String {
    if (publishedAtMs == null || publishedAtMs <= 0L) return ""
    val diffMin = ((nowMillis - publishedAtMs) / 60_000L).coerceAtLeast(0L)
    return if (language == AppLanguage.TH) {
        when {
            diffMin < 1L -> "เมื่อสักครู่"
            diffMin < 60L -> "${diffMin} น."
            diffMin < 1440L -> "${diffMin / 60L} ชม."
            else -> "${diffMin / 1440L} ว."
        }
    } else {
        when {
            diffMin < 1L -> "now"
            diffMin < 60L -> "${diffMin}m"
            diffMin < 1440L -> "${diffMin / 60L}h"
            else -> "${diffMin / 1440L}d"
        }
    }
}
