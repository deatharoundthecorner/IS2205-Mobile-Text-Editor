package com.editor.core.data.local.entity;

/**
 * Room database entity representing a versioned snapshot of a file.
 * Uses auto-generated primary key and foreign key constraint to FileEntity with CASCADE delete.
 * Stores complete snapshot text for historical reconstruction.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0012\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0087\b\u0018\u00002\u00020\u0001B/\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\tJ\t\u0010\u0011\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0012\u001a\u00020\u0005H\u00c6\u0003J\t\u0010\u0013\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0014\u001a\u00020\u0005H\u00c6\u0003J\t\u0010\u0015\u001a\u00020\u0005H\u00c6\u0003J;\u0010\u0016\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00052\b\b\u0002\u0010\b\u001a\u00020\u0005H\u00c6\u0001J\u0013\u0010\u0017\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u001a\u001a\u00020\u001bH\u00d6\u0001J\t\u0010\u001c\u001a\u00020\u0005H\u00d6\u0001R\u0016\u0010\b\u001a\u00020\u00058\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0016\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0016\u0010\u0007\u001a\u00020\u00058\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0016\u0010\u0006\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0016\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000f\u00a8\u0006\u001d"}, d2 = {"Lcom/editor/core/data/local/entity/FileVersionEntity;", "", "versionId", "", "filePath", "", "timestamp", "patchContent", "commitMessage", "(JLjava/lang/String;JLjava/lang/String;Ljava/lang/String;)V", "getCommitMessage", "()Ljava/lang/String;", "getFilePath", "getPatchContent", "getTimestamp", "()J", "getVersionId", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "", "toString", "app_debug"})
@androidx.room.Entity(tableName = "file_versions", foreignKeys = {@androidx.room.ForeignKey(entity = com.editor.core.data.local.entity.FileEntity.class, parentColumns = {"absolute_path"}, childColumns = {"file_path"}, onDelete = 5, onUpdate = 5)}, indices = {@androidx.room.Index(value = {"file_path"}, name = "idx_file_path"), @androidx.room.Index(value = {"timestamp"}, name = "idx_timestamp")})
public final class FileVersionEntity {
    @androidx.room.PrimaryKey(autoGenerate = true)
    @androidx.room.ColumnInfo(name = "version_id")
    private final long versionId = 0L;
    @androidx.room.ColumnInfo(name = "file_path")
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String filePath = null;
    @androidx.room.ColumnInfo(name = "timestamp")
    private final long timestamp = 0L;
    @androidx.room.ColumnInfo(name = "patch_content")
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String patchContent = null;
    @androidx.room.ColumnInfo(name = "commit_message")
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String commitMessage = null;
    
    public FileVersionEntity(long versionId, @org.jetbrains.annotations.NotNull()
    java.lang.String filePath, long timestamp, @org.jetbrains.annotations.NotNull()
    java.lang.String patchContent, @org.jetbrains.annotations.NotNull()
    java.lang.String commitMessage) {
        super();
    }
    
    public final long getVersionId() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getFilePath() {
        return null;
    }
    
    public final long getTimestamp() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getPatchContent() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getCommitMessage() {
        return null;
    }
    
    public final long component1() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component2() {
        return null;
    }
    
    public final long component3() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component4() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component5() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.editor.core.data.local.entity.FileVersionEntity copy(long versionId, @org.jetbrains.annotations.NotNull()
    java.lang.String filePath, long timestamp, @org.jetbrains.annotations.NotNull()
    java.lang.String patchContent, @org.jetbrains.annotations.NotNull()
    java.lang.String commitMessage) {
        return null;
    }
    
    @java.lang.Override()
    public boolean equals(@org.jetbrains.annotations.Nullable()
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override()
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.lang.String toString() {
        return null;
    }
}