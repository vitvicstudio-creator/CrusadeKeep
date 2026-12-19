package com.example.game

import android.graphics.Color
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Pure simulation engine for CrusadeKeep: handles map generation, economy ticks,
 * villager hauling, unit AI steering, siege combat, projectiles, particles, and wave pacing.
 */
object GameEngine {

    fun createNewGame(bestWave: Int = 1, startOnTitle: Boolean = false, hasSavedGame: Boolean = false): GameState {
        val terrain = generateDesertTerrain()
        val keep = Building(type = BuildingType.KEEP, gx = KEEP_X, gy = KEEP_Y, level = 1)
        val hovel = Building(type = BuildingType.HOVEL, gx = KEEP_X - 2, gy = KEEP_Y + 1)
        val woodcutter = Building(type = BuildingType.WOODCUTTER, gx = KEEP_X - 3, gy = KEEP_Y - 1)
        val farm = Building(type = BuildingType.FARM, gx = KEEP_X + 2, gy = KEEP_Y + 2)
        val tower1 = Building(type = BuildingType.TOWER, gx = KEEP_X + 2, gy = KEEP_Y - 2)
        val tower2 = Building(type = BuildingType.TOWER, gx = KEEP_X - 2, gy = KEEP_Y - 2)
        val wall1 = Building(type = BuildingType.WALL, gx = KEEP_X - 1, gy = KEEP_Y - 2)
        val wall2 = Building(type = BuildingType.WALL, gx = KEEP_X, gy = KEEP_Y - 2)
        val wall3 = Building(type = BuildingType.WALL, gx = KEEP_X + 1, gy = KEEP_Y - 2)
        val wall4 = Building(type = BuildingType.WALL, gx = KEEP_X + 2, gy = KEEP_Y - 1)
        val wall5 = Building(type = BuildingType.WALL, gx = KEEP_X - 2, gy = KEEP_Y - 1)

        val buildings = listOf(keep, hovel, woodcutter, farm, tower1, tower2, wall1, wall2, wall3, wall4, wall5)

        val units = listOf(
            UnitEntity(type = UnitType.PEASANT, faction = Faction.CRUSADER, x = woodcutter.gx.toFloat(), y = woodcutter.gy.toFloat(), homeBuildingId = woodcutter.id),
            UnitEntity(type = UnitType.PEASANT, faction = Faction.CRUSADER, x = farm.gx.toFloat(), y = farm.gy.toFloat(), homeBuildingId = farm.id),
            UnitEntity(type = UnitType.ARCHER, faction = Faction.CRUSADER, x = KEEP_X + 1.2f, y = KEEP_Y - 0.8f),
            UnitEntity(type = UnitType.ARCHER, faction = Faction.CRUSADER, x = KEEP_X - 1.1f, y = KEEP_Y - 0.8f),
            UnitEntity(type = UnitType.SHIELDMAN, faction = Faction.CRUSADER, x = KEEP_X - 0.4f, y = KEEP_Y + 1.6f),
            UnitEntity(type = UnitType.SHIELDMAN, faction = Faction.CRUSADER, x = KEEP_X + 0.6f, y = KEEP_Y + 1.6f),
            UnitEntity(type = UnitType.KNIGHT, faction = Faction.CRUSADER, x = KEEP_X + 0.1f, y = KEEP_Y + 2.3f)
        )

        return GameState(
            phase = if (startOnTitle) GamePhase.TITLE else GamePhase.PREP,
            terrain = terrain,
            resources = Resources(gold = 220, wood = 140, stone = 120, food = 100),
            buildings = buildings,
            units = units,
            wave = 1,
            bestWave = bestWave.coerceAtLeast(1),
            prepTimerSec = 38f,
            hasSavedGame = hasSavedGame
        )
    }

    private fun generateDesertTerrain(): List<TileTerrain> {
        val list = MutableList(GRID_SIZE * GRID_SIZE) { i ->
            val gx = i % GRID_SIZE
            val gy = i / GRID_SIZE
            if ((gx * 7 + gy * 13) % 5 == 0) TileTerrain.SAND_DUNES else TileTerrain.SAND
        }

        // Scenic oasis south-east of castle (boosts farms nearby)
        val oasisTiles = listOf(10 to 10, 11 to 10, 10 to 11, 11 to 11, 12 to 10)
        oasisTiles.forEach { (x, y) -> list[y * GRID_SIZE + x] = TileTerrain.OASIS }

        // Lush palm groves near west & oasis edges (boosts woodcutters)
        val palmTiles = listOf(
            3 to 5, 3 to 6, 4 to 5, 2 to 7, 3 to 7,
            9 to 11, 12 to 11, 11 to 9, 10 to 12,
            4 to 11, 5 to 12, 12 to 5, 13 to 5
        )
        palmTiles.forEach { (x, y) -> list[y * GRID_SIZE + x] = TileTerrain.PALMS }

        // Sandstone rock crags north-east & south-west (boosts quarries)
        val rockTiles = listOf(
            11 to 3, 12 to 3, 12 to 4, 13 to 4,
            2 to 11, 2 to 12, 3 to 12
        )
        rockTiles.forEach { (x, y) -> list[y * GRID_SIZE + x] = TileTerrain.ROCK_CRAG }

        return list
    }

