package com.example.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

data class CameraState(
    val panX: Float = 0f,
    val panY: Float = 0f,
    val zoom: Float = 1.0f
)

/**
 * Pure-Canvas sunlit desert isometric renderer using painter's depth sorting (gx + gy)
 * to draw colossal medieval castles, swaying palms, shimmering oasis, animated knights,
 * archers, catapults, crimson siege raiders, curved arrows, boulders, and floating numbers.
 */
object IsometricRenderer {

    private const val TILE_W = 68f
    private const val TILE_H = 34f

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.4f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    fun gridToScreen(gx: Float, gy: Float, originX: Float, originY: Float, scale: Float): Pair<Float, Float> {
        val sx = (gx - gy) * (TILE_W * 0.5f) * scale + originX
        val sy = (gx + gy) * (TILE_H * 0.5f) * scale + originY
        return sx to sy
    }

    fun screenToGrid(sx: Float, sy: Float, originX: Float, originY: Float, scale: Float): Pair<Int, Int> {
        val dx = (sx - originX) / scale
        val dy = (sy - originY) / scale
        val halfW = TILE_W * 0.5f
        val halfH = TILE_H * 0.5f
        val gx = ((dx / halfW + dy / halfH) * 0.5f)
        val gy = ((dy / halfH - dx / halfW) * 0.5f)
        return kotlin.math.floor(gx + 0.5f).toInt() to kotlin.math.floor(gy + 0.5f).toInt()
    }

    fun computeOrigin(width: Float, height: Float, camera: CameraState): Pair<Float, Float> {
        val baseCenterY = (KEEP_X + KEEP_Y) * (TILE_H * 0.5f) * camera.zoom
        val originX = width * 0.5f + camera.panX
        val originY = height * 0.46f - baseCenterY + camera.panY
        return originX to originY
    }

