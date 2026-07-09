package com.editor.core.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.editor.core.data.local.entity.FileEntity;
import com.editor.core.data.local.entity.FileVersionEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class FileDao_Impl implements FileDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FileEntity> __insertionAdapterOfFileEntity;

  private final EntityInsertionAdapter<FileVersionEntity> __insertionAdapterOfFileVersionEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteVersionsByPath;

  public FileDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFileEntity = new EntityInsertionAdapter<FileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `files` (`absolute_path`,`file_name`,`last_modified`,`is_read_only`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FileEntity entity) {
        if (entity.getAbsolutePath() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getAbsolutePath());
        }
        if (entity.getFileName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getFileName());
        }
        statement.bindLong(3, entity.getLastModified());
        final int _tmp = entity.isReadOnly() ? 1 : 0;
        statement.bindLong(4, _tmp);
      }
    };
    this.__insertionAdapterOfFileVersionEntity = new EntityInsertionAdapter<FileVersionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `file_versions` (`version_id`,`file_path`,`timestamp`,`patch_content`,`commit_message`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FileVersionEntity entity) {
        statement.bindLong(1, entity.getVersionId());
        if (entity.getFilePath() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getFilePath());
        }
        statement.bindLong(3, entity.getTimestamp());
        if (entity.getPatchContent() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getPatchContent());
        }
        if (entity.getCommitMessage() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getCommitMessage());
        }
      }
    };
    this.__preparedStmtOfDeleteVersionsByPath = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM file_versions WHERE file_path = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertOrUpdateFile(final FileEntity file,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfFileEntity.insertAndReturnId(file);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertVersion(final FileVersionEntity version,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfFileVersionEntity.insertAndReturnId(version);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFileAndCreateVersion(final FileEntity fileEntity,
      final FileVersionEntity versionEntity, final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> FileDao.super.updateFileAndCreateVersion(fileEntity, versionEntity, __cont), $completion);
  }

  @Override
  public Object deleteVersionsByPath(final String filePath,
      final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteVersionsByPath.acquire();
        int _argIndex = 1;
        if (filePath == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, filePath);
        }
        try {
          __db.beginTransaction();
          try {
            final Integer _result = _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteVersionsByPath.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getFileByPath(final String absolutePath,
      final Continuation<? super FileEntity> $completion) {
    final String _sql = "SELECT * FROM files WHERE absolute_path = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (absolutePath == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, absolutePath);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<FileEntity>() {
      @Override
      @Nullable
      public FileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfAbsolutePath = CursorUtil.getColumnIndexOrThrow(_cursor, "absolute_path");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "file_name");
          final int _cursorIndexOfLastModified = CursorUtil.getColumnIndexOrThrow(_cursor, "last_modified");
          final int _cursorIndexOfIsReadOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "is_read_only");
          final FileEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpAbsolutePath;
            if (_cursor.isNull(_cursorIndexOfAbsolutePath)) {
              _tmpAbsolutePath = null;
            } else {
              _tmpAbsolutePath = _cursor.getString(_cursorIndexOfAbsolutePath);
            }
            final String _tmpFileName;
            if (_cursor.isNull(_cursorIndexOfFileName)) {
              _tmpFileName = null;
            } else {
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            }
            final long _tmpLastModified;
            _tmpLastModified = _cursor.getLong(_cursorIndexOfLastModified);
            final boolean _tmpIsReadOnly;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsReadOnly);
            _tmpIsReadOnly = _tmp != 0;
            _result = new FileEntity(_tmpAbsolutePath,_tmpFileName,_tmpLastModified,_tmpIsReadOnly);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<FileVersionEntity>> getVersionHistory(final String filePath) {
    final String _sql = "\n"
            + "        SELECT * FROM file_versions \n"
            + "        WHERE file_path = ? \n"
            + "        ORDER BY timestamp DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (filePath == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, filePath);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"file_versions"}, new Callable<List<FileVersionEntity>>() {
      @Override
      @NonNull
      public List<FileVersionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfVersionId = CursorUtil.getColumnIndexOrThrow(_cursor, "version_id");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfPatchContent = CursorUtil.getColumnIndexOrThrow(_cursor, "patch_content");
          final int _cursorIndexOfCommitMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "commit_message");
          final List<FileVersionEntity> _result = new ArrayList<FileVersionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FileVersionEntity _item;
            final long _tmpVersionId;
            _tmpVersionId = _cursor.getLong(_cursorIndexOfVersionId);
            final String _tmpFilePath;
            if (_cursor.isNull(_cursorIndexOfFilePath)) {
              _tmpFilePath = null;
            } else {
              _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            }
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpPatchContent;
            if (_cursor.isNull(_cursorIndexOfPatchContent)) {
              _tmpPatchContent = null;
            } else {
              _tmpPatchContent = _cursor.getString(_cursorIndexOfPatchContent);
            }
            final String _tmpCommitMessage;
            if (_cursor.isNull(_cursorIndexOfCommitMessage)) {
              _tmpCommitMessage = null;
            } else {
              _tmpCommitMessage = _cursor.getString(_cursorIndexOfCommitMessage);
            }
            _item = new FileVersionEntity(_tmpVersionId,_tmpFilePath,_tmpTimestamp,_tmpPatchContent,_tmpCommitMessage);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
