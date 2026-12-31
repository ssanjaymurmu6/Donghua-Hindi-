package com.example.data.model

import com.example.R
import com.example.data.local.CategoryEntity
import com.example.data.local.EpisodeEntity
import com.example.data.local.MemberProfileEntity
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.VideoEntity

object CatalogSeed {
    val HERO_NOCTURNE = R.drawable.img_hero_nocturne_1798640986044
    val POSTER_DESERT = R.drawable.img_poster_desert_1798640987231
    val POSTER_OCEAN = R.drawable.img_poster_ocean_1798640948456
    val POSTER_ALPINE = R.drawable.img_poster_alpine_1798640988741

    private val artworkList = listOf(HERO_NOCTURNE, POSTER_DESERT, POSTER_OCEAN, POSTER_ALPINE)
    private val validArtworkResIds = artworkList.toSet()

    private val seedArtworkByVideoId by lazy {
        videos.associate { it.id to it.posterRes }
    }

    /**
     * Resolves a Room-cached drawable resource ID to the current build's valid R.drawable ID.
     * Prevents Resources.NotFoundException whenever Gradle/aapt2 shifts resource integers on rebuild.
     */
    fun resolveArtworkRes(videoId: String, storedResId: Int): Int {
        if (storedResId in validArtworkResIds) return storedResId
        seedArtworkByVideoId[videoId]?.let { return it }
        val index = (videoId.hashCode() and Int.MAX_VALUE) % artworkList.size
        return artworkList[index]
    }

    // Verified open-license even-dimension H.264 HTTPS streams returning HTTP 206 Partial Content
    private const val STREAM_TEARS_OF_STEEL_720 = "https://download.blender.org/demo/movies/ToS/tears_of_steel_720p.mov" // 1280x534 Main L3.1
    private const val STREAM_SINTEL_1080 = "https://download.blender.org/durian/trailer/sintel_trailer-1080p.mp4" // 1920x1080 High L5.0
    private const val STREAM_SINTEL_720 = "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4" // 1280x720 High L3.1
    private const val STREAM_SINTEL_HD = "https://media.w3.org/2010/05/sintel/trailer_hd.mp4" // 1920x1080 High L5.0
    private const val STREAM_SINTEL_SD = "https://media.w3.org/2010/05/sintel/trailer.mp4" // 854x480 High L3.0
    private const val STREAM_BUNNY_FULL = "https://archive.org/download/ElephantsDream/ed_1024_512kb.mp4" // 426x240 Baseline L1.3
    private const val STREAM_BUNNY_TRAILER = "https://download.blender.org/peach/trailer/trailer_1080p.mov" // 1920x1080 Main L4.0
    private const val STREAM_BUNNY_EXO = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4" // 320x180 Baseline L1.3
    private const val STREAM_MOVIE_300 = "https://media.w3.org/2010/05/video/movie_300.mp4" // 320x240 Baseline L3.0
    private const val STREAM_PEACH_TRAILER = "https://download.blender.org/peach/trailer/trailer_1080p.mov" // 1920x1080 Main L4.0
    private const val STREAM_FRIDAY = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/friday.mp4" // 640x480 Main L3.0
    private const val STREAM_FLOWER = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4" // 960x540 High L3.1

