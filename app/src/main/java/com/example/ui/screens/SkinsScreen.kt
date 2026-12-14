package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MinecraftSkinPngGenerator
import com.example.model.SkinCategory
import com.example.model.VoxelSkin
import com.example.ui.components.VoxelCharacterPreview
import com.example.viewmodel.CraftVaultUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkinsScreen(
    uiState: CraftVaultUiState,
    onSelectCategory: (SkinCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onLookupPlayer: (String) -> Unit,
    onDownloadAndEquip: (VoxelSkin) -> Unit,
    onExportToGallery: (VoxelSkin) -> Unit,
    onShareUri: (VoxelSkin) -> android.net.Uri?,
    onCreateCustomSkin: (String, Long, Long, Long, Boolean, Boolean) -> Unit,
    onPlayWithSkin: (VoxelSkin) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSkin by remember { mutableStateOf<VoxelSkin?>(null) }
    var showCreatorSheet by remember { mutableStateOf(false) }
    var playerUsernameInput by remember { mutableStateOf("") }

    val filteredSkins = remember(uiState.skins, uiState.selectedSkinCategory, uiState.skinSearchQuery) {
        uiState.skins.filter { skin ->
            val matchesCat = uiState.selectedSkinCategory == SkinCategory.ALL ||
                skin.category == uiState.selectedSkinCategory
            val matchesSearch = uiState.skinSearchQuery.isBlank() ||
                skin.name.contains(uiState.skinSearchQuery, ignoreCase = true) ||
                skin.author.contains(uiState.skinSearchQuery, ignoreCase = true)
            matchesCat && matchesSearch
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreatorSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("skins_create_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create custom skin")
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 80.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Banner & Mojang Player Lookup
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_skins_banner),
                                contentDescription = "Custom voxel skins showcase",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xE60C1310), Color(0x440C1310))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Custom Skins Vault",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "Download 64x64 PNGs or play in Sandbox",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD1FAE5)
                                )
                            }
                        }
                    }

                    // Search catalog
                    OutlinedTextField(
                        value = uiState.skinSearchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Filter skins by name or creator...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("skins_filter_input")
                    )

                    // Real Minecraft Player Skin Lookup
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = playerUsernameInput,
                            onValueChange = { playerUsernameInput = it },
                            placeholder = { Text("Fetch MC player skin (e.g. Notch)") },
                            leadingIcon = { Icon(Icons.Default.PersonSearch, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (playerUsernameInput.isNotBlank()) onLookupPlayer(playerUsernameInput)
                                }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("skins_player_lookup_input")
                        )
                        Button(
                            onClick = { onLookupPlayer(playerUsernameInput) },
                            enabled = playerUsernameInput.isNotBlank() && !uiState.playerLookupLoading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("skins_player_lookup_button")
                        ) {
                            if (uiState.playerLookupLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Fetch")
                            }
                        }
                    }

                    // Category chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SkinCategory.entries) { category ->
                            FilterChip(
                                selected = uiState.selectedSkinCategory == category,
                                onClick = { onSelectCategory(category) },
                                label = { Text(category.label) },
                                modifier = Modifier.testTag("skin_category_${category.name}")
                            )
                        }
                    }
                }
            }

            if (filteredSkins.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matching skins found. Try clearing filters or tap + to forge your own!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredSkins, key = { it.id }) { skin ->
                    val isEquipped = skin.id == uiState.equippedSkinId
                    val isDownloading = skin.id in uiState.downloadingIds
                    SkinGridCard(
                        skin = skin,
                        isEquipped = isEquipped,
                        isDownloading = isDownloading,
                        onClick = { selectedSkin = skin },
                        onQuickDownload = { onDownloadAndEquip(skin) }
                    )
                }
            }
        }
    }

    // Skin Detail Bottom Sheet
    selectedSkin?.let { activeSkin ->
        val freshSkin = uiState.skins.find { it.id == activeSkin.id } ?: activeSkin
        val isEquipped = freshSkin.id == uiState.equippedSkinId
        val skinBitmap = remember(freshSkin.id, freshSkin.shirtToneOrHash()) {
            MinecraftSkinPngGenerator.generateSkinBitmap(freshSkin).asImageBitmap()
        }

        ModalBottomSheet(
            onDismissRequest = { selectedSkin = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = freshSkin.name, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "by ${freshSkin.author} • ${freshSkin.category.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                bitmap = skinBitmap,
                                contentDescription = "64x64 Minecraft UV texture",
                                filterQuality = FilterQuality.None,
                                modifier = Modifier.size(44.dp)
                            )
                            Text("64×64 PNG", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Drag-to-rotate 2.5D Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                    contentAlignment = Alignment.Center
                ) {
                    VoxelCharacterPreview(
                        skin = freshSkin,
                        interactive = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    )
                    Text(
                        text = "Drag to rotate",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onDownloadAndEquip(freshSkin) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("skin_sheet_download_equip"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isEquipped) Icons.Default.Check else Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEquipped) "Equipped" else "Download & Equip")
                    }

                    Button(
                        onClick = {
                            onDownloadAndEquip(freshSkin)
                            selectedSkin = null
                            onPlayWithSkin(freshSkin)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("skin_sheet_play_now"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Now")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onExportToGallery(freshSkin) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("skin_sheet_save_gallery"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save PNG")
                    }

                    OutlinedButton(
                        onClick = {
                            val uri = onShareUri(freshSkin)
                            if (uri != null) {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/png"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Export Skin PNG"))
                            } else {
                                onExportToGallery(freshSkin)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("skin_sheet_share"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Custom Skin Studio Creator Sheet
    if (showCreatorSheet) {
        CustomSkinCreatorSheet(
            onDismiss = { showCreatorSheet = false },
            onSave = { name, shirt, accent, hair, visor, crown ->
                onCreateCustomSkin(name, shirt, accent, hair, visor, crown)
                showCreatorSheet = false
            }
        )
    }
}

private fun VoxelSkin.shirtToneOrHash(): Long = shirtColor xor accentColor xor hairColor

@Composable
private fun SkinGridCard(
    skin: VoxelSkin,
    isEquipped: Boolean,
    isDownloading: Boolean,
    onClick: () -> Unit,
    onQuickDownload: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isEquipped) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("skin_card_${skin.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentAlignment = Alignment.Center
            ) {
                VoxelCharacterPreview(
                    skin = skin,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
                Surface(
                    color = Color(0xAA0C1310),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = skin.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                IconButton(
                    onClick = onQuickDownload,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = if (skin.isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                            contentDescription = "Download skin",
                            tint = if (skin.isDownloaded) MaterialTheme.colorScheme.primary else Color.White
                        )
                    }
                }
            }

            Text(
                text = skin.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = skin.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isEquipped) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomSkinCreatorSheet(
    onDismiss: () -> Unit,
    onSave: (String, Long, Long, Long, Boolean, Boolean) -> Unit
) {
    var skinName by remember { mutableStateOf("Emerald Ranger") }
    var shirtColor by remember { mutableLongStateOf(0xFF059669) }
    var accentColor by remember { mutableLongStateOf(0xFF22D3EE) }
    var hairColor by remember { mutableLongStateOf(0xFF1F2937) }
    var hasVisor by remember { mutableStateOf(true) }
    var hasCrown by remember { mutableStateOf(false) }

    val previewSkin = remember(skinName, shirtColor, accentColor, hairColor, hasVisor, hasCrown) {
        VoxelSkin(
            id = "preview_custom",
            name = skinName,
            author = "You",
            category = com.example.model.SkinCategory.BUILDER,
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
    }

    val colorChoices = listOf(
        0xFF059669, 0xFF22D3EE, 0xFFF59E0B, 0xFFEF4444, 0xFF7C3AED, 0xFF18181B, 0xFFF8FAFC
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Skin Forge Studio", style = MaterialTheme.typography.headlineSmall)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentAlignment = Alignment.Center
            ) {
                VoxelCharacterPreview(
                    skin = previewSkin,
                    interactive = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }

            OutlinedTextField(
                value = skinName,
                onValueChange = { skinName = it },
                label = { Text("Skin Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ColorPickerRow("Armor / Tunic", colorChoices, shirtColor) { shirtColor = it }
            ColorPickerRow("Accent / Cape", colorChoices, accentColor) { accentColor = it }
            ColorPickerRow("Hair", colorChoices, hairColor) { hairColor = it }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Cyber Visor", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = hasVisor, onCheckedChange = { hasVisor = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Royal Crown", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = hasCrown, onCheckedChange = { hasCrown = it })
                }
            }

            Button(
                onClick = { onSave(skinName, shirtColor, accentColor, hairColor, hasVisor, hasCrown) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Forge, Save PNG & Equip")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ColorPickerRow(
    label: String,
    options: List<Long>,
    selected: Long,
    onSelect: (Long) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { hex ->
                val isChosen = hex == selected
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (isChosen) 2.5.dp else 1.dp,
                            color = if (isChosen) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(hex) }
                )
            }
        }
    }
}
