package com.studytrakt.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studytrakt.app.data.EpisodeDetailsData
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.ProgressMetrics
import com.studytrakt.app.data.SeasonEntity
import com.studytrakt.app.data.SourceLinkEntity
import com.studytrakt.app.data.StudyHistoryEntity
import com.studytrakt.app.data.StudyRepository
import com.studytrakt.app.data.StudySessionEntity
import com.studytrakt.app.data.SubjectEntity
import com.studytrakt.app.data.SubjectWithLectures
import com.studytrakt.app.data.computeProgressMetrics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

data class ContinueStudyingItem(
    val subject: SubjectEntity,
    val lecture: LectureEntity
)

data class DayActivity(
    val label: String,
    val count: Int
)

data class StatisticsState(
    val totalSubjects: Int = 0,
    val totalSeasons: Int = 0,
    val totalAllLectures: Int = 0,
    val totalApplicable: Int = 0,
    val reachedCount: Int = 0,
    val completedCount: Int = 0,
    val remainingCount: Int = 0,
    val canceledCount: Int = 0,
    val completionPercent: Int = 0,
    val reachedPercent: Int = 0,
    val totalStudySeconds: Long = 0L,
    val weeklyActivity: List<DayActivity> = emptyList(),
    val monthlyActivityCount: Int = 0,
    val subjectProgress: List<SubjectWithLectures> = emptyList()
)

data class DashboardState(
    val subjects: List<SubjectWithLectures> = emptyList(),
    val overallMetrics: ProgressMetrics = ProgressMetrics(),
    val continueStudying: List<ContinueStudyingItem> = emptyList(),
    val recentHistory: List<StudyHistoryEntity> = emptyList()
)

class StudyTraktViewModel(private val repository: StudyRepository) : ViewModel() {

