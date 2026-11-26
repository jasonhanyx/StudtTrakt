package com.studytrakt.app

import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SeasonEntity
import com.studytrakt.app.data.SourceLinkEntity
import com.studytrakt.app.data.StudyHistoryEntity
import com.studytrakt.app.data.StudyRepository
import com.studytrakt.app.data.StudySessionEntity
import com.studytrakt.app.data.StudyTraktDao
import com.studytrakt.app.data.SubjectEntity
import com.studytrakt.app.data.SubjectWithLectures
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyRepositoryTest {

    private class FakeDao : StudyTraktDao {
        private var nextSubjectId = 1L
        private var nextSeasonId = 1L
        private var nextLectureId = 1L
        private var nextLinkId = 1L
        private var nextHistoryId = 1L
        private var nextSessionId = 1L

        private val subjects = MutableStateFlow<List<SubjectEntity>>(emptyList())
        private val seasons = MutableStateFlow<List<SeasonEntity>>(emptyList())
        private val lectures = MutableStateFlow<List<LectureEntity>>(emptyList())
        private val links = MutableStateFlow<List<SourceLinkEntity>>(emptyList())
        private val history = MutableStateFlow<List<StudyHistoryEntity>>(emptyList())
        private val sessions = MutableStateFlow<List<StudySessionEntity>>(emptyList())

        override fun observeSubjectsWithLectures(): Flow<List<SubjectWithLectures>> =
            subjects.map { list ->
                list.map { s ->
                    SubjectWithLectures(
                        subject = s,
                        lectures = lectures.value.filter { it.subjectId == s.id },
                        seasons = seasons.value.filter { it.subjectId == s.id },
                        links = links.value.filter { it.subjectId == s.id }
                    )
                }
            }

        override fun observeSubjectWithLectures(subjectId: Long): Flow<SubjectWithLectures?> =
            subjects.map { list ->
                list.firstOrNull { it.id == subjectId }?.let { s ->
                    SubjectWithLectures(
                        subject = s,
                        lectures = lectures.value.filter { it.subjectId == s.id },
                        seasons = seasons.value.filter { it.subjectId == s.id },
                        links = links.value.filter { it.subjectId == s.id }
                    )
                }
            }

        override suspend fun getSubjectById(subjectId: Long): SubjectEntity? =
            subjects.value.firstOrNull { it.id == subjectId }

        override fun observeSubjectEntity(subjectId: Long): Flow<SubjectEntity?> =
            subjects.map { list -> list.firstOrNull { it.id == subjectId } }

        override fun observeSeasonsForSubject(subjectId: Long): Flow<List<SeasonEntity>> =
            seasons.map { list -> list.filter { it.subjectId == subjectId } }

        override suspend fun getSeasonById(seasonId: Long): SeasonEntity? =
            seasons.value.firstOrNull { it.id == seasonId }

        override fun observeSeasonById(seasonId: Long): Flow<SeasonEntity?> =
            seasons.map { list -> list.firstOrNull { it.id == seasonId } }

        override fun observeLecturesForSubject(subjectId: Long): Flow<List<LectureEntity>> =
            lectures.map { list -> list.filter { it.subjectId == subjectId } }

        override suspend fun getLecturesForSubjectList(subjectId: Long): List<LectureEntity> =
            lectures.value.filter { it.subjectId == subjectId }

        override suspend fun getLectureById(lectureId: Long): LectureEntity? =
            lectures.value.firstOrNull { it.id == lectureId }

        override fun observeLectureById(lectureId: Long): Flow<LectureEntity?> =
            lectures.map { list -> list.firstOrNull { it.id == lectureId } }

        override fun observeAllLectures(): Flow<List<LectureEntity>> = lectures

        override fun observeSubjectLinks(subjectId: Long): Flow<List<SourceLinkEntity>> =
            links.map { list -> list.filter { it.subjectId == subjectId && it.seasonId == null && it.lectureId == null } }

        override fun observeSeasonLinks(seasonId: Long): Flow<List<SourceLinkEntity>> =
            links.map { list -> list.filter { it.seasonId == seasonId && it.lectureId == null } }

        override fun observeLectureLinks(lectureId: Long): Flow<List<SourceLinkEntity>> =
            links.map { list -> list.filter { it.lectureId == lectureId } }

        override fun observeHistory(): Flow<List<StudyHistoryEntity>> = history

        override fun observeHistoryForLecture(lectureId: Long): Flow<List<StudyHistoryEntity>> =
            history.map { list -> list.filter { it.lectureId == lectureId } }

        override fun observeStudySessions(): Flow<List<StudySessionEntity>> = sessions

        override fun observeActiveSession(): Flow<StudySessionEntity?> =
            sessions.map { list -> list.firstOrNull { it.endedAt == null } }

        override suspend fun getActiveSession(): StudySessionEntity? =
            sessions.value.firstOrNull { it.endedAt == null }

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
            seasons.value = seasons.value.filterNot { it.subjectId == subject.id }
            lectures.value = lectures.value.filterNot { it.subjectId == subject.id }
            links.value = links.value.filterNot { it.subjectId == subject.id }
            history.value = history.value.filterNot { it.subjectId == subject.id }
        }

        override suspend fun insertSeason(season: SeasonEntity): Long {
            val id = nextSeasonId++
            seasons.value = seasons.value + season.copy(id = id)
            return id
        }

        override suspend fun updateSeason(season: SeasonEntity) {
            seasons.value = seasons.value.map { if (it.id == season.id) season else it }
        }

        override suspend fun updateSeasons(seasons: List<SeasonEntity>) {
            val byId = seasons.associateBy { it.id }
            this.seasons.value = this.seasons.value.map { byId[it.id] ?: it }
        }

        override suspend fun deleteSeason(season: SeasonEntity) {
            seasons.value = seasons.value.filterNot { it.id == season.id }
            lectures.value = lectures.value.filterNot { it.seasonId == season.id }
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
            links.value = links.value.filterNot { it.lectureId == lecture.id }
        }

        override suspend fun insertSourceLink(link: SourceLinkEntity): Long {
            val id = nextLinkId++
            links.value = links.value + link.copy(id = id)
            return id
        }

        override suspend fun updateSourceLink(link: SourceLinkEntity) {
            links.value = links.value.map { if (it.id == link.id) link else it }
        }

        override suspend fun deleteSourceLink(link: SourceLinkEntity) {
            links.value = links.value.filterNot { it.id == link.id }
        }

        override suspend fun insertHistory(event: StudyHistoryEntity): Long {
            val id = nextHistoryId++
            history.value = listOf(event.copy(id = id)) + history.value
            return id
        }

        override suspend fun insertStudySession(session: StudySessionEntity): Long {
            val id = nextSessionId++
            sessions.value = listOf(session.copy(id = id)) + sessions.value
            return id
        }

        override suspend fun updateStudySession(session: StudySessionEntity) {
            sessions.value = sessions.value.map { if (it.id == session.id) session else it }
        }

        override suspend fun nextSeasonSortOrder(subjectId: Long): Int =
            (seasons.value.filter { it.subjectId == subjectId }.maxOfOrNull { it.sortOrder } ?: -1) + 1

        override suspend fun nextSeasonNumber(subjectId: Long): Int =
            (seasons.value.filter { it.subjectId == subjectId }.maxOfOrNull { it.number } ?: 0) + 1

        override suspend fun nextLectureSortOrder(seasonId: Long): Int =
            (lectures.value.filter { it.seasonId == seasonId }.maxOfOrNull { it.sortOrder } ?: -1) + 1

        override suspend fun nextLectureNumber(seasonId: Long): Int =
            (lectures.value.filter { it.seasonId == seasonId }.maxOfOrNull { it.number } ?: 0) + 1
    }

    @Test
    fun newSubjectCreatesDefaultSeasonAndTracksStatusHistory() = runTest {
        val dao = FakeDao()
        val repo = StudyRepository(dao)

        val subjectId = repo.saveSubject(
            name = "Algorithms",
            description = "CS301",
            teacherName = "Smith",
            assistantName = "Jane",
            department = "CS",
            semester = "Fall 2026",
            coverColorHex = 0xFFED1C24L
        )
        val initialSubject = repo.observeSubject(subjectId).first()!!
        assertEquals(1, initialSubject.seasons.size)
        val season1 = initialSubject.seasons[0]
        assertEquals("Season 1", season1.title)

        repo.saveLecture(subjectId = subjectId, seasonId = season1.id, number = 1, title = "Dynamic Programming", durationMinutes = 50)
        repo.saveLecture(subjectId = subjectId, seasonId = season1.id, number = 2, title = "Graph Traversal", durationMinutes = 45)

        val lecture1 = repo.observeSubject(subjectId).first()!!.lectures[0]

        repo.changeLectureStatus(lecture1.id, LectureStatus.WATCHED)
        repo.changeLectureStatus(lecture1.id, LectureStatus.WATCHED) // no-op duplicate ignored
        repo.changeLectureStatus(lecture1.id, LectureStatus.COMPLETED)
        repo.changeLectureStatus(lecture1.id, LectureStatus.REWATCH)
        repo.changeLectureStatus(lecture1.id, LectureStatus.REWATCH) // rewatch always logs

        val events = repo.history.first()
        assertEquals(4, events.size)
        assertEquals(LectureStatus.REWATCH, events[0].newStatus)
        assertEquals("Season 1", events[0].seasonTitle)

        repo.changeLectureStatus(lecture1.id, LectureStatus.COMPLETED)
        val subjectFinal = repo.observeSubject(subjectId).first()!!
        assertEquals(1, subjectFinal.completedLectures)
        assertEquals(50, subjectFinal.completionPercent)
    }

    @Test
    fun studySessionAndSourceLinksPersist() = runTest {
        val dao = FakeDao()
        val repo = StudyRepository(dao)
        val subjectId = repo.saveSubject(0L, "OS", "", "", "", "", "", 0xFF2563EBL)
        val seasonId = repo.observeSubject(subjectId).first()!!.seasons[0].id
        val lecId = repo.saveLecture(0L, subjectId, seasonId, 1, "Processes", 40)

        repo.saveSourceLink(subjectId = subjectId, lectureId = lecId, title = "Slides", url = "https://example.com/slides.pdf", kind = "PDF")
        val details = repo.observeEpisodeDetails(lecId).first()!!
        assertEquals(1, details.links.size)
        assertEquals("Slides", details.links[0].title)

        repo.startStudySession(subjectId, lecId)
        assertNotNull(repo.activeSession.first())
        repo.stopActiveStudySession()
        val sessions = repo.studySessions.first()
        assertEquals(1, sessions.size)
        assertTrue(sessions[0].endedAt != null)
    }
}
