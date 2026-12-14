package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.CraftVaultDao
import com.example.data.local.DownloadedModEntity
import com.example.data.remote.ModrinthApi
import com.example.model.CuratedSandboxMods
import com.example.model.ModCategory
import com.example.model.ModItem
import com.example.model.SandboxModEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ModRepository(
    private val context: Context,
    private val dao: CraftVaultDao,
    private val api: ModrinthApi,
    private val okHttpClient: OkHttpClient
) {
    private val remoteModsFlow = MutableStateFlow<List<ModItem>>(emptyList())

    val downloadedModsFlow: Flow<List<DownloadedModEntity>> = dao.observeDownloadedMods()

    fun observeMods(activeModIdsFlow: Flow<Set<String>>): Flow<List<ModItem>> =
        combine(
            remoteModsFlow,
            dao.observeDownloadedMods(),
            activeModIdsFlow
        ) { remoteMods, downloadedEntities, activeIds ->
            val downloadedMap = downloadedEntities.associateBy { it.id }

            val builtins = CuratedSandboxMods.builtinMods.map { mod ->
                val saved = downloadedMap[mod.id]
                mod.copy(
                    isDownloaded = saved != null,
                    localFilePath = saved?.localFilePath,
                    isEnabledInSandbox = mod.id in activeIds
                )
            }

            val mergedRemote = remoteMods.map { mod ->
                val saved = downloadedMap[mod.id]
                mod.copy(
                    isDownloaded = saved != null,
                    localFilePath = saved?.localFilePath,
                    latestVersionNumber = saved?.versionNumber ?: mod.latestVersionNumber,
                    fileName = saved?.fileName ?: mod.fileName,
                    isEnabledInSandbox = mod.id in activeIds
                )
            }

            val knownIds = (builtins.map { it.id } + mergedRemote.map { it.id }).toSet()
            val offlineDownloaded = downloadedEntities
                .filter { it.id !in knownIds }
                .map { entity ->
                    ModItem(
                        id = entity.id,
                        slug = entity.slug,
                        title = entity.title,
                        description = entity.description,
                        author = entity.author,
                        categories = listOf(entity.projectType),
                        downloads = 0,
                        iconUrl = entity.iconUrl,
                        gameVersions = emptyList(),
                        projectType = entity.projectType,
                        latestVersionNumber = entity.versionNumber,
                        fileName = entity.fileName,
                        fileSizeBytes = entity.fileSizeBytes,
                        sandboxEffect = SandboxModEffect.entries.find { it.name == entity.sandboxEffectName },
                        isDownloaded = true,
                        isEnabledInSandbox = entity.id in activeIds,
                        localFilePath = entity.localFilePath
                    )
                }

            builtins + mergedRemote + offlineDownloaded
        }

    suspend fun fetchModrinthMods(
        query: String,
        category: ModCategory
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (category == ModCategory.SANDBOX) {
            return@withContext Result.success(Unit)
        }
        try {
            val facets = category.modrinthFacet?.let { "[[\"$it\"]]" }
            val response = api.searchProjects(
                query = query.trim(),
                facets = facets,
                index = if (query.isBlank()) "downloads" else "relevance",
                limit = 24
            )
            val mapped = response.hits.map { hit ->
                ModItem(
                    id = hit.projectId,
                    slug = hit.slug,
                    title = hit.title,
                    description = hit.description,
                    author = hit.author.ifBlank { "Community Creator" },
                    categories = hit.categories.take(3),
                    downloads = hit.downloads,
                    iconUrl = hit.iconUrl,
                    gameVersions = hit.versions.takeLast(3),
                    projectType = hit.projectType
                )
            }
            remoteModsFlow.value = mapped
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadMod(mod: ModItem): Result<File> = withContext(Dispatchers.IO) {
        try {
            val modsDir = File(context.filesDir, "mods").apply { mkdirs() }

            if (mod.sandboxEffect != null) {
                val fileName = mod.fileName ?: "${mod.slug}.mcpack"
                val outFile = File(modsDir, fileName)
                writeSandboxMcpack(outFile, mod)

                dao.insertDownloadedMod(
                    DownloadedModEntity(
                        id = mod.id,
                        slug = mod.slug,
                        title = mod.title,
                        description = mod.description,
                        author = mod.author,
                        projectType = mod.projectType,
                        iconUrl = mod.iconUrl,
                        versionNumber = mod.latestVersionNumber ?: "1.0.0",
                        fileName = fileName,
                        fileSizeBytes = outFile.length(),
                        sandboxEffectName = mod.sandboxEffect.name,
                        localFilePath = outFile.absolutePath
                    )
                )
                return@withContext Result.success(outFile)
            }

            // Fetch latest file URL from Modrinth API
            val versions = api.getProjectVersions(mod.id)
            val latest = versions.firstOrNull()
                ?: return@withContext Result.failure(Exception("No downloadable releases found for ${mod.title}."))
            val primaryFile = latest.files.firstOrNull { it.primary } ?: latest.files.firstOrNull()
                ?: return@withContext Result.failure(Exception("No files attached to latest release."))

            val safeFilename = primaryFile.filename.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val outFile = File(modsDir, safeFilename)

            val request = Request.Builder().url(primaryFile.url).build()
            okHttpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("Download failed (HTTP ${resp.code})."))
                }
                val body = resp.body ?: return@withContext Result.failure(Exception("Empty mod payload."))
                body.byteStream().use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }

            dao.insertDownloadedMod(
                DownloadedModEntity(
                    id = mod.id,
                    slug = mod.slug,
                    title = mod.title,
                    description = mod.description,
                    author = mod.author,
                    projectType = mod.projectType,
                    iconUrl = mod.iconUrl,
                    versionNumber = latest.versionNumber,
                    fileName = safeFilename,
                    fileSizeBytes = outFile.length(),
                    sandboxEffectName = null,
                    localFilePath = outFile.absolutePath
                )
            )
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeDownloadedMod(modId: String) = withContext(Dispatchers.IO) {
        dao.observeDownloadedMods()
        dao.deleteDownloadedMod(modId)
    }

    fun getShareUri(mod: ModItem): Uri? {
        val path = mod.localFilePath ?: return null
        val file = File(path)
        if (!file.exists()) return null
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun writeSandboxMcpack(outFile: File, mod: ModItem) {
        val manifestJson = """
            {
              "format_version": 2,
              "header": {
                "name": "${mod.title}",
                "description": "${mod.description.replace("\"", "'")}",
                "uuid": "craftvault-${mod.slug}",
                "version": [1, 0, 0]
              },
              "modules": [
                {
                  "type": "data",
                  "uuid": "craftvault-mod-${mod.id}",
                  "version": [1, 0, 0]
                }
              ],
              "craftvault_effect": "${mod.sandboxEffect?.name ?: "NONE"}"
            }
        """.trimIndent()
        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            zos.putNextEntry(ZipEntry("manifest.json"))
            zos.write(manifestJson.toByteArray())
            zos.closeEntry()
        }
    }
}
