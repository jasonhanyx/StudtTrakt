package com.studytrakt.app.`data`

import androidx.collection.LongSparseArray
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndex
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.room.util.recursiveFetchLongSparseArray
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class StudyTraktDao_Impl(
  __db: RoomDatabase,
) : StudyTraktDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSubjectEntity: EntityInsertAdapter<SubjectEntity>

  private val __insertAdapterOfSeasonEntity: EntityInsertAdapter<SeasonEntity>

  private val __insertAdapterOfLectureEntity: EntityInsertAdapter<LectureEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfSourceLinkEntity: EntityInsertAdapter<SourceLinkEntity>

  private val __insertAdapterOfStudyHistoryEntity: EntityInsertAdapter<StudyHistoryEntity>

  private val __insertAdapterOfStudySessionEntity: EntityInsertAdapter<StudySessionEntity>

  private val __deleteAdapterOfSubjectEntity: EntityDeleteOrUpdateAdapter<SubjectEntity>

  private val __deleteAdapterOfSeasonEntity: EntityDeleteOrUpdateAdapter<SeasonEntity>

  private val __deleteAdapterOfLectureEntity: EntityDeleteOrUpdateAdapter<LectureEntity>

  private val __deleteAdapterOfSourceLinkEntity: EntityDeleteOrUpdateAdapter<SourceLinkEntity>

  private val __updateAdapterOfSubjectEntity: EntityDeleteOrUpdateAdapter<SubjectEntity>

  private val __updateAdapterOfSeasonEntity: EntityDeleteOrUpdateAdapter<SeasonEntity>

  private val __updateAdapterOfLectureEntity: EntityDeleteOrUpdateAdapter<LectureEntity>

  private val __updateAdapterOfSourceLinkEntity: EntityDeleteOrUpdateAdapter<SourceLinkEntity>

  private val __updateAdapterOfStudySessionEntity: EntityDeleteOrUpdateAdapter<StudySessionEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSubjectEntity = object : EntityInsertAdapter<SubjectEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `subjects` (`id`,`name`,`description`,`teacherName`,`semester`,`coverColorHex`,`sortOrder`,`createdAt`,`posterUri`,`backdropUri`,`assistantName`,`department`,`rating`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SubjectEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.description)
        statement.bindText(4, entity.teacherName)
        statement.bindText(5, entity.semester)
        statement.bindLong(6, entity.coverColorHex)
        statement.bindLong(7, entity.sortOrder.toLong())
        statement.bindLong(8, entity.createdAt)
        val _tmpPosterUri: String? = entity.posterUri
        if (_tmpPosterUri == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpPosterUri)
        }
        val _tmpBackdropUri: String? = entity.backdropUri
        if (_tmpBackdropUri == null) {
          statement.bindNull(10)
        } else {
          statement.bindText(10, _tmpBackdropUri)
        }
        statement.bindText(11, entity.assistantName)
        statement.bindText(12, entity.department)
        val _tmpRating: Float? = entity.rating
        if (_tmpRating == null) {
          statement.bindNull(13)
        } else {
          statement.bindDouble(13, _tmpRating.toDouble())
        }
        statement.bindText(14, entity.notes)
      }
    }
    this.__insertAdapterOfSeasonEntity = object : EntityInsertAdapter<SeasonEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `seasons` (`id`,`subjectId`,`number`,`title`,`description`,`posterUri`,`startDate`,`completedDate`,`sortOrder`,`createdAt`,`rating`,`review`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SeasonEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.subjectId)
        statement.bindLong(3, entity.number.toLong())
        statement.bindText(4, entity.title)
        statement.bindText(5, entity.description)
        val _tmpPosterUri: String? = entity.posterUri
        if (_tmpPosterUri == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpPosterUri)
        }
        val _tmpStartDate: Long? = entity.startDate
        if (_tmpStartDate == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpStartDate)
        }
        val _tmpCompletedDate: Long? = entity.completedDate
        if (_tmpCompletedDate == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpCompletedDate)
        }
        statement.bindLong(9, entity.sortOrder.toLong())
        statement.bindLong(10, entity.createdAt)
        val _tmpRating: Float? = entity.rating
        if (_tmpRating == null) {
          statement.bindNull(11)
        } else {
          statement.bindDouble(11, _tmpRating.toDouble())
        }
        statement.bindText(12, entity.review)
        statement.bindText(13, entity.notes)
      }
    }
    this.__insertAdapterOfLectureEntity = object : EntityInsertAdapter<LectureEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `lectures` (`id`,`subjectId`,`seasonId`,`number`,`title`,`durationMinutes`,`status`,`sortOrder`,`updatedAt`,`completedAt`,`thumbnailUri`,`overview`,`instructorName`,`assistantName`,`lectureDate`,`rating`,`notes`,`attachmentNote`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LectureEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.subjectId)
        statement.bindLong(3, entity.seasonId)
        statement.bindLong(4, entity.number.toLong())
        statement.bindText(5, entity.title)
        val _tmpDurationMinutes: Int? = entity.durationMinutes
        if (_tmpDurationMinutes == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpDurationMinutes.toLong())
        }
        val _tmp: String = __converters.fromStatus(entity.status)
        statement.bindText(7, _tmp)
        statement.bindLong(8, entity.sortOrder.toLong())
        statement.bindLong(9, entity.updatedAt)
        val _tmpCompletedAt: Long? = entity.completedAt
        if (_tmpCompletedAt == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpCompletedAt)
        }
        val _tmpThumbnailUri: String? = entity.thumbnailUri
        if (_tmpThumbnailUri == null) {
          statement.bindNull(11)
        } else {
          statement.bindText(11, _tmpThumbnailUri)
        }
        statement.bindText(12, entity.overview)
        statement.bindText(13, entity.instructorName)
        statement.bindText(14, entity.assistantName)
        val _tmpLectureDate: Long? = entity.lectureDate
        if (_tmpLectureDate == null) {
          statement.bindNull(15)
        } else {
          statement.bindLong(15, _tmpLectureDate)
        }
        val _tmpRating: Float? = entity.rating
        if (_tmpRating == null) {
          statement.bindNull(16)
        } else {
          statement.bindDouble(16, _tmpRating.toDouble())
        }
        statement.bindText(17, entity.notes)
        statement.bindText(18, entity.attachmentNote)
        statement.bindLong(19, entity.createdAt)
      }
    }
    this.__insertAdapterOfSourceLinkEntity = object : EntityInsertAdapter<SourceLinkEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `source_links` (`id`,`subjectId`,`seasonId`,`lectureId`,`title`,`url`,`kind`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SourceLinkEntity) {
        statement.bindLong(1, entity.id)
        val _tmpSubjectId: Long? = entity.subjectId
        if (_tmpSubjectId == null) {
          statement.bindNull(2)
        } else {
          statement.bindLong(2, _tmpSubjectId)
        }
        val _tmpSeasonId: Long? = entity.seasonId
        if (_tmpSeasonId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpSeasonId)
        }
        val _tmpLectureId: Long? = entity.lectureId
        if (_tmpLectureId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpLectureId)
        }
        statement.bindText(5, entity.title)
        statement.bindText(6, entity.url)
        statement.bindText(7, entity.kind)
        statement.bindLong(8, entity.createdAt)
      }
    }
    this.__insertAdapterOfStudyHistoryEntity = object : EntityInsertAdapter<StudyHistoryEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `study_history` (`id`,`subjectId`,`lectureId`,`subjectName`,`lectureTitle`,`lectureNumber`,`previousStatus`,`newStatus`,`timestamp`,`seasonId`,`seasonNumber`,`seasonTitle`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StudyHistoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.subjectId)
        statement.bindLong(3, entity.lectureId)
        statement.bindText(4, entity.subjectName)
        statement.bindText(5, entity.lectureTitle)
        statement.bindLong(6, entity.lectureNumber.toLong())
        val _tmpPreviousStatus: String? = entity.previousStatus
        if (_tmpPreviousStatus == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpPreviousStatus)
        }
        statement.bindText(8, entity.newStatus)
        statement.bindLong(9, entity.timestamp)
        val _tmpSeasonId: Long? = entity.seasonId
        if (_tmpSeasonId == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpSeasonId)
        }
        val _tmpSeasonNumber: Int? = entity.seasonNumber
        if (_tmpSeasonNumber == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmpSeasonNumber.toLong())
        }
        statement.bindText(12, entity.seasonTitle)
      }
    }
    this.__insertAdapterOfStudySessionEntity = object : EntityInsertAdapter<StudySessionEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `study_sessions` (`id`,`subjectId`,`lectureId`,`startedAt`,`endedAt`,`durationSeconds`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StudySessionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.subjectId)
        val _tmpLectureId: Long? = entity.lectureId
        if (_tmpLectureId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpLectureId)
        }
        statement.bindLong(4, entity.startedAt)
        val _tmpEndedAt: Long? = entity.endedAt
        if (_tmpEndedAt == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpEndedAt)
        }
        statement.bindLong(6, entity.durationSeconds)
      }
    }
    this.__deleteAdapterOfSubjectEntity = object : EntityDeleteOrUpdateAdapter<SubjectEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `subjects` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SubjectEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfSeasonEntity = object : EntityDeleteOrUpdateAdapter<SeasonEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `seasons` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SeasonEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfLectureEntity = object : EntityDeleteOrUpdateAdapter<LectureEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `lectures` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: LectureEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfSourceLinkEntity = object :
        EntityDeleteOrUpdateAdapter<SourceLinkEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `source_links` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SourceLinkEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfSubjectEntity = object : EntityDeleteOrUpdateAdapter<SubjectEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `subjects` SET `id` = ?,`name` = ?,`description` = ?,`teacherName` = ?,`semester` = ?,`coverColorHex` = ?,`sortOrder` = ?,`createdAt` = ?,`posterUri` = ?,`backdropUri` = ?,`assistantName` = ?,`department` = ?,`rating` = ?,`notes` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SubjectEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.description)
        statement.bindText(4, entity.teacherName)
        statement.bindText(5, entity.semester)
        statement.bindLong(6, entity.coverColorHex)
        statement.bindLong(7, entity.sortOrder.toLong())
        statement.bindLong(8, entity.createdAt)
        val _tmpPosterUri: String? = entity.posterUri
        if (_tmpPosterUri == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpPosterUri)
        }
        val _tmpBackdropUri: String? = entity.backdropUri
        if (_tmpBackdropUri == null) {
          statement.bindNull(10)
        } else {
          statement.bindText(10, _tmpBackdropUri)
        }
        statement.bindText(11, entity.assistantName)
        statement.bindText(12, entity.department)
        val _tmpRating: Float? = entity.rating
        if (_tmpRating == null) {
          statement.bindNull(13)
        } else {
          statement.bindDouble(13, _tmpRating.toDouble())
        }
        statement.bindText(14, entity.notes)
        statement.bindLong(15, entity.id)
      }
    }
    this.__updateAdapterOfSeasonEntity = object : EntityDeleteOrUpdateAdapter<SeasonEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `seasons` SET `id` = ?,`subjectId` = ?,`number` = ?,`title` = ?,`description` = ?,`posterUri` = ?,`startDate` = ?,`completedDate` = ?,`sortOrder` = ?,`createdAt` = ?,`rating` = ?,`review` = ?,`notes` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SeasonEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.subjectId)
        statement.bindLong(3, entity.number.toLong())
        statement.bindText(4, entity.title)
        statement.bindText(5, entity.description)
        val _tmpPosterUri: String? = entity.posterUri
        if (_tmpPosterUri == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpPosterUri)
        }
        val _tmpStartDate: Long? = entity.startDate
        if (_tmpStartDate == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpStartDate)
        }
        val _tmpCompletedDate: Long? = entity.completedDate
        if (_tmpCompletedDate == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpCompletedDate)
        }
        statement.bindLong(9, entity.sortOrder.toLong())
        statement.bindLong(10, entity.createdAt)
        val _tmpRating: Float? = entity.rating
        if (_tmpRating == null) {
          statement.bindNull(11)
        } else {
          statement.bindDouble(11, _tmpRating.toDouble())
        }
        statement.bindText(12, entity.review)
        statement.bindText(13, entity.notes)
        statement.bindLong(14, entity.id)
      }
    }
    this.__updateAdapterOfLectureEntity = object : EntityDeleteOrUpdateAdapter<LectureEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `lectures` SET `id` = ?,`subjectId` = ?,`seasonId` = ?,`number` = ?,`title` = ?,`durationMinutes` = ?,`status` = ?,`sortOrder` = ?,`updatedAt` = ?,`completedAt` = ?,`thumbnailUri` = ?,`overview` = ?,`instructorName` = ?,`assistantName` = ?,`lectureDate` = ?,`rating` = ?,`notes` = ?,`attachmentNote` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: LectureEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.subjectId)
        statement.bindLong(3, entity.seasonId)
        statement.bindLong(4, entity.number.toLong())
        statement.bindText(5, entity.title)
        val _tmpDurationMinutes: Int? = entity.durationMinutes
        if (_tmpDurationMinutes == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpDurationMinutes.toLong())
        }
        val _tmp: String = __converters.fromStatus(entity.status)
        statement.bindText(7, _tmp)
        statement.bindLong(8, entity.sortOrder.toLong())
        statement.bindLong(9, entity.updatedAt)
        val _tmpCompletedAt: Long? = entity.completedAt
        if (_tmpCompletedAt == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpCompletedAt)
        }
        val _tmpThumbnailUri: String? = entity.thumbnailUri
        if (_tmpThumbnailUri == null) {
          statement.bindNull(11)
        } else {
          statement.bindText(11, _tmpThumbnailUri)
        }
        statement.bindText(12, entity.overview)
        statement.bindText(13, entity.instructorName)
        statement.bindText(14, entity.assistantName)
        val _tmpLectureDate: Long? = entity.lectureDate
        if (_tmpLectureDate == null) {
          statement.bindNull(15)
        } else {
          statement.bindLong(15, _tmpLectureDate)
        }
        val _tmpRating: Float? = entity.rating
        if (_tmpRating == null) {
          statement.bindNull(16)
        } else {
          statement.bindDouble(16, _tmpRating.toDouble())
        }
        statement.bindText(17, entity.notes)
        statement.bindText(18, entity.attachmentNote)
        statement.bindLong(19, entity.createdAt)
        statement.bindLong(20, entity.id)
      }
    }
    this.__updateAdapterOfSourceLinkEntity = object :
        EntityDeleteOrUpdateAdapter<SourceLinkEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `source_links` SET `id` = ?,`subjectId` = ?,`seasonId` = ?,`lectureId` = ?,`title` = ?,`url` = ?,`kind` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SourceLinkEntity) {
        statement.bindLong(1, entity.id)
        val _tmpSubjectId: Long? = entity.subjectId
        if (_tmpSubjectId == null) {
          statement.bindNull(2)
        } else {
          statement.bindLong(2, _tmpSubjectId)
        }
        val _tmpSeasonId: Long? = entity.seasonId
        if (_tmpSeasonId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpSeasonId)
        }
        val _tmpLectureId: Long? = entity.lectureId
        if (_tmpLectureId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpLectureId)
        }
        statement.bindText(5, entity.title)
        statement.bindText(6, entity.url)
        statement.bindText(7, entity.kind)
        statement.bindLong(8, entity.createdAt)
        statement.bindLong(9, entity.id)
      }
    }
    this.__updateAdapterOfStudySessionEntity = object :
        EntityDeleteOrUpdateAdapter<StudySessionEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `study_sessions` SET `id` = ?,`subjectId` = ?,`lectureId` = ?,`startedAt` = ?,`endedAt` = ?,`durationSeconds` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: StudySessionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.subjectId)
        val _tmpLectureId: Long? = entity.lectureId
        if (_tmpLectureId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpLectureId)
        }
        statement.bindLong(4, entity.startedAt)
        val _tmpEndedAt: Long? = entity.endedAt
        if (_tmpEndedAt == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpEndedAt)
        }
        statement.bindLong(6, entity.durationSeconds)
        statement.bindLong(7, entity.id)
      }
    }
  }

  public override suspend fun insertSubject(subject: SubjectEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfSubjectEntity.insertAndReturnId(_connection, subject)
    _result
  }

  public override suspend fun insertSeason(season: SeasonEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfSeasonEntity.insertAndReturnId(_connection, season)
    _result
  }

  public override suspend fun insertLecture(lecture: LectureEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfLectureEntity.insertAndReturnId(_connection, lecture)
    _result
  }

  public override suspend fun insertSourceLink(link: SourceLinkEntity): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfSourceLinkEntity.insertAndReturnId(_connection, link)
    _result
  }

  public override suspend fun insertHistory(event: StudyHistoryEntity): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfStudyHistoryEntity.insertAndReturnId(_connection, event)
    _result
  }

  public override suspend fun insertStudySession(session: StudySessionEntity): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfStudySessionEntity.insertAndReturnId(_connection, session)
    _result
  }

  public override suspend fun deleteSubject(subject: SubjectEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __deleteAdapterOfSubjectEntity.handle(_connection, subject)
  }

  public override suspend fun deleteSeason(season: SeasonEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __deleteAdapterOfSeasonEntity.handle(_connection, season)
  }

  public override suspend fun deleteLecture(lecture: LectureEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __deleteAdapterOfLectureEntity.handle(_connection, lecture)
  }

  public override suspend fun deleteSourceLink(link: SourceLinkEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfSourceLinkEntity.handle(_connection, link)
  }

  public override suspend fun updateSubject(subject: SubjectEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfSubjectEntity.handle(_connection, subject)
  }

  public override suspend fun updateSeason(season: SeasonEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfSeasonEntity.handle(_connection, season)
  }

  public override suspend fun updateSeasons(seasons: List<SeasonEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfSeasonEntity.handleMultiple(_connection, seasons)
  }

  public override suspend fun updateLecture(lecture: LectureEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfLectureEntity.handle(_connection, lecture)
  }

  public override suspend fun updateLectures(lectures: List<LectureEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfLectureEntity.handleMultiple(_connection, lectures)
  }

  public override suspend fun updateSourceLink(link: SourceLinkEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfSourceLinkEntity.handle(_connection, link)
  }

  public override suspend fun updateStudySession(session: StudySessionEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfStudySessionEntity.handle(_connection, session)
  }

  public override suspend fun changeLectureStatus(
    lectureId: Long,
    newStatus: LectureStatus,
    now: Long,
  ): Unit = performInTransactionSuspending(__db) {
    super@StudyTraktDao_Impl.changeLectureStatus(lectureId, newStatus, now)
  }

  public override fun observeSubjectsWithLectures(): Flow<List<SubjectWithLectures>> {
    val _sql: String = "SELECT * FROM subjects ORDER BY sortOrder ASC, createdAt DESC"
    return createFlow(__db, true, arrayOf("lectures", "seasons", "source_links", "subjects")) {
        _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfTeacherName: Int = getColumnIndexOrThrow(_stmt, "teacherName")
        val _columnIndexOfSemester: Int = getColumnIndexOrThrow(_stmt, "semester")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfPosterUri: Int = getColumnIndexOrThrow(_stmt, "posterUri")
        val _columnIndexOfBackdropUri: Int = getColumnIndexOrThrow(_stmt, "backdropUri")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfDepartment: Int = getColumnIndexOrThrow(_stmt, "department")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _collectionLectures: LongSparseArray<MutableList<LectureEntity>> =
            LongSparseArray<MutableList<LectureEntity>>()
        val _collectionSeasons: LongSparseArray<MutableList<SeasonEntity>> =
            LongSparseArray<MutableList<SeasonEntity>>()
        val _collectionLinks: LongSparseArray<MutableList<SourceLinkEntity>> =
            LongSparseArray<MutableList<SourceLinkEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionLectures.containsKey(_tmpKey)) {
            _collectionLectures.put(_tmpKey, mutableListOf())
          }
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionSeasons.containsKey(_tmpKey_1)) {
            _collectionSeasons.put(_tmpKey_1, mutableListOf())
          }
          val _tmpKey_2: Long
          _tmpKey_2 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionLinks.containsKey(_tmpKey_2)) {
            _collectionLinks.put(_tmpKey_2, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiplecturesAscomStudytraktAppDataLectureEntity(_connection,
            _collectionLectures)
        __fetchRelationshipseasonsAscomStudytraktAppDataSeasonEntity(_connection,
            _collectionSeasons)
        __fetchRelationshipsourceLinksAscomStudytraktAppDataSourceLinkEntity(_connection,
            _collectionLinks)
        val _result: MutableList<SubjectWithLectures> = mutableListOf()
        while (_stmt.step()) {
          val _item: SubjectWithLectures
          val _tmpSubject: SubjectEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpTeacherName: String
          _tmpTeacherName = _stmt.getText(_columnIndexOfTeacherName)
          val _tmpSemester: String
          _tmpSemester = _stmt.getText(_columnIndexOfSemester)
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpBackdropUri: String?
          if (_stmt.isNull(_columnIndexOfBackdropUri)) {
            _tmpBackdropUri = null
          } else {
            _tmpBackdropUri = _stmt.getText(_columnIndexOfBackdropUri)
          }
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpDepartment: String
          _tmpDepartment = _stmt.getText(_columnIndexOfDepartment)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _tmpSubject =
              SubjectEntity(_tmpId,_tmpName,_tmpDescription,_tmpTeacherName,_tmpSemester,_tmpCoverColorHex,_tmpSortOrder,_tmpCreatedAt,_tmpPosterUri,_tmpBackdropUri,_tmpAssistantName,_tmpDepartment,_tmpRating,_tmpNotes)
          val _tmpLecturesCollection: MutableList<LectureEntity>
          val _tmpKey_3: Long
          _tmpKey_3 = _stmt.getLong(_columnIndexOfId)
          _tmpLecturesCollection = checkNotNull(_collectionLectures.get(_tmpKey_3))
          val _tmpSeasonsCollection: MutableList<SeasonEntity>
          val _tmpKey_4: Long
          _tmpKey_4 = _stmt.getLong(_columnIndexOfId)
          _tmpSeasonsCollection = checkNotNull(_collectionSeasons.get(_tmpKey_4))
          val _tmpLinksCollection: MutableList<SourceLinkEntity>
          val _tmpKey_5: Long
          _tmpKey_5 = _stmt.getLong(_columnIndexOfId)
          _tmpLinksCollection = checkNotNull(_collectionLinks.get(_tmpKey_5))
          _item =
              SubjectWithLectures(_tmpSubject,_tmpLecturesCollection,_tmpSeasonsCollection,_tmpLinksCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSubjectWithLectures(subjectId: Long): Flow<SubjectWithLectures?> {
    val _sql: String = "SELECT * FROM subjects WHERE id = ?"
    return createFlow(__db, true, arrayOf("lectures", "seasons", "source_links", "subjects")) {
        _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfTeacherName: Int = getColumnIndexOrThrow(_stmt, "teacherName")
        val _columnIndexOfSemester: Int = getColumnIndexOrThrow(_stmt, "semester")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfPosterUri: Int = getColumnIndexOrThrow(_stmt, "posterUri")
        val _columnIndexOfBackdropUri: Int = getColumnIndexOrThrow(_stmt, "backdropUri")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfDepartment: Int = getColumnIndexOrThrow(_stmt, "department")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _collectionLectures: LongSparseArray<MutableList<LectureEntity>> =
            LongSparseArray<MutableList<LectureEntity>>()
        val _collectionSeasons: LongSparseArray<MutableList<SeasonEntity>> =
            LongSparseArray<MutableList<SeasonEntity>>()
        val _collectionLinks: LongSparseArray<MutableList<SourceLinkEntity>> =
            LongSparseArray<MutableList<SourceLinkEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionLectures.containsKey(_tmpKey)) {
            _collectionLectures.put(_tmpKey, mutableListOf())
          }
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionSeasons.containsKey(_tmpKey_1)) {
            _collectionSeasons.put(_tmpKey_1, mutableListOf())
          }
          val _tmpKey_2: Long
          _tmpKey_2 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionLinks.containsKey(_tmpKey_2)) {
            _collectionLinks.put(_tmpKey_2, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiplecturesAscomStudytraktAppDataLectureEntity(_connection,
            _collectionLectures)
        __fetchRelationshipseasonsAscomStudytraktAppDataSeasonEntity(_connection,
            _collectionSeasons)
        __fetchRelationshipsourceLinksAscomStudytraktAppDataSourceLinkEntity(_connection,
            _collectionLinks)
        val _result: SubjectWithLectures?
        if (_stmt.step()) {
          val _tmpSubject: SubjectEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpTeacherName: String
          _tmpTeacherName = _stmt.getText(_columnIndexOfTeacherName)
          val _tmpSemester: String
          _tmpSemester = _stmt.getText(_columnIndexOfSemester)
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpBackdropUri: String?
          if (_stmt.isNull(_columnIndexOfBackdropUri)) {
            _tmpBackdropUri = null
          } else {
            _tmpBackdropUri = _stmt.getText(_columnIndexOfBackdropUri)
          }
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpDepartment: String
          _tmpDepartment = _stmt.getText(_columnIndexOfDepartment)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _tmpSubject =
              SubjectEntity(_tmpId,_tmpName,_tmpDescription,_tmpTeacherName,_tmpSemester,_tmpCoverColorHex,_tmpSortOrder,_tmpCreatedAt,_tmpPosterUri,_tmpBackdropUri,_tmpAssistantName,_tmpDepartment,_tmpRating,_tmpNotes)
          val _tmpLecturesCollection: MutableList<LectureEntity>
          val _tmpKey_3: Long
          _tmpKey_3 = _stmt.getLong(_columnIndexOfId)
          _tmpLecturesCollection = checkNotNull(_collectionLectures.get(_tmpKey_3))
          val _tmpSeasonsCollection: MutableList<SeasonEntity>
          val _tmpKey_4: Long
          _tmpKey_4 = _stmt.getLong(_columnIndexOfId)
          _tmpSeasonsCollection = checkNotNull(_collectionSeasons.get(_tmpKey_4))
          val _tmpLinksCollection: MutableList<SourceLinkEntity>
          val _tmpKey_5: Long
          _tmpKey_5 = _stmt.getLong(_columnIndexOfId)
          _tmpLinksCollection = checkNotNull(_collectionLinks.get(_tmpKey_5))
          _result =
              SubjectWithLectures(_tmpSubject,_tmpLecturesCollection,_tmpSeasonsCollection,_tmpLinksCollection)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSubjectById(subjectId: Long): SubjectEntity? {
    val _sql: String = "SELECT * FROM subjects WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfTeacherName: Int = getColumnIndexOrThrow(_stmt, "teacherName")
        val _columnIndexOfSemester: Int = getColumnIndexOrThrow(_stmt, "semester")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfPosterUri: Int = getColumnIndexOrThrow(_stmt, "posterUri")
        val _columnIndexOfBackdropUri: Int = getColumnIndexOrThrow(_stmt, "backdropUri")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfDepartment: Int = getColumnIndexOrThrow(_stmt, "department")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: SubjectEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpTeacherName: String
          _tmpTeacherName = _stmt.getText(_columnIndexOfTeacherName)
          val _tmpSemester: String
          _tmpSemester = _stmt.getText(_columnIndexOfSemester)
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpBackdropUri: String?
          if (_stmt.isNull(_columnIndexOfBackdropUri)) {
            _tmpBackdropUri = null
          } else {
            _tmpBackdropUri = _stmt.getText(_columnIndexOfBackdropUri)
          }
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpDepartment: String
          _tmpDepartment = _stmt.getText(_columnIndexOfDepartment)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _result =
              SubjectEntity(_tmpId,_tmpName,_tmpDescription,_tmpTeacherName,_tmpSemester,_tmpCoverColorHex,_tmpSortOrder,_tmpCreatedAt,_tmpPosterUri,_tmpBackdropUri,_tmpAssistantName,_tmpDepartment,_tmpRating,_tmpNotes)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSubjectEntity(subjectId: Long): Flow<SubjectEntity?> {
    val _sql: String = "SELECT * FROM subjects WHERE id = ?"
    return createFlow(__db, false, arrayOf("subjects")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfTeacherName: Int = getColumnIndexOrThrow(_stmt, "teacherName")
        val _columnIndexOfSemester: Int = getColumnIndexOrThrow(_stmt, "semester")
        val _columnIndexOfCoverColorHex: Int = getColumnIndexOrThrow(_stmt, "coverColorHex")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfPosterUri: Int = getColumnIndexOrThrow(_stmt, "posterUri")
        val _columnIndexOfBackdropUri: Int = getColumnIndexOrThrow(_stmt, "backdropUri")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfDepartment: Int = getColumnIndexOrThrow(_stmt, "department")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: SubjectEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpTeacherName: String
          _tmpTeacherName = _stmt.getText(_columnIndexOfTeacherName)
          val _tmpSemester: String
          _tmpSemester = _stmt.getText(_columnIndexOfSemester)
          val _tmpCoverColorHex: Long
          _tmpCoverColorHex = _stmt.getLong(_columnIndexOfCoverColorHex)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpBackdropUri: String?
          if (_stmt.isNull(_columnIndexOfBackdropUri)) {
            _tmpBackdropUri = null
          } else {
            _tmpBackdropUri = _stmt.getText(_columnIndexOfBackdropUri)
          }
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpDepartment: String
          _tmpDepartment = _stmt.getText(_columnIndexOfDepartment)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _result =
              SubjectEntity(_tmpId,_tmpName,_tmpDescription,_tmpTeacherName,_tmpSemester,_tmpCoverColorHex,_tmpSortOrder,_tmpCreatedAt,_tmpPosterUri,_tmpBackdropUri,_tmpAssistantName,_tmpDepartment,_tmpRating,_tmpNotes)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSeasonsForSubject(subjectId: Long): Flow<List<SeasonEntity>> {
    val _sql: String =
        "SELECT * FROM seasons WHERE subjectId = ? ORDER BY sortOrder ASC, number ASC"
    return createFlow(__db, false, arrayOf("seasons")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfPosterUri: Int = getColumnIndexOrThrow(_stmt, "posterUri")
        val _columnIndexOfStartDate: Int = getColumnIndexOrThrow(_stmt, "startDate")
        val _columnIndexOfCompletedDate: Int = getColumnIndexOrThrow(_stmt, "completedDate")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfReview: Int = getColumnIndexOrThrow(_stmt, "review")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<SeasonEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SeasonEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpStartDate: Long?
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmpStartDate = null
          } else {
            _tmpStartDate = _stmt.getLong(_columnIndexOfStartDate)
          }
          val _tmpCompletedDate: Long?
          if (_stmt.isNull(_columnIndexOfCompletedDate)) {
            _tmpCompletedDate = null
          } else {
            _tmpCompletedDate = _stmt.getLong(_columnIndexOfCompletedDate)
          }
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpReview: String
          _tmpReview = _stmt.getText(_columnIndexOfReview)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _item =
              SeasonEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDescription,_tmpPosterUri,_tmpStartDate,_tmpCompletedDate,_tmpSortOrder,_tmpCreatedAt,_tmpRating,_tmpReview,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSeasonsForSubjectList(subjectId: Long): List<SeasonEntity> {
    val _sql: String =
        "SELECT * FROM seasons WHERE subjectId = ? ORDER BY sortOrder ASC, number ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfPosterUri: Int = getColumnIndexOrThrow(_stmt, "posterUri")
        val _columnIndexOfStartDate: Int = getColumnIndexOrThrow(_stmt, "startDate")
        val _columnIndexOfCompletedDate: Int = getColumnIndexOrThrow(_stmt, "completedDate")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfReview: Int = getColumnIndexOrThrow(_stmt, "review")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<SeasonEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SeasonEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpStartDate: Long?
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmpStartDate = null
          } else {
            _tmpStartDate = _stmt.getLong(_columnIndexOfStartDate)
          }
          val _tmpCompletedDate: Long?
          if (_stmt.isNull(_columnIndexOfCompletedDate)) {
            _tmpCompletedDate = null
          } else {
            _tmpCompletedDate = _stmt.getLong(_columnIndexOfCompletedDate)
          }
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpReview: String
          _tmpReview = _stmt.getText(_columnIndexOfReview)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _item =
              SeasonEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDescription,_tmpPosterUri,_tmpStartDate,_tmpCompletedDate,_tmpSortOrder,_tmpCreatedAt,_tmpRating,_tmpReview,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSeasonById(seasonId: Long): SeasonEntity? {
    val _sql: String = "SELECT * FROM seasons WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, seasonId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfPosterUri: Int = getColumnIndexOrThrow(_stmt, "posterUri")
        val _columnIndexOfStartDate: Int = getColumnIndexOrThrow(_stmt, "startDate")
        val _columnIndexOfCompletedDate: Int = getColumnIndexOrThrow(_stmt, "completedDate")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfReview: Int = getColumnIndexOrThrow(_stmt, "review")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: SeasonEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpStartDate: Long?
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmpStartDate = null
          } else {
            _tmpStartDate = _stmt.getLong(_columnIndexOfStartDate)
          }
          val _tmpCompletedDate: Long?
          if (_stmt.isNull(_columnIndexOfCompletedDate)) {
            _tmpCompletedDate = null
          } else {
            _tmpCompletedDate = _stmt.getLong(_columnIndexOfCompletedDate)
          }
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpReview: String
          _tmpReview = _stmt.getText(_columnIndexOfReview)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _result =
              SeasonEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDescription,_tmpPosterUri,_tmpStartDate,_tmpCompletedDate,_tmpSortOrder,_tmpCreatedAt,_tmpRating,_tmpReview,_tmpNotes)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSeasonById(seasonId: Long): Flow<SeasonEntity?> {
    val _sql: String = "SELECT * FROM seasons WHERE id = ?"
    return createFlow(__db, false, arrayOf("seasons")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, seasonId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfPosterUri: Int = getColumnIndexOrThrow(_stmt, "posterUri")
        val _columnIndexOfStartDate: Int = getColumnIndexOrThrow(_stmt, "startDate")
        val _columnIndexOfCompletedDate: Int = getColumnIndexOrThrow(_stmt, "completedDate")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfReview: Int = getColumnIndexOrThrow(_stmt, "review")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: SeasonEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpStartDate: Long?
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmpStartDate = null
          } else {
            _tmpStartDate = _stmt.getLong(_columnIndexOfStartDate)
          }
          val _tmpCompletedDate: Long?
          if (_stmt.isNull(_columnIndexOfCompletedDate)) {
            _tmpCompletedDate = null
          } else {
            _tmpCompletedDate = _stmt.getLong(_columnIndexOfCompletedDate)
          }
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpReview: String
          _tmpReview = _stmt.getText(_columnIndexOfReview)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _result =
              SeasonEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDescription,_tmpPosterUri,_tmpStartDate,_tmpCompletedDate,_tmpSortOrder,_tmpCreatedAt,_tmpRating,_tmpReview,_tmpNotes)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeLecturesForSubject(subjectId: Long): Flow<List<LectureEntity>> {
    val _sql: String =
        "SELECT * FROM lectures WHERE subjectId = ? ORDER BY sortOrder ASC, number ASC"
    return createFlow(__db, false, arrayOf("lectures")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfThumbnailUri: Int = getColumnIndexOrThrow(_stmt, "thumbnailUri")
        val _columnIndexOfOverview: Int = getColumnIndexOrThrow(_stmt, "overview")
        val _columnIndexOfInstructorName: Int = getColumnIndexOrThrow(_stmt, "instructorName")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfLectureDate: Int = getColumnIndexOrThrow(_stmt, "lectureDate")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfAttachmentNote: Int = getColumnIndexOrThrow(_stmt, "attachmentNote")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<LectureEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LectureEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpSeasonId: Long
          _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDurationMinutes: Int?
          if (_stmt.isNull(_columnIndexOfDurationMinutes)) {
            _tmpDurationMinutes = null
          } else {
            _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          }
          val _tmpStatus: LectureStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toStatus(_tmp)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpThumbnailUri: String?
          if (_stmt.isNull(_columnIndexOfThumbnailUri)) {
            _tmpThumbnailUri = null
          } else {
            _tmpThumbnailUri = _stmt.getText(_columnIndexOfThumbnailUri)
          }
          val _tmpOverview: String
          _tmpOverview = _stmt.getText(_columnIndexOfOverview)
          val _tmpInstructorName: String
          _tmpInstructorName = _stmt.getText(_columnIndexOfInstructorName)
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpLectureDate: Long?
          if (_stmt.isNull(_columnIndexOfLectureDate)) {
            _tmpLectureDate = null
          } else {
            _tmpLectureDate = _stmt.getLong(_columnIndexOfLectureDate)
          }
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpAttachmentNote: String
          _tmpAttachmentNote = _stmt.getText(_columnIndexOfAttachmentNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              LectureEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt,_tmpCompletedAt,_tmpThumbnailUri,_tmpOverview,_tmpInstructorName,_tmpAssistantName,_tmpLectureDate,_tmpRating,_tmpNotes,_tmpAttachmentNote,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLecturesForSubjectList(subjectId: Long): List<LectureEntity> {
    val _sql: String =
        "SELECT * FROM lectures WHERE subjectId = ? ORDER BY sortOrder ASC, number ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfThumbnailUri: Int = getColumnIndexOrThrow(_stmt, "thumbnailUri")
        val _columnIndexOfOverview: Int = getColumnIndexOrThrow(_stmt, "overview")
        val _columnIndexOfInstructorName: Int = getColumnIndexOrThrow(_stmt, "instructorName")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfLectureDate: Int = getColumnIndexOrThrow(_stmt, "lectureDate")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfAttachmentNote: Int = getColumnIndexOrThrow(_stmt, "attachmentNote")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<LectureEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LectureEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpSeasonId: Long
          _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDurationMinutes: Int?
          if (_stmt.isNull(_columnIndexOfDurationMinutes)) {
            _tmpDurationMinutes = null
          } else {
            _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          }
          val _tmpStatus: LectureStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toStatus(_tmp)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpThumbnailUri: String?
          if (_stmt.isNull(_columnIndexOfThumbnailUri)) {
            _tmpThumbnailUri = null
          } else {
            _tmpThumbnailUri = _stmt.getText(_columnIndexOfThumbnailUri)
          }
          val _tmpOverview: String
          _tmpOverview = _stmt.getText(_columnIndexOfOverview)
          val _tmpInstructorName: String
          _tmpInstructorName = _stmt.getText(_columnIndexOfInstructorName)
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpLectureDate: Long?
          if (_stmt.isNull(_columnIndexOfLectureDate)) {
            _tmpLectureDate = null
          } else {
            _tmpLectureDate = _stmt.getLong(_columnIndexOfLectureDate)
          }
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpAttachmentNote: String
          _tmpAttachmentNote = _stmt.getText(_columnIndexOfAttachmentNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              LectureEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt,_tmpCompletedAt,_tmpThumbnailUri,_tmpOverview,_tmpInstructorName,_tmpAssistantName,_tmpLectureDate,_tmpRating,_tmpNotes,_tmpAttachmentNote,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLectureById(lectureId: Long): LectureEntity? {
    val _sql: String = "SELECT * FROM lectures WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, lectureId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfThumbnailUri: Int = getColumnIndexOrThrow(_stmt, "thumbnailUri")
        val _columnIndexOfOverview: Int = getColumnIndexOrThrow(_stmt, "overview")
        val _columnIndexOfInstructorName: Int = getColumnIndexOrThrow(_stmt, "instructorName")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfLectureDate: Int = getColumnIndexOrThrow(_stmt, "lectureDate")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfAttachmentNote: Int = getColumnIndexOrThrow(_stmt, "attachmentNote")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: LectureEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpSeasonId: Long
          _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDurationMinutes: Int?
          if (_stmt.isNull(_columnIndexOfDurationMinutes)) {
            _tmpDurationMinutes = null
          } else {
            _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          }
          val _tmpStatus: LectureStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toStatus(_tmp)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpThumbnailUri: String?
          if (_stmt.isNull(_columnIndexOfThumbnailUri)) {
            _tmpThumbnailUri = null
          } else {
            _tmpThumbnailUri = _stmt.getText(_columnIndexOfThumbnailUri)
          }
          val _tmpOverview: String
          _tmpOverview = _stmt.getText(_columnIndexOfOverview)
          val _tmpInstructorName: String
          _tmpInstructorName = _stmt.getText(_columnIndexOfInstructorName)
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpLectureDate: Long?
          if (_stmt.isNull(_columnIndexOfLectureDate)) {
            _tmpLectureDate = null
          } else {
            _tmpLectureDate = _stmt.getLong(_columnIndexOfLectureDate)
          }
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpAttachmentNote: String
          _tmpAttachmentNote = _stmt.getText(_columnIndexOfAttachmentNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result =
              LectureEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt,_tmpCompletedAt,_tmpThumbnailUri,_tmpOverview,_tmpInstructorName,_tmpAssistantName,_tmpLectureDate,_tmpRating,_tmpNotes,_tmpAttachmentNote,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeLectureById(lectureId: Long): Flow<LectureEntity?> {
    val _sql: String = "SELECT * FROM lectures WHERE id = ?"
    return createFlow(__db, false, arrayOf("lectures")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, lectureId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfThumbnailUri: Int = getColumnIndexOrThrow(_stmt, "thumbnailUri")
        val _columnIndexOfOverview: Int = getColumnIndexOrThrow(_stmt, "overview")
        val _columnIndexOfInstructorName: Int = getColumnIndexOrThrow(_stmt, "instructorName")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfLectureDate: Int = getColumnIndexOrThrow(_stmt, "lectureDate")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfAttachmentNote: Int = getColumnIndexOrThrow(_stmt, "attachmentNote")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: LectureEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpSeasonId: Long
          _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDurationMinutes: Int?
          if (_stmt.isNull(_columnIndexOfDurationMinutes)) {
            _tmpDurationMinutes = null
          } else {
            _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          }
          val _tmpStatus: LectureStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toStatus(_tmp)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpThumbnailUri: String?
          if (_stmt.isNull(_columnIndexOfThumbnailUri)) {
            _tmpThumbnailUri = null
          } else {
            _tmpThumbnailUri = _stmt.getText(_columnIndexOfThumbnailUri)
          }
          val _tmpOverview: String
          _tmpOverview = _stmt.getText(_columnIndexOfOverview)
          val _tmpInstructorName: String
          _tmpInstructorName = _stmt.getText(_columnIndexOfInstructorName)
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpLectureDate: Long?
          if (_stmt.isNull(_columnIndexOfLectureDate)) {
            _tmpLectureDate = null
          } else {
            _tmpLectureDate = _stmt.getLong(_columnIndexOfLectureDate)
          }
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpAttachmentNote: String
          _tmpAttachmentNote = _stmt.getText(_columnIndexOfAttachmentNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result =
              LectureEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt,_tmpCompletedAt,_tmpThumbnailUri,_tmpOverview,_tmpInstructorName,_tmpAssistantName,_tmpLectureDate,_tmpRating,_tmpNotes,_tmpAttachmentNote,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllLectures(): Flow<List<LectureEntity>> {
    val _sql: String = "SELECT * FROM lectures ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("lectures")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfThumbnailUri: Int = getColumnIndexOrThrow(_stmt, "thumbnailUri")
        val _columnIndexOfOverview: Int = getColumnIndexOrThrow(_stmt, "overview")
        val _columnIndexOfInstructorName: Int = getColumnIndexOrThrow(_stmt, "instructorName")
        val _columnIndexOfAssistantName: Int = getColumnIndexOrThrow(_stmt, "assistantName")
        val _columnIndexOfLectureDate: Int = getColumnIndexOrThrow(_stmt, "lectureDate")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfAttachmentNote: Int = getColumnIndexOrThrow(_stmt, "attachmentNote")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<LectureEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LectureEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpSeasonId: Long
          _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDurationMinutes: Int?
          if (_stmt.isNull(_columnIndexOfDurationMinutes)) {
            _tmpDurationMinutes = null
          } else {
            _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          }
          val _tmpStatus: LectureStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toStatus(_tmp)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpThumbnailUri: String?
          if (_stmt.isNull(_columnIndexOfThumbnailUri)) {
            _tmpThumbnailUri = null
          } else {
            _tmpThumbnailUri = _stmt.getText(_columnIndexOfThumbnailUri)
          }
          val _tmpOverview: String
          _tmpOverview = _stmt.getText(_columnIndexOfOverview)
          val _tmpInstructorName: String
          _tmpInstructorName = _stmt.getText(_columnIndexOfInstructorName)
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpLectureDate: Long?
          if (_stmt.isNull(_columnIndexOfLectureDate)) {
            _tmpLectureDate = null
          } else {
            _tmpLectureDate = _stmt.getLong(_columnIndexOfLectureDate)
          }
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpAttachmentNote: String
          _tmpAttachmentNote = _stmt.getText(_columnIndexOfAttachmentNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              LectureEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt,_tmpCompletedAt,_tmpThumbnailUri,_tmpOverview,_tmpInstructorName,_tmpAssistantName,_tmpLectureDate,_tmpRating,_tmpNotes,_tmpAttachmentNote,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSubjectLinks(subjectId: Long): Flow<List<SourceLinkEntity>> {
    val _sql: String =
        "SELECT * FROM source_links WHERE subjectId = ? AND seasonId IS NULL AND lectureId IS NULL ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("source_links")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfLectureId: Int = getColumnIndexOrThrow(_stmt, "lectureId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfUrl: Int = getColumnIndexOrThrow(_stmt, "url")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<SourceLinkEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SourceLinkEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long?
          if (_stmt.isNull(_columnIndexOfSubjectId)) {
            _tmpSubjectId = null
          } else {
            _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          }
          val _tmpSeasonId: Long?
          if (_stmt.isNull(_columnIndexOfSeasonId)) {
            _tmpSeasonId = null
          } else {
            _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          }
          val _tmpLectureId: Long?
          if (_stmt.isNull(_columnIndexOfLectureId)) {
            _tmpLectureId = null
          } else {
            _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
          }
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpUrl: String
          _tmpUrl = _stmt.getText(_columnIndexOfUrl)
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              SourceLinkEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpLectureId,_tmpTitle,_tmpUrl,_tmpKind,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSeasonLinks(seasonId: Long): Flow<List<SourceLinkEntity>> {
    val _sql: String =
        "SELECT * FROM source_links WHERE seasonId = ? AND lectureId IS NULL ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("source_links")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, seasonId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfLectureId: Int = getColumnIndexOrThrow(_stmt, "lectureId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfUrl: Int = getColumnIndexOrThrow(_stmt, "url")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<SourceLinkEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SourceLinkEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long?
          if (_stmt.isNull(_columnIndexOfSubjectId)) {
            _tmpSubjectId = null
          } else {
            _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          }
          val _tmpSeasonId: Long?
          if (_stmt.isNull(_columnIndexOfSeasonId)) {
            _tmpSeasonId = null
          } else {
            _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          }
          val _tmpLectureId: Long?
          if (_stmt.isNull(_columnIndexOfLectureId)) {
            _tmpLectureId = null
          } else {
            _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
          }
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpUrl: String
          _tmpUrl = _stmt.getText(_columnIndexOfUrl)
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              SourceLinkEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpLectureId,_tmpTitle,_tmpUrl,_tmpKind,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeLectureLinks(lectureId: Long): Flow<List<SourceLinkEntity>> {
    val _sql: String = "SELECT * FROM source_links WHERE lectureId = ? ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("source_links")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, lectureId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfLectureId: Int = getColumnIndexOrThrow(_stmt, "lectureId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfUrl: Int = getColumnIndexOrThrow(_stmt, "url")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<SourceLinkEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SourceLinkEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long?
          if (_stmt.isNull(_columnIndexOfSubjectId)) {
            _tmpSubjectId = null
          } else {
            _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          }
          val _tmpSeasonId: Long?
          if (_stmt.isNull(_columnIndexOfSeasonId)) {
            _tmpSeasonId = null
          } else {
            _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          }
          val _tmpLectureId: Long?
          if (_stmt.isNull(_columnIndexOfLectureId)) {
            _tmpLectureId = null
          } else {
            _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
          }
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpUrl: String
          _tmpUrl = _stmt.getText(_columnIndexOfUrl)
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              SourceLinkEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpLectureId,_tmpTitle,_tmpUrl,_tmpKind,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeHistory(): Flow<List<StudyHistoryEntity>> {
    val _sql: String = "SELECT * FROM study_history ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("study_history")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfLectureId: Int = getColumnIndexOrThrow(_stmt, "lectureId")
        val _columnIndexOfSubjectName: Int = getColumnIndexOrThrow(_stmt, "subjectName")
        val _columnIndexOfLectureTitle: Int = getColumnIndexOrThrow(_stmt, "lectureTitle")
        val _columnIndexOfLectureNumber: Int = getColumnIndexOrThrow(_stmt, "lectureNumber")
        val _columnIndexOfPreviousStatus: Int = getColumnIndexOrThrow(_stmt, "previousStatus")
        val _columnIndexOfNewStatus: Int = getColumnIndexOrThrow(_stmt, "newStatus")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfSeasonNumber: Int = getColumnIndexOrThrow(_stmt, "seasonNumber")
        val _columnIndexOfSeasonTitle: Int = getColumnIndexOrThrow(_stmt, "seasonTitle")
        val _result: MutableList<StudyHistoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: StudyHistoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpLectureId: Long
          _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
          val _tmpSubjectName: String
          _tmpSubjectName = _stmt.getText(_columnIndexOfSubjectName)
          val _tmpLectureTitle: String
          _tmpLectureTitle = _stmt.getText(_columnIndexOfLectureTitle)
          val _tmpLectureNumber: Int
          _tmpLectureNumber = _stmt.getLong(_columnIndexOfLectureNumber).toInt()
          val _tmpPreviousStatus: String?
          if (_stmt.isNull(_columnIndexOfPreviousStatus)) {
            _tmpPreviousStatus = null
          } else {
            _tmpPreviousStatus = _stmt.getText(_columnIndexOfPreviousStatus)
          }
          val _tmpNewStatus: String
          _tmpNewStatus = _stmt.getText(_columnIndexOfNewStatus)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpSeasonId: Long?
          if (_stmt.isNull(_columnIndexOfSeasonId)) {
            _tmpSeasonId = null
          } else {
            _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          }
          val _tmpSeasonNumber: Int?
          if (_stmt.isNull(_columnIndexOfSeasonNumber)) {
            _tmpSeasonNumber = null
          } else {
            _tmpSeasonNumber = _stmt.getLong(_columnIndexOfSeasonNumber).toInt()
          }
          val _tmpSeasonTitle: String
          _tmpSeasonTitle = _stmt.getText(_columnIndexOfSeasonTitle)
          _item =
              StudyHistoryEntity(_tmpId,_tmpSubjectId,_tmpLectureId,_tmpSubjectName,_tmpLectureTitle,_tmpLectureNumber,_tmpPreviousStatus,_tmpNewStatus,_tmpTimestamp,_tmpSeasonId,_tmpSeasonNumber,_tmpSeasonTitle)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeHistoryForLecture(lectureId: Long): Flow<List<StudyHistoryEntity>> {
    val _sql: String = "SELECT * FROM study_history WHERE lectureId = ? ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("study_history")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, lectureId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfLectureId: Int = getColumnIndexOrThrow(_stmt, "lectureId")
        val _columnIndexOfSubjectName: Int = getColumnIndexOrThrow(_stmt, "subjectName")
        val _columnIndexOfLectureTitle: Int = getColumnIndexOrThrow(_stmt, "lectureTitle")
        val _columnIndexOfLectureNumber: Int = getColumnIndexOrThrow(_stmt, "lectureNumber")
        val _columnIndexOfPreviousStatus: Int = getColumnIndexOrThrow(_stmt, "previousStatus")
        val _columnIndexOfNewStatus: Int = getColumnIndexOrThrow(_stmt, "newStatus")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfSeasonId: Int = getColumnIndexOrThrow(_stmt, "seasonId")
        val _columnIndexOfSeasonNumber: Int = getColumnIndexOrThrow(_stmt, "seasonNumber")
        val _columnIndexOfSeasonTitle: Int = getColumnIndexOrThrow(_stmt, "seasonTitle")
        val _result: MutableList<StudyHistoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: StudyHistoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpLectureId: Long
          _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
          val _tmpSubjectName: String
          _tmpSubjectName = _stmt.getText(_columnIndexOfSubjectName)
          val _tmpLectureTitle: String
          _tmpLectureTitle = _stmt.getText(_columnIndexOfLectureTitle)
          val _tmpLectureNumber: Int
          _tmpLectureNumber = _stmt.getLong(_columnIndexOfLectureNumber).toInt()
          val _tmpPreviousStatus: String?
          if (_stmt.isNull(_columnIndexOfPreviousStatus)) {
            _tmpPreviousStatus = null
          } else {
            _tmpPreviousStatus = _stmt.getText(_columnIndexOfPreviousStatus)
          }
          val _tmpNewStatus: String
          _tmpNewStatus = _stmt.getText(_columnIndexOfNewStatus)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpSeasonId: Long?
          if (_stmt.isNull(_columnIndexOfSeasonId)) {
            _tmpSeasonId = null
          } else {
            _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          }
          val _tmpSeasonNumber: Int?
          if (_stmt.isNull(_columnIndexOfSeasonNumber)) {
            _tmpSeasonNumber = null
          } else {
            _tmpSeasonNumber = _stmt.getLong(_columnIndexOfSeasonNumber).toInt()
          }
          val _tmpSeasonTitle: String
          _tmpSeasonTitle = _stmt.getText(_columnIndexOfSeasonTitle)
          _item =
              StudyHistoryEntity(_tmpId,_tmpSubjectId,_tmpLectureId,_tmpSubjectName,_tmpLectureTitle,_tmpLectureNumber,_tmpPreviousStatus,_tmpNewStatus,_tmpTimestamp,_tmpSeasonId,_tmpSeasonNumber,_tmpSeasonTitle)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeStudySessions(): Flow<List<StudySessionEntity>> {
    val _sql: String = "SELECT * FROM study_sessions ORDER BY startedAt DESC"
    return createFlow(__db, false, arrayOf("study_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfLectureId: Int = getColumnIndexOrThrow(_stmt, "lectureId")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfEndedAt: Int = getColumnIndexOrThrow(_stmt, "endedAt")
        val _columnIndexOfDurationSeconds: Int = getColumnIndexOrThrow(_stmt, "durationSeconds")
        val _result: MutableList<StudySessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: StudySessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpLectureId: Long?
          if (_stmt.isNull(_columnIndexOfLectureId)) {
            _tmpLectureId = null
          } else {
            _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
          }
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpEndedAt: Long?
          if (_stmt.isNull(_columnIndexOfEndedAt)) {
            _tmpEndedAt = null
          } else {
            _tmpEndedAt = _stmt.getLong(_columnIndexOfEndedAt)
          }
          val _tmpDurationSeconds: Long
          _tmpDurationSeconds = _stmt.getLong(_columnIndexOfDurationSeconds)
          _item =
              StudySessionEntity(_tmpId,_tmpSubjectId,_tmpLectureId,_tmpStartedAt,_tmpEndedAt,_tmpDurationSeconds)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeActiveSession(): Flow<StudySessionEntity?> {
    val _sql: String =
        "SELECT * FROM study_sessions WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1"
    return createFlow(__db, false, arrayOf("study_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfLectureId: Int = getColumnIndexOrThrow(_stmt, "lectureId")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfEndedAt: Int = getColumnIndexOrThrow(_stmt, "endedAt")
        val _columnIndexOfDurationSeconds: Int = getColumnIndexOrThrow(_stmt, "durationSeconds")
        val _result: StudySessionEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpLectureId: Long?
          if (_stmt.isNull(_columnIndexOfLectureId)) {
            _tmpLectureId = null
          } else {
            _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
          }
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpEndedAt: Long?
          if (_stmt.isNull(_columnIndexOfEndedAt)) {
            _tmpEndedAt = null
          } else {
            _tmpEndedAt = _stmt.getLong(_columnIndexOfEndedAt)
          }
          val _tmpDurationSeconds: Long
          _tmpDurationSeconds = _stmt.getLong(_columnIndexOfDurationSeconds)
          _result =
              StudySessionEntity(_tmpId,_tmpSubjectId,_tmpLectureId,_tmpStartedAt,_tmpEndedAt,_tmpDurationSeconds)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getActiveSession(): StudySessionEntity? {
    val _sql: String =
        "SELECT * FROM study_sessions WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subjectId")
        val _columnIndexOfLectureId: Int = getColumnIndexOrThrow(_stmt, "lectureId")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfEndedAt: Int = getColumnIndexOrThrow(_stmt, "endedAt")
        val _columnIndexOfDurationSeconds: Int = getColumnIndexOrThrow(_stmt, "durationSeconds")
        val _result: StudySessionEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpLectureId: Long?
          if (_stmt.isNull(_columnIndexOfLectureId)) {
            _tmpLectureId = null
          } else {
            _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
          }
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpEndedAt: Long?
          if (_stmt.isNull(_columnIndexOfEndedAt)) {
            _tmpEndedAt = null
          } else {
            _tmpEndedAt = _stmt.getLong(_columnIndexOfEndedAt)
          }
          val _tmpDurationSeconds: Long
          _tmpDurationSeconds = _stmt.getLong(_columnIndexOfDurationSeconds)
          _result =
              StudySessionEntity(_tmpId,_tmpSubjectId,_tmpLectureId,_tmpStartedAt,_tmpEndedAt,_tmpDurationSeconds)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun nextSeasonSortOrder(subjectId: Long): Int {
    val _sql: String = "SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM seasons WHERE subjectId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun nextSeasonNumber(subjectId: Long): Int {
    val _sql: String = "SELECT COALESCE(MAX(number), 0) + 1 FROM seasons WHERE subjectId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun nextLectureSortOrder(seasonId: Long): Int {
    val _sql: String = "SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM lectures WHERE seasonId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, seasonId)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun nextLectureNumber(seasonId: Long): Int {
    val _sql: String = "SELECT COALESCE(MAX(number), 0) + 1 FROM lectures WHERE seasonId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, seasonId)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSubjectsByIds(ids: List<Long>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM subjects WHERE id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Long in ids) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSeasonsByIds(ids: List<Long>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM seasons WHERE id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Long in ids) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun moveSeasonsToSubject(seasonIds: List<Long>, targetSubjectId: Long) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE seasons SET subjectId = ")
    _stringBuilder.append("?")
    _stringBuilder.append(" WHERE id IN (")
    val _inputSize: Int = seasonIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, targetSubjectId)
        _argIndex = 2
        for (_item: Long in seasonIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateLecturesSubjectForSeasons(seasonIds: List<Long>,
      targetSubjectId: Long) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE lectures SET subjectId = ")
    _stringBuilder.append("?")
    _stringBuilder.append(" WHERE seasonId IN (")
    val _inputSize: Int = seasonIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, targetSubjectId)
        _argIndex = 2
        for (_item: Long in seasonIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteLecturesByIds(ids: List<Long>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM lectures WHERE id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Long in ids) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun moveLecturesToSeason(
    lectureIds: List<Long>,
    targetSubjectId: Long,
    targetSeasonId: Long,
  ) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE lectures SET subjectId = ")
    _stringBuilder.append("?")
    _stringBuilder.append(", seasonId = ")
    _stringBuilder.append("?")
    _stringBuilder.append(" WHERE id IN (")
    val _inputSize: Int = lectureIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, targetSubjectId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, targetSeasonId)
        _argIndex = 3
        for (_item: Long in lectureIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSourceLinksByIds(ids: List<Long>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM source_links WHERE id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Long in ids) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun moveSourceLinks(
    linkIds: List<Long>,
    targetSubjectId: Long?,
    targetSeasonId: Long?,
    targetLectureId: Long?,
  ) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE source_links SET subjectId = ")
    _stringBuilder.append("?")
    _stringBuilder.append(", seasonId = ")
    _stringBuilder.append("?")
    _stringBuilder.append(", lectureId = ")
    _stringBuilder.append("?")
    _stringBuilder.append(" WHERE id IN (")
    val _inputSize: Int = linkIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (targetSubjectId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, targetSubjectId)
        }
        _argIndex = 2
        if (targetSeasonId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, targetSeasonId)
        }
        _argIndex = 3
        if (targetLectureId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, targetLectureId)
        }
        _argIndex = 4
        for (_item: Long in linkIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  private
      fun __fetchRelationshiplecturesAscomStudytraktAppDataLectureEntity(_connection: SQLiteConnection,
      _map: LongSparseArray<MutableList<LectureEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshiplecturesAscomStudytraktAppDataLectureEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`subjectId`,`seasonId`,`number`,`title`,`durationMinutes`,`status`,`sortOrder`,`updatedAt`,`completedAt`,`thumbnailUri`,`overview`,`instructorName`,`assistantName`,`lectureDate`,`rating`,`notes`,`attachmentNote`,`createdAt` FROM `lectures` WHERE `subjectId` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "subjectId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfSubjectId: Int = 1
      val _columnIndexOfSeasonId: Int = 2
      val _columnIndexOfNumber: Int = 3
      val _columnIndexOfTitle: Int = 4
      val _columnIndexOfDurationMinutes: Int = 5
      val _columnIndexOfStatus: Int = 6
      val _columnIndexOfSortOrder: Int = 7
      val _columnIndexOfUpdatedAt: Int = 8
      val _columnIndexOfCompletedAt: Int = 9
      val _columnIndexOfThumbnailUri: Int = 10
      val _columnIndexOfOverview: Int = 11
      val _columnIndexOfInstructorName: Int = 12
      val _columnIndexOfAssistantName: Int = 13
      val _columnIndexOfLectureDate: Int = 14
      val _columnIndexOfRating: Int = 15
      val _columnIndexOfNotes: Int = 16
      val _columnIndexOfAttachmentNote: Int = 17
      val _columnIndexOfCreatedAt: Int = 18
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<LectureEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: LectureEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpSeasonId: Long
          _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDurationMinutes: Int?
          if (_stmt.isNull(_columnIndexOfDurationMinutes)) {
            _tmpDurationMinutes = null
          } else {
            _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          }
          val _tmpStatus: LectureStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __converters.toStatus(_tmp)
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpThumbnailUri: String?
          if (_stmt.isNull(_columnIndexOfThumbnailUri)) {
            _tmpThumbnailUri = null
          } else {
            _tmpThumbnailUri = _stmt.getText(_columnIndexOfThumbnailUri)
          }
          val _tmpOverview: String
          _tmpOverview = _stmt.getText(_columnIndexOfOverview)
          val _tmpInstructorName: String
          _tmpInstructorName = _stmt.getText(_columnIndexOfInstructorName)
          val _tmpAssistantName: String
          _tmpAssistantName = _stmt.getText(_columnIndexOfAssistantName)
          val _tmpLectureDate: Long?
          if (_stmt.isNull(_columnIndexOfLectureDate)) {
            _tmpLectureDate = null
          } else {
            _tmpLectureDate = _stmt.getLong(_columnIndexOfLectureDate)
          }
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpAttachmentNote: String
          _tmpAttachmentNote = _stmt.getText(_columnIndexOfAttachmentNote)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item_1 =
              LectureEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpNumber,_tmpTitle,_tmpDurationMinutes,_tmpStatus,_tmpSortOrder,_tmpUpdatedAt,_tmpCompletedAt,_tmpThumbnailUri,_tmpOverview,_tmpInstructorName,_tmpAssistantName,_tmpLectureDate,_tmpRating,_tmpNotes,_tmpAttachmentNote,_tmpCreatedAt)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private
      fun __fetchRelationshipseasonsAscomStudytraktAppDataSeasonEntity(_connection: SQLiteConnection,
      _map: LongSparseArray<MutableList<SeasonEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshipseasonsAscomStudytraktAppDataSeasonEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`subjectId`,`number`,`title`,`description`,`posterUri`,`startDate`,`completedDate`,`sortOrder`,`createdAt`,`rating`,`review`,`notes` FROM `seasons` WHERE `subjectId` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "subjectId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfSubjectId: Int = 1
      val _columnIndexOfNumber: Int = 2
      val _columnIndexOfTitle: Int = 3
      val _columnIndexOfDescription: Int = 4
      val _columnIndexOfPosterUri: Int = 5
      val _columnIndexOfStartDate: Int = 6
      val _columnIndexOfCompletedDate: Int = 7
      val _columnIndexOfSortOrder: Int = 8
      val _columnIndexOfCreatedAt: Int = 9
      val _columnIndexOfRating: Int = 10
      val _columnIndexOfReview: Int = 11
      val _columnIndexOfNotes: Int = 12
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<SeasonEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: SeasonEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSubjectId: Long
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
          val _tmpNumber: Int
          _tmpNumber = _stmt.getLong(_columnIndexOfNumber).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpPosterUri: String?
          if (_stmt.isNull(_columnIndexOfPosterUri)) {
            _tmpPosterUri = null
          } else {
            _tmpPosterUri = _stmt.getText(_columnIndexOfPosterUri)
          }
          val _tmpStartDate: Long?
          if (_stmt.isNull(_columnIndexOfStartDate)) {
            _tmpStartDate = null
          } else {
            _tmpStartDate = _stmt.getLong(_columnIndexOfStartDate)
          }
          val _tmpCompletedDate: Long?
          if (_stmt.isNull(_columnIndexOfCompletedDate)) {
            _tmpCompletedDate = null
          } else {
            _tmpCompletedDate = _stmt.getLong(_columnIndexOfCompletedDate)
          }
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpRating: Float?
          if (_stmt.isNull(_columnIndexOfRating)) {
            _tmpRating = null
          } else {
            _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          }
          val _tmpReview: String
          _tmpReview = _stmt.getText(_columnIndexOfReview)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _item_1 =
              SeasonEntity(_tmpId,_tmpSubjectId,_tmpNumber,_tmpTitle,_tmpDescription,_tmpPosterUri,_tmpStartDate,_tmpCompletedDate,_tmpSortOrder,_tmpCreatedAt,_tmpRating,_tmpReview,_tmpNotes)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private
      fun __fetchRelationshipsourceLinksAscomStudytraktAppDataSourceLinkEntity(_connection: SQLiteConnection,
      _map: LongSparseArray<MutableList<SourceLinkEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshipsourceLinksAscomStudytraktAppDataSourceLinkEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`subjectId`,`seasonId`,`lectureId`,`title`,`url`,`kind`,`createdAt` FROM `source_links` WHERE `subjectId` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "subjectId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfSubjectId: Int = 1
      val _columnIndexOfSeasonId: Int = 2
      val _columnIndexOfLectureId: Int = 3
      val _columnIndexOfTitle: Int = 4
      val _columnIndexOfUrl: Int = 5
      val _columnIndexOfKind: Int = 6
      val _columnIndexOfCreatedAt: Int = 7
      while (_stmt.step()) {
        val _tmpKey: Long?
        if (_stmt.isNull(_itemKeyIndex)) {
          _tmpKey = null
        } else {
          _tmpKey = _stmt.getLong(_itemKeyIndex)
        }
        if (_tmpKey != null) {
          val _tmpRelation: MutableList<SourceLinkEntity>? = _map.get(_tmpKey)
          if (_tmpRelation != null) {
            val _item_1: SourceLinkEntity
            val _tmpId: Long
            _tmpId = _stmt.getLong(_columnIndexOfId)
            val _tmpSubjectId: Long?
            if (_stmt.isNull(_columnIndexOfSubjectId)) {
              _tmpSubjectId = null
            } else {
              _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId)
            }
            val _tmpSeasonId: Long?
            if (_stmt.isNull(_columnIndexOfSeasonId)) {
              _tmpSeasonId = null
            } else {
              _tmpSeasonId = _stmt.getLong(_columnIndexOfSeasonId)
            }
            val _tmpLectureId: Long?
            if (_stmt.isNull(_columnIndexOfLectureId)) {
              _tmpLectureId = null
            } else {
              _tmpLectureId = _stmt.getLong(_columnIndexOfLectureId)
            }
            val _tmpTitle: String
            _tmpTitle = _stmt.getText(_columnIndexOfTitle)
            val _tmpUrl: String
            _tmpUrl = _stmt.getText(_columnIndexOfUrl)
            val _tmpKind: String
            _tmpKind = _stmt.getText(_columnIndexOfKind)
            val _tmpCreatedAt: Long
            _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
            _item_1 =
                SourceLinkEntity(_tmpId,_tmpSubjectId,_tmpSeasonId,_tmpLectureId,_tmpTitle,_tmpUrl,_tmpKind,_tmpCreatedAt)
            _tmpRelation.add(_item_1)
          }
        }
      }
    } finally {
      _stmt.close()
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
