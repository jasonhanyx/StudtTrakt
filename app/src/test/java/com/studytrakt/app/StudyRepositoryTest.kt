package com.studytrakt.app

import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.StudyHistoryEntity
import com.studytrakt.app.data.StudyRepository
import com.studytrakt.app.data.StudyTraktDao
import com.studytrakt.app.data.SubjectEntity
import com.studytrakt.app.data.SubjectWithLectures
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyRepositoryTest {

    private class FakeDao : StudyTraktDao {
        private var nextSubjectId = 1L
        private var nextLectureId = 1L
        private var nextHistoryId = 1L

        private val subjects = MutableStateFlow<List<SubjectEntity>>(emptyList())
        private val lectures = MutableStateFlow<List<LectureEntity>>(emptyList())
        private val history = MutableStateFlow<List<StudyHistoryEntity>>(emptyList())

        override fun observeSubjectsWithLectures(): Flow<List<SubjectWithLectures>> =
            subjects.map { list ->
                list.map { s ->
                    SubjectWithLectures(s, lectures.value.filter { it.subjectId == s.id })
                }
            }

        override fun observeSubjectWithLectures(subjectId: Long): Flow<SubjectWithLectures?> =
            subjects.map { list ->
                list.firstOrNull { it.id == subjectId }?.let { s ->
                    SubjectWithLectures(s, lectures.value.filter { it.subjectId == s.id })
                }
            }

        override suspend fun getSubjectById(subjectId: Long): SubjectEntity? =
            subjects.value.firstOrNull { it.id == subjectId }

        override fun observeLecturesForSubject(subjectId: Long): Flow<List<LectureEntity>> =
            lectures.map { list -> list.filter { it.subjectId == subjectId } }

        override suspend fun getLectureById(lectureId: Long): LectureEntity? =
            lectures.value.firstOrNull { it.id == lectureId }

        override fun observeAllLectures(): Flow<List<LectureEntity>> = lectures

        override fun observeHistory(): Flow<List<StudyHistoryEntity>> = history

        override fun observeHistorySince(sinceTimestamp: Long): Flow<List<StudyHistoryEntity>> =
            history.map { list -> list.filter { it.timestamp >= sinceTimestamp } }

        override suspend fun insertSubject(subject: SubjectEntity): Long {
            val id = nextSubjectId++
            subjects.value = subjects.value + subject.copy(id = id)
            return id
        }

        override suspend fun updateSubject(subject: SubjectEntity) {
            subjects.value = subjects.value.map { if (it.id == subject.id) subject else it }
        }

        override suspend fun deleteSubject(subject: SubjectEntity) {
            subjects.value = subjects.value.filterNot { it.id == subject.id }
            lectures.value = lectures.value.filterNot { it.subjectId == subject.id }
            history.value = history.value.filterNot { it.subjectId == subject.id }
        }

        override suspend fun insertLecture(lecture: LectureEntity): Long {
            val id = nextLectureId++
            lectures.value = lectures.value + lecture.copy(id = id)
            return id
        }

        override suspend fun updateLecture(lecture: LectureEntity) {
            lectures.value = lectures.value.map { if (it.id == lecture.id) lecture else it }
        }

        override suspend fun updateLectures(lectures: List<LectureEntity>) {
            val byId = lectures.associateBy { it.id }
            this.lectures.value = this.lectures.value.map { byId[it.id] ?: it }
        }

        override suspend fun deleteLecture(lecture: LectureEntity) {
            lectures.value = lectures.value.filterNot { it.id == lecture.id }
            history.value = history.value.filterNot { it.lectureId == lecture.id }
        }

        override suspend fun insertHistory(event: StudyHistoryEntity): Long {
            val id = nextHistoryId++
            history.value = listOf(event.copy(id = id)) + history.value
            return id
        }

        override suspend fun nextLectureSortOrder(subjectId: Long): Int =
            (lectures.value.filter { it.subjectId == subjectId }.maxOfOrNull { it.sortOrder } ?: -1) + 1

        override suspend fun nextLectureNumber(subjectId: Long): Int =
            (lectures.value.filter { it.subjectId == subjectId }.maxOfOrNull { it.number } ?: 0) + 1
    }

    @Test
    fun statusChangesPreserveHistoryAndRewatchAddsNewEvent() = runTest {
        val dao = FakeDao()
        val repo = StudyRepository(dao)

        val subjectId = repo.saveSubject(
            name = "Algorithms",
            description = "CS301",
            teacherName = "Dr. Smith",
            semester = "Fall 2026",
            coverColorHex = 0xFFED1C24L
        )
        repo.saveLecture(subjectId = subjectId, number = 1, title = "Dynamic Programming", durationMinutes = 50)
        repo.saveLecture(subjectId = subjectId, number = 2, title = "Graph Traversal", durationMinutes = 45)

        val subjectBefore = repo.observeSubject(subjectId).first()!!
        val lecture1 = subjectBefore.lectures[0]

        repo.changeLectureStatus(lecture1.id, LectureStatus.WATCHED)
        repo.changeLectureStatus(lecture1.id, LectureStatus.STUDIED)
        repo.changeLectureStatus(lecture1.id, LectureStatus.COMPLETED)
        repo.changeLectureStatus(lecture1.id, LectureStatus.REWATCH)

        val events = repo.history.first()
        assertEquals(4, events.size)
        assertEquals(LectureStatus.REWATCH, events[0].newStatus)
        assertEquals(LectureStatus.COMPLETED, events[0].previousStatus)
        assertEquals(LectureStatus.WATCHED, events[3].newStatus)
        assertEquals(LectureStatus.PLAN_TO_STUDY, events[3].previousStatus)

        val subjectAfter = repo.observeSubject(subjectId).first()!!
        assertEquals(0, subjectAfter.completedLectures)
        assertEquals(0, subjectAfter.completionPercent)

        repo.changeLectureStatus(lecture1.id, LectureStatus.COMPLETED)
        val subjectFinal = repo.observeSubject(subjectId).first()!!
        assertEquals(1, subjectFinal.completedLectures)
        assertEquals(50, subjectFinal.completionPercent)
    }

    @Test
    fun swapLectureOrderUpdatesSortOrder() = runTest {
        val dao = FakeDao()
        val repo = StudyRepository(dao)
        val subjectId = repo.saveSubject(0L, "OS", "", "", "", 0xFF2563EBL)
        repo.saveLecture(0L, subjectId, 1, "Processes", 40)
        repo.saveLecture(0L, subjectId, 2, "Threads", 35)

        val initial = repo.observeSubject(subjectId).first()!!.lectures
        assertEquals("Processes", initial[0].title)
        assertEquals("Threads", initial[1].title)

        repo.swapLectureOrder(initial, 0, 1)
        val reordered = repo.observeSubject(subjectId).first()!!.lectures
        assertEquals("Threads", reordered[0].title)
        assertEquals("Processes", reordered[1].title)
    }
}
