package com.reeltracker.download

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.reeltracker.data.ReelTrackerDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DownloadCompletionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
        val downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
        if (downloadId < 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val preferences = context.getSharedPreferences("download_map", Context.MODE_PRIVATE)
                val reelId = preferences.getLong("download_$downloadId", -1L)
                if (reelId > 0L) {
                    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                    val query = DownloadManager.Query().setFilterById(downloadId)
                    manager.query(query)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val statusColumn = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                            if (statusColumn >= 0) {
                                val status = cursor.getInt(statusColumn)
                                val state = when (status) {
                                    DownloadManager.STATUS_SUCCESSFUL -> "downloaded"
                                    DownloadManager.STATUS_FAILED -> "failed"
                                    else -> "queued"
                                }
                                ReelTrackerDatabase.get(context).dao().updateDownloadState(reelId, state)
                            }
                        }
                    }
                    preferences.edit().remove("download_$downloadId").apply()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
