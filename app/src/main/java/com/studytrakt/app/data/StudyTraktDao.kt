package com.studytrakt.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class SeasonWithLectures(
    val season: SeasonEntity,
    val lectures: List<LectureEntity>
) {
    val totalLectures: Int get() = lectures.size
    val completedLectures: Int get() = lectures.count { it.status == LectureStatus.COMPLETED }
    val completionFraction: Float
        get() = if (totalLectures == 0) 0f else completedLectures.toFloat() / totalLectures.toFloat()
    val completionPercent: Int
        get() = (completionFraction * 100).toInt()
}

data class SubjectWithLectures(
    @Embedded val subject: SubjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val lectures: List<LectureEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val seasons: List<SeasonEntity> = emptyList(),
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val links: List<SourceLinkEntity> = emptyList()
) {
    val totalLectures: Int get() = lectures.size
    val completedLectures: Int get() = lectures.count { it.status == LectureStatus.COMPLETED }
    val completionFraction: Float
        get() = if (totalLectures == 0) 0f else completedLectures.toFloat() / totalLectures.toFloat()
    val completionPercent: Int
        get() = (completionFraction * 100).toInt()

    val orderedSeasons: List<SeasonWithLectures>
        get() {
            val sortedSeasons = seasons.sortedWith(compareBy<SeasonEntity> { it.sortOrder }.thenBy { it.number })
            val bySeason = lectures.groupBy { it.seasonId }
            return sortedSeasons.map { season ->
                val eps = (bySeason[season.id] ?: emptyList())
                    .sortedWith(compareBy<LectureEntity> { it.sortOrder }.thenBy { it.number })
                SeasonWithLectures(season = season, lectures = eps)
            }
        }
}

data class EpisodeDetailsData(
    val lecture: LectureEntity,
    val subject: SubjectEntity,
    val season: SeasonEntity?,
    val links: List<SourceLinkEntity>,
    val history: List<StudyHistoryEntity>
)

@Dao
interface StudyTraktDao {
    @Transaction
    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC, createdAt DESC")
    fun observeSubjectsWithLectures(): Flow<List<SubjectWithLectures>>

    @Transaction
    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    fun observeSubjectWithLectures(subjectId: Long): Flow<SubjectWithLectures?>

    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    suspend fun getSubjectById(subjectId: Long): SubjectEntity?

    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    fun observeSubjectEntity(subjectId: Long): Flow<SubjectEntity?>

    @Query("SELECT * FROM seasons WHERE subjectId = :subjectId ORDER BY sortOrder ASC, number ASC")
    fun observeSeasonsForSubject(subjectId: Long): Flow<List<SeasonEntity>>

    @Query("SELECT * FROM seasons WHERE id = :seasonId")
    suspend fun getSeasonById(seasonId: Long): SeasonEntity?

    @Query("SELECT * FROM seasons WHERE id = :seasonId")
    fun observeSeasonById(seasonId: Long): Flow<SeasonEntity?>

    @Query("SELECT * FROM lectures WHERE subjectId = :subjectId ORDER BY sortOrder ASC, number ASC")
    fun observeLecturesForSubject(subjectId: Long): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE subjectId = :subjectId ORDER BY sortOrder ASC, number ASC")
    suspend fun getLecturesForSubjectList(subjectId: Long): List<LectureEntity>

    @Query("SELECT * FROM lectures WHERE id = :lectureId")
    suspend fun getLectureById(lectureId: Long): LectureEntity?

    @Query("SELECT * FROM lectures WHERE id = :lectureId")
    fun observeLectureById(lectureId: Long): Flow<LectureEntity?>

