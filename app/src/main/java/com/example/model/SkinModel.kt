package com.example.model

import androidx.compose.ui.graphics.Color

enum class SkinCategory(val label: String) {
    ALL("All"),
    KNIGHT("Knights"),
    CYBER("Cyber"),
    SPACE("Space"),
    MOBS("Creatures"),
    NINJA("Stealth"),
    BUILDER("Builders")
}

data class VoxelSkin(
    val id: String,
    val name: String,
    val author: String,
    val category: SkinCategory,
    val skinTone: Long,
    val hairColor: Long,
    val shirtColor: Long,
    val accentColor: Long,
    val pantsColor: Long,
    val shoeColor: Long,
    val eyeColor: Long,
    val hasVisor: Boolean = false,
    val hasCrown: Boolean = false,
    val hasHood: Boolean = false,
    val capeColor: Long? = null,
    val downloadsCount: Int = 1240,
    val remotePngUrl: String? = null,
    val isDownloaded: Boolean = false,
    val localFilePath: String? = null
) {
    val skinComposeColor: Color get() = Color(skinTone)
    val hairComposeColor: Color get() = Color(hairColor)
    val shirtComposeColor: Color get() = Color(shirtColor)
    val accentComposeColor: Color get() = Color(accentColor)
    val pantsComposeColor: Color get() = Color(pantsColor)
    val shoeComposeColor: Color get() = Color(shoeColor)
    val eyeComposeColor: Color get() = Color(eyeColor)
    val capeComposeColor: Color? get() = capeColor?.let { Color(it) }
}

object CuratedSkinsCatalog {
    val defaultSkins: List<VoxelSkin> = listOf(
        VoxelSkin(
            id = "skin_emerald_warden",
            name = "Emerald Warden",
            author = "CraftVault Studio",
            category = SkinCategory.KNIGHT,
            skinTone = 0xFFE8BE9E,
            hairColor = 0xFF1F2937,
            shirtColor = 0xFF059669,
            accentColor = 0xFF34D399,
            pantsColor = 0xFF1E293B,
            shoeColor = 0xFF0F172A,
            eyeColor = 0xFF10B981,
            hasCrown = true,
            capeColor = 0xFF065F46,
            downloadsCount = 48210
        ),
        VoxelSkin(
            id = "skin_neon_netrunner",
            name = "Neon Netrunner",
            author = "VoxelByte",
            category = SkinCategory.CYBER,
            skinTone = 0xFFF1C9A5,
            hairColor = 0xFF0F172A,
            shirtColor = 0xFF18181B,
            accentColor = 0xFF22D3EE,
            pantsColor = 0xFF1E1B4B,
            shoeColor = 0xFF06B6D4,
            eyeColor = 0xFF22D3EE,
            hasVisor = true,
            capeColor = 0xFF7C3AED,
            downloadsCount = 39420
        ),
        VoxelSkin(
            id = "skin_solar_paladin",
            name = "Solar Paladin",
            author = "AetherForge",
            category = SkinCategory.KNIGHT,
            skinTone = 0xFFDFB08C,
            hairColor = 0xFF7C2D12,
            shirtColor = 0xFFF59E0B,
            accentColor = 0xFFFEF08A,
            pantsColor = 0xFF92400E,
            shoeColor = 0xFF451A03,
            eyeColor = 0xFF2563EB,
            hasCrown = true,
            capeColor = 0xFFDC2626,
            downloadsCount = 31900
        ),
        VoxelSkin(
            id = "skin_orbit_pioneer",
            name = "Orbit Pioneer",
            author = "NovaBlocks",
            category = SkinCategory.SPACE,
            skinTone = 0xFFEAC2A3,
            hairColor = 0xFF451A03,
            shirtColor = 0xFFF8FAFC,
            accentColor = 0xFFF97316,
            pantsColor = 0xFFE2E8F0,
            shoeColor = 0xFF475569,
            eyeColor = 0xFF0EA5E9,
            hasVisor = true,
            downloadsCount = 27840
        ),
        VoxelSkin(
            id = "skin_shadow_shinobi",
            name = "Shadow Shinobi",
            author = "KuroPixel",
            category = SkinCategory.NINJA,
            skinTone = 0xFFD9AE8E,
            hairColor = 0xFF09090B,
            shirtColor = 0xFF18181B,
            accentColor = 0xFFFF5A6E,
            pantsColor = 0xFF09090B,
            shoeColor = 0xFF27272A,
            eyeColor = 0xFFFF5A6E,
            hasHood = true,
            capeColor = 0xFF991B1B,
            downloadsCount = 44120
        ),
        VoxelSkin(
            id = "skin_moss_creeper",
            name = "Moss Guardian",
            author = "BiomeLab",
            category = SkinCategory.MOBS,
            skinTone = 0xFF4ADE80,
            hairColor = 0xFF166534,
            shirtColor = 0xFF22C55E,
            accentColor = 0xFF14532D,
            pantsColor = 0xFF15803D,
            shoeColor = 0xFF052E16,
            eyeColor = 0xFF09090B,
            downloadsCount = 52300
        ),
        VoxelSkin(
            id = "skin_redstone_engineer",
            name = "Redstone Maker",
            author = "GearCraft",
            category = SkinCategory.BUILDER,
            skinTone = 0xFFC68B63,
            hairColor = 0xFF292524,
            shirtColor = 0xFF991B1B,
            accentColor = 0xFFFBBF24,
            pantsColor = 0xFF334155,
            shoeColor = 0xFF57534E,
            eyeColor = 0xFF78350F,
            hasVisor = true,
            downloadsCount = 19650
        ),
        VoxelSkin(
            id = "skin_void_drifter",
            name = "Void Drifter",
            author = "EndStone",
            category = SkinCategory.MOBS,
            skinTone = 0xFF18181B,
            hairColor = 0xFF09090B,
            shirtColor = 0xFF27272A,
            accentColor = 0xFFC084FC,
            pantsColor = 0xFF18181B,
            shoeColor = 0xFF581C87,
            eyeColor = 0xFFE879F9,
            hasHood = true,
            capeColor = 0xFF6B21A8,
            downloadsCount = 36890
        ),
        VoxelSkin(
            id = "skin_prism_architect",
            name = "Prism Architect",
            author = "SkylineStudio",
            category = SkinCategory.BUILDER,
            skinTone = 0xFFF3CFB6,
            hairColor = 0xFF0284C7,
            shirtColor = 0xFF0F766E,
            accentColor = 0xFF2EEA8A,
            pantsColor = 0xFF1E293B,
            shoeColor = 0xFF0F172A,
            eyeColor = 0xFF0EA5E9,
            downloadsCount = 15480
        ),
        VoxelSkin(
            id = "skin_frost_cyber",
            name = "Glacier Synth",
            author = "CryoVoxel",
            category = SkinCategory.CYBER,
            skinTone = 0xFFE0F2FE,
            hairColor = 0xFF38BDF8,
            shirtColor = 0xFF0F172A,
            accentColor = 0xFF38BDF8,
            pantsColor = 0xFF1E3A8A,
            shoeColor = 0xFF0284C7,
            eyeColor = 0xFF7DD3FC,
            hasVisor = true,
            downloadsCount = 24710
        )
    )
}
