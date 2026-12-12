package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CareerEntity
import com.example.data.local.CareerRepository
import com.example.data.local.FeedEventEntity
import com.example.data.local.HallOfFameEntity
import com.example.data.local.ReleaseEntity
import com.example.data.model.ArtistBackground
import com.example.data.model.DilemmaChoice
import com.example.data.model.LabelDealOffer
import com.example.data.model.LifeDilemma
import com.example.data.model.MusicGenre
import com.example.data.model.ReleaseType
import com.example.data.model.StudioTier
import com.example.engine.SimulationEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppTab {
    FEED, STUDIO, CHARTS, CAREER
}

enum class ClockSpeed(val label: String, val multiplier: Long) {
    NORMAL("1x (36m/yr)", 1L),
    FAST("3x", 3L),
    TURBO("8x", 8L)
}

data class ReleaseBreakdownUi(
    val release: ReleaseEntity,
    val fansGained: Long,
    val fameDelta: Int,
    val credibilityDelta: Int,
    val quotes: List<Pair<String, String>>,
    val titleAnalysis: SimulationEngine.TitleAnalysis
)

data class GameUiState(
    val isLoading: Boolean = true,
    val showTutorial: Boolean = false,
    val activeCareer: CareerEntity? = null,
    val releases: List<ReleaseEntity> = emptyList(),
    val feedEvents: List<FeedEventEntity> = emptyList(),
    val hallOfFame: List<HallOfFameEntity> = emptyList(),
    val labelOffers: List<LabelDealOffer> = emptyList(),
    val currentTab: AppTab = AppTab.FEED,
    val isPlaying: Boolean = true,
    val clockSpeed: ClockSpeed = ClockSpeed.NORMAL,
    val activeDilemma: LifeDilemma? = null,
    val releaseBreakdown: ReleaseBreakdownUi? = null,
    val completedCareerSummary: HallOfFameEntity? = null,
    val statusBannerMessage: String? = null
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("resonance_prefs", Context.MODE_PRIVATE)
    private val repository = CareerRepository(AppDatabase.getInstance(application))

    private val showTutorial = MutableStateFlow(!prefs.getBoolean("tutorial_seen", false))
    private val currentTab = MutableStateFlow(AppTab.FEED)
    private val isPlaying = MutableStateFlow(true)
    private val clockSpeed = MutableStateFlow(ClockSpeed.NORMAL)
    private val activeDilemma = MutableStateFlow<LifeDilemma?>(null)
    private val pendingMilestoneDilemma = MutableStateFlow<LifeDilemma?>(null)
    private val releaseBreakdown = MutableStateFlow<ReleaseBreakdownUi?>(null)
    private val completedCareerSummary = MutableStateFlow<HallOfFameEntity?>(null)
    private val statusBannerMessage = MutableStateFlow<String?>(null)
    private val labelOffers = MutableStateFlow<List<LabelDealOffer>>(emptyList())

    private val activeCareerFlow = repository.observeActiveCareer()
    private val releasesFlow = activeCareerFlow.flatMapLatest { career ->
        if (career == null) flowOf(emptyList()) else repository.observeReleases(career.id)
    }
    private val feedEventsFlow = activeCareerFlow.flatMapLatest { career ->
        if (career == null) flowOf(emptyList()) else repository.observeFeedEvents(career.id)
    }
    private val hallOfFameFlow = repository.observeHallOfFame()

    private val modalStateFlow = combine(
        activeDilemma,
        releaseBreakdown,
        completedCareerSummary,
        statusBannerMessage,
        showTutorial,
        labelOffers
    ) { vals ->
        @Suppress("UNCHECKED_CAST")
        ModalBundle(
            activeDilemma = vals[0] as LifeDilemma?,
            releaseBreakdown = vals[1] as ReleaseBreakdownUi?,
            completedCareerSummary = vals[2] as HallOfFameEntity?,
            statusBannerMessage = vals[3] as String?,
            showTutorial = vals[4] as Boolean,
            labelOffers = vals[5] as List<LabelDealOffer>
        )
    }

    private data class ModalBundle(
        val activeDilemma: LifeDilemma?,
        val releaseBreakdown: ReleaseBreakdownUi?,
        val completedCareerSummary: HallOfFameEntity?,
        val statusBannerMessage: String?,
        val showTutorial: Boolean,
        val labelOffers: List<LabelDealOffer>
    )

    val uiState: StateFlow<GameUiState> = combine(
        activeCareerFlow,
        releasesFlow,
        feedEventsFlow,
        hallOfFameFlow,
        currentTab,
        isPlaying,
        clockSpeed,
        modalStateFlow
    ) { values ->
        val career = values[0] as CareerEntity?
        @Suppress("UNCHECKED_CAST")
        val releases = values[1] as List<ReleaseEntity>
        @Suppress("UNCHECKED_CAST")
        val events = values[2] as List<FeedEventEntity>
        @Suppress("UNCHECKED_CAST")
        val hof = values[3] as List<HallOfFameEntity>
        val tab = values[4] as AppTab
        val playing = values[5] as Boolean
        val speed = values[6] as ClockSpeed
        val modals = values[7] as ModalBundle

        GameUiState(
            isLoading = false,
            showTutorial = modals.showTutorial && career == null,
            activeCareer = career,
            releases = releases,
            feedEvents = events,
            hallOfFame = hof,
            labelOffers = modals.labelOffers,
            currentTab = tab,
            isPlaying = playing,
            clockSpeed = speed,
            activeDilemma = modals.activeDilemma,
            releaseBreakdown = modals.releaseBreakdown,
            completedCareerSummary = modals.completedCareerSummary,
            statusBannerMessage = modals.statusBannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState(isLoading = true)
    )

    private var tickerJob: Job? = null

    init {
        startClockTicker()
        viewModelScope.launch {
            activeCareerFlow.collect { career ->
                if (career != null && career.signedLabelName == null && labelOffers.value.isEmpty()) {
                    labelOffers.value = SimulationEngine.generateLabelOffers(career)
                }
            }
        }
    }

    private fun startClockTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val state = uiState.value
                val career = state.activeCareer
                val shouldTick = career != null &&
                    !career.isCompleted &&
                    state.isPlaying &&
                    state.activeDilemma == null &&
                    state.releaseBreakdown == null &&
                    state.completedCareerSummary == null

                if (shouldTick) {
                    val tickInterval = (SimulationEngine.DAY_TICK_MS_1X / state.clockSpeed.multiplier)
                        .coerceAtLeast(350L)
                    delay(tickInterval)
                    advanceDaysInternal(days = 1)
                } else {
                    delay(400L)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        currentTab.value = tab
    }

    fun togglePlayPause() {
        isPlaying.value = !isPlaying.value
    }

    fun cycleSpeed() {
        val speeds = ClockSpeed.entries
        val nextIdx = (speeds.indexOf(clockSpeed.value) + 1) % speeds.size
        clockSpeed.value = speeds[nextIdx]
    }

    fun advanceOneWeek() {
        viewModelScope.launch {
            advanceDaysInternal(days = 7)
        }
    }

    fun dismissBanner() {
        statusBannerMessage.value = null
    }

    fun dismissReleaseBreakdown() {
        releaseBreakdown.value = null
        val pending = pendingMilestoneDilemma.value
        if (pending != null && activeDilemma.value == null) {
            pendingMilestoneDilemma.value = null
            activeDilemma.value = pending
        }
    }

    fun dismissCompletedSummary() {
        completedCareerSummary.value = null
    }

    fun completeTutorial() {
        prefs.edit().putBoolean("tutorial_seen", true).apply()
        showTutorial.value = false
    }

    fun openTutorial() {
        showTutorial.value = true
    }

    fun refreshLabelOffers() {
        viewModelScope.launch {
            val career = repository.getActiveCareerOnce() ?: return@launch
            labelOffers.value = SimulationEngine.generateLabelOffers(career)
            statusBannerMessage.value = "Fresh label offers arrived on your desk."
        }
    }

    fun signLabelDeal(offer: LabelDealOffer) {
        viewModelScope.launch {
            val career = repository.getActiveCareerOnce() ?: return@launch
            if (career.signedLabelName != null) {
                statusBannerMessage.value = "Already signed to ${career.signedLabelName} (${career.labelReleasesLeft} releases left)."
                return@launch
            }
            val date = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)
            val updated = career.copy(
                cash = career.cash + offer.advanceCash,
                totalEarnings = career.totalEarnings + offer.advanceCash,
                signedLabelName = offer.labelName,
                labelCutPercent = offer.labelCutPercent,
                labelMarketingBoost = offer.marketingBoost,
                labelReleasesLeft = offer.contractReleases,
                hypeBonus = (career.hypeBonus + 8).coerceAtMost(50)
            )
            repository.updateCareer(updated)
            repository.addFeedEvent(
                FeedEventEntity(
                    careerId = career.id,
                    year = date.year,
                    month = date.month,
                    category = "CAREER",
                    title = "Signed Label Deal: ${offer.labelName}",
                    description = "${offer.tierLabel} deal for ${offer.contractReleases} releases (${offer.labelCutPercent}% label split, +${offer.marketingBoost} promo push).",
                    impactSummary = "+${SimulationEngine.formatMoney(offer.advanceCash)} Advance • +8 Rollout Hype"
                )
            )
            labelOffers.value = emptyList()
            statusBannerMessage.value = "Signed with ${offer.labelName} (+${SimulationEngine.formatMoney(offer.advanceCash)})!"
        }
    }

    fun startNewCareer(artistName: String, background: ArtistBackground, genre: MusicGenre) {
        val cleanName = artistName.trim().ifEmpty { "Alex Mercer" }
        val totalStartingFans = genre.startingFans + background.bonusFans
        viewModelScope.launch {
            val newCareer = CareerEntity(
                artistName = cleanName,
                originPersona = background.title,
                genre = genre,
                currentDayIndex = 0,
                cash = background.startingCash,
                totalEarnings = background.startingCash,
                fans = totalStartingFans,
                fame = background.startingFame,
                peakFameReached = background.startingFame,
                credibility = (50 + background.credibilityBonus).coerceIn(20, 90),
                energy = 100,
                hypeBonus = 12,
                songwritingSkill = (22 + background.songwritingBonus).coerceIn(10, 90),
                productionSkill = (20 + background.productionBonus).coerceIn(10, 90),
                performanceSkill = (22 + background.performanceBonus).coerceIn(10, 90),
                marketingSkill = (18 + background.marketingBonus).coerceIn(10, 90),
                backgroundTier = background.tier
            )
            val openingEvent = FeedEventEntity(
                careerId = 0L,
                year = SimulationEngine.START_YEAR,
                month = 1,
                category = "CAREER",
                title = "Y2K Debut: $cleanName (${background.title})",
                description = "January 2000. Starting in ${genre.displayName} with ${background.tagline.lowercase()}",
                impactSummary = "${SimulationEngine.formatMoney(background.startingCash)} • ${SimulationEngine.formatCount(totalStartingFans)} fans • ${background.leverageBadge}"
            )
            repository.startNewCareer(newCareer, openingEvent)
            labelOffers.value = SimulationEngine.generateLabelOffers(newCareer)
            currentTab.value = AppTab.FEED
            isPlaying.value = true
            completedCareerSummary.value = null
            releaseBreakdown.value = null
            activeDilemma.value = null
            pendingMilestoneDilemma.value = null
        }
    }

    fun produceAndRelease(
        type: ReleaseType,
        title: String,
        theme: String,
        hookSlider: Int,
        lyricsSlider: Int,
        productionSlider: Int,
        marketingSlider: Int,
        selectedSingleIdsForAlbum: List<Long>
    ) {
        viewModelScope.launch {
            val career = repository.getActiveCareerOnce() ?: return@launch
            val studio = SimulationEngine.getStudioTier(career.studioTier)
            val trackCount = if (type == ReleaseType.SINGLE) 1 else (selectedSingleIdsForAlbum.size + 6).coerceIn(6, 12)
            val cost = if (type == ReleaseType.SINGLE) {
                studio.singleCost
            } else {
                studio.albumBaseCost + (trackCount * 350L)
            }
            val energyRequired = if (type == ReleaseType.SINGLE) 18 else 32

            if (career.cash < cost) {
                statusBannerMessage.value = "Not enough cash (${SimulationEngine.formatMoney(cost)} needed). Perform a gig or wait for royalties."
                return@launch
            }
            if (career.energy < energyRequired) {
                statusBannerMessage.value = "Too exhausted ($energyRequired Energy needed). Take a Rest day or advance time."
                return@launch
            }

            val recentReleases = repository.getReleasesOnce(career.id)
            val cleanTitle = title.trim().ifEmpty {
                SimulationEngine.generateRandomTitle(career.genre, type, theme)
            }

            val result = SimulationEngine.evaluateRelease(
                career = career,
                type = type,
                title = cleanTitle,
                theme = theme,
                hookSlider = hookSlider,
                lyricsSlider = lyricsSlider,
                productionSlider = productionSlider,
                marketingSlider = marketingSlider,
                trackCount = trackCount,
                recentReleases = recentReleases,
                productionCost = cost
            )

            repository.insertRelease(result.release, selectedSingleIdsForAlbum)

            val netCash = career.cash - cost + result.release.grossRevenue
            val nextFame = (career.fame + result.fameDelta).coerceIn(0, 100)
            val isHitSingle = type == ReleaseType.SINGLE &&
                result.release.peakChartPosition <= SimulationEngine.HIT_SINGLE_CUTOFF

            val date = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)

            // Handle label contract fulfillment
            var nextLabelName = career.signedLabelName
            var nextLabelCut = career.labelCutPercent
            var nextLabelBoost = career.labelMarketingBoost
            var nextLabelLeft = career.labelReleasesLeft
            var contractJustEnded = false
            if (nextLabelName != null && nextLabelLeft > 0) {
                nextLabelLeft -= 1
                if (nextLabelLeft == 0) {
                    contractJustEnded = true
                    nextLabelName = null
                    nextLabelCut = 0
                    nextLabelBoost = 0
                }
            }

            // Detect pivotal BitLife career milestone (queued to appear right after Release Breakdown)
            val seenMilestones = career.triggeredMilestones.split(",").filter { it.isNotBlank() }.toMutableSet()
            var milestoneToQueue: String? = null
            when {
                result.release.peakChartPosition == 1 && "FIRST_NUMBER_ONE" !in seenMilestones -> {
                    seenMilestones += "FIRST_NUMBER_ONE"
                    milestoneToQueue = "FIRST_NUMBER_ONE"
                }
                isHitSingle && "FIRST_HIT_INTERVIEW" !in seenMilestones -> {
                    seenMilestones += "FIRST_HIT_INTERVIEW"
                    milestoneToQueue = "FIRST_HIT_INTERVIEW"
                }
                type == ReleaseType.ALBUM && "DEBUT_ALBUM_PRESS" !in seenMilestones -> {
                    seenMilestones += "DEBUT_ALBUM_PRESS"
                    milestoneToQueue = "DEBUT_ALBUM_PRESS"
                }
            }

            val updatedCareer = career.copy(
                cash = netCash,
                totalEarnings = career.totalEarnings + result.release.grossRevenue,
                fans = (career.fans + result.fansGained).coerceAtLeast(0L),
                fame = nextFame,
                peakFameReached = maxOf(career.peakFameReached, nextFame),
                hasHadHit = career.hasHadHit || isHitSingle,
                lastHitDayIndex = if (isHitSingle) career.currentDayIndex else career.lastHitDayIndex,
                credibility = (career.credibility + result.credibilityDelta).coerceIn(0, 100),
                energy = (career.energy - energyRequired).coerceIn(0, 100),
                hypeBonus = (career.hypeBonus - 8).coerceIn(0, 50),
                songwritingSkill = (career.songwritingSkill + 1).coerceAtMost(100),
                productionSkill = (career.productionSkill + 1).coerceAtMost(100),
                signedLabelName = nextLabelName,
                labelCutPercent = nextLabelCut,
                labelMarketingBoost = nextLabelBoost,
                labelReleasesLeft = nextLabelLeft,
                triggeredMilestones = seenMilestones.joinToString(",")
            )
            repository.updateCareer(updatedCareer)

            if (contractJustEnded) {
                repository.addFeedEvent(
                    FeedEventEntity(
                        careerId = career.id,
                        year = date.year,
                        month = date.month,
                        category = "CAREER",
                        title = "Label Contract Fulfilled: Free Agent",
                        description = "You completed all committed releases with ${career.signedLabelName}. You now keep 100% of new royalties or can field fresh label offers in Career.",
                        impactSummary = "100% Independent • New offers unlocked"
                    )
                )
                labelOffers.value = SimulationEngine.generateLabelOffers(updatedCareer)
            }

            if (milestoneToQueue != null) {
                pendingMilestoneDilemma.value = SimulationEngine.generateMilestoneDilemma(
                    milestoneKey = milestoneToQueue,
                    career = updatedCareer,
                    contextTitle = cleanTitle
                )
            }

            val rankText = if (result.release.peakChartPosition < 999) {
                "#${result.release.peakChartPosition}"
            } else {
                "Uncharted"
            }
            repository.addFeedEvent(
                FeedEventEntity(
                    careerId = career.id,
                    year = date.year,
                    month = date.month,
                    category = "RELEASE",
                    title = "Released ${type.label}: \"$cleanTitle\"",
                    description = "${result.release.receptionArchetype.title} — ${result.release.receptionArchetype.description}",
                    impactSummary = "Peak $rankText • Critics ${result.release.criticScore}/100 • +${SimulationEngine.formatMoney(result.release.grossRevenue)}"
                )
            )

            releaseBreakdown.value = ReleaseBreakdownUi(
                release = result.release,
                fansGained = result.fansGained,
                fameDelta = result.fameDelta,
                credibilityDelta = result.credibilityDelta,
                quotes = result.publicationQuotes,
                titleAnalysis = result.titleAnalysis
            )
        }
    }

    fun performLifeAction(actionId: String) {
        viewModelScope.launch {
            val career = repository.getActiveCareerOnce() ?: return@launch
            val date = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)

            when (actionId) {
                "gig" -> {
                    if (career.energy < 20) {
                        statusBannerMessage.value = "Need at least 20 Energy to play a live show."
                        return@launch
                    }
                    val payout = 750L + (career.fame * 95L) + (career.performanceSkill * 22L)
                    val fansGain = 180L + (career.fame * 25L)
                    val updated = career.copy(
                        cash = career.cash + payout,
                        totalEarnings = career.totalEarnings + payout,
                        fans = career.fans + fansGain,
                        energy = (career.energy - 20).coerceAtLeast(0),
                        performanceSkill = (career.performanceSkill + 2).coerceAtMost(100),
                        hypeBonus = (career.hypeBonus + 4).coerceAtMost(50)
                    )
                    repository.updateCareer(updated)
                    repository.addFeedEvent(
                        FeedEventEntity(
                            careerId = career.id,
                            year = date.year,
                            month = date.month,
                            category = "LIFE",
                            title = "Played Local ${career.genre.displayName} Show",
                            description = "Tight live set energized the room and tightened your stage presence.",
                            impactSummary = "+${SimulationEngine.formatMoney(payout)} • +${SimulationEngine.formatCount(fansGain)} fans • +2 Performance"
                        )
                    )
                }
                "practice" -> {
                    if (career.energy < 15) {
                        statusBannerMessage.value = "Too tired to practice effectively. Rest first."
                        return@launch
                    }
                    val updated = career.copy(
                        energy = (career.energy - 15).coerceAtLeast(0),
                        songwritingSkill = (career.songwritingSkill + 2).coerceAtMost(100),
                        productionSkill = (career.productionSkill + 2).coerceAtMost(100),
                        credibility = (career.credibility + 1).coerceAtMost(100)
                    )
                    repository.updateCareer(updated)
                    statusBannerMessage.value = "+2 Songwriting, +2 Production Craft!"
                }
                "promo" -> {
                    if (career.cash < 600L) {
                        statusBannerMessage.value = "Promo push costs $600."
                        return@launch
                    }
                    val updated = career.copy(
                        cash = career.cash - 600L,
                        marketingSkill = (career.marketingSkill + 2).coerceAtMost(100),
                        hypeBonus = (career.hypeBonus + 12).coerceAtMost(50),
                        fans = career.fans + 320L + (career.fame * 18L)
                    )
                    repository.updateCareer(updated)
                    statusBannerMessage.value = "Press & promo campaign boosted Rollout Hype!"
                }
                "rest" -> {
                    val updated = career.copy(
                        energy = (career.energy + 40).coerceAtMost(100)
                    )
                    repository.updateCareer(updated)
                    statusBannerMessage.value = "Recharged +40 Energy."
                }
            }
        }
    }

    fun upgradeStudio(tier: StudioTier) {
        viewModelScope.launch {
            val career = repository.getActiveCareerOnce() ?: return@launch
            if (career.studioTier >= tier.tierIndex) return@launch
            if (career.cash < tier.upgradeCost) {
                statusBannerMessage.value = "Need ${SimulationEngine.formatMoney(tier.upgradeCost)} to unlock ${tier.title}."
                return@launch
            }
            val date = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)
            repository.updateCareer(
                career.copy(
                    cash = career.cash - tier.upgradeCost,
                    studioTier = tier.tierIndex,
                    credibility = (career.credibility + 4).coerceAtMost(100)
                )
            )
            repository.addFeedEvent(
                FeedEventEntity(
                    careerId = career.id,
                    year = date.year,
                    month = date.month,
                    category = "CAREER",
                    title = "Upgraded to ${tier.title}",
                    description = tier.subtitle,
                    impactSummary = "-${SimulationEngine.formatMoney(tier.upgradeCost)} • +${tier.qualityBonus.toInt()} Studio Quality"
                )
            )
        }
    }

    fun resolveDilemmaChoice(choice: DilemmaChoice) {
        val dilemma = activeDilemma.value ?: return
        activeDilemma.value = null
        viewModelScope.launch {
            val career = repository.getActiveCareerOnce() ?: return@launch
            val date = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)
            // Safeguard: dilemmas never subtract fame or push cash into ruin
            val safeFameDelta = choice.fameDelta.coerceAtLeast(0)
            val nextFame = (career.fame + safeFameDelta).coerceIn(0, 100)
            val nextCash = if (choice.cashDelta < 0L) {
                (career.cash + choice.cashDelta).coerceAtLeast(0L)
            } else {
                career.cash + choice.cashDelta
            }
            val updated = career.copy(
                cash = nextCash,
                totalEarnings = career.totalEarnings + choice.cashDelta.coerceAtLeast(0L),
                fans = (career.fans + choice.fansDelta).coerceAtLeast(0L),
                fame = nextFame,
                peakFameReached = maxOf(career.peakFameReached, nextFame),
                credibility = (career.credibility + choice.credibilityDelta).coerceIn(0, 100),
                energy = (career.energy + choice.energyDelta).coerceIn(0, 100),
                hypeBonus = (career.hypeBonus + choice.hypeDelta).coerceIn(0, 50),
                legacyScoreModifier = career.legacyScoreModifier + choice.legacyScoreDelta
            )
            repository.updateCareer(updated)
            repository.addFeedEvent(
                FeedEventEntity(
                    careerId = career.id,
                    year = date.year,
                    month = date.month,
                    category = "LIFE",
                    title = "${dilemma.title}: ${choice.label}",
                    description = choice.outcomeSummary,
                    impactSummary = choice.hint
                )
            )
        }
    }

    fun retireEarlyToHallOfFame() {
        viewModelScope.launch {
            val career = repository.getActiveCareerOnce() ?: return@launch
            val releases = repository.getReleasesOnce(career.id)
            val entry = SimulationEngine.buildHallOfFameEntry(career, releases)
            repository.archiveCareerToHallOfFame(career, entry)
            completedCareerSummary.value = entry
        }
    }

    private suspend fun advanceDaysInternal(days: Int) {
        val career = repository.getActiveCareerOnce() ?: return
        if (career.isCompleted) return

        val oldDate = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)
        val nextDay = (career.currentDayIndex + days).coerceAtMost(SimulationEngine.MAX_CAREER_DAYS)
        val newDate = SimulationEngine.dayIndexToEraDate(nextDay)

        val wasFallingOff = SimulationEngine.getFallOffStatus(career).isFallingOff
        val decayedFame = SimulationEngine.calculateFallOffFameAfterAdvance(career, career.currentDayIndex, nextDay)

        var updatedCareer = career.copy(
            currentDayIndex = nextDay,
            fame = decayedFame,
            energy = (career.energy + (days * 2)).coerceAtMost(100)
        )

        // Monthly Living & Studio Upkeep Expense
        if (newDate.month != oldDate.month || newDate.year != oldDate.year) {
            val monthsCrossed = ((newDate.year - oldDate.year) * 12 + (newDate.month - oldDate.month)).coerceAtLeast(1)
            val upkeep = SimulationEngine.calculateMonthlyExpenses(updatedCareer) * monthsCrossed
            updatedCareer = updatedCareer.copy(
                cash = (updatedCareer.cash - upkeep).coerceAtLeast(-15_000L)
            )
            repository.addFeedEvent(
                FeedEventEntity(
                    careerId = career.id,
                    year = newDate.year,
                    month = newDate.month,
                    category = "CAREER",
                    title = "Monthly Studio & Living Upkeep",
                    description = "Rent, gear maintenance, and living costs billed for the month.",
                    impactSummary = "-${SimulationEngine.formatMoney(upkeep)}"
                )
            )
        }

        val seenMilestones = updatedCareer.triggeredMilestones.split(",").filter { it.isNotBlank() }.toMutableSet()
        var milestoneDilemmaToShow: LifeDilemma? = null

        // Notify once when Hit Fall-Off begins & trigger logical Comeback Dilemma
        val nowFallingOff = SimulationEngine.getFallOffStatus(updatedCareer).isFallingOff
        if (!wasFallingOff && nowFallingOff) {
            val floor = SimulationEngine.calculateFameFloor(updatedCareer)
            repository.addFeedEvent(
                FeedEventEntity(
                    careerId = career.id,
                    year = newDate.year,
                    month = newDate.month,
                    category = "CHART",
                    title = "Hit Momentum Cooling Off",
                    description = "It has been 120 days since your last Top 40 single. Without a fresh hit single, your fame is starting to fall off (albums don't reset the single clock).",
                    impactSummary = "Fame decaying toward legacy floor ($floor/100)"
                )
            )
            if ("FIRST_FALL_OFF" !in seenMilestones && activeDilemma.value == null && releaseBreakdown.value == null) {
                seenMilestones += "FIRST_FALL_OFF"
                milestoneDilemmaToShow = SimulationEngine.generateMilestoneDilemma("FIRST_FALL_OFF", updatedCareer)
            }
        }

        // Check weekly boundaries crossed
        val oldWeek = career.currentDayIndex / 7
        val newWeek = nextDay / 7
        if (newWeek > oldWeek) {
            val releases = repository.getReleasesOnce(career.id)
            val weeklyTick = SimulationEngine.processWeeklyCatalogTick(updatedCareer, releases)
            repository.updateReleases(weeklyTick.updatedReleases)
            updatedCareer = updatedCareer.copy(
                cash = updatedCareer.cash + weeklyTick.royaltyEarnings,
                totalEarnings = updatedCareer.totalEarnings + weeklyTick.royaltyEarnings,
                fans = updatedCareer.fans + weeklyTick.newFans
            )
        }

        // Era Transition Feed Event + Era Milestone Dilemma
        if (newDate.eraPhase != oldDate.eraPhase) {
            repository.addFeedEvent(
                FeedEventEntity(
                    careerId = career.id,
                    year = newDate.year,
                    month = newDate.month,
                    category = "ERA",
                    title = "Industry Shift: ${newDate.eraPhase.title}",
                    description = newDate.eraPhase.economyDescription,
                    impactSummary = newDate.eraPhase.yearsLabel
                )
            )
            val eraKey = "ERA_${newDate.eraPhase.name}"
            if (eraKey !in seenMilestones && milestoneDilemmaToShow == null && activeDilemma.value == null && releaseBreakdown.value == null) {
                seenMilestones += eraKey
                milestoneDilemmaToShow = SimulationEngine.generateMilestoneDilemma(eraKey, updatedCareer)
            }
        }

        updatedCareer = updatedCareer.copy(triggeredMilestones = seenMilestones.joinToString(","))

        // Year-end milestone check
        if (newDate.year > oldDate.year && nextDay < SimulationEngine.MAX_CAREER_DAYS) {
            val trend = SimulationEngine.getGenreTrendMultiplier(updatedCareer.genre, newDate.year)
            val heatLabel = SimulationEngine.describeTrendHeat(trend)
            repository.addFeedEvent(
                FeedEventEntity(
                    careerId = career.id,
                    year = newDate.year,
                    month = newDate.month,
                    category = "ERA",
                    title = "Happy ${newDate.year} — ${updatedCareer.genre.displayName} Outlook",
                    description = "Another year in music begins. ${updatedCareer.genre.displayName} is currently \"$heatLabel\" in the ${newDate.eraPhase.title}.",
                    impactSummary = "Cash ${SimulationEngine.formatMoney(updatedCareer.cash)} • ${SimulationEngine.formatCount(updatedCareer.fans)} fans"
                )
            )
        }

        // Show milestone dilemma if triggered; otherwise periodic BitLife dilemma every ~55 days
        val oldCycle = career.currentDayIndex / 55
        val newCycle = nextDay / 55
        if (nextDay < SimulationEngine.MAX_CAREER_DAYS && activeDilemma.value == null && releaseBreakdown.value == null) {
            if (milestoneDilemmaToShow != null) {
                activeDilemma.value = milestoneDilemmaToShow
            } else if (newCycle > oldCycle) {
                activeDilemma.value = SimulationEngine.generateBitLifeDilemma(updatedCareer)
            }
        }

        // 2030 Finale check (30-year journey complete)
        if (nextDay >= SimulationEngine.MAX_CAREER_DAYS) {
            val releases = repository.getReleasesOnce(career.id)
            val entry = SimulationEngine.buildHallOfFameEntry(updatedCareer, releases)
            repository.archiveCareerToHallOfFame(updatedCareer, entry)
            completedCareerSummary.value = entry
        } else {
            repository.updateCareer(updatedCareer)
        }
    }
}
