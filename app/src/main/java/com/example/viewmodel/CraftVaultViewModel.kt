package com.example.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesManager
import com.example.data.repository.ModRepository
import com.example.data.repository.SkinRepository
import com.example.model.BlockType
import com.example.model.CuratedSkinsCatalog
import com.example.model.ModCategory
import com.example.model.ModItem
import com.example.model.SandboxModEffect
import com.example.model.SkinCategory
import com.example.model.VoxelCoord
import com.example.model.VoxelSkin
import com.example.model.WorldPreset
import com.example.sandbox.BlastParticle
import com.example.sandbox.SandboxPhysics
import com.example.sandbox.SandboxState
import com.example.sandbox.WorldGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class CraftVaultUiState(
    val skins: List<VoxelSkin> = CuratedSkinsCatalog.defaultSkins,
    val selectedSkinCategory: SkinCategory = SkinCategory.ALL,
    val skinSearchQuery: String = "",
    val equippedSkinId: String = CuratedSkinsCatalog.defaultSkins.first().id,
    val playerLookupLoading: Boolean = false,
    val mods: List<ModItem> = emptyList(),
    val selectedModCategory: ModCategory = ModCategory.ALL,
    val modSearchQuery: String = "",
    val isLoadingMods: Boolean = false,
    val modsError: String? = null,
    val downloadingIds: Set<String> = emptySet(),
    val statusMessage: String? = null
) {
    val equippedSkin: VoxelSkin
        get() = skins.find { it.id == equippedSkinId } ?: skins.firstOrNull()
            ?: CuratedSkinsCatalog.defaultSkins.first()

    val activeSandboxEffects: Set<SandboxModEffect>
        get() = mods.filter { it.isEnabledInSandbox && it.sandboxEffect != null }
            .mapNotNull { it.sandboxEffect }
            .toSet()

    val downloadedSkinsCount: Int get() = skins.count { it.isDownloaded }
    val downloadedModsCount: Int get() = mods.count { it.isDownloaded }
}

