package com.studytrakt.app.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class StudyTraktDatabase_Impl : StudyTraktDatabase() {
  private val _studyTraktDao: Lazy<StudyTraktDao> = lazy {
    StudyTraktDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(4,
        "ba1c4f0f512fa60b1ee98bc426eec916", "7581bed5406a57e49463a1ec84d00054") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `subjects` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `teacherName` TEXT NOT NULL, `semester` TEXT NOT NULL, `coverColorHex` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `posterUri` TEXT, `backdropUri` TEXT, `assistantName` TEXT NOT NULL, `department` TEXT NOT NULL, `rating` REAL, `notes` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `seasons` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `subjectId` INTEGER NOT NULL, `number` INTEGER NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `posterUri` TEXT, `startDate` INTEGER, `completedDate` INTEGER, `sortOrder` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `rating` REAL, `review` TEXT NOT NULL, `notes` TEXT NOT NULL, FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_seasons_subjectId` ON `seasons` (`subjectId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `lectures` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `subjectId` INTEGER NOT NULL, `seasonId` INTEGER NOT NULL, `number` INTEGER NOT NULL, `title` TEXT NOT NULL, `durationMinutes` INTEGER, `status` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `completedAt` INTEGER, `thumbnailUri` TEXT, `overview` TEXT NOT NULL, `instructorName` TEXT NOT NULL, `assistantName` TEXT NOT NULL, `lectureDate` INTEGER, `rating` REAL, `notes` TEXT NOT NULL, `attachmentNote` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`seasonId`) REFERENCES `seasons`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_lectures_subjectId` ON `lectures` (`subjectId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_lectures_seasonId` ON `lectures` (`seasonId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `source_links` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `subjectId` INTEGER, `seasonId` INTEGER, `lectureId` INTEGER, `title` TEXT NOT NULL, `url` TEXT NOT NULL, `kind` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`lectureId`) REFERENCES `lectures`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_source_links_subjectId` ON `source_links` (`subjectId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_source_links_lectureId` ON `source_links` (`lectureId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `study_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `subjectId` INTEGER NOT NULL, `lectureId` INTEGER NOT NULL, `subjectName` TEXT NOT NULL, `lectureTitle` TEXT NOT NULL, `lectureNumber` INTEGER NOT NULL, `previousStatus` TEXT, `newStatus` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `seasonId` INTEGER, `seasonNumber` INTEGER, `seasonTitle` TEXT NOT NULL, FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`lectureId`) REFERENCES `lectures`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_study_history_subjectId` ON `study_history` (`subjectId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_study_history_lectureId` ON `study_history` (`lectureId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_study_history_timestamp` ON `study_history` (`timestamp`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `study_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `subjectId` INTEGER NOT NULL, `lectureId` INTEGER, `startedAt` INTEGER NOT NULL, `endedAt` INTEGER, `durationSeconds` INTEGER NOT NULL, FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`lectureId`) REFERENCES `lectures`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_subjectId` ON `study_sessions` (`subjectId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_lectureId` ON `study_sessions` (`lectureId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'ba1c4f0f512fa60b1ee98bc426eec916')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `subjects`")
        connection.execSQL("DROP TABLE IF EXISTS `seasons`")
        connection.execSQL("DROP TABLE IF EXISTS `lectures`")
        connection.execSQL("DROP TABLE IF EXISTS `source_links`")
        connection.execSQL("DROP TABLE IF EXISTS `study_history`")
        connection.execSQL("DROP TABLE IF EXISTS `study_sessions`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsSubjects: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSubjects.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("description", TableInfo.Column("description", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("teacherName", TableInfo.Column("teacherName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("semester", TableInfo.Column("semester", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("coverColorHex", TableInfo.Column("coverColorHex", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("sortOrder", TableInfo.Column("sortOrder", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("posterUri", TableInfo.Column("posterUri", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("backdropUri", TableInfo.Column("backdropUri", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("assistantName", TableInfo.Column("assistantName", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("department", TableInfo.Column("department", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("rating", TableInfo.Column("rating", "REAL", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSubjects: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSubjects: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSubjects: TableInfo = TableInfo("subjects", _columnsSubjects, _foreignKeysSubjects,
            _indicesSubjects)
        val _existingSubjects: TableInfo = read(connection, "subjects")
        if (!_infoSubjects.equals(_existingSubjects)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |subjects(com.studytrakt.app.data.SubjectEntity).
              | Expected:
              |""".trimMargin() + _infoSubjects + """
              |
              | Found:
              |""".trimMargin() + _existingSubjects)
        }
        val _columnsSeasons: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSeasons.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("subjectId", TableInfo.Column("subjectId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("number", TableInfo.Column("number", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("description", TableInfo.Column("description", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("posterUri", TableInfo.Column("posterUri", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("startDate", TableInfo.Column("startDate", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("completedDate", TableInfo.Column("completedDate", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("sortOrder", TableInfo.Column("sortOrder", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("rating", TableInfo.Column("rating", "REAL", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("review", TableInfo.Column("review", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSeasons.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSeasons: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysSeasons.add(TableInfo.ForeignKey("subjects", "CASCADE", "NO ACTION",
            listOf("subjectId"), listOf("id")))
        val _indicesSeasons: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSeasons.add(TableInfo.Index("index_seasons_subjectId", false, listOf("subjectId"),
            listOf("ASC")))
        val _infoSeasons: TableInfo = TableInfo("seasons", _columnsSeasons, _foreignKeysSeasons,
            _indicesSeasons)
        val _existingSeasons: TableInfo = read(connection, "seasons")
        if (!_infoSeasons.equals(_existingSeasons)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |seasons(com.studytrakt.app.data.SeasonEntity).
              | Expected:
              |""".trimMargin() + _infoSeasons + """
              |
              | Found:
              |""".trimMargin() + _existingSeasons)
        }
        val _columnsLectures: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsLectures.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("subjectId", TableInfo.Column("subjectId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("seasonId", TableInfo.Column("seasonId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("number", TableInfo.Column("number", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("durationMinutes", TableInfo.Column("durationMinutes", "INTEGER",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("sortOrder", TableInfo.Column("sortOrder", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("completedAt", TableInfo.Column("completedAt", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("thumbnailUri", TableInfo.Column("thumbnailUri", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("overview", TableInfo.Column("overview", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("instructorName", TableInfo.Column("instructorName", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("assistantName", TableInfo.Column("assistantName", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("lectureDate", TableInfo.Column("lectureDate", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("rating", TableInfo.Column("rating", "REAL", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("attachmentNote", TableInfo.Column("attachmentNote", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLectures.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysLectures: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysLectures.add(TableInfo.ForeignKey("subjects", "CASCADE", "NO ACTION",
            listOf("subjectId"), listOf("id")))
        _foreignKeysLectures.add(TableInfo.ForeignKey("seasons", "CASCADE", "NO ACTION",
            listOf("seasonId"), listOf("id")))
        val _indicesLectures: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesLectures.add(TableInfo.Index("index_lectures_subjectId", false, listOf("subjectId"),
            listOf("ASC")))
        _indicesLectures.add(TableInfo.Index("index_lectures_seasonId", false, listOf("seasonId"),
            listOf("ASC")))
        val _infoLectures: TableInfo = TableInfo("lectures", _columnsLectures, _foreignKeysLectures,
            _indicesLectures)
        val _existingLectures: TableInfo = read(connection, "lectures")
        if (!_infoLectures.equals(_existingLectures)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |lectures(com.studytrakt.app.data.LectureEntity).
              | Expected:
              |""".trimMargin() + _infoLectures + """
              |
              | Found:
              |""".trimMargin() + _existingLectures)
        }
        val _columnsSourceLinks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSourceLinks.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSourceLinks.put("subjectId", TableInfo.Column("subjectId", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSourceLinks.put("seasonId", TableInfo.Column("seasonId", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSourceLinks.put("lectureId", TableInfo.Column("lectureId", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSourceLinks.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSourceLinks.put("url", TableInfo.Column("url", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSourceLinks.put("kind", TableInfo.Column("kind", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSourceLinks.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSourceLinks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysSourceLinks.add(TableInfo.ForeignKey("subjects", "CASCADE", "NO ACTION",
            listOf("subjectId"), listOf("id")))
        _foreignKeysSourceLinks.add(TableInfo.ForeignKey("lectures", "CASCADE", "NO ACTION",
            listOf("lectureId"), listOf("id")))
        val _indicesSourceLinks: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSourceLinks.add(TableInfo.Index("index_source_links_subjectId", false,
            listOf("subjectId"), listOf("ASC")))
        _indicesSourceLinks.add(TableInfo.Index("index_source_links_lectureId", false,
            listOf("lectureId"), listOf("ASC")))
        val _infoSourceLinks: TableInfo = TableInfo("source_links", _columnsSourceLinks,
            _foreignKeysSourceLinks, _indicesSourceLinks)
        val _existingSourceLinks: TableInfo = read(connection, "source_links")
        if (!_infoSourceLinks.equals(_existingSourceLinks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |source_links(com.studytrakt.app.data.SourceLinkEntity).
              | Expected:
              |""".trimMargin() + _infoSourceLinks + """
              |
              | Found:
              |""".trimMargin() + _existingSourceLinks)
        }
        val _columnsStudyHistory: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStudyHistory.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("subjectId", TableInfo.Column("subjectId", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("lectureId", TableInfo.Column("lectureId", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("subjectName", TableInfo.Column("subjectName", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("lectureTitle", TableInfo.Column("lectureTitle", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("lectureNumber", TableInfo.Column("lectureNumber", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("previousStatus", TableInfo.Column("previousStatus", "TEXT", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("newStatus", TableInfo.Column("newStatus", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("seasonId", TableInfo.Column("seasonId", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("seasonNumber", TableInfo.Column("seasonNumber", "INTEGER", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudyHistory.put("seasonTitle", TableInfo.Column("seasonTitle", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStudyHistory: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysStudyHistory.add(TableInfo.ForeignKey("subjects", "CASCADE", "NO ACTION",
            listOf("subjectId"), listOf("id")))
        _foreignKeysStudyHistory.add(TableInfo.ForeignKey("lectures", "CASCADE", "NO ACTION",
            listOf("lectureId"), listOf("id")))
        val _indicesStudyHistory: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesStudyHistory.add(TableInfo.Index("index_study_history_subjectId", false,
            listOf("subjectId"), listOf("ASC")))
        _indicesStudyHistory.add(TableInfo.Index("index_study_history_lectureId", false,
            listOf("lectureId"), listOf("ASC")))
        _indicesStudyHistory.add(TableInfo.Index("index_study_history_timestamp", false,
            listOf("timestamp"), listOf("ASC")))
        val _infoStudyHistory: TableInfo = TableInfo("study_history", _columnsStudyHistory,
            _foreignKeysStudyHistory, _indicesStudyHistory)
        val _existingStudyHistory: TableInfo = read(connection, "study_history")
        if (!_infoStudyHistory.equals(_existingStudyHistory)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |study_history(com.studytrakt.app.data.StudyHistoryEntity).
              | Expected:
              |""".trimMargin() + _infoStudyHistory + """
              |
              | Found:
              |""".trimMargin() + _existingStudyHistory)
        }
        val _columnsStudySessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStudySessions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStudySessions.put("subjectId", TableInfo.Column("subjectId", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudySessions.put("lectureId", TableInfo.Column("lectureId", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudySessions.put("startedAt", TableInfo.Column("startedAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStudySessions.put("endedAt", TableInfo.Column("endedAt", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStudySessions.put("durationSeconds", TableInfo.Column("durationSeconds", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStudySessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysStudySessions.add(TableInfo.ForeignKey("subjects", "CASCADE", "NO ACTION",
            listOf("subjectId"), listOf("id")))
        _foreignKeysStudySessions.add(TableInfo.ForeignKey("lectures", "SET NULL", "NO ACTION",
            listOf("lectureId"), listOf("id")))
        val _indicesStudySessions: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesStudySessions.add(TableInfo.Index("index_study_sessions_subjectId", false,
            listOf("subjectId"), listOf("ASC")))
        _indicesStudySessions.add(TableInfo.Index("index_study_sessions_lectureId", false,
            listOf("lectureId"), listOf("ASC")))
        val _infoStudySessions: TableInfo = TableInfo("study_sessions", _columnsStudySessions,
            _foreignKeysStudySessions, _indicesStudySessions)
        val _existingStudySessions: TableInfo = read(connection, "study_sessions")
        if (!_infoStudySessions.equals(_existingStudySessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |study_sessions(com.studytrakt.app.data.StudySessionEntity).
              | Expected:
              |""".trimMargin() + _infoStudySessions + """
              |
              | Found:
              |""".trimMargin() + _existingStudySessions)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "subjects", "seasons",
        "lectures", "source_links", "study_history", "study_sessions")
  }

  public override fun clearAllTables() {
    super.performClear(true, "subjects", "seasons", "lectures", "source_links", "study_history",
        "study_sessions")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(StudyTraktDao::class, StudyTraktDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun dao(): StudyTraktDao = _studyTraktDao.value
}