    fun canPlaceBuilding(state: GameState, type: BuildingType, gx: Int, gy: Int): Boolean {
        if (!type.isConstructible) return false
        if (gx !in 1 until GRID_SIZE - 1 || gy !in 1 until GRID_SIZE - 1) return false
        val t = state.terrainAt(gx, gy)
        if (t == TileTerrain.OASIS || t == TileTerrain.ROCK_CRAG || t == TileTerrain.PALMS) return false
        if (state.buildingAt(gx, gy) != null) return false
        return state.resources.canAfford(type.costGold, type.costWood, type.costStone)
    }

    fun hasTerrainBonus(state: GameState, type: BuildingType, gx: Int, gy: Int): Boolean {
        val targetTerrain = when (type) {
            BuildingType.WOODCUTTER -> TileTerrain.PALMS
            BuildingType.QUARRY -> TileTerrain.ROCK_CRAG
            BuildingType.FARM -> TileTerrain.OASIS
            else -> return false
        }
        for (dy in -2..2) {
            for (dx in -2..2) {
                if (state.terrainAt(gx + dx, gy + dy) == targetTerrain) return true
            }
        }
        return false
    }

    fun placeBuilding(state: GameState, type: BuildingType, gx: Int, gy: Int, sound: SoundFx): GameState {
        if (!canPlaceBuilding(state, type, gx, gy)) {
            return state.copy(statusNotice = "Petak tidak tersedia atau sumber daya kurang.")
        }
        val b = Building(type = type, gx = gx, gy = gy)
        val newUnits = state.units.toMutableList()
        if (type == BuildingType.WOODCUTTER || type == BuildingType.QUARRY || type == BuildingType.FARM) {
            newUnits.add(
                UnitEntity(
                    type = UnitType.PEASANT,
                    faction = Faction.CRUSADER,
                    x = KEEP_X.toFloat(),
                    y = KEEP_Y + 0.9f,
                    homeBuildingId = b.id
                )
            )
        }
        val bonus = hasTerrainBonus(state, type, gx, gy)
        val dust = spawnBurst(gx.toFloat(), gy.toFloat(), Color.rgb(224, 198, 148), 10, 0.8f)
        sound.playBuild()
        val noteText = if (bonus) "${type.label} (+50% Bonus!)" else type.label
        return state.copy(
            resources = state.resources.spend(type.costGold, type.costWood, type.costStone),
            buildings = state.buildings + b,
            units = newUnits,
            particles = state.particles + dust,
            floatingTexts = state.floatingTexts + FloatingText(noteText, gx.toFloat(), gy.toFloat(), colorArgb = Color.rgb(255, 224, 128)),
            statusNotice = null
        )
    }

    fun upgradeBuilding(state: GameState, buildingId: String, sound: SoundFx): GameState {
        val b = state.buildings.firstOrNull { it.id == buildingId } ?: return state
        if (b.level >= 3) return state.copy(statusNotice = "Sudah level maksimal (Lv.3).")
        val cg = upgradeCostGold(b)
        val cw = upgradeCostWood(b)
        val cs = upgradeCostStone(b)
        if (!state.resources.canAfford(cg, cw, cs)) {
            return state.copy(statusNotice = "Sumber daya belum cukup untuk upgrade.")
        }
        val upgradedHp = (b.maxHp * 1.45f).toInt()
        val updated = state.buildings.map {
            if (it.id == b.id) it.copy(level = it.level + 1, maxHp = upgradedHp, hp = upgradedHp) else it
        }
        sound.playBuild()
        return state.copy(
            resources = state.resources.spend(cg, cw, cs),
            buildings = updated,
            particles = state.particles + spawnBurst(b.gx.toFloat(), b.gy.toFloat(), Color.rgb(245, 200, 75), 14, 1.0f),
            floatingTexts = state.floatingTexts + FloatingText("Lv.${b.level + 1}!", b.gx.toFloat(), b.gy.toFloat(), colorArgb = Color.rgb(255, 215, 80)),
            statusNotice = null
        )
    }

    fun repairBuilding(state: GameState, buildingId: String, sound: SoundFx): GameState {
        val b = state.buildings.firstOrNull { it.id == buildingId } ?: return state
        if (b.hp >= b.maxHp) return state
        val cost = repairCostStone(b)
        if (!state.resources.canAfford(stoneCost = cost)) {
            return state.copy(statusNotice = "Butuh $cost Batu untuk memperbaiki.")
        }
        sound.playBuild()
        return state.copy(
            resources = state.resources.spend(stoneCost = cost),
            buildings = state.buildings.map { if (it.id == b.id) it.copy(hp = it.maxHp) else it },
            particles = state.particles + spawnBurst(b.gx.toFloat(), b.gy.toFloat(), Color.rgb(120, 225, 165), 10, 0.7f),
            floatingTexts = state.floatingTexts + FloatingText("Pulih!", b.gx.toFloat(), b.gy.toFloat(), colorArgb = Color.rgb(110, 235, 160)),
            statusNotice = null
        )
    }

