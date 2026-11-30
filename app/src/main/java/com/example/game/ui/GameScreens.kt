package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.data.DailyRewardCatalog
import com.example.game.data.DailyRewardStatus
import com.example.game.data.DailyRewardTier
import com.example.game.data.GameStatus
import com.example.game.data.GameWorldState
import com.example.game.data.LevelDefinition
import com.example.game.data.LevelRepository
import com.example.game.data.PowerUpType
import com.example.game.data.SaveManager
import com.example.game.data.SaveProgress
import com.example.game.data.ScreenRoute
import com.example.game.engine.GameViewModel
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestLeafLight
import com.example.ui.theme.ForestPrimary
import com.example.ui.theme.InkForest
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDark
import com.example.ui.theme.WoodCream
import kotlinx.coroutines.delay

@Composable
fun MathraAdventureApp(viewModel: GameViewModel) {
    val route by viewModel.currentRoute.collectAsStateWithLifecycle()
    val saveProgress by viewModel.saveProgress.collectAsStateWithLifecycle()
    val worldState by viewModel.worldState.collectAsStateWithLifecycle()
    val dailyStatus by viewModel.dailyRewardStatus.collectAsStateWithLifecycle()
    val dailyDialogVisible by viewModel.dailyDialogVisible.collectAsStateWithLifecycle()
    val lastClaimedTier by viewModel.lastClaimedTier.collectAsStateWithLifecycle()

    AnimatedContent(targetState = route, label = "route_transition") { targetRoute ->
        when (targetRoute) {
            ScreenRoute.MAIN_MENU -> MainMenuScreen(
                saveProgress = saveProgress,
                dailyStatus = dailyStatus,
                dailyDialogVisible = dailyDialogVisible,
                lastClaimedTier = lastClaimedTier,
                onPlay = { viewModel.startLevel(saveProgress.unlockedLevel) },
                onSelectLevels = { viewModel.navigateTo(ScreenRoute.LEVEL_SELECT) },
                onSettings = { viewModel.navigateTo(ScreenRoute.SETTINGS) },
                onOpenDailyReward = viewModel::openDailyRewardDialog,
                onClaimDailyReward = viewModel::claimDailyReward,
                onCloseDailyReward = viewModel::closeDailyRewardDialog
            )

            ScreenRoute.LEVEL_SELECT -> LevelSelectScreen(
                saveProgress = saveProgress,
                onSelectLevel = { levelNum -> viewModel.startLevel(levelNum) },
                onBack = { viewModel.navigateTo(ScreenRoute.MAIN_MENU) }
            )

            ScreenRoute.SETTINGS -> SettingsScreen(
                saveProgress = saveProgress,
                onMusicVolumeChange = viewModel::setMusicVolume,
                onSfxVolumeChange = viewModel::setSfxVolume,
                onTestSfx = viewModel::playTestSfx,
                onResetProgress = viewModel::resetProgress,
                onBack = { viewModel.navigateTo(ScreenRoute.MAIN_MENU) }
            )

            ScreenRoute.PLAYING -> {
                val world = worldState
                if (world != null) {
                    GameplayScreen(
                        world = world,
                        saveProgress = saveProgress,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun MainMenuScreen(
    saveProgress: SaveProgress,
    dailyStatus: DailyRewardStatus,
    dailyDialogVisible: Boolean,
    lastClaimedTier: DailyRewardTier?,
    onPlay: () -> Unit,
    onSelectLevels: () -> Unit,
    onSettings: () -> Unit,
    onOpenDailyReward: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onCloseDailyReward: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "title_pulse")
    val badgeFloat by pulseTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_float"
    )

    // Live countdown ticker for Main Menu Daily Gift pill
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(saveProgress.lastDailyClaimMs, dailyDialogVisible) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val liveStatus = SaveManager.computeDailyStatus(saveProgress, nowMs)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_mathra_hero_bg_1796035267044),
            contentDescription = stringResource(R.string.cd_hero_bg),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xBA0C3220),
                            Color(0x660C3220),
                            Color(0x330C3220)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Hero Title + Stats + Power-Up Inventory
            Column(
                modifier = Modifier
                    .weight(1.18f)
                    .padding(end = 20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = SunGold,
                    shape = RoundedCornerShape(50),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = stringResource(R.string.subtitle_adventure),
                        style = MaterialTheme.typography.labelLarge,
                        color = InkForest,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "MATHRA\nADVENTURE",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 42.sp,
                        lineHeight = 44.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(top = (badgeFloat * 0.5f).coerceAtLeast(0f).dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBadge(
                        icon = Icons.Rounded.Star,
                        iconTint = SunGold,
                        text = "${saveProgress.totalStars} / 30"
                    )
                    StatBadge(
                        icon = Icons.Rounded.MonetizationOn,
                        iconTint = Color(0xFFFFD54F),
                        text = "${saveProgress.totalCoins}"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Owned Power-Up counts
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBadge(Icons.Rounded.Shield, Color(0xFF69F0AE), "${saveProgress.shieldCount}")
                    StatBadge(Icons.Rounded.Bolt, SunGold, "${saveProgress.bootsCount}")
                    StatBadge(Icons.Rounded.AutoAwesome, SkyAzure, "${saveProgress.magnetCount}")
                }
            }

            // Right Action Card
            Card(
                modifier = Modifier
                    .weight(0.96f)
                    .widthIn(max = 365.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = WoodCream.copy(alpha = 0.96f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                border = BorderStroke(3.dp, SunGoldDark.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = onPlay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("play_adventure_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (saveProgress.unlockedLevel > 1) {
                                stringResource(R.string.btn_continue, saveProgress.unlockedLevel)
                            } else {
                                stringResource(R.string.btn_play)
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Button(
                        onClick = onOpenDailyReward,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("daily_reward_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (liveStatus.isClaimable) SunGold else Color(0xFFE3F2E8),
                            contentColor = InkForest
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = if (liveStatus.isClaimable) BerryCoral else ForestPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (liveStatus.isClaimable) {
                                "${stringResource(R.string.btn_daily_ready)} (Day ${liveStatus.nextDay})"
                            } else {
                                "${stringResource(R.string.btn_daily_reward)} • ${formatCountdown(liveStatus.remainingMs)}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSelectLevels,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("select_level_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestLeafLight,
                                contentColor = ForestDeep
                            )
                        ) {
                            Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_levels),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onSettings,
                            modifier = Modifier
                                .weight(0.85f)
                                .height(48.dp)
                                .testTag("settings_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(2.dp, ForestPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestDeep)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_settings),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (dailyDialogVisible) {
            DailyRewardDialog(
                saveProgress = saveProgress,
                liveStatus = liveStatus,
                lastClaimedTier = lastClaimedTier,
                onClaim = onClaimDailyReward,
                onDismiss = onCloseDailyReward
            )
        }
    }
}

@Composable
private fun DailyRewardDialog(
    saveProgress: SaveProgress,
    liveStatus: DailyRewardStatus,
    lastClaimedTier: DailyRewardTier?,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA0A2014)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .widthIn(max = 680.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = WoodCream),
            border = BorderStroke(3.dp, SunGold)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = BerryCoral,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.title_daily_reward),
                            style = MaterialTheme.typography.headlineMedium,
                            color = ForestDeep
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("daily_reward_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = ForestDeep
                        )
                    }
                }

                Text(
                    text = if (lastClaimedTier != null) {
                        "Day ${lastClaimedTier.day} Claimed! ${lastClaimedTier.summaryLabel}"
                    } else {
                        stringResource(R.string.desc_daily_ready)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (lastClaimedTier != null) ForestPrimary else InkForest,
                    textAlign = TextAlign.Center
                )

                // 7-Day Reward Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (tier in DailyRewardCatalog.tiers) {
                        val isCompleted = if (liveStatus.isClaimable) {
                            tier.day < liveStatus.nextDay
                        } else {
                            tier.day <= saveProgress.dailyStreakDay
                        }
                        val isCurrentTarget = liveStatus.isClaimable && tier.day == liveStatus.nextDay
                        val cardBg = when {
                            isCurrentTarget -> SunGold.copy(alpha = 0.9f)
                            isCompleted -> ForestLeafLight
                            else -> Color(0xFFEDF4EF)
                        }
                        val borderColor = when {
                            isCurrentTarget -> BerryCoral
                            isCompleted -> ForestPrimary
                            else -> Color(0xFFB7C9BE)
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(98.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = cardBg,
                            border = BorderStroke(2.dp, borderColor)
                        ) {
                            Column(
                                modifier = Modifier.padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text(
                                    text = "D${tier.day}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = InkForest
                                )
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = ForestPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = when {
                                            tier.allPowerUpsBonus -> Icons.Rounded.CardGiftcard
                                            tier.powerUp == PowerUpType.SHIELD -> Icons.Rounded.Shield
                                            tier.powerUp == PowerUpType.WIND_BOOTS -> Icons.Rounded.Bolt
                                            else -> Icons.Rounded.AutoAwesome
                                        },
                                        contentDescription = null,
                                        tint = if (tier.allPowerUpsBonus) BerryCoral else ForestDeep,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = "+${tier.coins}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                                    color = InkForest
                                )
                                Text(
                                    text = if (tier.allPowerUpsBonus) "All 3!" else "${tier.powerUpCount}x",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                    color = ForestDeep,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (liveStatus.isClaimable) {
                    Button(
                        onClick = onClaim,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_daily_reward_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${stringResource(R.string.btn_claim_reward, liveStatus.nextDay)} (${liveStatus.nextTier.summaryLabel})",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Surface(
                        color = Color(0xFFE1EFE6),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.label_next_reward_in, formatCountdown(liveStatus.remainingMs)),
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestDeep,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatCountdown(remainingMs: Long): String {
    val totalSec = (remainingMs / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return "%02dh %02dm %02ds".format(hrs, mins, secs)
}

@Composable
private fun LevelSelectScreen(
    saveProgress: SaveProgress,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A6B45), Color(0xFF0E3D27))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = WoodCream,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("levels_back_button")
                            .clickable(onClick = onBack)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.btn_back),
                                tint = ForestDeep
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.title_level_select),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBadge(Icons.Rounded.Star, SunGold, "${saveProgress.totalStars}/30")
                    StatBadge(Icons.Rounded.MonetizationOn, Color(0xFFFFD54F), "${saveProgress.totalCoins}")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(LevelRepository.allLevels, key = { it.number }) { lvl ->
                    val unlocked = lvl.number <= saveProgress.unlockedLevel
                    val stars = saveProgress.starsByLevel[lvl.number] ?: 0
                    val bestScore = saveProgress.bestScoresByLevel[lvl.number] ?: 0
                    LevelCard(
                        level = lvl,
                        unlocked = unlocked,
                        stars = stars,
                        bestScore = bestScore,
                        onClick = { if (unlocked) onSelectLevel(lvl.number) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelCard(
    level: LevelDefinition,
    unlocked: Boolean,
    stars: Int,
    bestScore: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .alpha(if (unlocked) 1f else 0.62f)
            .testTag("level_card_${level.number}")
            .clickable(enabled = unlocked, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) WoodCream else Color(0xFFD5E2DA)
        ),
        border = BorderStroke(
            width = 2.5.dp,
            color = if (unlocked) level.biome.grassTop else Color(0xFF9BB0A3)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 6.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (unlocked) level.biome.midTrees else Color(0xFF7B8E82),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${level.number}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color(0xFF5D6D63),
                        modifier = Modifier.size(18.dp)
                    )
                } else if (bestScore > 0) {
                    Text(
                        text = "$bestScore",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = ForestPrimary
                    )
                }
            }

            Text(
                text = level.name,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                color = InkForest,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (i in 1..3) {
                    Icon(
                        imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = null,
                        tint = if (i <= stars) SunGoldDark else Color(0xFFB0BEC5),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    saveProgress: SaveProgress,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onTestSfx: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var confirmReset by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A6B45), Color(0xFF0E3D27))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = WoodCream),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.title_settings),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestDeep
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                            tint = ForestDeep
                        )
                    }
                }

                VolumeRow(
                    icon = Icons.Rounded.MusicNote,
                    label = stringResource(R.string.label_music_volume),
                    value = saveProgress.musicVolume,
                    onValueChange = onMusicVolumeChange,
                    tag = "music_volume_slider"
                )

                VolumeRow(
                    icon = Icons.Rounded.VolumeUp,
                    label = stringResource(R.string.label_sfx_volume),
                    value = saveProgress.sfxVolume,
                    onValueChange = onSfxVolumeChange,
                    tag = "sfx_volume_slider"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onTestSfx,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("test_sfx_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.btn_test_sound))
                    }

                    Button(
                        onClick = {
                            if (confirmReset) {
                                onResetProgress()
                                confirmReset = false
                            } else {
                                confirmReset = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reset_progress_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (confirmReset) BerryCoral else Color(0xFF78909C)
                        )
                    ) {
                        Text(
                            text = stringResource(
                                if (confirmReset) R.string.btn_confirm_reset else R.string.btn_reset_progress
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumeRow(
    icon: ImageVector,
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = ForestPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.titleMedium, color = InkForest)
            }
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = ForestPrimary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.testTag(tag),
            colors = SliderDefaults.colors(
                thumbColor = SunGoldDark,
                activeTrackColor = ForestPrimary,
                inactiveTrackColor = ForestLeafLight
            )
        )
    }
}

@Composable
private fun GameplayScreen(
    world: GameWorldState,
    saveProgress: SaveProgress,
    viewModel: GameViewModel
) {
    val focusRequester = remember { FocusRequester() }

    BackHandler {
        when (world.status) {
            GameStatus.PLAYING -> viewModel.pauseGame()
            GameStatus.PAUSED -> viewModel.resumeGame()
            else -> viewModel.navigateTo(ScreenRoute.LEVEL_SELECT)
        }
    }

    LaunchedEffect(world.level.number, world.status) {
        if (world.status == GameStatus.PLAYING) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = (frameNanos - lastNanos) / 1_000_000_000f
                        viewModel.stepSimulation(dt)
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Throwable) {
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                val isDown = event.type == KeyEventType.KeyDown
                val isUp = event.type == KeyEventType.KeyUp
                if (!isDown && !isUp) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.A, Key.DirectionLeft -> {
                        viewModel.inputLeft = isDown
                        true
                    }
                    Key.D, Key.DirectionRight -> {
                        viewModel.inputRight = isDown
                        true
                    }
                    Key.Spacebar, Key.W, Key.DirectionUp -> {
                        if (isDown) viewModel.onJumpPressed() else viewModel.onJumpReleased()
                        true
                    }
                    Key.Escape, Key.P -> {
                        if (isDown) {
                            if (world.status == GameStatus.PLAYING) viewModel.pauseGame()
                            else if (world.status == GameStatus.PAUSED) viewModel.resumeGame()
                        }
                        true
                    }
                    else -> false
                }
            }
    ) {
        GameCanvas(
            world = world,
            onViewportMeasured = viewModel::updateViewportAspect,
            modifier = Modifier.fillMaxSize()
        )

        // Top HUD + Power-Up Quick Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color(0xB80E291C),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (h in 1..world.player.maxHearts) {
                                Icon(
                                    imageVector = if (h <= world.player.hearts) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_heart),
                                    tint = if (h <= world.player.hearts) BerryCoral else Color.White.copy(alpha = 0.45f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        color = Color(0xB80E291C),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Lv.${world.level.number} ${world.level.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }

                world.bannerMessage?.let { msg ->
                    Surface(
                        color = SunGold,
                        shape = RoundedCornerShape(50),
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = InkForest,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBadge(Icons.Rounded.MonetizationOn, Color(0xFFFFD54F), "${world.coinsCollected}")
                    StatBadge(Icons.Rounded.Star, SunGold, "${world.starsCollected}/3")
                    Surface(
                        color = Color(0xB80E291C),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = stringResource(R.string.label_score, world.score),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = WoodCream,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pause_button")
                            .clickable { viewModel.pauseGame() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(R.string.cd_pause),
                                tint = ForestDeep,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            // Quick-Use Power-Ups Row (when owned or currently active)
            if (world.status == GameStatus.PLAYING) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (saveProgress.shieldCount > 0 || world.player.shieldActive) {
                        PowerUpChip(
                            icon = Icons.Rounded.Shield,
                            label = if (world.player.shieldActive) "ON" else "x${saveProgress.shieldCount}",
                            contentDescription = stringResource(R.string.powerup_shield),
                            active = world.player.shieldActive,
                            accent = Color(0xFF69F0AE),
                            tag = "powerup_shield_button",
                            onClick = { viewModel.activatePowerUp(PowerUpType.SHIELD) }
                        )
                    }
                    if (saveProgress.bootsCount > 0 || world.player.bootsTimer > 0f) {
                        PowerUpChip(
                            icon = Icons.Rounded.Bolt,
                            label = if (world.player.bootsTimer > 0f) "${world.player.bootsTimer.toInt()}s" else "x${saveProgress.bootsCount}",
                            contentDescription = stringResource(R.string.powerup_boots),
                            active = world.player.bootsTimer > 0f,
                            accent = SunGold,
                            tag = "powerup_boots_button",
                            onClick = { viewModel.activatePowerUp(PowerUpType.WIND_BOOTS) }
                        )
                    }
                    if (saveProgress.magnetCount > 0 || world.player.magnetTimer > 0f) {
                        PowerUpChip(
                            icon = Icons.Rounded.AutoAwesome,
                            label = if (world.player.magnetTimer > 0f) "${world.player.magnetTimer.toInt()}s" else "x${saveProgress.magnetCount}",
                            contentDescription = stringResource(R.string.powerup_magnet),
                            active = world.player.magnetTimer > 0f,
                            accent = SkyAzure,
                            tag = "powerup_magnet_button",
                            onClick = { viewModel.activatePowerUp(PowerUpType.COIN_MAGNET) }
                        )
                    }
                }
            }
        }

        if (world.status == GameStatus.PLAYING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 22.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.BottomStart),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HoldTouchButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_move_left),
                        tag = "touch_left_button",
                        color = Color(0xCCFFFFFF),
                        onPressChange = { pressed -> viewModel.inputLeft = pressed }
                    )
                    HoldTouchButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cd_move_right),
                        tag = "touch_right_button",
                        color = Color(0xCCFFFFFF),
                        onPressChange = { pressed -> viewModel.inputRight = pressed }
                    )
                }

                HoldTouchButton(
                    icon = Icons.Rounded.ArrowUpward,
                    contentDescription = stringResource(R.string.cd_jump),
                    tag = "touch_jump_button",
                    sizeDp = 82,
                    color = SunGold.copy(alpha = 0.92f),
                    iconTint = InkForest,
                    modifier = Modifier.align(Alignment.BottomEnd),
                    onPressChange = { pressed ->
                        if (pressed) viewModel.onJumpPressed() else viewModel.onJumpReleased()
                    }
                )
            }
        }

        when (world.status) {
            GameStatus.PAUSED -> PauseOverlay(
                saveProgress = saveProgress,
                onResume = viewModel::resumeGame,
                onRestart = viewModel::restartCurrentLevel,
                onMusicVolumeChange = viewModel::setMusicVolume,
                onSfxVolumeChange = viewModel::setSfxVolume,
                onLevelSelect = { viewModel.navigateTo(ScreenRoute.LEVEL_SELECT) },
                onMainMenu = { viewModel.navigateTo(ScreenRoute.MAIN_MENU) }
            )

            GameStatus.LEVEL_COMPLETE -> LevelCompleteOverlay(
                world = world,
                onNextLevel = {
                    if (world.level.number < 10) {
                        viewModel.startLevel(world.level.number + 1)
                    } else {
                        viewModel.navigateTo(ScreenRoute.LEVEL_SELECT)
                    }
                },
                onReplay = viewModel::restartCurrentLevel,
                onLevelSelect = { viewModel.navigateTo(ScreenRoute.LEVEL_SELECT) }
            )

            GameStatus.GAME_OVER -> GameOverOverlay(
                onRetry = viewModel::restartCurrentLevel,
                onLevelSelect = { viewModel.navigateTo(ScreenRoute.LEVEL_SELECT) },
                onMainMenu = { viewModel.navigateTo(ScreenRoute.MAIN_MENU) }
            )

            GameStatus.PLAYING -> Unit
        }
    }
}

