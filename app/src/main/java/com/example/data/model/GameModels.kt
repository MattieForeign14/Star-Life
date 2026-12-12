package com.example.data.model

enum class MusicGenre(
    val displayName: String,
    val tagline: String,
    val y2kClimate: String,
    val startingFans: Long,
    val idealHook: Int,
    val idealLyrics: Int,
    val idealProduction: Int,
    val idealMarketing: Int,
    val chartCeilingBonus: Float,
    val criticCeilingBonus: Float
) {
    POP(
        displayName = "Pop",
        tagline = "Radio hooks, sleek choreography, and global crossover appeal.",
        y2kClimate = "TRL & Teen Pop Boom (Hot Market)",
        startingFans = 1_200L,
        idealHook = 38,
        idealLyrics = 18,
        idealProduction = 24,
        idealMarketing = 20,
        chartCeilingBonus = 1.12f,
        criticCeilingBonus = 0.94f
    ),
    HIP_HOP(
        displayName = "Hip-Hop / Rap",
        tagline = "Heavy drums, sharp wordplay, mixtapes, and cultural dominance.",
        y2kClimate = "Bling & Southern Wave (Rising Fast)",
        startingFans = 950L,
        idealHook = 28,
        idealLyrics = 32,
        idealProduction = 25,
        idealMarketing = 15,
        chartCeilingBonus = 1.08f,
        criticCeilingBonus = 1.04f
    ),
    ROCK_INDIE(
        displayName = "Rock / Indie",
        tagline = "Guitars, gritty basements, festival circuits, and critical lore.",
        y2kClimate = "Garage Revival Brewing (Steady)",
        startingFans = 800L,
        idealHook = 22,
        idealLyrics = 33,
        idealProduction = 35,
        idealMarketing = 10,
        chartCeilingBonus = 0.92f,
        criticCeilingBonus = 1.12f
    ),
    ELECTRONIC(
        displayName = "Electronic / EDM",
        tagline = "Analog synths, warehouse raves, festival drops, and club anthems.",
        y2kClimate = "Underground Clubs (Niche Start)",
        startingFans = 700L,
        idealHook = 30,
        idealLyrics = 10,
        idealProduction = 42,
        idealMarketing = 18,
        chartCeilingBonus = 0.98f,
        criticCeilingBonus = 1.03f
    ),
    RNB_SOUL(
        displayName = "R&B / Soul",
        tagline = "Velvet vocals, late-night grooves, and timeless vocal arrangements.",
        y2kClimate = "Golden 2000s R&B Wave (Strong)",
        startingFans = 900L,
        idealHook = 26,
        idealLyrics = 30,
        idealProduction = 32,
        idealMarketing = 12,
        chartCeilingBonus = 1.02f,
        criticCeilingBonus = 1.08f
    ),
    METAL_PUNK(
        displayName = "Metal / Punk",
        tagline = "Distortion, mosh pits, Warped-era tours, and fiercely loyal fans.",
        y2kClimate = "Nu-Metal & Pop-Punk Peak (Hot)",
        startingFans = 750L,
        idealHook = 18,
        idealLyrics = 32,
        idealProduction = 40,
        idealMarketing = 10,
        chartCeilingBonus = 0.88f,
        criticCeilingBonus = 1.09f
    )
}

enum class ReleaseType(val label: String) {
    SINGLE("Single"),
    ALBUM("Album")
}

