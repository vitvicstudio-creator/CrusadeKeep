package com.example.game

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class GameSaveStore(context: Context) {
    private val prefs = context.getSharedPreferences("crusadekeep_save_v1", Context.MODE_PRIVATE)

    fun hasSave(): Boolean = prefs.contains(KEY_SAVE_JSON)

    fun loadBestWave(): Int = prefs.getInt(KEY_BEST_WAVE, 1)

    fun save(state: GameState) {
        if (state.phase == GamePhase.TITLE || state.phase == GamePhase.DEFEAT) return
        try {
            val root = JSONObject()
            root.put("wave", state.wave)
            root.put("bestWave", state.bestWave.coerceAtLeast(state.wave))
            root.put("totalKills", state.totalKills)
            root.put("soundEnabled", state.soundEnabled)

            root.put(
                "resources",
                JSONObject().apply {
                    put("gold", state.resources.gold)
                    put("wood", state.resources.wood)
                    put("stone", state.resources.stone)
                    put("food", state.resources.food)
                }
            )

            val terrainArr = JSONArray()
            state.terrain.forEach { terrainArr.put(it.ordinal) }
            root.put("terrain", terrainArr)

            val buildingsArr = JSONArray()
            state.buildings.forEach { b ->
                buildingsArr.put(
                    JSONObject().apply {
                        put("id", b.id)
                        put("type", b.type.name)
                        put("gx", b.gx)
                        put("gy", b.gy)
                        put("level", b.level)
                        put("hp", b.hp)
                        put("maxHp", b.maxHp)
                    }
                )
            }
            root.put("buildings", buildingsArr)

            val unitsArr = JSONArray()
            state.units.filter { it.faction == Faction.CRUSADER }.forEach { u ->
                unitsArr.put(
                    JSONObject().apply {
                        put("id", u.id)
                        put("type", u.type.name)
                        put("x", u.x.toDouble())
                        put("y", u.y.toDouble())
                        put("hp", u.hp)
                        put("maxHp", u.maxHp)
                        if (u.homeBuildingId != null) put("home", u.homeBuildingId)
                    }
                )
            }
            root.put("units", unitsArr)

            prefs.edit()
                .putString(KEY_SAVE_JSON, root.toString())
                .putInt(KEY_BEST_WAVE, state.bestWave.coerceAtLeast(state.wave))
                .apply()
        } catch (_: Throwable) {
        }
    }

    fun load(): GameState? {
        val raw = prefs.getString(KEY_SAVE_JSON, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val wave = root.optInt("wave", 1).coerceAtLeast(1)
            val bestWave = root.optInt("bestWave", wave).coerceAtLeast(wave)
            val totalKills = root.optInt("totalKills", 0)
            val soundEnabled = root.optBoolean("soundEnabled", true)

            val rObj = root.getJSONObject("resources")
            val resources = Resources(
                gold = rObj.optInt("gold", 180),
                wood = rObj.optInt("wood", 120),
                stone = rObj.optInt("stone", 110),
                food = rObj.optInt("food", 90)
            )

            val terrainArr = root.getJSONArray("terrain")
            val terrainValues = TileTerrain.entries
            val terrain = List(GRID_SIZE * GRID_SIZE) { i ->
                val ord = terrainArr.optInt(i, 0).coerceIn(0, terrainValues.lastIndex)
                terrainValues[ord]
            }

            val bArr = root.getJSONArray("buildings")
            val buildings = (0 until bArr.length()).mapNotNull { i ->
                val o = bArr.getJSONObject(i)
                val type = runCatching { BuildingType.valueOf(o.getString("type")) }.getOrNull() ?: return@mapNotNull null
                Building(
                    id = o.optString("id"),
                    type = type,
                    gx = o.getInt("gx"),
                    gy = o.getInt("gy"),
                    level = o.optInt("level", 1).coerceIn(1, 3),
                    hp = o.optInt("hp", type.maxHp).coerceAtLeast(1),
                    maxHp = o.optInt("maxHp", type.maxHp).coerceAtLeast(type.maxHp)
                )
            }

            val uArr = root.getJSONArray("units")
            val units = (0 until uArr.length()).mapNotNull { i ->
                val o = uArr.getJSONObject(i)
                val type = runCatching { UnitType.valueOf(o.getString("type")) }.getOrNull() ?: return@mapNotNull null
                UnitEntity(
                    id = o.optString("id"),
                    type = type,
                    faction = Faction.CRUSADER,
                    x = o.optDouble("x", KEEP_X.toDouble()).toFloat(),
                    y = o.optDouble("y", (KEEP_Y + 1).toDouble()).toFloat(),
                    hp = o.optInt("hp", type.maxHp).coerceAtLeast(1),
                    maxHp = o.optInt("maxHp", type.maxHp),
                    homeBuildingId = if (o.has("home")) o.getString("home") else null
                )
            }

            GameState(
                phase = GamePhase.PREP,
                terrain = terrain,
                resources = resources,
                buildings = buildings,
                units = units,
                wave = wave,
                bestWave = bestWave,
                totalKills = totalKills,
                prepTimerSec = 32f,
                soundEnabled = soundEnabled,
                hasSavedGame = true
            )
        } catch (_: Throwable) {
            null
        }
    }

    fun clearSave() {
        prefs.edit().remove(KEY_SAVE_JSON).apply()
    }

    private companion object {
        const val KEY_SAVE_JSON = "save_json"
        const val KEY_BEST_WAVE = "best_wave"
    }
}
