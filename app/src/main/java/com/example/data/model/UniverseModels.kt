package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class WorldId(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val accentColor: Color,
    val softColor: Color,
    val skyTop: Color,
    val skyBottom: Color,
    val mapX: Float,
    val mapY: Float
) {
    CLOUD_ISLAND(
        "cloud_island", "Cloud Island", "Soft cotton hills & sky puffs", "01",
        Color(0xFF7CA7E8), Color(0xFFD9ECFF), Color(0xFFEDF6FF), Color(0xFFFFF3F8),
        0.50f, 0.10f
    ),
    JELLYFISH_OCEAN(
        "jellyfish_ocean", "Jellyfish Ocean", "Glowing chimes beneath the waves", "02",
        Color(0xFF7B8CE6), Color(0xFFDBDFFF), Color(0xFFE7EEFF), Color(0xFFDBF6F7),
        0.22f, 0.23f
    ),
    MOONCAKE_VILLAGE(
        "mooncake_village", "Mooncake Village", "Warm lanterns & honey ovens", "03",
        Color(0xFFDD925C), Color(0xFFFFE5CC), Color(0xFFFFF4E6), Color(0xFFFFE8F0),
        0.78f, 0.22f
    ),
    MUSHROOM_FOREST(
        "mushroom_forest", "Mushroom Forest", "Mossy trails & tiny mail posts", "04",
        Color(0xFF5EAA82), Color(0xFFCDEFD9), Color(0xFFECFBF2), Color(0xFFFFF9E7),
        0.26f, 0.40f
    ),
    STARRY_PLANET(
        "starry_planet", "Starry Planet", "Lost baby stars & quiet orbits", "05",
        Color(0xFF8C6FD9), Color(0xFFE4D8FF), Color(0xFFEFE9FF), Color(0xFFFFEDF7),
        0.74f, 0.39f
    ),
    PAPER_KINGDOM(
        "paper_kingdom", "Paper Kingdom", "Folded origami cranes & postcards", "06",
        Color(0xFFE07FA3), Color(0xFFFFDCE8), Color(0xFFFFF0F5), Color(0xFFFFF8EC),
        0.22f, 0.57f
    ),
    BUBBLE_VALLEY(
        "bubble_valley", "Bubble Valley", "Iridescent ponds & happy blobs", "07",
        Color(0xFF5CB4D6), Color(0xFFCDEFFD), Color(0xFFEBF9FF), Color(0xFFF3ECFF),
        0.78f, 0.56f
    ),
    SLEEPY_TOWN(
        "sleepy_town", "Sleepy Town", "Soft pillows & starry nightlights", "08",
        Color(0xFF937DC2), Color(0xFFE2D7F6), Color(0xFFF2ECFF), Color(0xFFFFF2EA),
        0.27f, 0.74f
    ),
    TINY_RAILWAY(
        "tiny_railway", "Tiny Railway", "Wooden bridges across floating hills", "09",
        Color(0xFFD69F45), Color(0xFFFFEFC4), Color(0xFFFFF9E6), Color(0xFFEBF9F0),
        0.74f, 0.73f
    ),
    RAINMAKERS_GARDEN(
        "rainmakers_garden", "Rainmaker's Garden", "Rainbows, tea & crystal dew", "10",
        Color(0xFF5AA89C), Color(0xFFCAEFE8), Color(0xFFEBFAF7), Color(0xFFEFF4FF),
        0.50f, 0.88f
    );

    companion object {
        fun fromId(id: String): WorldId = entries.firstOrNull { it.id == id } ?: CLOUD_ISLAND
    }
}

enum class CreatureSpecies {
    CLOUD_BUNNY, JELLY_BELL, MOON_KITTY, BLOB_MOCHI, MUSHROOM_OWL,
    STAR_FOXY, BUBBLE_FISH, PAPER_CRANE, PUFF_SHEEP, SNAIL_DROP,
    DREAM_TRAINER, SLEEPY_BEAR, RAIN_FROG, ODDITY_MOTH, BONSAI_SPRITE,
    FIREFLY_BEE, LANTERN_KOI, PETAL_MOUSE, PEBBLE_TURTLE, DEW_CHICK
}

enum class CreatureMood(val label: String) {
    IDLE("Calm"),
    HAPPY("Happy"),
    SLEEPY("Sleepy"),
    EXCITED("Excited"),
    SHY("Shy")
}

