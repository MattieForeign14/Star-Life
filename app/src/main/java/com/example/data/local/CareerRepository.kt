package com.example.data.local

import kotlinx.coroutines.flow.Flow

class CareerRepository(private val database: AppDatabase) {
    private val careerDao = database.careerDao()
    private val releaseDao = database.releaseDao()
    private val feedEventDao = database.feedEventDao()
    private val hallOfFameDao = database.hallOfFameDao()

    fun observeActiveCareer(): Flow<CareerEntity?> = careerDao.observeActiveCareer()

    fun observeReleases(careerId: Long): Flow<List<ReleaseEntity>> = releaseDao.observeReleases(careerId)

    fun observeFeedEvents(careerId: Long): Flow<List<FeedEventEntity>> = feedEventDao.observeFeedEvents(careerId)

    fun observeHallOfFame(): Flow<List<HallOfFameEntity>> = hallOfFameDao.observeHallOfFame()

    suspend fun getActiveCareerOnce(): CareerEntity? = careerDao.getActiveCareerOnce()

    suspend fun getReleasesOnce(careerId: Long): List<ReleaseEntity> = releaseDao.getReleasesOnce(careerId)

    suspend fun startNewCareer(
        career: CareerEntity,
        openingEvent: FeedEventEntity
    ): Long {
        careerDao.deactivateAllCareers()
        val id = careerDao.insertCareer(career)
        feedEventDao.insertEvent(openingEvent.copy(careerId = id))
        return id
    }

    suspend fun updateCareer(career: CareerEntity) {
        careerDao.updateCareer(career)
    }

    suspend fun insertRelease(
        release: ReleaseEntity,
        usedSingleIds: List<Long> = emptyList()
    ): Long {
        val id = releaseDao.insertRelease(release)
        if (usedSingleIds.isNotEmpty()) {
            releaseDao.markSinglesUsedOnAlbum(usedSingleIds)
        }
        return id
    }

    suspend fun updateReleases(releases: List<ReleaseEntity>) {
        if (releases.isNotEmpty()) {
            releaseDao.updateReleases(releases)
        }
    }

    suspend fun addFeedEvent(event: FeedEventEntity) {
        feedEventDao.insertEvent(event)
    }

    suspend fun archiveCareerToHallOfFame(
        career: CareerEntity,
        entry: HallOfFameEntity
    ) {
        careerDao.updateCareer(career.copy(isActive = false, isCompleted = true))
        hallOfFameDao.insertEntry(entry)
    }
}