    @Query("SELECT * FROM lectures ORDER BY updatedAt DESC")
    fun observeAllLectures(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM source_links WHERE subjectId = :subjectId AND seasonId IS NULL AND lectureId IS NULL ORDER BY createdAt DESC")
    fun observeSubjectLinks(subjectId: Long): Flow<List<SourceLinkEntity>>

    @Query("SELECT * FROM source_links WHERE seasonId = :seasonId AND lectureId IS NULL ORDER BY createdAt DESC")
    fun observeSeasonLinks(seasonId: Long): Flow<List<SourceLinkEntity>>

    @Query("SELECT * FROM source_links WHERE lectureId = :lectureId ORDER BY createdAt DESC")
    fun observeLectureLinks(lectureId: Long): Flow<List<SourceLinkEntity>>

    @Query("SELECT * FROM study_history ORDER BY timestamp DESC")
    fun observeHistory(): Flow<List<StudyHistoryEntity>>

    @Query("SELECT * FROM study_history WHERE lectureId = :lectureId ORDER BY timestamp DESC")
    fun observeHistoryForLecture(lectureId: Long): Flow<List<StudyHistoryEntity>>

    @Query("SELECT * FROM study_sessions ORDER BY startedAt DESC")
    fun observeStudySessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<StudySessionEntity?>

    @Query("SELECT * FROM study_sessions WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    suspend fun getActiveSession(): StudySessionEntity?

    @Insert
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    @Insert
    suspend fun insertSeason(season: SeasonEntity): Long

    @Update
    suspend fun updateSeason(season: SeasonEntity)

    @Update
    suspend fun updateSeasons(seasons: List<SeasonEntity>)

    @Delete
    suspend fun deleteSeason(season: SeasonEntity)

    @Insert
    suspend fun insertLecture(lecture: LectureEntity): Long

    @Update
    suspend fun updateLecture(lecture: LectureEntity)

    @Update
    suspend fun updateLectures(lectures: List<LectureEntity>)

    @Delete
    suspend fun deleteLecture(lecture: LectureEntity)

    @Insert
    suspend fun insertSourceLink(link: SourceLinkEntity): Long

    @Update
    suspend fun updateSourceLink(link: SourceLinkEntity)

    @Delete
    suspend fun deleteSourceLink(link: SourceLinkEntity)

    @Insert
    suspend fun insertHistory(event: StudyHistoryEntity): Long

    @Insert
    suspend fun insertStudySession(session: StudySessionEntity): Long

    @Update
    suspend fun updateStudySession(session: StudySessionEntity)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM seasons WHERE subjectId = :subjectId")
    suspend fun nextSeasonSortOrder(subjectId: Long): Int

    @Query("SELECT COALESCE(MAX(number), 0) + 1 FROM seasons WHERE subjectId = :subjectId")
    suspend fun nextSeasonNumber(subjectId: Long): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM lectures WHERE seasonId = :seasonId")
    suspend fun nextLectureSortOrder(seasonId: Long): Int

    @Query("SELECT COALESCE(MAX(number), 0) + 1 FROM lectures WHERE seasonId = :seasonId")
    suspend fun nextLectureNumber(seasonId: Long): Int

    @Transaction
    suspend fun changeLectureStatus(
        lectureId: Long,
        newStatus: LectureStatus,
        now: Long = System.currentTimeMillis()
    ) {
        val lecture = getLectureById(lectureId) ?: return
        // Avoid duplicate events for no-op status transitions, except REWATCH which always logs a rewatch event
        if (lecture.status == newStatus && newStatus != LectureStatus.REWATCH) return
        val subject = getSubjectById(lecture.subjectId) ?: return
        val season = getSeasonById(lecture.seasonId)
        val previous = lecture.status
        updateLecture(lecture.copy(status = newStatus, updatedAt = now))
        insertHistory(
            StudyHistoryEntity(
                subjectId = subject.id,
                lectureId = lecture.id,
                subjectName = subject.name,
                lectureTitle = lecture.title,
                lectureNumber = lecture.number,
                previousStatus = previous,
                newStatus = newStatus,
                timestamp = now,
                seasonId = season?.id,
                seasonNumber = season?.number,
                seasonTitle = season?.title ?: ""
            )
        )
    }
}
