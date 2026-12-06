package com.reeltracker.data

import android.content.Context
import com.reeltracker.notifications.ReelNotifications

class ReelIngestion(
    private val context: Context,
    private val dao: ReelTrackerDao
) {
    /**
     * Persists a discovered Reel and emits one caption-free notification only when its media ID is new.
     * The caption is retained in Room for the in-app detail screen.
     */
    suspend fun accept(reel: ReelItem): Boolean {
        val insertedId = dao.insertReel(reel)
        if (insertedId == -1L) return false

        ReelNotifications.showNewReel(
            context = context,
            username = reel.accountUsername,
            caption = reel.caption,
            notificationId = insertedId.toInt()
        )
        return true
    }
}
