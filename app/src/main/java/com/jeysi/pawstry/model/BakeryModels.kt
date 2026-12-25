package com.jeysi.pawstry.model

enum class StationType(val displayName: String) {
    OVEN("Stone Oven"),
    ESPRESSO_BAR("Coffee Bar")
}

enum class RecipeId(
    val displayName: String,
    val subtitle: String,
    val station: StationType,
    val baseValue: Double,
    val baseTimeSec: Float,
    val unlockCost: Double,
    val baseUpgradeCost: Double,
    val warmthOnUnlock: Int,
    val accentHex: Long,
    val secondaryHex: Long
) {
    BUTTER_CROISSANT(
        displayName = "Butter Croissant",
        subtitle = "Flaky golden layers fresh from the hearth",
        station = StationType.OVEN,
        baseValue = 8.0,
        baseTimeSec = 3.2f,
        unlockCost = 0.0,
        baseUpgradeCost = 14.0,
        warmthOnUnlock = 5,
        accentHex = 0xFFE5A23A,
        secondaryHex = 0xFFF7D07A
    ),
    WOODLAND_DRIP(
        displayName = "Woodland Drip",
        subtitle = "Nutty slow-poured roast with pine-honey aroma",
        station = StationType.ESPRESSO_BAR,
        baseValue = 11.0,
        baseTimeSec = 2.9f,
        unlockCost = 0.0,
        baseUpgradeCost = 18.0,
        warmthOnUnlock = 5,
        accentHex = 0xFF7A482B,
        secondaryHex = 0xFFD9B89C
    ),
    HONEY_CINNAMON_ROLL(
        displayName = "Honey Cinnamon Roll",
        subtitle = "Swirled brioche glazed in warm clover honey",
        station = StationType.OVEN,
        baseValue = 28.0,
        baseTimeSec = 3.8f,
        unlockCost = 60.0,
        baseUpgradeCost = 45.0,
        warmthOnUnlock = 15,
        accentHex = 0xFFC4733B,
        secondaryHex = 0xFFFFF2DD
    ),
    MAPLE_OAT_LATTE(
        displayName = "Maple Oat Latte",
        subtitle = "Velvety steamed oat milk with a heart of foam",
        station = StationType.ESPRESSO_BAR,
        baseValue = 52.0,
        baseTimeSec = 3.5f,
        unlockCost = 145.0,
        baseUpgradeCost = 95.0,
        warmthOnUnlock = 22,
        accentHex = 0xFFC78F56,
        secondaryHex = 0xFFFAF1E3
    ),
    WILD_BERRY_TART(
        displayName = "Wild Berry Tart",
        subtitle = "Crisp almond crust brimming with woodland berries",
        station = StationType.OVEN,
        baseValue = 110.0,
        baseTimeSec = 4.4f,
        unlockCost = 380.0,
        baseUpgradeCost = 230.0,
        warmthOnUnlock = 35,
        accentHex = 0xFFA53B5E,
        secondaryHex = 0xFFE8B878
    ),
    MATCHA_CREAM_ROLL(
        displayName = "Matcha Cream Roll",
        subtitle = "Cloud-soft green tea sponge and vanilla cream",
        station = StationType.ESPRESSO_BAR,
        baseValue = 225.0,
        baseTimeSec = 4.2f,
        unlockCost = 920.0,
        baseUpgradeCost = 540.0,
        warmthOnUnlock = 48,
        accentHex = 0xFF6B945A,
        secondaryHex = 0xFFF7F0DC
    ),
    CHESTNUT_SCONE(
        displayName = "Chestnut Scone",
        subtitle = "Toasted woodland chestnuts folded in sweet butter",
        station = StationType.OVEN,
        baseValue = 470.0,
        baseTimeSec = 4.8f,
        unlockCost = 2_200.0,
        baseUpgradeCost = 1_250.0,
        warmthOnUnlock = 65,
        accentHex = 0xFF9C5F36,
        secondaryHex = 0xFFE6C296
    ),
    SPICED_CHAI_STEAM(
        displayName = "Spiced Chai Steam",
        subtitle = "Cardamom, star anise, and cinnamon-dusted foam",
        station = StationType.ESPRESSO_BAR,
        baseValue = 980.0,
        baseTimeSec = 4.6f,
        unlockCost = 5_400.0,
        baseUpgradeCost = 2_900.0,
        warmthOnUnlock = 85,
        accentHex = 0xFFB86C3B,
        secondaryHex = 0xFFF4DFC0
    ),
    GOLDEN_BRIOCHE(
        displayName = "Golden Honey Brioche",
        subtitle = "Braided sunlit loaf brushed with warm amber glaze",
        station = StationType.OVEN,
        baseValue = 2_150.0,
        baseTimeSec = 5.4f,
        unlockCost = 13_500.0,
        baseUpgradeCost = 7_200.0,
        warmthOnUnlock = 115,
        accentHex = 0xFFDF922D,
        secondaryHex = 0xFFFCE29F
    ),
    STARLIGHT_MILLE_FEUILLE(
        displayName = "Starlight Mille-Feuille",
        subtitle = "Caramelized puff pastry layered with vanilla bean custard",
        station = StationType.OVEN,
        baseValue = 5_200.0,
        baseTimeSec = 6.0f,
        unlockCost = 34_000.0,
        baseUpgradeCost = 18_000.0,
        warmthOnUnlock = 160,
        accentHex = 0xFFE8B44B,
        secondaryHex = 0xFF6B4E8A
    )
}

