package com.example.sandbox

import com.example.model.BlockType
import com.example.model.SandboxModEffect
import com.example.model.VoxelCoord
import com.example.model.WorldPreset
import kotlin.math.floor

data class BlastParticle(
    val x: Float,
    val y: Float,
    val z: Float,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    val color: androidx.compose.ui.graphics.Color,
    val life: Float
)

data class SandboxState(
    val preset: WorldPreset = WorldPreset.SKY_ISLAND,
    val blocks: Map<VoxelCoord, BlockType> = WorldGenerator.generate(WorldPreset.SKY_ISLAND),
    val playerX: Float = 4.5f,
    val playerY: Float = 4.0f,
    val playerZ: Float = 4.5f,
    val playerVy: Float = 0f,
    val isGrounded: Boolean = true,
    val walkPhase: Float = 0f,
    val facingAngle: Float = 0f,
    val cameraRotation: Int = 0, // 0..3 (90 deg steps)
    val selectedBlock: BlockType = BlockType.GRASS,
    val isBreakMode: Boolean = false,
    val blocksPlacedCount: Int = 0,
    val blocksBrokenCount: Int = 0,
    val particles: List<BlastParticle> = emptyList()
)

object WorldGenerator {
    const val GRID_SIZE = 10
    const val MAX_HEIGHT = 10

    fun generate(preset: WorldPreset): Map<VoxelCoord, BlockType> {
        val map = mutableMapOf<VoxelCoord, BlockType>()
        when (preset) {
            WorldPreset.SKY_ISLAND -> {
                for (x in 1..8) {
                    for (z in 1..8) {
                        val edgeDist = minOf(x - 1, 8 - x, z - 1, 8 - z)
                        if (edgeDist == 0 && (x + z) % 2 == 0) continue
                        map[VoxelCoord(x, 0, z)] = BlockType.STONE
                        map[VoxelCoord(x, 1, z)] = BlockType.DIRT
                        map[VoxelCoord(x, 2, z)] = if (x in 4..5 && z in 4..6) BlockType.WATER else BlockType.GRASS
                    }
                }
                // Mini elevated hill + crystal
                for (x in 6..8) for (z in 2..4) {
                    map[VoxelCoord(x, 3, z)] = BlockType.GRASS
                }
                map[VoxelCoord(7, 4, 3)] = BlockType.DIAMOND_ORE
                map[VoxelCoord(7, 5, 3)] = BlockType.GLOWSTONE
                // Oak tree at (2, 3, 2)
                buildTree(map, 2, 3, 2)
            }

            WorldPreset.EMERALD_VALLEY -> {
                for (x in 0..9) for (z in 0..9) {
                    map[VoxelCoord(x, 0, z)] = BlockType.STONE
                    map[VoxelCoord(x, 1, z)] = BlockType.DIRT
                    map[VoxelCoord(x, 2, z)] = BlockType.GRASS
                }
                // Stone watchtower at corner (7..8, 3..6, 7..8)
                for (y in 3..5) {
                    map[VoxelCoord(7, y, 7)] = BlockType.STONE
                    map[VoxelCoord(8, y, 7)] = BlockType.STONE
                    map[VoxelCoord(7, y, 8)] = BlockType.STONE
                    map[VoxelCoord(8, y, 8)] = if (y == 5) BlockType.GLOWSTONE else BlockType.STONE
                }
                map[VoxelCoord(7, 6, 7)] = BlockType.GOLD_BLOCK
                buildTree(map, 2, 3, 7)
                map[VoxelCoord(5, 3, 2)] = BlockType.TNT
            }

            WorldPreset.OBSIDIAN_CITADEL -> {
                for (x in 1..8) for (z in 1..8) {
                    map[VoxelCoord(x, 0, z)] = BlockType.OBSIDIAN
                    map[VoxelCoord(x, 1, z)] = if ((x + z) % 3 == 0) BlockType.DIAMOND_ORE else BlockType.STONE
                }
                // Pillars
                for (y in 2..5) {
                    map[VoxelCoord(2, y, 2)] = BlockType.OBSIDIAN
                    map[VoxelCoord(7, y, 2)] = BlockType.OBSIDIAN
                    map[VoxelCoord(2, y, 7)] = BlockType.OBSIDIAN
                    map[VoxelCoord(7, y, 7)] = BlockType.OBSIDIAN
                }
                map[VoxelCoord(2, 6, 2)] = BlockType.GLOWSTONE
                map[VoxelCoord(7, 6, 2)] = BlockType.GLOWSTONE
                map[VoxelCoord(2, 6, 7)] = BlockType.GLOWSTONE
                map[VoxelCoord(7, 6, 7)] = BlockType.GLOWSTONE
                map[VoxelCoord(4, 2, 4)] = BlockType.GOLD_BLOCK
                map[VoxelCoord(5, 2, 4)] = BlockType.DIAMOND_ORE
            }

            WorldPreset.FLAT_STUDIO -> {
                for (x in 0..9) for (z in 0..9) {
                    map[VoxelCoord(x, 0, z)] = BlockType.STONE
                    map[VoxelCoord(x, 1, z)] = if ((x + z) % 2 == 0) BlockType.GRASS else BlockType.STONE
                }
                map[VoxelCoord(1, 2, 1)] = BlockType.GLOWSTONE
                map[VoxelCoord(8, 2, 1)] = BlockType.GLOWSTONE
                map[VoxelCoord(1, 2, 8)] = BlockType.GLOWSTONE
                map[VoxelCoord(8, 2, 8)] = BlockType.GLOWSTONE
            }
        }
        return map
    }

