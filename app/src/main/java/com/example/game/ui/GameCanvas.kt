package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.game.data.CollectibleType
import com.example.game.data.GameWorldState
import com.example.game.data.ObstacleType
import com.example.game.data.PlatformType
import com.example.game.data.PlayerAnimState
import com.example.game.data.PlayerState
import com.example.game.data.SlimeState
import com.example.game.data.SlimeVariant
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameCanvas(
    world: GameWorldState,
    onViewportMeasured: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        onViewportMeasured(size.width, size.height)

        val scale = size.height / 720f
        val viewWorldW = size.width / scale
        val camX = world.cameraX
        val camY = world.cameraY
        val biome = world.level.biome
        val t = world.elapsedTime

        // 1. Sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(biome.skyTop, biome.skyBottom)
            ),
            size = size
        )

        // Glowing sun/moon & soft clouds (screen space + slight parallax)
        withTransform({
            scale(scale, scale, Offset.Zero)
        }) {
            drawSunAndClouds(viewWorldW, camX, t, biome.fireflyTint)

            // 2. Far Mountains (0.14x parallax)
            drawParallaxMountains(viewWorldW, camX * 0.14f, biome.farMountain)

            // 3. Mid Forest Trees (0.34x parallax)
            drawParallaxTrees(viewWorldW, camX * 0.34f, biome.midTrees)

            // 4. Near Rolling Hills & Fireflies (0.58x parallax)
            drawNearHillsAndFireflies(viewWorldW, camX * 0.58f, t, biome.nearFoliage, biome.fireflyTint)
        }

        // 5. World Space Rendering
        withTransform({
            scale(scale, scale, Offset.Zero)
            translate(-camX, -camY)
        }) {
            // Water streams (behind platforms)
            for (obs in world.level.obstacles) {
                if (obs.type == ObstacleType.WATER_STREAM) {
                    drawWaterStream(obs.x, obs.y, obs.width, obs.height, t)
                }
            }

            // Platforms & Bridges
            for (plat in world.platforms) {
                when (plat.def.type) {
                    PlatformType.GRASS_GROUND ->
                        drawGrassPlatform(plat.x, plat.y, plat.def.width, plat.def.height, biome.grassTop, biome.earthBody)
                    PlatformType.WOOD_BRIDGE ->
                        drawWoodBridge(plat.x, plat.y, plat.def.width, plat.def.height)
                    PlatformType.MOVING_H, PlatformType.MOVING_V ->
                        drawMovingPlatform(plat.x, plat.y, plat.def.width, plat.def.height, t)
                    PlatformType.BOUNCE_MUSHROOM ->
                        drawBounceMushroom(plat.x, plat.y, plat.def.width, plat.def.height, plat.bounceSquish)
                }
            }

            // Thorn bushes
            for (obs in world.level.obstacles) {
                if (obs.type == ObstacleType.THORN_BUSH) {
                    drawThornBush(obs.x, obs.y, obs.width, obs.height)
                }
            }

            // Checkpoints
            for (cp in world.checkpoints) {
                drawCheckpoint(cp.def.x, cp.def.y, cp.activated, cp.animProgress, t)
            }

            // Magical Level Exit Arch
            drawExitPortal(world.level.exitX, world.level.exitY, t)

            // Collectibles (Coins & Stars)
            for (col in world.collectibles) {
                if (!col.collected) {
                    if (col.def.type == CollectibleType.COIN) {
                        drawCoin(col.x, col.y, col.phase)
                    } else {
                        drawGoldenStar(col.x, col.y, col.phase)
                    }
                }
            }

            // Slime Enemies
            for (slime in world.slimes) {
                if (slime.alive || slime.squishTimer > 0f) {
                    drawSlime(slime)
                }
            }

            // Animated Explorer (Mathra)
            drawExplorer(world.player)

            // Particles
            for (pt in world.particles) {
                val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = pt.color.copy(alpha = alpha),
                    radius = pt.radius * (0.5f + 0.5f * alpha),
                    center = Offset(pt.x, pt.y)
                )
            }
        }
    }
}