enum class HelperId(
    val displayName: String,
    val species: String,
    val roleTitle: String,
    val effectSummary: String,
    val baseHireCost: Double,
    val warmthBonus: Int,
    val primaryColorHex: Long,
    val accentColorHex: Long
) {
    PIP_FOX(
        displayName = "Pip",
        species = "Red Fox",
        roleTitle = "Hearth Baker",
        effectSummary = "Auto-bakes pastries & boosts oven speed +22%/lv",
        baseHireCost = 45.0,
        warmthBonus = 18,
        primaryColorHex = 0xFFD96932,
        accentColorHex = 0xFFFFF5E8
    ),
    MOCHI_CAT(
        displayName = "Mochi",
        species = "Calico Cat",
        roleTitle = "Head Barista",
        effectSummary = "Auto-brews drinks & speeds coffee bar +22%/lv",
        baseHireCost = 110.0,
        warmthBonus = 24,
        primaryColorHex = 0xFFF0D5B2,
        accentColorHex = 0xFF5D7F5B
    ),
    BRAMBLE_HEDGEHOG(
        displayName = "Bramble",
        species = "Hedgehog",
        roleTitle = "Table Greeter",
        effectSummary = "Auto-collects tips & boosts guest tips +16%/lv",
        baseHireCost = 320.0,
        warmthBonus = 34,
        primaryColorHex = 0xFF8C6447,
        accentColorHex = 0xFFE6C8A5
    ),
    WILLOW_OWL(
        displayName = "Willow",
        species = "Barn Owl",
        roleTitle = "Master Patissier",
        effectSummary = "Elevates craft: +20% all recipe value/lv",
        baseHireCost = 1_150.0,
        warmthBonus = 52,
        primaryColorHex = 0xFFDFCBB5,
        accentColorHex = 0xFF8D6748
    ),
    OTIS_BEAR(
        displayName = "Otis",
        species = "Woodland Bear",
        roleTitle = "Bean Roaster",
        effectSummary = "Signature roast: +28% all cafÃ© income/lv",
        baseHireCost = 4_600.0,
        warmthBonus = 80,
        primaryColorHex = 0xFF7B5036,
        accentColorHex = 0xFFC98C57
    )
}

enum class DecorId(
    val displayName: String,
    val description: String,
    val effectLabel: String,
    val cost: Double,
    val warmthBonus: Int
) {
    SECOND_TABLE(
        displayName = "Oak Bistro Table",
        description = "A round honey-oak table for a second regular",
        effectLabel = "+1 CafÃ© Seat",
        cost = 85.0,
        warmthBonus = 25
    ),
    FAIRY_LIGHTS(
        displayName = "Warm Fairy Lights",
        description = "Golden amber bulbs draped along the ceiling beams",
        effectLabel = "+18% Guest Tips",
        cost = 210.0,
        warmthBonus = 40
    ),
    SUNROOM_PLANTS(
        displayName = "Sunroom Ferns & Ivy",
        description = "Lush potted ferns & trailing ivy by the arched windows",
        effectLabel = "+20% Guest Pace",
        cost = 460.0,
        warmthBonus = 55
    ),
    THIRD_TABLE(
        displayName = "Window Nook Table",
        description = "Sunlit seat overlooking the misty pine hillside",
        effectLabel = "+1 CafÃ© Seat",
        cost = 980.0,
        warmthBonus = 75
    ),
    HEARTH_FIREPLACE(
        displayName = "Crackling Brick Hearth",
        description = "Warm glowing hearth embers with soft crackling light",
        effectLabel = "+25% All Earnings",
        cost = 2_400.0,
        warmthBonus = 110
    ),
    VINYL_PLAYER(
        displayName = "Vintage Vinyl Corner",
        description = "Spinning acoustic records sending gentle notes through the room",
        effectLabel = "+35% Rush Duration & Tips",
        cost = 5_800.0,
        warmthBonus = 140
    ),
    COPPER_OVEN_HOOD(
        displayName = "Artisan Copper Hood",
        description = "Hammered copper dome that keeps pastries golden & swift",
        effectLabel = "+35% Bake & Brew Speed",
        cost = 12_500.0,
        warmthBonus = 180
    ),
    FOURTH_TABLE(
        displayName = "Fireside Plush Booth",
        description = "The coziest fourth table tucked near the warm hearth",
        effectLabel = "+1 Seat & +25% Tips",
        cost = 28_000.0,
        warmthBonus = 240
    )
}