    private fun buildTree(map: MutableMap<VoxelCoord, BlockType>, tx: Int, ty: Int, tz: Int) {
        map[VoxelCoord(tx, ty, tz)] = BlockType.OAK_LOG
        map[VoxelCoord(tx, ty + 1, tz)] = BlockType.OAK_LOG
        for (dx in -1..1) for (dz in -1..1) {
            map[VoxelCoord(tx + dx, ty + 2, tz + dz)] = BlockType.LEAVES
        }
        map[VoxelCoord(tx, ty + 3, tz)] = BlockType.LEAVES
    }
}

object SandboxPhysics {
    fun step(
        state: SandboxState,
        moveDx: Float,
        moveDz: Float,
        jumpPressed: Boolean,
        activeEffects: Set<SandboxModEffect>
    ): SandboxState {
        val hasMoonGravity = SandboxModEffect.MOON_GRAVITY in activeEffects
        val hasTurbo = SandboxModEffect.TURBO_SPRINT in activeEffects
        val hasFlyBuilder = SandboxModEffect.FLY_BUILDER in activeEffects

        val speed = if (hasTurbo) 0.14f else 0.085f
        val gravity = if (hasMoonGravity) 0.008f else 0.018f
        val jumpPower = if (hasMoonGravity) 0.34f else 0.24f

        // Transform screen-space D-pad input relative to cameraRotation
        val (worldDx, worldDz) = when (state.cameraRotation % 4) {
            0 -> moveDx to moveDz
            1 -> moveDz to -moveDx
            2 -> -moveDx to -moveDz
            else -> -moveDz to moveDx
        }

        var nx = (state.playerX + worldDx * speed).coerceIn(0.2f, WorldGenerator.GRID_SIZE - 0.2f)
        var nz = (state.playerZ + worldDz * speed).coerceIn(0.2f, WorldGenerator.GRID_SIZE - 0.2f)
        var ny = state.playerY
        var vy = state.playerVy

        // Check ground height under target (nx, nz)
        val groundY = highestSupportY(state.blocks, floor(nx).toInt(), floor(nz).toInt(), ny)
        val effectiveGround = if (hasFlyBuilder && groundY < 1.0f) 1.0f else groundY

        // Step-up check if hitting a 1-block ledge
        if (effectiveGround > ny + 1.05f) {
            // Too tall to climb horizontally; keep old X/Z
            nx = state.playerX
            nz = state.playerZ
        } else if (effectiveGround > ny && effectiveGround <= ny + 1.05f) {
            ny = effectiveGround
            vy = 0f
        }

        val currentSupport = highestSupportY(state.blocks, floor(nx).toInt(), floor(nz).toInt(), ny)
        val floorSupport = if (hasFlyBuilder && currentSupport < 1.0f) 1.0f else currentSupport

        var grounded = ny <= floorSupport + 0.02f && vy <= 0f
        if (jumpPressed && grounded) {
            vy = jumpPower
            grounded = false
        }

        vy -= gravity
        ny += vy

        if (ny <= floorSupport) {
            ny = floorSupport
            vy = 0f
            grounded = true
        }

        // Respawn if fell into the void
        if (ny < -4f) {
            nx = 4.5f
            nz = 4.5f
            ny = 6.0f
            vy = 0f
            grounded = false
        }

        val isMoving = moveDx != 0f || moveDz != 0f
        val newWalkPhase = if (isMoving) (state.walkPhase + if (hasTurbo) 0.32f else 0.2f) else 0f

        val updatedParticles = state.particles
            .map { p ->
                p.copy(
                    x = p.x + p.vx,
                    y = p.y + p.vy,
                    z = p.z + p.vz,
                    vy = p.vy - 0.015f,
                    life = p.life - 0.05f
                )
            }
            .filter { it.life > 0f }

        return state.copy(
            playerX = nx,
            playerY = ny,
            playerZ = nz,
            playerVy = vy,
            isGrounded = grounded,
            walkPhase = newWalkPhase,
            particles = updatedParticles
        )
    }

    private fun highestSupportY(
        blocks: Map<VoxelCoord, BlockType>,
        gx: Int,
        gz: Int,
        currentY: Float
    ): Float {
        var top = -10f
        for (y in 0 until WorldGenerator.MAX_HEIGHT) {
            val b = blocks[VoxelCoord(gx, y, gz)]
            if (b != null && b != BlockType.AIR && b != BlockType.WATER) {
                if (y + 1 <= currentY + 1.15f) {
                    top = (y + 1).toFloat()
                }
            }
        }
        return top
    }
}