enum class ArtistBackground(
    val title: String,
    val tagline: String,
    val tier: Int, // 1..4 (higher tier -> stronger label offers)
    val startingCash: Long,
    val startingFame: Int,
    val bonusFans: Long,
    val songwritingBonus: Int,
    val productionBonus: Int,
    val performanceBonus: Int,
    val marketingBonus: Int,
    val credibilityBonus: Int,
    val leverageBadge: String
) {
    BEDROOM_PRODIGY(
        title = "Bedroom Prodigy",
        tagline = "Cracked DAW, late-night headphones, zero industry ties.",
        tier = 1,
        startingCash = 3_000L,
        startingFame = 6,
        bonusFans = 0L,
        songwritingBonus = 2,
        productionBonus = 5,
        performanceBonus = 0,
        marketingBonus = 0,
        credibilityBonus = 4,
        leverageBadge = "DIY Leverage"
    ),
    BASEMENT_VETERAN(
        title = "Basement Band Veteran",
        tagline = "Hundreds of sweaty club gigs and a loyal hometown crowd.",
        tier = 1,
        startingCash = 3_800L,
        startingFame = 8,
        bonusFans = 400L,
        songwritingBonus = 2,
        productionBonus = 1,
        performanceBonus = 6,
        marketingBonus = 2,
        credibilityBonus = 5,
        leverageBadge = "Indie Buzz"
    ),
    CONSERVATORY_VIRTUOSO(
        title = "Conservatory Dropout",
        tagline = "Classical theory meets modern hooks; respected by A&Rs.",
        tier = 2,
        startingCash = 5_500L,
        startingFame = 10,
        bonusFans = 500L,
        songwritingBonus = 9,
        productionBonus = 6,
        performanceBonus = 3,
        marketingBonus = 0,
        credibilityBonus = 10,
        leverageBadge = "Prestige Leverage"
    ),
    MIXTAPE_PHENOM(
        title = "Underground Mixtape Phenom",
        tagline = "Bootleg CDs & forum hype turned you into an open secret.",
        tier = 2,
        startingCash = 6_200L,
        startingFame = 13,
        bonusFans = 1_400L,
        songwritingBonus = 4,
        productionBonus = 3,
        performanceBonus = 4,
        marketingBonus = 8,
        credibilityBonus = 4,
        leverageBadge = "Street Leverage"
    ),
    VIRAL_TEEN_STAR(
        title = "Viral Teen Sensation",
        tagline = "Early internet fame & TV spot gave labels instant FOMO.",
        tier = 3,
        startingCash = 11_000L,
        startingFame = 19,
        bonusFans = 4_200L,
        songwritingBonus = 2,
        productionBonus = 2,
        performanceBonus = 7,
        marketingBonus = 12,
        credibilityBonus = -2,
        leverageBadge = "High Commercial Leverage"
    ),
    MUSIC_ROYALTY(
        title = "Music Royalty Legacy",
        tagline = "Born backstage with famous parents and executive phone numbers.",
        tier = 4,
        startingCash = 20_000L,
        startingFame = 24,
        bonusFans = 7_500L,
        songwritingBonus = 5,
        productionBonus = 6,
        performanceBonus = 6,
        marketingBonus = 10,
        credibilityBonus = -4,
        leverageBadge = "Elite Major Leverage"
    )
}

data class LabelDealOffer(
    val labelName: String,
    val tierLabel: String,
    val advanceCash: Long,
    val labelCutPercent: Int, // 12..38 (player keeps 62..88%)
    val marketingBoost: Int, // +4..+18 commercial rollout boost
    val contractReleases: Int, // 2..4 releases
    val pitchSummary: String
)

enum class ReceptionArchetype(
    val title: String,
    val description: String
) {
    INSTANT_CLASSIC(
        title = "Instant Classic",
        description = "Rare alignment: dominated the charts AND floored critics."
    ),
    CHART_SMASH(
        title = "Chart Smash",
        description = "Massive commercial hit with heavy rotation, though critics stayed divided."
    ),
    CRITIC_DARLING(
        title = "Critic Darling",
        description = "Adored by publications and purists, even if mainstream radio passed."
    ),
    SLEEPER_HIT(
        title = "Cult Favorite",
        description = "Built steady word-of-mouth traction and respectable reviews."
    ),
    SOLID_CUT(
        title = "Solid Catalog Cut",
        description = "Satisfied core fans without breaking wide into the mainstream."
    ),
    COMMERCIAL_FLOP(
        title = "Cold Reception",
        description = "Missed the cultural moment—both charts and critics tuned out."
    )
}

