package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_skins")
data class DownloadedSkinEntity(
    @PrimaryKey val id: String,
    val name: String,
    val author: String,
    val categoryName: String,
    val skinTone: Long,
    val hairColor: Long,
    val shirtColor: Long,
    val accentColor: Long,
    val pantsColor: Long,
    val shoeColor: Long,
    val eyeColor: Long,
    val hasVisor: Boolean,
    val hasCrown: Boolean,
    val hasHood: Boolean,
    val capeColor: Long?,
    val remotePngUrl: String?,
    val localFilePath: String,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_mods")
data class DownloadedModEntity(
    @PrimaryKey val id: String,
    val slug: String,
    val title: String,
    val description: String,
    val author: String,
    val projectType: String,
    val iconUrl: String?,
    val versionNumber: String,
    val fileName: String,
    val fileSizeBytes: Long,
    val sandboxEffectName: String?,
    val localFilePath: String,
    val downloadedAt: Long = System.currentTimeMillis()
)
