package com.studytrakt.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class StudyRepository(private val dao: StudyTraktDao) {

    val subjectsWithLectures: Flow<List<SubjectWithLectures>> = dao.observeSubjectsWithLectures()
    val allLectures: Flow<List<LectureEntity>> = dao.observeAllLectures()
    val history: Flow<List<StudyHistoryEntity>> = dao.observeHistory()
    val studySessions: Flow<List<StudySessionEntity>> = dao.observeStudySessions()
    val activeSession: Flow<StudySessionEntity?> = dao.observeActiveSession()

    fun observeSubject(subjectId: Long): Flow<SubjectWithLectures?> =
        dao.observeSubjectWithLectures(subjectId).map { item ->
            item?.copy(
                lectures = item.lectures.sortedWith(compareBy<LectureEntity> { it.sortOrder }.thenBy { it.number }),
                seasons = item.seasons.sortedWith(compareBy<SeasonEntity> { it.sortOrder }.thenBy { it.number }),
                links = item.links.filter { it.lectureId == null && it.seasonId == null }.sortedByDescending { it.createdAt }
            )
        }

    fun observeSeasonLinks(seasonId: Long): Flow<List<SourceLinkEntity>> =
        dao.observeSeasonLinks(seasonId)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observeEpisodeDetails(lectureId: Long): Flow<EpisodeDetailsData?> {
        return dao.observeLectureById(lectureId).flatMapLatest { lecture ->
            if (lecture == null) {
                flowOf(null)
            } else {
                combine(
                    dao.observeSubjectEntity(lecture.subjectId),
                    dao.observeSeasonById(lecture.seasonId),
                    dao.observeLectureLinks(lecture.id),
                    dao.observeHistoryForLecture(lecture.id)
                ) { subject, season, links, events ->
                    if (subject == null) null
                    else EpisodeDetailsData(
                        lecture = lecture,
                        subject = subject,
                        season = season,
                        links = links,
                        history = events
                    )
                }
            }
        }
    }

    suspend fun saveSubject(
        id: Long = 0L,
        name: String,
        description: String = "",
        teacherName: String = "",
        assistantName: String = "",
        department: String = "",
        semester: String = "",
        coverColorHex: Long,
        posterUri: String? = null,
        rating: Float? = null,
        notes: String = ""
    ): Long {
        val trimmedName = name.trim()
        return if (id == 0L) {
            val subjectId = dao.insertSubject(
                SubjectEntity(
                    name = trimmedName,
                    description = description.trim(),
                    teacherName = teacherName.trim(),
                    assistantName = assistantName.trim(),
                    department = department.trim(),
                    semester = semester.trim(),
                    coverColorHex = coverColorHex,
                    posterUri = posterUri,
                    backdropUri = posterUri,
                    rating = rating,
                    notes = notes.trim()
                )
            )
            dao.insertSeason(
                SeasonEntity(
                    subjectId = subjectId,
                    number = 1,
                    title = "Season 1",
                    sortOrder = 0
                )
            )
            subjectId
        } else {
            val existing = dao.getSubjectById(id) ?: return id
            dao.updateSubject(
                existing.copy(
                    name = trimmedName,
                    description = description.trim(),
                    teacherName = teacherName.trim(),
                    assistantName = assistantName.trim(),
                    department = department.trim(),
                    semester = semester.trim(),
                    coverColorHex = coverColorHex,
                    posterUri = posterUri,
                    backdropUri = posterUri,
                    rating = rating,
                    notes = notes.trim()
                )
            )
            id
        }
    }

    suspend fun updateSubjectPoster(subjectId: Long, posterUri: String?) {
        val existing = dao.getSubjectById(subjectId) ?: return
        dao.updateSubject(existing.copy(posterUri = posterUri, backdropUri = posterUri))
    }

    suspend fun updateSubjectMetadata(
        subjectId: Long,
        name: String,
        description: String,
        teacherName: String,
        assistantName: String,
        department: String,
        semester: String,
        coverColorHex: Long
    ) {
        val existing = dao.getSubjectById(subjectId) ?: return
        dao.updateSubject(
            existing.copy(
                name = name.trim().ifEmpty { existing.name },
                description = description.trim(),
                teacherName = teacherName.trim(),
                assistantName = assistantName.trim(),
                department = department.trim(),
                semester = semester.trim(),
                coverColorHex = coverColorHex
            )
        )
    }

    suspend fun updateSubjectRatingAndNotes(subjectId: Long, rating: Float?, notes: String) {
        val existing = dao.getSubjectById(subjectId) ?: return
        dao.updateSubject(existing.copy(rating = rating, notes = notes.trim()))
    }

    suspend fun deleteSubject(subject: SubjectEntity) {
        dao.deleteSubject(subject)
    }

    suspend fun deleteSubjectsByIds(ids: List<Long>) {
        if (ids.isNotEmpty()) dao.deleteSubjectsByIds(ids)
    }

    suspend fun getNextSeasonNumber(subjectId: Long): Int = dao.nextSeasonNumber(subjectId)

    suspend fun saveSeason(
        id: Long = 0L,
        subjectId: Long,
        number: Int,
        title: String,
        description: String = "",
        posterUri: String? = null
    ): Long {
        val trimmedTitle = title.trim().ifEmpty { "Season $number" }
        return if (id == 0L) {
            val order = dao.nextSeasonSortOrder(subjectId)
            dao.insertSeason(
                SeasonEntity(
                    subjectId = subjectId,
                    number = number,
                    title = trimmedTitle,
                    description = description.trim(),
                    posterUri = posterUri,
                    sortOrder = order
                )
            )
        } else {
            val existing = dao.getSeasonById(id) ?: return id
            dao.updateSeason(
                existing.copy(
                    number = number,
                    title = trimmedTitle,
                    description = description.trim(),
                    posterUri = posterUri
                )
            )
            id
        }
    }

    suspend fun updateSeasonRatingAndNotes(seasonId: Long, rating: Float?, review: String, notes: String) {
        val existing = dao.getSeasonById(seasonId) ?: return
        dao.updateSeason(existing.copy(rating = rating, review = review.trim(), notes = notes.trim()))
    }

    suspend fun markAllSubjectLecturesStatus(subjectId: Long, newStatus: LectureStatus) {
        val lectures = dao.getLecturesForSubjectList(subjectId)
        lectures.forEach { lecture ->
            if (lecture.status != newStatus && lecture.status != LectureStatus.CANCELED) {
                dao.changeLectureStatus(lecture.id, newStatus)
            }
        }
    }

    suspend fun swapSeasonOrder(seasons: List<SeasonEntity>, fromIndex: Int, toIndex: Int) {
        if (fromIndex !in seasons.indices || toIndex !in seasons.indices || fromIndex == toIndex) return
        val mutable = seasons.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        val updated = mutable.mapIndexed { index, season -> season.copy(sortOrder = index) }
        dao.updateSeasons(updated)
    }

    suspend fun deleteSeason(season: SeasonEntity) {
        dao.deleteSeason(season)
    }

    suspend fun deleteSeasonsByIds(ids: List<Long>) {
        if (ids.isNotEmpty()) dao.deleteSeasonsByIds(ids)
    }

    suspend fun moveSeasonsToSubject(seasonIds: List<Long>, targetSubjectId: Long) {
        if (seasonIds.isEmpty()) return
        dao.moveSeasonsToSubject(seasonIds, targetSubjectId)
        dao.updateLecturesSubjectForSeasons(seasonIds, targetSubjectId)
    }

    suspend fun getNextLectureNumber(seasonId: Long): Int = dao.nextLectureNumber(seasonId)

    suspend fun saveLecture(
        id: Long = 0L,
        subjectId: Long,
        seasonId: Long,
        number: Int,
        title: String,
        durationMinutes: Int?,
        overview: String = "",
        instructorName: String = "",
        assistantName: String = "",
        thumbnailUri: String? = null,
        rating: Float? = null,
        notes: String = "",
        attachmentNote: String = ""
    ): Long {
        val trimmedTitle = title.trim()
        return if (id == 0L) {
            val nextOrder = dao.nextLectureSortOrder(seasonId)
            dao.insertLecture(
                LectureEntity(
                    subjectId = subjectId,
                    seasonId = seasonId,
                    number = number,
                    title = trimmedTitle,
                    durationMinutes = durationMinutes,
                    status = LectureStatus.NOT_STARTED,
                    sortOrder = nextOrder,
                    overview = overview.trim(),
                    instructorName = instructorName.trim(),
                    assistantName = assistantName.trim(),
                    thumbnailUri = thumbnailUri,
                    rating = rating,
                    notes = notes.trim(),
                    attachmentNote = attachmentNote.trim()
                )
            )
        } else {
            val existing = dao.getLectureById(id) ?: return id
            dao.updateLecture(
                existing.copy(
                    seasonId = seasonId,
                    number = number,
                    title = trimmedTitle,
                    durationMinutes = durationMinutes,
                    overview = overview.trim(),
                    instructorName = instructorName.trim(),
                    assistantName = assistantName.trim(),
                    thumbnailUri = thumbnailUri,
                    rating = rating,
                    notes = notes.trim(),
                    attachmentNote = attachmentNote.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            id
        }
    }

    suspend fun updateLectureRatingAndNotes(lectureId: Long, rating: Float?, notes: String) {
        val existing = dao.getLectureById(lectureId) ?: return
        dao.updateLecture(
            existing.copy(
                rating = rating,
                notes = notes.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteLecture(lecture: LectureEntity) {
        dao.deleteLecture(lecture)
    }

    suspend fun deleteLecturesByIds(ids: List<Long>) {
        if (ids.isNotEmpty()) dao.deleteLecturesByIds(ids)
    }

    suspend fun moveLecturesToSeason(lectureIds: List<Long>, targetSubjectId: Long, targetSeasonId: Long) {
        if (lectureIds.isNotEmpty()) {
            dao.moveLecturesToSeason(lectureIds, targetSubjectId, targetSeasonId)
        }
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

    suspend fun saveSourceLink(
        id: Long = 0L,
        subjectId: Long? = null,
        seasonId: Long? = null,
        lectureId: Long? = null,
        title: String,
        url: String,
        kind: String = "LINK"
    ) {
        val cleanTitle = title.trim()
        val cleanUrl = url.trim()
        if (cleanTitle.isEmpty() || cleanUrl.isEmpty()) return
        if (id == 0L) {
            dao.insertSourceLink(
                SourceLinkEntity(
                    subjectId = subjectId,
                    seasonId = seasonId,
                    lectureId = lectureId,
                    title = cleanTitle,
                    url = cleanUrl,
                    kind = kind
                )
            )
        } else {
            dao.updateSourceLink(
                SourceLinkEntity(
                    id = id,
                    subjectId = subjectId,
                    seasonId = seasonId,
                    lectureId = lectureId,
                    title = cleanTitle,
                    url = cleanUrl,
                    kind = kind
                )
            )
        }
    }

    suspend fun deleteSourceLink(link: SourceLinkEntity) {
        dao.deleteSourceLink(link)
    }

    suspend fun deleteSourceLinksByIds(ids: List<Long>) {
        if (ids.isNotEmpty()) dao.deleteSourceLinksByIds(ids)
    }

    suspend fun moveSourceLinks(linkIds: List<Long>, targetSubjectId: Long?, targetSeasonId: Long?, targetLectureId: Long?) {
        if (linkIds.isNotEmpty()) {
            dao.moveSourceLinks(linkIds, targetSubjectId, targetSeasonId, targetLectureId)
        }
    }

    suspend fun startStudySession(subjectId: Long, lectureId: Long? = null) {
        val current = dao.getActiveSession()
        val now = System.currentTimeMillis()
        if (current != null) {
            val elapsed = ((now - current.startedAt) / 1000L).coerceAtLeast(0L)
            dao.updateStudySession(current.copy(endedAt = now, durationSeconds = elapsed))
        }
        dao.insertStudySession(
            StudySessionEntity(
                subjectId = subjectId,
                lectureId = lectureId,
                startedAt = now
            )
        )
    }

    suspend fun stopActiveStudySession() {
        val current = dao.getActiveSession() ?: return
        val now = System.currentTimeMillis()
        val elapsed = ((now - current.startedAt) / 1000L).coerceAtLeast(0L)
        dao.updateStudySession(current.copy(endedAt = now, durationSeconds = elapsed))
    }
}
