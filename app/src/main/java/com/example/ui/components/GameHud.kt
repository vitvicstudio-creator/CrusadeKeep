package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Building
import com.example.game.BuildingType
import com.example.game.DockTab
import com.example.game.GamePhase
import com.example.game.GameState
import com.example.game.UnitType
import com.example.game.repairCostStone
import com.example.game.upgradeCostGold
import com.example.game.upgradeCostStone
import com.example.game.upgradeCostWood
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.MonoFont
import com.example.ui.theme.OasisEmerald
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.SiegeCrimson
import com.example.ui.theme.StoneSlate
import com.example.ui.theme.WheatGold
import com.example.ui.theme.WoodBrown

@Composable
fun TitleOverlay(
    hasSavedGame: Boolean,
    bestWave: Int,
    onContinue: () -> Unit,
    onNewGame: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xB818100A),
                        Color(0x5218100A),
                        Color(0xDA160F0A)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_crusadekeep_logo_1797653416816),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(2.dp, BurnishedGold.copy(alpha = 0.85f), RoundedCornerShape(26.dp))
            )

            Text(
                text = "CRUSADEKEEP",
                style = MaterialTheme.typography.displaySmall,
                color = BurnishedGold,
                maxLines = 1,
                softWrap = false
            )

            Text(
                text = "Bangun benteng gurun, latih ksatria, dan patahkan gelombang pengepungan.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )

            if (bestWave > 1) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "Rekor Tertinggi: Gelombang $bestWave",
                        fontFamily = MonoFont,
                        style = MaterialTheme.typography.labelSmall,
                        color = BurnishedGold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (hasSavedGame) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(52.dp)
                        .testTag("continue_game_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.title_continue), style = MaterialTheme.typography.titleMedium)
                }

                OutlinedButton(
                    onClick = onNewGame,
                    border = BorderStroke(1.2.dp, BurnishedGold.copy(alpha = 0.8f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BurnishedGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(48.dp)
                        .testTag("new_game_button")
                ) {
                    Text(stringResource(R.string.title_new_game), fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = onNewGame,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(54.dp)
                        .testTag("start_game_button")
                ) {
                    Icon(Icons.Rounded.Castle, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.title_play), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun TopResourceHud(
    state: GameState,
    onToggleSpeed: () -> Unit,
    onToggleSound: () -> Unit,
    onPause: () -> Unit,
    onCenterCamera: () -> Unit,
    onStartWaveNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Resource bar card
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.93f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ResourceStat(Icons.Rounded.MonetizationOn, state.resources.gold, BurnishedGold)
                    ResourceStat(Icons.Rounded.Forest, state.resources.wood, WoodBrown)
                    ResourceStat(Icons.Rounded.Terrain, state.resources.stone, StoneSlate)
                    ResourceStat(Icons.Rounded.Agriculture, state.resources.food, WheatGold)
                    ResourceStat(
                        Icons.Rounded.Groups,
                        null,
                        OasisEmerald,
                        customText = "${state.populationUsed}/${state.populationCap}"
                    )
                }
            }
        }

        // Second slim tactical row: Wave badge, Keep HP, Camera/Speed/Sound/Pause
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Wave & CTA badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = if (state.phase == GamePhase.SIEGE) SiegeCrimson.copy(alpha = 0.92f)
                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (state.phase == GamePhase.SIEGE) Color(0xFFFFB0B0) else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (state.phase == GamePhase.SIEGE) Icons.Rounded.Whatshot else Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (state.phase == GamePhase.SIEGE) Color.White else BurnishedGold,
                            modifier = Modifier.size(14.dp)
                        )
                        val waveText = if (state.phase == GamePhase.SIEGE) {
                            "GEL ${state.wave} • ${state.activeEnemiesCount}"
                        } else {
                            "GEL ${state.wave} • ${state.prepTimerSec.toInt()}d"
                        }
                        Text(
                            text = waveText,
                            fontFamily = MonoFont,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (state.phase == GamePhase.PREP) {
                    Surface(
                        color = BurnishedGold,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onStartWaveNow)
                            .testTag("start_wave_button")
                    ) {
                        Text(
                            text = stringResource(R.string.btn_start_wave),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Right utility icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SmallHudButton(
                    icon = Icons.Rounded.MyLocation,
                    contentDescription = stringResource(R.string.cd_center_camera),
                    onClick = onCenterCamera
                )
                Surface(
                    color = if (state.gameSpeed == 2) RoyalCobalt else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleSpeed)
                        .testTag("speed_toggle_button")
                ) {
                    Text(
                        text = "${state.gameSpeed}x",
                        fontFamily = MonoFont,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                SmallHudButton(
                    icon = if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = stringResource(R.string.cd_sound_toggle),
                    onClick = onToggleSound
                )
                SmallHudButton(
                    icon = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = stringResource(R.string.cd_pause_menu),
                    onClick = onPause
                )
            }
        }

        // Keep HP bar visible during siege
        val keep = state.keep
        if (keep != null && state.phase == GamePhase.SIEGE) {
            val hpFrac = (keep.hp.toFloat() / keep.maxHp.toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.86f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "BENTENG",
                    fontFamily = MonoFont,
                    style = MaterialTheme.typography.labelSmall,
                    color = BurnishedGold,
                    maxLines = 1
                )
                LinearProgressIndicator(
                    progress = { hpFrac },
                    color = if (hpFrac > 0.45f) OasisEmerald else SiegeCrimson,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = "${keep.hp}/${keep.maxHp}",
                    fontFamily = MonoFont,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }

        // Victory wave banner
        AnimatedVisibility(
            visible = state.phase == GamePhase.VICTORY_BANNER,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.96f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, BurnishedGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Gelombang ${state.wave - 1} Dipatahkan! +${state.lastWaveRewardGold} Emas",
                    style = MaterialTheme.typography.titleSmall,
                    color = BurnishedGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
                )
            }
        }

        // Notice toast
        val notice = state.statusNotice
        if (notice != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.95f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SiegeCrimson.copy(alpha = 0.7f)),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = notice,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun BottomCommandDock(
    state: GameState,
    onSelectTab: (DockTab) -> Unit,
    onToggleBuild: (BuildingType) -> Unit,
    onRecruit: (UnitType) -> Unit,
    onTrade: (String, Boolean) -> Unit,
    onUpgrade: () -> Unit,
    onRepair: () -> Unit,
    onDemolish: () -> Unit,
    onCancelSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Active build-mode hint pill
        val buildType = state.selectedBuildType
        if (buildType != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BurnishedGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Ketuk petak gurun untuk membangun ${buildType.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BurnishedGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onCancelSelection) {
                        Icon(Icons.Rounded.Close, contentDescription = "Batal", tint = BurnishedGold, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Selected building inspector panel
        val selected = state.selectedBuilding
        if (selected != null && buildType == null) {
            BuildingInspectorCard(
                building = selected,
                onUpgrade = onUpgrade,
                onRepair = onRepair,
                onDemolish = onDemolish,
                onClose = onCancelSelection
            )
        }

        // Main command dock surface
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                // Tab bar row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DockTabButton(
                        label = stringResource(R.string.tab_build),
                        icon = Icons.Rounded.Build,
                        selected = state.dockTab == DockTab.BUILD,
                        onClick = { onSelectTab(DockTab.BUILD) },
                        modifier = Modifier.weight(1f),
                        testTag = "dock_tab_build"
                    )
                    DockTabButton(
                        label = stringResource(R.string.tab_army),
                        icon = Icons.Rounded.Groups,
                        selected = state.dockTab == DockTab.ARMY,
                        onClick = { onSelectTab(DockTab.ARMY) },
                        modifier = Modifier.weight(1f),
                        testTag = "dock_tab_army"
                    )
                    DockTabButton(
                        label = stringResource(R.string.tab_market),
                        icon = Icons.Rounded.Storefront,
                        selected = state.dockTab == DockTab.MARKET,
                        onClick = { onSelectTab(DockTab.MARKET) },
                        modifier = Modifier.weight(1f),
                        testTag = "dock_tab_market"
                    )
                }

                when (state.dockTab) {
                    DockTab.BUILD -> {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(BuildingType.entries.filter { it.isConstructible }) { type ->
                                val selected = state.selectedBuildType == type
                                val affordable = state.resources.canAfford(type.costGold, type.costWood, type.costStone)
                                BuildOptionCard(
                                    type = type,
                                    selected = selected,
                                    affordable = affordable,
                                    onClick = { onToggleBuild(type) }
                                )
                            }
                        }
                    }

                    DockTab.ARMY -> {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val recruits = listOf(UnitType.ARCHER, UnitType.SHIELDMAN, UnitType.KNIGHT, UnitType.CATAPULT)
                            items(recruits) { uType ->
                                val needsBarracks = (uType == UnitType.KNIGHT || uType == UnitType.CATAPULT) && !state.hasBarracks
                                val affordable = state.resources.canAfford(uType.costGold, uType.costWood, 0, uType.costFood) &&
                                    state.populationUsed + uType.popCost <= state.populationCap && !needsBarracks
                                RecruitOptionCard(
                                    type = uType,
                                    affordable = affordable,
                                    lockedLabel = if (needsBarracks) "Perlu Barak" else null,
                                    onClick = { onRecruit(uType) }
                                )
                            }
                        }
                    }

                    DockTab.MARKET -> {
                        if (!state.hasMarket) {
                            Text(
                                text = "Bangun Pasar di tab Bangun untuk menjual & membeli sumber daya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MarketTradeCard("Kayu", "wood", 20, 26, onTrade, Modifier.weight(1f))
                                MarketTradeCard("Batu", "stone", 28, 34, onTrade, Modifier.weight(1f))
                                MarketTradeCard("Pangan", "food", 18, 22, onTrade, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuildingInspectorCard(
    building: Building,
    onUpgrade: () -> Unit,
    onRepair: () -> Unit,
    onDemolish: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${building.type.label} • Lv.${building.level}  (HP ${building.hp}/${building.maxHp})",
                    style = MaterialTheme.typography.titleSmall,
                    color = BurnishedGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                if (building.level < 3) {
                    Button(
                        onClick = onUpgrade,
                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = MaterialTheme.colorScheme.onPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Up (${upgradeCostGold(building)}G ${upgradeCostWood(building)}K ${upgradeCostStone(building)}B)",
                            fontFamily = MonoFont,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
                if (building.hp < building.maxHp) {
                    OutlinedButton(
                        onClick = onRepair,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Pulih ${repairCostStone(building)}B",
                            fontFamily = MonoFont,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
                if (building.type != BuildingType.KEEP) {
                    IconButton(onClick = onDemolish) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.btn_demolish), tint = SiegeCrimson, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BuildOptionCard(
    type: BuildingType,
    selected: Boolean,
    affordable: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) BurnishedGold else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("build_${type.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = buildingIcon(type),
                contentDescription = type.label,
                tint = if (affordable) BurnishedGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = type.label,
                style = MaterialTheme.typography.labelMedium,
                color = if (affordable) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
            val costParts = buildList {
                if (type.costGold > 0) add("${type.costGold}G")
                if (type.costWood > 0) add("${type.costWood}K")
                if (type.costStone > 0) add("${type.costStone}B")
            }.joinToString(" ")
            Text(
                text = costParts,
                fontFamily = MonoFont,
                style = MaterialTheme.typography.labelSmall,
                color = if (affordable) MaterialTheme.colorScheme.onSurfaceVariant else SiegeCrimson,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun RecruitOptionCard(
    type: UnitType,
    affordable: Boolean,
    lockedLabel: String?,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (affordable) RoyalCobalt.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(104.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("recruit_${type.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = if (type == UnitType.ARCHER) Icons.Rounded.GpsFixed
                else if (type == UnitType.CATAPULT) Icons.Rounded.Hardware
                else if (type == UnitType.KNIGHT) Icons.Rounded.Security
                else Icons.Rounded.Shield,
                contentDescription = type.label,
                tint = if (affordable) RoyalCobalt else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = type.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = lockedLabel ?: "${type.costGold}G ${if (type.costFood > 0) "${type.costFood}P" else "${type.costWood}K"}",
                fontFamily = MonoFont,
                style = MaterialTheme.typography.labelSmall,
                color = if (affordable) MaterialTheme.colorScheme.onSurfaceVariant else SiegeCrimson,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun MarketTradeCard(
    label: String,
    key: String,
    sellGold: Int,
    buyGold: Int,
    onTrade: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "$label (25)", style = MaterialTheme.typography.labelMedium, color = BurnishedGold, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    color = OasisEmerald.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onTrade(key, true) }
                ) {
                    Text(
                        text = "+${sellGold}G",
                        fontFamily = MonoFont,
                        style = MaterialTheme.typography.labelSmall,
                        color = OasisEmerald,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                Surface(
                    color = BurnishedGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onTrade(key, false) }
                ) {
                    Text(
                        text = "-${buyGold}G",
                        fontFamily = MonoFont,
                        style = MaterialTheme.typography.labelSmall,
                        color = BurnishedGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DefeatOverlay(
    waveReached: Int,
    totalKills: Int,
    onRetry: () -> Unit,
    onTitle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8140908)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, SiegeCrimson),
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.Castle, contentDescription = null, tint = SiegeCrimson, modifier = Modifier.size(48.dp))
                Text("Benteng Jatuh", style = MaterialTheme.typography.headlineMedium, color = SiegeCrimson)
                Text(
                    text = "Kamu bertahan hingga Gelombang $waveReached dan mengalahkan $totalKills penyerbu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = MaterialTheme.colorScheme.onPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.btn_retry), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onTitle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Menu Utama")
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onTitle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA140E0A)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.2.dp, BurnishedGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Dijeda", style = MaterialTheme.typography.headlineSmall, color = BurnishedGold)
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = MaterialTheme.colorScheme.onPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Lanjutkan", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onTitle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Simpan & Menu Utama")
                }
            }
        }
    }
}

@Composable
private fun DockTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        color = if (selected) BurnishedGold.copy(alpha = 0.22f) else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        border = if (selected) BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.65f)) else null,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) BurnishedGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) BurnishedGold else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun ResourceStat(
    icon: ImageVector,
    value: Int?,
    color: Color,
    customText: String? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(
            text = customText ?: "${value ?: 0}",
            fontFamily = MonoFont,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun SmallHudButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = contentDescription, tint = BurnishedGold, modifier = Modifier.size(17.dp))
            }
        }
    }
}

private fun buildingIcon(type: BuildingType): ImageVector = when (type) {
    BuildingType.KEEP -> Icons.Rounded.Castle
    BuildingType.HOVEL -> Icons.Rounded.Home
    BuildingType.WOODCUTTER -> Icons.Rounded.Forest
    BuildingType.QUARRY -> Icons.Rounded.Landscape
    BuildingType.FARM -> Icons.Rounded.Agriculture
    BuildingType.WALL -> Icons.Rounded.AccountBalance
    BuildingType.TOWER -> Icons.Rounded.Castle
    BuildingType.BARRACKS -> Icons.Rounded.Shield
    BuildingType.MARKET -> Icons.Rounded.Storefront
}