    val videos: List<VideoEntity> = listOf(
        VideoEntity(
            id = "nocturne_shibuya",
            title = "Nocturne in Amber",
            synopsis = "After a midnight blackout reveals a coded transmission above rain-soaked Tokyo, an insomniac sound engineer traces the signal across five disappearing rooftops before dawn.",
            genre = "Neo-Noir",
            releaseYear = 2026,
            durationSeconds = 734,
            requiredTier = MembershipTier.PREMIER.name,
            type = ContentType.MOVIE.name,
            streamUrl = STREAM_TEARS_OF_STEEL_720,
            posterRes = HERO_NOCTURNE,
            backdropRes = HERO_NOCTURNE,
            accentHex = 0xFFF5B041L,
            rating = "8.9",
            director = "Kenji Takahashi",
            castCsv = "Aoi Nakamura|David Osei|Mina Park",
            isFeatured = true,
            isOriginal = true,
            isAwardWinner = true,
            qualityTag = "4K HDR",
            tagsCsv = "rainy|mystery|tokyo|atmospheric|slow-burn|noir|cyberpunk"
        ),
        VideoEntity(
            id = "obsidian_horizon",
            title = "Obsidian Meridian",
            synopsis = "Two cartographers charting a newly shifted salt basin discover a towering basalt spire that echoes radio signals recorded thirty years in the future.",
            genre = "Sci-Fi",
            releaseYear = 2025,
            durationSeconds = 888,
            requiredTier = MembershipTier.PLUS.name,
            type = ContentType.MOVIE.name,
            streamUrl = STREAM_SINTEL_1080,
            posterRes = POSTER_DESERT,
            backdropRes = POSTER_DESERT,
            accentHex = 0xFFD97736L,
            rating = "8.6",
            director = "Nadia Benali",
            castCsv = "Tomas Herrera|Priya Nair|Jonas Lind",
            isFeatured = false,
            isOriginal = true,
            isAwardWinner = true,
            qualityTag = "4K HDR",
            tagsCsv = "desert|mind-bending|expansive|sci-fi|existential|slow-burn"
        ),
        VideoEntity(
            id = "keeper_of_fog",
            title = "The Last Beacon",
            synopsis = "Isolated on a gale-swept northern headland during the final winter of manual lighthouses, a veteran keeper welcomes a stranded hydrographer carrying an unspoken secret.",
            genre = "Drama",
            releaseYear = 2026,
            durationSeconds = 653,
            requiredTier = MembershipTier.FREE.name,
            type = ContentType.SERIES.name,
            streamUrl = STREAM_BUNNY_FULL,
            posterRes = POSTER_OCEAN,
            backdropRes = POSTER_OCEAN,
            accentHex = 0xFF58A6FFL,
            rating = "8.4",
            director = "Maeve Gallagher",
            castCsv = "Ewan McAllister|Claire Moreau|Soren Holm",
            isFeatured = false,
            isOriginal = true,
            isAwardWinner = false,
            qualityTag = "1080p HD",
            tagsCsv = "stormy|intimate|ocean|emotional|cozy|character-study|drama"
        ),
        VideoEntity(
            id = "above_cloudline",
            title = "Above the Cloudline",
            synopsis = "Filmed across eighteen months at 3,800 meters, this meditative documentary captures the glaciologists and architects keeping a timber sky-observatory alive above the clouds.",
            genre = "Documentary",
            releaseYear = 2025,
            durationSeconds = 596,
            requiredTier = MembershipTier.FREE.name,
            type = ContentType.DOCUMENTARY.name,
            streamUrl = STREAM_SINTEL_720,
            posterRes = POSTER_ALPINE,
            backdropRes = POSTER_ALPINE,
            accentHex = 0xFF64B5F6L,
            rating = "9.0",
            director = "Lukas Weber",
            castCsv = "Dr. Elena Conti|Marco Ferri",
            isFeatured = false,
            isOriginal = false,
            isAwardWinner = true,
            qualityTag = "4K HDR",
            tagsCsv = "nature|alpine|calm|cozy|documentary|inspiring|mountains"
        ),
        VideoEntity(
            id = "red_hour_protocol",
            title = "After the Red Hour",
            synopsis = "A night-shift air traffic controller in Reykjavik receives a distress call from a flight that vanished from radar six winters earlier.",
            genre = "Thriller",
            releaseYear = 2026,
            durationSeconds = 1200,
            requiredTier = MembershipTier.PREMIER.name,
            type = ContentType.SERIES.name,
            streamUrl = STREAM_SINTEL_HD,
            posterRes = HERO_NOCTURNE,
            backdropRes = HERO_NOCTURNE,
            accentHex = 0xFFE05A47L,
            rating = "8.7",
            director = "Astrid Sigurdsson",
            castCsv = "Hannah Berg|Liam Sato|Petra Novak",
            isFeatured = false,
            isOriginal = true,
            isAwardWinner = false,
            qualityTag = "4K HDR",
            tagsCsv = "tense|mystery|thriller|night|binge|suspense|mind-bending"
        ),
        VideoEntity(
            id = "dune_chorus",
            title = "Songs of Salt & Wind",
            synopsis = "An acoustic portrait of nomadic instrument makers who tune resonant brass chimes to desert thermal winds across the southern canyonlands.",
            genre = "Documentary",
            releaseYear = 2024,
            durationSeconds = 480,
            requiredTier = MembershipTier.FREE.name,
            type = ContentType.SHORT.name,
            streamUrl = STREAM_MOVIE_300,
            posterRes = POSTER_DESERT,
            backdropRes = POSTER_DESERT,
            accentHex = 0xFFE5A044L,
            rating = "8.2",
            director = "Farid Mansour",
            castCsv = "Amira Haddad|Youssef Taleb",
            isFeatured = false,
            isOriginal = false,
            isAwardWinner = true,
            qualityTag = "1080p HD",
            tagsCsv = "music|desert|short|calm|art|culture|cozy"
        ),
        VideoEntity(
            id = "harbor_glass",
            title = "Glass Harbor",
            synopsis = "When a coastal ferry route shuts down for good, three former deckhands spend one last fogbound crossing settling old debts and rekindling forgotten friendships.",
            genre = "Drama",
            releaseYear = 2025,
            durationSeconds = 960,
            requiredTier = MembershipTier.PLUS.name,
            type = ContentType.MOVIE.name,
            streamUrl = STREAM_BUNNY_TRAILER,
            posterRes = POSTER_OCEAN,
            backdropRes = POSTER_OCEAN,
            accentHex = 0xFF4CA8B8L,
            rating = "8.1",
            director = "Mateo Alvarez",
            castCsv = "Sofia Reyes|Daniel Cho|Owen Brooks",
            isFeatured = false,
            isOriginal = false,
            isAwardWinner = false,
            qualityTag = "1080p HD",
            tagsCsv = "friendship|nostalgia|ocean|heartfelt|drama|weekend"
        ),
        VideoEntity(
            id = "quiet_summit",
            title = "Zero Visibility",
            synopsis = "A kinetic short following a high-altitude rescue pilot navigating treacherous alpine thermals to deliver vital supplies before sunset.",
            genre = "Action",
            releaseYear = 2026,
            durationSeconds = 360,
            requiredTier = MembershipTier.PLUS.name,
            type = ContentType.SHORT.name,
            streamUrl = STREAM_PEACH_TRAILER,
            posterRes = POSTER_ALPINE,
            backdropRes = POSTER_ALPINE,
            accentHex = 0xFF7B90D2L,
            rating = "7.9",
            director = "Viktor Kolar",
            castCsv = "Maxime Laurent|Anika Bose",
            isFeatured = false,
            isOriginal = true,
            isAwardWinner = false,
            qualityTag = "4K HDR",
            tagsCsv = "short|fast-paced|mountains|adrenaline|action"
        ),
        VideoEntity(
            id = "velvet_frequency",
            title = "Velvet Frequency",
            synopsis = "Inside an underground vinyl archive in Osaka, a late-night DJ pieces together the identity of an anonymous composer whose acetate discs predict citywide storms.",
            genre = "Neo-Noir",
            releaseYear = 2024,
            durationSeconds = 780,
            requiredTier = MembershipTier.PREMIER.name,
            type = ContentType.SERIES.name,
            streamUrl = STREAM_SINTEL_SD,
            posterRes = HERO_NOCTURNE,
            backdropRes = HERO_NOCTURNE,
            accentHex = 0xFFCA8A4BL,
            rating = "8.8",
            director = "Haruto Sato",
            castCsv = "Rina Fujimoto|Julian Cole|Kenzo Ito",
            isFeatured = false,
            isOriginal = true,
            isAwardWinner = true,
            qualityTag = "4K HDR",
            tagsCsv = "music|jazz|noir|night|mystery|mind-bending|stylish"
        ),
        VideoEntity(
            id = "canyon_drift",
            title = "Meridian Run",
            synopsis = "An endurance photographer sets off across rugged red-rock switchbacks at golden hour chasing the rarest atmospheric mirage in the southwest.",
            genre = "Adventure",
            releaseYear = 2025,
            durationSeconds = 540,
            requiredTier = MembershipTier.FREE.name,
            type = ContentType.DOCUMENTARY.name,
            streamUrl = STREAM_BUNNY_EXO,
            posterRes = POSTER_DESERT,
            backdropRes = POSTER_DESERT,
            accentHex = 0xFFCC6B49L,
            rating = "7.8",
            director = "Samira Patel",
            castCsv = "Gabe Ortiz|Tessa Lane",
            isFeatured = false,
            isOriginal = false,
            isAwardWinner = false,
            qualityTag = "1080p HD",
            tagsCsv = "road-trip|adventure|desert|inspiring|short"
        ),
        VideoEntity(
            id = "winter_tide",
            title = "Saltwater Letters",
            synopsis = "After inheriting a weathered boatyard in Maine, a marine architect discovers sixty years of unsent correspondence tucked inside the cedar hull of a racing sloop.",
            genre = "Drama",
            releaseYear = 2024,
            durationSeconds = 840,
            requiredTier = MembershipTier.PLUS.name,
            type = ContentType.MOVIE.name,
            streamUrl = STREAM_FLOWER,
            posterRes = POSTER_OCEAN,
            backdropRes = POSTER_OCEAN,
            accentHex = 0xFF6B8E9BL,
            rating = "8.3",
            director = "Gwen Harper",
            castCsv = "Nora Bennett|Theo Alvarez|June Kim",
            isFeatured = false,
            isOriginal = false,
            isAwardWinner = true,
            qualityTag = "1080p HD",
            tagsCsv = "romance|cozy|history|coastal|emotional|weekend"
        ),
        VideoEntity(
            id = "solstice_observatory",
            title = "Solstice Drift",
            synopsis = "Two rival astrophysicists locked inside a snowbound summit lab during a record solar storm must collaborate before their orbital telescope loses power forever.",
            genre = "Sci-Fi",
            releaseYear = 2026,
            durationSeconds = 920,
            requiredTier = MembershipTier.PREMIER.name,
            type = ContentType.MOVIE.name,
            streamUrl = STREAM_FRIDAY,
            posterRes = POSTER_ALPINE,
            backdropRes = POSTER_ALPINE,
            accentHex = 0xFFF5B041L,
            rating = "9.1",
            director = "Emilie Rocher",
            castCsv = "Victor Chen|Maya Solis|Arthur Hayes",
            isFeatured = false,
            isOriginal = true,
            isAwardWinner = true,
            qualityTag = "4K HDR",
            tagsCsv = "sci-fi|space|mountains|tense|chamber-drama|mind-bending"
        )
    )

