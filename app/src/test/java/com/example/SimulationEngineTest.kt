package com.example

import com.example.data.local.CareerEntity
import com.example.data.model.EraPhase
import com.example.data.model.MusicGenre
import com.example.data.model.ReleaseType
import com.example.engine.SimulationEngine
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulationEngineTest {

    @Test
    fun `timeline spans 2000 to 2030 at 36 minutes per year`() {
        val start = SimulationEngine.dayIndexToEraDate(0)
        val end = SimulationEngine.dayIndexToEraDate(SimulationEngine.MAX_CAREER_DAYS)

        assertEquals(2000, start.year)
        assertEquals(1, start.month)
        assertEquals(EraPhase.PHYSICAL_CD, start.eraPhase)

        assertEquals(2030, end.year)
        assertEquals(EraPhase.HYPER_FRAGMENTED, end.eraPhase)

        // 36 minutes = 2,160,000 ms
        val yearFromDaysMs = SimulationEngine.DAY_TICK_MS_1X * 365L
        assertTrue(yearFromDaysMs in 2_155_000L..2_165_000L)
    }

    @Test
    fun `commercial hook-heavy single and craft-heavy single diverge realistically`() {
        val career = CareerEntity(
            id = 1L,
            artistName = "Test Artist",
            originPersona = "Bedroom Prodigy",
            genre = MusicGenre.POP,
            currentDayIndex = 365, // Year 2001 (Pop boom)
            fans = 35_000L,
            fame = 45,
            credibility = 60,
            songwritingSkill = 65,
            productionSkill = 65,
            performanceSkill = 55,
            marketingSkill = 55,
            studioTier = 2
        )

        val radioBait = SimulationEngine.evaluateRelease(
            career = career,
            type = ReleaseType.SINGLE,
            title = "Neon Radio Hook",
            theme = "Neon Dancefloor",
            hookSlider = 50,
            lyricsSlider = 5,
            productionSlider = 10,
            marketingSlider = 35,
            trackCount = 1,
            recentReleases = emptyList(),
            productionCost = 5_000L,
            random = Random(42)
        )

        val criticCut = SimulationEngine.evaluateRelease(
            career = career.copy(genre = MusicGenre.ROCK_INDIE),
            type = ReleaseType.ALBUM,
            title = "Analog Monologue",
            theme = "Analog Melancholy",
            hookSlider = 10,
            lyricsSlider = 45,
            productionSlider = 40,
            marketingSlider = 5,
            trackCount = 10,
            recentReleases = emptyList(),
            productionCost = 22_000L,
            random = Random(42)
        )

        assertTrue(radioBait.release.peakChartPosition <= 25)
        assertTrue(criticCut.release.criticScore > radioBait.release.criticScore)
        assertTrue(radioBait.release.grossRevenue > 0L)
        assertTrue(criticCut.release.grossRevenue > 0L)
    }

    @Test
    fun `pop has expanded themes and matching title beats off-theme title`() {
        val popThemes = SimulationEngine.getThemesForGenre(MusicGenre.POP)
        assertTrue(popThemes.size >= 10)

        val matched = SimulationEngine.analyzeTitleWithTheme(
            title = "August Heartbreak",
            theme = "Summer Heartbreak",
            type = ReleaseType.SINGLE,
            existingTitles = emptySet()
        )
        val mismatched = SimulationEngine.analyzeTitleWithTheme(
            title = "Tractor",
            theme = "Summer Heartbreak",
            type = ReleaseType.SINGLE,
            existingTitles = emptySet()
        )

        assertTrue(matched.themeMatchScore > mismatched.themeMatchScore)
        assertTrue(matched.commercialMultiplier > mismatched.commercialMultiplier)
        assertTrue(matched.criticMultiplier > mismatched.criticMultiplier)
    }

    @Test
    fun `fall-off decays fame after grace window but respects legacy floor`() {
        val career = CareerEntity(
            artistName = "Pulse Star",
            originPersona = "Bedroom Prodigy",
            genre = MusicGenre.POP,
            currentDayIndex = 100,
            fame = 75,
            peakFameReached = 75,
            hasHadHit = true,
            lastHitDayIndex = 100
        )

        // Still inside 120-day grace window: no decay
        val insideGraceFame = SimulationEngine.calculateFallOffFameAfterAdvance(career, 100, 210)
        assertEquals(75, insideGraceFame)

        // Way past grace window (day 100 -> day 900): decays, yet never drops below legacy floor (> 6)
        val floor = SimulationEngine.calculateFameFloor(career)
        val decayedFame = SimulationEngine.calculateFallOffFameAfterAdvance(career, 100, 900)
        assertEquals(floor, decayedFame)
        assertTrue(floor > 6)

        // Monthly upkeep scales with studio tier and fame
        val tier0Cost = SimulationEngine.calculateMonthlyExpenses(career.copy(studioTier = 0))
        val tier2Cost = SimulationEngine.calculateMonthlyExpenses(career.copy(studioTier = 2))
        assertTrue(tier2Cost > tier0Cost)

        // End-of-career summary includes rank name, grade, score, and narrative context
        val hof = SimulationEngine.buildHallOfFameEntry(career, emptyList())
        assertTrue(hof.legacyRank.isNotBlank())
        assertTrue(hof.legacyContext.isNotBlank())
        assertTrue(hof.careerScore > 0L)
    }

    @Test
    fun `better backgrounds earn better label offers and cuts never ruin a run`() {
        val indieCareer = CareerEntity(
            artistName = "DIY Kid",
            originPersona = com.example.data.model.ArtistBackground.BEDROOM_PRODIGY.title,
            genre = MusicGenre.POP,
            backgroundTier = com.example.data.model.ArtistBackground.BEDROOM_PRODIGY.tier,
            fame = com.example.data.model.ArtistBackground.BEDROOM_PRODIGY.startingFame
        )
        val royaltyCareer = CareerEntity(
            artistName = "Heir Star",
            originPersona = com.example.data.model.ArtistBackground.MUSIC_ROYALTY.title,
            genre = MusicGenre.POP,
            backgroundTier = com.example.data.model.ArtistBackground.MUSIC_ROYALTY.tier,
            fame = com.example.data.model.ArtistBackground.MUSIC_ROYALTY.startingFame
        )

        val indieOffers = SimulationEngine.generateLabelOffers(indieCareer, count = 3, random = Random(11))
        val royaltyOffers = SimulationEngine.generateLabelOffers(royaltyCareer, count = 3, random = Random(11))

        assertEquals(3, indieOffers.size)
        assertEquals(3, royaltyOffers.size)
        assertTrue(royaltyOffers.maxOf { it.advanceCash } > indieOffers.maxOf { it.advanceCash })
        assertTrue((indieOffers + royaltyOffers).all { it.labelCutPercent in 12..38 })
        assertTrue((indieOffers + royaltyOffers).all { it.marketingBoost in 4..18 })
        assertTrue((indieOffers + royaltyOffers).all { it.contractReleases in 2..4 })
    }

    @Test
    fun `bitlife and milestone dilemmas never subtract fame`() {
        val career = CareerEntity(
            artistName = "Milestone Act",
            originPersona = "Bedroom Prodigy",
            genre = MusicGenre.HIP_HOP,
            currentDayIndex = 2_500,
            cash = 10_000L,
            fame = 40
        )

        val milestones = listOf(
            "FIRST_HIT_INTERVIEW",
            "FIRST_NUMBER_ONE",
            "DEBUT_ALBUM_PRESS",
            "FIRST_FALL_OFF",
            "ERA_STREAMING_BOOM"
        )
        milestones.forEach { key ->
            val dilemma = SimulationEngine.generateMilestoneDilemma(key, career, "City Lights")
            assertTrue(dilemma.choices.isNotEmpty())
            assertTrue(dilemma.choices.all { it.fameDelta >= 0 })
        }

        repeat(25) { seed ->
            val dilemma = SimulationEngine.generateBitLifeDilemma(career, Random(seed))
            assertTrue(dilemma.choices.all { it.fameDelta >= 0 })
        }
    }
}
