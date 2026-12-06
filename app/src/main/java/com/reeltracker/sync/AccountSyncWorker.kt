package com.reeltracker.sync

import android.content.Context
import android.util.Log
import androidx.work.*
import com.reeltracker.data.ReelIngestion
import com.reeltracker.data.ReelItem
import com.reeltracker.data.ReelTrackerDatabase
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.concurrent.TimeUnit

class AccountSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("meta_sync", Context.MODE_PRIVATE)
        val baseUrl = prefs.getString("backend_url", "").orEmpty().trim().trimEnd('/')
        val apiKey = prefs.getString("sync_api_key", "").orEmpty().trim()
        if (baseUrl.isBlank() || apiKey.isBlank()) return Result.success()
        if (!baseUrl.startsWith("https://")) return Result.failure()

        return try {
            val dao = ReelTrackerDatabase.get(applicationContext).dao()
            val accounts = dao.observeAccountsOnce()
            if (accounts.isEmpty()) return Result.success()
            val body = JSONObject().put("usernames", org.json.JSONArray().apply {
                accounts.forEach { put(it.username) }
            })
            val connection = URL("$baseUrl/v1/sync").openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = 20_000
            connection.readTimeout = 30_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-API-Key", apiKey)
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code == 401 || code == 403 || code in 400..499 && code != 429) {
                connection.disconnect()
                return Result.failure()
            }
            if (code >= 500 || code == 429) {
                connection.disconnect()
                return Result.retry()
            }
            if (code !in 200..299) {
                connection.disconnect()
                return Result.failure()
            }
            val payload = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()
            val rows = JSONObject(payload).optJSONArray("reels") ?: org.json.JSONArray()
            val ingestion = ReelIngestion(applicationContext, dao)
            for (i in 0 until rows.length()) {
                val row = rows.optJSONObject(i) ?: continue
                val mediaId = row.optString("media_id").takeIf { it.isNotBlank() } ?: continue
                val username = row.optString("username").ifBlank { "unknown" }
                val publishedAt = row.optString("timestamp").takeIf { it.isNotBlank() }
                    ?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
                ingestion.accept(ReelItem(
                    mediaId = mediaId,
                    accountUsername = username,
                    caption = row.optString("caption"),
                    permalink = row.optString("permalink").takeIf { it.startsWith("https://") },
                    mediaUrl = row.optString("media_url").takeIf { it.startsWith("https://") },
                    publishedAtEpochMs = publishedAt
                ))
            }
            Result.success()
        } catch (error: Exception) {
            Log.w("ReelTrackerSync", "Background sync failed", error)
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_NAME = "reeltracker-meta-account-sync"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val request = PeriodicWorkRequestBuilder<AccountSyncWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME, ExistingPeriodicWorkPolicy.UPDATE, request
            )
        }

        fun runNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<AccountSyncWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
