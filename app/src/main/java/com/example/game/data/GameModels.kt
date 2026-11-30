package com.example.game.data

import androidx.compose.ui.graphics.Color

enum class ScreenRoute {
    MAIN_MENU,
    LEVEL_SELECT,
    PLAYING,
    SETTINGS
}

enum class GameStatus {
    PLAYING,
    PAUSED,
    LEVEL_COMPLETE,
    GAME_OVER
}

enum class PlayerAnimState {
    IDLE,
    RUN,
    JUMP,
    FALL,
    LAND,
    HURT
}

enum class PlatformType {
    GRASS_GROUND,
    WOOD_BRIDGE,
    MOVING_H,
    MOVING_V,
    BOUNCE_MUSHROOM
}

enum class ObstacleType {
    THORN_BUSH,
    WATER_STREAM
}

enum class CollectibleType {
    COIN,
    STAR
}

enum class SlimeVariant {
    EMERALD,
    BERRY,
    AQUA
}

enum class PowerUpType {
    SHIELD,
    WIND_BOOTS,
    COIN_MAGNET
}

data class DailyRewardTier(
    val day: Int,
    val coins: Int,
    val powerUp: PowerUpType?,
    val powerUpCount: Int,
    val allPowerUpsBonus: Boolean = false
) {
    val summaryLabel: String
        get() = when {
            allPowerUpsBonus -> "+$coins Coins & All 3 Power-Ups!"
            powerUp == PowerUpType.SHIELD -> "+$coins Coins & ${powerUpCount}x Leaf Shield"
            powerUp == PowerUpType.WIND_BOOTS -> "+$coins Coins & ${powerUpCount}x Wind Boots"
            powerUp == PowerUpType.COIN_MAGNET -> "+$coins Coins & ${powerUpCount}x Coin Magnet"
            else -> "+$coins Coins"
        }
}

object DailyRewardCatalog {
    const val COOLDOWN_MS: Long = 24L * 60L * 60L * 1000L
    const val STREAK_RESET_MS: Long = 48L * 60L * 60L * 1000L

    val tiers: List<DailyRewardTier> = listOf(
        DailyRewardTier(day = 1, coins = 25, powerUp = PowerUpType.SHIELD, powerUpCount = 1),
        DailyRewardTier(day = 2, coins = 40, powerUp = PowerUpType.WIND_BOOTS, powerUpCount = 1),
        DailyRewardTier(day = 3, coins = 60, powerUp = PowerUpType.COIN_MAGNET, powerUpCount = 1),
        DailyRewardTier(day = 4, coins = 75, powerUp = PowerUpType.SHIELD, powerUpCount = 2),
        DailyRewardTier(day = 5, coins = 100, powerUp = PowerUpType.WIND_BOOTS, powerUpCount = 2),
        DailyRewardTier(day = 6, coins = 125, powerUp = PowerUpType.COIN_MAGNET, powerUpCount = 2),
        DailyRewardTier(day = 7, coins = 200, powerUp = null, powerUpCount = 1, allPowerUpsBonus = true)
    )

    fun tierForDay(day: Int): DailyRewardTier =
        tiers[(day - 1).coerceIn(0, tiers.lastIndex)]
}

data class DailyRewardStatus(
    val isClaimable: Boolean,
    val nextDay: Int,
    val nextTier: DailyRewardTier,
    val remainingMs: Long
)

data class BiomePalette(
    val skyTop: Color,
    val skyBottom: Color,
    val farMountain: Color,
    val midTrees: Color,
    val nearFoliage: Color,
    val grassTop: Color,
    val earthBody: Color,
    val fireflyTint: Color
)

data class PlatformDef(
    val id: Int,
    val baseX: Float,
    val baseY: Float,
    val width: Float,
    val height: Float,
    val type: PlatformType,
    val moveRange: Float = 0f,
    val moveSpeed: Float = 0f
)