    val activeSession: StateFlow<StudySessionEntity?> = repository.activeSession
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allSubjects: StateFlow<List<SubjectWithLectures>> = repository.subjectsWithLectures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardState: StateFlow<DashboardState> = combine(
        repository.subjectsWithLectures,
        repository.history
    ) { subjects, history ->
        val totalAll = subjects.sumOf { it.metrics.totalAll }
        val totalApplicable = subjects.sumOf { it.metrics.totalApplicable }
        val reachedCount = subjects.sumOf { it.metrics.reachedCount }
        val completedCount = subjects.sumOf { it.metrics.completedCount }
        val remainingCount = subjects.sumOf { it.metrics.remainingCount }
        val canceledCount = subjects.sumOf { it.metrics.canceledCount }
        val completionFraction = if (totalApplicable == 0) 0f else completedCount.toFloat() / totalApplicable.toFloat()
        val reachedFraction = if (totalApplicable == 0) 0f else reachedCount.toFloat() / totalApplicable.toFloat()

        val overall = ProgressMetrics(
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
            hasUpToMarker = subjects.any { it.metrics.hasUpToMarker }
        )

        val continueItems = subjects.mapNotNull { swl ->
            val ordered = swl.orderedSyllabusLectures
            val candidate = ordered.firstOrNull { it.status == LectureStatus.UP_TO }
                ?: ordered.firstOrNull { it.status == LectureStatus.NOT_STARTED }
            candidate?.let { ContinueStudyingItem(swl.subject, it) }
        }.take(6)

        DashboardState(
            subjects = subjects,
            overallMetrics = overall,
            continueStudying = continueItems,
            recentHistory = history.take(5)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())

    private val _historyFilter = MutableStateFlow<LectureStatus?>(null)
    val historyFilter: StateFlow<LectureStatus?> = _historyFilter

    val filteredHistory: StateFlow<List<StudyHistoryEntity>> = combine(
        repository.history,
        _historyFilter
    ) { history, filter ->
        if (filter == null) history
        else history.filter { LectureStatus.fromRaw(it.newStatus) == filter }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statisticsState: StateFlow<StatisticsState> = combine(
        repository.subjectsWithLectures,
        repository.history,
        repository.studySessions
    ) { subjects, history, sessions ->
        val totalSubjects = subjects.size
        val totalSeasons = subjects.sumOf { it.seasons.size }
        val totalAll = subjects.sumOf { it.metrics.totalAll }
        val totalApplicable = subjects.sumOf { it.metrics.totalApplicable }
        val reachedCount = subjects.sumOf { it.metrics.reachedCount }
        val completedCount = subjects.sumOf { it.metrics.completedCount }
        val remainingCount = subjects.sumOf { it.metrics.remainingCount }
        val canceledCount = subjects.sumOf { it.metrics.canceledCount }
        val completionPercent = if (totalApplicable == 0) 0 else (completedCount * 100) / totalApplicable
        val reachedPercent = if (totalApplicable == 0) 0 else (reachedCount * 100) / totalApplicable

        val totalStudySeconds = sessions
            .filter { it.endedAt != null }
            .sumOf { it.durationSeconds }

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val countsByDate = history.groupingBy {
            Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate()
        }.eachCount()

        val weekly = (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3)
            DayActivity(label = label, count = countsByDate[date] ?: 0)
        }

        val thirtyDaysAgo = today.minusDays(29)
        val monthlyCount = countsByDate.entries
            .filter { !it.key.isBefore(thirtyDaysAgo) }
            .sumOf { it.value }

        StatisticsState(
            totalSubjects = totalSubjects,
            totalSeasons = totalSeasons,
            totalAllLectures = totalAll,
            totalApplicable = totalApplicable,
            reachedCount = reachedCount,
            completedCount = completedCount,
            remainingCount = remainingCount,
            canceledCount = canceledCount,
            completionPercent = completionPercent,
            reachedPercent = reachedPercent,
            totalStudySeconds = totalStudySeconds,
            weeklyActivity = weekly,
            monthlyActivityCount = monthlyCount,
            subjectProgress = subjects
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatisticsState())

    fun observeSubject(subjectId: Long): Flow<SubjectWithLectures?> =
        repository.observeSubject(subjectId)

    fun observeSeasonLinks(seasonId: Long): Flow<List<SourceLinkEntity>> =
        repository.observeSeasonLinks(seasonId)

    fun observeEpisodeDetails(lectureId: Long): Flow<EpisodeDetailsData?> =
        repository.observeEpisodeDetails(lectureId)

    fun setHistoryFilter(status: LectureStatus?) {
        _historyFilter.value = status
    }

    fun saveSubjectSimple(
        id: Long = 0L,
        name: String,
        posterUri: String?,
        coverColorHex: Long,
        onSaved: (Long) -> Unit = {}
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val savedId = repository.saveSubject(
                id = id,
                name = name,
                coverColorHex = coverColorHex,
                posterUri = posterUri
            )
            onSaved(savedId)
        }
    }

    fun updateSubjectPoster(subjectId: Long, posterUri: String?) {
        viewModelScope.launch {
            repository.updateSubjectPoster(subjectId, posterUri)
        }
    }

    fun updateSubjectMetadata(
        subjectId: Long,
        name: String,
        description: String,
        teacherName: String,
        assistantName: String,
        department: String,
        semester: String,
        coverColorHex: Long
    ) {
        viewModelScope.launch {
            repository.updateSubjectMetadata(
                subjectId = subjectId,
                name = name,
                description = description,
                teacherName = teacherName,
                assistantName = assistantName,
                department = department,
                semester = semester,
                coverColorHex = coverColorHex
            )
        }
    }

    fun updateSubjectRatingAndNotes(subjectId: Long, rating: Float?, notes: String) {
        viewModelScope.launch {
            repository.updateSubjectRatingAndNotes(subjectId, rating, notes)
        }
    }

    fun deleteSubject(subject: SubjectEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
            onDeleted()
        }
    }

    fun deleteSubjectsByIds(ids: List<Long>) {
        viewModelScope.launch {
            repository.deleteSubjectsByIds(ids)
        }
    }

    suspend fun getNextSeasonNumber(subjectId: Long): Int =
        repository.getNextSeasonNumber(subjectId)

