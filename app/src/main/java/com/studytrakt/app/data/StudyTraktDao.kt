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

data class ProgressMetrics(
    val totalAll: Int = 0,
    val totalApplicable: Int = 0,
    val reachedCount: Int = 0,
    val completedCount: Int = 0,
    val remainingCount: Int = 0,
    val canceledCount: Int = 0,
    val completionPercent: Int = 0,
    val reachedPercent: Int = 0,
    val completionFraction: Float = 0f,
    val reachedFraction: Float = 0f,
    val hasUpToMarker: Boolean = false
)

fun computeProgressMetrics(orderedLectures: List<LectureEntity>): ProgressMetrics {
    val totalAll = orderedLectures.size
    val canceledCount = orderedLectures.count { it.status == LectureStatus.CANCELED }
    val totalApplicable = totalAll - canceledCount
    val completedCount = orderedLectures.count { it.status == LectureStatus.DONE }
    val upToIndex = orderedLectures.indexOfFirst { it.status == LectureStatus.UP_TO }
    val reachedCount = if (upToIndex >= 0) {
        orderedLectures.take(upToIndex + 1).count { it.status != LectureStatus.CANCELED }
    } else {
        0
    }
    val remainingCount = (totalApplicable - reachedCount).coerceAtLeast(0)
    val completionFraction = if (totalApplicable == 0) 0f else completedCount.toFloat() / totalApplicable.toFloat()
    val reachedFraction = if (totalApplicable == 0) 0f else reachedCount.toFloat() / totalApplicable.toFloat()
    return ProgressMetrics(
        totalAll = totalAll,
        totalApplicable = totalApplicable,
        reachedCount = reachedCount,
        completedCount = completedCount,
        remainingCount = remainingCount,
        canceledCount = canceledCount,
        completionPercent = (completionFraction * 100).toInt(),
        reachedPercent = (reachedFraction * 100).toInt(),
        completionFraction = completionFraction,
        reachedFraction = reachedFraction,
        hasUpToMarker = upToIndex >= 0
    )
}