enum class RegularId(
    val displayName: String,
    val species: String,
    val favoriteRecipe: RecipeId,
    val quote: String,
    val coatHex: Long,
    val bellyHex: Long,
    val scarfHex: Long
) {
    FERN_BUNNY(
        displayName = "Fern",
        species = "Cottontail Bunny",
        favoriteRecipe = RecipeId.HONEY_CINNAMON_ROLL,
        quote = "The cinnamon smell reaches all the way down the mossy trail!",
        coatHex = 0xFFDCC3AA,
        bellyHex = 0xFFFAF1E6,
        scarfHex = 0xFF6B8E64
    ),
    BARNABY_BEAR(
        displayName = "Barnaby",
        species = "Honey Bear",
        favoriteRecipe = RecipeId.BUTTER_CROISSANT,
        quote = "Two warm croissants and a sunny corner seat â€” pure bliss.",
        coatHex = 0xFF8B5D3E,
        bellyHex = 0xFFD9B491,
        scarfHex = 0xFFC9603F
    ),
    HAZEL_SQUIRREL(
        displayName = "Hazel",
        species = "Red Squirrel",
        favoriteRecipe = RecipeId.CHESTNUT_SCONE,
        quote = "Best toasted chestnut scones in the entire whispering woods!",
        coatHex = 0xFFC76634,
        bellyHex = 0xFFF6DFC6,
        scarfHex = 0xFFE3A638
    ),
    CLOVER_DEER(
        displayName = "Clover",
        species = "Meadow Fawn",
        favoriteRecipe = RecipeId.MAPLE_OAT_LATTE,
        quote = "Mochi always draws the sweetest little leaf in my latte foam.",
        coatHex = 0xFFC58B5B,
        bellyHex = 0xFFF7E7D2,
        scarfHex = 0xFF8B5E83
    ),
    MAPLE_RACCOON(
        displayName = "Maple",
        species = "Curious Raccoon",
        favoriteRecipe = RecipeId.WILD_BERRY_TART,
        quote = "I came for one berry tart... and left with a whole box.",
        coatHex = 0xFF86827D,
        bellyHex = 0xFFE6DFD5,
        scarfHex = 0xFFBE4F5E
    ),
    TOBY_FROG(
        displayName = "Toby",
        species = "Raincoat Frog",
        favoriteRecipe = RecipeId.MATCHA_CREAM_ROLL,
        quote = "Rainy afternoons at Pawstry are my favorite days.",
        coatHex = 0xFF6D9B5E,
        bellyHex = 0xFFDCE7B8,
        scarfHex = 0xFFE2B03E
    ),
    LUNA_OWL(
        displayName = "Luna",
        species = "Twilight Owl",
        favoriteRecipe = RecipeId.SPICED_CHAI_STEAM,
        quote = "The fairy lights at dusk make my spiced chai taste magical.",
        coatHex = 0xFF8E7E94,
        bellyHex = 0xFFF1E6DD,
        scarfHex = 0xFFD98B43
    ),
    BISCUIT_SHIBA(
        displayName = "Biscuit",
        species = "Village Pup",
        favoriteRecipe = RecipeId.GOLDEN_BRIOCHE,
        quote = "Warm brioche crumbs and cozy music â€” 10 out of 10 tail wags!",
        coatHex = 0xFFDE9446,
        bellyHex = 0xFFFFF4E3,
        scarfHex = 0xFF4F7B8A
    )
}

enum class WeatherMode(val label: String) {
    AUTO("Dynamic Day"),
    SUNNY("Golden Morning"),
    RAINY("Cozy Rain"),
    TWILIGHT("Starlit Dusk")
}

enum class GuestStage {
    ENTERING,
    WAITING,
    EATING,
    LEAVING
}

data class CafeGuest(
    val id: Long,
    val regularId: RegularId,
    val seatIndex: Int,
    val stage: GuestStage,
    val x: Float,
    val y: Float,
    val stageProgress: Float,
    val wantedRecipe: RecipeId,
    val isFavoriteOrder: Boolean,
    val patienceRemaining: Float,
    val maxPatience: Float,
    val autoServeDelay: Float = 0f,
    val servedHandmade: Boolean = false
)

