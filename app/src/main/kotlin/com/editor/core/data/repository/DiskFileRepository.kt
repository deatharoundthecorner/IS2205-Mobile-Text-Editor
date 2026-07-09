package com.editor.core.data.repository

import com.editor.core.data.local.FileDao
import com.editor.core.data.local.entity.FileEntity
import com.editor.core.data.local.entity.FileVersionEntity
import com.editor.core.features.editor.domain.FileRepository
import com.editor.core.features.editor.domain.FileVersion
import com.editor.core.features.editor.domain.TextFile
import com.editor.core.features.versioncontrol.DiffEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Implementation of FileRepository using disk I/O and Room persistence.
 * Handles reading/writing files to disk, persisting metadata via FileDao,
 * and managing version control through DiffEngine.
 * All I/O operations execute on Dispatchers.IO to prevent main thread blocking.
 */
class DiskFileRepository(private val fileDao: FileDao) : FileRepository {

    override suspend fun readFile(path: String): TextFile = withContext(Dispatchers.IO) {
        require(path.isNotBlank()) { "File path cannot be blank" }

        val file = File(path)
        require(file.exists()) { "File does not exist: $path" }
        require(file.isFile) { "Path is not a file: $path" }

        val content = runCatching {
            file.readText(Charsets.UTF_8)
        }.getOrElse { exception ->
            throw IOException("Failed to read file at $path: ${exception.message}", exception)
        }

        // Update metadata in database
        val fileEntity = FileEntity(
            absolutePath = file.absolutePath,
            fileName = file.name,
            lastModified = file.lastModified(),
            isReadOnly = !file.canWrite()
        )
        fileDao.insertOrUpdateFile(fileEntity)

        return@withContext TextFile(
            name = file.name,
            path = file.absolutePath,
            content = content,
            isReadOnly = !file.canWrite()
        )
    }

    override suspend fun writeFile(file: TextFile): Unit = withContext(Dispatchers.IO) {
        require(!file.isReadOnly) { "Cannot write to read-only file: ${file.path}" }

        val ioFile = File(file.path)

        // Create parent directories if needed
        ioFile.parentFile?.mkdirs()

        val writeResult = runCatching {
            ioFile.writeText(file.content, Charsets.UTF_8)
        }

        if (writeResult.isFailure) {
            throw IOException(
                "Failed to write file at ${file.path}: ${writeResult.exceptionOrNull()?.message}"
            )
        }

        // Update metadata in database
        val fileEntity = FileEntity(
            absolutePath = ioFile.absolutePath,
            fileName = ioFile.name,
            lastModified = ioFile.lastModified(),
            isReadOnly = false
        )
        fileDao.insertOrUpdateFile(fileEntity)
    }

    override suspend fun saveVersionSnapshot(
        path: String,
        commitMessage: String
    ): Unit = withContext(Dispatchers.IO) {
        require(path.isNotBlank()) { "File path cannot be blank" }
        require(commitMessage.isNotBlank()) { "Commit message cannot be blank" }

        val file = File(path)
        require(file.exists()) { "File does not exist: $path" }
        require(file.isFile) { "Path is not a file: $path" }

        // Read current file content
        val currentContent = runCatching {
            file.readText(Charsets.UTF_8)
        }.getOrElse { exception ->
            throw IOException("Failed to read file: ${exception.message}", exception)
        }

        // Get previous version to compute diff
        val previousVersionList = fileDao.getVersionHistory(file.absolutePath)
            .firstOrNull() ?: emptyList()
        val previousVersion = previousVersionList.firstOrNull()

        // Compute incremental patch
        val patch = previousVersion?.let { lastVersion ->
            runCatching {
                DiffEngine.computeDiff(lastVersion.patchContent, currentContent)
            }.getOrElse { "" }
        } ?: currentContent

        android.util.Log.d("DiskFileRepository", "Computed incremental patch for $path: $patch")

        // Create and persist version entity
        val versionEntity = FileVersionEntity(
            filePath = file.absolutePath,
            timestamp = System.currentTimeMillis(),
            patchContent = currentContent, // Store complete snapshot for reliability
            commitMessage = commitMessage
        )

        fileDao.insertVersion(versionEntity)
    }

    override fun getVersionHistory(path: String): Flow<List<FileVersion>> {
        require(path.isNotBlank()) { "File path cannot be blank" }

        return fileDao.getVersionHistory(path).map { entities ->
            entities.map { entity ->
                FileVersion(
                    versionId = entity.versionId,
                    filePath = entity.filePath,
                    timestamp = entity.timestamp,
                    patchContent = entity.patchContent,
                    commitMessage = entity.commitMessage
                )
            }
        }
    }
}

/**
 * Exception for file I/O errors with detailed context.
 */
class IOException(message: String, cause: Throwable? = null) : Exception(message, cause)
