package com.jeysi.pawstry.model

enum class StationType(val displayName: String) {
    OVEN("Oven"),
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
        subtitle = "Flaky butter pastry",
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
        displayName = "Drip Coffee",
        subtitle = "Fresh house roast",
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
        displayName = "Cinnamon Roll",
        subtitle = "Sweet roll with honey glaze",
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
        displayName = "Oat Latte",
        subtitle = "Espresso with steamed oat milk",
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
        displayName = "Berry Tart",
        subtitle = "Crisp crust topped with berries",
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
        displayName = "Matcha Roll",
        subtitle = "Green tea sponge with cream",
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
        subtitle = "Butter scone with roasted chestnuts",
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
        displayName = "Spiced Chai",
        subtitle = "Hot black tea with warm spices",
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
        displayName = "Honey Brioche",
        subtitle = "Soft braided honey bread",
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
        displayName = "Cream Mille-Feuille",
        subtitle = "Layered puff pastry and custard",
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
        species = "Fox",
        roleTitle = "Baker",
        effectSummary = "Auto-bakes \u00B7 +22% Oven speed / lv",
        baseHireCost = 45.0,
        warmthBonus = 18,
        primaryColorHex = 0xFFD96932,
        accentColorHex = 0xFFFFF5E8
    ),
    MOCHI_CAT(
        displayName = "Mochi",
        species = "Cat",
        roleTitle = "Barista",
        effectSummary = "Auto-brews \u00B7 +22% Coffee Bar speed / lv",
        baseHireCost = 110.0,
        warmthBonus = 24,
        primaryColorHex = 0xFFF0D5B2,
        accentColorHex = 0xFF5D7F5B
    ),
    BRAMBLE_HEDGEHOG(
        displayName = "Bramble",
        species = "Hedgehog",
        roleTitle = "Greeter",
        effectSummary = "Auto-collects tips \u00B7 +16% tips / lv",
        baseHireCost = 320.0,
        warmthBonus = 34,
        primaryColorHex = 0xFF8C6447,
        accentColorHex = 0xFFE6C8A5
    ),
    WILLOW_OWL(
        displayName = "Willow",
        species = "Owl",
        roleTitle = "Pastry Chef",
        effectSummary = "+20% all menu prices / lv",
        baseHireCost = 1_150.0,
        warmthBonus = 52,
        primaryColorHex = 0xFFDFCBB5,
        accentColorHex = 0xFF8D6748
    ),
    OTIS_BEAR(
        displayName = "Otis",
        species = "Bear",
        roleTitle = "Roaster",
        effectSummary = "+28% all shop income / lv",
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
        displayName = "Oak Table",
        description = "Adds a second table for guests",
        effectLabel = "+1 Seat",
        cost = 85.0,
        warmthBonus = 25
    ),
    FAIRY_LIGHTS(
        displayName = "String Lights",
        description = "Warm lights along the ceiling beams",
        effectLabel = "+18% Tips",
        cost = 210.0,
        warmthBonus = 40
    ),
    SUNROOM_PLANTS(
        displayName = "Window Plants",
        description = "Potted ferns and ivy by the windows",
        effectLabel = "+20% Guest Pace",
        cost = 460.0,
        warmthBonus = 55
    ),
    THIRD_TABLE(
        displayName = "Window Table",
        description = "Adds a third table near the glass",
        effectLabel = "+1 Seat",
        cost = 980.0,
        warmthBonus = 75
    ),
    HEARTH_FIREPLACE(
        displayName = "Brick Fireplace",
        description = "Keeps the whole shop warm",
        effectLabel = "+25% Income",
        cost = 2_400.0,
        warmthBonus = 110
    ),
    VINYL_PLAYER(
        displayName = "Record Player",
        description = "Plays vinyl records in the corner",
        effectLabel = "+35% Rush & Tips",
        cost = 5_800.0,
        warmthBonus = 140
    ),
    COPPER_OVEN_HOOD(
        displayName = "Copper Oven Hood",
        description = "Upgrades oven heat and station speed",
        effectLabel = "+35% Speed",
        cost = 12_500.0,
        warmthBonus = 180
    ),
    FOURTH_TABLE(
        displayName = "Corner Booth",
        description = "Adds a fourth table for busy hours",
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
        species = "Bunny",
        favoriteRecipe = RecipeId.HONEY_CINNAMON_ROLL,
        quote = "I can smell the cinnamon from down the road.",
        coatHex = 0xFFDCC3AA,
        bellyHex = 0xFFFAF1E6,
        scarfHex = 0xFF6B8E64
    ),
    BARNABY_BEAR(
        displayName = "Barnaby",
        species = "Bear",
        favoriteRecipe = RecipeId.BUTTER_CROISSANT,
        quote = "Two croissants and a quiet corner seat.",
        coatHex = 0xFF8B5D3E,
        bellyHex = 0xFFD9B491,
        scarfHex = 0xFFC9603F
    ),
    HAZEL_SQUIRREL(
        displayName = "Hazel",
        species = "Squirrel",
        favoriteRecipe = RecipeId.CHESTNUT_SCONE,
        quote = "Best chestnut scones in town.",
        coatHex = 0xFFC76634,
        bellyHex = 0xFFF6DFC6,
        scarfHex = 0xFFE3A638
    ),
    CLOVER_DEER(
        displayName = "Clover",
        species = "Deer",
        favoriteRecipe = RecipeId.MAPLE_OAT_LATTE,
        quote = "Mochi always nails the foam on my latte.",
        coatHex = 0xFFC58B5B,
        bellyHex = 0xFFF7E7D2,
        scarfHex = 0xFF8B5E83
    ),
    MAPLE_RACCOON(
        displayName = "Maple",
        species = "Raccoon",
        favoriteRecipe = RecipeId.WILD_BERRY_TART,
        quote = "Came for one tart, left with a whole box.",
        coatHex = 0xFF86827D,
        bellyHex = 0xFFE6DFD5,
        scarfHex = 0xFFBE4F5E
    ),
    TOBY_FROG(
        displayName = "Toby",
        species = "Frog",
        favoriteRecipe = RecipeId.MATCHA_CREAM_ROLL,
        quote = "Rainy days at Pawstry are the best.",
        coatHex = 0xFF6D9B5E,
        bellyHex = 0xFFDCE7B8,
        scarfHex = 0xFFE2B03E
    ),
    LUNA_OWL(
        displayName = "Luna",
        species = "Owl",
        favoriteRecipe = RecipeId.SPICED_CHAI_STEAM,
        quote = "Late evenings and hot chai never miss.",
        coatHex = 0xFF8E7E94,
        bellyHex = 0xFFF1E6DD,
        scarfHex = 0xFFD98B43
    ),
    BISCUIT_SHIBA(
        displayName = "Biscuit",
        species = "Shiba",
        favoriteRecipe = RecipeId.GOLDEN_BRIOCHE,
        quote = "Soft bread and good music. Easy 10/10.",
        coatHex = 0xFFDE9446,
        bellyHex = 0xFFFFF4E3,
        scarfHex = 0xFF4F7B8A
    )
}