enum class StudioTier(
    val tierIndex: Int,
    val title: String,
    val subtitle: String,
    val upgradeCost: Long,
    val singleCost: Long,
    val albumBaseCost: Long,
    val qualityBonus: Float
) {
    BEDROOM_4TRACK(
        tierIndex = 0,
        title = "Bedroom 4-Track",
        subtitle = "Cramped desk, USB mic, raw passion.",
        upgradeCost = 0L,
        singleCost = 400L,
        albumBaseCost = 1_800L,
        qualityBonus = 0f
    ),
    INDIE_LOFT(
        tierIndex = 1,
        title = "Indie Loft Studio",
        subtitle = "Treated vocal booth, warm preamps, local engineer.",
        upgradeCost = 12_000L,
        singleCost = 1_500L,
        albumBaseCost = 6_500L,
        qualityBonus = 9f
    ),
    PRO_STUDIO(
        tierIndex = 2,
        title = "Commercial Pro Room",
        subtitle = "SSL console, session players, major label mastering.",
        upgradeCost = 65_000L,
        singleCost = 5_000L,
        albumBaseCost = 22_000L,
        qualityBonus = 18f
    ),
    LEGENDARY_SSL(
        tierIndex = 3,
        title = "Iconic Sound Compound",
        subtitle = "Bespoke acoustics, A-list co-producers, global rollout.",
        upgradeCost = 280_000L,
        singleCost = 14_000L,
        albumBaseCost = 65_000L,
        qualityBonus = 27f
    )
}

enum class EraPhase(
    val title: String,
    val yearsLabel: String,
    val economyDescription: String,
    val singleRoyaltyRate: Double,
    val albumRoyaltyRate: Double,
    val albumDemandMultiplier: Float
) {
    PHYSICAL_CD(
        title = "Physical CD Boom",
        yearsLabel = "2000–2005",
        economyDescription = "CDs rule retail shelves. Albums drive huge margins; radio & MTV dictate the Hot 100.",
        singleRoyaltyRate = 1.65,
        albumRoyaltyRate = 9.50,
        albumDemandMultiplier = 1.35f
    ),
    DIGITAL_DOWNLOAD(
        title = "Digital Download Shift",
        yearsLabel = "2006–2012",
        economyDescription = "99¢ downloads unbundle the album. Catchy singles surge while piracy squeezes CD margins.",
        singleRoyaltyRate = 0.85,
        albumRoyaltyRate = 5.40,
        albumDemandMultiplier = 1.00f
    ),
    STREAMING_BOOM(
        title = "Streaming & Viral Era",
        yearsLabel = "2013–2021",
        economyDescription = "Playlists and viral algorithms reward constant single drops and long-tail catalog streams.",
        singleRoyaltyRate = 0.0042,
        albumRoyaltyRate = 0.0038,
        albumDemandMultiplier = 0.86f
    ),
    HYPER_FRAGMENTED(
        title = "Short-Form & Creator Era",
        yearsLabel = "2022–2030",
        economyDescription = "15-second hooks spark overnight chart spikes, while superfans pay premium for vinyl & lore.",
        singleRoyaltyRate = 0.0048,
        albumRoyaltyRate = 0.0045,
        albumDemandMultiplier = 0.94f
    )
}

data class DilemmaChoice(
    val id: String,
    val label: String,
    val hint: String,
    val cashDelta: Long = 0L,
    val fansDelta: Long = 0L,
    val fameDelta: Int = 0, // Always >= 0 (dilemmas never subtract fame)
    val credibilityDelta: Int = 0,
    val energyDelta: Int = 0,
    val hypeDelta: Int = 0,
    val legacyScoreDelta: Long = 0L,
    val outcomeSummary: String
)

data class LifeDilemma(
    val id: String,
    val category: String,
    val title: String,
    val prompt: String,
    val choices: List<DilemmaChoice>
)

data class ChartRow(
    val rank: Int,
    val title: String,
    val artistName: String,
    val genre: String,
    val isPlayer: Boolean,
    val weeksOnChart: Int,
    val criticScore: Int
)

data class EraDate(
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int, // 1..30/31
    val dayIndex: Int,
    val eraPhase: EraPhase
) {
    val shortLabel: String
        get() {
            val m = MONTH_NAMES.getOrElse(month - 1) { "Jan" }
            return "$m $year"
        }

    val fullLabel: String
        get() {
            val m = MONTH_NAMES.getOrElse(month - 1) { "Jan" }
            return "$m $dayOfMonth, $year"
        }

    companion object {
        private val MONTH_NAMES = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
    }
}