data class SeasonWithLectures(
    val season: SeasonEntity,
    val lectures: List<LectureEntity>
) {
    val metrics: ProgressMetrics get() = computeProgressMetrics(lectures)
    val totalLectures: Int get() = metrics.totalApplicable
    val completedLectures: Int get() = metrics.completedCount
    val completionFraction: Float get() = metrics.completionFraction
    val completionPercent: Int get() = metrics.completionPercent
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

    val orderedSyllabusLectures: List<LectureEntity>
        get() = orderedSeasons.flatMap { it.lectures }

    val metrics: ProgressMetrics get() = computeProgressMetrics(orderedSyllabusLectures)
    val totalLectures: Int get() = metrics.totalApplicable
    val completedLectures: Int get() = metrics.completedCount
    val completionFraction: Float get() = metrics.completionFraction
    val completionPercent: Int get() = metrics.completionPercent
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

    @Query("SELECT * FROM seasons WHERE subjectId = :subjectId ORDER BY sortOrder ASC, number ASC")
    suspend fun getSeasonsForSubjectList(subjectId: Long): List<SeasonEntity>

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

    @Query("DELETE FROM subjects WHERE id IN (:ids)")
    suspend fun deleteSubjectsByIds(ids: List<Long>)

    @Insert
    suspend fun insertSeason(season: SeasonEntity): Long

    @Update
    suspend fun updateSeason(season: SeasonEntity)

    @Update
    suspend fun updateSeasons(seasons: List<SeasonEntity>)

    @Delete
    suspend fun deleteSeason(season: SeasonEntity)

    @Query("DELETE FROM seasons WHERE id IN (:ids)")
    suspend fun deleteSeasonsByIds(ids: List<Long>)

    @Query("UPDATE seasons SET subjectId = :targetSubjectId WHERE id IN (:seasonIds)")
    suspend fun moveSeasonsToSubject(seasonIds: List<Long>, targetSubjectId: Long)

    @Query("UPDATE lectures SET subjectId = :targetSubjectId WHERE seasonId IN (:seasonIds)")
    suspend fun updateLecturesSubjectForSeasons(seasonIds: List<Long>, targetSubjectId: Long)

    @Insert
    suspend fun insertLecture(lecture: LectureEntity): Long

    @Update
    suspend fun updateLecture(lecture: LectureEntity)

    @Update
    suspend fun updateLectures(lectures: List<LectureEntity>)

    @Delete
    suspend fun deleteLecture(lecture: LectureEntity)

    @Query("DELETE FROM lectures WHERE id IN (:ids)")
    suspend fun deleteLecturesByIds(ids: List<Long>)

    @Query("UPDATE lectures SET subjectId = :targetSubjectId, seasonId = :targetSeasonId WHERE id IN (:lectureIds)")
    suspend fun moveLecturesToSeason(lectureIds: List<Long>, targetSubjectId: Long, targetSeasonId: Long)

    @Insert
    suspend fun insertSourceLink(link: SourceLinkEntity): Long

    @Update
    suspend fun updateSourceLink(link: SourceLinkEntity)

    @Delete
    suspend fun deleteSourceLink(link: SourceLinkEntity)

    @Query("DELETE FROM source_links WHERE id IN (:ids)")
    suspend fun deleteSourceLinksByIds(ids: List<Long>)

    @Query("UPDATE source_links SET subjectId = :targetSubjectId, seasonId = :targetSeasonId, lectureId = :targetLectureId WHERE id IN (:linkIds)")
    suspend fun moveSourceLinks(linkIds: List<Long>, targetSubjectId: Long?, targetSeasonId: Long?, targetLectureId: Long?)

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
        if (lecture.status == newStatus) return
        val subject = getSubjectById(lecture.subjectId) ?: return
        val season = getSeasonById(lecture.seasonId)

        // Enforce single active UP_TO marker per subject without overwriting existing DONE or CANCELED items
        if (newStatus == LectureStatus.UP_TO) {
            val allSeasons = getSeasonsForSubjectList(subject.id)
            val seasonOrderMap = allSeasons.withIndex().associate { it.value.id to it.index }
            val allSubjectLectures = getLecturesForSubjectList(subject.id)
                .sortedWith(
                    compareBy<LectureEntity> { seasonOrderMap[it.seasonId] ?: Int.MAX_VALUE }
                        .thenBy { it.sortOrder }
                        .thenBy { it.number }
                )
            val targetIdx = allSubjectLectures.indexOfFirst { it.id == lectureId }
            allSubjectLectures.forEachIndexed { idx, existing ->
                if (existing.id != lectureId && existing.status == LectureStatus.UP_TO) {
                    val replacement = if (idx < targetIdx) LectureStatus.DONE else LectureStatus.NOT_STARTED
                    updateLecture(
                        existing.copy(
                            status = replacement,
                            updatedAt = now,
                            completedAt = if (replacement == LectureStatus.DONE) existing.completedAt ?: now else null
                        )
                    )
                    val oldSeason = getSeasonById(existing.seasonId)
                    insertHistory(
                        StudyHistoryEntity(
                            subjectId = subject.id,
                            lectureId = existing.id,
                            subjectName = subject.name,
                            lectureTitle = existing.title,
                            lectureNumber = existing.number,
                            previousStatus = LectureStatus.UP_TO.name,
                            newStatus = replacement.name,
                            timestamp = now,
                            seasonId = oldSeason?.id,
                            seasonNumber = oldSeason?.number,
                            seasonTitle = oldSeason?.title ?: ""
                        )
                    )
                }
            }
        }

        val previous = lecture.status
        val newCompletedAt = when (newStatus) {
            LectureStatus.DONE -> lecture.completedAt ?: now
            LectureStatus.NOT_STARTED, LectureStatus.CANCELED -> null
            LectureStatus.UP_TO -> lecture.completedAt
        }
        updateLecture(lecture.copy(status = newStatus, updatedAt = now, completedAt = newCompletedAt))
        insertHistory(
            StudyHistoryEntity(
                subjectId = subject.id,
                lectureId = lecture.id,
                subjectName = subject.name,
                lectureTitle = lecture.title,
                lectureNumber = lecture.number,
                previousStatus = previous.name,
                newStatus = newStatus.name,
                timestamp = now,
                seasonId = season?.id,
                seasonNumber = season?.number,
                seasonTitle = season?.title ?: ""
            )
        )
    }
}