enum class WeatherMode(val label: String) {
    AUTO("Auto"),
    SUNNY("Morning"),
    RAINY("Rain"),
    TWILIGHT("Evening")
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
    val visitorName: String = "Street Musician",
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
    FIRST_SERVE("First Guest", "Serve 1 guest", 1, 35.0, 10),
    BAKE_10("Fresh Batch", "Bake or brew 10 items", 10, 80.0, 15),
    HIRE_FIRST("First Hire", "Hire 1 staff member", 1, 120.0, 20),
    SERVE_25("Regular Crowd", "Serve 25 guests", 25, 280.0, 30),
    UNLOCK_4_RECIPES("Growing Menu", "Unlock 4 menu items", 4, 520.0, 40),
    BUY_3_DECOR("Fixer Upper", "Place 3 decor items", 3, 950.0, 55),
    SERVE_100("Local Favorite", "Serve 100 guests", 100, 2_400.0, 80),
    HIRE_ALL_STAFF("Full Team", "Hire all 5 staff members", 5, 6_500.0, 120),
    UNLOCK_8_RECIPES("Full Menu", "Unlock 8 menu items", 8, 12_000.0, 140),
    BUY_ALL_DECOR("Fully Furnished", "Place all 8 decor items", 8, 30_000.0, 200),
    EARN_50K("Big Harvest", "Earn 50K total Acorns", 50_000, 15_000.0, 180),
    SERVE_300("Town Staple", "Serve 300 guests", 300, 45_000.0, 250)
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
    val dayTime: Float = 0.22f,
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
