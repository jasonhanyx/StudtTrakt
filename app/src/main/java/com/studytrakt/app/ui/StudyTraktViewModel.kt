package com.studytrakt.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studytrakt.app.data.EpisodeDetailsData
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SeasonEntity
import com.studytrakt.app.data.SourceLinkEntity
import com.studytrakt.app.data.StudyHistoryEntity
import com.studytrakt.app.data.StudyRepository
import com.studytrakt.app.data.StudySessionEntity
import com.studytrakt.app.data.SubjectEntity
import com.studytrakt.app.data.SubjectWithLectures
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
    val totalLectures: Int = 0,
    val watchedCount: Int = 0,
    val studiedCount: Int = 0,
    val completedCount: Int = 0,
    val rewatchCount: Int = 0,
    val overallPercent: Int = 0,
    val totalStudySeconds: Long = 0L,
    val weeklyActivity: List<DayActivity> = emptyList(),
    val monthlyActivityCount: Int = 0,
    val subjectProgress: List<SubjectWithLectures> = emptyList()
)

data class DashboardState(
    val subjects: List<SubjectWithLectures> = emptyList(),
    val totalLectures: Int = 0,
    val completedLectures: Int = 0,
    val overallPercent: Int = 0,
    val continueStudying: List<ContinueStudyingItem> = emptyList(),
    val recentHistory: List<StudyHistoryEntity> = emptyList()
)

class StudyTraktViewModel(private val repository: StudyRepository) : ViewModel() {

    val activeSession: StateFlow<StudySessionEntity?> = repository.activeSession
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dashboardState: StateFlow<DashboardState> = combine(
        repository.subjectsWithLectures,
        repository.history
    ) { subjects, history ->
        val totalLectures = subjects.sumOf { it.totalLectures }
        val completedLectures = subjects.sumOf { it.completedLectures }
        val overallPercent = if (totalLectures == 0) 0 else (completedLectures * 100) / totalLectures

        val continueItems = subjects.mapNotNull { swl ->
            val sorted = swl.lectures.sortedWith(compareBy<LectureEntity> { it.sortOrder }.thenBy { it.number })
            val candidate = sorted.firstOrNull { it.status == LectureStatus.REWATCH }
                ?: sorted.firstOrNull { it.status == LectureStatus.STUDIED }
                ?: sorted.firstOrNull { it.status == LectureStatus.WATCHED }
                ?: sorted.firstOrNull { it.status == LectureStatus.PLAN_TO_STUDY }
            candidate?.let { ContinueStudyingItem(swl.subject, it) }
        }.take(6)

        DashboardState(
            subjects = subjects,
            totalLectures = totalLectures,
            completedLectures = completedLectures,
            overallPercent = overallPercent,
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
        if (filter == null) history else history.filter { it.newStatus == filter }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statisticsState: StateFlow<StatisticsState> = combine(
        repository.subjectsWithLectures,
        repository.history,
        repository.studySessions
    ) { subjects, history, sessions ->
        val totalSubjects = subjects.size
        val totalSeasons = subjects.sumOf { it.seasons.size }
        val allLectures = subjects.flatMap { it.lectures }
        val totalLectures = allLectures.size
        val watchedCount = allLectures.count { it.status == LectureStatus.WATCHED }
        val studiedCount = allLectures.count { it.status == LectureStatus.STUDIED }
        val completedCount = allLectures.count { it.status == LectureStatus.COMPLETED }
        val rewatchCount = allLectures.count { it.status == LectureStatus.REWATCH }
        val overallPercent = if (totalLectures == 0) 0 else (completedCount * 100) / totalLectures

        // Study time strictly from actual recorded study sessions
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
            totalLectures = totalLectures,
            watchedCount = watchedCount,
            studiedCount = studiedCount,
            completedCount = completedCount,
            rewatchCount = rewatchCount,
            overallPercent = overallPercent,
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

    fun saveSubject(
        id: Long = 0L,
        name: String,
        description: String,
        teacherName: String,
        assistantName: String = "",
        department: String = "",
        semester: String,
        coverColorHex: Long,
        posterUri: String? = null,
        backdropUri: String? = null,
        rating: Float? = null,
        notes: String = "",
        onSaved: (Long) -> Unit = {}
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val savedId = repository.saveSubject(
                id = id,
                name = name,
                description = description,
                teacherName = teacherName,
                assistantName = assistantName,
                department = department,
                semester = semester,
                coverColorHex = coverColorHex,
                posterUri = posterUri,
                backdropUri = backdropUri,
                rating = rating,
                notes = notes
            )
            onSaved(savedId)
        }
    }

    fun updateSubjectRatingAndNotes(subjectId: Long, rating: Float?, notes: String) {
        viewModelScope.launch {
            repository.updateSubjectRatingAndNotes(subjectId, rating, notes)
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

    fun deleteSubject(subject: SubjectEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
            onDeleted()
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
