package com.example.game.data

import androidx.compose.ui.graphics.Color

object LevelRepository {

    private val biomes = listOf(
        // 1: Sunny Glade
        BiomePalette(
            skyTop = Color(0xFF56CCF2),
            skyBottom = Color(0xFFD8F7D0),
            farMountain = Color(0xFF81C784),
            midTrees = Color(0xFF3FA36C),
            nearFoliage = Color(0xFF237A4B),
            grassTop = Color(0xFF58D652),
            earthBody = Color(0xFF8A5434),
            fireflyTint = Color(0xFFFFEB6B)
        ),
        // 2: Whispering Woods
        BiomePalette(
            skyTop = Color(0xFF4FB3E8),
            skyBottom = Color(0xFFC5F2E0),
            farMountain = Color(0xFF6ABEA2),
            midTrees = Color(0xFF2E8B6E),
            nearFoliage = Color(0xFF1A5E4B),
            grassTop = Color(0xFF47C97B),
            earthBody = Color(0xFF7D4B30),
            fireflyTint = Color(0xFFFFF176)
        ),
        // 3: Mossy Bridges
        BiomePalette(
            skyTop = Color(0xFF64B5F6),
            skyBottom = Color(0xFFE1F5C4),
            farMountain = Color(0xFF7CB342),
            midTrees = Color(0xFF438A3E),
            nearFoliage = Color(0xFF28602A),
            grassTop = Color(0xFF6AD04A),
            earthBody = Color(0xFF7C5035),
            fireflyTint = Color(0xFFFFD54F)
        ),
        // 4: Firefly Hollow
        BiomePalette(
            skyTop = Color(0xFF2B6CB0),
            skyBottom = Color(0xFF81E6D9),
            farMountain = Color(0xFF319795),
            midTrees = Color(0xFF236463),
            nearFoliage = Color(0xFF164345),
            grassTop = Color(0xFF38D399),
            earthBody = Color(0xFF694433),
            fireflyTint = Color(0xFFFFF566)
        ),
        // 5: Amber Canopy
        BiomePalette(
            skyTop = Color(0xFFFF9A62),
            skyBottom = Color(0xFFFFE59D),
            farMountain = Color(0xFFBA7C59),
            midTrees = Color(0xFF8C5A32),
            nearFoliage = Color(0xFF5A371E),
            grassTop = Color(0xFFA6CE39),
            earthBody = Color(0xFF7A4426),
            fireflyTint = Color(0xFFFFE082)
        ),
        // 6: Misty Brook
        BiomePalette(
            skyTop = Color(0xFF4CA1AF),
            skyBottom = Color(0xFFC4E0E5),
            farMountain = Color(0xFF64959C),
            midTrees = Color(0xFF3B7A75),
            nearFoliage = Color(0xFF205452),
            grassTop = Color(0xFF4ED4A2),
            earthBody = Color(0xFF6F4E37),
            fireflyTint = Color(0xFFA7FFEB)
        ),
        // 7: Twilight Grove
        BiomePalette(
            skyTop = Color(0xFF4A3F8F),
            skyBottom = Color(0xFF9C7CE2),
            farMountain = Color(0xFF5E4FA2),
            midTrees = Color(0xFF3F3578),
            nearFoliage = Color(0xFF261F54),
            grassTop = Color(0xFF5CE1B8),
            earthBody = Color(0xFF563A59),
            fireflyTint = Color(0xFFFFEB3B)
        ),
        // 8: Crystal Thicket
        BiomePalette(
            skyTop = Color(0xFF1E88E5),
            skyBottom = Color(0xFFB3E5FC),
            farMountain = Color(0xFF4FC3F7),
            midTrees = Color(0xFF00838F),
            nearFoliage = Color(0xFF005662),
            grassTop = Color(0xFF26E0B8),
            earthBody = Color(0xFF544B63),
            fireflyTint = Color(0xFF84FFFF)
        ),
        // 9: Starlight Clearing
        BiomePalette(
            skyTop = Color(0xFF1B2B5E),
            skyBottom = Color(0xFF5C6BC0),
            farMountain = Color(0xFF3949AB),
            midTrees = Color(0xFF283593),
            nearFoliage = Color(0xFF1A237E),
            grassTop = Color(0xFF42E695),
            earthBody = Color(0xFF4A3D5C),
            fireflyTint = Color(0xFFFFF176)
        ),
        // 10: Elder Tree Summit
        BiomePalette(
            skyTop = Color(0xFF3E1F7A),
            skyBottom = Color(0xFFFFB774),
            farMountain = Color(0xFF7B4397),
            midTrees = Color(0xFF3A7B58),
            nearFoliage = Color(0xFF1F4E37),
            grassTop = Color(0xFF69F0AE),
            earthBody = Color(0xFF6D4C41),
            fireflyTint = Color(0xFFFFD740)
        )
    )