enum class CreatureAccessory(val id: String, val label: String) {
    NONE("none", "None"),
    BOW("bow", "Ribbon Bow"),
    HALO("halo", "Star Halo"),
    LEAF("leaf", "Tiny Leaf"),
    CROWN("crown", "Mini Crown"),
    GLASSES("glasses", "Round Glasses"),
    SCARF("scarf", "Cozy Scarf"),
    BERET("beret", "Artist Beret")
}

data class CreatureDefinition(
    val id: String,
    val name: String,
    val title: String,
    val species: CreatureSpecies,
    val world: WorldId,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val personality: String,
    val rarity: String, // Common, Rare, Secret
    val unlockHint: String,
    val unlockGameId: String? = null,
    val defaultUnlocked: Boolean = false
)

data class MiniGameDefinition(
    val id: String,
    val number: Int,
    val title: String,
    val tagline: String,
    val world: WorldId,
    val category: String,
    val mood: String,
    val accentColor: Color,
    val softColor: Color,
    val isOriginalBonus: Boolean = false,
    val mascotCreatureId: String,
    val unlockStarsRequired: Int = 0
)

data class DecorationDefinition(
    val id: String,
    val title: String,
    val description: String,
    val world: WorldId,
    val accentColor: Color,
    val unlockStars: Int
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val category: String
)

data class DefaultProfileSeed(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val themeId: String,
    val mascotId: String,
    val welcomeMessage: String
)

object UniverseCatalog {
    val defaultProfiles = listOf(
        DefaultProfileSeed(
            id = "didi",
            displayName = "Didi's Little Universe",
            subtitle = "Warm clouds, gentle tea & smiles",
            themeId = "lavender_dream",
            mascotId = "c_mochi_cloud",
            welcomeMessage = "Welcome home, Didi. Take a soft breath and enjoy your tiny universe."
        ),
        DefaultProfileSeed(
            id = "her",
            displayName = "Her Little Universe",
            subtitle = "Baby pink skies & starry wishes",
            themeId = "cotton_candy",
            mascotId = "c_star_pip",
            welcomeMessage = "Every glowing star in this little sky was placed here just for you."
        ),
        DefaultProfileSeed(
            id = "me",
            displayName = "My Little Universe",
            subtitle = "Quiet corners & cozy creations",
            themeId = "mint_meadow",
            mascotId = "c_puff_wool",
            welcomeMessage = "No rush, no pressure—just soft worlds and gentle little joys."
        )
    )

