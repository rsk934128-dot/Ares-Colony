package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import com.example.R
import com.example.game.AppLanguage
import com.example.game.BuildingType
import com.example.game.ColonyCatalog
import com.example.game.ColonyState
import com.example.game.ColonyStrings
import com.example.game.ColonyTile
import com.example.game.FloatingPopup
import com.example.game.LocalizedStrings
import com.example.game.TerrainType
import com.example.game.WeatherState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BasaltCard
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.FoodEmerald
import com.example.ui.theme.MarsCoral
import com.example.ui.theme.MarsTerracotta
import com.example.ui.theme.OreSilver
import com.example.ui.theme.OxygenCyan
import com.example.ui.theme.PowerAmber
import com.example.ui.theme.WaterTeal
import androidx.compose.foundation.layout.offset
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SectorCanvas(
    colony: ColonyState,
    selectedTileIndex: Int?,
    pendingBuildType: BuildingType?,
    popups: List<FloatingPopup> = emptyList(),
    strings: LocalizedStrings = ColonyStrings.english,
    language: AppLanguage = AppLanguage.ENGLISH,
    onTileTapped: (Int) -> Unit,
    onCancelPendingBuild: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "sectorAnim")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "animPhase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Active placement mode banner
        if (pendingBuildType != null) {
            Surface(
                color = MarsTerracotta.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, MarsTerracotta),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MarsCoral,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.placingPrefix} ${ColonyStrings.buildingName(pendingBuildType, language).uppercase()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MarsCoral
                        )
                        val hint = pendingBuildType.synergyTerrain?.let {
                            "${strings.bestOnPrefix} ${ColonyStrings.terrainLabel(it, language)} (+50%)"
                        } ?: strings.tapEmptyHint
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Surface(
                        onClick = onCancelPendingBuild,
                        color = BasaltCard,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(48.dp)
                            .padding(6.dp)
                            .testTag("cancel_build_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel placement",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Playable Martian Terrain Board
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
        ) {
            // Generated photoreal-painterly Martian regolith backdrop
            Image(
                painter = painterResource(id = R.drawable.img_mars_terrain),
                contentDescription = "Martian colony terrain grid",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle atmospheric vignette + weather tint overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            when (colony.weather) {
                                WeatherState.CLEAR -> listOf(
                                    BasaltVoid.copy(alpha = 0.28f),
                                    Color.Transparent,
                                    BasaltVoid.copy(alpha = 0.42f)
                                )
                                WeatherState.DUST_STORM -> listOf(
                                    Color(0xFF7C2D12).copy(alpha = 0.48f),
                                    Color(0xFFB45309).copy(alpha = 0.28f),
                                    Color(0xFF431407).copy(alpha = 0.56f)
                                )
                                WeatherState.SOLAR_FLARE -> listOf(
                                    Color(0xFFF59E0B).copy(alpha = 0.26f),
                                    Color(0xFFEA580C).copy(alpha = 0.14f),
                                    BasaltVoid.copy(alpha = 0.35f)
                                )
                                WeatherState.COLD_SNAP -> listOf(
                                    Color(0xFF0C4A6E).copy(alpha = 0.42f),
                                    Color(0xFF0284C7).copy(alpha = 0.18f),
                                    BasaltVoid.copy(alpha = 0.48f)
                                )
                            }
                        )
                    )
            )

            // Glowing power/transit conduits connecting adjacent built sectors
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = ColonyCatalog.GRID_COLS
                val rows = ColonyCatalog.GRID_ROWS
                val cellW = size.width / cols
                val cellH = size.height / rows

                fun centerOf(r: Int, c: Int) = Offset(cellW * (c + 0.5f), cellH * (r + 0.5f))

                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        val tile = colony.tiles.getOrNull(idx) ?: continue
                        if (tile.building == null) continue
                        val start = centerOf(r, c)
                        val neighbors = listOf(r to (c + 1), (r + 1) to c)
                        for ((nr, nc) in neighbors) {
                            if (nr >= rows || nc >= cols) continue
                            val neighbor = colony.tiles.getOrNull(nr * cols + nc) ?: continue
                            if (neighbor.building == null) continue
                            val end = centerOf(nr, nc)
                            val linkPowered = (tile.isPoweredOn || tile.building == BuildingType.COMMAND_HUB) &&
                                (neighbor.isPoweredOn || neighbor.building == BuildingType.COMMAND_HUB)
                            // Soft glowing conduit line (muted if either end is powered off)
                            drawLine(
                                color = if (linkPowered) PowerAmber.copy(alpha = 0.24f) else Color.Gray.copy(alpha = 0.14f),
                                start = start,
                                end = end,
                                strokeWidth = 5f
                            )
                            drawLine(
                                color = if (linkPowered) OxygenCyan.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.24f),
                                start = start,
                                end = end,
                                strokeWidth = 2f
                            )
                            if (linkPowered) {
                                // Traveling energy pulse dot along conduit
                                val t = (animPhase * 2f + (r + c) * 0.27f) % 1f
                                val pulsePos = Offset(
                                    x = start.x + (end.x - start.x) * t,
                                    y = start.y + (end.y - start.y) * t
                                )
                                drawCircle(
                                    color = PowerAmber.copy(alpha = 0.85f),
                                    radius = 3.5f,
                                    center = pulsePos
                                )
                            }
                        }
                    }
                }
            }

            // Interactive 6x5 Sector Grid
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (r in 0 until ColonyCatalog.GRID_ROWS) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (c in 0 until ColonyCatalog.GRID_COLS) {
                            val idx = r * ColonyCatalog.GRID_COLS + c
                            val tile = colony.tiles.getOrNull(idx)
                            if (tile != null) {
                                val isSynergy = pendingBuildType != null &&
                                    tile.building == null &&
                                    pendingBuildType.synergyTerrain == tile.terrain
                                val isSelected = selectedTileIndex == idx
                                val isBuildableHighlight = pendingBuildType != null && tile.building == null
                                val assignedCrew = colony.colonists.firstOrNull { it.assignedTileIndex == idx }
                                val isSpecialtyCrew = assignedCrew != null && tile.building != null &&
                                    tile.building in assignedCrew.role.preferredBuildings

                                TileCell(
                                    tile = tile,
                                    animPhase = animPhase,
                                    pulse = pulse,
                                    isSelected = isSelected,
                                    isBuildableHighlight = isBuildableHighlight,
                                    isSynergyHighlight = isSynergy,
                                    hasAssignedCrew = assignedCrew != null,
                                    isSpecialtyCrew = isSpecialtyCrew,
                                    poweredOffLabel = strings.poweredOffBadge,
                                    onClick = { onTileTapped(idx) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .testTag("tile_${r}_${c}")
                                )
                            }
                        }
                    }
                }
            }

            // Patrolling Mars Rovers & drifting atmospheric dust particles (non-blocking overlay)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = ColonyCatalog.GRID_COLS
                val rows = ColonyCatalog.GRID_ROWS
                val cellW = size.width / cols
                val cellH = size.height / rows

                // Rover 1: Horizontal patrol along corridor between rows 2 & 3
                val r1Cycle = abs(((animPhase * 2f) % 2f) - 1f)
                val r1Dir = if (((animPhase * 2f) % 2f) < 1f) 1f else -1f
                val r1Pos = Offset(
                    x = cellW * (0.4f + r1Cycle * (cols - 0.8f)),
                    y = cellH * (2.98f + sin(animPhase * 6.283f) * 0.04f)
                )
                // Dust puff behind Rover 1
                drawCircle(
                    color = Color(0xFFFDBA74).copy(alpha = 0.28f),
                    radius = 5f,
                    center = Offset(r1Pos.x - r1Dir * 9f, r1Pos.y + 1f)
                )
                // Headlight beam
                drawCircle(
                    color = PowerAmber.copy(alpha = 0.32f),
                    radius = 9f,
                    center = Offset(r1Pos.x + r1Dir * 7f, r1Pos.y)
                )
                // Rover chassis
                drawCircle(color = Color(0xFFF8FAFC), radius = 4.2f, center = r1Pos)
                drawCircle(color = MarsTerracotta, radius = 2.1f, center = r1Pos)

                // Rover 2: Vertical supply patrol along column 3/4 border
                val r2Phase = (animPhase + 0.45f) % 1f
                val r2Cycle = abs(((r2Phase * 2f) % 2f) - 1f)
                val r2Dir = if (((r2Phase * 2f) % 2f) < 1f) 1f else -1f
                val r2Pos = Offset(
                    x = cellW * (3.02f + sin(r2Phase * 6.283f) * 0.05f),
                    y = cellH * (0.6f + r2Cycle * (rows - 1.2f))
                )
                drawCircle(
                    color = OxygenCyan.copy(alpha = 0.28f),
                    radius = 8f,
                    center = Offset(r2Pos.x, r2Pos.y + r2Dir * 6f)
                )
                drawCircle(color = Color(0xFFE2E8F0), radius = 3.8f, center = r2Pos)
                drawCircle(color = OxygenCyan, radius = 1.9f, center = r2Pos)

                // Ambient drifting dust streaks
                val count = if (colony.weather == WeatherState.DUST_STORM) 22 else 7
                val speed = if (colony.weather == WeatherState.DUST_STORM) 1.0f else 0.3f
                val alpha = if (colony.weather == WeatherState.DUST_STORM) 0.42f else 0.12f
                for (i in 0 until count) {
                    val xNorm = ((i * 0.173f) + animPhase * speed * (0.8f + (i % 3) * 0.25f)) % 1.0f
                    val yNorm = ((i * 0.291f) + animPhase * 0.08f) % 1.0f
                    val start = Offset(xNorm * size.width, yNorm * size.height)
                    val len = if (colony.weather == WeatherState.DUST_STORM) 34f else 6f
                    drawLine(
                        color = if (colony.weather == WeatherState.COLD_SNAP) OxygenCyan.copy(alpha = alpha)
                        else Color(0xFFFDBA74).copy(alpha = alpha),
                        start = start,
                        end = Offset(start.x + len, start.y + len * 0.2f),
                        strokeWidth = if (colony.weather == WeatherState.DUST_STORM) 2.5f else 2f
                    )
                }
            }

            // Animated floating resource popups anchored over their sector tiles
            if (popups.isNotEmpty()) {
                val now = System.currentTimeMillis()
                val boardW = constraints.maxWidth.toFloat()
                val boardH = constraints.maxHeight.toFloat()
                val cellW = boardW / ColonyCatalog.GRID_COLS
                val cellH = boardH / ColonyCatalog.GRID_ROWS

                popups.forEach { popup ->
                    val ageFrac = ((now - popup.createdAtMs) / 1800f).coerceIn(0f, 1f)
                    if (ageFrac < 1f) {
                        val r = popup.tileIndex / ColonyCatalog.GRID_COLS
                        val c = popup.tileIndex % ColonyCatalog.GRID_COLS
                        val xPx = (cellW * (c + 0.5f) - 42f).coerceIn(4f, (boardW - 88f).coerceAtLeast(4f))
                        val yPx = (cellH * (r + 0.35f) - ageFrac * 44f).coerceIn(2f, (boardH - 28f).coerceAtLeast(2f))
                        val alpha = (1f - ageFrac * ageFrac).coerceIn(0f, 1f)

                        Surface(
                            color = BasaltVoid.copy(alpha = 0.82f * alpha),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, popup.color.copy(alpha = 0.7f * alpha)),
                            modifier = Modifier.offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                        ) {
                            Text(
                                text = popup.text,
                                style = MaterialTheme.typography.labelSmall,
                                color = popup.color.copy(alpha = alpha),
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TileCell(
    tile: ColonyTile,
    animPhase: Float,
    pulse: Float,
    isSelected: Boolean,
    isBuildableHighlight: Boolean,
    isSynergyHighlight: Boolean,
    hasAssignedCrew: Boolean,
    isSpecialtyCrew: Boolean,
    poweredOffLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPoweredOff = tile.building != null && !tile.isPoweredOn && tile.building != BuildingType.COMMAND_HUB

    val borderColor = when {
        isSelected -> MarsCoral
        isSynergyHighlight -> FoodEmerald.copy(alpha = pulse)
        isPoweredOff -> PowerAmber.copy(alpha = 0.25f + 0.5f * pulse)
        hasAssignedCrew && tile.building != null -> (if (isSpecialtyCrew) FoodEmerald else OxygenCyan).copy(alpha = 0.45f + 0.55f * pulse)
        isBuildableHighlight -> PowerAmber.copy(alpha = 0.55f * pulse + 0.2f)
        tile.building != null -> tile.building.accent.copy(alpha = 0.45f)
        else -> Color.White.copy(alpha = 0.11f)
    }
    val borderWidth = if (isSelected || isSynergyHighlight || (hasAssignedCrew && !isPoweredOff)) 2.dp else 1.dp

    val bgColor = when {
        isPoweredOff -> BasaltVoid.copy(alpha = 0.78f)
        tile.building != null && hasAssignedCrew -> (if (isSpecialtyCrew) FoodEmerald else OxygenCyan).copy(alpha = 0.12f * pulse + 0.05f)
        tile.building != null -> BasaltVoid.copy(alpha = 0.58f)
        isSynergyHighlight -> FoodEmerald.copy(alpha = 0.18f)
        isBuildableHighlight -> Color.Black.copy(alpha = 0.12f)
        else -> Color.Black.copy(alpha = 0.22f)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(borderWidth, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(3.dp)
    ) {
        if (tile.building != null) {
            // Custom animated building glyph (dimmed and frozen when powered off)
            BuildingGlyph(
                type = tile.building,
                animPhase = if (isPoweredOff) 0f else animPhase,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 10.dp)
                    .alpha(if (isPoweredOff) 0.34f else 1f)
            )

            // Building short label at bottom
            Text(
                text = tile.building.shortName,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPoweredOff) Color.Gray else tile.building.accent,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Level indicator pips (top-right)
            if (tile.level > 1) {
                Row(
                    modifier = Modifier.align(Alignment.TopEnd),
                    horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                ) {
                    repeat(tile.level) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(PowerAmber)
                        )
                    }
                }
            }

            // Synergy bonus star dot (top-left)
            if (tile.building.synergyTerrain == tile.terrain) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(FoodEmerald)
                )
            }

            // Crew-boosted animated star badge (top-left offset if synergy dot present)
            if (hasAssignedCrew && !isPoweredOff) {
                val badgeColor = if (isSpecialtyCrew) FoodEmerald else OxygenCyan
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 1.dp, bottom = 14.dp)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(BasaltVoid.copy(alpha = 0.85f))
                        .border(1.dp, badgeColor.copy(alpha = pulse), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Crew boosted",
                        tint = badgeColor,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }

            // Blinking OFF pill when powered down
            if (isPoweredOff) {
                Surface(
                    color = BasaltVoid.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, PowerAmber.copy(alpha = pulse)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 8.dp)
                        .alpha(0.55f + 0.45f * pulse)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerOff,
                            contentDescription = poweredOffLabel,
                            tint = PowerAmber,
                            modifier = Modifier.size(8.dp)
                        )
                        Text(
                            text = poweredOffLabel,
                            color = PowerAmber,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Damage indicator bar if worn
            if (tile.health < 85.0) {
                val frac = (tile.health / 100.0).toFloat().coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth(0.55f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(frac)
                            .height(3.dp)
                            .background(if (frac < 0.5f) AlertCrimson else PowerAmber)
                    )
                }
            }
        } else {
            // Empty tile terrain deposit indicator
            when (tile.terrain) {
                TerrainType.ICE_VEIN -> {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = "Ice vein deposit",
                        tint = WaterTeal.copy(alpha = 0.72f),
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.Center)
                    )
                }
                TerrainType.ORE_DEPOSIT -> {
                    Icon(
                        imageVector = Icons.Rounded.Diamond,
                        contentDescription = "Iron ore deposit",
                        tint = OreSilver.copy(alpha = 0.75f),
                        modifier = Modifier
                            .size(15.dp)
                            .align(Alignment.Center)
                    )
                }
                TerrainType.RIDGE -> {
                    Icon(
                        imageVector = Icons.Rounded.Landscape,
                        contentDescription = "Basalt ridge",
                        tint = MarsCoral.copy(alpha = 0.68f),
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.Center)
                    )
                }
                TerrainType.REGOLITH -> {
                    if (isBuildableHighlight) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Empty sector",
                            tint = Color.White.copy(alpha = 0.45f),
                            modifier = Modifier
                                .size(14.dp)
                                .align(Alignment.Center)
                        )
                    }
                }
            }

            if (isSynergyHighlight) {
                Text(
                    text = "+50%",
                    style = MaterialTheme.typography.labelSmall,
                    color = FoodEmerald,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
