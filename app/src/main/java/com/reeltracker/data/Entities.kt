package com.reeltracker.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "followed_accounts",
    indices = [Index(value = ["username"], unique = true)]
)
data class FollowedAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val enabled: Boolean = true,
    val addedAtEpochMs: Long = System.currentTimeMillis(),
    val lastCheckedAtEpochMs: Long? = null,
    val lastError: String? = null
)

@Entity(
    tableName = "reels",
    indices = [Index(value = ["mediaId"], unique = true), Index("accountUsername")]
)
data class ReelItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mediaId: String,
    val accountUsername: String,
    val caption: String,
    val permalink: String?,
    val mediaUrl: String?,
    val publishedAtEpochMs: Long?,
    val discoveredAtEpochMs: Long = System.currentTimeMillis(),
    val downloadState: String = "not_started"
)
