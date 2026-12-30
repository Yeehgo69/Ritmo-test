package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RitmoDao {
    // Entries
    @Query("SELECT * FROM journal_entries ORDER BY timestampMillis DESC")
    fun observeAllEntries(): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries ORDER BY timestampMillis DESC")
    suspend fun getAllEntriesSync(): List<JournalEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: JournalEntry): Long

    @Update
    suspend fun updateEntry(entry: JournalEntry)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    @Query("DELETE FROM journal_entries")
    suspend fun clearEntries()

    // Tags
    @Query("SELECT * FROM custom_tags ORDER BY id ASC")
    fun observeTags(): Flow<List<CustomTag>>

    @Query("SELECT * FROM custom_tags ORDER BY id ASC")
    suspend fun getTagsSync(): List<CustomTag>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: CustomTag): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTags(tags: List<CustomTag>)

    @Query("DELETE FROM custom_tags WHERE id = :id")
    suspend fun deleteTagById(id: Long)

    @Query("DELETE FROM custom_tags")
    suspend fun clearTags()

    // Vault
    @Query("SELECT * FROM vault_media ORDER BY createdAtMillis DESC")
    fun observeVaultMedia(): Flow<List<VaultMedia>>

    @Query("SELECT * FROM vault_media ORDER BY createdAtMillis DESC")
    suspend fun getVaultMediaSync(): List<VaultMedia>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultMedia(media: VaultMedia): Long

    @Query("DELETE FROM vault_media WHERE id = :id")
    suspend fun deleteVaultMediaById(id: Long)

    @Query("DELETE FROM vault_media")
    suspend fun clearVaultMedia()

    // Achievements
    @Query("SELECT * FROM achievements ORDER BY unlockedAtMillis DESC")
    fun observeAchievements(): Flow<List<AchievementRecord>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsSync(): List<AchievementRecord>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(record: AchievementRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(records: List<AchievementRecord>)

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    // Missions
    @Query("SELECT * FROM mission_progress")
    fun observeMissions(): Flow<List<MissionRecord>>

    @Query("SELECT * FROM mission_progress")
    suspend fun getMissionsSync(): List<MissionRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(record: MissionRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(records: List<MissionRecord>)

    @Query("DELETE FROM mission_progress")
    suspend fun clearMissions()

    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileSync(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfile)
}