    val episodes: List<EpisodeEntity> = listOf(
        EpisodeEntity(
            id = "keeper_ep1",
            seriesId = "keeper_of_fog",
            episodeNumber = 1,
            title = "Foghorn at Four",
            durationSeconds = 653,
            synopsis = "A storm front severs the supply boat as an unscheduled flare lights the outer channel.",
            streamUrl = STREAM_BUNNY_FULL
        ),
        EpisodeEntity(
            id = "keeper_ep2",
            seriesId = "keeper_of_fog",
            episodeNumber = 2,
            title = "Salt & Brass",
            durationSeconds = 596,
            synopsis = "Repairs on the rotating Fresnel lens reveal initials carved by the previous keeper.",
            streamUrl = STREAM_SINTEL_720
        ),
        EpisodeEntity(
            id = "keeper_ep3",
            seriesId = "keeper_of_fog",
            episodeNumber = 3,
            title = "Low Water Mark",
            durationSeconds = 480,
            synopsis = "At spring ebb, a rusted sounding buoy washes ashore with intact logbooks.",
            streamUrl = STREAM_MOVIE_300
        ),
        EpisodeEntity(
            id = "red_ep1",
            seriesId = "red_hour_protocol",
            episodeNumber = 1,
            title = "Ghost Transponder",
            durationSeconds = 420,
            synopsis = "A silent blip crosses sector seven matching a discontinued airline tail code.",
            streamUrl = STREAM_SINTEL_HD
        ),
        EpisodeEntity(
            id = "red_ep2",
            seriesId = "red_hour_protocol",
            episodeNumber = 2,
            title = "Whiteout Corridor",
            durationSeconds = 540,
            synopsis = "The tower crew confronts contradictory satellite records as dawn fails to arrive.",
            streamUrl = STREAM_TEARS_OF_STEEL_720
        ),
        EpisodeEntity(
            id = "velvet_ep1",
            seriesId = "velvet_frequency",
            episodeNumber = 1,
            title = "Side A: Amber Rain",
            durationSeconds = 480,
            synopsis = "A courier leaves an unlabeled lacquer disc on the booth turntable during a monsoon.",
            streamUrl = STREAM_SINTEL_SD
        ),
        EpisodeEntity(
            id = "velvet_ep2",
            seriesId = "velvet_frequency",
            episodeNumber = 2,
            title = "Deadwax Cipher",
            durationSeconds = 510,
            synopsis = "Microscopic coordinates etched into the run-out groove point to an abandoned studio.",
            streamUrl = STREAM_BUNNY_TRAILER
        )
    )

