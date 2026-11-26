package com.studytrakt.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SubjectEntity
import com.studytrakt.app.data.SubjectWithLectures
import com.studytrakt.app.ui.components.ConfirmDeleteDialog
import com.studytrakt.app.ui.components.LectureEditorDialog
import com.studytrakt.app.ui.components.StatusBadge
import com.studytrakt.app.ui.components.StatusPickerBottomSheet
import com.studytrakt.app.ui.components.SubjectEditorDialog
import com.studytrakt.app.ui.components.TraktProgressBar
import com.studytrakt.app.ui.components.formatMinutes
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgElevated
import com.studytrakt.app.ui.theme.BgPrimary
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.StatusCompleted
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subjectWithLectures: SubjectWithLectures?,
    onBack: () -> Unit,
    onUpdateSubject: (SubjectEntity, name: String, desc: String, teacher: String, semester: String, color: Long) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
    getNextLectureNumber: suspend () -> Int,
    onSaveLecture: (id: Long, number: Int, title: String, durationMinutes: Int?) -> Unit,
    onDeleteLecture: (LectureEntity) -> Unit,
    onChangeLectureStatus: (Long, LectureStatus) -> Unit,
    onMoveLecture: (List<LectureEntity>, Int, Int) -> Unit
) {
    if (subjectWithLectures == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Subject not found", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    val subject = subjectWithLectures.subject
    val lectures = subjectWithLectures.lectures
    val posterColor = Color(subject.coverColorHex)
    val scope = rememberCoroutineScope()

    var showEditSubject by remember { mutableStateOf(false) }
    var showDeleteSubject by remember { mutableStateOf(false) }
    var showAddLecture by remember { mutableStateOf(false) }
    var suggestedNumber by remember { mutableIntStateOf(lectures.size + 1) }
    var editingLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var deletingLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var statusPickerLecture by remember { mutableStateOf<LectureEntity?>(null) }

    Scaffold(
        containerColor = BgPrimary,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = subject.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditSubject = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Subject")
                    }
                    IconButton(onClick = { showDeleteSubject = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Subject")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgPrimary,
                    titleContentColor = TextPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        suggestedNumber = getNextLectureNumber()
                        showAddLecture = true
                    }
                },
                containerColor = TraktRed,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Lecture")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SubjectHeaderBanner(
                    subjectWithLectures = subjectWithLectures,
                    posterColor = posterColor
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lectures (${lectures.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Tap status to update",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            if (lectures.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BgCard,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No lectures added yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Add episodes to track your progress through this subject.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = {
                                    scope.launch {
                                        suggestedNumber = getNextLectureNumber()
                                        showAddLecture = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TraktRed)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Lecture")
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(lectures, key = { _, item -> item.id }) { index, lecture ->
                    LectureEpisodeCard(
                        lecture = lecture,
                        canMoveUp = index > 0,
                        canMoveDown = index < lectures.lastIndex,
                        onOpenStatusPicker = { statusPickerLecture = lecture },
                        onToggleCompleteQuick = {
                            val next = if (lecture.status == LectureStatus.COMPLETED) {
                                LectureStatus.REWATCH
                            } else {
                                LectureStatus.COMPLETED
                            }
                            onChangeLectureStatus(lecture.id, next)
                        },
                        onEdit = { editingLecture = lecture },
                        onDelete = { deletingLecture = lecture },
                        onMoveUp = { onMoveLecture(lectures, index, index - 1) },
                        onMoveDown = { onMoveLecture(lectures, index, index + 1) }
                    )
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showEditSubject) {
        SubjectEditorDialog(
            initialSubject = subject,
            onDismiss = { showEditSubject = false },
            onSave = { name, desc, teacher, semester, color ->
                onUpdateSubject(subject, name, desc, teacher, semester, color)
                showEditSubject = false
            }
        )
    }

    if (showDeleteSubject) {
        ConfirmDeleteDialog(
            title = "Delete Subject",
            message = "Delete \"${subject.name}\" and all its lectures and history? This cannot be undone.",
            onDismiss = { showDeleteSubject = false },
            onConfirm = {
                showDeleteSubject = false
                onDeleteSubject(subject)
            }
        )
    }

    if (showAddLecture) {
        LectureEditorDialog(
            suggestedNumber = suggestedNumber,
            onDismiss = { showAddLecture = false },
            onSave = { num, title, duration ->
                onSaveLecture(0L, num, title, duration)
                showAddLecture = false
            }
        )
    }

    editingLecture?.let { lec ->
        LectureEditorDialog(
            initialLecture = lec,
            onDismiss = { editingLecture = null },
            onSave = { num, title, duration ->
                onSaveLecture(lec.id, num, title, duration)
                editingLecture = null
            }
        )
    }

    deletingLecture?.let { lec ->
        ConfirmDeleteDialog(
            title = "Delete Lecture",
            message = "Delete \"E${lec.number.toString().padStart(2, '0')} · ${lec.title}\"?",
            onDismiss = { deletingLecture = null },
            onConfirm = {
                onDeleteLecture(lec)
                deletingLecture = null
            }
        )
    }

    statusPickerLecture?.let { lec ->
        StatusPickerBottomSheet(
            lecture = lec,
            onDismiss = { statusPickerLecture = null },
            onSelectStatus = { newStatus ->
                onChangeLectureStatus(lec.id, newStatus)
            }
        )
    }
}

@Composable
private fun SubjectHeaderBanner(
    subjectWithLectures: SubjectWithLectures,
    posterColor: Color
) {
    val subject = subjectWithLectures.subject
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(posterColor.copy(alpha = 0.85f))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (subject.semester.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = subject.semester,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    if (subject.teacherName.isNotBlank()) {
                        Text(
                            text = "Instructor: ${subject.teacherName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (subject.description.isNotBlank()) {
                    Text(
                        text = subject.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${subjectWithLectures.completedLectures} / ${subjectWithLectures.totalLectures} Completed",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${subjectWithLectures.completionPercent}%",
                        style = MaterialTheme.typography.titleLarge,
                        color = posterColor
                    )
                }
                TraktProgressBar(
                    progress = subjectWithLectures.completionFraction,
                    color = posterColor
                )
            }
        }
    }
}

@Composable
private fun LectureEpisodeCard(
    lecture: LectureEntity,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onOpenStatusPicker: () -> Unit,
    onToggleCompleteQuick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isCompleted = lecture.status == LectureStatus.COMPLETED

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenStatusPicker)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleCompleteQuick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = "Toggle completion",
                    tint = if (isCompleted) StatusCompleted else TextMuted
                )
            }
            Spacer(Modifier.width(6.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BgElevated
                    ) {
                        Text(
                            text = "E${lecture.number.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    lecture.durationMinutes?.let { mins ->
                        Text(
                            text = formatMinutes(mins),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
                Text(
                    text = lecture.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                StatusBadge(status = lecture.status)
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Lecture options",
                        tint = TextSecondary
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Change Status") },
                        onClick = {
                            menuExpanded = false
                            onOpenStatusPicker()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit Lecture") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    if (canMoveUp) {
                        DropdownMenuItem(
                            text = { Text("Move Up") },
                            leadingIcon = { Icon(Icons.Default.ArrowUpward, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onMoveUp()
                            }
                        )
                    }
                    if (canMoveDown) {
                        DropdownMenuItem(
                            text = { Text("Move Down") },
                            leadingIcon = { Icon(Icons.Default.ArrowDownward, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onMoveDown()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Delete", color = TraktRed) },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = TraktRed) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
