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

data class SubjectWithLectures(
    @Embedded val subject: SubjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val lectures: List<LectureEntity>
) {
    val totalLectures: Int get() = lectures.size
    val completedLectures: Int get() = lectures.count { it.status == LectureStatus.COMPLETED }
    val completionFraction: Float
        get() = if (totalLectures == 0) 0f else completedLectures.toFloat() / totalLectures.toFloat()
    val completionPercent: Int
        get() = (completionFraction * 100).toInt()
}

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

    @Query("SELECT * FROM lectures WHERE subjectId = :subjectId ORDER BY sortOrder ASC, number ASC")
    fun observeLecturesForSubject(subjectId: Long): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE id = :lectureId")
    suspend fun getLectureById(lectureId: Long): LectureEntity?

    @Query("SELECT * FROM lectures ORDER BY updatedAt DESC")
    fun observeAllLectures(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM study_history ORDER BY timestamp DESC")
    fun observeHistory(): Flow<List<StudyHistoryEntity>>

    @Query("SELECT * FROM study_history WHERE timestamp >= :sinceTimestamp ORDER BY timestamp DESC")
    fun observeHistorySince(sinceTimestamp: Long): Flow<List<StudyHistoryEntity>>

    @Insert
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    @Insert
    suspend fun insertLecture(lecture: LectureEntity): Long

    @Update
    suspend fun updateLecture(lecture: LectureEntity)

    @Update
    suspend fun updateLectures(lectures: List<LectureEntity>)

    @Delete
    suspend fun deleteLecture(lecture: LectureEntity)

    @Insert
    suspend fun insertHistory(event: StudyHistoryEntity): Long

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM lectures WHERE subjectId = :subjectId")
    suspend fun nextLectureSortOrder(subjectId: Long): Int

    @Query("SELECT COALESCE(MAX(number), 0) + 1 FROM lectures WHERE subjectId = :subjectId")
    suspend fun nextLectureNumber(subjectId: Long): Int

    @Transaction
    suspend fun changeLectureStatus(lectureId: Long, newStatus: LectureStatus, now: Long = System.currentTimeMillis()) {
        val lecture = getLectureById(lectureId) ?: return
        val subject = getSubjectById(lecture.subjectId) ?: return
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
                timestamp = now
            )
        )
    }
}