    val creatures: List<CreatureDefinition> = listOf(
        CreatureDefinition("c_mochi_cloud", "Mochi", "Fluff Bunny", CreatureSpecies.CLOUD_BUNNY, WorldId.CLOUD_ISLAND, Color(0xFFFFFAF2), Color(0xFFFFD8E8), Color(0xFFFFB4CE), "Giggles whenever someone pats her ears.", "Common", "Friend from the start", defaultUnlocked = true),
        CreatureDefinition("c_lulu_jelly", "Lulu", "Bell Jelly", CreatureSpecies.JELLY_BELL, WorldId.JELLYFISH_OCEAN, Color(0xFFDCD3FF), Color(0xFFB5ECFF), Color(0xFFFFC9E0), "Hums lullabies in softly glowing bubbles.", "Common", "Friend from the start", defaultUnlocked = true),
        CreatureDefinition("c_yuzu_moon", "Yuzu", "Pastry Kitty", CreatureSpecies.MOON_KITTY, WorldId.MOONCAKE_VILLAGE, Color(0xFFFFE5B8), Color(0xFFFFC99C), Color(0xFFE89A68), "Always smells faintly of warm honey cakes.", "Common", "Friend from the start", defaultUnlocked = true),
        CreatureDefinition("c_boba_blob", "Boba", "Mochi Blob", CreatureSpecies.BLOB_MOCHI, WorldId.BUBBLE_VALLEY, Color(0xFFFFCEE1), Color(0xFFFFE9F1), Color(0xFFE289AE), "Bounces twice whenever a chord sounds nice.", "Common", "Play Blob Orchestra", "blob_orchestra"),
        CreatureDefinition("c_pip_owl", "Fern", "Postal Owl", CreatureSpecies.MUSHROOM_OWL, WorldId.MUSHROOM_FOREST, Color(0xFFCDEBD7), Color(0xFFFFF4DE), Color(0xFF7CB693), "Keeps secret stamped letters beneath one wing.", "Common", "Play Mushroom Mail", "mushroom_mail"),
        CreatureDefinition("c_star_pip", "Nova", "Star Foxy", CreatureSpecies.STAR_FOXY, WorldId.STARRY_PLANET, Color(0xFFFFEAA4), Color(0xFFFFFCEB), Color(0xFFE8B040), "Collects tiny fallen sparkles in a pocket.", "Rare", "Play Star Sweeper", "star_sweeper"),
        CreatureDefinition("c_finley_fish", "Finley", "Dream Fish", CreatureSpecies.BUBBLE_FISH, WorldId.JELLYFISH_OCEAN, Color(0xFFB8ECFF), Color(0xFFE2F9FF), Color(0xFF6AAEE0), "Swims in graceful figure-eights when calm.", "Common", "Play Fishy Dreams", "fishy_dreams"),
        CreatureDefinition("c_ori_crane", "Ori", "Paper Crane", CreatureSpecies.PAPER_CRANE, WorldId.PAPER_KINGDOM, Color(0xFFFFD8E8), Color(0xFFFFF7FA), Color(0xFFD688AB), "Folds herself into tiny hearts when happy.", "Rare", "Play Paper Planet", "paper_planet"),
        CreatureDefinition("c_puff_wool", "Nori", "Puff Sheep", CreatureSpecies.PUFF_SHEEP, WorldId.CLOUD_ISLAND, Color(0xFFFFFBF2), Color(0xFFD9EBFF), Color(0xFFB3CAE8), "Floating parcels ride safely on his fluff.", "Common", "Play Puffball Delivery", "puffball_delivery"),
        CreatureDefinition("c_shelly_snail", "Taro", "Spa Snail", CreatureSpecies.SNAIL_DROP, WorldId.MUSHROOM_FOREST, Color(0xFFD9C7FA), Color(0xFFE8F7EB), Color(0xFF967AD1), "Admires dew-beaded shells in calm mirrors.", "Common", "Play Snail Spa", "snail_spa"),
        CreatureDefinition("c_chuchu_train", "Pippin", "Conductor Cub", CreatureSpecies.DREAM_TRAINER, WorldId.TINY_RAILWAY, Color(0xFFFFDFBA), Color(0xFFD8EBFF), Color(0xFFE09F43), "Blows a gentle wooden whistle at sunsets.", "Rare", "Play Tiny Train of Dreams", "tiny_train"),
        CreatureDefinition("c_dozy_bear", "Dozy", "Pillow Bear", CreatureSpecies.SLEEPY_BEAR, WorldId.SLEEPY_TOWN, Color(0xFFE8D8FF), Color(0xFFFFF5E8), Color(0xFFAA92DC), "Falls asleep counting lavender clouds.", "Common", "Play Sleepyheads", "sleepyheads"),
        CreatureDefinition("c_drizzle_frog", "Dewy", "Rain Frog", CreatureSpecies.RAIN_FROG, WorldId.RAINMAKERS_GARDEN, Color(0xFFBCEAD3), Color(0xFFE9FBF2), Color(0xFF5FA886), "Carries a tiny leaf umbrella everywhere.", "Common", "Play Rainmaker's Pocket", "rainmakers_pocket"),
        CreatureDefinition("c_moth_muse", "Vesper", "Curio Moth", CreatureSpecies.ODDITY_MOTH, WorldId.PAPER_KINGDOM, Color(0xFFEAD4FF), Color(0xFFFFE5B8), Color(0xFF8C6FD9), "Loves dusty snowglobes and silver bells.", "Secret", "Play The Little Oddity Shop", "oddity_shop"),
        CreatureDefinition("c_bonsai_sprig", "Matcha", "Tea Sprite", CreatureSpecies.BONSAI_SPRITE, WorldId.RAINMAKERS_GARDEN, Color(0xFFC1EED3), Color(0xFFFFF4DC), Color(0xFF60A67E), "Naps beside warm ceramic teacups.", "Rare", "Play Teacup Bonsai", "teacup_bonsai"),
        CreatureDefinition("c_ember_bee", "Glimmer", "Firefly Bee", CreatureSpecies.FIREFLY_BEE, WorldId.STARRY_PLANET, Color(0xFFFFEBA0), Color(0xFF574A66), Color(0xFFF2BA49), "Paints soft glowing ribbons after dusk.", "Common", "Play Firefly Jar", "firefly_jar"),
        CreatureDefinition("c_lantern_koi", "Hana", "Lantern Koi", CreatureSpecies.LANTERN_KOI, WorldId.MOONCAKE_VILLAGE, Color(0xFFFFC9B5), Color(0xFFFFF2EA), Color(0xFFE88663), "Carries paper wishes down quiet streams.", "Rare", "Play Lantern Drift", "lantern_drift"),
        CreatureDefinition("c_petal_mouse", "Rosie", "Petal Mouse", CreatureSpecies.PETAL_MOUSE, WorldId.PAPER_KINGDOM, Color(0xFFFFD1E2), Color(0xFFFFF6F9), Color(0xFFD9789F), "Arranges blossoms by color and sparkle.", "Common", "Play Petal Kaleidoscope", "petal_kaleidoscope"),
        CreatureDefinition("c_pebble_turtle", "Bramble", "Zen Turtle", CreatureSpecies.PEBBLE_TURTLE, WorldId.MUSHROOM_FOREST, Color(0xFFC4DFD2), Color(0xFFD8D0E6), Color(0xFF7B9E8E), "Balances river pebbles with total patience.", "Secret", "Play Pebble Balance", "pebble_balance"),
        CreatureDefinition("c_dew_chick", "Chirp", "Dewdrop Chick", CreatureSpecies.DEW_CHICK, WorldId.BUBBLE_VALLEY, Color(0xFFFFF0A8), Color(0xFFCDEEFF), Color(0xFFE8BA40), "Hops along wet silk strings to sing notes.", "Secret", "Play Dewdrop Harp", "dewdrop_harp")
    )