@Composable
private fun PowerUpChip(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    active: Boolean,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) accent else Color(0xC80E291C),
        border = BorderStroke(2.dp, accent),
        modifier = Modifier
            .height(48.dp)
            .testTag(tag)
            .clickable(enabled = !active, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) InkForest else accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = if (active) InkForest else Color.White
            )
        }
    }
}

@Composable
private fun HoldTouchButton(
    icon: ImageVector,
    contentDescription: String,
    tag: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 72,
    color: Color = Color(0xCCFFFFFF),
    iconTint: Color = ForestDeep,
    onPressChange: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .shadow(if (pressed) 2.dp else 8.dp, CircleShape)
            .clip(CircleShape)
            .background(if (pressed) color.copy(alpha = 1f) else color)
            .border(3.dp, ForestDeep.copy(alpha = 0.25f), CircleShape)
            .testTag(tag)
            .pointerInput(tag) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChange(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPressChange(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size((sizeDp * 0.54f).dp)
        )
    }
}

@Composable
private fun PauseOverlay(
    saveProgress: SaveProgress,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onLevelSelect: () -> Unit,
    onMainMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x990A1F14)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = WoodCream),
            border = BorderStroke(3.dp, ForestPrimary)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.title_paused),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ForestDeep
                )

                VolumeRow(
                    icon = Icons.Rounded.MusicNote,
                    label = stringResource(R.string.label_music_volume),
                    value = saveProgress.musicVolume,
                    onValueChange = onMusicVolumeChange,
                    tag = "pause_music_slider"
                )
                VolumeRow(
                    icon = Icons.Rounded.VolumeUp,
                    label = stringResource(R.string.label_sfx_volume),
                    value = saveProgress.sfxVolume,
                    onValueChange = onSfxVolumeChange,
                    tag = "pause_sfx_slider"
                )

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("resume_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_resume))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_restart_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.btn_restart), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onLevelSelect,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_levels_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.btn_levels), maxLines = 1)
                    }
                }

                OutlinedButton(
                    onClick = onMainMenu,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_home_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_main_menu))
                }
            }
        }
    }
}

