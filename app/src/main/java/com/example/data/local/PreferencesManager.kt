package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CuratedSkinsCatalog
import com.example.model.WorldPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "craftvault_prefs")

class PreferencesManager(private val context: Context) {
    private object Keys {
        val EQUIPPED_SKIN_ID = stringPreferencesKey("equipped_skin_id")
        val ACTIVE_MOD_IDS = stringSetPreferencesKey("active_mod_ids")
        val WORLD_PRESET = stringPreferencesKey("world_preset")
    }

    val equippedSkinId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.EQUIPPED_SKIN_ID] ?: CuratedSkinsCatalog.defaultSkins.first().id
    }

    val activeSandboxModIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_MOD_IDS] ?: emptySet()
    }

    val selectedWorldPreset: Flow<WorldPreset> = context.dataStore.data.map { prefs ->
        val saved = prefs[Keys.WORLD_PRESET]
        WorldPreset.entries.find { it.name == saved } ?: WorldPreset.SKY_ISLAND
    }

    suspend fun setEquippedSkinId(skinId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EQUIPPED_SKIN_ID] = skinId
        }
    }

    suspend fun toggleSandboxMod(modId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ACTIVE_MOD_IDS] ?: emptySet()
            prefs[Keys.ACTIVE_MOD_IDS] = if (modId in current) current - modId else current + modId
        }
    }

    suspend fun setWorldPreset(preset: WorldPreset) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WORLD_PRESET] = preset.name
        }
    }
}
