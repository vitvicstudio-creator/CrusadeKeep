package com.example.game

import java.util.UUID

const val GRID_SIZE = 16
const val KEEP_X = 7
const val KEEP_Y = 7

enum class TileTerrain {
    SAND,
    SAND_DUNES,
    OASIS,
    PALMS,
    ROCK_CRAG
}

enum class Faction {
    CRUSADER,
    RAIDER
}

enum class BuildingType(
    val label: String,
    val shortDesc: String,
    val costGold: Int,
    val costWood: Int,
    val costStone: Int,
    val maxHp: Int,
    val blocksMovement: Boolean,
    val isConstructible: Boolean = true
) {
    KEEP(
        label = "Benteng Utama",
        shortDesc = "Jantung kerajaanmu",
        costGold = 0, costWood = 0, costStone = 0,
        maxHp = 850,
        blocksMovement = true,
        isConstructible = false
    ),
    HOVEL(
        label = "Rumah",
        shortDesc = "+5 Warga & pajak",
        costGold = 25, costWood = 20, costStone = 0,
        maxHp = 120,
        blocksMovement = false
    ),
    WOODCUTTER(
        label = "Penebang",
        shortDesc = "+Kayu otomatis",
        costGold = 20, costWood = 10, costStone = 0,
        maxHp = 110,
        blocksMovement = false
    ),
    QUARRY(
        label = "Tambang",
        shortDesc = "+Batu otomatis",
        costGold = 30, costWood = 25, costStone = 0,
        maxHp = 140,
        blocksMovement = false
    ),
    FARM(
        label = "Ladang",
        shortDesc = "+Makanan otomatis",
        costGold = 25, costWood = 20, costStone = 0,
        maxHp = 100,
        blocksMovement = false
    ),
    WALL(
        label = "Tembok",
        shortDesc = "Penahan serbuan",
        costGold = 0, costWood = 0, costStone = 18,
        maxHp = 320,
        blocksMovement = true
    ),
    TOWER(
        label = "Menara",
        shortDesc = "Pemanah otomatis",
        costGold = 35, costWood = 15, costStone = 35,
        maxHp = 300,
        blocksMovement = true
    ),
    BARRACKS(
        label = "Barak",
        shortDesc = "Latih pasukan kuat",
        costGold = 60, costWood = 30, costStone = 25,
        maxHp = 220,
        blocksMovement = false
    ),
    MARKET(
        label = "Pasar",
        shortDesc = "Tukar & bonus emas",
        costGold = 45, costWood = 25, costStone = 10,
        maxHp = 150,
        blocksMovement = false
    )
}

enum class UnitType(
    val label: String,
    val costGold: Int,
    val costFood: Int,
    val costWood: Int,
    val maxHp: Int,
    val damage: Int,
    val range: Float,
    val speed: Float,
    val attackCooldown: Float,
    val splashRadius: Float = 0f,
    val popCost: Int = 1,
    val isRanged: Boolean = false
) {
    PEASANT(
        label = "Warga",
        costGold = 0, costFood = 0, costWood = 0,
        maxHp = 40, damage = 0, range = 0.5f, speed = 1.55f, attackCooldown = 1f, popCost = 0
    ),
    ARCHER(
        label = "Pemanah",
        costGold = 22, costFood = 6, costWood = 8,
        maxHp = 65, damage = 14, range = 4.6f, speed = 1.75f, attackCooldown = 1.15f, isRanged = true
    ),
    SHIELDMAN(
        label = "Perisai",
        costGold = 28, costFood = 8, costWood = 0,
        maxHp = 175, damage = 13, range = 0.85f, speed = 1.45f, attackCooldown = 1.0f
    ),
    KNIGHT(
        label = "Ksatria",
        costGold = 52, costFood = 14, costWood = 0,
        maxHp = 230, damage = 30, range = 0.92f, speed = 2.05f, attackCooldown = 0.85f
    ),
    CATAPULT(
        label = "Ketapel",
        costGold = 85, costFood = 0, costWood = 45,
        maxHp = 180, damage = 48, range = 5.8f, speed = 0.82f, attackCooldown = 2.9f, splashRadius = 1.55f, popCost = 2, isRanged = true
    ),
    RAIDER_SWORD(
        label = "Penyerbu",
        costGold = 0, costFood = 0, costWood = 0,
        maxHp = 95, damage = 12, range = 0.85f, speed = 1.55f, attackCooldown = 1.05f
    ),
    RAIDER_ARCHER(
        label = "Pemanah Gurun",
        costGold = 0, costFood = 0, costWood = 0,
        maxHp = 60, damage = 10, range = 4.2f, speed = 1.65f, attackCooldown = 1.35f, isRanged = true
    ),
    RAIDER_RAM(
        label = "Pendobrak",
        costGold = 0, costFood = 0, costWood = 0,
        maxHp = 240, damage = 28, range = 0.9f, speed = 1.05f, attackCooldown = 1.45f
    ),
    RAIDER_WARLORD(
        label = "Panglima Besi",
        costGold = 0, costFood = 0, costWood = 0,
        maxHp = 560, damage = 42, range = 1.05f, speed = 1.25f, attackCooldown = 0.95f
    )
}

enum class DockTab {
    BUILD,
    ARMY,
    MARKET
}

enum class GamePhase {
    TITLE,
    PREP,
    SIEGE,
    VICTORY_BANNER,
    DEFEAT
}

