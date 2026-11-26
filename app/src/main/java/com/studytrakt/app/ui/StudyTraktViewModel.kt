package com.studytrakt.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.StudyHistoryEntity
import com.studytrakt.app.data.StudyRepository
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
    val totalLectures: Int = 0,
    val completedLectures: Int = 0,
    val overallPercent: Int = 0,
    val completedStudyMinutes: Int = 0,
    val weeklyActivity: List<DayActivity> = emptyList(),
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
        }.take(4)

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
        repository.history
    ) { subjects, history ->
        val totalSubjects = subjects.size
        val totalLectures = subjects.sumOf { it.totalLectures }
        val completedLectures = subjects.sumOf { it.completedLectures }
        val overallPercent = if (totalLectures == 0) 0 else (completedLectures * 100) / totalLectures
        val completedMinutes = subjects.flatMap { it.lectures }
            .filter { it.status == LectureStatus.COMPLETED }
            .sumOf { it.durationMinutes ?: 0 }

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

        StatisticsState(
            totalSubjects = totalSubjects,
            totalLectures = totalLectures,
            completedLectures = completedLectures,
            overallPercent = overallPercent,
            completedStudyMinutes = completedMinutes,
            weeklyActivity = weekly,
            subjectProgress = subjects
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatisticsState())

    fun observeSubject(subjectId: Long): Flow<SubjectWithLectures?> =
        repository.observeSubject(subjectId)

    fun setHistoryFilter(status: LectureStatus?) {
        _historyFilter.value = status
    }

    fun saveSubject(
        id: Long = 0L,
        name: String,
        description: String,
        teacherName: String,
        semester: String,
        coverColorHex: Long,
        onSaved: (Long) -> Unit = {}
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val savedId = repository.saveSubject(
                id = id,
                name = name,
                description = description,
                teacherName = teacherName,
                semester = semester,
                coverColorHex = coverColorHex
            )
            onSaved(savedId)
        }
    }

    fun deleteSubject(subject: SubjectEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
            onDeleted()
        }
    }

    fun saveLecture(
        id: Long = 0L,
        subjectId: Long,
        number: Int,
        title: String,
        durationMinutes: Int?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveLecture(
                id = id,
                subjectId = subjectId,
                number = number,
                title = title,
                durationMinutes = durationMinutes
            )
        }
    }

    fun deleteLecture(lecture: LectureEntity) {
        viewModelScope.launch {
            repository.deleteLecture(lecture)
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

    suspend fun getNextLectureNumber(subjectId: Long): Int =
        repository.getNextLectureNumber(subjectId)

    class Factory(private val repository: StudyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudyTraktViewModel(repository) as T
        }
    }
}
