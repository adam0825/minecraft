package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CraftVaultDao {
    @Query("SELECT * FROM downloaded_skins ORDER BY downloadedAt DESC")
    fun observeDownloadedSkins(): Flow<List<DownloadedSkinEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedSkin(skin: DownloadedSkinEntity)

    @Query("DELETE FROM downloaded_skins WHERE id = :skinId")
    suspend fun deleteDownloadedSkin(skinId: String)

    @Query("SELECT * FROM downloaded_mods ORDER BY downloadedAt DESC")
    fun observeDownloadedMods(): Flow<List<DownloadedModEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedMod(mod: DownloadedModEntity)

    @Query("DELETE FROM downloaded_mods WHERE id = :modId")
    suspend fun deleteDownloadedMod(modId: String)
}