data class Resources(
    val gold: Int = 180,
    val wood: Int = 120,
    val stone: Int = 110,
    val food: Int = 90
) {
    fun canAfford(goldCost: Int = 0, woodCost: Int = 0, stoneCost: Int = 0, foodCost: Int = 0): Boolean =
        gold >= goldCost && wood >= woodCost && stone >= stoneCost && food >= foodCost

    fun spend(goldCost: Int = 0, woodCost: Int = 0, stoneCost: Int = 0, foodCost: Int = 0): Resources =
        copy(
            gold = (gold - goldCost).coerceAtLeast(0),
            wood = (wood - woodCost).coerceAtLeast(0),
            stone = (stone - stoneCost).coerceAtLeast(0),
            food = (food - foodCost).coerceAtLeast(0)
        )
}

data class Building(
    val id: String = UUID.randomUUID().toString(),
    val type: BuildingType,
    val gx: Int,
    val gy: Int,
    val level: Int = 1,
    val hp: Int = type.maxHp,
    val maxHp: Int = type.maxHp,
    val prodTimer: Float = 0f,
    val attackTimer: Float = 0f,
    val hitFlash: Float = 0f
)

data class UnitEntity(
    val id: String = UUID.randomUUID().toString(),
    val type: UnitType,
    val faction: Faction,
    val x: Float,
    val y: Float,
    val hp: Int = type.maxHp,
    val maxHp: Int = type.maxHp,
    val attackTimer: Float = 0f,
    val animPhase: Float = 0f,
    val facingRight: Boolean = true,
    val hitFlash: Float = 0f,
    val attackAnim: Float = 0f,
    // Optional hauling state for villagers
    val homeBuildingId: String? = null,
    val carrying: Boolean = false
)

enum class ProjectileKind {
    ARROW,
    BOULDER
}

data class Projectile(
    val id: String = UUID.randomUUID().toString(),
    val kind: ProjectileKind,
    val faction: Faction,
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    val progress: Float = 0f,
    val speed: Float = 2.4f,
    val damage: Int = 12,
    val splashRadius: Float = 0f
)

data class Particle(
    val x: Float,
    val y: Float,
    val z: Float,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    val life: Float,
    val maxLife: Float,
    val colorArgb: Int,
    val size: Float
)

data class FloatingText(
    val text: String,
    val x: Float,
    val y: Float,
    val z: Float = 1.1f,
    val life: Float = 1.15f,
    val maxLife: Float = 1.15f,
    val colorArgb: Int
)

data class GameState(
    val phase: GamePhase = GamePhase.TITLE,
    val terrain: List<TileTerrain> = emptyList(),
    val resources: Resources = Resources(),
    val buildings: List<Building> = emptyList(),
    val units: List<UnitEntity> = emptyList(),
    val projectiles: List<Projectile> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val wave: Int = 1,
    val bestWave: Int = 1,
    val enemiesRemainingToSpawn: Int = 0,
    val spawnQueue: List<UnitType> = emptyList(),
    val spawnTimer: Float = 0f,
    val prepTimerSec: Float = 35f,
    val victoryTimerSec: Float = 0f,
    val lastWaveRewardGold: Int = 0,
    val totalKills: Int = 0,
    val elapsedTime: Float = 0f,
    val screenShake: Float = 0f,
    val dockTab: DockTab = DockTab.BUILD,
    val selectedBuildType: BuildingType? = null,
    val selectedBuildingId: String? = null,
    val gameSpeed: Int = 1,
    val isPaused: Boolean = false,
    val soundEnabled: Boolean = true,
    val hasSavedGame: Boolean = false,
    val statusNotice: String? = null
) {
    fun terrainAt(gx: Int, gy: Int): TileTerrain {
        if (gx !in 0 until GRID_SIZE || gy !in 0 until GRID_SIZE) return TileTerrain.SAND
        return terrain.getOrElse(gy * GRID_SIZE + gx) { TileTerrain.SAND }
    }

    fun buildingAt(gx: Int, gy: Int): Building? = buildings.firstOrNull { it.gx == gx && it.gy == gy }

    val populationCap: Int
        get() = 8 + buildings.filter { it.type == BuildingType.HOVEL }.sumOf { 5 * it.level }

    val populationUsed: Int
        get() = units.filter { it.faction == Faction.CRUSADER && it.type != UnitType.PEASANT }
            .sumOf { it.type.popCost }

    val hasBarracks: Boolean
        get() = buildings.any { it.type == BuildingType.BARRACKS }

    val hasMarket: Boolean
        get() = buildings.any { it.type == BuildingType.MARKET }

    val keep: Building?
        get() = buildings.firstOrNull { it.type == BuildingType.KEEP }

    val activeEnemiesCount: Int
        get() = units.count { it.faction == Faction.RAIDER } + spawnQueue.size

    val selectedBuilding: Building?
        get() = buildings.firstOrNull { it.id == selectedBuildingId }
}

fun upgradeCostGold(b: Building): Int = 30 * b.level + b.type.costGold / 2
fun upgradeCostWood(b: Building): Int = 20 * b.level + b.type.costWood / 2
fun upgradeCostStone(b: Building): Int = 20 * b.level + b.type.costStone / 2

fun repairCostStone(b: Building): Int {
    val missing = (b.maxHp - b.hp).coerceAtLeast(0)
    return ((missing / 22) + 4).coerceAtLeast(5)
}