    fun drawWorld(
        canvas: Canvas,
        width: Float,
        height: Float,
        state: GameState,
        camera: CameraState
    ) {
        // Warm sunlit desert sky/horizon backdrop
        fillPaint.shader = LinearGradient(
            0f, 0f, 0f, height,
            intArrayOf(
                Color.rgb(92, 68, 46),
                Color.rgb(168, 128, 76),
                Color.rgb(122, 88, 52)
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, fillPaint)
        fillPaint.shader = null

        val shakeX = if (state.screenShake > 0f) sin(state.elapsedTime * 55f) * 8f * state.screenShake else 0f
        val shakeY = if (state.screenShake > 0f) cos(state.elapsedTime * 48f) * 6f * state.screenShake else 0f
        val scale = camera.zoom * (max(width, 400f) / 480f).coerceIn(0.85f, 1.55f)
        val (rawOx, rawOy) = computeOrigin(width, height, camera.copy(zoom = scale))
        val originX = rawOx + shakeX
        val originY = rawOy + shakeY

        // 1. Draw desert diamond ground plateau shadow
        val topCorner = gridToScreen(-0.5f, -0.5f, originX, originY, scale)
        val rightCorner = gridToScreen(GRID_SIZE - 0.5f, -0.5f, originX, originY, scale)
        val bottomCorner = gridToScreen(GRID_SIZE - 0.5f, GRID_SIZE - 0.5f, originX, originY, scale)
        val leftCorner = gridToScreen(-0.5f, GRID_SIZE - 0.5f, originX, originY, scale)

        // Earth cliff skirt underneath isometric island for colossal floating diorama depth
        val skirtH = 26f * scale
        val leftSkirt = Path().apply {
            moveTo(leftCorner.first, leftCorner.second)
            lineTo(bottomCorner.first, bottomCorner.second)
            lineTo(bottomCorner.first, bottomCorner.second + skirtH)
            lineTo(leftCorner.first, leftCorner.second + skirtH)
            close()
        }
        fillPaint.color = Color.rgb(122, 87, 50)
        canvas.drawPath(leftSkirt, fillPaint)

        val rightSkirt = Path().apply {
            moveTo(bottomCorner.first, bottomCorner.second)
            lineTo(rightCorner.first, rightCorner.second)
            lineTo(rightCorner.first, rightCorner.second + skirtH)
            lineTo(bottomCorner.first, bottomCorner.second + skirtH)
            close()
        }
        fillPaint.color = Color.rgb(92, 63, 36)
        canvas.drawPath(rightSkirt, fillPaint)

        // 2. Terrain tiles
        val selectedBuild = state.selectedBuildType
        for (gy in 0 until GRID_SIZE) {
            for (gx in 0 until GRID_SIZE) {
                val (cx, cy) = gridToScreen(gx.toFloat(), gy.toFloat(), originX, originY, scale)
                val terrain = state.terrainAt(gx, gy)
                val baseColor = when (terrain) {
                    TileTerrain.SAND -> if ((gx + gy) % 2 == 0) Color.rgb(222, 186, 126) else Color.rgb(212, 174, 114)
                    TileTerrain.SAND_DUNES -> if ((gx + gy) % 2 == 0) Color.rgb(214, 174, 112) else Color.rgb(204, 163, 102)
                    TileTerrain.OASIS -> Color.rgb(52, 148, 168)
                    TileTerrain.PALMS -> Color.rgb(142, 166, 92)
                    TileTerrain.ROCK_CRAG -> Color.rgb(168, 146, 118)
                }
                drawDiamond(canvas, cx, cy, TILE_W * scale, TILE_H * scale, baseColor, Color.argb(38, 110, 78, 38))

                // Subtle shimmering oasis wave highlight
                if (terrain == TileTerrain.OASIS) {
                    val ripple = sin(state.elapsedTime * 2.5f + gx * 0.9f + gy * 1.1f) * 3f * scale
                    strokePaint.color = Color.argb(120, 195, 244, 255)
                    strokePaint.strokeWidth = 1.6f * scale
                    canvas.drawLine(cx - 10f * scale + ripple, cy - 2f * scale, cx + 6f * scale + ripple, cy - 2f * scale, strokePaint)
                }

                // Highlight valid/invalid placement tiles while in Build Mode
                if (selectedBuild != null) {
                    val valid = GameEngine.canPlaceBuilding(state, selectedBuild, gx, gy)
                    if (valid) {
                        val hasBonus = GameEngine.hasTerrainBonus(state, selectedBuild, gx, gy)
                        val hlColor = if (hasBonus) Color.argb(86, 69, 212, 124) else Color.argb(45, 245, 215, 110)
                        val hlBorder = if (hasBonus) Color.argb(175, 70, 235, 135) else Color.argb(120, 255, 224, 120)
                        drawDiamond(canvas, cx, cy, TILE_W * scale * 0.94f, TILE_H * scale * 0.94f, hlColor, hlBorder)
                    }
                }
            }
        }

        // Subtle outer border around plateau
        strokePaint.color = Color.argb(110, 72, 46, 22)
        strokePaint.strokeWidth = 2f * scale
        val borderPath = Path().apply {
            moveTo(topCorner.first, topCorner.second)
            lineTo(rightCorner.first, rightCorner.second)
            lineTo(bottomCorner.first, bottomCorner.second)
            lineTo(leftCorner.first, leftCorner.second)
            close()
        }
        canvas.drawPath(borderPath, strokePaint)

        // 3. Depth-sorted drawables: palms, rocks, buildings, and units!
        data class DrawItem(val depth: Float, val draw: () -> Unit)
        val drawList = ArrayList<DrawItem>(state.buildings.size + state.units.size + 28)

        for (gy in 0 until GRID_SIZE) {
            for (gx in 0 until GRID_SIZE) {
                when (state.terrainAt(gx, gy)) {
                    TileTerrain.PALMS -> {
                        val (cx, cy) = gridToScreen(gx.toFloat(), gy.toFloat(), originX, originY, scale)
                        drawList.add(DrawItem(gx + gy - 0.1f) {
                            drawPalmTree(canvas, cx - 6f * scale, cy + 2f * scale, scale, state.elapsedTime + gx)
                            drawPalmTree(canvas, cx + 9f * scale, cy - 3f * scale, scale * 0.8f, state.elapsedTime + gy * 1.4f)
                        })
                    }
                    TileTerrain.ROCK_CRAG -> {
                        val (cx, cy) = gridToScreen(gx.toFloat(), gy.toFloat(), originX, originY, scale)
                        drawList.add(DrawItem(gx + gy - 0.05f) {
                            drawRockCrag(canvas, cx, cy, scale)
                        })
                    }
                    else -> Unit
                }
            }
        }

        val wallPositions = state.buildings.filter { it.type == BuildingType.WALL || it.type == BuildingType.TOWER || it.type == BuildingType.KEEP }
            .map { it.gx to it.gy }.toSet()

        state.buildings.forEach { b ->
            val (cx, cy) = gridToScreen(b.gx.toFloat(), b.gy.toFloat(), originX, originY, scale)
            val isSelected = b.id == state.selectedBuildingId
            drawList.add(DrawItem(b.gx + b.gy + 0.05f) {
                drawBuilding(canvas, cx, cy, b, scale, state.elapsedTime, isSelected, wallPositions)
            })
        }

        state.units.forEach { u ->
            val (cx, cy) = gridToScreen(u.x, u.y, originX, originY, scale)
            drawList.add(DrawItem(u.x + u.y + 0.15f) {
                drawUnit(canvas, cx, cy, u, scale)
            })
        }

        drawList.sortBy { it.depth }
        drawList.forEach { it.draw() }

        // 4. Projectiles (curved arrows & flaming catapult boulders)
        state.projectiles.forEach { p ->
            val (sx, sy) = gridToScreen(p.startX, p.startY, originX, originY, scale)
            val (tx, ty) = gridToScreen(p.targetX, p.targetY, originX, originY, scale)
            val t = p.progress.coerceIn(0f, 1f)
            val arcPeak = if (p.kind == ProjectileKind.BOULDER) 78f * scale else 34f * scale
            val x = sx + (tx - sx) * t
            val y = sy + (ty - sy) * t - 4f * arcPeak * t * (1f - t)
            if (p.kind == ProjectileKind.BOULDER) {
                fillPaint.color = Color.argb(110, 255, 130, 35)
                canvas.drawCircle(x, y, 10f * scale, fillPaint)
                fillPaint.color = Color.rgb(88, 78, 68)
                canvas.drawCircle(x, y, 6.2f * scale, fillPaint)
                fillPaint.color = Color.rgb(255, 185, 65)
                canvas.drawCircle(x - 1.5f * scale, y - 1.5f * scale, 2.5f * scale, fillPaint)
            } else {
                val dx = (tx - sx)
                val dy = (ty - sy) - 4f * arcPeak * (1f - 2f * t)
                val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
                val ax = (dx / len) * 9f * scale
                val ay = (dy / len) * 9f * scale
                strokePaint.color = if (p.faction == Faction.CRUSADER) Color.rgb(250, 232, 165) else Color.rgb(255, 118, 95)
                strokePaint.strokeWidth = 2.2f * scale
                canvas.drawLine(x - ax, y - ay, x + ax, y + ay, strokePaint)
            }
        }

        // 5. Particles (dust clouds, embers, wood chips)
        state.particles.forEach { p ->
            val (px, py) = gridToScreen(p.x, p.y, originX, originY, scale)
            val alpha = ((p.life / p.maxLife) * 255f).toInt().coerceIn(0, 255)
            fillPaint.color = Color.argb(alpha, Color.red(p.colorArgb), Color.green(p.colorArgb), Color.blue(p.colorArgb))
            canvas.drawCircle(px, py - p.z * 26f * scale, p.size * scale, fillPaint)
        }

        // 6. Floating combat & production numbers
        textPaint.textSize = (11.5f * scale).coerceIn(10f, 19f)
        state.floatingTexts.forEach { ft ->
            val (fx, fy) = gridToScreen(ft.x, ft.y, originX, originY, scale)
            val alpha = ((ft.life / ft.maxLife) * 255f).toInt().coerceIn(0, 255)
            val screenY = fy - ft.z * 32f * scale
            textPaint.color = Color.argb((alpha * 0.78f).toInt(), 20, 14, 10)
            canvas.drawText(ft.text, fx + 1f, screenY + 1.2f, textPaint)
            textPaint.color = Color.argb(alpha, Color.red(ft.colorArgb), Color.green(ft.colorArgb), Color.blue(ft.colorArgb))
            canvas.drawText(ft.text, fx, screenY, textPaint)
        }
    }

    private fun drawBuilding(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        b: Building,
        scale: Float,
        time: Float,
        selected: Boolean,
        wallPositions: Set<Pair<Int, Int>>
    ) {
        if (selected) {
            drawDiamond(
                canvas, cx, cy, TILE_W * scale * 1.02f, TILE_H * scale * 1.02f,
                Color.argb(65, 240, 192, 68),
                Color.rgb(255, 224, 110)
            )
        }

        // Ground shadow
        fillPaint.color = Color.argb(58, 38, 22, 10)
        canvas.drawOval(RectF(cx - 24f * scale, cy - 8f * scale, cx + 28f * scale, cy + 16f * scale), fillPaint)

        val flash = b.hitFlash > 0.2f
        val topStone = if (flash) Color.rgb(255, 225, 210) else Color.rgb(228, 206, 168)
        val leftStone = if (flash) Color.rgb(245, 190, 175) else Color.rgb(198, 172, 130)
        val rightStone = if (flash) Color.rgb(220, 145, 130) else Color.rgb(154, 128, 92)

        when (b.type) {
            BuildingType.KEEP -> {
                // Colossal multi-tier Crusader Keep!
                drawIsoBox(canvas, cx, cy, 48f * scale, 24f * scale, 40f * scale, topStone, leftStone, rightStone)
                drawIsoBox(canvas, cx, cy - 36f * scale, 34f * scale, 17f * scale, 28f * scale, topStone, leftStone, rightStone)
                // Dark arched gate
                fillPaint.color = Color.rgb(42, 28, 18)
                canvas.drawRoundRect(
                    RectF(cx - 10f * scale, cy - 10f * scale, cx - 1f * scale, cy + 8f * scale),
                    5f * scale, 5f * scale, fillPaint
                )
                // Crenellations along upper keep
                drawBattlements(canvas, cx, cy - 64f * scale, 34f * scale, 17f * scale, scale, topStone)
                // Tall cobalt banner waving in the wind!
                drawBanner(canvas, cx, cy - 64f * scale, 28f * scale, scale, time, Color.rgb(30, 96, 186))
                // Corner mini turrets
                drawIsoBox(canvas, cx - 16f * scale, cy + 2f * scale, 12f * scale, 6f * scale, 48f * scale, topStone, leftStone, rightStone)
                drawIsoBox(canvas, cx + 16f * scale, cy + 2f * scale, 12f * scale, 6f * scale, 48f * scale, topStone, leftStone, rightStone)
            }

            BuildingType.TOWER -> {
                drawIsoBox(canvas, cx, cy, 28f * scale, 14f * scale, 46f * scale, topStone, leftStone, rightStone)
                drawIsoBox(canvas, cx, cy - 44f * scale, 32f * scale, 16f * scale, 8f * scale, topStone, leftStone, rightStone)
                drawBattlements(canvas, cx, cy - 52f * scale, 32f * scale, 16f * scale, scale, topStone)
                // Little cobalt archer silhouette perched on top
                fillPaint.color = Color.rgb(32, 92, 178)
                canvas.drawCircle(cx, cy - 56f * scale, 3.8f * scale, fillPaint)
                fillPaint.color = Color.rgb(225, 196, 158)
                canvas.drawCircle(cx, cy - 61f * scale, 2.5f * scale, fillPaint)
            }

            BuildingType.WALL -> {
                drawIsoBox(canvas, cx, cy, 38f * scale, 19f * scale, 24f * scale, topStone, leftStone, rightStone)
                drawBattlements(canvas, cx, cy - 24f * scale, 38f * scale, 19f * scale, scale * 0.85f, topStone)
            }

            BuildingType.HOVEL -> {
                drawIsoBox(canvas, cx, cy, 34f * scale, 17f * scale, 18f * scale, Color.rgb(222, 196, 156), Color.rgb(198, 168, 126), Color.rgb(162, 134, 96))
                // Terracotta pitched roof
                val roof = Path().apply {
                    moveTo(cx, cy - 32f * scale)
                    lineTo(cx - 20f * scale, cy - 16f * scale)
                    lineTo(cx, cy - 7f * scale)
                    lineTo(cx + 20f * scale, cy - 16f * scale)
                    close()
                }
                fillPaint.color = Color.rgb(176, 86, 52)
                canvas.drawPath(roof, fillPaint)
                strokePaint.color = Color.rgb(112, 50, 28)
                strokePaint.strokeWidth = 1.2f * scale
                canvas.drawPath(roof, strokePaint)
            }

            BuildingType.WOODCUTTER -> {
                drawIsoBox(canvas, cx - 3f * scale, cy, 30f * scale, 15f * scale, 15f * scale, Color.rgb(176, 126, 76), Color.rgb(142, 96, 52), Color.rgb(108, 72, 38))
                // Stacked timber logs
                fillPaint.color = Color.rgb(118, 76, 38)
                canvas.drawOval(RectF(cx + 6f * scale, cy - 2f * scale, cx + 18f * scale, cy + 5f * scale), fillPaint)
                canvas.drawOval(RectF(cx + 8f * scale, cy - 7f * scale, cx + 17f * scale, cy - 1f * scale), fillPaint)
            }

            BuildingType.QUARRY -> {
                drawIsoBox(canvas, cx, cy, 36f * scale, 18f * scale, 12f * scale, Color.rgb(186, 186, 192), Color.rgb(146, 148, 156), Color.rgb(112, 114, 122))
                // Cut stone blocks
                drawIsoBox(canvas, cx - 6f * scale, cy - 11f * scale, 12f * scale, 6f * scale, 9f * scale, Color.rgb(212, 214, 220), Color.rgb(168, 170, 178), Color.rgb(134, 136, 144))
                drawIsoBox(canvas, cx + 7f * scale, cy - 10f * scale, 11f * scale, 5.5f * scale, 12f * scale, Color.rgb(206, 208, 214), Color.rgb(162, 164, 172), Color.rgb(128, 130, 138))
            }

            BuildingType.FARM -> {
                drawDiamond(canvas, cx, cy, 52f * scale, 26f * scale, Color.rgb(144, 112, 58), Color.rgb(104, 78, 36))
                // Swaying golden wheat rows
                val sway = sin(time * 2.4f + b.gx) * 2.2f * scale
                strokePaint.color = Color.rgb(238, 198, 78)
                strokePaint.strokeWidth = 2.6f * scale
                for (r in -2..2) {
                    val ox = r * 7.5f * scale
                    val oy = r * 2.4f * scale
                    canvas.drawLine(cx + ox - 4f * scale, cy + oy + 2f * scale, cx + ox - 4f * scale + sway, cy + oy - 9f * scale, strokePaint)
                }
            }

            BuildingType.BARRACKS -> {
                drawIsoBox(canvas, cx, cy, 44f * scale, 22f * scale, 22f * scale, topStone, Color.rgb(168, 146, 116), Color.rgb(130, 110, 84))
                drawIsoBox(canvas, cx, cy - 22f * scale, 46f * scale, 23f * scale, 5f * scale, Color.rgb(42, 92, 170), Color.rgb(28, 66, 132), Color.rgb(20, 48, 98))
                // Royal shield crest on front
                fillPaint.color = Color.rgb(240, 196, 72)
                canvas.drawCircle(cx, cy - 9f * scale, 5.2f * scale, fillPaint)
                fillPaint.color = Color.rgb(28, 76, 158)
                canvas.drawCircle(cx, cy - 9f * scale, 3.2f * scale, fillPaint)
                drawBanner(canvas, cx + 14f * scale, cy - 27f * scale, 20f * scale, scale * 0.85f, time + 0.8f, Color.rgb(225, 176, 52))
            }

            BuildingType.MARKET -> {
                drawIsoBox(canvas, cx, cy, 42f * scale, 21f * scale, 10f * scale, Color.rgb(208, 178, 128), Color.rgb(166, 136, 92), Color.rgb(136, 110, 72))
                // Striped crimson & gold merchant awning
                val awningL = Path().apply {
                    moveTo(cx - 19f * scale, cy - 10f * scale)
                    lineTo(cx, cy - 26f * scale)
                    lineTo(cx, cy - 14f * scale)
                    lineTo(cx - 19f * scale, cy - 2f * scale)
                    close()
                }
                fillPaint.color = Color.rgb(196, 62, 48)
                canvas.drawPath(awningL, fillPaint)
                val awningR = Path().apply {
                    moveTo(cx + 19f * scale, cy - 10f * scale)
                    lineTo(cx, cy - 26f * scale)
                    lineTo(cx, cy - 14f * scale)
                    lineTo(cx + 19f * scale, cy - 2f * scale)
                    close()
                }
                fillPaint.color = Color.rgb(232, 186, 62)
                canvas.drawPath(awningR, fillPaint)
            }
        }

        // Level crown stars for upgraded buildings
        if (b.level > 1) {
            val starsY = cy - (if (b.type == BuildingType.KEEP) 96f else 48f) * scale
            fillPaint.color = Color.rgb(255, 214, 72)
            for (s in 0 until b.level) {
                val sx = cx + (s - (b.level - 1) * 0.5f) * 8.5f * scale
                canvas.drawCircle(sx, starsY, 2.8f * scale, fillPaint)
            }
        }

        // Health bar when damaged or selected
        if (b.hp < b.maxHp || selected) {
            val barW = (if (b.type == BuildingType.KEEP) 48f else 32f) * scale
            val barH = 4.2f * scale
            val barY = cy - (if (b.type == BuildingType.KEEP) 86f else 42f) * scale
            val frac = (b.hp.toFloat() / b.maxHp.toFloat()).coerceIn(0f, 1f)
            fillPaint.color = Color.argb(190, 20, 14, 10)
            canvas.drawRoundRect(RectF(cx - barW * 0.5f, barY, cx + barW * 0.5f, barY + barH), 3f, 3f, fillPaint)
            fillPaint.color = when {
                frac > 0.55f -> Color.rgb(74, 204, 118)
                frac > 0.25f -> Color.rgb(245, 186, 58)
                else -> Color.rgb(228, 68, 62)
            }
            canvas.drawRoundRect(RectF(cx - barW * 0.5f, barY, cx - barW * 0.5f + barW * frac, barY + barH), 3f, 3f, fillPaint)
        }
    }

    private fun drawUnit(canvas: Canvas, cx: Float, cy: Float, u: UnitEntity, scale: Float) {
        val bob = kotlin.math.abs(sin(u.animPhase)) * 3.0f * scale
        val swing = sin(u.attackAnim * PI.toFloat()) * 8f * scale * (if (u.facingRight) 1f else -1f)

        // Contact shadow
        fillPaint.color = Color.argb(66, 28, 16, 8)
        canvas.drawOval(RectF(cx - 7f * scale, cy - 2f * scale, cx + 7f * scale, cy + 4f * scale), fillPaint)

        val isBoss = u.type == UnitType.RAIDER_WARLORD
        val s = if (isBoss) scale * 1.38f else scale
        val bodyColor = when {
            u.hitFlash > 0.25f -> Color.WHITE
            u.type == UnitType.PEASANT -> Color.rgb(184, 146, 98)
            u.faction == Faction.CRUSADER -> Color.rgb(34, 96, 188)
            u.type == UnitType.RAIDER_WARLORD -> Color.rgb(138, 22, 32)
            else -> Color.rgb(196, 56, 52)
        }

        if (u.type == UnitType.CATAPULT) {
            drawIsoBox(canvas, cx, cy, 22f * s, 11f * s, 8f * s, Color.rgb(156, 108, 62), Color.rgb(122, 82, 42), Color.rgb(92, 60, 30))
            // Wooden throwing arm
            strokePaint.color = Color.rgb(98, 64, 34)
            strokePaint.strokeWidth = 3.2f * s
            canvas.drawLine(cx - 4f * s, cy - 6f * s, cx + 6f * s - swing * 0.6f, cy - 20f * s, strokePaint)
            fillPaint.color = Color.rgb(86, 80, 76)
            canvas.drawCircle(cx + 6f * s - swing * 0.6f, cy - 21f * s, 3.6f * s, fillPaint)
        } else {
            // Tunic / armor torso
            fillPaint.color = bodyColor
            canvas.drawRoundRect(
                RectF(cx - 5f * s, cy - 14f * s - bob, cx + 5f * s, cy - 2f * s - bob),
                3.5f * s, 3.5f * s, fillPaint
            )

            // Head / helmet
            fillPaint.color = when {
                u.type == UnitType.KNIGHT || isBoss -> Color.rgb(210, 214, 222)
                else -> Color.rgb(236, 200, 162)
            }
            canvas.drawCircle(cx, cy - 18f * s - bob, 4.1f * s, fillPaint)

            // Plume for Knight & Boss
            if (u.type == UnitType.KNIGHT || isBoss) {
                fillPaint.color = if (isBoss) Color.rgb(255, 198, 64) else Color.rgb(248, 228, 128)
                canvas.drawOval(RectF(cx - 2.5f * s, cy - 25f * s - bob, cx + 2.5f * s, cy - 20f * s - bob), fillPaint)
            }

            // Weapon / shield detail
            val dir = if (u.facingRight) 1f else -1f
            when (u.type) {
                UnitType.SHIELDMAN -> {
                    fillPaint.color = Color.rgb(240, 202, 84)
                    canvas.drawRoundRect(
                        RectF(cx + dir * 3f * s, cy - 14f * s - bob, cx + dir * 8.5f * s, cy - 3f * s - bob),
                        2f * s, 2f * s, fillPaint
                    )
                }
                UnitType.KNIGHT, UnitType.RAIDER_SWORD, UnitType.RAIDER_WARLORD -> {
                    strokePaint.color = Color.rgb(232, 236, 242)
                    strokePaint.strokeWidth = 2.2f * s
                    canvas.drawLine(cx + dir * 4f * s, cy - 9f * s - bob, cx + dir * 10f * s + swing, cy - 19f * s - bob, strokePaint)
                }
                UnitType.ARCHER, UnitType.RAIDER_ARCHER -> {
                    strokePaint.color = Color.rgb(122, 82, 42)
                    strokePaint.strokeWidth = 1.9f * s
                    canvas.drawArc(
                        RectF(cx + dir * 2f * s - 4f * s, cy - 16f * s - bob, cx + dir * 6f * s + 4f * s, cy - 4f * s - bob),
                        if (u.facingRight) -70f else 110f, 140f, false, strokePaint
                    )
                }
                UnitType.PEASANT -> if (u.carrying) {
                    fillPaint.color = Color.rgb(225, 180, 92)
                    canvas.drawCircle(cx + dir * 4.5f * s, cy - 11f * s - bob, 3.0f * s, fillPaint)
                }
                else -> Unit
            }
        }

        // HP bar if injured or Boss
        if (u.hp < u.maxHp || isBoss) {
            val bw = (if (isBoss) 28f else 16f) * scale
            val by = cy - (if (isBoss) 36f else 26f) * scale - bob
            val frac = (u.hp.toFloat() / u.maxHp.toFloat()).coerceIn(0f, 1f)
            fillPaint.color = Color.argb(185, 18, 12, 8)
            canvas.drawRect(cx - bw * 0.5f, by, cx + bw * 0.5f, by + 3f * scale, fillPaint)
            fillPaint.color = if (u.faction == Faction.CRUSADER) Color.rgb(74, 212, 126) else Color.rgb(235, 74, 68)
            canvas.drawRect(cx - bw * 0.5f, by, cx - bw * 0.5f + bw * frac, by + 3f * scale, fillPaint)
        }
    }

    private fun drawPalmTree(canvas: Canvas, cx: Float, cy: Float, scale: Float, phase: Float) {
        val sway = sin(phase * 1.4f) * 3.0f * scale
        // Trunk
        strokePaint.color = Color.rgb(122, 82, 42)
        strokePaint.strokeWidth = 4.2f * scale
        canvas.drawLine(cx, cy, cx + sway, cy - 26f * scale, strokePaint)
        // Lush palm fronds
        fillPaint.color = Color.rgb(66, 134, 58)
        for (i in 0 until 5) {
            val ang = (i * 72f + sway * 2f) * (PI / 180.0)
            val fx = cx + sway + (cos(ang) * 14f * scale).toFloat()
            val fy = cy - 26f * scale + (sin(ang) * 7f * scale).toFloat()
            canvas.drawLine(cx + sway, cy - 26f * scale, fx, fy, strokePaint.apply {
                color = if (i % 2 == 0) Color.rgb(72, 148, 62) else Color.rgb(54, 118, 48)
                strokeWidth = 3.2f * scale
            })
        }
    }

    private fun drawRockCrag(canvas: Canvas, cx: Float, cy: Float, scale: Float) {
        drawIsoBox(canvas, cx - 5f * scale, cy + 2f * scale, 18f * scale, 9f * scale, 14f * scale, Color.rgb(176, 158, 134), Color.rgb(138, 122, 102), Color.rgb(104, 92, 78))
        drawIsoBox(canvas, cx + 6f * scale, cy - 2f * scale, 14f * scale, 7f * scale, 22f * scale, Color.rgb(192, 174, 148), Color.rgb(148, 132, 112), Color.rgb(112, 98, 84))
    }

    private fun drawBanner(canvas: Canvas, x: Float, baseY: Float, poleH: Float, scale: Float, time: Float, color: Int) {
        strokePaint.color = Color.rgb(108, 76, 42)
        strokePaint.strokeWidth = 2.0f * scale
        canvas.drawLine(x, baseY, x, baseY - poleH, strokePaint)
        val wave = sin(time * 5.2f) * 3.0f * scale
        val flag = Path().apply {
            moveTo(x, baseY - poleH)
            lineTo(x + 15f * scale, baseY - poleH + 3.5f * scale + wave)
            lineTo(x + 11f * scale, baseY - poleH + 8f * scale + wave * 0.7f)
            lineTo(x, baseY - poleH + 10f * scale)
            close()
        }
        fillPaint.color = color
        canvas.drawPath(flag, fillPaint)
    }

    private fun drawBattlements(canvas: Canvas, cx: Float, topY: Float, w: Float, h: Float, scale: Float, color: Int) {
        val bw = 5f * scale
        val bh = 4.5f * scale
        fillPaint.color = color
        canvas.drawRect(cx - w * 0.42f, topY - bh, cx - w * 0.42f + bw, topY, fillPaint)
        canvas.drawRect(cx - bw * 0.5f, topY - bh + h * 0.35f, cx + bw * 0.5f, topY + h * 0.35f, fillPaint)
        canvas.drawRect(cx + w * 0.42f - bw, topY - bh, cx + w * 0.42f, topY, fillPaint)
        canvas.drawRect(cx - bw * 0.5f, topY - bh - h * 0.35f, cx + bw * 0.5f, topY - h * 0.35f, fillPaint)
    }

    private fun drawDiamond(canvas: Canvas, cx: Float, cy: Float, w: Float, h: Float, fillColor: Int, borderColor: Int) {
        val path = Path().apply {
            moveTo(cx, cy - h * 0.5f)
            lineTo(cx + w * 0.5f, cy)
            lineTo(cx, cy + h * 0.5f)
            lineTo(cx - w * 0.5f, cy)
            close()
        }
        fillPaint.color = fillColor
        canvas.drawPath(path, fillPaint)
        strokePaint.color = borderColor
        strokePaint.strokeWidth = 1.1f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawIsoBox(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        depth: Float,
        topColor: Int,
        leftColor: Int,
        rightColor: Int
    ) {
        val hw = w * 0.5f
        val hh = h * 0.5f

        val leftFace = Path().apply {
            moveTo(cx - hw, cy)
            lineTo(cx, cy + hh)
            lineTo(cx, cy + hh - depth)
            lineTo(cx - hw, cy - depth)
            close()
        }
        fillPaint.color = leftColor
        canvas.drawPath(leftFace, fillPaint)

        val rightFace = Path().apply {
            moveTo(cx, cy + hh)
            lineTo(cx + hw, cy)
            lineTo(cx + hw, cy - depth)
            lineTo(cx, cy + hh - depth)
            close()
        }
        fillPaint.color = rightColor
        canvas.drawPath(rightFace, fillPaint)

        val topFace = Path().apply {
            moveTo(cx, cy - hh - depth)
            lineTo(cx + hw, cy - depth)
            lineTo(cx, cy + hh - depth)
            lineTo(cx - hw, cy - depth)
            close()
        }
        fillPaint.color = topColor
        canvas.drawPath(topFace, fillPaint)

        strokePaint.color = Color.argb(68, 42, 26, 12)
        strokePaint.strokeWidth = 1.0f
        canvas.drawPath(topFace, strokePaint)
    }
}
