package com.example.game.engine

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import com.example.game.audio.SoundEngine
import com.example.game.data.CheckpointState
import com.example.game.data.CollectibleState
import com.example.game.data.CollectibleType
import com.example.game.data.DailyRewardStatus
import com.example.game.data.DailyRewardTier
import com.example.game.data.GameStatus
import com.example.game.data.GameWorldState
import com.example.game.data.LevelDefinition
import com.example.game.data.LevelRepository
import com.example.game.data.ObstacleType
import com.example.game.data.Particle
import com.example.game.data.PlatformState
import com.example.game.data.PlatformType
import com.example.game.data.PlayerAnimState
import com.example.game.data.PlayerState
import com.example.game.data.PowerUpType
import com.example.game.data.SaveManager
import com.example.game.data.SaveProgress
import com.example.game.data.ScreenRoute
import com.example.game.data.SlimeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val saveManager = SaveManager(application)
    val soundEngine = SoundEngine()

    val saveProgress: StateFlow<SaveProgress> = saveManager.progress

    private val _currentRoute = MutableStateFlow(ScreenRoute.MAIN_MENU)
    val currentRoute: StateFlow<ScreenRoute> = _currentRoute.asStateFlow()

    private val _worldState = MutableStateFlow<GameWorldState?>(null)
    val worldState: StateFlow<GameWorldState?> = _worldState.asStateFlow()

    private val _dailyRewardStatus = MutableStateFlow(saveManager.evaluateDailyReward())
    val dailyRewardStatus: StateFlow<DailyRewardStatus> = _dailyRewardStatus.asStateFlow()

    private val _dailyDialogVisible = MutableStateFlow(false)
    val dailyDialogVisible: StateFlow<Boolean> = _dailyDialogVisible.asStateFlow()

    private val _lastClaimedTier = MutableStateFlow<DailyRewardTier?>(null)
    val lastClaimedTier: StateFlow<DailyRewardTier?> = _lastClaimedTier.asStateFlow()

    // Multi-touch / keyboard input state
    @Volatile var inputLeft: Boolean = false
    @Volatile var inputRight: Boolean = false
    @Volatile var inputJumpHeld: Boolean = false
    @Volatile private var jumpJustPressed: Boolean = false

    private var viewportWorldWidth: Float = 1280f
    private var viewportWorldHeight: Float = 720f

    init {
        val initialSave = saveManager.progress.value
        soundEngine.setVolumes(initialSave.musicVolume, initialSave.sfxVolume)
        soundEngine.startMusic()
        refreshDailyReward(autoOpenIfClaimable = true)
    }

    fun refreshDailyReward(autoOpenIfClaimable: Boolean = false) {
        val status = saveManager.evaluateDailyReward()
        _dailyRewardStatus.value = status
        if (autoOpenIfClaimable && status.isClaimable && _currentRoute.value == ScreenRoute.MAIN_MENU) {
            _lastClaimedTier.value = null
            _dailyDialogVisible.value = true
        }
    }

    fun openDailyRewardDialog() {
        soundEngine.playSfx(SoundEngine.SfxType.CLICK)
        _lastClaimedTier.value = null
        refreshDailyReward(autoOpenIfClaimable = false)
        _dailyDialogVisible.value = true
    }

    fun closeDailyRewardDialog() {
        soundEngine.playSfx(SoundEngine.SfxType.CLICK)
        _dailyDialogVisible.value = false
        _lastClaimedTier.value = null
    }

    fun claimDailyReward() {
        val claimed = saveManager.claimDailyReward()
        if (claimed != null) {
            _lastClaimedTier.value = claimed
            _dailyRewardStatus.value = saveManager.evaluateDailyReward()
            soundEngine.playSfx(SoundEngine.SfxType.VICTORY)
        }
    }

    fun activatePowerUp(type: PowerUpType) {
        val state = _worldState.value ?: return
        if (state.status != GameStatus.PLAYING) return
        val player = state.player

        // Avoid wasting an already active power-up
        when (type) {
            PowerUpType.SHIELD -> if (player.shieldActive) return
            PowerUpType.WIND_BOOTS -> if (player.bootsTimer > 0.5f) return
            PowerUpType.COIN_MAGNET -> if (player.magnetTimer > 0.5f) return
        }

        if (!saveManager.consumePowerUp(type)) return

        soundEngine.playSfx(SoundEngine.SfxType.STAR)
        val particles = state.particles.toMutableList()
        val auraColor = when (type) {
            PowerUpType.SHIELD -> Color(0xFF69F0AE)
            PowerUpType.WIND_BOOTS -> Color(0xFFFFD54F)
            PowerUpType.COIN_MAGNET -> Color(0xFF40C4FF)
        }
        spawnBurst(particles, player.x + player.width * 0.5f, player.y + player.height * 0.5f, auraColor, 14)

        val (updatedPlayer, msg) = when (type) {
            PowerUpType.SHIELD -> player.copy(shieldActive = true) to "Leaf Shield Active!"
            PowerUpType.WIND_BOOTS -> player.copy(bootsTimer = 15f) to "Wind Boots Active! (15s)"
            PowerUpType.COIN_MAGNET -> player.copy(magnetTimer = 20f) to "Coin Magnet Active! (20s)"
        }

        _worldState.value = state.copy(
            player = updatedPlayer,
            particles = particles,
            bannerMessage = msg,
            bannerTimer = 1.6f
        )
    }

    fun updateViewportAspect(widthPx: Float, heightPx: Float) {
        if (heightPx > 10f && widthPx > 10f) {
            viewportWorldHeight = 720f
            viewportWorldWidth = (720f * (widthPx / heightPx)).coerceIn(960f, 1750f)
        }
    }

    fun onJumpPressed() {
        inputJumpHeld = true
        jumpJustPressed = true
    }

    fun onJumpReleased() {
        inputJumpHeld = false
    }

    fun clearInputs() {
        inputLeft = false
        inputRight = false
        inputJumpHeld = false
        jumpJustPressed = false
    }

    fun navigateTo(route: ScreenRoute) {
        soundEngine.playSfx(SoundEngine.SfxType.CLICK)
        clearInputs()
        _currentRoute.value = route
        if (route == ScreenRoute.MAIN_MENU) {
            refreshDailyReward(autoOpenIfClaimable = false)
        }
    }

    fun startLevel(levelNumber: Int) {
        soundEngine.playSfx(SoundEngine.SfxType.CLICK)
        clearInputs()
        _dailyDialogVisible.value = false
        val level = LevelRepository.getLevel(levelNumber)
        _worldState.value = createInitialWorld(level)
        _currentRoute.value = ScreenRoute.PLAYING
    }

    fun restartCurrentLevel() {
        val levelNum = _worldState.value?.level?.number ?: 1
        startLevel(levelNum)
    }

    fun pauseGame() {
        val current = _worldState.value ?: return
        if (current.status == GameStatus.PLAYING) {
            clearInputs()
            soundEngine.playSfx(SoundEngine.SfxType.CLICK)
            _worldState.value = current.copy(status = GameStatus.PAUSED)
        }
    }

    fun resumeGame() {
        val current = _worldState.value ?: return
        if (current.status == GameStatus.PAUSED) {
            soundEngine.playSfx(SoundEngine.SfxType.CLICK)
            _worldState.value = current.copy(status = GameStatus.PLAYING)
        }
    }

    fun setMusicVolume(volume: Float) {
        saveManager.setMusicVolume(volume)
        soundEngine.setVolumes(volume, saveManager.progress.value.sfxVolume)
    }

    fun setSfxVolume(volume: Float) {
        saveManager.setSfxVolume(volume)
        soundEngine.setVolumes(saveManager.progress.value.musicVolume, volume)
    }

    fun playTestSfx() {
        soundEngine.playSfx(SoundEngine.SfxType.STAR)
    }

    fun resetProgress() {
        soundEngine.playSfx(SoundEngine.SfxType.CLICK)
        saveManager.resetProgress()
        refreshDailyReward(autoOpenIfClaimable = false)
    }

    fun onAppPause() {
        soundEngine.pauseMusic()
        if (_currentRoute.value == ScreenRoute.PLAYING && _worldState.value?.status == GameStatus.PLAYING) {
            _worldState.value = _worldState.value?.copy(status = GameStatus.PAUSED)
        }
        clearInputs()
    }

    fun onAppResume() {
        soundEngine.resumeMusic()
        refreshDailyReward(autoOpenIfClaimable = _currentRoute.value == ScreenRoute.MAIN_MENU)
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }

    private fun createInitialWorld(level: LevelDefinition): GameWorldState {
        return GameWorldState(
            level = level,
            status = GameStatus.PLAYING,
            player = PlayerState(
                x = level.spawnX,
                y = level.spawnY,
                respawnX = level.spawnX,
                respawnY = level.spawnY
            ),
            platforms = level.platforms.mapIndexed { idx, def ->
                PlatformState(
                    def = def,
                    x = def.baseX,
                    y = def.baseY,
                    prevX = def.baseX,
                    prevY = def.baseY,
                    phase = idx * 0.7f
                )
            },
            collectibles = level.collectibles.mapIndexed { idx, def ->
                CollectibleState(def = def, x = def.x, y = def.y, collected = false, phase = idx * 0.55f)
            },
            checkpoints = level.checkpoints.map { CheckpointState(def = it) },
            slimes = level.slimes.mapIndexed { idx, def ->
                SlimeState(def = def, x = def.startX, y = def.y, phase = idx * 1.1f)
            },
            cameraX = 0f,
            cameraY = (level.spawnY - viewportWorldHeight * 0.58f).coerceIn(0f, level.height - viewportWorldHeight),
            bannerMessage = "Level ${level.number}: ${level.name}",
            bannerTimer = 2.4f
        )
    }

    fun stepSimulation(rawDt: Float) {
        val state = _worldState.value ?: return
        if (state.status != GameStatus.PLAYING) return

        val dt = rawDt.coerceIn(0.001f, 0.035f)
        val level = state.level
        val elapsed = state.elapsedTime + dt

        // 1. Update moving platforms & bounce squishes
        val updatedPlatforms = state.platforms.map { p ->
            val newPhase = p.phase + dt * p.def.moveSpeed
            val newX = if (p.def.type == PlatformType.MOVING_H) {
                p.def.baseX + ((sin(newPhase) + 1f) * 0.5f) * p.def.moveRange
            } else p.def.baseX
            val newY = if (p.def.type == PlatformType.MOVING_V) {
                p.def.baseY + sin(newPhase) * p.def.moveRange
            } else p.def.baseY
            p.copy(
                prevX = p.x,
                prevY = p.y,
                x = newX,
                y = newY,
                phase = newPhase,
                bounceSquish = (p.bounceSquish - dt * 4f).coerceAtLeast(0f)
            )
        }.toMutableList()

        // 2. Player physics & active power-ups
        val player = state.player
        val particles = state.particles.toMutableList()
        var coins = state.coinsCollected
        var stars = state.starsCollected
        var score = state.score
        var bannerMsg = state.bannerMessage
        var bannerTimer = (state.bannerTimer - dt).coerceAtLeast(0f)
        if (bannerTimer <= 0f) bannerMsg = null

        val bootsTimer = (player.bootsTimer - dt).coerceAtLeast(0f)
        val magnetTimer = (player.magnetTimer - dt).coerceAtLeast(0f)
        var shieldActive = player.shieldActive

        val moveDir = (if (inputRight) 1f else 0f) - (if (inputLeft) 1f else 0f)
        val maxSpeed = if (bootsTimer > 0f) 465f else 365f
        val accel = if (player.onGround) 2400f else 1750f
        val friction = if (player.onGround) 2100f else 650f

        var vx = player.vx
        if (moveDir != 0f) {
            vx = moveToward(vx, moveDir * maxSpeed, accel * dt)
        } else {
            vx = moveToward(vx, 0f, friction * dt)
        }
        val facingRight = when {
            moveDir > 0f -> true
            moveDir < 0f -> false
            else -> player.facingRight
        }

        // Coyote time & jump buffer
        val coyote = if (player.onGround) 0.11f else (player.coyoteTimer - dt).coerceAtLeast(0f)
        var jumpBuffer = if (jumpJustPressed) {
            jumpJustPressed = false
            0.13f
        } else {
            (player.jumpBufferTimer - dt).coerceAtLeast(0f)
        }

        var vy = player.vy
        var onGround = false
        var scaleX = moveToward(player.scaleX, 1f, dt * 6f)
        var scaleY = moveToward(player.scaleY, 1f, dt * 6f)
        var landTimer = (player.landTimer - dt).coerceAtLeast(0f)
        val invuln = (player.invulnTimer - dt).coerceAtLeast(0f)

        if (jumpBuffer > 0f && coyote > 0f) {
            vy = if (bootsTimer > 0f) -895f else JUMP_VELOCITY
            jumpBuffer = 0f
            scaleX = 0.80f
            scaleY = 1.24f
            soundEngine.playSfx(SoundEngine.SfxType.JUMP)
            spawnDust(particles, player.x + player.width * 0.5f, player.y + player.height, 5)
        }

        if (!inputJumpHeld && vy < -260f) {
            vy += GRAVITY * 1.45f * dt
        } else {
            vy = (vy + GRAVITY * dt).coerceAtMost(1050f)
        }

        var nextX = (player.x + vx * dt).coerceIn(0f, level.width - player.width)
        var nextY = player.y
        val wasOnGround = player.onGround

        for (plat in updatedPlatforms) {
            if (plat.def.type == PlatformType.GRASS_GROUND) {
                if (rectOverlap(nextX, nextY + 6f, player.width, player.height - 12f, plat.x, plat.y, plat.def.width, plat.def.height)) {
                    if (vx > 0f && player.x + player.width <= plat.x + 18f) {
                        nextX = plat.x - player.width
                        vx = 0f
                    } else if (vx < 0f && player.x >= plat.x + plat.def.width - 18f) {
                        nextX = plat.x + plat.def.width
                        vx = 0f
                    }
                }
            }
        }

        val prevBottom = nextY + player.height
        nextY += vy * dt
        var ridingPlatform: PlatformState? = null

        for (i in updatedPlatforms.indices) {
            val plat = updatedPlatforms[i]
            val horizOverlap = nextX + player.width - 6f > plat.x && nextX + 6f < plat.x + plat.def.width
            if (!horizOverlap) continue

            if (plat.def.type == PlatformType.BOUNCE_MUSHROOM) {
                if (vy >= 0f && prevBottom <= plat.y + 18f && nextY + player.height >= plat.y) {
                    nextY = plat.y - player.height
                    vy = -1120f
                    onGround = false
                    scaleX = 0.74f
                    scaleY = 1.32f
                    updatedPlatforms[i] = plat.copy(bounceSquish = 1f)
                    soundEngine.playSfx(SoundEngine.SfxType.JUMP)
                    spawnBurst(particles, nextX + player.width * 0.5f, plat.y, Color(0xFFFF7043), 10)
                }
                continue
            }

            if (vy >= 0f && prevBottom <= plat.y + 18f && nextY + player.height >= plat.y) {
                nextY = plat.y - player.height
                if (!wasOnGround && vy > 260f) {
                    landTimer = 0.14f
                    scaleX = 1.24f
                    scaleY = 0.78f
                    soundEngine.playSfx(SoundEngine.SfxType.LAND)
                    spawnDust(particles, nextX + player.width * 0.5f, plat.y, 6)
                }
                vy = 0f
                onGround = true
                ridingPlatform = plat
            } else if (plat.def.type == PlatformType.GRASS_GROUND && vy < 0f) {
                if (rectOverlap(nextX + 6f, nextY, player.width - 12f, player.height, plat.x, plat.y, plat.def.width, plat.def.height)) {
                    nextY = plat.y + plat.def.height
                    vy = 0f
                }
            }
        }

        if (ridingPlatform != null) {
            val deltaPlatX = ridingPlatform.x - ridingPlatform.prevX
            nextX = (nextX + deltaPlatX).coerceIn(0f, level.width - player.width)
        }

        // 3. Collectibles (+ Coin Magnet pull when active)
        val playerCx = nextX + player.width * 0.5f
        val playerCy = nextY + player.height * 0.5f
        val updatedCollectibles = state.collectibles.map { c ->
            val newPhase = c.phase + dt * 3.5f
            if (!c.collected) {
                var cx = c.x
                var cy = c.y
                if (magnetTimer > 0f) {
                    val dist = hypot(playerCx - cx, playerCy - cy)
                    if (dist in 1f..260f) {
                        val pull = (520f * dt).coerceAtMost(dist)
                        cx += ((playerCx - cx) / dist) * pull
                        cy += ((playerCy - cy) / dist) * pull
                    }
                }
                val radius = if (c.def.type == CollectibleType.STAR) 32f else 24f
                val dx = playerCx - cx
                val dy = playerCy - cy
                if (dx * dx + dy * dy <= (radius + 20f) * (radius + 20f)) {
                    if (c.def.type == CollectibleType.COIN) {
                        coins += 1
                        score += 10
                        soundEngine.playSfx(SoundEngine.SfxType.COIN)
                        spawnBurst(particles, cx, cy, Color(0xFFFFD54F), 8)
                    } else {
                        stars += 1
                        score += 100
                        soundEngine.playSfx(SoundEngine.SfxType.STAR)
                        spawnBurst(particles, cx, cy, Color(0xFFFFF176), 14)
                        bannerMsg = "Star Found! ($stars/3)"
                        bannerTimer = 1.5f
                    }
                    c.copy(x = cx, y = cy, collected = true, phase = newPhase)
                } else {
                    c.copy(x = cx, y = cy, phase = newPhase)
                }
            } else c.copy(phase = newPhase)
        }

        // 4. Checkpoints
        var respawnX = player.respawnX
        var respawnY = player.respawnY
        val updatedCheckpoints = state.checkpoints.map { cp ->
            val anim = if (cp.activated) (cp.animProgress + dt * 3f).coerceAtMost(1f) else 0f
            if (!cp.activated &&
                abs((nextX + player.width * 0.5f) - cp.def.x) < 42f &&
                abs((nextY + player.height) - cp.def.y) < 90f
            ) {
                respawnX = (cp.def.x - player.width * 0.5f).coerceIn(0f, level.width - player.width)
                respawnY = cp.def.y - player.height - 4f
                soundEngine.playSfx(SoundEngine.SfxType.CHECKPOINT)
                spawnBurst(particles, cp.def.x, cp.def.y - 48f, Color(0xFF69F0AE), 14)
                bannerMsg = "Checkpoint Reached!"
                bannerTimer = 1.6f
                cp.copy(activated = true, animProgress = 0.1f)
            } else {
                cp.copy(animProgress = anim)
            }
        }

        // 5. Slimes patrol AI & interaction
        var hearts = player.hearts
        var newInvuln = invuln
        var hurtTriggered = false

        val updatedSlimes = state.slimes.map { slime ->
            if (!slime.alive) {
                slime.copy(squishTimer = (slime.squishTimer - dt).coerceAtLeast(0f))
            } else {
                var sx = slime.x + slime.dir * slime.def.speed * dt
                var sdir = slime.dir
                if (sx <= slime.def.minX) {
                    sx = slime.def.minX
                    sdir = 1f
                } else if (sx >= slime.def.maxX) {
                    sx = slime.def.maxX
                    sdir = -1f
                }
                val sPhase = slime.phase + dt * 5.2f

                val sw = 44f
                val sh = 32f
                val sLeft = sx - sw * 0.5f
                val sTop = slime.y - sh
                if (rectOverlap(nextX + 4f, nextY + 4f, player.width - 8f, player.height - 6f, sLeft, sTop, sw, sh)) {
                    if (vy > 40f && prevBottom <= sTop + 18f) {
                        vy = -610f
                        scaleX = 1.15f
                        scaleY = 0.85f
                        score += 50
                        soundEngine.playSfx(SoundEngine.SfxType.STOMP)
                        spawnBurst(particles, sx, sTop + 10f, Color(0xFF81C784), 10)
                        slime.copy(x = sx, dir = sdir, alive = false, squishTimer = 0.45f, phase = sPhase)
                    } else if (newInvuln <= 0f) {
                        hurtTriggered = true
                        val knockDir = if (nextX + player.width * 0.5f < sx) -1f else 1f
                        vx = knockDir * 290f
                        vy = -440f
                        slime.copy(x = sx, dir = sdir, phase = sPhase)
                    } else {
                        slime.copy(x = sx, dir = sdir, phase = sPhase)
                    }
                } else {
                    slime.copy(x = sx, dir = sdir, phase = sPhase)
                }
            }
        }

        // 6. Safe Obstacles (Thorn Bushes & Fall into Stream/Pit)
        if (!hurtTriggered && newInvuln <= 0f) {
            for (obs in level.obstacles) {
                if (obs.type == ObstacleType.THORN_BUSH) {
                    if (rectOverlap(nextX + 8f, nextY + 8f, player.width - 16f, player.height - 10f,
                            obs.x + 6f, obs.y + 6f, obs.width - 12f, obs.height - 6f)) {
                        hurtTriggered = true
                        val knockDir = if (nextX + player.width * 0.5f < obs.x + obs.width * 0.5f) -1f else 1f
                        vx = knockDir * 260f
                        vy = -460f
                        break
                    }
                }
            }
        }

        val fellInPit = nextY > level.height - 18f
        if (fellInPit || hurtTriggered) {
            if (!fellInPit && shieldActive) {
                // Leaf Shield absorbs 1 enemy/thorn hit safely!
                shieldActive = false
                newInvuln = 1.4f
                soundEngine.playSfx(SoundEngine.SfxType.CHECKPOINT)
                spawnBurst(particles, nextX + player.width * 0.5f, nextY + player.height * 0.5f, Color(0xFF69F0AE), 14)
                bannerMsg = "Leaf Shield Absorbed Hit!"
                bannerTimer = 1.4f
            } else {
                hearts -= 1
                soundEngine.playSfx(SoundEngine.SfxType.HURT)
                spawnBurst(particles, nextX + player.width * 0.5f, nextY + player.height * 0.5f, Color(0xFFFF5252), 12)
                if (hearts <= 0) {
                    clearInputs()
                    _worldState.value = state.copy(
                        status = GameStatus.GAME_OVER,
                        player = player.copy(hearts = 0, shieldActive = shieldActive, bootsTimer = bootsTimer, magnetTimer = magnetTimer),
                        particles = particles
                    )
                    return
                }
                newInvuln = 1.6f
                if (fellInPit) {
                    nextX = respawnX
                    nextY = respawnY
                    vx = 0f
                    vy = 0f
                    bannerMsg = "Respawned at Checkpoint!"
                    bannerTimer = 1.4f
                }
            }
        }

        // 7. Update Particles
        val updatedParticles = particles.mapNotNull { pt ->
            val life = pt.life - dt
            if (life <= 0f) null
            else pt.copy(
                x = pt.x + pt.vx * dt,
                y = pt.y + pt.vy * dt,
                vy = pt.vy + 420f * dt,
                life = life
            )
        }

        // 8. Determine Player Animation State
        val animState = when {
            newInvuln > 1.25f -> PlayerAnimState.HURT
            !onGround && vy < -40f -> PlayerAnimState.JUMP
            !onGround && vy >= -40f -> PlayerAnimState.FALL
            landTimer > 0f -> PlayerAnimState.LAND
            abs(vx) > 28f -> PlayerAnimState.RUN
            else -> PlayerAnimState.IDLE
        }

        // 9. Smooth Camera Follow
        val targetCamX = (nextX + player.width * 0.5f - viewportWorldWidth * 0.38f + (if (facingRight) 65f else -35f))
            .coerceIn(0f, (level.width - viewportWorldWidth).coerceAtLeast(0f))
        val targetCamY = (nextY + player.height * 0.5f - viewportWorldHeight * 0.58f)
            .coerceIn(0f, (level.height - viewportWorldHeight).coerceAtLeast(0f))
        val camLerp = 1f - kotlin.math.exp(-7.5f * dt)
        val camX = state.cameraX + (targetCamX - state.cameraX) * camLerp
        val camY = state.cameraY + (targetCamY - state.cameraY) * camLerp

        val updatedPlayer = player.copy(
            x = nextX,
            y = nextY,
            vx = vx,
            vy = vy,
            facingRight = facingRight,
            onGround = onGround,
            coyoteTimer = coyote,
            jumpBufferTimer = jumpBuffer,
            animState = animState,
            animTime = player.animTime + dt,
            landTimer = landTimer,
            invulnTimer = newInvuln,
            scaleX = scaleX,
            scaleY = scaleY,
            hearts = hearts,
            respawnX = respawnX,
            respawnY = respawnY,
            shieldActive = shieldActive,
            bootsTimer = bootsTimer,
            magnetTimer = magnetTimer
        )

        // 10. Check Level Exit Reach
        val exitDistX = abs((nextX + player.width * 0.5f) - level.exitX)
        val exitDistY = abs((nextY + player.height) - level.exitY)
        if (exitDistX < 46f && exitDistY < 86f) {
            clearInputs()
            val heartBonus = hearts * 50
            val finalScore = score + heartBonus + 200
            val ratingStars = stars.coerceIn(1, 3)
            soundEngine.playSfx(SoundEngine.SfxType.VICTORY)
            saveManager.recordLevelWin(level.number, ratingStars, finalScore, coins)
            _worldState.value = state.copy(
                status = GameStatus.LEVEL_COMPLETE,
                player = updatedPlayer,
                platforms = updatedPlatforms,
                collectibles = updatedCollectibles,
                checkpoints = updatedCheckpoints,
                slimes = updatedSlimes,
                particles = updatedParticles,
                cameraX = camX,
                cameraY = camY,
                coinsCollected = coins,
                starsCollected = stars,
                score = finalScore,
                elapsedTime = elapsed,
                earnedRatingStars = ratingStars
            )
            return
        }

        _worldState.value = state.copy(
            player = updatedPlayer,
            platforms = updatedPlatforms,
            collectibles = updatedCollectibles,
            checkpoints = updatedCheckpoints,
            slimes = updatedSlimes,
            particles = updatedParticles,
            cameraX = camX,
            cameraY = camY,
            coinsCollected = coins,
            starsCollected = stars,
            score = score,
            elapsedTime = elapsed,
            bannerMessage = bannerMsg,
            bannerTimer = bannerTimer
        )
    }

    private fun moveToward(current: Float, target: Float, maxDelta: Float): Float {
        return when {
            abs(target - current) <= maxDelta -> target
            target > current -> current + maxDelta
            else -> current - maxDelta
        }
    }

    private fun rectOverlap(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
    }

    private fun spawnDust(list: MutableList<Particle>, x: Float, y: Float, count: Int) {
        repeat(count) {
            list += Particle(
                x = x + Random.nextFloat() * 18f - 9f,
                y = y - 4f,
                vx = Random.nextFloat() * 140f - 70f,
                vy = -Random.nextFloat() * 90f - 20f,
                radius = Random.nextFloat() * 4f + 3f,
                color = Color(0xFFE8F5E9),
                life = 0.35f,
                maxLife = 0.35f
            )
        }
    }

    private fun spawnBurst(list: MutableList<Particle>, x: Float, y: Float, color: Color, count: Int) {
        repeat(count) { i ->
            val angle = (2.0 * PI * i) / count + Random.nextFloat() * 0.4
            val spd = 90f + Random.nextFloat() * 160f
            list += Particle(
                x = x,
                y = y,
                vx = (cos(angle) * spd).toFloat(),
                vy = (sin(angle) * spd - 60f).toFloat(),
                radius = Random.nextFloat() * 4.5f + 3.5f,
                color = color,
                life = 0.48f,
                maxLife = 0.48f
            )
        }
    }

    companion object {
        private const val GRAVITY = 1950f
        private const val JUMP_VELOCITY = -790f
    }
}