data class StationRuntime(
    val station: StationType,
    val activeRecipe: RecipeId,
    val progress: Float = 0f,
    val readyStock: Int = 1,
    val tapBounce: Float = 0f
)

data class DroppedTip(
    val id: Long,
    val x: Float,
    val y: Float,
    val amount: Double,
    val age: Float = 0f
)

data class FloatingFeedback(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val colorHex: Long,
    val age: Float = 0f,
    val isHeart: Boolean = false
)

data class SpecialVisitorState(
    val visitorWaiting: Boolean = false,
    val visitorName: String = "Bramble Bard",
    val activeRemainingSec: Float = 0f,
    val activeTotalSec: Float = 45f,
    val cooldownSec: Float = 55f
) {
    val isBoostActive: Boolean get() = activeRemainingSec > 0f
}

data class OfflineEarningsReport(
    val awaySeconds: Long,
    val acornsEarned: Double,
    val ordersEstimated: Int
)

enum class MilestoneId(
    val title: String,
    val description: String,
    val target: Long,
    val rewardAcorns: Double,
    val rewardWarmth: Int
) {
    FIRST_SERVE("First Warm Smile", "Serve your first woodland regular", 1, 35.0, 10),
    BAKE_10("Flour-Dusted Paws", "Bake or brew 10 cozy treats", 10, 80.0, 15),
    HIRE_FIRST("A Helping Paw", "Hire your first woodland staff member", 1, 120.0, 20),
    SERVE_25("Village Favorite", "Serve 25 happy regulars", 25, 280.0, 30),
    UNLOCK_4_RECIPES("Expanding the Menu", "Unlock 4 bakery & cafÃ© recipes", 4, 520.0, 40),
    BUY_3_DECOR("Cozy Interior", "Place 3 dÃ©cor upgrades in your cafÃ©", 3, 950.0, 55),
    SERVE_100("Beloved Gathering Spot", "Serve 100 happy regulars", 100, 2_400.0, 80),
    HIRE_ALL_STAFF("Full Woodland Crew", "Hire all 5 woodland helpers", 5, 6_500.0, 120),
    UNLOCK_8_RECIPES("Artisan Patisserie", "Unlock 8 bakery & cafÃ© recipes", 8, 12_000.0, 140),
    BUY_ALL_DECOR("Storybook Sanctuary", "Collect all 8 cafÃ© dÃ©cor upgrades", 8, 30_000.0, 200),
    EARN_50K("Golden Harvest", "Earn 50,000 lifetime acorns", 50_000, 15_000.0, 180),
    SERVE_300("Hearth Legend", "Serve 300 woodland guests", 300, 45_000.0, 250)
}

data class GameState(
    val acorns: Double = 25.0,
    val lifetimeAcorns: Double = 25.0,
    val runAcorns: Double = 25.0,
    val starFlour: Int = 0,
    val festivalsHosted: Int = 0,
    val bonusWarmth: Int = 0,
    val recipeLevels: Map<RecipeId, Int> = mapOf(
        RecipeId.BUTTER_CROISSANT to 1,
        RecipeId.WOODLAND_DRIP to 1
    ),
    val helperLevels: Map<HelperId, Int> = emptyMap(),
    val ownedDecor: Set<DecorId> = emptySet(),
    val claimedMilestones: Set<MilestoneId> = emptySet(),
    val regularVisits: Map<RegularId, Int> = emptyMap(),
    val totalServed: Long = 0L,
    val totalCrafted: Long = 0L,
    val totalHandmadeServes: Long = 0L,
    val streakCount: Int = 0,
    val ovenRushRemainingSec: Float = 0f,
    val dayTime: Float = 0.22f, // 0..1 continuous day-night cycle
    val weatherMode: WeatherMode = WeatherMode.AUTO,
    val isRainingAuto: Boolean = false,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val ovenStation: StationRuntime = StationRuntime(
        station = StationType.OVEN,
        activeRecipe = RecipeId.BUTTER_CROISSANT,
        progress = 0.35f,
        readyStock = 2
    ),
    val espressoStation: StationRuntime = StationRuntime(
        station = StationType.ESPRESSO_BAR,
        activeRecipe = RecipeId.WOODLAND_DRIP,
        progress = 0.2f,
        readyStock = 2
    ),
    val guests: List<CafeGuest> = emptyList(),
    val droppedTips: List<DroppedTip> = emptyList(),
    val floatingFeedbacks: List<FloatingFeedback> = emptyList(),
    val specialVisitor: SpecialVisitorState = SpecialVisitorState(),
    val nextEntityId: Long = 1L,
    val guestSpawnCooldown: Float = 1.4f,
    val lastSavedEpochMs: Long = System.currentTimeMillis(),
    val offlineReport: OfflineEarningsReport? = null
)