    val allLevels: List<LevelDefinition> = (1..10).map { buildLevel(it) }

    fun getLevel(number: Int): LevelDefinition =
        allLevels[(number - 1).coerceIn(0, allLevels.lastIndex)]

    private fun buildLevel(num: Int): LevelDefinition {
        val biome = biomes[(num - 1).coerceIn(0, biomes.lastIndex)]
        val platforms = mutableListOf<PlatformDef>()
        val obstacles = mutableListOf<ObstacleDef>()
        val collectibles = mutableListOf<CollectibleDef>()
        val checkpoints = mutableListOf<CheckpointDef>()
        val slimes = mutableListOf<SlimeDef>()

        var platId = 1
        var obsId = 1
        var colId = 1
        var cpId = 1
        var slimeId = 1

        fun addPlat(
            x: Float,
            y: Float,
            w: Float,
            h: Float = 180f,
            type: PlatformType = PlatformType.GRASS_GROUND,
            moveRange: Float = 0f,
            moveSpeed: Float = 0f
        ) {
            platforms += PlatformDef(platId++, x, y, w, h, type, moveRange, moveSpeed)
        }

        fun addCoinArc(startX: Float, peakY: Float, count: Int, spacing: Float = 52f) {
            for (i in 0 until count) {
                val t = if (count <= 1) 0.5f else i.toFloat() / (count - 1)
                val arc = 4f * t * (1f - t)
                collectibles += CollectibleDef(
                    id = colId++,
                    x = startX + i * spacing,
                    y = peakY + (1f - arc) * 34f,
                    type = CollectibleType.COIN
                )
            }
        }

        fun addStar(x: Float, y: Float) {
            collectibles += CollectibleDef(colId++, x, y, CollectibleType.STAR)
        }

        fun addCheckpoint(x: Float, y: Float) {
            checkpoints += CheckpointDef(cpId++, x, y)
        }

        fun addSlime(platX: Float, platY: Float, platW: Float, speed: Float, variant: SlimeVariant) {
            val margin = 34f
            if (platW < margin * 2f + 40f) return
            slimes += SlimeDef(
                id = slimeId++,
                startX = platX + platW * 0.5f,
                y = platY,
                minX = platX + margin,
                maxX = platX + platW - margin,
                speed = speed,
                variant = variant
            )
        }

        fun addThorn(x: Float, y: Float, w: Float = 46f) {
            obstacles += ObstacleDef(obsId++, x, y - 26f, w, 26f, ObstacleType.THORN_BUSH)
        }

        fun addWater(x: Float, y: Float, w: Float) {
            obstacles += ObstacleDef(obsId++, x, y, w, 240f, ObstacleType.WATER_STREAM)
        }

        // Progressive level parameters
        val difficulty = num - 1
        val slimeBaseSpeed = 68f + difficulty * 10f
        val segmentCount = 5 + (num / 2) // 5..10 segments

        // Starting meadow platform
        addPlat(0f, 580f, 440f, 280f, PlatformType.GRASS_GROUND)
        addCoinArc(160f, 520f, 3)

        var cursorX = 440f
        var currentY = 580f

        val variants = listOf(SlimeVariant.EMERALD, SlimeVariant.BERRY, SlimeVariant.AQUA)

        for (seg in 0 until segmentCount) {
            val variant = variants[(seg + num) % variants.size]
            val segStyle = (seg + num) % 5

            when (segStyle) {
                0 -> {
                    // Wooden bridge over sparkling stream + elevated ledge
                    val streamW = 140f + (num * 5f).coerceAtMost(45f)
                    addWater(cursorX, currentY + 40f, streamW)
                    addPlat(cursorX + 10f, currentY + 6f, streamW - 20f, 22f, PlatformType.WOOD_BRIDGE)
                    addCoinArc(cursorX + 25f, currentY - 62f, 3, 46f)
                    cursorX += streamW

                    val platW = 340f
                    addPlat(cursorX, currentY, platW, 280f, PlatformType.GRASS_GROUND)
                    if (num >= 2) {
                        addSlime(cursorX, currentY, platW, slimeBaseSpeed, variant)
                    }
                    if (seg == 0) {
                        addStar(cursorX + platW * 0.5f, currentY - 110f)
                    }
                    cursorX += platW
                }

                1 -> {
                    // Stepping gap + raised grass terrace + optional bouncy mushroom high road
                    val gap = 125f + (difficulty * 4f).coerceAtMost(40f)
                    addWater(cursorX, currentY + 60f, gap)
                    addCoinArc(cursorX + 18f, currentY - 95f, 2, 55f)
                    cursorX += gap

                    val nextY = (currentY - 75f).coerceIn(390f, 600f)
                    val platW = 360f
                    addPlat(cursorX, nextY, platW, 320f, PlatformType.GRASS_GROUND)
                    addSlime(cursorX, nextY, platW, slimeBaseSpeed * 1.05f, variant)

                    if (num >= 3 && seg % 2 == 1) {
                        addThorn(cursorX + 110f, nextY)
                    }
                    // High bonus perch reachable via bounce mushroom
                    if (seg == segmentCount / 2) {
                        addPlat(cursorX + 35f, nextY - 20f, 52f, 20f, PlatformType.BOUNCE_MUSHROOM)
                        addPlat(cursorX + 140f, nextY - 195f, 160f, 26f, PlatformType.WOOD_BRIDGE)
                        addStar(cursorX + 220f, nextY - 245f)
                        addCoinArc(cursorX + 155f, nextY - 235f, 3, 42f)
                    }

                    currentY = nextY
                    cursorX += platW
                }

                2 -> {
                    // Horizontal moving platform crossing a wide forest ravine
                    val ravineW = 300f + (num * 10f).coerceAtMost(90f)
                    addWater(cursorX, 660f, ravineW)
                    val movePlatW = 135f
                    val moveRange = (ravineW - movePlatW - 36f).coerceAtLeast(60f)
                    addPlat(
                        x = cursorX + 18f,
                        y = currentY - 10f,
                        w = movePlatW,
                        h = 26f,
                        type = PlatformType.MOVING_H,
                        moveRange = moveRange,
                        moveSpeed = 1.25f + difficulty * 0.1f
                    )
                    addCoinArc(cursorX + 75f, currentY - 95f, 3, 62f)
                    cursorX += ravineW

                    val landY = (currentY + 25f).coerceIn(430f, 590f)
                    val platW = 320f
                    addPlat(cursorX, landY, platW, 300f, PlatformType.GRASS_GROUND)
                    addSlime(cursorX, landY, platW, slimeBaseSpeed, variant)
                    currentY = landY
                    cursorX += platW
                }

                3 -> {
                    // Vertical lift / bounce climb + safe thorn challenge
                    val gap = 120f
                    addWater(cursorX, 660f, gap)
                    cursorX += gap

                    val liftW = 125f
                    addPlat(
                        x = cursorX,
                        y = currentY - 65f,
                        w = liftW,
                        h = 26f,
                        type = PlatformType.MOVING_V,
                        moveRange = 70f,
                        moveSpeed = 1.4f + difficulty * 0.08f
                    )
                    addCoinArc(cursorX + 22f, currentY - 175f, 2, 54f)
                    cursorX += liftW + 100f

                    val upperY = (currentY - 90f).coerceIn(360f, 560f)
                    val platW = 390f
                    addPlat(cursorX, upperY, platW, 360f, PlatformType.GRASS_GROUND)
                    addThorn(cursorX + 135f, upperY)
                    addSlime(cursorX + 190f, upperY, platW - 190f, slimeBaseSpeed * 1.1f, variant)
                    if (seg == segmentCount - 2) {
                        addStar(cursorX + 158f, upperY - 95f)
                    }
                    currentY = upperY
                    cursorX += platW
                }

                else -> {
                    // Cascading wooden stepping stones over brook
                    val step1Y = (currentY - 45f).coerceIn(380f, 580f)
                    addWater(cursorX, 660f, 430f)
                    addPlat(cursorX + 95f, step1Y, 130f, 24f, PlatformType.WOOD_BRIDGE)
                    addCoinArc(cursorX + 115f, step1Y - 58f, 2, 48f)

                    val step2Y = (step1Y + 55f).coerceIn(420f, 590f)
                    addPlat(cursorX + 280f, step2Y, 135f, 24f, PlatformType.WOOD_BRIDGE)
                    addCoinArc(cursorX + 305f, step2Y - 58f, 2, 48f)

                    cursorX += 460f
                    val landW = 330f
                    addPlat(cursorX, step2Y, landW, 300f, PlatformType.GRASS_GROUND)
                    addSlime(cursorX, step2Y, landW, slimeBaseSpeed, variant)
                    currentY = step2Y
                    cursorX += landW
                }
            }

            // Place 2 checkpoints nicely spaced along the adventure
            if (seg == 1 || seg == segmentCount - 2) {
                val lastPlat = platforms.lastOrNull { it.type == PlatformType.GRASS_GROUND }
                if (lastPlat != null) {
                    addCheckpoint(lastPlat.baseX + 68f, lastPlat.baseY)
                }
            }
        }

        // Guarantee exactly 3 stars per level even for shorter levels
        val currentStars = collectibles.count { it.type == CollectibleType.STAR }
        if (currentStars < 3) {
            val grassPlats = platforms.filter { it.type == PlatformType.GRASS_GROUND }
            val missing = 3 - currentStars
            for (i in 0 until missing) {
                val target = grassPlats[((i + 1) * grassPlats.size / (missing + 1)).coerceIn(0, grassPlats.lastIndex)]
                addStar(target.baseX + target.width * 0.55f, target.baseY - 115f)
            }
        }

        // Final Sanctuary Platform with Exit Gate
        val finalGap = 115f
        addWater(cursorX, 660f, finalGap)
        cursorX += finalGap
        val finalY = currentY.coerceIn(440f, 580f)
        val finalPlatW = 340f
        addPlat(cursorX, finalY, finalPlatW, 300f, PlatformType.GRASS_GROUND)
        addCoinArc(cursorX + 55f, finalY - 60f, 3, 45f)

        val exitX = cursorX + finalPlatW - 95f
        val exitY = finalY
        val worldWidth = cursorX + finalPlatW + 120f

        val names = listOf(
            "Sunny Glade" to "First Steps in Mathra Woods",
            "Whispering Woods" to "Breezy Bridges & Friendly Slimes",
            "Mossy Bridges" to "Leap Across Sparkling Brooks",
            "Firefly Hollow" to "Bounce High Under Canopy Lights",
            "Amber Canopy" to "Golden Leaves & Moving Platforms",
            "Misty Brook" to "Watch Your Step Near Brambles!",
            "Twilight Grove" to "Moonlit Bridges & Nimble Jumps",
            "Crystal Thicket" to "Shimmering Lifts & Berry Slimes",
            "Starlight Clearing" to "Midnight Trails of the Woods",
            "Elder Tree Summit" to "The Grand Forest Finale"
        )
        val (title, sub) = names[(num - 1).coerceIn(0, names.lastIndex)]

        return LevelDefinition(
            number = num,
            name = title,
            subtitle = sub,
            biome = biome,
            width = worldWidth,
            height = 840f,
            spawnX = 90f,
            spawnY = 580f - 62f,
            exitX = exitX,
            exitY = exitY,
            platforms = platforms,
            obstacles = obstacles,
            collectibles = collectibles,
            checkpoints = checkpoints,
            slimes = slimes
        )
    }
}