data class PlatformState(
    val def: PlatformDef,
    val x: Float,
    val y: Float,
    val prevX: Float,
    val prevY: Float,
    val phase: Float = 0f,
    val bounceSquish: Float = 0f
)

data class ObstacleDef(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: ObstacleType
)

data class CollectibleDef(
    val id: Int,
    val x: Float,
    val y: Float,
    val type: CollectibleType
)

data class CollectibleState(
    val def: CollectibleDef,
    val x: Float = def.x,
    val y: Float = def.y,
    val collected: Boolean = false,
    val phase: Float = 0f
)

data class CheckpointDef(
    val id: Int,
    val x: Float,
    val y: Float
)

data class CheckpointState(
    val def: CheckpointDef,
    val activated: Boolean = false,
    val animProgress: Float = 0f
)

data class SlimeDef(
    val id: Int,
    val startX: Float,
    val y: Float,
    val minX: Float,
    val maxX: Float,
    val speed: Float,
    val variant: SlimeVariant
)

data class SlimeState(
    val def: SlimeDef,
    val x: Float,
    val y: Float,
    val dir: Float = 1f,
    val alive: Boolean = true,
    val squishTimer: Float = 0f,
    val phase: Float = 0f
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class LevelDefinition(
    val number: Int,
    val name: String,
    val subtitle: String,
    val biome: BiomePalette,
    val width: Float,
    val height: Float,
    val spawnX: Float,
    val spawnY: Float,
    val exitX: Float,
    val exitY: Float,
    val platforms: List<PlatformDef>,
    val obstacles: List<ObstacleDef>,
    val collectibles: List<CollectibleDef>,
    val checkpoints: List<CheckpointDef>,
    val slimes: List<SlimeDef>
)

data class PlayerState(
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val width: Float = 42f,
    val height: Float = 62f,
    val facingRight: Boolean = true,
    val onGround: Boolean = false,
    val coyoteTimer: Float = 0f,
    val jumpBufferTimer: Float = 0f,
    val animState: PlayerAnimState = PlayerAnimState.IDLE,
    val animTime: Float = 0f,
    val landTimer: Float = 0f,
    val invulnTimer: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val hearts: Int = 3,
    val maxHearts: Int = 3,
    val respawnX: Float,
    val respawnY: Float,
    val shieldActive: Boolean = false,
    val bootsTimer: Float = 0f,
    val magnetTimer: Float = 0f
)

data class GameWorldState(
    val level: LevelDefinition,
    val status: GameStatus = GameStatus.PLAYING,
    val player: PlayerState,
    val platforms: List<PlatformState>,
    val collectibles: List<CollectibleState>,
    val checkpoints: List<CheckpointState>,
    val slimes: List<SlimeState>,
    val particles: List<Particle> = emptyList(),
    val cameraX: Float = 0f,
    val cameraY: Float = 0f,
    val coinsCollected: Int = 0,
    val starsCollected: Int = 0,
    val score: Int = 0,
    val elapsedTime: Float = 0f,
    val earnedRatingStars: Int = 0,
    val bannerMessage: String? = null,
    val bannerTimer: Float = 0f
)

data class SaveProgress(
    val unlockedLevel: Int = 1,
    val starsByLevel: Map<Int, Int> = emptyMap(),
    val bestScoresByLevel: Map<Int, Int> = emptyMap(),
    val totalCoins: Int = 0,
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.85f,
    val lastDailyClaimMs: Long = 0L,
    val dailyStreakDay: Int = 0,
    val shieldCount: Int = 0,
    val bootsCount: Int = 0,
    val magnetCount: Int = 0
) {
    val totalStars: Int
        get() = starsByLevel.values.sum()

    fun powerUpCount(type: PowerUpType): Int = when (type) {
        PowerUpType.SHIELD -> shieldCount
        PowerUpType.WIND_BOOTS -> bootsCount
        PowerUpType.COIN_MAGNET -> magnetCount
    }
}