private fun DrawScope.drawSunAndClouds(viewW: Float, camX: Float, t: Float, glowTint: Color) {
    val sunX = viewW * 0.82f - (camX * 0.03f) % 240f
    val sunY = 105f
    drawCircle(glowTint.copy(alpha = 0.22f), radius = 78f, center = Offset(sunX, sunY))
    drawCircle(glowTint.copy(alpha = 0.48f), radius = 52f, center = Offset(sunX, sunY))
    drawCircle(Color(0xFFFFF9C4), radius = 36f, center = Offset(sunX, sunY))

    // Fluffy drifting clouds
    val cloudSpan = viewW + 400f
    for (i in 0..4) {
        val baseX = ((i * 340f - camX * 0.08f - t * 14f) % cloudSpan + cloudSpan) % cloudSpan - 180f
        val cy = 82f + (i % 3) * 48f
        val cColor = Color.White.copy(alpha = 0.72f)
        drawCircle(cColor, 26f, Offset(baseX, cy))
        drawCircle(cColor, 34f, Offset(baseX + 28f, cy - 8f))
        drawCircle(cColor, 24f, Offset(baseX + 56f, cy + 2f))
    }
}

private fun DrawScope.drawParallaxMountains(viewW: Float, offset: Float, color: Color) {
    val span = 420f
    val startIdx = (offset / span).toInt() - 1
    val endIdx = ((offset + viewW) / span).toInt() + 2
    val path = Path()
    path.moveTo(-40f, 720f)
    for (i in startIdx..endIdx) {
        val x0 = i * span - offset
        val peakH = 260f + ((abs(i * 73) % 4) * 38f)
        path.lineTo(x0, 560f)
        path.quadraticTo(x0 + span * 0.5f, 560f - peakH, x0 + span, 560f)
    }
    path.lineTo(viewW + 80f, 720f)
    path.close()
    drawPath(path, color.copy(alpha = 0.65f))
}

