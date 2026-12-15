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
import com.studytrakt.app.data.computeProgressMetrics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

        override suspend fun getSeasonsForSubjectList(subjectId: Long): List<SeasonEntity> =
            seasons.value.filter { it.subjectId == subjectId }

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
            deleteSubjectsByIds(listOf(subject.id))
        }

        override suspend fun deleteSubjectsByIds(ids: List<Long>) {
            subjects.value = subjects.value.filterNot { it.id in ids }
            seasons.value = seasons.value.filterNot { it.subjectId in ids }
            lectures.value = lectures.value.filterNot { it.subjectId in ids }
            links.value = links.value.filterNot { it.subjectId in ids }
            history.value = history.value.filterNot { it.subjectId in ids }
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
            deleteSeasonsByIds(listOf(season.id))
        }

        override suspend fun deleteSeasonsByIds(ids: List<Long>) {
            seasons.value = seasons.value.filterNot { it.id in ids }
            lectures.value = lectures.value.filterNot { it.seasonId in ids }
        }

        override suspend fun moveSeasonsToSubject(seasonIds: List<Long>, targetSubjectId: Long) {
            seasons.value = seasons.value.map { if (it.id in seasonIds) it.copy(subjectId = targetSubjectId) else it }
        }

        override suspend fun updateLecturesSubjectForSeasons(seasonIds: List<Long>, targetSubjectId: Long) {
            lectures.value = lectures.value.map { if (it.seasonId in seasonIds) it.copy(subjectId = targetSubjectId) else it }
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
            deleteLecturesByIds(listOf(lecture.id))
        }

        override suspend fun deleteLecturesByIds(ids: List<Long>) {
            lectures.value = lectures.value.filterNot { it.id in ids }
            history.value = history.value.filterNot { it.lectureId in ids }
            links.value = links.value.filterNot { it.lectureId in ids }
        }

        override suspend fun moveLecturesToSeason(lectureIds: List<Long>, targetSubjectId: Long, targetSeasonId: Long) {
            lectures.value = lectures.value.map {
                if (it.id in lectureIds) it.copy(subjectId = targetSubjectId, seasonId = targetSeasonId) else it
            }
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
            deleteSourceLinksByIds(listOf(link.id))
        }

        override suspend fun deleteSourceLinksByIds(ids: List<Long>) {
            links.value = links.value.filterNot { it.id in ids }
        }

        override suspend fun moveSourceLinks(linkIds: List<Long>, targetSubjectId: Long?, targetSeasonId: Long?, targetLectureId: Long?) {
            links.value = links.value.map {
                if (it.id in linkIds) it.copy(subjectId = targetSubjectId, seasonId = targetSeasonId, lectureId = targetLectureId) else it
            }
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
    fun upToDoneCanceledAndProgressCalculationsWorkAccurately() = runTest {
        val dao = FakeDao()
        val repo = StudyRepository(dao)

        val subjectId = repo.saveSubject(name = "Algorithms", coverColorHex = 0xFFED1C24L)
        val season1 = repo.observeSubject(subjectId).first()!!.seasons[0]

        val e1 = repo.saveLecture(subjectId = subjectId, seasonId = season1.id, number = 1, title = "Intro", durationMinutes = 30)
        val e2 = repo.saveLecture(subjectId = subjectId, seasonId = season1.id, number = 2, title = "DP", durationMinutes = 45)
        val e3 = repo.saveLecture(subjectId = subjectId, seasonId = season1.id, number = 3, title = "Canceled Topic", durationMinutes = 40)
        val e4 = repo.saveLecture(subjectId = subjectId, seasonId = season1.id, number = 4, title = "Graphs", durationMinutes = 50)

        repo.changeLectureStatus(e1, LectureStatus.DONE)
        repo.changeLectureStatus(e3, LectureStatus.CANCELED)
        repo.changeLectureStatus(e2, LectureStatus.UP_TO)

        var swl = repo.observeSubject(subjectId).first()!!
        var m = swl.metrics
        assertEquals(3, m.totalApplicable) // 4 total - 1 canceled
        assertEquals(1, m.canceledCount)
        assertEquals(1, m.completedCount) // e1 is DONE
        assertEquals(2, m.reachedCount) // e1, e2 reached (e2 is UP_TO)
        assertEquals(1, m.remainingCount) // 3 applicable - 2 reached = 1 (e4)
        assertEquals(33, m.completionPercent) // 1 / 3 = 33%
        assertTrue(m.hasUpToMarker)

        // Move UP_TO to e4 -> only e4 should have UP_TO; e1 stays DONE
        repo.changeLectureStatus(e4, LectureStatus.UP_TO)
        swl = repo.observeSubject(subjectId).first()!!
        val upToLectures = swl.lectures.filter { it.status == LectureStatus.UP_TO }
        assertEquals(1, upToLectures.size)
        assertEquals(e4, upToLectures[0].id)
        assertEquals(LectureStatus.DONE, swl.lectures.first { it.id == e1 }.status)
        assertEquals(LectureStatus.CANCELED, swl.lectures.first { it.id == e3 }.status)

        m = swl.metrics
        assertEquals(3, m.reachedCount) // e1, e2, e4 (e3 canceled excluded)
        assertEquals(0, m.remainingCount)
        assertEquals(2, m.completedCount) // e1 + e2 (passed UP_TO)

        // All canceled edge case -> zero division-by-zero
        val emptyMetrics = computeProgressMetrics(
            listOf(
                LectureEntity(id = 1, subjectId = 1, seasonId = 1, number = 1, title = "X", status = LectureStatus.CANCELED)
            )
        )
        assertEquals(0, emptyMetrics.totalApplicable)
        assertEquals(0, emptyMetrics.completionPercent)
        assertFalse(emptyMetrics.hasUpToMarker)
    }

    @Test
    fun bulkMoveAndDeleteWorkAcrossSeasonsAndEpisodes() = runTest {
        val dao = FakeDao()
        val repo = StudyRepository(dao)

        val subj1 = repo.saveSubject(name = "OS", coverColorHex = 0xFF2563EBL)
        val subj2 = repo.saveSubject(name = "Networks", coverColorHex = 0xFF059669L)
        val s1 = repo.observeSubject(subj1).first()!!.seasons[0].id
        val s2 = repo.saveSeason(subjectId = subj1, number = 2, title = "Memory")
        val lecId = repo.saveLecture(subjectId = subj1, seasonId = s1, number = 1, title = "Processes", durationMinutes = 40)

        repo.moveLecturesToSeason(listOf(lecId), subj1, s2)
        val afterMoveLec = repo.observeSubject(subj1).first()!!.lectures.first { it.id == lecId }
        assertEquals(s2, afterMoveLec.seasonId)

        repo.moveSeasonsToSubject(listOf(s2), subj2)
        val subj2Data = repo.observeSubject(subj2).first()!!
        assertEquals(2, subj2Data.seasons.size)
        assertEquals(1, subj2Data.lectures.size)
        assertEquals(subj2, subj2Data.lectures[0].subjectId)

        repo.deleteSubjectsByIds(listOf(subj1))
        assertNotNull(repo.observeSubject(subj2).first())
    }
}
