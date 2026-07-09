package com.editor.core.data.local;

/**
 * Room Data Access Object providing transactional queries for file and version management.
 * Implements the DAO pattern with Flow-based reactive queries.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\u0004\bg\u0018\u00002\u00020\u0001J\u0016\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u0018\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u001c\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\r0\f0\u000b2\u0006\u0010\u0004\u001a\u00020\u0005H\'J\u0016\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\bH\u00a7@\u00a2\u0006\u0002\u0010\u0011J\u0016\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\rH\u00a7@\u00a2\u0006\u0002\u0010\u0014J\u001e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\b2\u0006\u0010\u0018\u001a\u00020\rH\u0097@\u00a2\u0006\u0002\u0010\u0019\u00f8\u0001\u0000\u0082\u0002\u0006\n\u0004\b!0\u0001\u00a8\u0006\u001a\u00c0\u0006\u0001"}, d2 = {"Lcom/editor/core/data/local/FileDao;", "", "deleteVersionsByPath", "", "filePath", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getFileByPath", "Lcom/editor/core/data/local/entity/FileEntity;", "absolutePath", "getVersionHistory", "Lkotlinx/coroutines/flow/Flow;", "", "Lcom/editor/core/data/local/entity/FileVersionEntity;", "insertOrUpdateFile", "", "file", "(Lcom/editor/core/data/local/entity/FileEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "insertVersion", "version", "(Lcom/editor/core/data/local/entity/FileVersionEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateFileAndCreateVersion", "", "fileEntity", "versionEntity", "(Lcom/editor/core/data/local/entity/FileEntity;Lcom/editor/core/data/local/entity/FileVersionEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
@androidx.room.Dao()
public abstract interface FileDao {
    
    /**
     * Inserts or updates a file record atomically.
     * Uses REPLACE strategy to handle existing records gracefully.
     *
     * @param file FileEntity to persist
     * @return Row ID of inserted/updated record
     */
    @androidx.room.Insert(onConflict = 1)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object insertOrUpdateFile(@org.jetbrains.annotations.NotNull()
    com.editor.core.data.local.entity.FileEntity file, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion);
    
    /**
     * Retrieves a file record by its absolute path.
     * Returns null if file does not exist in database.
     *
     * @param absolutePath File path to query
     * @return FileEntity if found, null otherwise
     */
    @androidx.room.Query(value = "SELECT * FROM files WHERE absolute_path = :absolutePath LIMIT 1")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getFileByPath(@org.jetbrains.annotations.NotNull()
    java.lang.String absolutePath, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.editor.core.data.local.entity.FileEntity> $completion);
    
    /**
     * Inserts a new version snapshot into version history.
     * Automatically cascades deletes if parent file is removed.
     *
     * @param version FileVersionEntity to insert
     * @return Row ID of inserted record
     */
    @androidx.room.Insert(onConflict = 5)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object insertVersion(@org.jetbrains.annotations.NotNull()
    com.editor.core.data.local.entity.FileVersionEntity version, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion);
    
    /**
     * Retrieves complete version history for a file.
     * Results are ordered by timestamp in descending order (newest first).
     * Emits reactive updates when history changes.
     *
     * @param filePath File path to query history for
     * @return Flow<List<FileVersionEntity>> ordered by timestamp DESC
     */
    @androidx.room.Query(value = "\n        SELECT * FROM file_versions \n        WHERE file_path = :filePath \n        ORDER BY timestamp DESC\n        ")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.editor.core.data.local.entity.FileVersionEntity>> getVersionHistory(@org.jetbrains.annotations.NotNull()
    java.lang.String filePath);
    
    /**
     * Deletes all version records for a given file.
     * Used for cleanup when file is removed.
     *
     * @param filePath File path to delete versions for
     * @return Number of records deleted
     */
    @androidx.room.Query(value = "DELETE FROM file_versions WHERE file_path = :filePath")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object deleteVersionsByPath(@org.jetbrains.annotations.NotNull()
    java.lang.String filePath, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Integer> $completion);
    
    /**
     * Transactional operation to update file metadata and create a version snapshot.
     * Ensures atomic consistency between file record and version history.
     *
     * @param fileEntity Updated file metadata
     * @param versionEntity New version snapshot
     */
    @androidx.room.Transaction()
    @org.jetbrains.annotations.Nullable()
    public default java.lang.Object updateFileAndCreateVersion(@org.jetbrains.annotations.NotNull()
    com.editor.core.data.local.entity.FileEntity fileEntity, @org.jetbrains.annotations.NotNull()
    com.editor.core.data.local.entity.FileVersionEntity versionEntity, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}