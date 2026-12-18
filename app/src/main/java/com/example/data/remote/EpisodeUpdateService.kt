package com.example.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.EpisodeClassification
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class RemoteEpisodePatch(
    val episodeNumber: Int,
    val officialTitle: String,
    val releaseDate: String,
    val classification: String
)

sealed class EpisodeUpdateResult {
    data class Success(
        val verifiedReleasedCount: Int,
        val updatedEpisodes: List<RemoteEpisodePatch>,
        val sourceName: String
    ) : EpisodeUpdateResult()

    data class Failure(
        val isOffline: Boolean,
        val errorMessagePersian: String
    ) : EpisodeUpdateResult()
}

/**
 * Queries reliable public anime databases (Jikan / MyAnimeList API v4 with AniList GraphQL fallback)
 * to verify the latest officially released One Piece episode count and fetch official episode titles,
 * air dates, and filler flags without inventing data or overwriting user notes/progress.
 */
object EpisodeUpdateService {

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchUpdates(context: Context, currentCap: Int): EpisodeUpdateResult = withContext(Dispatchers.IO) {
        if (!isNetworkAvailable(context)) {
            return@withContext EpisodeUpdateResult.Failure(
                isOffline = true,
                errorMessagePersian = "اتصال اینترنت برقرار نیست. پایگاه داده آفلاین معتبر حفظ شد؛ اطلاعات قسمت‌های جدید ممکن است به‌روز نباشد."
            )
        }

        // Try Jikan API v4 (MyAnimeList ID 21 = One Piece)
        val jikanResult = runCatching { queryJikanEpisodes(currentCap) }.getOrNull()
        if (jikanResult != null) return@withContext jikanResult

        // Fallback to AniList GraphQL (AniList ID 21 = One Piece)
        val anilistResult = runCatching { queryAniList(currentCap) }.getOrNull()
        if (anilistResult != null) return@withContext anilistResult

        EpisodeUpdateResult.Failure(
            isOffline = false,
            errorMessagePersian = "خطا در دریافت اطلاعات از سرورهای مرجع (Jikan/AniList). داده‌های قبلی بدون تغییر حفظ شدند؛ لطفاً دوباره تلاش کنید."
        )
    }

    private fun queryJikanEpisodes(currentCap: Int): EpisodeUpdateResult.Success {
        val animeJson = httpGet("https://api.jikan.moe/v4/anime/21")
        val animeRoot = JSONObject(animeJson)
        val dataObj = animeRoot.getJSONObject("data")
        val reportedEpisodes = dataObj.optInt("episodes", 0)

        // Fetch latest page of episodes (100 per page on Jikan)
        val targetPage = ((maxOf(reportedEpisodes, currentCap) - 1) / 100) + 1
        val epsJson = httpGet("https://api.jikan.moe/v4/anime/21/episodes?page=$targetPage")
        val epsRoot = JSONObject(epsJson)
        val arr = epsRoot.optJSONArray("data") ?: org.json.JSONArray()

        val patches = mutableListOf<RemoteEpisodePatch>()
        var maxMalEp = reportedEpisodes
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            val num = item.optInt("mal_id", 0)
            if (num > 0) {
                if (num > maxMalEp) maxMalEp = num
                val title = item.optString("title", "").trim()
                val airedRaw = item.optString("aired", "").take(10)
                val isFiller = item.optBoolean("filler", false)
                val isRecap = item.optBoolean("recap", false)
                val cls = when {
                    isRecap -> EpisodeClassification.RECAP.name
                    isFiller -> EpisodeClassification.FILLER.name
                    else -> EpisodeClassification.CANON.name
                }
                if (title.isNotBlank()) {
                    patches.add(
                        RemoteEpisodePatch(
                            episodeNumber = num,
                            officialTitle = title,
                            releaseDate = if (airedRaw.length == 10 && airedRaw != "null") airedRaw else "ثبت‌نشده",
                            classification = cls
                        )
                    )
                }
            }
        }

        val verifiedCount = maxOf(currentCap, maxMalEp)
        return EpisodeUpdateResult.Success(
            verifiedReleasedCount = verifiedCount,
            updatedEpisodes = patches,
            sourceName = "Jikan / MyAnimeList"
        )
    }

    private fun queryAniList(currentCap: Int): EpisodeUpdateResult.Success {
        val queryBody = JSONObject().apply {
            put(
                "query",
                "query { Media(id: 21, type: ANIME) { episodes nextAiringEpisode { episode } } }"
            )
        }.toString()
        val resp = httpPostJson("https://graphql.anilist.co", queryBody)
        val media = JSONObject(resp).getJSONObject("data").getJSONObject("Media")
        val nextEp = media.optJSONObject("nextAiringEpisode")?.optInt("episode", 0) ?: 0
        val total = media.optInt("episodes", 0)
        val released = when {
            nextEp > 1 -> nextEp - 1
            total > 0 -> total
            else -> currentCap
        }
        return EpisodeUpdateResult.Success(
            verifiedReleasedCount = maxOf(currentCap, released),
            updatedEpisodes = emptyList(),
            sourceName = "AniList"
        )
    }

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "OnePieceJourneyAndroid/1.0")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun httpPostJson(urlStr: String, body: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
