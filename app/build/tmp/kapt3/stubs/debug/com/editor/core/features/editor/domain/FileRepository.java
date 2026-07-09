package com.editor.core.features.editor.domain;

/**
 * Repository interface defining clean abstractions for file operations.
 * Implements the Repository pattern for separation of concerns and testability.
 * All operations are suspending functions optimized for background execution.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0006\bf\u0018\u00002\u00020\u0001J\u001c\u0010\u0002\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\u00040\u00032\u0006\u0010\u0006\u001a\u00020\u0007H&J\u0016\u0010\b\u001a\u00020\t2\u0006\u0010\u0006\u001a\u00020\u0007H\u00a6@\u00a2\u0006\u0002\u0010\nJ\u001e\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\r\u001a\u00020\u0007H\u00a6@\u00a2\u0006\u0002\u0010\u000eJ\u0016\u0010\u000f\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\tH\u00a6@\u00a2\u0006\u0002\u0010\u0011\u00f8\u0001\u0000\u0082\u0002\u0006\n\u0004\b!0\u0001\u00a8\u0006\u0012\u00c0\u0006\u0001"}, d2 = {"Lcom/editor/core/features/editor/domain/FileRepository;", "", "getVersionHistory", "Lkotlinx/coroutines/flow/Flow;", "", "Lcom/editor/core/features/editor/domain/FileVersion;", "path", "", "readFile", "Lcom/editor/core/features/editor/domain/TextFile;", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "saveVersionSnapshot", "", "commitMessage", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "writeFile", "file", "(Lcom/editor/core/features/editor/domain/TextFile;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public abstract interface FileRepository {
    
    /**
     * Reads a file from storage and returns its domain model representation.
     * Executes on IO dispatcher to avoid blocking the main thread.
     *
     * @param path Absolute file path to read
     * @return TextFile domain object containing file metadata and content
     * @throws IllegalArgumentException if path is invalid
     * @throws IOException if file cannot be read
     */
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object readFile(@org.jetbrains.annotations.NotNull()
    java.lang.String path, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.editor.core.features.editor.domain.TextFile> $completion);
    
    /**
     * Writes file content to storage and updates metadata.
     * Atomically persists the file and commits a version snapshot.
     *
     * @param file TextFile domain object to persist
     * @throws IllegalStateException if file is marked as read-only
     * @throws IOException if write operation fails
     */
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object writeFile(@org.jetbrains.annotations.NotNull()
    com.editor.core.features.editor.domain.TextFile file, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    /**
     * Creates a versioned snapshot of the current file state.
     * Computes incremental diff and stores version metadata.
     *
     * @param path Absolute file path
     * @param commitMessage Human-readable version description
     * @throws IllegalArgumentException if path is invalid or not found
     */
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object saveVersionSnapshot(@org.jetbrains.annotations.NotNull()
    java.lang.String path, @org.jetbrains.annotations.NotNull()
    java.lang.String commitMessage, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    /**
     * Retrieves complete version history for a file in reverse chronological order.
     * Returns Flow for reactive consumption of historical snapshots.
     *
     * @param path Absolute file path
     * @return Flow emitting list of version snapshots ordered by timestamp DESC
     */
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.editor.core.features.editor.domain.FileVersion>> getVersionHistory(@org.jetbrains.annotations.NotNull()
    java.lang.String path);
}