@Composable
private fun LevelCompleteOverlay(
    world: GameWorldState,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onLevelSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x990A1F14)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = WoodCream),
            border = BorderStroke(3.dp, SunGold)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.title_level_complete),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ForestDeep
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= world.earnedRatingStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = if (i <= world.earnedRatingStars) SunGoldDark else Color(0xFFB0BEC5),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                if (world.level.number == 10) {
                    Text(
                        text = stringResource(R.string.desc_victory_all),
                        style = MaterialTheme.typography.bodyLarge,
                        color = ForestPrimary,
                        textAlign = TextAlign.Center
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatBadge(Icons.Rounded.MonetizationOn, Color(0xFFFFD54F), "${world.coinsCollected} ${stringResource(R.string.label_coins)}")
                    StatBadge(Icons.Rounded.Star, SunGold, stringResource(R.string.label_score, world.score))
                }

                Button(
                    onClick = onNextLevel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("next_level_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (world.level.number < 10) stringResource(R.string.btn_next_level)
                        else stringResource(R.string.btn_levels),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReplay,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("replay_level_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.btn_restart))
                    }
                    OutlinedButton(
                        onClick = onLevelSelect,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("complete_levels_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.btn_levels))
                    }
                }
            }
        }
    }
}

@Composable
private fun GameOverOverlay(
    onRetry: () -> Unit,
    onLevelSelect: () -> Unit,
    onMainMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA1C0B10)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = WoodCream),
            border = BorderStroke(3.dp, BerryCoral)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.title_game_over),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BerryCoral
                )
                Text(
                    text = stringResource(R.string.desc_game_over),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkForest,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("retry_level_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_restart))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onLevelSelect,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gameover_levels_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.btn_levels))
                    }
                    OutlinedButton(
                        onClick = onMainMenu,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gameover_home_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.btn_main_menu))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    icon: ImageVector,
    iconTint: Color,
    text: String
) {
    Surface(
        color = Color(0xB80E291C),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            Text(text = text, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}
