package com.reeltracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReelTrackerDao {
    @Query("SELECT * FROM followed_accounts ORDER BY addedAtEpochMs DESC")
    fun observeAccounts(): Flow<List<FollowedAccount>>

    @Query("SELECT COUNT(*) FROM followed_accounts")
    suspend fun accountCount(): Int

    @Query("SELECT * FROM followed_accounts WHERE enabled = 1 ORDER BY addedAtEpochMs DESC")
    suspend fun observeAccountsOnce(): List<FollowedAccount>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAccount(account: FollowedAccount): Long

    @Query("DELETE FROM followed_accounts WHERE id = :accountId")
    suspend fun deleteAccount(accountId: Long)

    @Query("UPDATE followed_accounts SET enabled = :enabled WHERE id = :accountId")
    suspend fun setAccountEnabled(accountId: Long, enabled: Boolean)

    @Query("SELECT * FROM reels ORDER BY discoveredAtEpochMs DESC")
    fun observeReels(): Flow<List<ReelItem>>

    @Query("SELECT * FROM reels WHERE downloadState IN ('queued', 'downloaded', 'failed') ORDER BY discoveredAtEpochMs DESC")
    fun observeDownloadedReels(): Flow<List<ReelItem>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReel(reel: ReelItem): Long

    @Query("UPDATE reels SET downloadState = :state WHERE id = :reelId")
    suspend fun updateDownloadState(reelId: Long, state: String)
}