    val defaultProfile: MemberProfileEntity = MemberProfileEntity(
        id = 1,
        displayName = "Alex Rivera",
        activeTier = MembershipTier.FREE.name,
        billingCycle = BillingCycle.MONTHLY.name,
        memberSince = System.currentTimeMillis()
    )

    val defaultPlans: List<MembershipPlanEntity> = MembershipTier.entries.map { tier ->
        MembershipPlanEntity.fromDomain(MembershipPlan.fromDefault(tier))
    }

    val defaultCategories: List<CategoryEntity> = listOf(
        CategoryEntity(
            id = "cat_neo_noir",
            name = "Neo-Noir",
            description = "Atmospheric midnight mysteries & stylized thrillers",
            sortOrder = 0,
            isVisible = true
        ),
        CategoryEntity(
            id = "cat_scifi",
            name = "Sci-Fi",
            description = "Mind-bending worlds & futuristic voyages",
            sortOrder = 1,
            isVisible = true
        ),
        CategoryEntity(
            id = "cat_action",
            name = "Action",
            description = "High-energy battles & heroic quests",
            sortOrder = 2,
            isVisible = true
        ),
        CategoryEntity(
            id = "cat_drama",
            name = "Drama",
            description = "Character-driven stories & heartfelt journeys",
            sortOrder = 3,
            isVisible = true
        ),
        CategoryEntity(
            id = "cat_thriller",
            name = "Thriller",
            description = "High-stakes suspense & gripping twists",
            sortOrder = 4,
            isVisible = true
        ),
        CategoryEntity(
            id = "cat_adventure",
            name = "Adventure",
            description = "Epic expeditions across uncharted realms",
            sortOrder = 5,
            isVisible = true
        ),
        CategoryEntity(
            id = "cat_documentary",
            name = "Documentary",
            description = "Real-world portraits, craft & expeditions",
            sortOrder = 6,
            isVisible = true
        )
    )
}
