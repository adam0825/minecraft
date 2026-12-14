package com.example.model

enum class ModCategory(val label: String, val modrinthFacet: String?) {
    ALL("All", null),
    SANDBOX("Playable Mods", null),
    MODS("Mods", "project_type:mod"),
    RESOURCE_PACKS("Textures", "project_type:resourcepack"),
    SHADERS("Shaders", "project_type:shader"),
    DATAPACKS("Datapacks", "project_type:datapack")
}

enum class SandboxModEffect(val badge: String, val summary: String) {
    MOON_GRAVITY("Low Gravity", "2.2x higher jumps & slow glide"),
    TURBO_SPRINT("Turbo Stride", "Double movement speed in sandbox"),
    TNT_CHAIN("Mega TNT", "Placing & tapping TNT sparks wide blasts"),
    NIGHT_AURORA("Aurora Glow", "Glowing crystals & neon twilight sky"),
    EMERALD_TOUCH("Midas Emerald", "Turns mined stone into emerald & diamond"),
    FLY_BUILDER("Sky Builder", "Hover-step across gaps while building")
}

data class ModItem(
    val id: String,
    val slug: String,
    val title: String,
    val description: String,
    val author: String,
    val categories: List<String>,
    val downloads: Int,
    val iconUrl: String?,
    val gameVersions: List<String>,
    val projectType: String,
    val latestVersionNumber: String? = null,
    val downloadUrl: String? = null,
    val fileName: String? = null,
    val fileSizeBytes: Long = 0L,
    val sandboxEffect: SandboxModEffect? = null,
    val isDownloaded: Boolean = false,
    val isEnabledInSandbox: Boolean = false,
    val localFilePath: String? = null
)

object CuratedSandboxMods {
    val builtinMods: List<ModItem> = listOf(
        ModItem(
            id = "sandbox_moon_gravity",
            slug = "lunar-leap-physics",
            title = "Lunar Leap Physics",
            description = "Rewrites sandbox gravity to 0.42G so your hero soars across floating islands and tall towers effortlessly.",
            author = "CraftVault Labs",
            categories = listOf("Physics", "Sandbox"),
            downloads = 128400,
            iconUrl = null,
            gameVersions = listOf("1.21.4", "Sandbox"),
            projectType = "sandbox",
            latestVersionNumber = "v2.4.0",
            fileName = "lunar_leap_physics_2.4.mcpack",
            fileSizeBytes = 248000,
            sandboxEffect = SandboxModEffect.MOON_GRAVITY
        ),
        ModItem(
            id = "sandbox_turbo_stride",
            slug = "hyper-stride-boots",
            title = "Hyper Stride Boots",
            description = "Boosts character traversal speed and snappy step-climbing across steep voxel cliffs.",
            author = "CraftVault Labs",
            categories = listOf("Movement", "Sandbox"),
            downloads = 94150,
            iconUrl = null,
            gameVersions = listOf("1.21.4", "Sandbox"),
            projectType = "sandbox",
            latestVersionNumber = "v1.8.2",
            fileName = "hyper_stride_boots_1.8.mcpack",
            fileSizeBytes = 164000,
            sandboxEffect = SandboxModEffect.TURBO_SPRINT
        ),
        ModItem(
            id = "sandbox_tnt_chain",
            slug = "mega-tnt-overdrive",
            title = "Mega TNT Overdrive",
            description = "Supercharges TNT blocks in the sandbox—tapping TNT triggers a crater blast that carves terrain instantly.",
            author = "RedstoneWorks",
            categories = listOf("Explosives", "Sandbox"),
            downloads = 215800,
            iconUrl = null,
            gameVersions = listOf("1.21.4", "Sandbox"),
            projectType = "sandbox",
            latestVersionNumber = "v3.1.0",
            fileName = "mega_tnt_overdrive_3.1.mcpack",
            fileSizeBytes = 412000,
            sandboxEffect = SandboxModEffect.TNT_CHAIN
        ),
        ModItem(
            id = "sandbox_night_aurora",
            slug = "aurora-crystal-shaders",
            title = "Aurora Crystal Shaders",
            description = "Transforms the sandbox sky into a deep starlit aurora with luminous cyan & emerald crystal block highlights.",
            author = "LumenVoxel",
            categories = listOf("Shaders", "Sandbox"),
            downloads = 176320,
            iconUrl = null,
            gameVersions = listOf("1.21.4", "Sandbox"),
            projectType = "shader",
            latestVersionNumber = "v4.0.1",
            fileName = "aurora_crystal_shaders_4.0.zip",
            fileSizeBytes = 1240000,
            sandboxEffect = SandboxModEffect.NIGHT_AURORA
        ),
        ModItem(
            id = "sandbox_emerald_touch",
            slug = "diamond-vein-fortune",
            title = "Diamond Vein Fortune",
            description = "Every block you place or refine gets enriched—stone turns to gleaming Diamond Ore & Gold in your build kit.",
            author = "OreCraft",
            categories = listOf("Ores", "Sandbox"),
            downloads = 88540,
            iconUrl = null,
            gameVersions = listOf("1.21.4", "Sandbox"),
            projectType = "sandbox",
            latestVersionNumber = "v1.5.0",
            fileName = "diamond_vein_fortune_1.5.mcpack",
            fileSizeBytes = 198000,
            sandboxEffect = SandboxModEffect.EMERALD_TOUCH
        ),
        ModItem(
            id = "sandbox_fly_builder",
            slug = "sky-architect-wings",
            title = "Sky Architect Wings",
            description = "Lets you walk safely out over empty sky gaps with an energy bridge platform while building sky castles.",
            author = "AetherForge",
            categories = listOf("Builder", "Sandbox"),
            downloads = 143900,
            iconUrl = null,
            gameVersions = listOf("1.21.4", "Sandbox"),
            projectType = "sandbox",
            latestVersionNumber = "v2.0.3",
            fileName = "sky_architect_wings_2.0.mcpack",
            fileSizeBytes = 310000,
            sandboxEffect = SandboxModEffect.FLY_BUILDER
        )
    )
}
