package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CareerDao {
    @Query("SELECT * FROM careers WHERE isActive = 1 ORDER BY id DESC LIMIT 1")
    fun observeActiveCareer(): Flow<CareerEntity?>

    @Query("SELECT * FROM careers WHERE isActive = 1 ORDER BY id DESC LIMIT 1")
    suspend fun getActiveCareerOnce(): CareerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareer(career: CareerEntity): Long

    @Update
    suspend fun updateCareer(career: CareerEntity)

    @Query("UPDATE careers SET isActive = 0")
    suspend fun deactivateAllCareers()
}

@Dao
interface ReleaseDao {
    @Query("SELECT * FROM releases WHERE careerId = :careerId ORDER BY id DESC")
    fun observeReleases(careerId: Long): Flow<List<ReleaseEntity>>

    @Query("SELECT * FROM releases WHERE careerId = :careerId ORDER BY id DESC")
    suspend fun getReleasesOnce(careerId: Long): List<ReleaseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelease(release: ReleaseEntity): Long

    @Update
    suspend fun updateReleases(releases: List<ReleaseEntity>)

    @Query("UPDATE releases SET isOnAlbum = 1 WHERE id IN (:releaseIds)")
    suspend fun markSinglesUsedOnAlbum(releaseIds: List<Long>)
}

@Dao
interface FeedEventDao {
    @Query("SELECT * FROM feed_events WHERE careerId = :careerId ORDER BY id DESC LIMIT 120")
    fun observeFeedEvents(careerId: Long): Flow<List<FeedEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: FeedEventEntity): Long
}

@Dao
interface HallOfFameDao {
    @Query("SELECT * FROM hall_of_fame ORDER BY careerScore DESC, finalNetWorth DESC")
    fun observeHallOfFame(): Flow<List<HallOfFameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: HallOfFameEntity): Long
}
