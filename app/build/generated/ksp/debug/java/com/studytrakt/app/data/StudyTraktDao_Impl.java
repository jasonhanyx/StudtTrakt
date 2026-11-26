package com.studytrakt.app.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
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
public final class StudyTraktDao_Impl implements StudyTraktDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SubjectEntity> __insertionAdapterOfSubjectEntity;

  private final EntityInsertionAdapter<LectureEntity> __insertionAdapterOfLectureEntity;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<StudyHistoryEntity> __insertionAdapterOfStudyHistoryEntity;

  private final EntityDeletionOrUpdateAdapter<SubjectEntity> __deletionAdapterOfSubjectEntity;

  private final EntityDeletionOrUpdateAdapter<LectureEntity> __deletionAdapterOfLectureEntity;

  private final EntityDeletionOrUpdateAdapter<SubjectEntity> __updateAdapterOfSubjectEntity;

  private final EntityDeletionOrUpdateAdapter<LectureEntity> __updateAdapterOfLectureEntity;

  public StudyTraktDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSubjectEntity = new EntityInsertionAdapter<SubjectEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `subjects` (`id`,`name`,`description`,`teacherName`,`semester`,`coverColorHex`,`sortOrder`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SubjectEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getDescription());
        statement.bindString(4, entity.getTeacherName());
        statement.bindString(5, entity.getSemester());
        statement.bindLong(6, entity.getCoverColorHex());
        statement.bindLong(7, entity.getSortOrder());
        statement.bindLong(8, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfLectureEntity = new EntityInsertionAdapter<LectureEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `lectures` (`id`,`subjectId`,`number`,`title`,`durationMinutes`,`status`,`sortOrder`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LectureEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSubjectId());
        statement.bindLong(3, entity.getNumber());
        statement.bindString(4, entity.getTitle());
        if (entity.getDurationMinutes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getDurationMinutes());
        }
        final String _tmp = __converters.fromStatus(entity.getStatus());
        statement.bindString(6, _tmp);
        statement.bindLong(7, entity.getSortOrder());
        statement.bindLong(8, entity.getUpdatedAt());
      }
    };
    this.__insertionAdapterOfStudyHistoryEntity = new EntityInsertionAdapter<StudyHistoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `study_history` (`id`,`subjectId`,`lectureId`,`subjectName`,`lectureTitle`,`lectureNumber`,`previousStatus`,`newStatus`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StudyHistoryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSubjectId());
        statement.bindLong(3, entity.getLectureId());
        statement.bindString(4, entity.getSubjectName());
        statement.bindString(5, entity.getLectureTitle());
        statement.bindLong(6, entity.getLectureNumber());
        final String _tmp;
        if (entity.getPreviousStatus() == null) {
          _tmp = null;
        } else {
          _tmp = __converters.fromStatus(entity.getPreviousStatus());
        }
        if (_tmp == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, _tmp);
        }
        final String _tmp_1 = __converters.fromStatus(entity.getNewStatus());
        statement.bindString(8, _tmp_1);
        statement.bindLong(9, entity.getTimestamp());
      }
    };
    this.__deletionAdapterOfSubjectEntity = new EntityDeletionOrUpdateAdapter<SubjectEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `subjects` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SubjectEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__deletionAdapterOfLectureEntity = new EntityDeletionOrUpdateAdapter<LectureEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `lectures` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LectureEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfSubjectEntity = new EntityDeletionOrUpdateAdapter<SubjectEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `subjects` SET `id` = ?,`name` = ?,`description` = ?,`teacherName` = ?,`semester` = ?,`coverColorHex` = ?,`sortOrder` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SubjectEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getDescription());
        statement.bindString(4, entity.getTeacherName());
        statement.bindString(5, entity.getSemester());
        statement.bindLong(6, entity.getCoverColorHex());
        statement.bindLong(7, entity.getSortOrder());
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__updateAdapterOfLectureEntity = new EntityDeletionOrUpdateAdapter<LectureEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `lectures` SET `id` = ?,`subjectId` = ?,`number` = ?,`title` = ?,`durationMinutes` = ?,`status` = ?,`sortOrder` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LectureEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSubjectId());
        statement.bindLong(3, entity.getNumber());
        statement.bindString(4, entity.getTitle());
        if (entity.getDurationMinutes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getDurationMinutes());
        }
        final String _tmp = __converters.fromStatus(entity.getStatus());
        statement.bindString(6, _tmp);
        statement.bindLong(7, entity.getSortOrder());
        statement.bindLong(8, entity.getUpdatedAt());
        statement.bindLong(9, entity.getId());
      }
    };
  }

  @Override
  public Object insertSubject(final SubjectEntity subject,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSubjectEntity.insertAndReturnId(subject);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertLecture(final LectureEntity lecture,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfLectureEntity.insertAndReturnId(lecture);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertHistory(final StudyHistoryEntity event,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfStudyHistoryEntity.insertAndReturnId(event);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSubject(final SubjectEntity subject,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSubjectEntity.handle(subject);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteLecture(final LectureEntity lecture,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfLectureEntity.handle(lecture);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSubject(final SubjectEntity subject,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSubjectEntity.handle(subject);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateLecture(final LectureEntity lecture,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfLectureEntity.handle(lecture);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateLectures(final List<LectureEntity> lectures,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfLectureEntity.handleMultiple(lectures);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object changeLectureStatus(final long lectureId, final LectureStatus newStatus,
      final long now, final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> StudyTraktDao.DefaultImpls.changeLectureStatus(StudyTraktDao_Impl.this, lectureId, newStatus, now, __cont), $completion);
  }

  @Override
  public Flow<List<SubjectWithLectures>> observeSubjectsWithLectures() {
    final String _sql = "SELECT * FROM subjects ORDER BY sortOrder ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"lectures",
        "subjects"}, new Callable<List<SubjectWithLectures>>() {
      @Override
      @NonNull
      public List<SubjectWithLectures> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfTeacherName = CursorUtil.getColumnIndexOrThrow(_cursor, "teacherName");
            final int _cursorIndexOfSemester = CursorUtil.getColumnIndexOrThrow(_cursor, "semester");
            final int _cursorIndexOfCoverColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "coverColorHex");
            final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<LectureEntity>> _collectionLectures = new LongSparseArray<ArrayList<LectureEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionLectures.containsKey(_tmpKey)) {
                _collectionLectures.put(_tmpKey, new ArrayList<LectureEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshiplecturesAscomStudytraktAppDataLectureEntity(_collectionLectures);
            final List<SubjectWithLectures> _result = new ArrayList<SubjectWithLectures>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final SubjectWithLectures _item;
              final SubjectEntity _tmpSubject;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final String _tmpTeacherName;
              _tmpTeacherName = _cursor.getString(_cursorIndexOfTeacherName);
              final String _tmpSemester;
              _tmpSemester = _cursor.getString(_cursorIndexOfSemester);
              final long _tmpCoverColorHex;
              _tmpCoverColorHex = _cursor.getLong(_cursorIndexOfCoverColorHex);
              final int _tmpSortOrder;
              _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpSubject = new SubjectEntity(_tmpId,_tmpName,_tmpDescription,_tmpTeacherName,_tmpSemester,_tmpCoverColorHex,_tmpSortOrder,_tmpCreatedAt);
              final ArrayList<LectureEntity> _tmpLecturesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpLecturesCollection = _collectionLectures.get(_tmpKey_1);
              _item = new SubjectWithLectures(_tmpSubject,_tmpLecturesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<SubjectWithLectures> observeSubjectWithLectures(final long subjectId) {
    final String _sql = "SELECT * FROM subjects WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, subjectId);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"lectures",
        "subjects"}, new Callable<SubjectWithLectures>() {
      @Override
      @Nullable
      public SubjectWithLectures call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfTeacherName = CursorUtil.getColumnIndexOrThrow(_cursor, "teacherName");
            final int _cursorIndexOfSemester = CursorUtil.getColumnIndexOrThrow(_cursor, "semester");
            final int _cursorIndexOfCoverColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "coverColorHex");
            final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<LectureEntity>> _collectionLectures = new LongSparseArray<ArrayList<LectureEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionLectures.containsKey(_tmpKey)) {
                _collectionLectures.put(_tmpKey, new ArrayList<LectureEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshiplecturesAscomStudytraktAppDataLectureEntity(_collectionLectures);
            final SubjectWithLectures _result;
            if (_cursor.moveToFirst()) {
              final SubjectEntity _tmpSubject;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final String _tmpTeacherName;
              _tmpTeacherName = _cursor.getString(_cursorIndexOfTeacherName);
              final String _tmpSemester;
              _tmpSemester = _cursor.getString(_cursorIndexOfSemester);
              final long _tmpCoverColorHex;
              _tmpCoverColorHex = _cursor.getLong(_cursorIndexOfCoverColorHex);
              final int _tmpSortOrder;
              _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpSubject = new SubjectEntity(_tmpId,_tmpName,_tmpDescription,_tmpTeacherName,_tmpSemester,_tmpCoverColorHex,_tmpSortOrder,_tmpCreatedAt);
              final ArrayList<LectureEntity> _tmpLecturesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpLecturesCollection = _collectionLectures.get(_tmpKey_1);
              _result = new SubjectWithLectures(_tmpSubject,_tmpLecturesCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getSubjectById(final long subjectId,
      final Continuation<? super SubjectEntity> $completion) {
    final String _sql = "SELECT * FROM subjects WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, subjectId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SubjectEntity>() {
      @Override
      @Nullable
      public SubjectEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfTeacherName = CursorUtil.getColumnIndexOrThrow(_cursor, "teacherName");
          final int _cursorIndexOfSemester = CursorUtil.getColumnIndexOrThrow(_cursor, "semester");
          final int _cursorIndexOfCoverColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "coverColorHex");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final SubjectEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpTeacherName;
            _tmpTeacherName = _cursor.getString(_cursorIndexOfTeacherName);
            final String _tmpSemester;
            _tmpSemester = _cursor.getString(_cursorIndexOfSemester);
            final long _tmpCoverColorHex;
            _tmpCoverColorHex = _cursor.getLong(_cursorIndexOfCoverColorHex);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new SubjectEntity(_tmpId,_tmpName,_tmpDescription,_tmpTeacherName,_tmpSemester,_tmpCoverColorHex,_tmpSortOrder,_tmpCreatedAt);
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
  public Flow<List<LectureEntity>> observeLecturesForSubject(final long subjectId) {
    final String _sql = "SELECT * FROM lectures WHERE subjectId = ? ORDER BY sortOrder ASC, number ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, subjectId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"lectures"}, new Callable<List<LectureEntity>>() {
      @Override
      @NonNull
      public List<LectureEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSubjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "subjectId");
          final int _cursorIndexOfNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "number");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<LectureEntity> _result = new ArrayList<LectureEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LectureEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSubjectId;
            _tmpSubjectId = _cursor.getLong(_cursorIndexOfSubjectId);
            final int _tmpNumber;
            _tmpNumber = _cursor.getInt(_cursorIndexOfNumber);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final Integer _tmpDurationMinutes;
            if (_cursor.isNull(_cursorIndexOfDurationMinutes)) {
              _tmpDurationMinutes = null;
            } else {
              _tmpDurationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
            }
            final LectureStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toStatus(_tmp);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new LectureEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt);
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

  @Override
  public Object getLectureById(final long lectureId,
      final Continuation<? super LectureEntity> $completion) {
    final String _sql = "SELECT * FROM lectures WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, lectureId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<LectureEntity>() {
      @Override
      @Nullable
      public LectureEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSubjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "subjectId");
          final int _cursorIndexOfNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "number");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final LectureEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSubjectId;
            _tmpSubjectId = _cursor.getLong(_cursorIndexOfSubjectId);
            final int _tmpNumber;
            _tmpNumber = _cursor.getInt(_cursorIndexOfNumber);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final Integer _tmpDurationMinutes;
            if (_cursor.isNull(_cursorIndexOfDurationMinutes)) {
              _tmpDurationMinutes = null;
            } else {
              _tmpDurationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
            }
            final LectureStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toStatus(_tmp);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new LectureEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt);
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
  public Flow<List<LectureEntity>> observeAllLectures() {
    final String _sql = "SELECT * FROM lectures ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"lectures"}, new Callable<List<LectureEntity>>() {
      @Override
      @NonNull
      public List<LectureEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSubjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "subjectId");
          final int _cursorIndexOfNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "number");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<LectureEntity> _result = new ArrayList<LectureEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LectureEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSubjectId;
            _tmpSubjectId = _cursor.getLong(_cursorIndexOfSubjectId);
            final int _tmpNumber;
            _tmpNumber = _cursor.getInt(_cursorIndexOfNumber);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final Integer _tmpDurationMinutes;
            if (_cursor.isNull(_cursorIndexOfDurationMinutes)) {
              _tmpDurationMinutes = null;
            } else {
              _tmpDurationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
            }
            final LectureStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toStatus(_tmp);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new LectureEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt);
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

  @Override
  public Flow<List<StudyHistoryEntity>> observeHistory() {
    final String _sql = "SELECT * FROM study_history ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"study_history"}, new Callable<List<StudyHistoryEntity>>() {
      @Override
      @NonNull
      public List<StudyHistoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSubjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "subjectId");
          final int _cursorIndexOfLectureId = CursorUtil.getColumnIndexOrThrow(_cursor, "lectureId");
          final int _cursorIndexOfSubjectName = CursorUtil.getColumnIndexOrThrow(_cursor, "subjectName");
          final int _cursorIndexOfLectureTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "lectureTitle");
          final int _cursorIndexOfLectureNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "lectureNumber");
          final int _cursorIndexOfPreviousStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "previousStatus");
          final int _cursorIndexOfNewStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "newStatus");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final List<StudyHistoryEntity> _result = new ArrayList<StudyHistoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StudyHistoryEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSubjectId;
            _tmpSubjectId = _cursor.getLong(_cursorIndexOfSubjectId);
            final long _tmpLectureId;
            _tmpLectureId = _cursor.getLong(_cursorIndexOfLectureId);
            final String _tmpSubjectName;
            _tmpSubjectName = _cursor.getString(_cursorIndexOfSubjectName);
            final String _tmpLectureTitle;
            _tmpLectureTitle = _cursor.getString(_cursorIndexOfLectureTitle);
            final int _tmpLectureNumber;
            _tmpLectureNumber = _cursor.getInt(_cursorIndexOfLectureNumber);
            final LectureStatus _tmpPreviousStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfPreviousStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfPreviousStatus);
            }
            if (_tmp == null) {
              _tmpPreviousStatus = null;
            } else {
              _tmpPreviousStatus = __converters.toStatus(_tmp);
            }
            final LectureStatus _tmpNewStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfNewStatus);
            _tmpNewStatus = __converters.toStatus(_tmp_1);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            _item = new StudyHistoryEntity(_tmpId,_tmpSubjectId,_tmpLectureId,_tmpSubjectName,_tmpLectureTitle,_tmpLectureNumber,_tmpPreviousStatus,_tmpNewStatus,_tmpTimestamp);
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

  @Override
  public Flow<List<StudyHistoryEntity>> observeHistorySince(final long sinceTimestamp) {
    final String _sql = "SELECT * FROM study_history WHERE timestamp >= ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sinceTimestamp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"study_history"}, new Callable<List<StudyHistoryEntity>>() {
      @Override
      @NonNull
      public List<StudyHistoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSubjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "subjectId");
          final int _cursorIndexOfLectureId = CursorUtil.getColumnIndexOrThrow(_cursor, "lectureId");
          final int _cursorIndexOfSubjectName = CursorUtil.getColumnIndexOrThrow(_cursor, "subjectName");
          final int _cursorIndexOfLectureTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "lectureTitle");
          final int _cursorIndexOfLectureNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "lectureNumber");
          final int _cursorIndexOfPreviousStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "previousStatus");
          final int _cursorIndexOfNewStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "newStatus");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final List<StudyHistoryEntity> _result = new ArrayList<StudyHistoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StudyHistoryEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSubjectId;
            _tmpSubjectId = _cursor.getLong(_cursorIndexOfSubjectId);
            final long _tmpLectureId;
            _tmpLectureId = _cursor.getLong(_cursorIndexOfLectureId);
            final String _tmpSubjectName;
            _tmpSubjectName = _cursor.getString(_cursorIndexOfSubjectName);
            final String _tmpLectureTitle;
            _tmpLectureTitle = _cursor.getString(_cursorIndexOfLectureTitle);
            final int _tmpLectureNumber;
            _tmpLectureNumber = _cursor.getInt(_cursorIndexOfLectureNumber);
            final LectureStatus _tmpPreviousStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfPreviousStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfPreviousStatus);
            }
            if (_tmp == null) {
              _tmpPreviousStatus = null;
            } else {
              _tmpPreviousStatus = __converters.toStatus(_tmp);
            }
            final LectureStatus _tmpNewStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfNewStatus);
            _tmpNewStatus = __converters.toStatus(_tmp_1);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            _item = new StudyHistoryEntity(_tmpId,_tmpSubjectId,_tmpLectureId,_tmpSubjectName,_tmpLectureTitle,_tmpLectureNumber,_tmpPreviousStatus,_tmpNewStatus,_tmpTimestamp);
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

  @Override
  public Object nextLectureSortOrder(final long subjectId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM lectures WHERE subjectId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, subjectId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object nextLectureNumber(final long subjectId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COALESCE(MAX(number), 0) + 1 FROM lectures WHERE subjectId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, subjectId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshiplecturesAscomStudytraktAppDataLectureEntity(
      @NonNull final LongSparseArray<ArrayList<LectureEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshiplecturesAscomStudytraktAppDataLectureEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`subjectId`,`number`,`title`,`durationMinutes`,`status`,`sortOrder`,`updatedAt` FROM `lectures` WHERE `subjectId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "subjectId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfSubjectId = 1;
      final int _cursorIndexOfNumber = 2;
      final int _cursorIndexOfTitle = 3;
      final int _cursorIndexOfDurationMinutes = 4;
      final int _cursorIndexOfStatus = 5;
      final int _cursorIndexOfSortOrder = 6;
      final int _cursorIndexOfUpdatedAt = 7;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<LectureEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final LectureEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpSubjectId;
          _tmpSubjectId = _cursor.getLong(_cursorIndexOfSubjectId);
          final int _tmpNumber;
          _tmpNumber = _cursor.getInt(_cursorIndexOfNumber);
          final String _tmpTitle;
          _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
          final Integer _tmpDurationMinutes;
          if (_cursor.isNull(_cursorIndexOfDurationMinutes)) {
            _tmpDurationMinutes = null;
          } else {
            _tmpDurationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
          }
          final LectureStatus _tmpStatus;
          final String _tmp;
          _tmp = _cursor.getString(_cursorIndexOfStatus);
          _tmpStatus = __converters.toStatus(_tmp);
          final int _tmpSortOrder;
          _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
          final long _tmpUpdatedAt;
          _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
          _item_1 = new LectureEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