    fun demolishBuilding(state: GameState, buildingId: String): GameState {
        val b = state.buildings.firstOrNull { it.id == buildingId } ?: return state
        if (b.type == BuildingType.KEEP) return state
        val refundGold = b.type.costGold / 2
        val refundWood = b.type.costWood / 2
        val refundStone = b.type.costStone / 2
        return state.copy(
            resources = state.resources.copy(
                gold = state.resources.gold + refundGold,
                wood = state.resources.wood + refundWood,
                stone = state.resources.stone + refundStone
            ),
            buildings = state.buildings.filterNot { it.id == b.id },
            units = state.units.filterNot { it.homeBuildingId == b.id },
            selectedBuildingId = null,
            particles = state.particles + spawnBurst(b.gx.toFloat(), b.gy.toFloat(), Color.rgb(190, 165, 125), 10, 0.8f)
        )
    }

    fun recruitUnit(state: GameState, type: UnitType, sound: SoundFx): GameState {
        if ((type == UnitType.KNIGHT || type == UnitType.CATAPULT) && !state.hasBarracks) {
            return state.copy(statusNotice = "Bangun Barak dulu untuk melatih ${type.label}.")
        }
        if (state.populationUsed + type.popCost > state.populationCap) {
            return state.copy(statusNotice = "Kapasitas penuh! Bangun Rumah untuk +5 warga.")
        }
        if (!state.resources.canAfford(type.costGold, type.costWood, 0, type.costFood)) {
            return state.copy(statusNotice = "Sumber daya belum cukup untuk melatih ${type.label}.")
        }
        val spawnAnchor = state.buildings.firstOrNull { it.type == BuildingType.BARRACKS } ?: state.keep
        val sx = (spawnAnchor?.gx ?: KEEP_X) + (Random.nextFloat() - 0.5f) * 1.4f
        val sy = (spawnAnchor?.gy ?: KEEP_Y) + 1.15f + Random.nextFloat() * 0.8f
        val unit = UnitEntity(
            type = type,
            faction = Faction.CRUSADER,
            x = sx.coerceIn(1f, GRID_SIZE - 2f),
            y = sy.coerceIn(1f, GRID_SIZE - 2f)
        )
        sound.playBuild()
        return state.copy(
            resources = state.resources.spend(type.costGold, type.costWood, 0, type.costFood),
            units = state.units + unit,
            particles = state.particles + spawnBurst(unit.x, unit.y, Color.rgb(70, 155, 255), 8, 0.6f),
            floatingTexts = state.floatingTexts + FloatingText("+${type.label}", unit.x, unit.y, colorArgb = Color.rgb(155, 210, 255)),
            statusNotice = null
        )
    }

    fun tradeMarket(state: GameState, resourceKey: String, selling: Boolean, sound: SoundFx): GameState {
        if (!state.hasMarket) {
            return state.copy(statusNotice = "Bangun Pasar terlebih dahulu untuk berdagang.")
        }
        val amount = 25
        val r = state.resources
        val updated = when (resourceKey) {
            "wood" -> if (selling) {
                if (r.wood < amount) return state.copy(statusNotice = "Kayu tidak cukup.")
                r.copy(wood = r.wood - amount, gold = r.gold + 20)
            } else {
                if (r.gold < 26) return state.copy(statusNotice = "Emas tidak cukup.")
                r.copy(gold = r.gold - 26, wood = r.wood + amount)
            }
            "stone" -> if (selling) {
                if (r.stone < amount) return state.copy(statusNotice = "Batu tidak cukup.")
                r.copy(stone = r.stone - amount, gold = r.gold + 28)
            } else {
                if (r.gold < 34) return state.copy(statusNotice = "Emas tidak cukup.")
                r.copy(gold = r.gold - 34, stone = r.stone + amount)
            }
            "food" -> if (selling) {
                if (r.food < amount) return state.copy(statusNotice = "Makanan tidak cukup.")
                r.copy(food = r.food - amount, gold = r.gold + 18)
            } else {
                if (r.gold < 22) return state.copy(statusNotice = "Emas tidak cukup.")
                r.copy(gold = r.gold - 22, food = r.food + amount)
            }
            else -> return state
        }
        sound.playBuild()
        return state.copy(resources = updated, statusNotice = null)
    }

