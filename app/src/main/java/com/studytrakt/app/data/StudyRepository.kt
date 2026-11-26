package com.studytrakt.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudyRepository(private val dao: StudyTraktDao) {

    val subjectsWithLectures: Flow<List<SubjectWithLectures>> = dao.observeSubjectsWithLectures()
    val allLectures: Flow<List<LectureEntity>> = dao.observeAllLectures()
    val history: Flow<List<StudyHistoryEntity>> = dao.observeHistory()

    fun observeSubject(subjectId: Long): Flow<SubjectWithLectures?> =
        dao.observeSubjectWithLectures(subjectId).map { item ->
            item?.copy(
                lectures = item.lectures.sortedWith(compareBy<LectureEntity> { it.sortOrder }.thenBy { it.number })
            )
        }

    suspend fun saveSubject(
        id: Long = 0L,
        name: String,
        description: String,
        teacherName: String,
        semester: String,
        coverColorHex: Long
    ): Long {
        val trimmedName = name.trim()
        return if (id == 0L) {
            dao.insertSubject(
                SubjectEntity(
                    name = trimmedName,
                    description = description.trim(),
                    teacherName = teacherName.trim(),
                    semester = semester.trim(),
                    coverColorHex = coverColorHex
                )
            )
        } else {
            val existing = dao.getSubjectById(id) ?: return id
            dao.updateSubject(
                existing.copy(
                    name = trimmedName,
                    description = description.trim(),
                    teacherName = teacherName.trim(),
                    semester = semester.trim(),
                    coverColorHex = coverColorHex
                )
            )
            id
        }
    }

    suspend fun deleteSubject(subject: SubjectEntity) {
        dao.deleteSubject(subject)
    }

    suspend fun getNextLectureNumber(subjectId: Long): Int = dao.nextLectureNumber(subjectId)

    suspend fun saveLecture(
        id: Long = 0L,
        subjectId: Long,
        number: Int,
        title: String,
        durationMinutes: Int?
    ) {
        val trimmedTitle = title.trim()
        if (id == 0L) {
            val nextOrder = dao.nextLectureSortOrder(subjectId)
            dao.insertLecture(
                LectureEntity(
                    subjectId = subjectId,
                    number = number,
                    title = trimmedTitle,
                    durationMinutes = durationMinutes,
                    status = LectureStatus.PLAN_TO_STUDY,
                    sortOrder = nextOrder
                )
            )
        } else {
            val existing = dao.getLectureById(id) ?: return
            dao.updateLecture(
                existing.copy(
                    number = number,
                    title = trimmedTitle,
                    durationMinutes = durationMinutes,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteLecture(lecture: LectureEntity) {
        dao.deleteLecture(lecture)
    }

    suspend fun changeLectureStatus(lectureId: Long, newStatus: LectureStatus) {
        dao.changeLectureStatus(lectureId, newStatus)
    }

    suspend fun swapLectureOrder(lectures: List<LectureEntity>, fromIndex: Int, toIndex: Int) {
        if (fromIndex !in lectures.indices || toIndex !in lectures.indices || fromIndex == toIndex) return
        val mutable = lectures.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        val updated = mutable.mapIndexed { index, lecture ->
            lecture.copy(sortOrder = index)
        }
        dao.updateLectures(updated)
    }
}
