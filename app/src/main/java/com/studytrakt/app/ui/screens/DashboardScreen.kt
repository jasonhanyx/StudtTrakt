package com.studytrakt.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.StudyHistoryEntity
import com.studytrakt.app.data.StudySessionEntity
import com.studytrakt.app.data.SubjectWithLectures
import com.studytrakt.app.ui.ContinueStudyingItem
import com.studytrakt.app.ui.DashboardState
import com.studytrakt.app.ui.components.ActiveStudySessionBanner
import com.studytrakt.app.ui.components.StatusBadge
import com.studytrakt.app.ui.components.StatusPickerBottomSheet
import com.studytrakt.app.ui.components.SubjectEditorDialog
import com.studytrakt.app.ui.components.TraktAsyncImage
import com.studytrakt.app.ui.components.TraktProgressBar
import com.studytrakt.app.ui.components.formatTimestamp
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgElevated
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed

@Composable
fun DashboardScreen(
    state: DashboardState,
    activeSession: StudySessionEntity?,
    onStopSession: () -> Unit,
    onOpenSubject: (Long) -> Unit,
    onOpenEpisode: (Long) -> Unit,
    onAddSubject: (
        name: String,
        desc: String,
        teacher: String,
        assistant: String,
        department: String,
        semester: String,
        colorHex: Long,
        posterUri: String?,
        backdropUri: String?
    ) -> Unit,
    onChangeLectureStatus: (Long, LectureStatus) -> Unit
) {
    var showAddSubject by remember { mutableStateOf(false) }
    var statusPickerLecture by remember { mutableStateOf<LectureEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "StudyTrakt",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Subjects as series · Lectures as episodes",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Button(
                    onClick = { showAddSubject = true },
                    colors = ButtonDefaults.buttonColors(containerColor = TraktRed),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Subject")
                }
            }
        }

        if (activeSession != null) {
            item {
                ActiveStudySessionBanner(
                    session = activeSession,
                    onStop = onStopSession
                )
            }
        }

        item {
            OverallProgressCard(state = state)
        }

        if (state.continueStudying.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Continue Studying",
                        style = MaterialTheme.typography.titleLarge
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.continueStudying, key = { "${it.subject.id}_${it.lecture.id}" }) { item ->
                            ContinueStudyingCard(
                                item = item,
                                onOpenEpisode = { onOpenEpisode(item.lecture.id) },
                                onChangeStatus = { statusPickerLecture = item.lecture }
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Your Subjects (${state.subjects.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (state.subjects.isEmpty()) {
            item {
                EmptySubjectsCard(onAddSubject = { showAddSubject = true })
            }
        } else {
            val rows = state.subjects.chunked(2)
            items(rows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { swl ->
                        SubjectPosterCard(
                            item = swl,
                            onClick = { onOpenSubject(swl.subject.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (state.recentHistory.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Recently Studied",
                        style = MaterialTheme.typography.titleLarge
                    )
                    state.recentHistory.forEach { event ->
                        RecentActivityRow(
                            event = event,
                            onClick = { onOpenEpisode(event.lectureId) }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }

    if (showAddSubject) {
        SubjectEditorDialog(
            onDismiss = { showAddSubject = false },
            onSave = { name, desc, teacher, assistant, department, semester, color, posterUri, backdropUri ->
                onAddSubject(name, desc, teacher, assistant, department, semester, color, posterUri, backdropUri)
                showAddSubject = false
            }
        )
    }

    statusPickerLecture?.let { lecture ->
        StatusPickerBottomSheet(
            lecture = lecture,
            onDismiss = { statusPickerLecture = null },
            onSelectStatus = { newStatus ->
                onChangeLectureStatus(lecture.id, newStatus)
            }
        )
    }
}

@Composable
private fun OverallProgressCard(state: DashboardState) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Overall Study Progress",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${state.completedLectures} of ${state.totalLectures} lectures completed",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = "${state.overallPercent}%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TraktRed
                )
            }
            val fraction = if (state.totalLectures == 0) 0f else state.completedLectures.toFloat() / state.totalLectures
            TraktProgressBar(progress = fraction, color = TraktRed)
        }
    }
}

@Composable
private fun ContinueStudyingCard(
    item: ContinueStudyingItem,
    onOpenEpisode: () -> Unit,
    onChangeStatus: () -> Unit
) {
    val accent = Color(item.subject.coverColorHex)
    Surface(
        onClick = onOpenEpisode,
        shape = RoundedCornerShape(14.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.width(248.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent)
                )
                Text(
                    text = item.subject.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "E${item.lecture.number.toString().padStart(2, '0')} · ${item.lecture.title}",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = item.lecture.status)
                FilledTonalButton(
                    onClick = onChangeStatus,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Update", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun SubjectPosterCard(
    item: SubjectWithLectures,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val posterColor = Color(item.subject.coverColorHex)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                TraktAsyncImage(
                    imageUri = item.subject.posterUri,
                    fallbackColor = posterColor,
                    contentDescription = item.subject.name,
                    targetWidthPx = 400,
                    targetHeightPx = 300,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.65f))
                            )
                        )
                        .padding(10.dp)
                ) {
                    if (item.subject.semester.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.45f),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Text(
                                text = item.subject.semester,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    item.subject.rating?.let { rating ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.5f),
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "$rating",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        Text(
                            text = "${item.completionPercent}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.seasons.size}S · ${item.completedLectures}/${item.totalLectures} eps",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                TraktProgressBar(
                    progress = item.completionFraction,
                    color = posterColor
                )
            }
        }
    }
}

@Composable
private fun RecentActivityRow(
    event: StudyHistoryEntity,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "E${event.lectureNumber.toString().padStart(2, '0')} · ${event.lectureTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${event.subjectName} · ${formatTimestamp(event.timestamp)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusBadge(status = event.newStatus)
        }
    }
}

@Composable
private fun EmptySubjectsCard(onAddSubject: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = TraktRed,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "No subjects yet",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Add your first university subject to start tracking seasons and episodes.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAddSubject,
                colors = ButtonDefaults.buttonColors(containerColor = TraktRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add First Subject")
            }
        }
    }
}
