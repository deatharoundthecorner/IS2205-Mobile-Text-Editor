package com.editor.core.features.editor.domain

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface defining clean abstractions for file operations.
 * Implements the Repository pattern for separation of concerns and testability.
 * All operations are suspending functions optimized for background execution.
 */
interface FileRepository {

    /**
     * Reads a file from storage and returns its domain model representation.
     * Executes on IO dispatcher to avoid blocking the main thread.
     *
     * @param path Absolute file path to read
     * @return TextFile domain object containing file metadata and content
     * @throws IllegalArgumentException if path is invalid
     * @throws IOException if file cannot be read
     */
    suspend fun readFile(path: String): TextFile

    /**
     * Writes file content to storage and updates metadata.
     * Atomically persists the file and commits a version snapshot.
     *
     * @param file TextFile domain object to persist
     * @throws IllegalStateException if file is marked as read-only
     * @throws IOException if write operation fails
     */
    suspend fun writeFile(file: TextFile)

    /**
     * Creates a versioned snapshot of the current file state.
     * Computes incremental diff and stores version metadata.
     *
     * @param path Absolute file path
     * @param commitMessage Human-readable version description
     * @throws IllegalArgumentException if path is invalid or not found
     */
    suspend fun saveVersionSnapshot(path: String, commitMessage: String)

    /**
     * Retrieves complete version history for a file in reverse chronological order.
     * Returns Flow for reactive consumption of historical snapshots.
     *
     * @param path Absolute file path
     * @return Flow emitting list of version snapshots ordered by timestamp DESC
     */
    fun getVersionHistory(path: String): Flow<List<FileVersion>>
}

/**
 * Represents a single versioned snapshot in the version control history.
 */
data class FileVersion(
    val versionId: Long,
    val filePath: String,
    val timestamp: Long,
    val patchContent: String,
    val commitMessage: String
)