private fun DrawScope.drawParallaxTrees(viewW: Float, offset: Float, color: Color) {
    val span = 190f
    val startIdx = (offset / span).toInt() - 1
    val endIdx = ((offset + viewW) / span).toInt() + 2
    for (i in startIdx..endIdx) {
        val tx = i * span - offset + ((i * 31) % 25)
        val treeH = 190f + ((abs(i * 47) % 3) * 45f)
        val baseY = 670f
        // Trunk
        drawRoundRect(
            color = Color(0xFF4A3327).copy(alpha = 0.65f),
            topLeft = Offset(tx - 10f, baseY - treeH * 0.55f),
            size = Size(20f, treeH * 0.55f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Cartoon layered canopy
        drawCircle(color.copy(alpha = 0.85f), radius = 56f, center = Offset(tx, baseY - treeH * 0.62f))
        drawCircle(color.copy(alpha = 0.90f), radius = 44f, center = Offset(tx - 26f, baseY - treeH * 0.52f))
        drawCircle(color.copy(alpha = 0.90f), radius = 42f, center = Offset(tx + 28f, baseY - treeH * 0.50f))
    }
}

private fun DrawScope.drawNearHillsAndFireflies(
    viewW: Float,
    offset: Float,
    t: Float,
    hillColor: Color,
    fireflyColor: Color
) {
    val span = 320f
    val startIdx = (offset / span).toInt() - 1
    val endIdx = ((offset + viewW) / span).toInt() + 2
    val path = Path()
    path.moveTo(-40f, 740f)
    for (i in startIdx..endIdx) {
        val x0 = i * span - offset
        val h = 75f + ((abs(i * 19) % 3) * 26f)
        path.lineTo(x0, 670f)
        path.quadraticTo(x0 + span * 0.5f, 670f - h, x0 + span, 670f)
    }
    path.lineTo(viewW + 80f, 740f)
    path.close()
    drawPath(path, hillColor.copy(alpha = 0.82f))

    // Floating magical fireflies
    for (i in 0..10) {
        val fx = ((i * 155f + sin(t * 0.8f + i) * 32f - offset * 0.7f) % (viewW + 100f) + viewW + 100f) % (viewW + 100f) - 50f
        val fy = 220f + (i % 5) * 82f + cos(t * 1.4f + i * 1.3f) * 22f
        val pulse = 0.4f + 0.6f * ((sin(t * 3.5f + i * 2f) + 1f) * 0.5f)
        drawCircle(fireflyColor.copy(alpha = 0.25f * pulse), radius = 11f, center = Offset(fx, fy))
        drawCircle(fireflyColor.copy(alpha = 0.9f * pulse), radius = 4f, center = Offset(fx, fy))
    }
}

private fun DrawScope.drawWaterStream(x: Float, y: Float, w: Float, h: Float, t: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF29B6F6).copy(alpha = 0.78f), Color(0xFF0277BD).copy(alpha = 0.92f)),
            startY = y,
            endY = y + h
        ),
        topLeft = Offset(x, y),
        size = Size(w, h)
    )
    // Shimmering wave crest
    var wx = x + 8f
    while (wx < x + w - 18f) {
        val waveY = y + 6f + sin(t * 5f + wx * 0.08f) * 3f
        drawLine(
            color = Color(0xFFB3E5FC),
            start = Offset(wx, waveY),
            end = Offset(wx + 16f, waveY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        wx += 28f
    }
}

private fun DrawScope.drawGrassPlatform(
    x: Float, y: Float, w: Float, h: Float,
    grassColor: Color, earthColor: Color
) {
    // Earth body
    drawRoundRect(
        color = earthColor,
        topLeft = Offset(x, y + 10f),
        size = Size(w, h - 10f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Subtle lighter earth pebbles
    val pebbleColor = earthColor.copy(alpha = 0.55f)
    var px = x + 28f
    while (px < x + w - 24f) {
        drawCircle(Color(0xFF5D351E).copy(alpha = 0.35f), 6f, Offset(px, y + 48f))
        drawCircle(pebbleColor, 4f, Offset(px + 20f, y + 84f))
        px += 78f
    }
    // Lush grass cap
    drawRoundRect(
        color = grassColor,
        topLeft = Offset(x - 3f, y),
        size = Size(w + 6f, 22f),
        cornerRadius = CornerRadius(11f, 11f)
    )
    // Highlight strip on grass
    drawRoundRect(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(x + 8f, y + 3f),
        size = Size((w - 16f).coerceAtLeast(8f), 5f),
        cornerRadius = CornerRadius(3f, 3f)
    )
}

private fun DrawScope.drawWoodBridge(x: Float, y: Float, w: Float, h: Float) {
    // Support rope posts
    drawRoundRect(Color(0xFF5D341A), Offset(x + 2f, y - 24f), Size(10f, 36f), CornerRadius(3f, 3f))
    drawRoundRect(Color(0xFF5D341A), Offset(x + w - 12f, y - 24f), Size(10f, 36f), CornerRadius(3f, 3f))
    drawLine(
        color = Color(0xFFD7A86E),
        start = Offset(x + 7f, y - 16f),
        end = Offset(x + w - 7f, y - 16f),
        strokeWidth = 3.5f
    )
    // Planks
    val plankCount = (w / 26f).toInt().coerceAtLeast(3)
    val plankW = (w - (plankCount - 1) * 3f) / plankCount
    for (i in 0 until plankCount) {
        val px = x + i * (plankW + 3f)
        drawRoundRect(
            color = if (i % 2 == 0) Color(0xFFA96E3B) else Color(0xFF945B2D),
            topLeft = Offset(px, y),
            size = Size(plankW, h),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawCircle(Color(0xFF4E2F17), 2.5f, Offset(px + plankW * 0.5f, y + 6f))
    }
}

private fun DrawScope.drawMovingPlatform(x: Float, y: Float, w: Float, h: Float, t: Float) {
    val glow = 0.65f + 0.35f * sin(t * 4f)
    drawRoundRect(
        color = Color(0xFF4DD0E1).copy(alpha = 0.3f * glow),
        topLeft = Offset(x - 4f, y - 4f),
        size = Size(w + 8f, h + 8f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = Color(0xFF2D6A74),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = Color(0xFF64FFDA),
        topLeft = Offset(x + 6f, y + 3f),
        size = Size((w - 12f).coerceAtLeast(6f), 7f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}

private fun DrawScope.drawBounceMushroom(x: Float, y: Float, w: Float, h: Float, squish: Float) {
    val sy = 1f - squish * 0.35f
    val sx = 1f + squish * 0.25f
    val cx = x + w * 0.5f
    val bottom = y + h
    withTransform({
        scale(sx, sy, pivot = Offset(cx, bottom))
    }) {
        // Stem
        drawRoundRect(
            color = Color(0xFFFFF3E0),
            topLeft = Offset(cx - 10f, y + 6f),
            size = Size(20f, h - 4f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Bright red cap
        drawRoundRect(
            color = Color(0xFFFF5252),
            topLeft = Offset(x - 4f, y - 8f),
            size = Size(w + 8f, 22f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Polka dots
        drawCircle(Color.White, 4.5f, Offset(cx - 12f, y + 1f))
        drawCircle(Color.White, 5f, Offset(cx + 2f, y - 2f))
        drawCircle(Color.White, 4f, Offset(cx + 15f, y + 2f))
    }
}

private fun DrawScope.drawThornBush(x: Float, y: Float, w: Float, h: Float) {
    val cx = x + w * 0.5f
    val cy = y + h * 0.65f
    drawCircle(Color(0xFF1B5E20), h * 0.62f, Offset(cx - 11f, cy))
    drawCircle(Color(0xFF2E7D32), h * 0.68f, Offset(cx, cy - 4f))
    drawCircle(Color(0xFF1B5E20), h * 0.60f, Offset(cx + 11f, cy))
    // Cute spiky thorns & red warning berries
    drawCircle(Color(0xFFFF5252), 4.5f, Offset(cx - 8f, cy - 6f))
    drawCircle(Color(0xFFFF5252), 4.5f, Offset(cx + 9f, cy - 3f))
    drawCircle(Color(0xFFFFD54F), 3f, Offset(cx, cy - 13f))
}

private fun DrawScope.drawCheckpoint(x: Float, y: Float, activated: Boolean, anim: Float, t: Float) {
    // Pole
    drawRoundRect(
        color = Color(0xFF6D4C41),
        topLeft = Offset(x - 4f, y - 78f),
        size = Size(8f, 78f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawCircle(Color(0xFFFFD54F), 7f, Offset(x, y - 80f))

    val flagY = if (activated) y - 74f + (1f - anim) * 28f else y - 40f
    val wave = sin(t * 6f) * 3f
    val flagColor = if (activated) Color(0xFF00E676) else Color(0xFFCFD8DC)
    val flagPath = Path().apply {
        moveTo(x + 4f, flagY)
        lineTo(x + 40f, flagY + 10f + wave)
        lineTo(x + 4f, flagY + 24f)
        close()
    }
    if (activated) {
        drawCircle(Color(0xFF69F0AE).copy(alpha = 0.25f), 26f, Offset(x + 14f, flagY + 12f))
    }
    drawPath(flagPath, flagColor)
}

private fun DrawScope.drawExitPortal(x: Float, y: Float, t: Float) {
    // Glowing magical portal arch
    val pulse = 1f + 0.08f * sin(t * 4f)
    drawCircle(
        color = Color(0xFF69F0AE).copy(alpha = 0.25f),
        radius = 56f * pulse,
        center = Offset(x, y - 48f)
    )
    drawCircle(
        color = Color(0xFFFFEE58).copy(alpha = 0.35f),
        radius = 38f * pulse,
        center = Offset(x, y - 48f)
    )
    // Wooden/Stone arch frame
    drawRoundRect(
        color = Color(0xFF5D4037),
        topLeft = Offset(x - 42f, y - 92f),
        size = Size(84f, 92f),
        cornerRadius = CornerRadius(42f, 42f)
    )
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFF69F0AE), Color(0xFF00BFA5)),
            center = Offset(x, y - 44f),
            radius = 44f
        ),
        topLeft = Offset(x - 30f, y - 80f),
        size = Size(60f, 80f),
        cornerRadius = CornerRadius(30f, 30f)
    )
    // Crown star on arch
    drawStarShape(Offset(x, y - 102f), 14f, 6f, Color(0xFFFFD54F))
}

private fun DrawScope.drawCoin(x: Float, y: Float, phase: Float) {
    val bob = sin(phase) * 4f
    val spinX = (0.35f + 0.65f * abs(cos(phase * 0.8f)))
    withTransform({
        scale(spinX, 1f, pivot = Offset(x, y + bob))
    }) {
        drawCircle(Color(0xFFFFB300), radius = 15f, center = Offset(x, y + bob))
        drawCircle(Color(0xFFFFE082), radius = 11f, center = Offset(x, y + bob))
        drawRoundRect(
            color = Color(0xFFFFA000),
            topLeft = Offset(x - 2.5f, y + bob - 6f),
            size = Size(5f, 12f),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }
}

private fun DrawScope.drawGoldenStar(x: Float, y: Float, phase: Float) {
    val bob = sin(phase * 0.9f) * 6f
    val glow = 1f + 0.14f * sin(phase * 2f)
    drawCircle(Color(0xFFFFF176).copy(alpha = 0.28f), radius = 26f * glow, center = Offset(x, y + bob))
    drawStarShape(Offset(x, y + bob), 21f, 9.5f, Color(0xFFFFB300))
    drawStarShape(Offset(x, y + bob), 15f, 7f, Color(0xFFFFF59D))
}

private fun DrawScope.drawStarShape(center: Offset, outerR: Float, innerR: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val angle = -PI / 2.0 + i * PI / 5.0
        val r = if (i % 2 == 0) outerR else innerR
        val px = center.x + (cos(angle) * r).toFloat()
        val py = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawSlime(slime: SlimeState) {
    val bodyColor = when (slime.def.variant) {
        SlimeVariant.EMERALD -> Color(0xFF43E97B)
        SlimeVariant.BERRY -> Color(0xFFFF5E8E)
        SlimeVariant.AQUA -> Color(0xFF38BDF8)
    }
    val rimColor = when (slime.def.variant) {
        SlimeVariant.EMERALD -> Color(0xFF1B9E4B)
        SlimeVariant.BERRY -> Color(0xFFC2255C)
        SlimeVariant.AQUA -> Color(0xFF0284C7)
    }

    val sx = if (!slime.alive) 1.38f else 1f + 0.10f * sin(slime.phase)
    val sy = if (!slime.alive) 0.35f else 1f - 0.10f * sin(slime.phase)
    val hop = if (slime.alive) abs(sin(slime.phase * 0.5f)) * 5f else 0f
    val cx = slime.x
    val bottom = slime.y - hop

    withTransform({
        scale(sx, sy, pivot = Offset(cx, bottom))
    }) {
        // Cartoon slime dome
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(cx - 24f, bottom - 34f),
            size = Size(48f, 34f),
            cornerRadius = CornerRadius(22f, 22f)
        )
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(cx - 21f, bottom - 31f),
            size = Size(42f, 28f),
            cornerRadius = CornerRadius(19f, 19f)
        )
        // Gloss highlight
        drawCircle(Color.White.copy(alpha = 0.55f), 4.5f, Offset(cx - 9f, bottom - 22f))

        if (slime.alive) {
            val lookOffset = slime.dir * 3f
            // Cute eyes
            drawCircle(Color.White, 5.2f, Offset(cx - 7f + lookOffset, bottom - 15f))
            drawCircle(Color.White, 5.2f, Offset(cx + 8f + lookOffset, bottom - 15f))
            drawCircle(Color(0xFF1A232E), 2.8f, Offset(cx - 6.5f + lookOffset * 1.4f, bottom - 15f))
            drawCircle(Color(0xFF1A232E), 2.8f, Offset(cx + 8.5f + lookOffset * 1.4f, bottom - 15f))
        }
    }
}

private fun DrawScope.drawExplorer(player: PlayerState) {
    val cx = player.x + player.width * 0.5f
    val bottom = player.y + player.height
    val cy = bottom - player.height * 0.5f

    // Active Power-Up Auras
    if (player.magnetTimer > 0f) {
        val magPulse = 44f + 8f * sin(player.animTime * 8f)
        drawCircle(
            color = Color(0xFF40C4FF).copy(alpha = 0.28f),
            radius = magPulse,
            center = Offset(cx, cy),
            style = Stroke(width = 3.5f)
        )
    }
    if (player.bootsTimer > 0f) {
        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = 0.22f),
            radius = 28f,
            center = Offset(cx, bottom - 10f)
        )
    }
    if (player.shieldActive) {
        val shPulse = 40f + 3f * sin(player.animTime * 5f)
        drawCircle(
            color = Color(0xFF69F0AE).copy(alpha = 0.22f),
            radius = shPulse,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFF00E676).copy(alpha = 0.85f),
            radius = shPulse,
            center = Offset(cx, cy),
            style = Stroke(width = 3.5f)
        )
    }

    // Blink during post-damage invulnerability
    if (player.invulnTimer > 0f && ((player.invulnTimer * 16f).toInt() % 2 == 0)) return

    val faceDir = if (player.facingRight) 1f else -1f

    val idleBob = if (player.animState == PlayerAnimState.IDLE) sin(player.animTime * 4f) * 2.2f else 0f
    val stride = if (player.animState == PlayerAnimState.RUN) sin(player.animTime * 15f) else 0f
    val jumpStretchY = when (player.animState) {
        PlayerAnimState.JUMP -> 1.08f
        PlayerAnimState.FALL -> 0.96f
        PlayerAnimState.LAND -> 0.86f
        else -> 1f
    }

    withTransform({
        scale(player.scaleX * faceDir, player.scaleY * jumpStretchY, pivot = Offset(cx, bottom))
    }) {
        // Backpack
        drawRoundRect(
            color = Color(0xFF8D4E2A),
            topLeft = Offset(cx - 21f, bottom - 42f + idleBob),
            size = Size(13f, 22f),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // Animated scarf fluttering behind
        val scarfWave = when (player.animState) {
            PlayerAnimState.RUN -> sin(player.animTime * 16f) * 5f
            PlayerAnimState.FALL, PlayerAnimState.JUMP -> sin(player.animTime * 20f) * 6f - 4f
            else -> sin(player.animTime * 3f) * 1.5f
        }
        val scarfPath = Path().apply {
            moveTo(cx - 4f, bottom - 38f + idleBob)
            lineTo(cx - 22f, bottom - 35f + scarfWave + idleBob)
            lineTo(cx - 19f, bottom - 27f + scarfWave + idleBob)
            lineTo(cx - 2f, bottom - 32f + idleBob)
            close()
        }
        drawPath(scarfPath, Color(0xFFFF7043))

        // Animated legs
        val leftLegOffset = stride * 7f
        val rightLegOffset = -stride * 7f
        drawRoundRect(
            color = Color(0xFF3E4C59),
            topLeft = Offset(cx - 9f + leftLegOffset, bottom - 16f),
            size = Size(8f, 16f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFF2B3540),
            topLeft = Offset(cx + 2f + rightLegOffset, bottom - 16f),
            size = Size(8f, 16f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Boots
        drawRoundRect(Color(0xFF5D3A24), Offset(cx - 10f + leftLegOffset, bottom - 6f), Size(11f, 6f), CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFF4A2D1A), Offset(cx + 1f + rightLegOffset, bottom - 6f), Size(11f, 6f), CornerRadius(3f, 3f))

        // Explorer Tunic (body)
        drawRoundRect(
            color = Color(0xFF2E9D5B),
            topLeft = Offset(cx - 13f, bottom - 39f + idleBob),
            size = Size(26f, 25f),
            cornerRadius = CornerRadius(9f, 9f)
        )
        // Gold belt
        drawRoundRect(
            color = Color(0xFFFFCA28),
            topLeft = Offset(cx - 13f, bottom - 22f + idleBob),
            size = Size(26f, 4f),
            cornerRadius = CornerRadius(2f, 2f)
        )

        // Swing arm
        drawRoundRect(
            color = Color(0xFFFFCC99),
            topLeft = Offset(cx - 2f - stride * 5f, bottom - 35f + idleBob),
            size = Size(8f, 15f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Head
        drawCircle(
            color = Color(0xFFFFD5A5),
            radius = 14f,
            center = Offset(cx, bottom - 49f + idleBob)
        )
        // Rosy cheek & bright eye
        drawCircle(Color(0xFFFF8A80).copy(alpha = 0.65f), 3.2f, Offset(cx + 4f, bottom - 45f + idleBob))
        drawCircle(Color.White, 4.2f, Offset(cx + 6.5f, bottom - 50f + idleBob))
        drawCircle(Color(0xFF1F2933), 2.3f, Offset(cx + 7.5f, bottom - 50f + idleBob))

        // Explorer Hat + Brim + Feather!
        drawRoundRect(
            color = Color(0xFF1B6E3E),
            topLeft = Offset(cx - 18f, bottom - 61f + idleBob),
            size = Size(36f, 7f),
            cornerRadius = CornerRadius(3.5f, 3.5f)
        )
        drawRoundRect(
            color = Color(0xFF288E53),
            topLeft = Offset(cx - 12f, bottom - 72f + idleBob),
            size = Size(24f, 14f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Golden Star Badge on Hat
        drawStarShape(Offset(cx + 4f, bottom - 64f + idleBob), 5f, 2.5f, Color(0xFFFFD54F))
        // Orange Feather
        drawLine(
            color = Color(0xFFFF7043),
            start = Offset(cx - 8f, bottom - 63f + idleBob),
            end = Offset(cx - 18f, bottom - 74f + idleBob),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
    }
}
