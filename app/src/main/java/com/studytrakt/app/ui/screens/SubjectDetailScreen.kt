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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SeasonEntity
import com.studytrakt.app.data.SeasonWithLectures
import com.studytrakt.app.data.SourceLinkEntity
import com.studytrakt.app.data.StudySessionEntity
import com.studytrakt.app.data.SubjectEntity
import com.studytrakt.app.data.SubjectWithLectures
import com.studytrakt.app.ui.components.ActiveStudySessionBanner
import com.studytrakt.app.ui.components.ConfirmDeleteDialog
import com.studytrakt.app.ui.components.GlassActionButton
import com.studytrakt.app.ui.components.RatingAndNotesDialog
import com.studytrakt.app.ui.components.SeasonEditorDialog
import com.studytrakt.app.ui.components.SourceLinkEditorDialog
import com.studytrakt.app.ui.components.SubjectEditorDialog
import com.studytrakt.app.ui.components.TraktAsyncImage
import com.studytrakt.app.ui.components.TraktProgressBar
import com.studytrakt.app.ui.components.openExternalUrl
import com.studytrakt.app.ui.components.sourceKindIcon
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgElevated
import com.studytrakt.app.ui.theme.BgPrimary
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed
import kotlinx.coroutines.launch

private val TraktActionPurple = Color(0xFF7C4DFF)