    val miniGames: List<MiniGameDefinition> = listOf(
        // First 15 Signature Mini-Games
        MiniGameDefinition("cloud_cuddler", 1, "Cloud Cuddler", "Fluff, pat & dress cozy sky clouds", WorldId.CLOUD_ISLAND, "Comfort", "Gentle", Color(0xFF7CA7E8), Color(0xFFDCEEFF), false, "c_mochi_cloud"),
        MiniGameDefinition("jellyfish_lullaby", 2, "Jellyfish Lullaby", "Tap glowing jellyfish for ocean chords", WorldId.JELLYFISH_OCEAN, "Music", "Dreamy", Color(0xFF7B8CE6), Color(0xFFDCE0FF), false, "c_lulu_jelly"),
        MiniGameDefinition("mooncake_bakery", 3, "Mooncake Bakery", "Mix stardust batters & decorate treats", WorldId.MOONCAKE_VILLAGE, "Craft", "Warm", Color(0xFFDD925C), Color(0xFFFFE7D1), false, "c_yuzu_moon"),
        MiniGameDefinition("blob_orchestra", 4, "Blob Orchestra", "Bounce squishy blobs into silly songs", WorldId.BUBBLE_VALLEY, "Music", "Playful", Color(0xFFE07FA3), Color(0xFFFFDCEB), false, "c_boba_blob"),
        MiniGameDefinition("mushroom_mail", 5, "Mushroom Mail", "Guide cozy letters along mossy paths", WorldId.MUSHROOM_FOREST, "Puzzle", "Cozy", Color(0xFF5EAA82), Color(0xFFD3F2DE), false, "c_pip_owl"),
        MiniGameDefinition("star_sweeper", 6, "Star Sweeper", "Gather baby stars & trace constellations", WorldId.STARRY_PLANET, "Wonder", "Serene", Color(0xFF8C6FD9), Color(0xFFE5DBFF), false, "c_star_pip"),
        MiniGameDefinition("fishy_dreams", 7, "Fishy Dreams", "Arrange glowing stones & dream fish", WorldId.JELLYFISH_OCEAN, "Design", "Tranquil", Color(0xFF56A9CE), Color(0xFFD1F0FD), false, "c_finley_fish"),
        MiniGameDefinition("paper_planet", 8, "Paper Planet", "Fold origami creatures & pop-up skies", WorldId.PAPER_KINGDOM, "Craft", "Creative", Color(0xFFD9789F), Color(0xFFFFDEE9), false, "c_ori_crane"),
        MiniGameDefinition("puffball_delivery", 9, "Puffball Delivery", "Float parcels across cotton islands", WorldId.CLOUD_ISLAND, "Puzzle", "Airy", Color(0xFF6FA6DE), Color(0xFFD8EEFF), false, "c_puff_wool"),
        MiniGameDefinition("snail_spa", 10, "Snail Spa", "Decorate shells & tiny mossy gardens", WorldId.MUSHROOM_FOREST, "Design", "Soothing", Color(0xFF967AD1), Color(0xFFE7DEFB), false, "c_shelly_snail"),
        MiniGameDefinition("bubble_planet", 11, "Bubble Planet", "Mix colors & birth giggling bubble pals", WorldId.BUBBLE_VALLEY, "Wonder", "Light", Color(0xFF5CB4D6), Color(0xFFD2F1FD), false, "c_boba_blob"),
        MiniGameDefinition("tiny_train", 12, "Tiny Train of Dreams", "Connect sky rails & visit cloud stations", WorldId.TINY_RAILWAY, "Craft", "Nostalgic", Color(0xFFD69F45), Color(0xFFFFF0C8), false, "c_chuchu_train"),
        MiniGameDefinition("sleepyheads", 13, "Sleepyheads", "Style cozy pillows & dim nightlights", WorldId.SLEEPY_TOWN, "Comfort", "Bedtime", Color(0xFF8B73C6), Color(0xFFE5DBFA), false, "c_dozy_bear"),
        MiniGameDefinition("rainmakers_pocket", 14, "Rainmaker's Pocket", "Blend rain, snow, rainbows & sunsets", WorldId.RAINMAKERS_GARDEN, "Wonder", "Peaceful", Color(0xFF5AA89C), Color(0xFFD1F2EB), false, "c_drizzle_frog"),
        MiniGameDefinition("oddity_shop", 15, "The Little Oddity Shop", "Combine curios for secret magic", WorldId.PAPER_KINGDOM, "Wonder", "Whimsical", Color(0xFF8C6FD9), Color(0xFFE8DDFB), false, "c_moth_muse"),

        // 10 Additional Original Mini-Games
        MiniGameDefinition("teacup_bonsai", 16, "Teacup Bonsai", "Mist & bloom glowing miniature trees", WorldId.RAINMAKERS_GARDEN, "Design", "Zen", Color(0xFF5EAA82), Color(0xFFD4F2E1), true, "c_bonsai_sprig"),
        MiniGameDefinition("firefly_jar", 17, "Firefly Jar", "Trace light ribbons to gather fireflies", WorldId.STARRY_PLANET, "Comfort", "Glowing", Color(0xFFDAA434), Color(0xFFFFF1C1), true, "c_ember_bee"),
        MiniGameDefinition("lantern_drift", 18, "Lantern Drift", "Paint & float wish lanterns on water", WorldId.MOONCAKE_VILLAGE, "Craft", "Warm", Color(0xFFE28862), Color(0xFFFFE1D3), true, "c_lantern_koi"),
        MiniGameDefinition("petal_kaleidoscope", 19, "Petal Kaleidoscope", "Weave soft mirrored flower mandalas", WorldId.PAPER_KINGDOM, "Design", "Hypnotic", Color(0xFFE07FA3), Color(0xFFFFDDE9), true, "c_petal_mouse"),
        MiniGameDefinition("cloud_postcard", 20, "Cloud Stamp Postcard", "Stamp sky washes & cozy charms", WorldId.CLOUD_ISLAND, "Craft", "Sweet", Color(0xFF75A3DB), Color(0xFFDAE9FF), true, "c_mochi_cloud"),
        MiniGameDefinition("pebble_balance", 21, "Pebble Balance", "Stack smooth stones in quiet equilibrium", WorldId.MUSHROOM_FOREST, "Puzzle", "Zen", Color(0xFF6B9E8E), Color(0xFFD3E9E2), true, "c_pebble_turtle"),
        MiniGameDefinition("windchime_terrace", 22, "Windchime Terrace", "Hang chimes & sweep gentle sky breezes", WorldId.TINY_RAILWAY, "Music", "Breezy", Color(0xFF5D9FD6), Color(0xFFD4EBFF), true, "c_chuchu_train"),
        MiniGameDefinition("moss_terrarium", 23, "Moss Terrarium", "Layer pebbles & ferns in a glass globe", WorldId.SLEEPY_TOWN, "Design", "Earthy", Color(0xFF5B9F7A), Color(0xFFD3EEDD), true, "c_shelly_snail"),
        MiniGameDefinition("pillow_fort", 24, "Pillow Fort Architect", "Stack cushions, lights & sleepy plushies", WorldId.SLEEPY_TOWN, "Comfort", "Snug", Color(0xFFA07BC7), Color(0xFFE9DCFA), true, "c_dozy_bear"),
        MiniGameDefinition("dewdrop_harp", 25, "Dewdrop Harp", "Pluck shining morning drops on silk arcs", WorldId.BUBBLE_VALLEY, "Music", "Sparkling", Color(0xFF54B2CC), Color(0xFFD0F0F9), true, "c_dew_chick")
    )

