package com.foqos.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Data Access Object for BlockedProfile
 * Equivalent to iOS static methods on BlockedProfiles class
 */
@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY `order` ASC, createdAt DESC")
    fun getAllProfiles(): Flow<List<BlockedProfile>>
    
    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileById(id: UUID): BlockedProfile?
    
    @Query("SELECT * FROM profiles ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getMostRecentlyUpdated(): BlockedProfile?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: BlockedProfile)
    
    @Update
    suspend fun updateProfile(profile: BlockedProfile)
    
    @Delete
    suspend fun deleteProfile(profile: BlockedProfile)
    
    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteProfileById(id: UUID)
    
    @Query("SELECT MAX(`order`) FROM profiles")
    suspend fun getMaxOrder(): Int?
}

/**
 * Data Access Object for BlockedProfileSession
 */
@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<BlockedProfileSession>>
    
    @Query("SELECT * FROM sessions WHERE profileId = :profileId ORDER BY startTime DESC")
    fun getSessionsForProfile(profileId: UUID): Flow<List<BlockedProfileSession>>
    
    @Query("SELECT * FROM sessions WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveSession(): BlockedProfileSession?
    
    @Query("SELECT * FROM sessions WHERE endTime IS NOT NULL ORDER BY endTime DESC")
    fun getCompletedSessions(): Flow<List<BlockedProfileSession>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: BlockedProfileSession)
    
    @Update
    suspend fun updateSession(session: BlockedProfileSession)
    
    @Delete
    suspend fun deleteSession(session: BlockedProfileSession)
    
    @Query("DELETE FROM sessions WHERE profileId = :profileId")
    suspend fun deleteSessionsForProfile(profileId: UUID)
}
