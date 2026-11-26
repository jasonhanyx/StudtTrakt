package com.studytrakt.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.studytrakt.app.data.EpisodeDetailsData
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SourceLinkEntity
import com.studytrakt.app.data.StudyHistoryEntity
import com.studytrakt.app.data.StudySessionEntity
import com.studytrakt.app.ui.components.ActiveStudySessionBanner
import com.studytrakt.app.ui.components.ConfirmDeleteDialog
import com.studytrakt.app.ui.components.GlassActionButton
import com.studytrakt.app.ui.components.LectureEditorDialog
import com.studytrakt.app.ui.components.RatingAndNotesDialog
import com.studytrakt.app.ui.components.RatingPill
import com.studytrakt.app.ui.components.SourceLinkEditorDialog
import com.studytrakt.app.ui.components.StatusBadge
import com.studytrakt.app.ui.components.TraktAsyncImage
import com.studytrakt.app.ui.components.formatMinutes
import com.studytrakt.app.ui.components.formatTimestamp
import com.studytrakt.app.ui.components.openExternalUrl
import com.studytrakt.app.ui.components.sourceKindIcon
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgPrimary
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed
import com.studytrakt.app.ui.theme.accentColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EpisodeDetailScreen(
    data: EpisodeDetailsData?,
    activeSession: StudySessionEntity?,
    onBack: () -> Unit,
    onStartSession: (subjectId: Long, lectureId: Long) -> Unit,
    onStopSession: () -> Unit,
    onChangeStatus: (Long, LectureStatus) -> Unit,
    onUpdateLecture: (
        LectureEntity,
        number: Int,
        title: String,
        duration: Int?,
        overview: String,
        instructor: String,
        assistant: String,
        thumbnailUri: String?,
        attachmentNote: String
    ) -> Unit,
    onUpdateRatingAndNotes: (Long, Float?, String) -> Unit,
    onDeleteLecture: (LectureEntity) -> Unit,
    onSaveLink: (id: Long, title: String, url: String, kind: String) -> Unit,
    onDeleteLink: (SourceLinkEntity) -> Unit
) {
    if (data == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Episode not found", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    val context = LocalContext.current
    val lecture = data.lecture
    val subject = data.subject
    val season = data.season
    val accent = Color(subject.coverColorHex)

    var showEditLecture by remember { mutableStateOf(false) }
    var showDeleteLecture by remember { mutableStateOf(false) }
    var showRatingNotes by remember { mutableStateOf(false) }
    var showAddLink by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<SourceLinkEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val heroBackdrop = rememberLayerBackdrop()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(heroBackdrop)
                ) {
                    TraktAsyncImage(
                        imageUri = lecture.thumbnailUri ?: subject.backdropUri ?: subject.posterUri,
                        fallbackColor = accent,
                        contentDescription = lecture.title,
                        targetWidthPx = 1000,
                        targetHeightPx = 600,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    BgPrimary
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassActionButton(
                        backdrop = heroBackdrop,
                        onClick = onBack,
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassActionButton(
                            backdrop = heroBackdrop,
                            onClick = { showEditLecture = true },
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Episode", tint = Color.White)
                            }
                        }
                        GlassActionButton(
                            backdrop = heroBackdrop,
                            onClick = { showDeleteLecture = true },
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Episode", tint = Color.White)
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val seasonPrefix = season?.let { "S${it.number.toString().padStart(2, '0')} · " } ?: ""
                    Text(
                        text = "${subject.name} · ${seasonPrefix}E${lecture.number.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Text(
                        text = lecture.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (activeSession != null) {
            item {
                ActiveStudySessionBanner(
                    session = activeSession,
                    onStop = onStopSession,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(status = lecture.status)
                    lecture.durationMinutes?.let { mins ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Text(
                                text = formatMinutes(mins),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Box(modifier = Modifier.clickable { showRatingNotes = true }) {
                        RatingPill(rating = lecture.rating)
                    }
                }

                val instructor = lecture.instructorName.ifBlank { subject.teacherName }
                val assistant = lecture.assistantName.ifBlank { subject.assistantName }
                val staff = listOfNotNull(
                    instructor.takeIf { it.isNotBlank() }?.let { "Dr. $it" },
                    assistant.takeIf { it.isNotBlank() }?.let { "TA: $it" }
                ).joinToString(" · ")
                if (staff.isNotBlank()) {
                    Text(text = staff, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onStartSession(subject.id, lecture.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = TraktRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Start Study Timer")
                    }
                    OutlinedButton(
                        onClick = { showRatingNotes = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Rate / Notes")
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Quick Tracking Status", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LectureStatus.entries.forEach { status ->
                        val isCurrent = lecture.status == status
                        val statusColor = status.accentColor()
                        FilterChip(
                            selected = isCurrent,
                            onClick = { onChangeStatus(lecture.id, status) },
                            label = { Text(status.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = statusColor.copy(alpha = 0.25f),
                                selectedLabelColor = statusColor
                            )
                        )
                    }
                }
            }
        }

        if (lecture.overview.isNotBlank() || lecture.notes.isNotBlank() || lecture.attachmentNote.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (lecture.overview.isNotBlank()) {
                            Text("Overview", style = MaterialTheme.typography.titleMedium)
                            Text(lecture.overview, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        if (lecture.notes.isNotBlank()) {
                            Text("Personal Notes", style = MaterialTheme.typography.titleMedium)
                            Text(lecture.notes, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        if (lecture.attachmentNote.isNotBlank()) {
                            Text("Attachment", style = MaterialTheme.typography.titleMedium)
                            Text(lecture.attachmentNote, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Source Links (${data.links.size})", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { showAddLink = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Source", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (data.links.isEmpty()) {
                    Text(
                        text = "Add YouTube videos, PDF slides, or lecture recordings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        }

        items(data.links, key = { it.id }) { link ->
            Surface(
                onClick = { openExternalUrl(context, link.url) },
                shape = RoundedCornerShape(12.dp),
                color = BgCard,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(sourceKindIcon(link.kind), contentDescription = null, tint = TraktRed)
                        Column {
                            Text(link.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = link.url,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { editingLink = link }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit link", tint = TextSecondary)
                        }
                        IconButton(onClick = { onDeleteLink(link) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete link", tint = TraktRed)
                        }
                        IconButton(onClick = { openExternalUrl(context, link.url) }) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open link", tint = TextSecondary)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Episode Activity History (${data.history.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (data.history.isEmpty()) {
            item {
                Text(
                    text = "No activity logged for this episode yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(data.history, key = { it.id }) { event ->
                EpisodeHistoryRow(
                    event = event,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    if (showEditLecture) {
        LectureEditorDialog(
            initialLecture = lecture,
            onDismiss = { showEditLecture = false },
            onSave = { num, title, dur, overview, inst, asst, thumb, attach ->
                onUpdateLecture(lecture, num, title, dur, overview, inst, asst, thumb, attach)
                showEditLecture = false
            }
        )
    }

    if (showRatingNotes) {
        RatingAndNotesDialog(
            title = "Episode Rating & Notes",
            initialRating = lecture.rating,
            initialNotes = lecture.notes,
            onDismiss = { showRatingNotes = false },
            onSave = { r, n ->
                onUpdateRatingAndNotes(lecture.id, r, n)
                showRatingNotes = false
            }
        )
    }

    if (showDeleteLecture) {
        ConfirmDeleteDialog(
            title = "Delete Episode",
            message = "Delete \"E${lecture.number.toString().padStart(2, '0')} · ${lecture.title}\"?",
            onDismiss = { showDeleteLecture = false },
            onConfirm = {
                showDeleteLecture = false
                onDeleteLecture(lecture)
            }
        )
    }

    if (showAddLink) {
        SourceLinkEditorDialog(
            onDismiss = { showAddLink = false },
            onSave = { title, url, kind ->
                onSaveLink(0L, title, url, kind)
                showAddLink = false
            }
        )
    }

    editingLink?.let { link ->
        SourceLinkEditorDialog(
            initialLink = link,
            onDismiss = { editingLink = null },
            onSave = { title, url, kind ->
                onSaveLink(link.id, title, url, kind)
                editingLink = null
            }
        )
    }
}

@Composable
private fun EpisodeHistoryRow(
    event: StudyHistoryEntity,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = formatTimestamp(event.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                event.previousStatus?.let { prev ->
                    Text(
                        text = "${prev.label} -> ${event.newStatus.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }
            }
            StatusBadge(status = event.newStatus)
        }
    }
}