@Composable
fun SubjectDetailScreen(
    subjectWithLectures: SubjectWithLectures?,
    activeSession: StudySessionEntity?,
    onBack: () -> Unit,
    onOpenSeason: (Long, Long) -> Unit,
    onStartSession: (Long) -> Unit,
    onStopSession: () -> Unit,
    onMarkAllStatus: (Long, LectureStatus) -> Unit,
    onUpdateSubject: (
        SubjectEntity,
        name: String,
        desc: String,
        teacher: String,
        assistant: String,
        department: String,
        semester: String,
        color: Long,
        posterUri: String?,
        backdropUri: String?
    ) -> Unit,
    onUpdateSubjectRatingAndNotes: (Long, Float?, String) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
    getNextSeasonNumber: suspend () -> Int,
    onSaveSeason: (id: Long, number: Int, title: String, desc: String, posterUri: String?) -> Unit,
    onDeleteSeason: (SeasonEntity) -> Unit,
    onSaveSourceLink: (id: Long, title: String, url: String, kind: String) -> Unit,
    onDeleteSourceLink: (SourceLinkEntity) -> Unit
) {
    if (subjectWithLectures == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Subject not found", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val subject = subjectWithLectures.subject
    val seasonsWithLectures = subjectWithLectures.orderedSeasons
    val posterColor = Color(subject.coverColorHex)

    var showEditSubject by remember { mutableStateOf(false) }
    var showDeleteSubject by remember { mutableStateOf(false) }
    var showRatingNotes by remember { mutableStateOf(false) }
    var showInfoExpanded by remember { mutableStateOf(false) }
    var topMenuExpanded by remember { mutableStateOf(false) }
    var actionMoreExpanded by remember { mutableStateOf(false) }

    var showAddSeason by remember { mutableStateOf(false) }
    var suggestedSeasonNumber by remember { mutableIntStateOf(seasonsWithLectures.size + 1) }
    var editingSeason by remember { mutableStateOf<SeasonEntity?>(null) }
    var deletingSeason by remember { mutableStateOf<SeasonEntity?>(null) }

    var showAddLink by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<SourceLinkEntity?>(null) }

    val statusPillLabel = when {
        subjectWithLectures.totalLectures > 0 &&
            subjectWithLectures.completedLectures == subjectWithLectures.totalLectures -> "COMPLETED"
        subjectWithLectures.completedLectures > 0 -> "IN PROGRESS"
        else -> "PLAN TO STUDY"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Cinematic Backdrop + Centered Poster + Metadata + Trakt Action Bar + Stars
        item {
            val heroBackdrop = rememberLayerBackdrop()
            Box(modifier = Modifier.fillMaxWidth()) {
                // Upper cinematic backdrop
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .layerBackdrop(heroBackdrop)
                ) {
                    TraktAsyncImage(
                        imageUri = subject.backdropUri ?: subject.posterUri,
                        fallbackColor = posterColor,
                        contentDescription = null,
                        targetWidthPx = 1000,
                        targetHeightPx = 700,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.45f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        BgPrimary.copy(alpha = 0.55f),
                                        Color.Transparent,
                                        BgPrimary
                                    )
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                        Box {
                            GlassActionButton(
                                backdrop = heroBackdrop,
                                onClick = { topMenuExpanded = true },
                                shape = CircleShape,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.White)
                                }
                            }
                            DropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                                DropdownMenuItem(
                                    text = { Text("Edit Subject") },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                    onClick = { topMenuExpanded = false; showEditSubject = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("Start Study Timer") },
                                    leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                                    onClick = { topMenuExpanded = false; onStartSession(subject.id) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Subject", color = TraktRed) },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = TraktRed) },
                                    onClick = { topMenuExpanded = false; showDeleteSubject = true }
                                )
                            }
                        }
                    }

                    // Centered tall Trakt-style poster with overlapping status pill
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            shadowElevation = 16.dp,
                            modifier = Modifier
                                .padding(bottom = 14.dp)
                                .size(width = 196.dp, height = 286.dp)
                        ) {
                            TraktAsyncImage(
                                imageUri = subject.posterUri,
                                fallbackColor = posterColor,
                                contentDescription = subject.name,
                                targetWidthPx = 600,
                                targetHeightPx = 880,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = null,
                                    tint = Color(0xFF151722),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = statusPillLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF151722)
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Subject Name
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    // Doctor & Teaching Assistant
                    val staffText = buildString {
                        if (subject.teacherName.isNotBlank()) append("Dr. ${subject.teacherName}")
                        if (subject.assistantName.isNotBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append("TA: ${subject.assistantName}")
                        }
                    }
                    if (staffText.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = staffText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }

                    // Compact metadata line with (i) icon
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickable { showInfoExpanded = !showInfoExpanded }
                            .padding(horizontal = 20.dp)
                    ) {
                        val meta = listOfNotNull(
                            subject.semester.takeIf { it.isNotBlank() },
                            "${subjectWithLectures.totalLectures} eps.",
                            subject.department.takeIf { it.isNotBlank() }
                        ).joinToString(" · ")
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Subject info",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = statusPillLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextSecondary
                    )

                    // Compact progress & rating summary row (mirrors Trakt metrics row)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = TraktActionPurple, modifier = Modifier.size(15.dp))
                            Text("${subjectWithLectures.completionPercent}%", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                        Text(
                            text = "${subjectWithLectures.completedLectures}/${subjectWithLectures.totalLectures} Done",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = subject.rating?.let { "★ $it/10" } ?: "Unrated",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFBBF24)
                        )
                    }

                    // Trakt Action Pill Bar
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = Color(0xFF181B26),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Mark as Completed primary purple pill
                            Surface(
                                onClick = { onMarkAllStatus(subject.id, LectureStatus.COMPLETED) },
                                shape = RoundedCornerShape(24.dp),
                                color = TraktActionPurple,
                                modifier = Modifier.weight(1.3f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = "Mark as Completed",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            // Add to Plan to Study
                            IconButton(
                                onClick = { onMarkAllStatus(subject.id, LectureStatus.PLAN_TO_STUDY) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkBorder,
                                    contentDescription = "Plan to Study",
                                    tint = TextPrimary
                                )
                            }

                            // Open first useful source or add link
                            IconButton(
                                onClick = {
                                    val firstLink = subjectWithLectures.links.firstOrNull()
                                    if (firstLink != null) {
                                        openExternalUrl(context, firstLink.url)
                                    } else {
                                        showAddLink = true
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Open Source",
                                    tint = TextPrimary
                                )
                            }

                            // More actions
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                IconButton(onClick = { actionMoreExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreHoriz,
                                        contentDescription = "More Actions",
                                        tint = TextPrimary
                                    )
                                }
                                DropdownMenu(
                                    expanded = actionMoreExpanded,
                                    onDismissRequest = { actionMoreExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Start Study Timer") },
                                        onClick = { actionMoreExpanded = false; onStartSession(subject.id) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Edit Subject") },
                                        onClick = { actionMoreExpanded = false; showEditSubject = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Rate & Notes") },
                                        onClick = { actionMoreExpanded = false; showRatingNotes = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Add Resource Link") },
                                        onClick = { actionMoreExpanded = false; showAddLink = true }
                                    )
                                }
                            }
                        }
                    }

                    // 5-Star Personal Rating Row
                    Spacer(Modifier.height(14.dp))
                    val currentStars = ((subject.rating ?: 0f) / 2f).toInt().coerceIn(0, 5)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (star in 1..5) {
                            val filled = star <= currentStars
                            Icon(
                                imageVector = if (filled) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = "Rate $star stars",
                                tint = if (filled) Color(0xFFFBBF24) else TextPrimary,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clickable {
                                        val newRating = if (filled && star == currentStars) null else (star * 2).toFloat()
                                        onUpdateSubjectRatingAndNotes(subject.id, newRating, subject.notes)
                                    }
                            )
                        }
                        IconButton(onClick = { showRatingNotes = true }, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = "Rating and Notes",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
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

        // Subject Progress & Description (expandable or visible)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TraktProgressBar(
                    progress = subjectWithLectures.completionFraction,
                    color = posterColor
                )
                if (subject.description.isNotBlank() && (showInfoExpanded || subject.description.length <= 180)) {
                    Text(
                        text = subject.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                if (subject.notes.isNotBlank()) {
                    Text(
                        text = "Notes: ${subject.notes}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        }

        // 2. Horizontal Subject Seasons Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Seasons", style = MaterialTheme.typography.titleLarge)
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                suggestedSeasonNumber = getNextSeasonNumber()
                                showAddSeason = true
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Season", style = MaterialTheme.typography.labelSmall)
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(seasonsWithLectures, key = { it.season.id }) { swl ->
                        SubjectSeasonPosterCard(
                            seasonData = swl,
                            fallbackPosterUri = subject.posterUri,
                            fallbackColor = posterColor,
                            onClick = { onOpenSeason(subject.id, swl.season.id) },
                            onEdit = { editingSeason = swl.season },
                            onDelete = { deletingSeason = swl.season }
                        )
                    }
                }
            }
        }

        // 3. Useful Subject Resources & Links
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Resources & Links", style = MaterialTheme.typography.titleLarge)
                    OutlinedButton(
                        onClick = { showAddLink = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Link", style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (subjectWithLectures.links.isEmpty()) {
                    Text(
                        text = "No resources added yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                } else {
                    subjectWithLectures.links.forEach { link ->
                        Surface(
                            onClick = { openExternalUrl(context, link.url) },
                            shape = RoundedCornerShape(12.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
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
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary)
                                    }
                                    IconButton(onClick = { onDeleteSourceLink(link) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TraktRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditSubject) {
        SubjectEditorDialog(
            initialSubject = subject,
            onDismiss = { showEditSubject = false },
            onSave = { name, desc, teacher, assistant, dept, semester, color, poster, backdrop ->
                onUpdateSubject(subject, name, desc, teacher, assistant, dept, semester, color, poster, backdrop)
                showEditSubject = false
            }
        )
    }

    if (showRatingNotes) {
        RatingAndNotesDialog(
            title = "Subject Rating & Notes",
            initialRating = subject.rating,
            initialNotes = subject.notes,
            onDismiss = { showRatingNotes = false },
            onSave = { r, n ->
                onUpdateSubjectRatingAndNotes(subject.id, r, n)
                showRatingNotes = false
            }
        )
    }

    if (showDeleteSubject) {
        ConfirmDeleteDialog(
            title = "Delete Subject",
            message = "Delete \"${subject.name}\" and all its seasons, episodes, and history?",
            onDismiss = { showDeleteSubject = false },
            onConfirm = {
                showDeleteSubject = false
                onDeleteSubject(subject)
            }
        )
    }

    if (showAddSeason) {
        SeasonEditorDialog(
            suggestedNumber = suggestedSeasonNumber,
            onDismiss = { showAddSeason = false },
            onSave = { num, title, desc, poster ->
                onSaveSeason(0L, num, title, desc, poster)
                showAddSeason = false
            }
        )
    }

    editingSeason?.let { season ->
        SeasonEditorDialog(
            initialSeason = season,
            onDismiss = { editingSeason = null },
            onSave = { num, title, desc, poster ->
                onSaveSeason(season.id, num, title, desc, poster)
                editingSeason = null
            }
        )
    }

    deletingSeason?.let { season ->
        ConfirmDeleteDialog(
            title = "Delete Season",
            message = "Delete \"${season.title}\" and all its episodes?",
            onDismiss = { deletingSeason = null },
            onConfirm = {
                onDeleteSeason(season)
                deletingSeason = null
            }
        )
    }

    if (showAddLink) {
        SourceLinkEditorDialog(
            onDismiss = { showAddLink = false },
            onSave = { title, url, kind ->
                onSaveSourceLink(0L, title, url, kind)
                showAddLink = false
            }
        )
    }

    editingLink?.let { link ->
        SourceLinkEditorDialog(
            initialLink = link,
            onDismiss = { editingLink = null },
            onSave = { title, url, kind ->
                onSaveSourceLink(link.id, title, url, kind)
                editingLink = null
            }
        )
    }
}

@Composable
private fun SubjectSeasonPosterCard(
    seasonData: SeasonWithLectures,
    fallbackPosterUri: String?,
    fallbackColor: Color,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isAllDone = seasonData.totalLectures > 0 && seasonData.completedLectures == seasonData.totalLectures

    Column(
        modifier = Modifier
            .width(114.dp)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .size(width = 114.dp, height = 166.dp)
            ) {
                Box {
                    TraktAsyncImage(
                        imageUri = seasonData.season.posterUri ?: fallbackPosterUri,
                        fallbackColor = fallbackColor,
                        contentDescription = seasonData.season.title,
                        targetWidthPx = 320,
                        targetHeightPx = 460,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                    ) {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "Season options",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Edit Season") },
                                onClick = { menuExpanded = false; onEdit() }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Season", color = TraktRed) },
                                onClick = { menuExpanded = false; onDelete() }
                            )
                        }
                    }
                }
            }

            if (isAllDone) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Season Completed",
                        tint = Color(0xFF151722),
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .size(14.dp)
                    )
                }
            }
        }

        Text(
            text = "S${seasonData.season.number} · ${seasonData.season.title}",
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${seasonData.totalLectures} eps. · ${seasonData.completionPercent}%",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
