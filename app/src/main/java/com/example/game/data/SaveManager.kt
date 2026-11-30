package com.example.game.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SaveManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _progress = MutableStateFlow(readProgress())
    val progress: StateFlow<SaveProgress> = _progress.asStateFlow()

    private fun readProgress(): SaveProgress {
        val unlocked = prefs.getInt(KEY_UNLOCKED_LEVEL, 1).coerceIn(1, TOTAL_LEVELS)
        val totalCoins = prefs.getInt(KEY_TOTAL_COINS, 0).coerceAtLeast(0)
        val musicVol = prefs.getFloat(KEY_MUSIC_VOL, 0.65f).coerceIn(0f, 1f)
        val sfxVol = prefs.getFloat(KEY_SFX_VOL, 0.85f).coerceIn(0f, 1f)
        val lastClaim = prefs.getLong(KEY_LAST_DAILY_CLAIM, 0L).coerceAtLeast(0L)
        val streakDay = prefs.getInt(KEY_DAILY_STREAK_DAY, 0).coerceIn(0, 7)
        val shields = prefs.getInt(KEY_SHIELD_COUNT, 0).coerceAtLeast(0)
        val boots = prefs.getInt(KEY_BOOTS_COUNT, 0).coerceAtLeast(0)
        val magnets = prefs.getInt(KEY_MAGNET_COUNT, 0).coerceAtLeast(0)

        val stars = mutableMapOf<Int, Int>()
        val scores = mutableMapOf<Int, Int>()
        for (lvl in 1..TOTAL_LEVELS) {
            val s = prefs.getInt("$KEY_STARS_PREFIX$lvl", 0)
            if (s > 0) stars[lvl] = s.coerceIn(0, 3)
            val sc = prefs.getInt("$KEY_SCORE_PREFIX$lvl", 0)
            if (sc > 0) scores[lvl] = sc
        }
        return SaveProgress(
            unlockedLevel = unlocked,
            starsByLevel = stars,
            bestScoresByLevel = scores,
            totalCoins = totalCoins,
            musicVolume = musicVol,
            sfxVolume = sfxVol,
            lastDailyClaimMs = lastClaim,
            dailyStreakDay = streakDay,
            shieldCount = shields,
            bootsCount = boots,
            magnetCount = magnets
        )
    }

    fun evaluateDailyReward(nowMs: Long = System.currentTimeMillis()): DailyRewardStatus {
        return computeDailyStatus(_progress.value, nowMs)
    }

    fun claimDailyReward(nowMs: Long = System.currentTimeMillis()): DailyRewardTier? {
        val current = _progress.value
        val status = computeDailyStatus(current, nowMs)
        if (!status.isClaimable) return null

        val tier = status.nextTier
        val newCoins = current.totalCoins + tier.coins
        val addShield = if (tier.allPowerUpsBonus || tier.powerUp == PowerUpType.SHIELD) tier.powerUpCount else 0
        val addBoots = if (tier.allPowerUpsBonus || tier.powerUp == PowerUpType.WIND_BOOTS) tier.powerUpCount else 0
        val addMagnet = if (tier.allPowerUpsBonus || tier.powerUp == PowerUpType.COIN_MAGNET) tier.powerUpCount else 0

        prefs.edit()
            .putLong(KEY_LAST_DAILY_CLAIM, nowMs)
            .putInt(KEY_DAILY_STREAK_DAY, tier.day)
            .putInt(KEY_TOTAL_COINS, newCoins)
            .putInt(KEY_SHIELD_COUNT, current.shieldCount + addShield)
            .putInt(KEY_BOOTS_COUNT, current.bootsCount + addBoots)
            .putInt(KEY_MAGNET_COUNT, current.magnetCount + addMagnet)
            .apply()

        _progress.value = readProgress()
        return tier
    }

    fun consumePowerUp(type: PowerUpType): Boolean {
        val current = _progress.value
        if (current.powerUpCount(type) <= 0) return false
        val editor = prefs.edit()
        when (type) {
            PowerUpType.SHIELD -> editor.putInt(KEY_SHIELD_COUNT, (current.shieldCount - 1).coerceAtLeast(0))
            PowerUpType.WIND_BOOTS -> editor.putInt(KEY_BOOTS_COUNT, (current.bootsCount - 1).coerceAtLeast(0))
            PowerUpType.COIN_MAGNET -> editor.putInt(KEY_MAGNET_COUNT, (current.magnetCount - 1).coerceAtLeast(0))
        }
        editor.apply()
        _progress.value = readProgress()
        return true
    }

    fun recordLevelWin(levelNumber: Int, starsEarned: Int, score: Int, coinsCollected: Int) {
        val current = _progress.value
        val nextUnlocked = maxOf(current.unlockedLevel, (levelNumber + 1).coerceAtMost(TOTAL_LEVELS))
        val prevStars = current.starsByLevel[levelNumber] ?: 0
        val bestStars = maxOf(prevStars, starsEarned.coerceIn(0, 3))
        val prevScore = current.bestScoresByLevel[levelNumber] ?: 0
        val bestScore = maxOf(prevScore, score)
        val newTotalCoins = current.totalCoins + coinsCollected

        prefs.edit()
            .putInt(KEY_UNLOCKED_LEVEL, nextUnlocked)
            .putInt("$KEY_STARS_PREFIX$levelNumber", bestStars)
            .putInt("$KEY_SCORE_PREFIX$levelNumber", bestScore)
            .putInt(KEY_TOTAL_COINS, newTotalCoins)
            .apply()

        _progress.value = readProgress()
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_MUSIC_VOL, clamped).apply()
        _progress.value = _progress.value.copy(musicVolume = clamped)
    }

    fun setSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_SFX_VOL, clamped).apply()
        _progress.value = _progress.value.copy(sfxVolume = clamped)
    }

    fun resetProgress() {
        val music = _progress.value.musicVolume
        val sfx = _progress.value.sfxVolume
        prefs.edit()
            .clear()
            .putFloat(KEY_MUSIC_VOL, music)
            .putFloat(KEY_SFX_VOL, sfx)
            .apply()
        _progress.value = readProgress()
    }

    companion object {
        const val TOTAL_LEVELS = 10
        private const val PREFS_NAME = "mathra_adventure_save"
        private const val KEY_UNLOCKED_LEVEL = "unlocked_level"
        private const val KEY_TOTAL_COINS = "total_coins"
        private const val KEY_MUSIC_VOL = "music_volume"
        private const val KEY_SFX_VOL = "sfx_volume"
        private const val KEY_STARS_PREFIX = "level_stars_"
        private const val KEY_SCORE_PREFIX = "level_score_"
        private const val KEY_LAST_DAILY_CLAIM = "last_daily_claim_ms"
        private const val KEY_DAILY_STREAK_DAY = "daily_streak_day"
        private const val KEY_SHIELD_COUNT = "powerup_shield_count"
        private const val KEY_BOOTS_COUNT = "powerup_boots_count"
        private const val KEY_MAGNET_COUNT = "powerup_magnet_count"

        fun computeDailyStatus(progress: SaveProgress, nowMs: Long): DailyRewardStatus {
            val last = progress.lastDailyClaimMs
            if (last <= 0L) {
                val tier = DailyRewardCatalog.tierForDay(1)
                return DailyRewardStatus(
                    isClaimable = true,
                    nextDay = 1,
                    nextTier = tier,
                    remainingMs = 0L
                )
            }
            val elapsed = (nowMs - last).coerceAtLeast(0L)
            if (elapsed >= DailyRewardCatalog.COOLDOWN_MS) {
                val nextDay = if (elapsed >= DailyRewardCatalog.STREAK_RESET_MS || progress.dailyStreakDay <= 0) {
                    1
                } else {
                    (progress.dailyStreakDay % 7) + 1
                }
                return DailyRewardStatus(
                    isClaimable = true,
                    nextDay = nextDay,
                    nextTier = DailyRewardCatalog.tierForDay(nextDay),
                    remainingMs = 0L
                )
            }
            val remaining = (DailyRewardCatalog.COOLDOWN_MS - elapsed).coerceAtLeast(0L)
            val upcomingDay = if (progress.dailyStreakDay <= 0) 1 else (progress.dailyStreakDay % 7) + 1
            return DailyRewardStatus(
                isClaimable = false,
                nextDay = upcomingDay,
                nextTier = DailyRewardCatalog.tierForDay(upcomingDay),
                remainingMs = remaining
            )
        }
    }
}