    fun triggerNextWave(state: GameState, earlyBonus: Boolean, sound: SoundFx): GameState {
        if (state.phase != GamePhase.PREP && state.phase != GamePhase.VICTORY_BANNER) return state
        val wave = state.wave
        val queue = buildWaveQueue(wave)
        val bonusGold = if (earlyBonus && state.phase == GamePhase.PREP) (state.prepTimerSec * 0.8f).toInt().coerceIn(5, 30) else 0
        sound.playHorn()
        return state.copy(
            phase = GamePhase.SIEGE,
            resources = state.resources.copy(gold = state.resources.gold + bonusGold),
            spawnQueue = queue,
            enemiesRemainingToSpawn = queue.size,
            spawnTimer = 0.4f,
            floatingTexts = if (bonusGold > 0) {
                state.floatingTexts + FloatingText("+$bonusGold Emas!", KEEP_X.toFloat(), KEEP_Y.toFloat() - 0.5f, colorArgb = Color.rgb(255, 220, 90))
            } else state.floatingTexts,
            statusNotice = null
        )
    }

    private fun buildWaveQueue(wave: Int): List<UnitType> {
        val list = mutableListOf<UnitType>()
        val swords = 2 + wave * 2
        val archers = 1 + wave
        val rams = if (wave >= 2) wave / 2 else 0
        val bosses = if (wave % 3 == 0) wave / 3 else 0
        repeat(swords) { list.add(UnitType.RAIDER_SWORD) }
        repeat(archers) { list.add(UnitType.RAIDER_ARCHER) }
        repeat(rams) { list.add(UnitType.RAIDER_RAM) }
        repeat(bosses) { list.add(UnitType.RAIDER_WARLORD) }
        list.shuffle()
        return list
    }

