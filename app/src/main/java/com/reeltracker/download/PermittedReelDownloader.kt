package com.reeltracker.download

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import com.reeltracker.data.ReelItem

class PermittedReelDownloader(private val context: Context) {
    /**
     * Queues a download only when the official integration has supplied an HTTPS media URL
     * that the user is authorized to save. This does not extract media from Instagram pages.
     */
    fun enqueue(reel: ReelItem): Long? {
        val rawUrl = reel.mediaUrl ?: return null
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return null
        if (uri.scheme != "https" || !URLUtil.isHttpsUrl(rawUrl)) return null

        val safeId = reel.mediaId.replace(Regex("[^A-Za-z0-9_-]"), "_").take(80)
        if (safeId.isBlank()) return null

        val request = DownloadManager.Request(uri)
            .setTitle("@${reel.accountUsername} • Reel")
            .setDescription(reel.caption.take(180).ifBlank { "ReelTracker video archive" })
            .setMimeType("video/mp4")
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(
                Environment.DIRECTORY_MOVIES,
                "ReelTracker/$safeId.mp4"
            )

        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = manager.enqueue(request)
        context.getSharedPreferences("download_map", Context.MODE_PRIVATE)
            .edit()
            .putLong("download_$downloadId", reel.id)
            .apply()
        return downloadId
    }
}