    fun saveSeason(
        id: Long = 0L,
        subjectId: Long,
        number: Int,
        title: String,
        description: String = "",
        posterUri: String? = null,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val savedId = repository.saveSeason(
                id = id,
                subjectId = subjectId,
                number = number,
                title = title,
                description = description,
                posterUri = posterUri
            )
            onSaved(savedId)
        }
    }

    fun updateSeasonRatingAndNotes(seasonId: Long, rating: Float?, review: String, notes: String) {
        viewModelScope.launch {
            repository.updateSeasonRatingAndNotes(seasonId, rating, review, notes)
        }
    }

    fun markAllSubjectLecturesStatus(subjectId: Long, newStatus: LectureStatus) {
        viewModelScope.launch {
            repository.markAllSubjectLecturesStatus(subjectId, newStatus)
        }
    }

    fun moveSeason(seasons: List<SeasonEntity>, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            repository.swapSeasonOrder(seasons, fromIndex, toIndex)
        }
    }

    fun deleteSeason(season: SeasonEntity) {
        viewModelScope.launch {
            repository.deleteSeason(season)
        }
    }

    fun deleteSeasonsByIds(ids: List<Long>) {
        viewModelScope.launch {
            repository.deleteSeasonsByIds(ids)
        }
    }

    fun moveSeasonsToSubject(seasonIds: List<Long>, targetSubjectId: Long) {
        viewModelScope.launch {
            repository.moveSeasonsToSubject(seasonIds, targetSubjectId)
        }
    }

    suspend fun getNextLectureNumber(seasonId: Long): Int =
        repository.getNextLectureNumber(seasonId)

    fun saveLecture(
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
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveLecture(
                id = id,
                subjectId = subjectId,
                seasonId = seasonId,
                number = number,
                title = title,
                durationMinutes = durationMinutes,
                overview = overview,
                instructorName = instructorName,
                assistantName = assistantName,
                thumbnailUri = thumbnailUri,
                rating = rating,
                notes = notes,
                attachmentNote = attachmentNote
            )
        }
    }

    fun updateLectureRatingAndNotes(lectureId: Long, rating: Float?, notes: String) {
        viewModelScope.launch {
            repository.updateLectureRatingAndNotes(lectureId, rating, notes)
        }
    }

    fun deleteLecture(lecture: LectureEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteLecture(lecture)
            onDeleted()
        }
    }

    fun deleteLecturesByIds(ids: List<Long>) {
        viewModelScope.launch {
            repository.deleteLecturesByIds(ids)
        }
    }

    fun moveLecturesToSeason(lectureIds: List<Long>, targetSubjectId: Long, targetSeasonId: Long) {
        viewModelScope.launch {
            repository.moveLecturesToSeason(lectureIds, targetSubjectId, targetSeasonId)
        }
    }

    fun changeLectureStatus(lectureId: Long, newStatus: LectureStatus) {
        viewModelScope.launch {
            repository.changeLectureStatus(lectureId, newStatus)
        }
    }

    fun moveLecture(lectures: List<LectureEntity>, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            repository.swapLectureOrder(lectures, fromIndex, toIndex)
        }
    }

    fun saveSourceLink(
        id: Long = 0L,
        subjectId: Long? = null,
        seasonId: Long? = null,
        lectureId: Long? = null,
        title: String,
        url: String,
        kind: String = "LINK"
    ) {
        viewModelScope.launch {
            repository.saveSourceLink(
                id = id,
                subjectId = subjectId,
                seasonId = seasonId,
                lectureId = lectureId,
                title = title,
                url = url,
                kind = kind
            )
        }
    }

    fun deleteSourceLink(link: SourceLinkEntity) {
        viewModelScope.launch {
            repository.deleteSourceLink(link)
        }
    }

    fun deleteSourceLinksByIds(ids: List<Long>) {
        viewModelScope.launch {
            repository.deleteSourceLinksByIds(ids)
        }
    }

    fun moveSourceLinks(linkIds: List<Long>, targetSubjectId: Long?, targetSeasonId: Long?, targetLectureId: Long?) {
        viewModelScope.launch {
            repository.moveSourceLinks(linkIds, targetSubjectId, targetSeasonId, targetLectureId)
        }
    }

    fun startStudySession(subjectId: Long, lectureId: Long? = null) {
        viewModelScope.launch {
            repository.startStudySession(subjectId, lectureId)
        }
    }

    fun stopActiveStudySession() {
        viewModelScope.launch {
            repository.stopActiveStudySession()
        }
    }

    class Factory(private val repository: StudyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudyTraktViewModel(repository) as T
        }
    }
}
