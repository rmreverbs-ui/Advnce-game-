package com.example

import com.example.game.data.CollectibleType
import com.example.game.data.DailyRewardCatalog
import com.example.game.data.LevelRepository
import com.example.game.data.SaveManager
import com.example.game.data.SaveProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allTenLevels_haveStarsCheckpointsAndValidExit() {
        assertEquals(10, LevelRepository.allLevels.size)
        for (level in LevelRepository.allLevels) {
            val stars = level.collectibles.count { it.type == CollectibleType.STAR }
            assertEquals("Level ${level.number} should have 3 stars", 3, stars)
            assertTrue("Level ${level.number} should have checkpoints", level.checkpoints.isNotEmpty())
            assertTrue("Level ${level.number} exit must be inside world", level.exitX < level.width)
            assertTrue("Level ${level.number} should have platforms", level.platforms.isNotEmpty())
        }
    }

    @Test
    fun saveProgress_computesTotalStarsCorrectly() {
        val progress = SaveProgress(
            unlockedLevel = 4,
            starsByLevel = mapOf(1 to 3, 2 to 2, 3 to 3),
            totalCoins = 42
        )
        assertEquals(8, progress.totalStars)
    }

    @Test
    fun dailyReward_enforces24HourCooldownAndStreakLifecycle() {
        val baseTime = 1_700_000_000_000L
        val firstLaunch = SaveManager.computeDailyStatus(SaveProgress(), baseTime)
        assertTrue(firstLaunch.isClaimable)
        assertEquals(1, firstLaunch.nextDay)

        // Claimed at baseTime -> 12h later is still locked with 12h remaining
        val afterClaim = SaveProgress(lastDailyClaimMs = baseTime, dailyStreakDay = 1)
        val twelveHoursLater = SaveManager.computeDailyStatus(afterClaim, baseTime + 12L * 3600L * 1000L)
        assertFalse(twelveHoursLater.isClaimable)
        assertEquals(2, twelveHoursLater.nextDay)
        assertEquals(12L * 3600L * 1000L, twelveHoursLater.remainingMs)

        // Exactly 24h later -> Day 2 is claimable
        val twentyFourHoursLater = SaveManager.computeDailyStatus(afterClaim, baseTime + DailyRewardCatalog.COOLDOWN_MS)
        assertTrue(twentyFourHoursLater.isClaimable)
        assertEquals(2, twentyFourHoursLater.nextDay)

        // Day 7 wraps back to Day 1 after 24h
        val day7Claimed = SaveProgress(lastDailyClaimMs = baseTime, dailyStreakDay = 7)
        val day8 = SaveManager.computeDailyStatus(day7Claimed, baseTime + DailyRewardCatalog.COOLDOWN_MS)
        assertTrue(day8.isClaimable)
        assertEquals(1, day8.nextDay)

        // Missing 48h+ resets streak to Day 1
        val streakBroken = SaveProgress(lastDailyClaimMs = baseTime, dailyStreakDay = 4)
        val missed = SaveManager.computeDailyStatus(streakBroken, baseTime + DailyRewardCatalog.STREAK_RESET_MS + 1000L)
        assertTrue(missed.isClaimable)
        assertEquals(1, missed.nextDay)
    }
}