    val decorations: List<DecorationDefinition> = listOf(
        DecorationDefinition("d_cotton_cloud", "Fluffy Cloud Arch", "A pillowy pastel arch above your hub.", WorldId.CLOUD_ISLAND, Color(0xFFD9ECFF), 0),
        DecorationDefinition("d_star_jar", "Wishing Star Jar", "Softly twinkles inside your profile nook.", WorldId.STARRY_PLANET, Color(0xFFFFEBA1), 3),
        DecorationDefinition("d_honey_lantern", "Honey Moon Lantern", "Glows amber beside Mooncake cottages.", WorldId.MOONCAKE_VILLAGE, Color(0xFFFFD6BA), 6),
        DecorationDefinition("d_jelly_lamp", "Jellyfish Nightlamp", "Floating ocean glow in lavender hues.", WorldId.JELLYFISH_OCEAN, Color(0xFFD8C7FF), 10),
        DecorationDefinition("d_moss_teapot", "Mossy Teapot House", "A tiny home steaming chamomile mist.", WorldId.MUSHROOM_FOREST, Color(0xFFBDEED6), 15),
        DecorationDefinition("d_paper_mobile", "Origami Sky Mobile", "Folded cranes turning in gentle breeze.", WorldId.PAPER_KINGDOM, Color(0xFFFFC8DD), 20),
        DecorationDefinition("d_bubble_fountain", "Rainbow Bubble Well", "Bubbles drifting into pastel sunlight.", WorldId.BUBBLE_VALLEY, Color(0xFFBFE3FF), 28),
        DecorationDefinition("d_pillow_moon", "Crescent Nap Pillow", "Extra-plush cushion for Sleepy Town.", WorldId.SLEEPY_TOWN, Color(0xFFE2D7F6), 36),
        DecorationDefinition("d_golden_bell", "Station Chime Bell", "Rings softly when tiny trains arrive.", WorldId.TINY_RAILWAY, Color(0xFFFFE49E), 45),
        DecorationDefinition("d_rainbow_bridge", "Dewdrop Rainbow", "A shimmering keepsake across every sky.", WorldId.RAINMAKERS_GARDEN, Color(0xFFCAEFE8), 55)
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition("a_first_play", "First Little Step", "Visit any mini-game in your universe.", 1, "Explore"),
        AchievementDefinition("a_five_games", "Curious Wanderer", "Play 5 different mini-games.", 5, "Explore"),
        AchievementDefinition("a_ten_games", "Storybook Explorer", "Play 10 different mini-games.", 10, "Explore"),
        AchievementDefinition("a_all_games", "Universe Keeper", "Experience all 25 mini-games.", 25, "Explore"),
        AchievementDefinition("a_stars_15", "Starlight Collector", "Gather 15 gentle stars.", 15, "Stars"),
        AchievementDefinition("a_stars_50", "Constellation Friend", "Gather 50 gentle stars.", 50, "Stars"),
        AchievementDefinition("a_creatures_8", "Cozy Caretaker", "Befriend 8 adorable creatures.", 8, "Friends"),
        AchievementDefinition("a_creatures_15", "Full Album Heart", "Befriend 15 adorable creatures.", 15, "Friends"),
        AchievementDefinition("a_note_keeper", "Kindness Writer", "Save a personal Little Note.", 1, "Heart"),
        AchievementDefinition("a_backup_safe", "Memory Guardian", "Create a backup snapshot of your world.", 1, "Care")
    )

    val defaultLittleNotes = listOf(
        "You deserve a peaceful little moment.",
        "It's okay to take things slowly.",
        "You make the world brighter.",
        "Every little step counts.",
        "Don't forget to appreciate yourself.",
        "Soft days are meaningful days too.",
        "You are allowed to rest without guilt.",
        "Something lovely is waiting to surprise you.",
        "Thank you for being wonderfully you."
    )

    val surpriseGreetings = listOf(
        "Mochi brought you a warm cloud puff!",
        "Nova spotted a wishing star just overhead.",
        "Yuzu baked a tiny honey mooncake for you.",
        "Lulu is humming a sleepy ocean tune.",
        "Dewy tucked a daisy behind your ear.",
        "Fern delivered a note folded into a heart."
    )

    fun gameById(id: String): MiniGameDefinition? = miniGames.firstOrNull { it.id == id }
    fun creatureById(id: String): CreatureDefinition? = creatures.firstOrNull { it.id == id }
    fun gamesForWorld(world: WorldId): List<MiniGameDefinition> = miniGames.filter { it.world == world }
}
