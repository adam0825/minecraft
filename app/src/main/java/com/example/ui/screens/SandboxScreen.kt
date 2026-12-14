package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BlockType
import com.example.model.ModItem
import com.example.model.SandboxModEffect
import com.example.model.VoxelCoord
import com.example.model.VoxelSkin
import com.example.model.WorldPreset
import com.example.sandbox.SandboxState
import com.example.sandbox.WorldGenerator
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun SandboxScreen(
    sandboxState: SandboxState,
    equippedSkin: VoxelSkin,
    mods: List<ModItem>,
    activeEffects: Set<SandboxModEffect>,
    onStepPhysics: (Float, Float, Boolean) -> Unit,
    onRotateCamera: () -> Unit,
    onSelectBlock: (BlockType) -> Unit,
    onToggleBreakMode: (Boolean) -> Unit,
    onInteractVoxel: (VoxelCoord) -> Unit,
    onPlaceNearPlayer: () -> Unit,
    onLoadPreset: (WorldPreset) -> Unit,
    onToggleMod: (ModItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var moveDx by remember { mutableFloatStateOf(0f) }
    var moveDz by remember { mutableFloatStateOf(0f) }
    var jumpQueued by remember { mutableStateOf(false) }
    var showWorldMenu by remember { mutableStateOf(false) }
    var showModsDrawer by remember { mutableStateOf(false) }

    val playableMods = remember(mods) { mods.filter { it.sandboxEffect != null } }

    // 60fps Sandbox Physics Loop
    LaunchedEffect(Unit) {
        while (true) {
            onStepPhysics(moveDx, moveDz, jumpQueued)
            jumpQueued = false
            delay(16L)
        }
    }

    val isAuroraSky = SandboxModEffect.NIGHT_AURORA in activeEffects
    val skyColors = if (isAuroraSky) {
        listOf(Color(0xFF060B19), Color(0xFF0E293D), Color(0xFF134E4A))
    } else {
        listOf(Color(0xFF0E2433), Color(0xFF164E63), Color(0xFF1C352D))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(skyColors))
    ) {
        // Interactive 3D Isometric Voxel World Canvas
        SandboxWorldCanvas(
            state = sandboxState,
            skin = equippedSkin,
            activeEffects = activeEffects,
            onTapVoxel = onInteractVoxel,
            modifier = Modifier
                .fillMaxSize()
                .testTag("sandbox_world_canvas")
        )

        // Top HUD Strip
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // World Preset Switcher
                Box {
                    Surface(
                        color = Color(0xCC0C1310),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clickable { showWorldMenu = true }
                            .testTag("sandbox_world_preset_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "Switch world",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = sandboxState.preset.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Skin: ${equippedSkin.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA7F3D0)
                                )
                            }
                        }
                    }

                    DropdownMenu(
                        expanded = showWorldMenu,
                        onDismissRequest = { showWorldMenu = false }
                    ) {
                        WorldPreset.entries.forEach { preset ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(preset.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            preset.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    onLoadPreset(preset)
                                    showWorldMenu = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Quick In-Game Mods Toggle Button
                    Surface(
                        color = if (activeEffects.isNotEmpty()) MaterialTheme.colorScheme.primary else Color(0xCC0C1310),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clickable { showModsDrawer = !showModsDrawer }
                            .testTag("sandbox_mods_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Active Mods",
                                tint = if (activeEffects.isNotEmpty()) MaterialTheme.colorScheme.onPrimary else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${activeEffects.size} Mods",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (activeEffects.isNotEmpty()) MaterialTheme.colorScheme.onPrimary else Color.White
                            )
                        }
                    }

                    // Camera Rotate 90° Button
                    Surface(
                        color = Color(0xCC0C1310),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        IconButton(
                            onClick = onRotateCamera,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sandbox_rotate_camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RotateRight,
                                contentDescription = "Rotate camera 90 degrees",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Expandable quick-toggle mods bar inside Sandbox
            if (showModsDrawer) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(playableMods, key = { it.id }) { mod ->
                        val enabled = mod.isEnabledInSandbox
                        Surface(
                            color = if (enabled) MaterialTheme.colorScheme.primary else Color(0xDD0C1310),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .clickable { onToggleMod(mod) }
                                .testTag("sandbox_quick_mod_${mod.id}")
                        ) {
                            Text(
                                text = "${mod.sandboxEffect?.badge ?: mod.title}${if (enabled) " ON" else ""}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (enabled) MaterialTheme.colorScheme.onPrimary else Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Hint Chip
            Surface(
                color = Color(0x880C1310),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = if (sandboxState.isBreakMode) "TAP BLOCKS TO MINE • USE D-PAD TO WALK"
                    else "TAP BLOCKS TO STACK ${sandboxState.selectedBlock.displayName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE2E8F0),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Bottom Game Controls & Hotbar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // D-Pad + Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Left Tactile D-Pad
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HoldDirectionalButton(
                        icon = Icons.Default.KeyboardArrowUp,
                        description = "Walk North-West",
                        tag = "dpad_up",
                        onHoldChange = { held -> moveDz = if (held) -1f else 0f }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        HoldDirectionalButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            description = "Walk Left",
                            tag = "dpad_left",
                            onHoldChange = { held -> moveDx = if (held) -1f else 0f }
                        )
                        Spacer(modifier = Modifier.size(48.dp))
                        HoldDirectionalButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            description = "Walk Right",
                            tag = "dpad_right",
                            onHoldChange = { held -> moveDx = if (held) 1f else 0f }
                        )
                    }
                    HoldDirectionalButton(
                        icon = Icons.Default.KeyboardArrowDown,
                        description = "Walk South-East",
                        tag = "dpad_down",
                        onHoldChange = { held -> moveDz = if (held) 1f else 0f }
                    )
                }

                // Right Action Cluster: Mine/Build Toggle, Place Under Feet, Jump
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Mine / Build Mode Toggle
                        Surface(
                            color = if (sandboxState.isBreakMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .clickable { onToggleBreakMode(!sandboxState.isBreakMode) }
                                .testTag("sandbox_mode_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (sandboxState.isBreakMode) Icons.Default.DeleteOutline else Icons.Default.Construction,
                                    contentDescription = "Toggle mine or build",
                                    tint = Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (sandboxState.isBreakMode) "Mine" else "Build",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.Black
                                )
                            }
                        }

                        // Pillar Up / Place Under Feet
                        Surface(
                            color = Color(0xDD0C1310),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .clickable(onClick = onPlaceNearPlayer)
                                .testTag("sandbox_pillar_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = "Stack block under hero",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Stack",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Jump Button
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(64.dp)
                            .clickable { jumpQueued = true }
                            .testTag("sandbox_jump_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Jump",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // Block Hotbar
            Surface(
                color = Color(0xDD0C1310),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(BlockType.hotbarBlocks, key = { it.id }) { block ->
                        val isSelected = !sandboxState.isBreakMode && sandboxState.selectedBlock == block
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectBlock(block) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("hotbar_block_${block.name}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(block.topColor, block.leftColor, block.rightColor)
                                        )
                                    )
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = block.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldDirectionalButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tag: String,
    onHoldChange: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    Surface(
        color = if (pressed) MaterialTheme.colorScheme.primary else Color(0xCC0C1310),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .size(48.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onHoldChange(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onHoldChange(false)
                }
            }
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = if (pressed) MaterialTheme.colorScheme.onPrimary else Color.White
            )
        }
    }
}

private data class RenderedBlockHitbox(
    val coord: VoxelCoord,
    val centerX: Float,
    val centerY: Float,
    val halfW: Float,
    val halfH: Float,
    val blockH: Float
)

private sealed class RenderItem(val depthKey: Float)
private class BlockRender(
    val coord: VoxelCoord,
    val block: BlockType,
    val rx: Float,
    val rz: Float,
    depth: Float
) : RenderItem(depth)
private class PlayerRender(
    val rx: Float,
    val rz: Float,
    depth: Float
) : RenderItem(depth)

@Composable
private fun SandboxWorldCanvas(
    state: SandboxState,
    skin: VoxelSkin,
    activeEffects: Set<SandboxModEffect>,
    onTapVoxel: (VoxelCoord) -> Unit,
    modifier: Modifier = Modifier
) {
    val hitboxes = remember { mutableListOf<RenderedBlockHitbox>() }
    val isAurora = SandboxModEffect.NIGHT_AURORA in activeEffects
    val hasFlyBuilder = SandboxModEffect.FLY_BUILDER in activeEffects

    Canvas(
        modifier = modifier.pointerInput(state.cameraRotation, state.blocks) {
            detectTapGestures { tapOffset ->
                // Check hitboxes in reverse draw order (front-most block first)
                val hit = hitboxes.asReversed().firstOrNull { box ->
                    val dx = abs(tapOffset.x - box.centerX)
                    val dy = tapOffset.y - box.centerY
                    dx <= box.halfW && dy >= -box.halfH && dy <= box.halfH + box.blockH
                }
                hit?.let { onTapVoxel(it.coord) }
            }
        }
    ) {
        hitboxes.clear()

        val tileW = minOf(size.width / 11.2f, size.height / 11.5f)
        val tileH = tileW * 0.5f
        val blockH = tileW * 0.56f
        val originX = size.width * 0.5f
        val originY = size.height * 0.38f

        fun rotateCoord(x: Float, z: Float): Pair<Float, Float> {
            val max = (WorldGenerator.GRID_SIZE - 1).toFloat()
            return when (state.cameraRotation % 4) {
                0 -> x to z
                1 -> (max - z) to x
                2 -> (max - x) to (max - z)
                else -> z to (max - x)
            }
        }

        // Draw subtle starfield when Aurora mod is active
        if (isAurora) {
            for (i in 0..28) {
                val sx = ((i * 197) % 1000) / 1000f * size.width
                val sy = ((i * 313) % 450) / 1000f * size.height
                drawCircle(
                    color = Color(0x99A5F3FC),
                    radius = if (i % 3 == 0) 2.5f else 1.5f,
                    center = Offset(sx, sy)
                )
            }
        }

        // Build sorted renderables (blocks + player)
        val renderList = ArrayList<RenderItem>(state.blocks.size + 1)

        state.blocks.forEach { (coord, block) ->
            if (block != BlockType.AIR) {
                val (rx, rz) = rotateCoord(coord.x.toFloat(), coord.z.toFloat())
                val depth = (rx + rz) * 100f + coord.y * 0.9f
                renderList.add(BlockRender(coord, block, rx, rz, depth))
            }
        }

        val (prx, prz) = rotateCoord(state.playerX - 0.5f, state.playerZ - 0.5f)
        val playerDepth = (prx + prz) * 100f + state.playerY * 0.9f + 25f
        renderList.add(PlayerRender(prx, prz, playerDepth))

        renderList.sortBy { it.depthKey }

        // Render sorted scene
        renderList.forEach { item ->
            when (item) {
                is BlockRender -> {
                    val cx = originX + (item.rx - item.rz) * (tileW * 0.5f)
                    val cy = originY + (item.rx + item.rz) * (tileH * 0.5f) - item.coord.y * blockH
                    drawIsometricCube(
                        cx = cx,
                        cy = cy,
                        halfW = tileW * 0.5f,
                        halfH = tileH * 0.5f,
                        blockH = blockH,
                        block = item.block,
                        auroraBoost = isAurora
                    )
                    hitboxes.add(
                        RenderedBlockHitbox(
                            coord = item.coord,
                            centerX = cx,
                            centerY = cy,
                            halfW = tileW * 0.5f,
                            halfH = tileH * 0.5f,
                            blockH = blockH
                        )
                    )
                }

                is PlayerRender -> {
                    val px = originX + (item.rx - item.rz) * (tileW * 0.5f)
                    val py = originY + (item.rx + item.rz) * (tileH * 0.5f) - state.playerY * blockH

                    // Energy hover disc when Sky Architect Wings mod is active
                    if (hasFlyBuilder) {
                        drawOval(
                            color = Color(0x5522D3EE),
                            topLeft = Offset(px - tileW * 0.45f, py - tileH * 0.25f),
                            size = Size(tileW * 0.9f, tileH * 0.6f)
                        )
                    }

                    drawSandboxHero(
                        footX = px,
                        footY = py,
                        scale = tileW * 0.045f,
                        skin = skin,
                        walkPhase = state.walkPhase
                    )
                }
            }
        }

        // Render blast / mining particles
        state.particles.forEach { p ->
            val (rx, rz) = rotateCoord(p.x - 0.5f, p.z - 0.5f)
            val px = originX + (rx - rz) * (tileW * 0.5f)
            val py = originY + (rx + rz) * (tileH * 0.5f) - p.y * blockH
            drawRect(
                color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                topLeft = Offset(px - 5f, py - 5f),
                size = Size(10f, 10f)
            )
        }
    }
}

private fun DrawScope.drawIsometricCube(
    cx: Float,
    cy: Float,
    halfW: Float,
    halfH: Float,
    blockH: Float,
    block: BlockType,
    auroraBoost: Boolean
) {
    val top = Path().apply {
        moveTo(cx, cy - halfH)
        lineTo(cx + halfW, cy)
        lineTo(cx, cy + halfH)
        lineTo(cx - halfW, cy)
        close()
    }
    val left = Path().apply {
        moveTo(cx - halfW, cy)
        lineTo(cx, cy + halfH)
        lineTo(cx, cy + halfH + blockH)
        lineTo(cx - halfW, cy + blockH)
        close()
    }
    val right = Path().apply {
        moveTo(cx + halfW, cy)
        lineTo(cx, cy + halfH)
        lineTo(cx, cy + halfH + blockH)
        lineTo(cx + halfW, cy + blockH)
        close()
    }

    drawPath(top, block.topColor)
    drawPath(left, block.leftColor)
    drawPath(right, block.rightColor)

    // Subtle crisp voxel outline
    val strokeColor = if (auroraBoost && block.isEmissive) {
        Color(0xAA22D3EE)
    } else {
        Color.Black.copy(alpha = 0.16f)
    }
    drawPath(top, strokeColor, style = Stroke(width = 1.2f))
    drawPath(left, Color.Black.copy(alpha = 0.12f), style = Stroke(width = 1.0f))
    drawPath(right, Color.Black.copy(alpha = 0.18f), style = Stroke(width = 1.0f))

    // Special block accents (TNT band, Diamond sparkles, Grass rim)
    if (block == BlockType.TNT) {
        drawRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(cx - halfW * 0.7f, cy + halfH * 0.45f),
            size = Size(halfW * 1.4f, blockH * 0.35f)
        )
    } else if (block == BlockType.DIAMOND_ORE) {
        drawRect(
            color = Color(0xFF22D3EE),
            topLeft = Offset(cx - halfW * 0.35f, cy - halfH * 0.15f),
            size = Size(halfW * 0.35f, halfH * 0.35f)
        )
    }
}

private fun DrawScope.drawSandboxHero(
    footX: Float,
    footY: Float,
    scale: Float,
    skin: VoxelSkin,
    walkPhase: Float
) {
    val swing = sin(walkPhase) * scale * 2.2f
    val legW = scale * 3.2f
    val legH = scale * 7.5f
    val torsoW = scale * 7.2f
    val torsoH = scale * 8.5f
    val headS = scale * 7.2f

    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.32f),
        topLeft = Offset(footX - scale * 5f, footY - scale * 1.5f),
        size = Size(scale * 10f, scale * 3.5f)
    )

    // Legs
    drawRect(
        color = skin.pantsComposeColor,
        topLeft = Offset(footX - legW - scale * 0.3f, footY - legH + swing * 0.4f),
        size = Size(legW, legH)
    )
    drawRect(
        color = skin.pantsComposeColor,
        topLeft = Offset(footX + scale * 0.3f, footY - legH - swing * 0.4f),
        size = Size(legW, legH)
    )

    val torsoTop = footY - legH - torsoH
    // Arms
    drawRect(
        color = skin.shirtComposeColor,
        topLeft = Offset(footX - torsoW * 0.5f - scale * 2.4f, torsoTop - swing * 0.5f),
        size = Size(scale * 2.4f, torsoH * 0.9f)
    )
    drawRect(
        color = skin.shirtComposeColor,
        topLeft = Offset(footX + torsoW * 0.5f, torsoTop + swing * 0.5f),
        size = Size(scale * 2.4f, torsoH * 0.9f)
    )

    // Torso
    drawRect(
        color = skin.shirtComposeColor,
        topLeft = Offset(footX - torsoW * 0.5f, torsoTop),
        size = Size(torsoW, torsoH)
    )
    drawRect(
        color = skin.accentComposeColor,
        topLeft = Offset(footX - torsoW * 0.22f, torsoTop + torsoH * 0.25f),
        size = Size(torsoW * 0.44f, torsoH * 0.28f)
    )

    // Head
    val headTop = torsoTop - headS
    drawRect(
        color = skin.skinComposeColor,
        topLeft = Offset(footX - headS * 0.5f, headTop),
        size = Size(headS, headS)
    )
    drawRect(
        color = if (skin.hasHood) skin.shirtComposeColor else skin.hairComposeColor,
        topLeft = Offset(footX - headS * 0.5f, headTop),
        size = Size(headS, headS * 0.25f)
    )
    if (skin.hasVisor) {
        drawRect(
            color = skin.accentComposeColor,
            topLeft = Offset(footX - headS * 0.42f, headTop + headS * 0.4f),
            size = Size(headS * 0.84f, headS * 0.22f)
        )
    } else {
        drawRect(Color.White, Offset(footX - headS * 0.32f, headTop + headS * 0.44f), Size(headS * 0.16f, headS * 0.16f))
        drawRect(Color.White, Offset(footX + headS * 0.16f, headTop + headS * 0.44f), Size(headS * 0.16f, headS * 0.16f))
    }
    if (skin.hasCrown) {
        drawRect(
            color = skin.accentComposeColor,
            topLeft = Offset(footX - headS * 0.45f, headTop - scale * 1.4f),
            size = Size(headS * 0.9f, scale * 1.4f)
        )
    }
}
