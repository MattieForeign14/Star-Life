package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.MusicGenre
import com.example.data.model.ReceptionArchetype
import com.example.data.model.ReleaseType

@Entity(tableName = "careers")
data class CareerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val artistName: String,
    val originPersona: String,
    val genre: MusicGenre,
    val currentDayIndex: Int = 0, // 0 = Jan 1, 2000; 10950 = Jan 1, 2030
    val cash: Long = 2_500L,
    val totalEarnings: Long = 2_500L,
    val fans: Long = 1_000L,
    val fame: Int = 5, // 0..100
    val credibility: Int = 50, // 0..100
    val energy: Int = 100, // 0..100
    val hypeBonus: Int = 10, // 0..50 temporary rollout momentum
    val songwritingSkill: Int = 22, // 1..100
    val productionSkill: Int = 20, // 1..100
    val performanceSkill: Int = 22, // 1..100
    val marketingSkill: Int = 18, // 1..100
    val studioTier: Int = 0, // 0..3
    val backgroundTier: Int = 1, // 1..4
    val signedLabelName: String? = null,
    val labelCutPercent: Int = 0, // 0..38
    val labelMarketingBoost: Int = 0,
    val labelReleasesLeft: Int = 0,
    val legacyScoreModifier: Long = 0L,
    val triggeredMilestones: String = "",
    val hasHadHit: Boolean = false,
    val lastHitDayIndex: Int = -1,
    val peakFameReached: Int = 6,
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "releases")
data class ReleaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val careerId: Long,
    val type: ReleaseType,
    val title: String,
    val genre: MusicGenre,
    val theme: String,
    val releaseDayIndex: Int,
    val releaseYear: Int,
    val releaseMonth: Int,
    val hookSlider: Int,
    val lyricsSlider: Int,
    val productionSlider: Int,
    val marketingSlider: Int,
    val trackCount: Int,
    val peakChartPosition: Int, // 1..100 for singles, 1..200 for albums, 999 = Uncharted
    val currentChartPosition: Int, // 999 when dropped off chart
    val weeksOnChart: Int,
    val criticScore: Int, // 0..100
    val receptionArchetype: ReceptionArchetype,
    val criticSummary: String,
    val totalUnitsOrStreams: Long,
    val grossRevenue: Long,
    val productionCost: Long,
    val isOnAlbum: Boolean = false
)

@Entity(tableName = "feed_events")
data class FeedEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val careerId: Long,
    val year: Int,
    val month: Int,
    val category: String, // "CAREER", "RELEASE", "CHART", "LIFE", "ERA"
    val title: String,
    val description: String,
    val impactSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hall_of_fame")
data class HallOfFameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val artistName: String,
    val genre: MusicGenre,
    val yearsActive: String,
    val finalNetWorth: Long,
    val totalFans: Long,
    val numberOneHits: Int,
    val totalReleases: Int,
    val avgCriticScore: Int,
    val bestSongTitle: String,
    val legacyRank: String,
    val legacyContext: String = "",
    val careerScore: Long = 0L,
    val careerGrade: String = "B",
    val peakFame: Int = 6,
    val completedAt: Long = System.currentTimeMillis()
)