class CraftVaultViewModel(
    private val skinRepository: SkinRepository,
    private val modRepository: ModRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _selectedSkinCategory = MutableStateFlow(SkinCategory.ALL)
    private val _skinSearchQuery = MutableStateFlow("")
    private val _playerLookupLoading = MutableStateFlow(false)

    private val _selectedModCategory = MutableStateFlow(ModCategory.ALL)
    private val _modSearchQuery = MutableStateFlow("")
    private val _isLoadingMods = MutableStateFlow(false)
    private val _modsError = MutableStateFlow<String?>(null)
    private val _downloadingIds = MutableStateFlow<Set<String>>(emptySet())
    private val _statusMessage = MutableStateFlow<String?>(null)

    private val _sandboxState = MutableStateFlow(SandboxState())
    val sandboxState: StateFlow<SandboxState> = _sandboxState.asStateFlow()

    val uiState: StateFlow<CraftVaultUiState> = combine(
        skinRepository.allSkinsFlow,
        preferencesManager.equippedSkinId,
        modRepository.observeMods(preferencesManager.activeSandboxModIds),
        _selectedSkinCategory,
        _skinSearchQuery,
        _playerLookupLoading,
        _selectedModCategory,
        _modSearchQuery,
        _isLoadingMods,
        _modsError,
        _downloadingIds,
        _statusMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        CraftVaultUiState(
            skins = values[0] as List<VoxelSkin>,
            equippedSkinId = values[1] as String,
            mods = values[2] as List<ModItem>,
            selectedSkinCategory = values[3] as SkinCategory,
            skinSearchQuery = values[4] as String,
            playerLookupLoading = values[5] as Boolean,
            selectedModCategory = values[6] as ModCategory,
            modSearchQuery = values[7] as String,
            isLoadingMods = values[8] as Boolean,
            modsError = values[9] as String?,
            downloadingIds = values[10] as Set<String>,
            statusMessage = values[11] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CraftVaultUiState()
    )

    init {
        refreshMods()
        viewModelScope.launch {
            preferencesManager.selectedWorldPreset.collect { preset ->
                if (_sandboxState.value.preset != preset && _sandboxState.value.blocksPlacedCount == 0) {
                    _sandboxState.value = SandboxState(
                        preset = preset,
                        blocks = WorldGenerator.generate(preset)
                    )
                }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun selectSkinCategory(category: SkinCategory) {
        _selectedSkinCategory.value = category
    }

    fun updateSkinSearch(query: String) {
        _skinSearchQuery.value = query
    }

    fun lookupMojangPlayer(username: String) {
        viewModelScope.launch {
            _playerLookupLoading.value = true
            val result = skinRepository.lookupPlayerSkin(username)
            _playerLookupLoading.value = false
            result.onSuccess { skin ->
                _statusMessage.value = "Loaded player skin for ${skin.name}"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Unable to look up skin"
            }
        }
    }

    fun downloadAndEquipSkin(skin: VoxelSkin) {
        viewModelScope.launch {
            _downloadingIds.update { it + skin.id }
            val result = skinRepository.downloadSkin(skin)
            _downloadingIds.update { it - skin.id }
            result.onSuccess {
                preferencesManager.setEquippedSkinId(skin.id)
                _statusMessage.value = "${skin.name} downloaded & equipped!"
            }.onFailure { err ->
                _statusMessage.value = "Download error: ${err.localizedMessage}"
            }
        }
    }

    fun equipSkin(skin: VoxelSkin) {
        viewModelScope.launch {
            preferencesManager.setEquippedSkinId(skin.id)
            _statusMessage.value = "Equipped ${skin.name} for Sandbox"
        }
    }

    fun exportSkinToGallery(skin: VoxelSkin) {
        viewModelScope.launch {
            _downloadingIds.update { it + skin.id }
            val result = skinRepository.exportSkinToGallery(skin)
            _downloadingIds.update { it - skin.id }
            result.onSuccess {
                _statusMessage.value = "Saved 64x64 PNG to Pictures/CraftVaultSkins"
            }.onFailure { err ->
                _statusMessage.value = "Export failed: ${err.localizedMessage}"
            }
        }
    }

    fun getSkinShareUri(skin: VoxelSkin): Uri? = skinRepository.getShareUri(skin)

    fun selectModCategory(category: ModCategory) {
        _selectedModCategory.value = category
        refreshMods()
    }

    fun updateModSearch(query: String) {
        _modSearchQuery.value = query
    }

    fun refreshMods() {
        viewModelScope.launch {
            _isLoadingMods.value = true
            _modsError.value = null
            val res = modRepository.fetchModrinthMods(
                query = _modSearchQuery.value,
                category = _selectedModCategory.value
            )
            _isLoadingMods.value = false
            res.onFailure { err ->
                _modsError.value = "Modrinth sync offline: ${err.localizedMessage ?: "Check connection"}"
            }
        }
    }

    fun downloadMod(mod: ModItem) {
        viewModelScope.launch {
            _downloadingIds.update { it + mod.id }
            val result = modRepository.downloadMod(mod)
            _downloadingIds.update { it - mod.id }
            result.onSuccess { file ->
                if (mod.sandboxEffect != null && !mod.isEnabledInSandbox) {
                    preferencesManager.toggleSandboxMod(mod.id)
                    _statusMessage.value = "${mod.title} downloaded & activated in Sandbox!"
                } else {
                    _statusMessage.value = "Saved ${file.name} (${file.length() / 1024} KB)"
                }
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Mod download failed"
            }
        }
    }

    fun toggleSandboxMod(mod: ModItem) {
        viewModelScope.launch {
            if (!mod.isDownloaded) {
                downloadMod(mod)
            } else {
                preferencesManager.toggleSandboxMod(mod.id)
                val nextState = if (mod.isEnabledInSandbox) "disabled" else "enabled"
                _statusMessage.value = "${mod.title} $nextState"
            }
        }
    }

    fun getModShareUri(mod: ModItem): Uri? = modRepository.getShareUri(mod)

    fun createCustomSkin(
        name: String,
        shirtColor: Long,
        accentColor: Long,
        hairColor: Long,
        hasVisor: Boolean,
        hasCrown: Boolean
    ) {
        val cleanName = name.trim().ifBlank { "Custom Crafter" }
        val custom = VoxelSkin(
            id = "custom_${System.currentTimeMillis()}",
            name = cleanName,
            author = "You",
            category = SkinCategory.BUILDER,
            skinTone = 0xFFE8BE9E,
            hairColor = hairColor,
            shirtColor = shirtColor,
            accentColor = accentColor,
            pantsColor = 0xFF1E293B,
            shoeColor = 0xFF0F172A,
            eyeColor = accentColor,
            hasVisor = hasVisor,
            hasCrown = hasCrown,
            capeColor = accentColor
        )
        downloadAndEquipSkin(custom)
    }

    // --- Sandbox Game Controls ---
    fun stepSandboxPhysics(moveDx: Float, moveDz: Float, jumpPressed: Boolean) {
        val effects = uiState.value.activeSandboxEffects
        _sandboxState.update { current ->
            SandboxPhysics.step(current, moveDx, moveDz, jumpPressed, effects)
        }
    }

    fun rotateSandboxCamera() {
        _sandboxState.update { it.copy(cameraRotation = (it.cameraRotation + 1) % 4) }
    }

    fun selectSandboxBlock(block: BlockType) {
        _sandboxState.update { it.copy(selectedBlock = block, isBreakMode = false) }
    }

    fun toggleBreakMode(breakMode: Boolean) {
        _sandboxState.update { it.copy(isBreakMode = breakMode) }
    }

    fun loadWorldPreset(preset: WorldPreset) {
        viewModelScope.launch {
            preferencesManager.setWorldPreset(preset)
            _sandboxState.value = SandboxState(
                preset = preset,
                blocks = WorldGenerator.generate(preset)
            )
            _statusMessage.value = "Loaded ${preset.title}"
        }
    }

    fun interactWithVoxel(coord: VoxelCoord) {
        val effects = uiState.value.activeSandboxEffects
        _sandboxState.update { state ->
            val mutable = state.blocks.toMutableMap()
            if (state.isBreakMode) {
                val targetBlock = mutable[coord] ?: return@update state
                if (coord.y == 0) return@update state // keep bedrock base

                if (targetBlock == BlockType.TNT && SandboxModEffect.TNT_CHAIN in effects) {
                    val particles = mutableListOf<BlastParticle>()
                    for (dx in -1..1) for (dy in -1..1) for (dz in -1..1) {
                        val c = VoxelCoord(coord.x + dx, (coord.y + dy).coerceAtLeast(1), coord.z + dz)
                        val removed = mutable.remove(c)
                        if (removed != null) {
                            repeat(3) {
                                particles += BlastParticle(
                                    x = c.x + 0.5f,
                                    y = c.y + 0.5f,
                                    z = c.z + 0.5f,
                                    vx = (Random.nextFloat() - 0.5f) * 0.25f,
                                    vy = Random.nextFloat() * 0.28f + 0.08f,
                                    vz = (Random.nextFloat() - 0.5f) * 0.25f,
                                    color = removed.topColor,
                                    life = 1.0f
                                )
                            }
                        }
                    }
                    return@update state.copy(
                        blocks = mutable,
                        blocksBrokenCount = state.blocksBrokenCount + 1,
                        particles = (state.particles + particles).takeLast(60)
                    )
                }

                mutable.remove(coord)
                val burst = List(6) {
                    BlastParticle(
                        x = coord.x + 0.5f,
                        y = coord.y + 0.5f,
                        z = coord.z + 0.5f,
                        vx = (Random.nextFloat() - 0.5f) * 0.16f,
                        vy = Random.nextFloat() * 0.18f + 0.05f,
                        vz = (Random.nextFloat() - 0.5f) * 0.16f,
                        color = targetBlock.topColor,
                        life = 0.85f
                    )
                }
                state.copy(
                    blocks = mutable,
                    blocksBrokenCount = state.blocksBrokenCount + 1,
                    particles = (state.particles + burst).takeLast(60)
                )
            } else {
                val placeCoord = VoxelCoord(coord.x, (coord.y + 1).coerceAtMost(WorldGenerator.MAX_HEIGHT - 1), coord.z)
                if (placeCoord in mutable) return@update state
                val blockToPlace = if (SandboxModEffect.EMERALD_TOUCH in effects && state.selectedBlock == BlockType.STONE) {
                    BlockType.DIAMOND_ORE
                } else {
                    state.selectedBlock
                }
                mutable[placeCoord] = blockToPlace
                state.copy(
                    blocks = mutable,
                    blocksPlacedCount = state.blocksPlacedCount + 1
                )
            }
        }
    }

    fun placeBlockNearPlayer() {
        val effects = uiState.value.activeSandboxEffects
        _sandboxState.update { state ->
            val px = kotlin.math.floor(state.playerX).toInt().coerceIn(0, WorldGenerator.GRID_SIZE - 1)
            val pz = kotlin.math.floor(state.playerZ).toInt().coerceIn(0, WorldGenerator.GRID_SIZE - 1)
            val py = kotlin.math.floor(state.playerY).toInt().coerceIn(1, WorldGenerator.MAX_HEIGHT - 1)
            val mutable = state.blocks.toMutableMap()
            val target = VoxelCoord(px, py, pz)
            val blockToPlace = if (SandboxModEffect.EMERALD_TOUCH in effects && state.selectedBlock == BlockType.STONE) {
                BlockType.DIAMOND_ORE
            } else {
                state.selectedBlock
            }
            mutable[target] = blockToPlace
            state.copy(
                blocks = mutable,
                playerY = (py + 1).toFloat(),
                blocksPlacedCount = state.blocksPlacedCount + 1
            )
        }
    }

    class Factory(
        private val skinRepository: SkinRepository,
        private val modRepository: ModRepository,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CraftVaultViewModel(skinRepository, modRepository, preferencesManager) as T
        }
    }
}
