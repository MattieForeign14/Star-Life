package com.example.engine

import com.example.data.local.CareerEntity
import com.example.data.local.FeedEventEntity
import com.example.data.local.HallOfFameEntity
import com.example.data.local.ReleaseEntity
import com.example.data.model.ChartRow
import com.example.data.model.DilemmaChoice
import com.example.data.model.EraDate
import com.example.data.model.EraPhase
import com.example.data.model.LabelDealOffer
import com.example.data.model.LifeDilemma
import com.example.data.model.MusicGenre
import com.example.data.model.ReceptionArchetype
import com.example.data.model.ReleaseType
import com.example.data.model.StudioTier
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object SimulationEngine {

    const val START_YEAR = 2000
    const val MAX_CAREER_DAYS = 30 * 365 // Jan 1, 2000 -> Jan 1, 2030 (30 years)
    const val YEAR_DURATION_MS = 36L * 60L * 1000L // 36 real minutes per 1 in-game year
    const val DAY_TICK_MS_1X = YEAR_DURATION_MS / 365L // ~5917 ms per in-game day
    const val HIT_SINGLE_CUTOFF = 40 // Top 40 Single starts/resets the hit momentum timer
    const val HIT_GRACE_DAYS = 120 // 120 in-game days (~4 months) before Fall-Off begins

    private val DAYS_IN_MONTH = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

    fun dayIndexToEraDate(dayIndex: Int): EraDate {
        val clamped = dayIndex.coerceIn(0, MAX_CAREER_DAYS)
        val yearOffset = clamped / 365
        val year = START_YEAR + yearOffset
        var remainingDays = clamped % 365
        var month = 1
        for (i in DAYS_IN_MONTH.indices) {
            if (remainingDays < DAYS_IN_MONTH[i]) {
                month = i + 1
                break
            }
            remainingDays -= DAYS_IN_MONTH[i]
        }
        val dayOfMonth = remainingDays + 1
        return EraDate(
            year = year,
            month = month,
            dayOfMonth = dayOfMonth,
            dayIndex = clamped,
            eraPhase = eraPhaseForYear(year)
        )
    }

    fun eraPhaseForYear(year: Int): EraPhase = when {
        year <= 2005 -> EraPhase.PHYSICAL_CD
        year <= 2012 -> EraPhase.DIGITAL_DOWNLOAD
        year <= 2021 -> EraPhase.STREAMING_BOOM
        else -> EraPhase.HYPER_FRAGMENTED
    }

    /**
     * Returns market demand multiplier (0.70..1.38) for each genre across 2000–2030.
     */
    fun getGenreTrendMultiplier(genre: MusicGenre, year: Int): Float {
        return when (genre) {
            MusicGenre.POP -> when {
                year in 2000..2003 -> 1.28f
                year in 2004..2007 -> 1.02f
                year in 2008..2013 -> 1.32f
                year in 2014..2018 -> 1.10f
                year in 2019..2025 -> 1.24f
                else -> 1.12f
            }
            MusicGenre.HIP_HOP -> when {
                year in 2000..2005 -> 1.18f
                year in 2006..2012 -> 1.05f
                year in 2013..2022 -> 1.36f
                year in 2023..2026 -> 1.16f
                else -> 1.22f
            }
            MusicGenre.ROCK_INDIE -> when {
                year in 2000..2006 -> 1.24f
                year in 2007..2013 -> 1.18f
                year in 2014..2021 -> 0.80f
                year in 2022..2025 -> 0.96f
                else -> 1.16f
            }
            MusicGenre.ELECTRONIC -> when {
                year in 2000..2004 -> 0.86f
                year in 2005..2009 -> 1.00f
                year in 2010..2015 -> 1.34f
                year in 2016..2021 -> 0.95f
                else -> 1.24f
            }
            MusicGenre.RNB_SOUL -> when {
                year in 2000..2006 -> 1.26f
                year in 2007..2012 -> 0.94f
                year in 2013..2019 -> 1.16f
                year in 2020..2025 -> 1.06f
                else -> 1.20f
            }
            MusicGenre.METAL_PUNK -> when {
                year in 2000..2006 -> 1.24f
                year in 2007..2014 -> 0.88f
                year in 2015..2019 -> 0.78f
                year in 2020..2025 -> 0.98f
                else -> 1.14f
            }
        }
    }

    fun describeTrendHeat(multiplier: Float): String = when {
        multiplier >= 1.25f -> "Peak Wave"
        multiplier >= 1.10f -> "Surging"
        multiplier >= 0.94f -> "Steady"
        else -> "Underground"
    }

    fun getThemesForGenre(genre: MusicGenre): List<Pair<String, Float>> {
        // Pair of (Theme Name, Synergy Multiplier for critic + commercial fit)
        return when (genre) {
            MusicGenre.POP -> listOf(
                "Summer Heartbreak" to 1.12f,
                "Neon Dancefloor" to 1.11f,
                "Fame & Paparazzi" to 1.07f,
                "Youth Nostalgia" to 1.09f,
                "Late-Night Confession" to 1.06f,
                "First Crush" to 1.10f,
                "Club Euphoria" to 1.11f,
                "Breakup Anthem" to 1.12f,
                "Hollywood Dreams" to 1.07f,
                "Midnight Drive" to 1.09f,
                "Toxic Romance" to 1.08f,
                "Self-Love Comeback" to 1.10f
            )
            MusicGenre.HIP_HOP -> listOf(
                "City Ambition" to 1.12f,
                "Street Chronicles" to 1.10f,
                "Luxury & Triumph" to 1.07f,
                "Industry Politics" to 1.08f,
                "Midnight Reflections" to 1.06f,
                "Empire & Legacy" to 1.10f,
                "Block Party" to 1.08f,
                "Cold Betrayal" to 1.07f
            )
            MusicGenre.ROCK_INDIE -> listOf(
                "Suburban Escape" to 1.12f,
                "Analog Melancholy" to 1.10f,
                "Modern Alienation" to 1.09f,
                "Basement Anthem" to 1.06f,
                "Roadtrip Horizon" to 1.05f,
                "Static & Youth" to 1.08f,
                "Rainy Metropolis" to 1.07f,
                "Electric Rebellion" to 1.09f
            )
            MusicGenre.ELECTRONIC -> listOf(
                "Warehouse Euphoria" to 1.13f,
                "Cybernetic Pulse" to 1.10f,
                "Sunrise Afterhours" to 1.08f,
                "Bassline Overload" to 1.07f,
                "Digital Ghost" to 1.06f,
                "Laser Mirage" to 1.09f,
                "Hyperdrive Club" to 1.11f,
                "Deep Space Drift" to 1.07f
            )
            MusicGenre.RNB_SOUL -> listOf(
                "Velvet Romance" to 1.13f,
                "Slow-Burn Desire" to 1.10f,
                "Healing & Grace" to 1.09f,
                "2AM Voicemail" to 1.08f,
                "Sunday Testimony" to 1.06f,
                "Candlelight Confessions" to 1.11f,
                "Silk & Heartache" to 1.09f,
                "Golden Hour Groove" to 1.08f
            )
            MusicGenre.METAL_PUNK -> listOf(
                "System Collapse" to 1.12f,
                "Internal Storm" to 1.10f,
                "Moshpit Riot" to 1.09f,
                "Concrete & Rust" to 1.07f,
                "Ashes & Rebirth" to 1.06f,
                "Warzone Anthem" to 1.08f,
                "Shattered Crown" to 1.09f,
                "No Surrender" to 1.07f
            )
        }
    }

    private val THEME_KEYWORDS: Map<String, List<String>> = mapOf(
        "Summer Heartbreak" to listOf("summer", "july", "august", "june", "sun", "sunset", "beach", "heat", "pool", "tan", "heartbreak", "cry", "tear", "goodbye", "miss", "broken", "cruel", "fade", "salt", "warm"),
        "Neon Dancefloor" to listOf("neon", "dance", "floor", "club", "strobe", "disco", "lights", "pulse", "rhythm", "glitter", "party", "move", "beat", "night", "electric", "flash"),
        "Fame & Paparazzi" to listOf("fame", "paparazzi", "flash", "camera", "star", "crown", "spotlight", "plastic", "headline", "rumor", "gold", "icon", "famous", "tabloid", "mirror"),
        "Youth Nostalgia" to listOf("youth", "young", "teen", "teenage", "1999", "2000", "polaroid", "prom", "school", "memory", "memories", "forever", "yesterday", "nostalgia", "kids"),
        "Late-Night Confession" to listOf("late", "night", "confession", "secret", "whisper", "2am", "3am", "midnight", "honest", "tell", "truth", "dark", "bedroom", "pillow"),
        "First Crush" to listOf("crush", "first", "kiss", "butterflies", "blush", "sweet", "heart", "love", "boy", "girl", "angel", "dream", "hold", "spark", "magic"),
        "Club Euphoria" to listOf("club", "euphoria", "ecstasy", "bass", "dj", "rush", "high", "sweat", "tonight", "weekend", "fever", "champagne", "sky", "rave"),
        "Breakup Anthem" to listOf("breakup", "over", "ex", "done", "bye", "never", "leave", "solo", "better", "without", "forget", "hate", "stronger", "door", "burn"),
        "Hollywood Dreams" to listOf("hollywood", "dream", "dreams", "sunset", "boulevard", "hills", "california", "palm", "l.a.", "la", "silver", "screen", "velvet", "starlight"),
        "Midnight Drive" to listOf("midnight", "drive", "car", "highway", "road", "headlights", "speed", "city", "wheels", "escape", "lane", "redline", "fast", "dash"),
        "Toxic Romance" to listOf("toxic", "poison", "venom", "danger", "dangerous", "game", "games", "liar", "trap", "addicted", "fire", "wicked", "sin", "obsessed"),
        "Self-Love Comeback" to listOf("me", "myself", "crown", "queen", "king", "rise", "comeback", "shine", "phoenix", "free", "alive", "power", "bloom", "new", "unstoppable"),
        "City Ambition" to listOf("city", "hustle", "ambition", "grind", "top", "climb", "concrete", "skyline", "tower", "million", "hunger", "north", "king"),
        "Street Chronicles" to listOf("street", "block", "corner", "alley", "hood", "chronicles", "story", "real", "concrete", "tape", "raw", "grit"),
        "Luxury & Triumph" to listOf("gold", "platinum", "24k", "diamond", "crown", "champagne", "trophy", "win", "rich", "marble", "benz", "royal"),
        "Industry Politics" to listOf("label", "contract", "fake", "politics", "industry", "check", "master", "masters", "sign", "shadow", "snake", "chess"),
        "Midnight Reflections" to listOf("midnight", "reflect", "mirror", "rain", "moon", "soul", "alone", "3am", "prayer", "smoke", "thought", "quiet"),
        "Empire & Legacy" to listOf("empire", "legacy", "dynasty", "throne", "immortal", "statue", "era", "legend", "reign", "monument"),
        "Block Party" to listOf("party", "block", "bounce", "summer", "speaker", "trunk", "crew", "bass", "groove", "friday"),
        "Cold Betrayal" to listOf("cold", "ice", "betray", "knife", "trust", "scar", "ghost", "winter", "silent", "gone"),
        "Suburban Escape" to listOf("suburb", "suburban", "escape", "town", "train", "station", "highway", "exit", "leaving", "run", "bored"),
        "Analog Melancholy" to listOf("analog", "tape", "vinyl", "static", "fade", "gray", "grey", "autumn", "rain", "hollow", "echo"),
        "Modern Alienation" to listOf("screen", "pixel", "noise", "crowd", "stranger", "alien", "glass", "signal", "numb", "disconnect"),
        "Basement Anthem" to listOf("basement", "amp", "garage", "loud", "chord", "distortion", "teen", "sweat", "anthem", "riot"),
        "Roadtrip Horizon" to listOf("road", "horizon", "miles", "dust", "coast", "sunset", "map", "van", "open", "west"),
        "Static & Youth" to listOf("static", "youth", "radio", "fm", "young", "spark", "wire", "reckless", "night"),
        "Rainy Metropolis" to listOf("rain", "metro", "subway", "neon", "pavement", "umbrella", "fog", "city", "window"),
        "Electric Rebellion" to listOf("electric", "rebel", "volt", "spark", "clash", "fire", "break", "voice", "free"),
        "Warehouse Euphoria" to listOf("warehouse", "rave", "euphoria", "strobe", "laser", "sub", "acid", "sweat", "4am", "unity"),
        "Cybernetic Pulse" to listOf("cyber", "pulse", "binary", "chrome", "circuit", "matrix", "synth", "volt", "android", "code"),
        "Sunrise Afterhours" to listOf("sunrise", "dawn", "afterhours", "morning", "horizon", "halo", "glow", "warm", "sky"),
        "Bassline Overload" to listOf("bass", "overload", "sub", "drop", "heavy", "wobble", "quake", "boom", "speaker"),
        "Digital Ghost" to listOf("digital", "ghost", "phantom", "echo", "pixel", "void", "memory", "signal", "glitch"),
        "Laser Mirage" to listOf("laser", "mirage", "prism", "chroma", "beam", "prism", "neon", "horizon"),
        "Hyperdrive Club" to listOf("hyper", "velocity", "turbo", "club", "rush", "flash", "kinetic", "fast"),
        "Deep Space Drift" to listOf("space", "orbit", "cosmic", "nova", "lunar", "star", "gravity", "void", "drift"),
        "Velvet Romance" to listOf("velvet", "silk", "love", "kiss", "rose", "touch", "slow", "honey", "warm", "romance"),
        "Slow-Burn Desire" to listOf("slow", "burn", "desire", "flame", "ember", "ache", "skin", "close", "heat"),
        "Healing & Grace" to listOf("heal", "healing", "grace", "peace", "light", "breathe", "home", "faith", "rain", "bloom"),
        "2AM Voicemail" to listOf("2am", "3am", "voicemail", "call", "ring", "phone", "text", "miss", "late", "wait"),
        "Sunday Testimony" to listOf("sunday", "choir", "organ", "soul", "testimony", "hymn", "golden", "spirit", "morning"),
        "Candlelight Confessions" to listOf("candle", "candlelight", "whisper", "confess", "amber", "shadow", "wine", "night"),
        "Silk & Heartache" to listOf("silk", "satin", "heartache", "tear", "cry", "apart", "blue", "fade"),
        "Golden Hour Groove" to listOf("golden", "hour", "sun", "groove", "breeze", "smooth", "amber", "honey"),
        "System Collapse" to listOf("system", "collapse", "machine", "corrupt", "fall", "control", "broken", "static", "empire"),
        "Internal Storm" to listOf("storm", "thunder", "mind", "scream", "dark", "bleed", "rage", "hollow", "shadow"),
        "Moshpit Riot" to listOf("riot", "pit", "mosh", "chaos", "scream", "fists", "loud", "crowd", "fury"),
        "Concrete & Rust" to listOf("concrete", "rust", "iron", "steel", "grit", "dust", "ash", "chain", "wall"),
        "Ashes & Rebirth" to listOf("ash", "ashes", "phoenix", "rebirth", "rise", "fire", "flame", "burn", "scar"),
        "Warzone Anthem" to listOf("war", "battle", "march", "siren", "frontline", "blood", "blade", "stand"),
        "Shattered Crown" to listOf("shatter", "shattered", "crown", "throne", "fall", "glass", "king", "broken"),
        "No Surrender" to listOf("never", "surrender", "stand", "defiant", "resist", "loud", "fight", "unbroken")
    )

    private val HIT_POWER_WORDS = setOf(
        "neon", "midnight", "summer", "fever", "rush", "love", "heartbreak", "crush", "dance",
        "crown", "golden", "electric", "star", "tonight", "fire", "toxic", "dream", "dreams",
        "24k", "euphoria", "halo", "mirage", "velvet", "forever", "drive", "kiss", "hyper", "glow"
    )

    data class TitleAnalysis(
        val themeMatchScore: Int, // 0..100
        val titleHitAppeal: Int, // 0..100
        val commercialMultiplier: Float,
        val criticMultiplier: Float,
        val verdictLabel: String,
        val verdictNote: String
    )

    fun analyzeTitleWithTheme(
        title: String,
        theme: String,
        type: ReleaseType,
        existingTitles: Set<String>
    ): TitleAnalysis {
        val clean = title.trim()
        val lower = clean.lowercase()
        val tokens = lower.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }

        if (existingTitles.any { it.equals(clean, ignoreCase = true) }) {
            return TitleAnalysis(
                themeMatchScore = 15,
                titleHitAppeal = 18,
                commercialMultiplier = 0.78f,
                criticMultiplier = 0.76f,
                verdictLabel = "Recycled Title",
                verdictNote = "Listeners and critics noticed you reused an old release title."
            )
        }

        val keywords = THEME_KEYWORDS[theme].orEmpty()
        val themeWords = theme.lowercase().split(Regex("[^a-z0-9]+")).filter { it.length >= 3 }
        val allRelevantStems = (keywords + themeWords).distinct()

        var directHits = 0
        var partialHits = 0
        for (token in tokens) {
            if (token in allRelevantStems) {
                directHits++
            } else if (token.length >= 4 && allRelevantStems.any { it.contains(token) || token.contains(it) }) {
                partialHits++
            }
        }

        val themeMatchScore = when {
            directHits >= 2 -> 94
            directHits == 1 && partialHits >= 1 -> 86
            directHits == 1 -> 78
            partialHits >= 1 -> 64
            tokens.size >= 2 -> 42
            else -> 28
        }.coerceIn(15, 98)

        // Hit Appeal: punchy 1-4 word titles with vivid/hooky imagery score highest for singles
        val wordCount = tokens.size
        val lengthScore = when (type) {
            ReleaseType.SINGLE -> when (wordCount) {
                1 -> 74
                2, 3 -> 86
                4 -> 76
                in 5..6 -> 58
                else -> 36
            }
            ReleaseType.ALBUM -> when (wordCount) {
                1 -> 72
                in 2..4 -> 85
                5 -> 74
                else -> 48
            }
        }
        val hookWordHits = tokens.count { it in HIT_POWER_WORDS }
        val charBonus = if (clean.length in 5..24) 8 else if (clean.length < 3) -25 else -6
        val titleHitAppeal = (lengthScore + (hookWordHits * 9) + charBonus).coerceIn(18, 98)

        val commercialMult = (0.86f + (themeMatchScore * 0.0014f) + (titleHitAppeal * 0.0016f)).coerceIn(0.84f, 1.17f)
        val criticMult = (0.89f + (themeMatchScore * 0.0018f) + (if (wordCount in 2..5) 0.03f else -0.02f)).coerceIn(0.86f, 1.13f)

        val (verdictLabel, verdictNote) = when {
            themeMatchScore >= 82 && titleHitAppeal >= 80 ->
                "Iconic Fit" to "\"$clean\" captures the $theme brief with instant hook appeal."
            themeMatchScore >= 72 ->
                "On-Theme Title" to "\"$clean\" aligns cleanly with your $theme concept."
            titleHitAppeal >= 82 ->
                "Catchy Wildcard" to "\"$clean\" sounds memorable on radio, even if it stretches the $theme brief."
            themeMatchScore >= 40 ->
                "Loose Connection" to "\"$clean\" has only a subtle link to $theme."
            else ->
                "Off-Theme Title" to "\"$clean\" felt disconnected from the $theme concept."
        }

        return TitleAnalysis(
            themeMatchScore = themeMatchScore,
            titleHitAppeal = titleHitAppeal,
            commercialMultiplier = commercialMult,
            criticMultiplier = criticMult,
            verdictLabel = verdictLabel,
            verdictNote = verdictNote
        )
    }

    fun generateRandomTitle(
        genre: MusicGenre,
        type: ReleaseType,
        theme: String = "",
        random: Random = Random
    ): String {
        val themeWords = THEME_KEYWORDS[theme].orEmpty()
        if (themeWords.isNotEmpty() && random.nextFloat() < 0.72f) {
            val picked = themeWords.random(random).replaceFirstChar { it.uppercase() }
            val secondPool = when (type) {
                ReleaseType.SINGLE -> listOf("Fever", "Echoes", "Drive", "Rush", "Mirage", "Confession", "Lights", "Tears", "Pulse", "Tonight")
                ReleaseType.ALBUM -> listOf("Chronicles", "Sessions", "Archive", "Theory", "Manifesto", "Horizons", "Blueprints", "Tapes")
            }
            val second = secondPool.random(random)
            if (!picked.equals(second, ignoreCase = true)) {
                return "$picked $second"
            }
        }

        val prefixes = when (genre) {
            MusicGenre.POP -> listOf("Neon", "Electric", "Golden", "Midnight", "Crystal", "Velvet", "Mirror", "Teenage", "Plastic", "Starlight")
            MusicGenre.HIP_HOP -> listOf("Platinum", "Concrete", "Crown", "24K", "Northside", "Shadow", "Empire", "Nocturnal", "Paper", "Legacy")
            MusicGenre.ROCK_INDIE -> listOf("Static", "Paper", "Glass", "Suburban", "Velvet", "Analog", "Hollow", "Silver", "Fading", "Basement")
            MusicGenre.ELECTRONIC -> listOf("Hyper", "Pulse", "Solar", "Binary", "Acid", "Prisma", "Horizon", "Subzero", "Flux", "Chromatica")
            MusicGenre.RNB_SOUL -> listOf("Silk", "Honey", "Amber", "2AM", "Afterglow", "Satin", "Tender", "Moonlit", "Espresso", "Aura")
            MusicGenre.METAL_PUNK -> listOf("Iron", "Bleed", "Static", "Shattered", "Dead", "Riot", "Vortex", "Crimson", "Blackout", "Venom")
        }
        val nouns = when (type) {
            ReleaseType.SINGLE -> listOf("Heartbeat", "Fever", "Echoes", "Mirage", "Drive", "Rush", "Gravity", "Sirens", "Waves", "Signal", "Confession", "Velocity")
            ReleaseType.ALBUM -> listOf("Chronicles", "Sessions", "Theory", "Archive", "Paradigm", "Manifesto", "Odyssey", "Spectrum", "Blueprint", "Frequencies")
        }
        return "${prefixes.random(random)} ${nouns.random(random)}"
    }

    fun getStudioTier(tierIndex: Int): StudioTier {
        return StudioTier.entries.getOrElse(tierIndex) { StudioTier.BEDROOM_4TRACK }
    }

    data class EvaluatedReleaseResult(
        val release: ReleaseEntity,
        val fansGained: Long,
        val fameDelta: Int,
        val credibilityDelta: Int,
        val publicationQuotes: List<Pair<String, String>>,
        val titleAnalysis: TitleAnalysis
    )

    fun evaluateRelease(
        career: CareerEntity,
        type: ReleaseType,
        title: String,
        theme: String,
        hookSlider: Int,
        lyricsSlider: Int,
        productionSlider: Int,
        marketingSlider: Int,
        trackCount: Int,
        recentReleases: List<ReleaseEntity>,
        productionCost: Long,
        random: Random = Random
    ): EvaluatedReleaseResult {
        val date = dayIndexToEraDate(career.currentDayIndex)
        val genre = career.genre
        val studio = getStudioTier(career.studioTier)
        val trendMultiplier = getGenreTrendMultiplier(genre, date.year)
        val themeSynergy = getThemesForGenre(genre).firstOrNull { it.first == theme }?.second ?: 1.04f
        val existingTitles = recentReleases.map { it.title }.toSet()
        val titleAnalysis = analyzeTitleWithTheme(title, theme, type, existingTitles)

        // Check anti-spam fatigue if releasing too quickly (< 21 days since last release)
        val lastReleaseDay = recentReleases.firstOrNull()?.releaseDayIndex ?: -100
        val daysSinceLast = career.currentDayIndex - lastReleaseDay
        val freshnessModifier = when {
            daysSinceLast < 14 -> 0.80f
            daysSinceLast < 30 -> 0.93f
            daysSinceLast > 180 -> 1.07f // comeback hype
            else -> 1.0f
        }

        // 1) COMMERCIAL CHART SCORE (driven by Hook + Marketing + Era Trend + Fanbase + Fame + Title Fit + Viral Luck)
        val commercialSliderFit = (hookSlider * 1.35f) + (marketingSlider * 1.25f) + (productionSlider * 0.45f) + (lyricsSlider * 0.25f)
        val fanbaseLog = (ln((career.fans.coerceAtLeast(100L)).toDouble()) * 3.8).toFloat()
        val skillCommercial = (career.performanceSkill * 0.14f) + (career.marketingSkill * 0.18f) + (career.songwritingSkill * 0.10f)
        val fameBoost = career.fame * 0.44f
        val hypeBoost = career.hypeBonus * 0.40f
        val labelBoost = if (career.signedLabelName != null) career.labelMarketingBoost * 0.65f else 0f
        val albumScaleMod = if (type == ReleaseType.ALBUM) date.eraPhase.albumDemandMultiplier else 1.0f
        val viralVariance = random.nextDouble(-8.0, 14.0).toFloat()
        val rareViralSpike = if (random.nextFloat() < 0.08f) random.nextFloat() * 14f else 0f

        val rawCommercial = (
            (commercialSliderFit * 0.44f) +
                fanbaseLog +
                skillCommercial +
                fameBoost +
                hypeBoost +
                labelBoost +
                (studio.qualityBonus * 0.55f) +
                viralVariance +
                rareViralSpike
            ) * trendMultiplier * genre.chartCeilingBonus * albumScaleMod * freshnessModifier * titleAnalysis.commercialMultiplier

        val maxChartSlot = if (type == ReleaseType.SINGLE) 100 else 200
        // Map rawCommercial (~45..155) to chart rank 1..maxChartSlot or 999
        val peakRank = when {
            rawCommercial >= 130f -> random.nextInt(1, 4)
            rawCommercial >= 115f -> random.nextInt(2, 11)
            rawCommercial >= 100f -> random.nextInt(8, 26)
            rawCommercial >= 86f -> random.nextInt(20, 51)
            rawCommercial >= 70f -> random.nextInt(45, maxChartSlot + 1)
            rawCommercial >= 58f && type == ReleaseType.ALBUM -> random.nextInt(100, 201)
            else -> 999
        }

        // 2) CRITIC CONSENSUS SCORE (driven by Lyrics + Production + Craft Skills + Genre Balance + Theme/Title Cohesion)
        val sliderCloseness = (100f - (
            abs(hookSlider - genre.idealHook) +
                abs(lyricsSlider - genre.idealLyrics) +
                abs(productionSlider - genre.idealProduction) +
                abs(marketingSlider - genre.idealMarketing)
            ) * 0.45f).coerceAtLeast(10f)

        val craftComponent = (lyricsSlider * 0.50f) + (productionSlider * 0.50f) - (marketingSlider * 0.42f)
        val skillCritic = (career.songwritingSkill * 0.16f) + (career.productionSkill * 0.16f) + (career.credibility * 0.12f)
        val criticNoise = random.nextDouble(-6.0, 7.0).toFloat()

        val rawCritic = (
            18f +
                (craftComponent * 0.58f) +
                (sliderCloseness * 0.16f) +
                (skillCritic * 0.62f) +
                (studio.qualityBonus * 0.35f) +
                criticNoise
            ) * genre.criticCeilingBonus * themeSynergy * freshnessModifier * titleAnalysis.criticMultiplier

        val albumDepthBonus = if (type == ReleaseType.ALBUM && trackCount in 8..13) 3 else 0
        val criticScore = (rawCritic.roundToInt() + albumDepthBonus).coerceIn(18, 98)

        // 3) RECEPTION ARCHETYPE (Highlights distinct Hits vs Good Tracks, and rare Instant Classics!)
        val isTop20Hit = peakRank <= if (type == ReleaseType.SINGLE) 20 else 35
        val isCharted = peakRank < 999
        val isCriticAcclaimed = criticScore >= 80
        val isMixedCritic = criticScore < 68

        val archetype = when {
            peakRank <= 10 && criticScore >= 84 -> ReceptionArchetype.INSTANT_CLASSIC
            isTop20Hit && isMixedCritic -> ReceptionArchetype.CHART_SMASH
            !isTop20Hit && isCriticAcclaimed -> ReceptionArchetype.CRITIC_DARLING
            isTop20Hit -> ReceptionArchetype.INSTANT_CLASSIC.takeIf { criticScore >= 80 } ?: ReceptionArchetype.SLEEPER_HIT
            isCharted && criticScore >= 65 -> ReceptionArchetype.SLEEPER_HIT
            isCharted || criticScore >= 60 -> ReceptionArchetype.SOLID_CUT
            else -> ReceptionArchetype.COMMERCIAL_FLOP
        }

        // 4) UNITS / STREAMS & OPENING REVENUE
        val chartMultiplier = when {
            peakRank == 1 -> 6.5
            peakRank <= 5 -> 4.2
            peakRank <= 15 -> 2.6
            peakRank <= 40 -> 1.5
            peakRank <= 100 -> 0.85
            peakRank <= 200 -> 0.55
            else -> 0.22
        }

        val eraBaseVolume = when (date.eraPhase) {
            EraPhase.PHYSICAL_CD -> if (type == ReleaseType.ALBUM) 24_000.0 else 18_000.0
            EraPhase.DIGITAL_DOWNLOAD -> if (type == ReleaseType.ALBUM) 18_000.0 else 42_000.0
            EraPhase.STREAMING_BOOM -> if (type == ReleaseType.ALBUM) 1_900_000.0 else 1_450_000.0
            EraPhase.HYPER_FRAGMENTED -> if (type == ReleaseType.ALBUM) 2_100_000.0 else 1_750_000.0
        }

        val fanMultiplier = (career.fans.coerceAtLeast(300L) / 1_200.0).coerceIn(0.45, 42.0)
        val trackBoost = if (type == ReleaseType.ALBUM) (1.0 + trackCount * 0.08) else 1.0
        val openingVolume = (eraBaseVolume * chartMultiplier * fanMultiplier * trackBoost * random.nextDouble(0.85, 1.2)).toLong()
            .coerceAtLeast(if (date.eraPhase.ordinal >= 2) 4_500L else 250L)

        val royaltyRate = if (type == ReleaseType.ALBUM) date.eraPhase.albumRoyaltyRate else date.eraPhase.singleRoyaltyRate
        val artistShare = if (career.signedLabelName != null && career.labelCutPercent > 0) {
            ((100 - career.labelCutPercent.coerceIn(0, 40)) / 100.0)
        } else {
            1.0
        }
        val openingRevenue = (openingVolume * royaltyRate * artistShare).toLong().coerceAtLeast(180L)

        val fansGained = (
            (if (peakRank <= 10) 14_000L else if (peakRank <= 40) 4_500L else if (peakRank < 999) 1_200L else 220L) +
                (if (criticScore >= 82) 1_800L else 0L)
            ) * (if (type == ReleaseType.ALBUM) 2L else 1L)

        val fameDelta = when {
            peakRank == 1 -> 10
            peakRank <= 10 -> 6
            peakRank <= 40 -> 3
            peakRank < 999 -> 1
            else -> 0
        }

        val credibilityDelta = when {
            criticScore >= 88 -> 7
            criticScore >= 78 -> 4
            criticScore <= 48 -> -4
            else -> 1
        }

        val quotes = buildCriticQuotes(title, genre, type, archetype, criticScore, peakRank)
        val summary = quotes.joinToString(" • ") { "${it.first}: \"${it.second}\"" }

        val release = ReleaseEntity(
            careerId = career.id,
            type = type,
            title = title,
            genre = genre,
            theme = theme,
            releaseDayIndex = career.currentDayIndex,
            releaseYear = date.year,
            releaseMonth = date.month,
            hookSlider = hookSlider,
            lyricsSlider = lyricsSlider,
            productionSlider = productionSlider,
            marketingSlider = marketingSlider,
            trackCount = trackCount,
            peakChartPosition = peakRank,
            currentChartPosition = peakRank,
            weeksOnChart = if (peakRank < 999) 1 else 0,
            criticScore = criticScore,
            receptionArchetype = archetype,
            criticSummary = summary,
            totalUnitsOrStreams = openingVolume,
            grossRevenue = openingRevenue,
            productionCost = productionCost
        )

        return EvaluatedReleaseResult(
            release = release,
            fansGained = fansGained,
            fameDelta = fameDelta,
            credibilityDelta = credibilityDelta,
            publicationQuotes = quotes,
            titleAnalysis = titleAnalysis
        )
    }

    private fun buildCriticQuotes(
        title: String,
        genre: MusicGenre,
        type: ReleaseType,
        archetype: ReceptionArchetype,
        criticScore: Int,
        peakRank: Int
    ): List<Pair<String, String>> {
        val specialistMag = when (genre) {
            MusicGenre.HIP_HOP -> "XXL Beat"
            MusicGenre.ROCK_INDIE -> "NME Pulse"
            MusicGenre.ELECTRONIC -> "Resident Wire"
            MusicGenre.RNB_SOUL -> "Vibe Journal"
            MusicGenre.METAL_PUNK -> "Kerrang! Loud"
            MusicGenre.POP -> "PopJustice"
        }
        val formatWord = type.label.lowercase()

        return when (archetype) {
            ReceptionArchetype.INSTANT_CLASSIC -> listOf(
                "Pitchfork" to "$title is a defining ${genre.displayName} $formatWord—fearless craft with undeniable hooks.",
                "Rolling Stone" to "Peak #$peakRank and $criticScore/100: a rare generational milestone.",
                specialistMag to "Every mix choice lands with razor precision."
            )
            ReceptionArchetype.CHART_SMASH -> listOf(
                "Billboard Beat" to "$title rockets to #$peakRank on pure radio momentum and hook velocity.",
                "Pitchfork" to "Built for heavy rotation, though lyrics play it safe ($criticScore/100).",
                specialistMag to "Unstoppable in clubs and playlists, even if purists wanted deeper risk."
            )
            ReceptionArchetype.CRITIC_DARLING -> listOf(
                "Pitchfork" to "Best New Music contender ($criticScore/100): $title rewards patient listeners.",
                "Rolling Stone" to "Too adventurous for mainstream radio, yet artistically vital.",
                specialistMag to "A benchmark for ${genre.displayName} production craft."
            )
            ReceptionArchetype.SLEEPER_HIT -> listOf(
                "Rolling Stone" to "$title finds a smart balance between accessibility and soul.",
                specialistMag to "Earned its chart run the organic way—word of mouth."
            )
            ReceptionArchetype.SOLID_CUT -> listOf(
                specialistMag to "$title keeps the core fanbase fed with familiar ${genre.displayName} textures.",
                "Billboard Beat" to "Modest commercial traction; a stepping-stone release."
            )
            ReceptionArchetype.COMMERCIAL_FLOP -> listOf(
                "Pitchfork" to "$title struggles to stand out in a crowded release week.",
                specialistMag to "Needs sharper focus in the studio before the next rollout."
            )
        }
    }

    /**
     * Generates weekly royalty payouts and updates chart positions for active releases.
     */
    data class WeeklyTickResult(
        val updatedReleases: List<ReleaseEntity>,
        val royaltyEarnings: Long,
        val newFans: Long
    )

    fun processWeeklyCatalogTick(
        career: CareerEntity,
        releases: List<ReleaseEntity>,
        random: Random = Random
    ): WeeklyTickResult {
        if (releases.isEmpty()) return WeeklyTickResult(emptyList(), 0L, 0L)
        val date = dayIndexToEraDate(career.currentDayIndex)
        val era = date.eraPhase
        val trend = getGenreTrendMultiplier(career.genre, date.year)
        var totalWeeklyRoyalty = 0L
        var totalNewFans = 0L
        val updated = mutableListOf<ReleaseEntity>()

        for (rel in releases) {
            val isCharting = rel.currentChartPosition < 999
            val maxSlot = if (rel.type == ReleaseType.SINGLE) 100 else 200
            var nextPos = rel.currentChartPosition
            var nextWeeks = rel.weeksOnChart
            var weeklyVol = 0L

            if (isCharting) {
                // Chart movement: can occasionally climb in weeks 2-3 if Critic Darling or high hype, then decays
                val climbChance = if (rel.weeksOnChart <= 3 && rel.criticScore >= 78) 0.30f else 0.10f
                val step = if (random.nextFloat() < climbChance) {
                    -random.nextInt(1, 5)
                } else {
                    random.nextInt(3, 14)
                }
                val candidate = (rel.currentChartPosition + step).coerceAtLeast(1)
                if (candidate > maxSlot || rel.weeksOnChart > 28) {
                    nextPos = 999
                } else {
                    nextPos = candidate
                    nextWeeks += 1
                }

                val rankFactor = ((maxSlot + 1 - nextPos.coerceAtMost(maxSlot)) / maxSlot.toDouble()).coerceIn(0.08, 1.0)
                val baseWeekly = when (era) {
                    EraPhase.PHYSICAL_CD -> if (rel.type == ReleaseType.ALBUM) 7_500.0 else 5_500.0
                    EraPhase.DIGITAL_DOWNLOAD -> if (rel.type == ReleaseType.ALBUM) 5_000.0 else 12_000.0
                    EraPhase.STREAMING_BOOM -> 550_000.0
                    EraPhase.HYPER_FRAGMENTED -> 640_000.0
                }
                weeklyVol = (baseWeekly * rankFactor * trend * (1.0 + career.fame * 0.025)).toLong()
                totalNewFans += (rankFactor * 350).toLong()
            } else {
                // Long-tail catalog residuals (stronger in Streaming era)
                val catalogMult = if (era.ordinal >= 2) 0.14 else 0.04
                weeklyVol = ((rel.totalUnitsOrStreams * 0.012) * catalogMult).toLong().coerceAtLeast(15L)
            }

            val rate = if (rel.type == ReleaseType.ALBUM) era.albumRoyaltyRate else era.singleRoyaltyRate
            val artistShare = if (career.signedLabelName != null && career.labelCutPercent > 0) {
                ((100 - career.labelCutPercent.coerceIn(0, 40)) / 100.0)
            } else {
                1.0
            }
            val weekMoney = (weeklyVol * rate * artistShare).toLong().coerceAtLeast(1L)
            totalWeeklyRoyalty += weekMoney

            val bestPeak = min(rel.peakChartPosition, nextPos)
            if (nextPos != rel.currentChartPosition || weeklyVol > 0L) {
                updated.add(
                    rel.copy(
                        peakChartPosition = bestPeak,
                        currentChartPosition = nextPos,
                        weeksOnChart = nextWeeks,
                        totalUnitsOrStreams = rel.totalUnitsOrStreams + weeklyVol,
                        grossRevenue = rel.grossRevenue + weekMoney
                    )
                )
            }
        }

        return WeeklyTickResult(updated, totalWeeklyRoyalty, totalNewFans)
    }

    fun generateBitLifeDilemma(career: CareerEntity, random: Random = Random): LifeDilemma {
        val date = dayIndexToEraDate(career.currentDayIndex)
        val genre = career.genre
        val pool = mutableListOf<LifeDilemma>()

        if (date.year <= 2006) {
            pool += LifeDilemma(
                id = "trl_spot",
                category = "Media & TV",
                title = "Live Countdown TV Appearance",
                prompt = "A major music TV countdown show wants you to perform your ${genre.displayName} material live in Times Square.",
                choices = listOf(
                    DilemmaChoice(
                        id = "trl_go",
                        label = "Do a high-energy lip-synced stunt",
                        hint = "+Hype, +Fans, slight -Credibility",
                        fansDelta = 2_400L,
                        fameDelta = 4,
                        credibilityDelta = -3,
                        energyDelta = -12,
                        hypeDelta = 14,
                        outcomeSummary = "Teens loved the spectacle and your name trended all week, though purists rolled their eyes."
                    ),
                    DilemmaChoice(
                        id = "trl_live",
                        label = "Insist on a raw live arrangement",
                        hint = "+Credibility, +Skill respect, modest fans",
                        fansDelta = 1_100L,
                        fameDelta = 2,
                        credibilityDelta = 5,
                        energyDelta = -18,
                        hypeDelta = 7,
                        outcomeSummary = "Critics praised your nerve for playing completely live on national television."
                    )
                )
            )
        }

        if (date.year >= 2016 && career.cash >= 1_200L) {
            pool += LifeDilemma(
                id = "shortform_trend",
                category = "Viral Algorithm",
                title = "15-Second Hook Challenge",
                prompt = "A creator with 4M followers offers to turn your unreleased bridge into a viral challenge—for a small promo fee.",
                choices = listOf(
                    DilemmaChoice(
                        id = "pay_creator",
                        label = "Fund the viral campaign ($900)",
                        hint = "-$900, +Hype & +Fans",
                        cashDelta = -900L,
                        fansDelta = 4_200L,
                        fameDelta = 4,
                        credibilityDelta = -1,
                        hypeDelta = 16,
                        legacyScoreDelta = 300L,
                        outcomeSummary = "Your snippet flooded feeds for ten straight days and primed your next drop."
                    ),
                    DilemmaChoice(
                        id = "skip_creator",
                        label = "Pass and release organically",
                        hint = "Save cash, +Credibility",
                        credibilityDelta = 3,
                        hypeDelta = 4,
                        legacyScoreDelta = 800L,
                        outcomeSummary = "You kept your rollout authentic and avoided looking desperate for algorithm clicks."
                    )
                )
            )
        }

        if (date.year >= 2023) {
            pool += LifeDilemma(
                id = "ai_clone_leak",
                category = "Industry Crisis",
                title = "Synthetic Voice Clone Leak",
                prompt = "An anonymous fan account uploaded an AI-generated track mimicking your exact ${genre.displayName} vocal tone.",
                choices = listOf(
                    DilemmaChoice(
                        id = "dmca_fight",
                        label = "Strike it down & speak out",
                        hint = "+Credibility, +Legacy",
                        credibilityDelta = 6,
                        fameDelta = 2,
                        energyDelta = -8,
                        legacyScoreDelta = 1_200L,
                        outcomeSummary = "Fellow musicians rallied behind your statement defending human artistry."
                    ),
                    DilemmaChoice(
                        id = "remix_meme",
                        label = "Sample the viral meme on a real track",
                        hint = "+Hype, +Fans, risks purists",
                        fansDelta = 3_200L,
                        fameDelta = 3,
                        credibilityDelta = -2,
                        hypeDelta = 15,
                        legacyScoreDelta = -300L,
                        outcomeSummary = "Turning the controversy into a wink-and-nod moment sent curious listeners straight to your catalog."
                    )
                )
            )
        }

        pool += listOf(
            LifeDilemma(
                id = "gear_endorsement",
                category = "Brand Partnership",
                title = "Signature Studio Gear Collab",
                prompt = "An audio hardware maker wants to release a limited-edition ${genre.displayName} headphone & mic bundle with your name on the box.",
                choices = listOf(
                    DilemmaChoice(
                        id = "sign_gear_deal",
                        label = "Launch the signature hardware (+$6,500)",
                        hint = "+$6,500 Cash, +Fans",
                        cashDelta = 6_500L,
                        fansDelta = 1_600L,
                        fameDelta = 2,
                        credibilityDelta = -1,
                        hypeDelta = 6,
                        legacyScoreDelta = 500L,
                        outcomeSummary = "Producers and bedroom fans snapped up the limited drop, padding your studio budget."
                    ),
                    DilemmaChoice(
                        id = "decline_gear_deal",
                        label = "Keep your name strictly tied to music",
                        hint = "+Credibility, +Legacy",
                        fansDelta = 500L,
                        credibilityDelta = 5,
                        hypeDelta = 3,
                        legacyScoreDelta = 1_100L,
                        outcomeSummary = "Purists appreciated that you stayed focused purely on records instead of merch."
                    )
                )
            ),
            LifeDilemma(
                id = "festival_slot",
                category = "Live Touring",
                title = "Midnight Festival Replacement",
                prompt = "A touring headliner fell ill and festival organizers need a ${genre.displayName} act in 6 hours.",
                choices = listOf(
                    DilemmaChoice(
                        id = "take_slot",
                        label = "Rush to the venue & play",
                        hint = "+$4,500, big +Fans, -25 Energy",
                        cashDelta = 4_500L,
                        fansDelta = 3_100L,
                        fameDelta = 4,
                        credibilityDelta = 3,
                        energyDelta = -25,
                        hypeDelta = 10,
                        outcomeSummary = "You crushed the midnight set under pouring rain and walked off stage with thousands of new fans."
                    ),
                    DilemmaChoice(
                        id = "protect_voice",
                        label = "Rest your voice for the studio",
                        hint = "+20 Energy",
                        energyDelta = 20,
                        outcomeSummary = "You stayed home, slept nine hours, and protected your vocal cords for upcoming sessions."
                    )
                )
            ),
            LifeDilemma(
                id = "rival_beef",
                category = "Drama & Press",
                title = "Chart Rival Throws Shade",
                prompt = "A rival ${genre.displayName} artist mocked your production style in a magazine interview.",
                choices = listOf(
                    DilemmaChoice(
                        id = "clap_back",
                        label = "Drop a biting diss response",
                        hint = "+Hype, +Fame, -Credibility",
                        fansDelta = 2_200L,
                        fameDelta = 5,
                        credibilityDelta = -2,
                        energyDelta = -10,
                        hypeDelta = 16,
                        outcomeSummary = "Music blogs lit up overnight and fans picked sides across every forum."
                    ),
                    DilemmaChoice(
                        id = "high_road",
                        label = "Respond with silence & studio focus",
                        hint = "+Credibility, +5 Energy",
                        credibilityDelta = 5,
                        energyDelta = 5,
                        outcomeSummary = "Critics noted your maturity while your rival looked desperate for headlines."
                    )
                )
            ),
            LifeDilemma(
                id = "sync_license",
                category = "Licensing",
                title = "Video Game Soundtrack Offer",
                prompt = "A major sports/racing video game wants to license your signature ${genre.displayName} sound for its ${date.year} edition.",
                choices = listOf(
                    DilemmaChoice(
                        id = "license_yes",
                        label = "Approve the sync deal (+$9,500)",
                        hint = "+$9,500 Cash, +Fans",
                        cashDelta = 9_500L,
                        fansDelta = 2_000L,
                        fameDelta = 3,
                        legacyScoreDelta = 600L,
                        outcomeSummary = "Millions of players heard your chorus on repeat every time they booted the game."
                    ),
                    DilemmaChoice(
                        id = "license_no",
                        label = "Keep the track exclusive to albums",
                        hint = "+Credibility",
                        credibilityDelta = 4,
                        legacyScoreDelta = 900L,
                        outcomeSummary = "You preserved the mystique of the record for dedicated album listeners."
                    )
                )
            ),
            LifeDilemma(
                id = "podcast_roundtable",
                category = "Media & Press",
                title = "Long-Form Studio Interview",
                prompt = "An influential ${genre.displayName} journalist invites you for a 90-minute unedited conversation about your creative process.",
                choices = listOf(
                    DilemmaChoice(
                        id = "candid_talk",
                        label = "Share honest studio stories & failures",
                        hint = "+Credibility, +Legacy Score",
                        fansDelta = 1_400L,
                        fameDelta = 2,
                        credibilityDelta = 6,
                        legacyScoreDelta = 1_400L,
                        outcomeSummary = "Listeners connected deeply with your candor and clips circulated among fellow musicians."
                    ),
                    DilemmaChoice(
                        id = "teaser_talk",
                        label = "Drop teasing hints about a bold next single",
                        hint = "+Hype, +Fans",
                        fansDelta = 2_300L,
                        fameDelta = 3,
                        hypeDelta = 12,
                        legacyScoreDelta = 400L,
                        outcomeSummary = "Fan forums spent the whole weekend dissecting every clue you dropped."
                    )
                )
            )
        )

        return pool.random(random)
    }

    fun generateLabelOffers(
        career: CareerEntity,
        count: Int = 3,
        random: Random = Random
    ): List<LabelDealOffer> {
        val leverageScore = (
            (career.backgroundTier.coerceIn(1, 4) * 2) +
                (career.fame / 18) +
                (if (career.hasHadHit) 2 else 0) +
                (career.credibility / 35)
            ).coerceIn(2, 16)

        val indieNames = listOf(
            "Alabaster Collective", "Subway Tapes", "Sidewalk Press", "Velvet Static Records", "Paperback Audio"
        )
        val midMajorNames = listOf(
            "Cobalt City Records", "Vanguard Audio Group", "Meridian Sound", "Beacon Distro", "Pulseline Music"
        )
        val majorNames = listOf(
            "Apex Global Music", "Monarch Empire", "Starlight Worldwide", "Sovereign Recordings", "Crownwave Entertainment"
        )

        val pickedNames = mutableSetOf<String>()
        val offers = mutableListOf<LabelDealOffer>()

        repeat(count) { idx ->
            val pool = when {
                leverageScore >= 10 && idx == 0 -> majorNames
                leverageScore >= 6 && idx <= 1 -> midMajorNames + majorNames
                leverageScore <= 4 && idx == 0 -> indieNames
                idx == 2 && leverageScore >= 5 -> midMajorNames
                else -> indieNames + midMajorNames
            }
            val available = pool.filterNot { it in pickedNames }.ifEmpty { majorNames + indieNames }
            val name = available.random(random)
            pickedNames += name

            val isMajor = name in majorNames
            val isMid = name in midMajorNames
            val tierLabel = when {
                isMajor -> "Major Imprint"
                isMid -> "Mid-Major Partner"
                else -> "Boutique Indie"
            }

            // Better backgrounds + fame push cuts down and advances/marketing up, while staying strictly non-ruinous (12..38% cut)
            val baseCut = when {
                isMajor -> 35 - (leverageScore * 1.1f).roundToInt()
                isMid -> 30 - (leverageScore * 0.9f).roundToInt()
                else -> 25 - (leverageScore * 0.8f).roundToInt()
            }
            val labelCut = (baseCut + random.nextInt(-3, 5)).coerceIn(12, 38)

            val baseAdvance = when {
                isMajor -> 16_000L + (leverageScore * 5_500L) + (career.fame * 450L)
                isMid -> 8_500L + (leverageScore * 2_800L) + (career.fame * 250L)
                else -> 4_000L + (leverageScore * 1_400L) + (career.fame * 130L)
            }
            val jitter = random.nextDouble(0.85, 1.22)
            val advanceCash = (((baseAdvance * jitter).toLong() / 500L) * 500L).coerceAtLeast(3_500L)

            val marketingBoost = when {
                isMajor -> (11 + (leverageScore / 3) + random.nextInt(0, 4)).coerceIn(10, 18)
                isMid -> (8 + (leverageScore / 4) + random.nextInt(0, 3)).coerceIn(7, 14)
                else -> (4 + (leverageScore / 5) + random.nextInt(0, 3)).coerceIn(4, 10)
            }

            val contractReleases = when {
                isMajor -> random.nextInt(3, 5) // 3..4
                isMid -> random.nextInt(2, 4) // 2..3
                else -> 2
            }

            val pitchSummary = when {
                labelCut <= 18 -> "Artist-friendly terms unlocked by your strong leverage and buzz."
                isMajor -> "Heavy radio, playlisting, and global rollout muscle for $contractReleases releases."
                isMid -> "Balanced distribution push with fair splits and solid promotional reach."
                else -> "Hands-off creative freedom with a modest advance to fund cleaner studio cuts."
            }

            offers += LabelDealOffer(
                labelName = name,
                tierLabel = tierLabel,
                advanceCash = advanceCash,
                labelCutPercent = labelCut,
                marketingBoost = marketingBoost,
                contractReleases = contractReleases,
                pitchSummary = pitchSummary
            )
        }

        return offers.sortedByDescending { it.advanceCash }
    }

    fun generateMilestoneDilemma(
        milestoneKey: String,
        career: CareerEntity,
        contextTitle: String = ""
    ): LifeDilemma {
        val genre = career.genre
        val date = dayIndexToEraDate(career.currentDayIndex)
        val titleRef = contextTitle.ifBlank { "your latest release" }

        return when (milestoneKey) {
            "FIRST_HIT_INTERVIEW" -> LifeDilemma(
                id = "milestone_first_hit",
                category = "Breakout Interview",
                title = "Prime-Time Breakout Interview",
                prompt = "\"$titleRef\" just cracked the Top 40! Tonight's biggest music host wants you live on air to explain the story behind your breakout ${genre.displayName} hit.",
                choices = listOf(
                    DilemmaChoice(
                        id = "hit_interview_charisma",
                        label = "Play to the crowd & tease a bigger follow-up",
                        hint = "+Fans, +Hype, +Fame",
                        fansDelta = 4_200L,
                        fameDelta = 4,
                        credibilityDelta = -1,
                        hypeDelta = 15,
                        legacyScoreDelta = 900L,
                        outcomeSummary = "Clipped soundbites flew across music media and supercharged anticipation for your next single."
                    ),
                    DilemmaChoice(
                        id = "hit_interview_craft",
                        label = "Credit your influences & break down the studio mix",
                        hint = "+Credibility, +Legacy",
                        fansDelta = 2_400L,
                        fameDelta = 2,
                        credibilityDelta = 6,
                        hypeDelta = 8,
                        legacyScoreDelta = 1_800L,
                        outcomeSummary = "Critics and veteran producers praised your humility and musical depth."
                    ),
                    DilemmaChoice(
                        id = "hit_interview_bold",
                        label = "Make a cocky headline claim about owning ${date.year}",
                        hint = "+Big Hype, risks some casual fans",
                        fansDelta = -600L,
                        fameDelta = 3,
                        credibilityDelta = -3,
                        hypeDelta = 20,
                        legacyScoreDelta = -700L,
                        outcomeSummary = "The bold quote dominated headlines for a week—some listeners rolled their eyes, while chart watchers tuned in."
                    )
                )
            )

            "FIRST_NUMBER_ONE" -> LifeDilemma(
                id = "milestone_first_num1",
                category = "#1 Milestone",
                title = "No. 1 Celebration Crossroads",
                prompt = "\"$titleRef\" is officially #1! Every promoter and magazine is calling your phone this morning.",
                choices = listOf(
                    DilemmaChoice(
                        id = "num1_thank_fans",
                        label = "Host a free hometown pop-up showcase for day-one fans",
                        hint = "+Fans, +Credibility, +Legacy",
                        cashDelta = -1_500L,
                        fansDelta = 7_500L,
                        fameDelta = 3,
                        credibilityDelta = 5,
                        energyDelta = -12,
                        hypeDelta = 12,
                        legacyScoreDelta = 2_600L,
                        outcomeSummary = "Thousands packed the block party—turning a chart peak into lifelong fan loyalty."
                    ),
                    DilemmaChoice(
                        id = "num1_magazine_cover",
                        label = "Book the glossy magazine cover & VIP afterparty",
                        hint = "+Fame, +Hype",
                        cashDelta = 4_000L,
                        fansDelta = 3_500L,
                        fameDelta = 5,
                        hypeDelta = 14,
                        legacyScoreDelta = 1_200L,
                        outcomeSummary = "Your face landed on newsstands everywhere and brand sponsors started calling."
                    )
                )
            )

            "DEBUT_ALBUM_PRESS" -> LifeDilemma(
                id = "milestone_debut_album",
                category = "Album Press Tour",
                title = "Debut Album Listening Press",
                prompt = "With \"$titleRef\" out in the world, journalists want to know how you want this debut LP era remembered.",
                choices = listOf(
                    DilemmaChoice(
                        id = "album_tiny_desk",
                        label = "Film an intimate live-band acoustic session",
                        hint = "+Credibility, +Fans, +Legacy",
                        fansDelta = 3_000L,
                        fameDelta = 2,
                        credibilityDelta = 7,
                        energyDelta = -10,
                        hypeDelta = 8,
                        legacyScoreDelta = 2_200L,
                        outcomeSummary = "The stripped-back live video became a staple recommendation for new listeners."
                    ),
                    DilemmaChoice(
                        id = "album_press_blitz",
                        label = "Sprint through 14 radio & podcast stops in 48 hours",
                        hint = "+Hype, +Fans, -Energy",
                        fansDelta = 4_800L,
                        fameDelta = 3,
                        energyDelta = -18,
                        hypeDelta = 16,
                        legacyScoreDelta = 900L,
                        outcomeSummary = "Exhausting, but your album hooks echoed across every station in the country."
                    )
                )
            )

            "FIRST_FALL_OFF" -> LifeDilemma(
                id = "milestone_fall_off",
                category = "Career Crossroads",
                title = "Momentum Cooling Off",
                prompt = "Four months have passed since your last Top 40 single. Radio programmers are moving on—how do you respond?",
                choices = listOf(
                    DilemmaChoice(
                        id = "falloff_reinvent",
                        label = "Lock into the studio for a sharp sonic reinvention",
                        hint = "+Credibility, +Hype, +Legacy",
                        fansDelta = 1_200L,
                        credibilityDelta = 5,
                        energyDelta = -12,
                        hypeDelta = 16,
                        legacyScoreDelta = 1_600L,
                        outcomeSummary = "Critics took notice as you scrapped safe formulas and primed a focused comeback."
                    ),
                    DilemmaChoice(
                        id = "falloff_tour_base",
                        label = "Hit mid-sized venues to reconnect with core fans",
                        hint = "+Cash, +Fans",
                        cashDelta = 5_500L,
                        fansDelta = 3_600L,
                        fameDelta = 2,
                        energyDelta = -16,
                        hypeDelta = 8,
                        legacyScoreDelta = 1_200L,
                        outcomeSummary = "Playing face-to-face reminded the crowd why they backed you in the first place."
                    ),
                    DilemmaChoice(
                        id = "falloff_trend_chase",
                        label = "Hop on a trendy crossover remix feature",
                        hint = "+Hype, risks some purist fans",
                        cashDelta = 2_500L,
                        fansDelta = -450L,
                        fameDelta = 3,
                        credibilityDelta = -2,
                        hypeDelta = 18,
                        legacyScoreDelta = -400L,
                        outcomeSummary = "A few purists grumbled, but the feature put your name right back on mainstream playlists."
                    )
                )
            )

            else -> LifeDilemma(
                id = "milestone_era_shift_${date.eraPhase.name}",
                category = "Era Shift (${date.year})",
                title = "Entering ${date.eraPhase.title}",
                prompt = "The music industry just shifted into ${date.eraPhase.title}. How will your ${genre.displayName} project adapt?",
                choices = listOf(
                    DilemmaChoice(
                        id = "era_adapt",
                        label = "Embrace the new format early",
                        hint = "+Fans, +Hype",
                        fansDelta = 3_400L,
                        fameDelta = 2,
                        hypeDelta = 14,
                        legacyScoreDelta = 1_400L,
                        outcomeSummary = "Early adoption kept your catalog visible while older acts struggled to adjust."
                    ),
                    DilemmaChoice(
                        id = "era_classic",
                        label = "Champion classic physical & album craftsmanship",
                        hint = "+Credibility, +Legacy",
                        fansDelta = 1_500L,
                        credibilityDelta = 6,
                        hypeDelta = 6,
                        legacyScoreDelta = 1_900L,
                        outcomeSummary = "Collectors and critics applauded your dedication to timeless presentation."
                    )
                )
            )
        }
    }

    fun buildSimulatedChart(
        type: ReleaseType,
        year: Int,
        playerReleases: List<ReleaseEntity>
    ): List<ChartRow> {
        val playerActive = playerReleases
            .filter { it.type == type && it.currentChartPosition < 999 }
            .sortedBy { it.currentChartPosition }

        val rivalPool = when (year) {
            in 2000..2005 -> listOf(
                Triple("Velvet Static", "The Neon Strokes", "Rock / Indie"),
                Triple("24K Boulevard", "DJ K-Flow", "Hip-Hop / Rap"),
                Triple("Millennium Crush", "Cassie V", "Pop"),
                Triple("Broken Chrome", "Hollow Theory", "Metal / Punk"),
                Triple("Midnight Silk", "Alicia Vance", "R&B / Soul"),
                Triple("Euro Pulse 2002", "Vektor", "Electronic / EDM"),
                Triple("Suburban Radio", "Blinkers", "Metal / Punk"),
                Triple("Diamond Ringtone", "Lil Crest", "Hip-Hop / Rap")
            )
            in 2006..2013 -> listOf(
                Triple("Neon Overdrive", "Kairo & The Synths", "Electronic / EDM"),
                Triple("Empire Lights", "Sienna Jay", "Pop"),
                Triple("Paper Crown", "M.C. Lyric", "Hip-Hop / Rap"),
                Triple("Brooklyn Rain", "Arcade Ghost", "Rock / Indie"),
                Triple("Afterparty Drop", "Calvin Hype", "Electronic / EDM"),
                Triple("Slow Motion Love", "Trey Soul", "R&B / Soul"),
                Triple("Digital Heart", "Lana Rae", "Pop"),
                Triple("808 Confessions", "K-Dot West", "Hip-Hop / Rap")
            )
            in 2014..2021 -> listOf(
                Triple("Trap Constellation", "Astro Savage", "Hip-Hop / Rap"),
                Triple("Blinding Neon", "Abel Midnight", "R&B / Soul"),
                Triple("Festival Sky", "Zedra", "Electronic / EDM"),
                Triple("Bedroom Confetti", "Chloe Bloom", "Pop"),
                Triple("Late Night Lo-Fi", "Soren Grey", "Rock / Indie"),
                Triple("Drip Symphony", "Young Vortex", "Hip-Hop / Rap"),
                Triple("Glass Mascara", "Dua Nova", "Pop"),
                Triple("Obsidian Riff", "Spiritboxer", "Metal / Punk")
            )
            else -> listOf(
                Triple("Hypervelocity", "Nova 2099", "Electronic / EDM"),
                Triple("Chrome Espresso", "Sabrina Sky", "Pop"),
                Triple("Analog Revival", "Fontaines West", "Rock / Indie"),
                Triple("Neo-Boom Tape", "JIDian", "Hip-Hop / Rap"),
                Triple("Velvet Algorithm", "SZAra", "R&B / Soul"),
                Triple("Static Overlord", "Knockout", "Metal / Punk"),
                Triple("15-Second Fever", "Tate Pulse", "Pop"),
                Triple("Cyber Soul", "Kaytra Wave", "Electronic / EDM")
            )
        }

        val maxDisplay = 25
        val rows = mutableListOf<ChartRow>()
        val playerByRank = playerActive.associateBy { it.currentChartPosition }

        // Add top 15 chart slots plus any player entries ranked lower so player always sees their chart hits
        val ranksToBuild = (1..maxDisplay).toMutableSet()
        playerActive.forEach { ranksToBuild.add(it.currentChartPosition) }

        ranksToBuild.sorted().forEach { rank ->
            val p = playerByRank[rank]
            if (p != null) {
                rows += ChartRow(
                    rank = rank,
                    title = p.title,
                    artistName = "YOU",
                    genre = p.genre.displayName,
                    isPlayer = true,
                    weeksOnChart = p.weeksOnChart,
                    criticScore = p.criticScore
                )
            } else {
                val rival = rivalPool[(rank + year) % rivalPool.size]
                val rivalTitle = if (type == ReleaseType.ALBUM) "${rival.first} (LP)" else rival.first
                rows += ChartRow(
                    rank = rank,
                    title = rivalTitle,
                    artistName = rival.second,
                    genre = rival.third,
                    isPlayer = false,
                    weeksOnChart = ((rank * 3 + year) % 14) + 1,
                    criticScore = 58 + ((rank * 7 + year) % 34)
                )
            }
        }
        return rows
    }

    data class FallOffStatus(
        val isActive: Boolean,
        val isFallingOff: Boolean,
        val daysRemaining: Int,
        val daysOverdue: Int,
        val fameFloor: Int
    )

    fun calculateFameFloor(career: CareerEntity): Int {
        if (!career.hasHadHit) return 6
        // Once an artist lands a hit, legacy fame never sinks all the way back to the starting 6
        return max(16, (career.peakFameReached * 0.38f).roundToInt())
    }

    fun getFallOffStatus(career: CareerEntity): FallOffStatus {
        val floor = calculateFameFloor(career)
        if (!career.hasHadHit || career.lastHitDayIndex < 0) {
            return FallOffStatus(
                isActive = false,
                isFallingOff = false,
                daysRemaining = 0,
                daysOverdue = 0,
                fameFloor = floor
            )
        }
        val elapsed = (career.currentDayIndex - career.lastHitDayIndex).coerceAtLeast(0)
        val remaining = (HIT_GRACE_DAYS - elapsed).coerceAtLeast(0)
        val overdue = (elapsed - HIT_GRACE_DAYS).coerceAtLeast(0)
        return FallOffStatus(
            isActive = true,
            isFallingOff = overdue > 0 && career.fame > floor,
            daysRemaining = remaining,
            daysOverdue = overdue,
            fameFloor = floor
        )
    }

    /**
     * Computes fame decay between oldDayIndex and newDayIndex when past the 120-day hit single timer.
     */
    fun calculateFallOffFameAfterAdvance(career: CareerEntity, oldDayIndex: Int, newDayIndex: Int): Int {
        if (!career.hasHadHit || career.lastHitDayIndex < 0) return career.fame
        val floor = calculateFameFloor(career)
        if (career.fame <= floor) return career.fame

        val decayStart = career.lastHitDayIndex + HIT_GRACE_DAYS
        if (newDayIndex <= decayStart) return career.fame

        val oldOverdue = (oldDayIndex - decayStart).coerceAtLeast(0)
        val newOverdue = (newDayIndex - decayStart).coerceAtLeast(0)
        val intervalsCrossed = (newOverdue / 14) - (oldOverdue / 14)
        if (intervalsCrossed <= 0) return career.fame

        val decayPerInterval = if (newOverdue > 240) 3 else 2
        return (career.fame - (intervalsCrossed * decayPerInterval)).coerceAtLeast(floor)
    }

    fun calculateMonthlyExpenses(career: CareerEntity): Long {
        val (baseCost, fameRate) = when (career.studioTier) {
            0 -> 420L to 12L
            1 -> 1_250L to 28L
            2 -> 3_800L to 70L
            else -> 10_500L to 150L
        }
        return baseCost + (career.fame * fameRate)
    }

    fun buildHallOfFameEntry(career: CareerEntity, releases: List<ReleaseEntity>): HallOfFameEntity {
        val numberOnes = releases.count { it.peakChartPosition == 1 }
        val topTens = releases.count { it.peakChartPosition <= 10 }
        val singleHits = releases.count { it.type == ReleaseType.SINGLE && it.peakChartPosition <= HIT_SINGLE_CUTOFF }
        val avgCritic = if (releases.isEmpty()) 0 else releases.map { it.criticScore }.average().roundToInt()
        val bestSong = releases.minByOrNull { it.peakChartPosition }?.title
            ?: releases.maxByOrNull { it.criticScore }?.title
            ?: "Unreleased Demo"
        val date = dayIndexToEraDate(career.currentDayIndex)
        val yearsCount = (date.year - START_YEAR).coerceAtLeast(1)
        val peakFame = max(career.peakFameReached, career.fame)

        val netWorthPoints = (career.cash.coerceAtLeast(0L) / 250L)
        val fanPoints = (career.fans / 120L)
        val hitPoints = (numberOnes * 14_000L) + (topTens * 4_500L) + (singleHits * 1_800L)
        val craftPoints = (avgCritic * 110L) + (peakFame * 180L) + (yearsCount * 350L)
        val careerScore = (netWorthPoints + fanPoints + hitPoints + craftPoints + career.legacyScoreModifier).coerceAtLeast(100L)

        val careerGrade = when {
            careerScore >= 120_000L -> "S+"
            careerScore >= 65_000L -> "S"
            careerScore >= 32_000L -> "A"
            careerScore >= 14_000L -> "B"
            careerScore >= 5_000L -> "C"
            else -> "D"
        }

        val legacyRank = when {
            numberOnes >= 5 && avgCritic >= 76 -> "Diamond Era Monarch"
            numberOnes >= 4 || careerScore >= 100_000L -> "Generational Icon"
            topTens >= 4 && career.fame < (peakFame - 20) -> "Faded Hitmaker"
            numberOnes >= 1 || topTens >= 3 -> "Chart Legend"
            avgCritic >= 82 && releases.size >= 3 -> "Critically Revered Auteur"
            singleHits == 1 && releases.size >= 4 -> "One-Hit Wonder Survivor"
            career.fans >= 60_000L -> "Touring Headliner"
            releases.isEmpty() -> "Forgotten Y2K Demo"
            else -> "Cult Underground Name"
        }

        val arcDetail = when {
            !career.hasHadHit ->
                "Never broke into the Top 40 singles, carving out an independent lane across $yearsCount years."
            career.fame < peakFame - 22 ->
                "Surged to a dazzling $peakFame/100 peak fame before cooling off in the later era, yet never lost core recognition."
            else ->
                "Maintained formidable relevance (ending at ${career.fame}/100 fame from a $peakFame peak) without a major fall-off."
        }
        val reviewDetail = when {
            releases.isEmpty() -> "Left the industry before dropping an official record."
            avgCritic >= 80 && topTens >= 2 -> "Rarely balanced $topTens Top-10 smashes with an enviable $avgCritic/100 critic average."
            avgCritic >= 80 -> "Earned deep respect from music press ($avgCritic/100 avg) on flagship work like \"$bestSong\"."
            topTens >= 2 -> "Built a commercial powerhouse ($topTens Top-10 hits, $numberOnes #1s) led by \"$bestSong\"."
            else -> "Delivered ${releases.size} official releases over $yearsCount years, headlined by \"$bestSong\"."
        }
        val legacyContext = "${career.artistName} ($careerGrade Tier) defined a $yearsCount-year ${career.genre.displayName} run. $arcDetail $reviewDetail"

        return HallOfFameEntity(
            artistName = career.artistName,
            genre = career.genre,
            yearsActive = "2000–${date.year}",
            finalNetWorth = career.cash,
            totalFans = career.fans,
            numberOneHits = numberOnes,
            totalReleases = releases.size,
            avgCriticScore = avgCritic,
            bestSongTitle = bestSong,
            legacyRank = legacyRank,
            legacyContext = legacyContext,
            careerScore = careerScore,
            careerGrade = careerGrade,
            peakFame = peakFame
        )
    }

    fun formatMoney(amount: Long): String {
        val absVal = abs(amount)
        val formatted = when {
            absVal >= 1_000_000_000L -> String.format("%.2fB", absVal / 1_000_000_000.0)
            absVal >= 1_000_000L -> String.format("%.2fM", absVal / 1_000_000.0)
            absVal >= 10_000L -> String.format("%.1fK", absVal / 1_000.0)
            else -> java.text.NumberFormat.getIntegerInstance().format(absVal)
        }
        return if (amount < 0) "-$$formatted" else "$$formatted"
    }

    fun formatCount(count: Long): String {
        return when {
            count >= 1_000_000_000L -> String.format("%.2fB", count / 1_000_000_000.0)
            count >= 1_000_000L -> String.format("%.2fM", count / 1_000_000.0)
            count >= 1_000L -> String.format("%.1fK", count / 1_000.0)
            else -> count.toString()
        }
    }
}
