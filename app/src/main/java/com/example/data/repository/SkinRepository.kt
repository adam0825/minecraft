package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.local.CraftVaultDao
import com.example.data.local.DownloadedSkinEntity
import com.example.model.CuratedSkinsCatalog
import com.example.model.MinecraftSkinPngGenerator
import com.example.model.SkinCategory
import com.example.model.VoxelSkin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class SkinRepository(
    private val context: Context,
    private val dao: CraftVaultDao,
    private val okHttpClient: OkHttpClient
) {
    private val customFetchedSkins = MutableStateFlow<List<VoxelSkin>>(emptyList())

    val allSkinsFlow: Flow<List<VoxelSkin>> = combine(
        dao.observeDownloadedSkins(),
        customFetchedSkins
    ) { downloadedEntities, fetchedList ->
        val downloadedMap = downloadedEntities.associateBy { it.id }

        val mergedCurated = CuratedSkinsCatalog.defaultSkins.map { skin ->
            val saved = downloadedMap[skin.id]
            if (saved != null) {
                skin.copy(isDownloaded = true, localFilePath = saved.localFilePath)
            } else {
                skin
            }
        }

        val curatedIds = mergedCurated.map { it.id }.toSet()
        val extraSaved = downloadedEntities
            .filter { it.id !in curatedIds }
            .map { entity -> entity.toDomain() }

        val extraIds = extraSaved.map { it.id }.toSet()
        val extraFetched = fetchedList.filter { it.id !in curatedIds && it.id !in extraIds }

        extraSaved + extraFetched + mergedCurated
    }

    suspend fun lookupPlayerSkin(username: String): Result<VoxelSkin> = withContext(Dispatchers.IO) {
        val cleanName = username.trim().replace(Regex("[^A-Za-z0-9_]"), "")
        if (cleanName.length < 3 || cleanName.length > 16) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid 3–16 character player name."))
        }

        val url = "https://minotar.net/skin/$cleanName"
        try {
            val request = Request.Builder().url(url).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("Player \"$cleanName\" not found (HTTP ${response.code})."))
                }
                val bytes = response.body?.bytes()
                    ?: return@withContext Result.failure(Exception("Empty skin response."))
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?: return@withContext Result.failure(Exception("Invalid PNG skin data."))

                val sampled = sampleColorsFromMinecraftSkin(cleanName, url, bitmap)
                customFetchedSkins.value = listOf(sampled) + customFetchedSkins.value.filterNot { it.id == sampled.id }
                Result.success(sampled)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Could not reach skin lookup service: ${e.localizedMessage ?: "Network error"}"))
        }
    }

    suspend fun downloadSkin(skin: VoxelSkin): Result<File> = withContext(Dispatchers.IO) {
        try {
            val skinsDir = File(context.filesDir, "skins").apply { mkdirs() }
            val outFile = File(skinsDir, "${skin.id}.png")

            var downloadedBitmap: Bitmap? = null
            if (!skin.remotePngUrl.isNullOrBlank()) {
                val request = Request.Builder().url(skin.remotePngUrl).build()
                runCatching {
                    okHttpClient.newCall(request).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val bytes = resp.body?.bytes()
                            if (bytes != null) {
                                downloadedBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            }
                        }
                    }
                }
            }

            val finalBitmap = downloadedBitmap ?: MinecraftSkinPngGenerator.generateSkinBitmap(skin)
            FileOutputStream(outFile).use { fos ->
                finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }

            dao.insertDownloadedSkin(
                DownloadedSkinEntity(
                    id = skin.id,
                    name = skin.name,
                    author = skin.author,
                    categoryName = skin.category.name,
                    skinTone = skin.skinTone,
                    hairColor = skin.hairColor,
                    shirtColor = skin.shirtColor,
                    accentColor = skin.accentColor,
                    pantsColor = skin.pantsColor,
                    shoeColor = skin.shoeColor,
                    eyeColor = skin.eyeColor,
                    hasVisor = skin.hasVisor,
                    hasCrown = skin.hasCrown,
                    hasHood = skin.hasHood,
                    capeColor = skin.capeColor,
                    remotePngUrl = skin.remotePngUrl,
                    localFilePath = outFile.absolutePath
                )
            )
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportSkinToGallery(skin: VoxelSkin): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val fileResult = downloadSkin(skin).getOrThrow()
            val bytes = fileResult.readBytes()
            val fileName = "${skin.name.replace(" ", "_").lowercase()}_skin.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/CraftVaultSkins")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext Result.failure(Exception("Unable to create MediaStore entry."))
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                Result.success(uri)
            } else {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    fileResult
                )
                Result.success(uri)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getShareUri(skin: VoxelSkin): Uri? {
        val path = skin.localFilePath ?: return null
        val file = File(path)
        if (!file.exists()) return null
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    suspend fun removeDownloadedSkin(skinId: String) = withContext(Dispatchers.IO) {
        val file = File(File(context.filesDir, "skins"), "$skinId.png")
        if (file.exists()) file.delete()
        dao.deleteDownloadedSkin(skinId)
    }

    private fun sampleColorsFromMinecraftSkin(username: String, url: String, bmp: Bitmap): VoxelSkin {
        fun safePixel(x: Int, y: Int, fallback: Long): Long {
            if (x >= bmp.width || y >= bmp.height) return fallback
            val c = bmp.getPixel(x, y)
            return if (android.graphics.Color.alpha(c) < 128) fallback else (c.toLong() and 0xFFFFFFFFL)
        }

        val skinTone = safePixel(11, 13, 0xFFE8BE9E)
        val hair = safePixel(11, 9, 0xFF27272A)
        val shirt = safePixel(23, 24, 0xFF059669)
        val accent = safePixel(24, 22, 0xFF22D3EE)
        val pants = safePixel(5, 22, 0xFF1E293B)
        val shoe = safePixel(5, 30, 0xFF0F172A)
        val eye = safePixel(10, 11, 0xFF0EA5E9)

        return VoxelSkin(
            id = "player_${username.lowercase()}",
            name = username,
            author = "Mojang Lookup",
            category = SkinCategory.BUILDER,
            skinTone = skinTone,
            hairColor = hair,
            shirtColor = shirt,
            accentColor = accent,
            pantsColor = pants,
            shoeColor = shoe,
            eyeColor = eye,
            remotePngUrl = url,
            downloadsCount = 1
        )
    }

    private fun DownloadedSkinEntity.toDomain(): VoxelSkin {
        return VoxelSkin(
            id = id,
            name = name,
            author = author,
            category = SkinCategory.entries.find { it.name == categoryName } ?: SkinCategory.BUILDER,
            skinTone = skinTone,
            hairColor = hairColor,
            shirtColor = shirtColor,
            accentColor = accentColor,
            pantsColor = pantsColor,
            shoeColor = shoeColor,
            eyeColor = eyeColor,
            hasVisor = hasVisor,
            hasCrown = hasCrown,
            hasHood = hasHood,
            capeColor = capeColor,
            remotePngUrl = remotePngUrl,
            isDownloaded = true,
            localFilePath = localFilePath
        )
    }
}
