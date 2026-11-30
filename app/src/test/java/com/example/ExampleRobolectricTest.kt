package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.data.CollectibleType
import com.example.game.data.LevelRepository
import com.example.game.data.SaveManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun appName_isMathraAdventure() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Mathra Adventure", appName)
    }

    @Test
    fun allTenLevels_haveStarsCheckpointsAndExit() {
        assertEquals(10, LevelRepository.allLevels.size)
        for (level in LevelRepository.allLevels) {
            val stars = level.collectibles.count { it.type == CollectibleType.STAR }
            assertEquals("Level ${level.number} should have 3 stars", 3, stars)
            assertTrue("Level ${level.number} should have checkpoints", level.checkpoints.isNotEmpty())
            assertTrue("Level ${level.number} exit must be inside world", level.exitX < level.width)
        }
    }

    @Test
    fun saveManager_persistsProgressAndAudioSettings() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = SaveManager(context)
        manager.resetProgress()
        manager.recordLevelWin(levelNumber = 1, starsEarned = 3, score = 450, coinsCollected = 12)
        manager.setMusicVolume(0.4f)

        val reloaded = SaveManager(context)
        assertEquals(2, reloaded.progress.value.unlockedLevel)
        assertEquals(3, reloaded.progress.value.starsByLevel[1])
        assertEquals(450, reloaded.progress.value.bestScoresByLevel[1])
        assertEquals(12, reloaded.progress.value.totalCoins)
        assertEquals(0.4f, reloaded.progress.value.musicVolume, 0.01f)
    }
}
