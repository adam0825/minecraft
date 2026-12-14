package com.example.model

import androidx.compose.ui.graphics.Color

enum class BlockType(
    val id: Int,
    val displayName: String,
    val topColor: Color,
    val leftColor: Color,
    val rightColor: Color,
    val isTranslucent: Boolean = false,
    val isEmissive: Boolean = false
) {
    AIR(0, "Air", Color.Transparent, Color.Transparent, Color.Transparent),
    GRASS(1, "Grass", Color(0xFF34D399), Color(0xFF854D27), Color(0xFF6B3D1E)),
    DIRT(2, "Dirt", Color(0xFF9A5B32), Color(0xFF7D4825), Color(0xFF63371B)),
    STONE(3, "Stone", Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFF475569)),
    OAK_LOG(4, "Oak Wood", Color(0xFFB47B44), Color(0xFF7C4E29), Color(0xFF5E391D)),
    LEAVES(5, "Leaves", Color(0xFF22C55E), Color(0xFF16A34A), Color(0xFF15803D)),
    WATER(6, "Water", Color(0xCC22D3EE), Color(0xAA0891B2), Color(0xAA0E7490), isTranslucent = true),
    DIAMOND_ORE(7, "Diamond", Color(0xFF38BDF8), Color(0xFF475569), Color(0xFF334155), isEmissive = true),
    GLOWSTONE(8, "Glowstone", Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFD97706), isEmissive = true),
    GOLD_BLOCK(9, "Gold", Color(0xFFFACC15), Color(0xFFEAB308), Color(0xFFCA8A04)),
    OBSIDIAN(10, "Obsidian", Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF0F172A)),
    TNT(11, "TNT", Color(0xFFEF4444), Color(0xFFDC2626), Color(0xFF991B1B), isEmissive = true),
    GLASS(12, "Glass", Color(0x99BAE6FD), Color(0x667DD3FC), Color(0x6638BDF8), isTranslucent = true);

    companion object {
        val hotbarBlocks: List<BlockType> = listOf(
            GRASS, STONE, OAK_LOG, LEAVES, DIAMOND_ORE, GLOWSTONE, GOLD_BLOCK, OBSIDIAN, TNT, WATER, GLASS
        )
    }
}

enum class WorldPreset(val title: String, val subtitle: String) {
    SKY_ISLAND("Sky Sanctuary", "Floating emerald island with crystal spring"),
    EMERALD_VALLEY("Emerald Keep", "Stone watchtower & oak grove"),
    OBSIDIAN_CITADEL("Obsidian Spire", "Nether-forged citadel with glowstone"),
    FLAT_STUDIO("Builder Plaza", "Open stone courtyard ready for pixel art")
}

data class VoxelCoord(val x: Int, val y: Int, val z: Int)