    fun step(state: GameState, rawDt: Float, sound: SoundFx): GameState {
        val dt = rawDt.coerceIn(0f, 0.05f)
        if (dt <= 0f || state.isPaused || state.phase == GamePhase.DEFEAT) return state

        val elapsed = state.elapsedTime + dt
        val shake = max(0f, state.screenShake - dt * 2.8f)

        // Title screen: gentle living castle preview
        if (state.phase == GamePhase.TITLE) {
            val animatedUnits = state.units.map { u ->
                if (u.type == UnitType.PEASANT) {
                    stepPeasant(u, state, dt)
                } else {
                    u.copy(animPhase = u.animPhase + dt * 3f)
                }
            }
            return state.copy(elapsedTime = elapsed, units = animatedUnits)
        }

        var resources = state.resources
        var phase = state.phase
        var wave = state.wave
        var bestWave = state.bestWave
        var prepTimer = state.prepTimerSec
        var victoryTimer = state.victoryTimerSec
        var lastReward = state.lastWaveRewardGold
        var totalKills = state.totalKills
        val floatingTexts = state.floatingTexts.mapNotNull { ft ->
            val nl = ft.life - dt
            if (nl <= 0f) null else ft.copy(life = nl, z = ft.z + dt * 0.55f)
        }.toMutableList()
        val particles = state.particles.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) null else p.copy(
                x = p.x + p.vx * dt,
                y = p.y + p.vy * dt,
                z = (p.z + p.vz * dt).coerceAtLeast(0f),
                vz = p.vz - 2.6f * dt,
                life = nl
            )
        }.toMutableList()
        var nextShake = shake

        // 1. Update buildings (production + archer tower firing)
        val buildings = state.buildings.map { b ->
            b.copy(
                hitFlash = max(0f, b.hitFlash - dt * 4f),
                prodTimer = b.prodTimer + dt,
                attackTimer = max(0f, b.attackTimer - dt)
            )
        }.toMutableList()

        for (i in buildings.indices) {
            val b = buildings[i]
            val interval = when (b.type) {
                BuildingType.WOODCUTTER -> 4.2f / (1f + (b.level - 1) * 0.35f)
                BuildingType.QUARRY -> 5.0f / (1f + (b.level - 1) * 0.35f)
                BuildingType.FARM -> 4.5f / (1f + (b.level - 1) * 0.35f)
                BuildingType.HOVEL -> 6.0f
                BuildingType.MARKET -> 5.5f
                BuildingType.KEEP -> 7.0f
                else -> 999f
            }
            if (b.prodTimer >= interval) {
                val bonusMult = if (hasTerrainBonus(state, b.type, b.gx, b.gy)) 1.5f else 1f
                when (b.type) {
                    BuildingType.WOODCUTTER -> {
                        val gain = (7 * b.level * bonusMult).toInt()
                        resources = resources.copy(wood = resources.wood + gain)
                        floatingTexts.add(FloatingText("+$gain Kayu", b.gx.toFloat(), b.gy.toFloat(), colorArgb = Color.rgb(225, 165, 96)))
                    }
                    BuildingType.QUARRY -> {
                        val gain = (6 * b.level * bonusMult).toInt()
                        resources = resources.copy(stone = resources.stone + gain)
                        floatingTexts.add(FloatingText("+$gain Batu", b.gx.toFloat(), b.gy.toFloat(), colorArgb = Color.rgb(208, 214, 224)))
                    }
                    BuildingType.FARM -> {
                        val gain = (8 * b.level * bonusMult).toInt()
                        resources = resources.copy(food = resources.food + gain)
                        floatingTexts.add(FloatingText("+$gain Gandum", b.gx.toFloat(), b.gy.toFloat(), colorArgb = Color.rgb(245, 212, 92)))
                    }
                    BuildingType.HOVEL -> {
                        val gain = 5 * b.level
                        resources = resources.copy(gold = resources.gold + gain)
                    }
                    BuildingType.MARKET -> {
                        val gain = 10 * b.level
                        resources = resources.copy(gold = resources.gold + gain)
                        floatingTexts.add(FloatingText("+$gain Emas", b.gx.toFloat(), b.gy.toFloat(), colorArgb = Color.rgb(255, 216, 86)))
                    }
                    BuildingType.KEEP -> {
                        val gain = 8 * b.level
                        resources = resources.copy(gold = resources.gold + gain)
                    }
                    else -> Unit
                }
                buildings[i] = b.copy(prodTimer = 0f)
            }
        }

        // 2. Spawn enemy siege units
        val spawnQueue = state.spawnQueue.toMutableList()
        var spawnTimer = state.spawnTimer
        val newUnits = state.units.map { u ->
            u.copy(
                attackTimer = max(0f, u.attackTimer - dt),
                hitFlash = max(0f, u.hitFlash - dt * 4f),
                attackAnim = max(0f, u.attackAnim - dt * 4.2f)
            )
        }.toMutableList()

        if (phase == GamePhase.SIEGE && spawnQueue.isNotEmpty()) {
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                val nextType = spawnQueue.removeAt(0)
                val side = Random.nextInt(4)
                val sx: Float
                val sy: Float
                when (side) {
                    0 -> { sx = Random.nextFloat() * (GRID_SIZE - 2) + 1f; sy = 0.6f }
                    1 -> { sx = GRID_SIZE - 0.6f; sy = Random.nextFloat() * (GRID_SIZE - 2) + 1f }
                    2 -> { sx = Random.nextFloat() * (GRID_SIZE - 2) + 1f; sy = GRID_SIZE - 0.6f }
                    else -> { sx = 0.6f; sy = Random.nextFloat() * (GRID_SIZE - 2) + 1f }
                }
                val hpScale = 1f + (wave - 1) * 0.14f
                val maxHp = (nextType.maxHp * hpScale).toInt()
                newUnits.add(
                    UnitEntity(
                        type = nextType,
                        faction = Faction.RAIDER,
                        x = sx,
                        y = sy,
                        hp = maxHp,
                        maxHp = maxHp
                    )
                )
                spawnTimer = max(0.55f, 1.45f - wave * 0.06f)
            }
        }

        // 3. Towers & Keep fire arrows automatically
        val projectiles = state.projectiles.toMutableList()
        for (i in buildings.indices) {
            val b = buildings[i]
            if ((b.type == BuildingType.TOWER || b.type == BuildingType.KEEP) && b.attackTimer <= 0f) {
                val range = if (b.type == BuildingType.TOWER) 5.4f + (b.level - 1) * 0.7f else 4.6f
                val dmg = if (b.type == BuildingType.TOWER) 18 + (b.level - 1) * 7 else 14 + (b.level - 1) * 5
                val target = newUnits.filter { it.faction == Faction.RAIDER && it.hp > 0 }
                    .minByOrNull { hypot(it.x - b.gx, it.y - b.gy) }
                if (target != null && hypot(target.x - b.gx, target.y - b.gy) <= range) {
                    projectiles.add(
                        Projectile(
                            kind = ProjectileKind.ARROW,
                            faction = Faction.CRUSADER,
                            startX = b.gx.toFloat(),
                            startY = b.gy.toFloat(),
                            targetX = target.x,
                            targetY = target.y,
                            speed = 2.9f,
                            damage = dmg
                        )
                    )
                    buildings[i] = b.copy(attackTimer = if (b.type == BuildingType.TOWER) 0.95f else 1.25f)
                    sound.playArrow()
                }
            }
        }

        // 4. Move and attack for all units
        for (idx in newUnits.indices) {
            val u = newUnits[idx]
            if (u.hp <= 0) continue

            if (u.type == UnitType.PEASANT) {
                newUnits[idx] = stepPeasant(u, state.copy(buildings = buildings), dt)
                continue
            }

            if (u.faction == Faction.CRUSADER) {
                val enemyIdx = findNearestUnitIndex(newUnits, u.x, u.y, Faction.RAIDER)
                if (enemyIdx != null) {
                    val target = newUnits[enemyIdx]
                    val dist = hypot(target.x - u.x, target.y - u.y)
                    val facing = target.x >= u.x
                    if (dist <= u.type.range) {
                        if (u.attackTimer <= 0f) {
                            if (u.type.isRanged) {
                                projectiles.add(
                                    Projectile(
                                        kind = if (u.type == UnitType.CATAPULT) ProjectileKind.BOULDER else ProjectileKind.ARROW,
                                        faction = Faction.CRUSADER,
                                        startX = u.x,
                                        startY = u.y,
                                        targetX = target.x,
                                        targetY = target.y,
                                        speed = if (u.type == UnitType.CATAPULT) 1.35f else 2.8f,
                                        damage = u.type.damage,
                                        splashRadius = u.type.splashRadius
                                    )
                                )
                                sound.playArrow()
                            } else {
                                newUnits[enemyIdx] = target.copy(hp = target.hp - u.type.damage, hitFlash = 1f)
                                particles.addAll(spawnBurst(target.x, target.y, Color.rgb(255, 224, 150), 3, 0.45f))
                                sound.playSword()
                            }
                            newUnits[idx] = u.copy(
                                attackTimer = u.type.attackCooldown,
                                attackAnim = 1f,
                                facingRight = facing
                            )
                        } else {
                            newUnits[idx] = u.copy(facingRight = facing)
                        }
                    } else {
                        val stepDist = u.type.speed * dt
                        val nx = (u.x + ((target.x - u.x) / dist) * stepDist).coerceIn(0.6f, GRID_SIZE - 0.6f)
                        val ny = (u.y + ((target.y - u.y) / dist) * stepDist).coerceIn(0.6f, GRID_SIZE - 0.6f)
                        newUnits[idx] = u.copy(x = nx, y = ny, animPhase = u.animPhase + dt * 7f, facingRight = facing)
                    }
                } else {
                    // Rally gently in front of the keep during peace
                    val guardX = KEEP_X + ((idx % 5) - 2) * 0.9f
                    val guardY = KEEP_Y + 2.0f + ((idx / 5) % 3) * 0.7f
                    val dist = hypot(guardX - u.x, guardY - u.y)
                    if (dist > 0.25f) {
                        val stepDist = min(dist, u.type.speed * 0.85f * dt)
                        newUnits[idx] = u.copy(
                            x = u.x + ((guardX - u.x) / dist) * stepDist,
                            y = u.y + ((guardY - u.y) / dist) * stepDist,
                            animPhase = u.animPhase + dt * 6f,
                            facingRight = guardX >= u.x
                        )
                    }
                }
            } else {
                // Enemy raider AI: prioritize nearby Crusader soldiers, else walls/buildings, else Keep
                val soldierIdx = findNearestUnitIndex(newUnits, u.x, u.y, Faction.CRUSADER, excludePeasants = true)
                val soldierDist = soldierIdx?.let { hypot(newUnits[it].x - u.x, newUnits[it].y - u.y) } ?: Float.MAX_VALUE
                val bldgIdx = findNearestBuildingIndex(buildings, u.x, u.y, u.type == UnitType.RAIDER_RAM)
                val bldgDist = bldgIdx?.let { hypot(buildings[it].gx - u.x, buildings[it].gy - u.y) } ?: Float.MAX_VALUE

                val attackSoldier = soldierIdx != null && soldierDist <= (u.type.range + 1.8f) && soldierDist <= bldgDist + 0.4f
                if (attackSoldier && soldierIdx != null) {
                    val target = newUnits[soldierIdx]
                    val dist = hypot(target.x - u.x, target.y - u.y)
                    val facing = target.x >= u.x
                    if (dist <= u.type.range) {
                        if (u.attackTimer <= 0f) {
                            if (u.type.isRanged) {
                                projectiles.add(
                                    Projectile(
                                        kind = ProjectileKind.ARROW,
                                        faction = Faction.RAIDER,
                                        startX = u.x,
                                        startY = u.y,
                                        targetX = target.x,
                                        targetY = target.y,
                                        speed = 2.6f,
                                        damage = u.type.damage
                                    )
                                )
                            } else {
                                newUnits[soldierIdx] = target.copy(hp = target.hp - u.type.damage, hitFlash = 1f)
                                sound.playSword()
                            }
                            newUnits[idx] = u.copy(attackTimer = u.type.attackCooldown, attackAnim = 1f, facingRight = facing)
                        } else {
                            newUnits[idx] = u.copy(facingRight = facing)
                        }
                    } else {
                        val stepDist = u.type.speed * dt
                        newUnits[idx] = u.copy(
                            x = u.x + ((target.x - u.x) / dist) * stepDist,
                            y = u.y + ((target.y - u.y) / dist) * stepDist,
                            animPhase = u.animPhase + dt * 7f,
                            facingRight = facing
                        )
                    }
                } else if (bldgIdx != null) {
                    val tb = buildings[bldgIdx]
                    val dist = hypot(tb.gx - u.x, tb.gy - u.y)
                    val facing = tb.gx >= u.x
                    val stopRange = if (u.type.isRanged) u.type.range else 0.92f
                    if (dist <= stopRange) {
                        if (u.attackTimer <= 0f) {
                            if (u.type.isRanged) {
                                projectiles.add(
                                    Projectile(
                                        kind = ProjectileKind.ARROW,
                                        faction = Faction.RAIDER,
                                        startX = u.x,
                                        startY = u.y,
                                        targetX = tb.gx.toFloat(),
                                        targetY = tb.gy.toFloat(),
                                        speed = 2.5f,
                                        damage = u.type.damage
                                    )
                                )
                            } else {
                                buildings[bldgIdx] = tb.copy(hp = tb.hp - u.type.damage, hitFlash = 1f)
                                particles.addAll(spawnBurst(tb.gx.toFloat(), tb.gy.toFloat(), Color.rgb(210, 185, 145), 3, 0.5f))
                                if (tb.type == BuildingType.KEEP) nextShake = max(nextShake, 0.3f)
                                sound.playSword()
                            }
                            newUnits[idx] = u.copy(attackTimer = u.type.attackCooldown, attackAnim = 1f, facingRight = facing)
                        } else {
                            newUnits[idx] = u.copy(facingRight = facing)
                        }
                    } else {
                        val stepDist = u.type.speed * dt
                        newUnits[idx] = u.copy(
                            x = u.x + ((tb.gx - u.x) / dist) * stepDist,
                            y = u.y + ((tb.gy - u.y) / dist) * stepDist,
                            animPhase = u.animPhase + dt * 7f,
                            facingRight = facing
                        )
                    }
                }
            }
        }

        // 5. Advance projectiles & apply hits / splash damage
        val survivingProjectiles = mutableListOf<Projectile>()
        for (p in projectiles) {
            val np = p.progress + p.speed * dt
            if (np >= 1f) {
                if (p.kind == ProjectileKind.BOULDER) {
                    nextShake = max(nextShake, 0.55f)
                    particles.addAll(spawnBurst(p.targetX, p.targetY, Color.rgb(255, 140, 48), 14, 1.3f))
                    particles.addAll(spawnBurst(p.targetX, p.targetY, Color.rgb(195, 175, 138), 10, 0.9f))
                    sound.playBoom()
                }
                if (p.splashRadius > 0f) {
                    for (j in newUnits.indices) {
                        val u = newUnits[j]
                        if (u.faction != p.faction && hypot(u.x - p.targetX, u.y - p.targetY) <= p.splashRadius) {
                            newUnits[j] = u.copy(hp = u.hp - p.damage, hitFlash = 1f)
                        }
                    }
                } else {
                    val targetEnemy = if (p.faction == Faction.CRUSADER) Faction.RAIDER else Faction.CRUSADER
                    val hitIdx = findNearestUnitIndex(newUnits, p.targetX, p.targetY, targetEnemy, excludePeasants = true)
                    if (hitIdx != null && hypot(newUnits[hitIdx].x - p.targetX, newUnits[hitIdx].y - p.targetY) <= 0.95f) {
                        newUnits[hitIdx] = newUnits[hitIdx].copy(hp = newUnits[hitIdx].hp - p.damage, hitFlash = 1f)
                    } else if (p.faction == Faction.RAIDER) {
                        val bIdx = findNearestBuildingIndex(buildings, p.targetX, p.targetY, false)
                        if (bIdx != null && hypot(buildings[bIdx].gx - p.targetX, buildings[bIdx].gy - p.targetY) <= 1.0f) {
                            buildings[bIdx] = buildings[bIdx].copy(hp = buildings[bIdx].hp - p.damage, hitFlash = 1f)
                        }
                    }
                }
            } else {
                survivingProjectiles.add(p.copy(progress = np))
            }
        }

        // 6. Clean up defeated units & grant kill gold
        val aliveUnits = mutableListOf<UnitEntity>()
        for (u in newUnits) {
            if (u.hp <= 0) {
                if (u.faction == Faction.RAIDER) {
                    totalKills++
                    val bounty = when (u.type) {
                        UnitType.RAIDER_WARLORD -> 65
                        UnitType.RAIDER_RAM -> 20
                        else -> 8
                    }
                    resources = resources.copy(gold = resources.gold + bounty)
                    floatingTexts.add(FloatingText("+$bounty", u.x, u.y, colorArgb = Color.rgb(255, 224, 96)))
                    particles.addAll(spawnBurst(u.x, u.y, Color.rgb(215, 70, 62), 10, 0.9f))
                } else {
                    particles.addAll(spawnBurst(u.x, u.y, Color.rgb(120, 175, 255), 8, 0.7f))
                }
            } else {
                aliveUnits.add(u)
            }
        }

        // 7. Clean up destroyed buildings & check Keep survival
        val aliveBuildings = buildings.filter { b ->
            if (b.hp <= 0) {
                particles.addAll(spawnBurst(b.gx.toFloat(), b.gy.toFloat(), Color.rgb(200, 175, 130), 18, 1.3f))
                nextShake = max(nextShake, 0.7f)
                sound.playBoom()
                false
            } else true
        }

        val keepAlive = aliveBuildings.any { it.type == BuildingType.KEEP }
        if (!keepAlive) {
            phase = GamePhase.DEFEAT
        } else {
            // 8. Wave phase progression
            when (phase) {
                GamePhase.PREP -> {
                    prepTimer -= dt
                    if (prepTimer <= 0f) {
                        val started = triggerNextWave(
                            state.copy(
                                phase = GamePhase.PREP,
                                wave = wave,
                                prepTimerSec = 0f,
                                resources = resources
                            ),
                            earlyBonus = false,
                            sound = sound
                        )
                        phase = started.phase
                        spawnQueue.clear()
                        spawnQueue.addAll(started.spawnQueue)
                        spawnTimer = started.spawnTimer
                    }
                }
                GamePhase.SIEGE -> {
                    val enemiesAlive = aliveUnits.count { it.faction == Faction.RAIDER }
                    if (spawnQueue.isEmpty() && enemiesAlive == 0) {
                        val reward = 60 + wave * 28
                        resources = resources.copy(
                            gold = resources.gold + reward,
                            wood = resources.wood + 20,
                            stone = resources.stone + 20
                        )
                        lastReward = reward
                        bestWave = max(bestWave, wave + 1)
                        wave += 1
                        phase = GamePhase.VICTORY_BANNER
                        victoryTimer = 4.2f
                        sound.playVictory()
                    }
                }
                GamePhase.VICTORY_BANNER -> {
                    victoryTimer -= dt
                    if (victoryTimer <= 0f) {
                        phase = GamePhase.PREP
                        prepTimer = 36f
                    }
                }
                else -> Unit
            }
        }

        return state.copy(
            phase = phase,
            resources = resources,
            buildings = aliveBuildings,
            units = aliveUnits,
            projectiles = survivingProjectiles,
            particles = particles,
            floatingTexts = floatingTexts,
            wave = wave,
            bestWave = bestWave,
            enemiesRemainingToSpawn = spawnQueue.size,
            spawnQueue = spawnQueue,
            spawnTimer = spawnTimer,
            prepTimerSec = prepTimer.coerceAtLeast(0f),
            victoryTimerSec = victoryTimer.coerceAtLeast(0f),
            lastWaveRewardGold = lastReward,
            totalKills = totalKills,
            elapsedTime = elapsed,
            screenShake = nextShake,
            selectedBuildingId = state.selectedBuildingId?.takeIf { id -> aliveBuildings.any { it.id == id } }
        )
    }

    private fun stepPeasant(u: UnitEntity, state: GameState, dt: Float): UnitEntity {
        val home = state.buildings.firstOrNull { it.id == u.homeBuildingId } ?: return u
        val tx = if (u.carrying) KEEP_X.toFloat() else home.gx.toFloat()
        val ty = if (u.carrying) KEEP_Y + 0.7f else home.gy.toFloat()
        val dist = hypot(tx - u.x, ty - u.y)
        if (dist < 0.35f) {
            return u.copy(carrying = !u.carrying)
        }
        val step = u.type.speed * dt
        return u.copy(
            x = u.x + ((tx - u.x) / dist) * step,
            y = u.y + ((ty - u.y) / dist) * step,
            animPhase = u.animPhase + dt * 6f,
            facingRight = tx >= u.x
        )
    }

    private fun findNearestUnitIndex(
        units: List<UnitEntity>,
        x: Float,
        y: Float,
        targetFaction: Faction,
        excludePeasants: Boolean = false
    ): Int? {
        var bestIdx: Int? = null
        var bestDist = Float.MAX_VALUE
        for (i in units.indices) {
            val u = units[i]
            if (u.hp <= 0 || u.faction != targetFaction) continue
            if (excludePeasants && u.type == UnitType.PEASANT) continue
            val d = hypot(u.x - x, u.y - y)
            if (d < bestDist) {
                bestDist = d
                bestIdx = i
            }
        }
        return bestIdx
    }

    private fun findNearestBuildingIndex(
        buildings: List<Building>,
        x: Float,
        y: Float,
        preferWalls: Boolean
    ): Int? {
        var bestIdx: Int? = null
        var bestScore = Float.MAX_VALUE
        for (i in buildings.indices) {
            val b = buildings[i]
            if (b.hp <= 0) continue
            var d = hypot(b.gx - x, b.gy - y)
            if (b.type == BuildingType.KEEP) d -= 0.4f
            if (preferWalls && (b.type == BuildingType.WALL || b.type == BuildingType.TOWER)) d -= 0.8f
            if (d < bestScore) {
                bestScore = d
                bestIdx = i
            }
        }
        return bestIdx
    }

    private fun spawnBurst(x: Float, y: Float, colorArgb: Int, count: Int, power: Float): List<Particle> =
        List(count) {
            val vx = (Random.nextFloat() - 0.5f) * 2.2f * power
            val vy = (Random.nextFloat() - 0.5f) * 2.2f * power
            val vz = 0.8f + Random.nextFloat() * 1.4f * power
            val life = 0.35f + Random.nextFloat() * 0.4f
            Particle(
                x = x, y = y, z = 0.25f,
                vx = vx, vy = vy, vz = vz,
                life = life, maxLife = life,
                colorArgb = colorArgb,
                size = 2.6f + Random.nextFloat() * 3.8f
            )
        }
}
