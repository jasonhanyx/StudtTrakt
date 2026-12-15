package com.studytrakt.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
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
import com.studytrakt.app.ui.components.GlassFloatingToolbar
import com.studytrakt.app.ui.components.GlassSurface
import com.studytrakt.app.ui.components.MoveTargetDialog
import com.studytrakt.app.ui.components.RatingAndNotesDialog
import com.studytrakt.app.ui.components.SeasonEditorDialog
import com.studytrakt.app.ui.components.SelectionTopAppBar
import com.studytrakt.app.ui.components.SourceLinkEditorDialog
import com.studytrakt.app.ui.components.SubjectMetadataDialog
import com.studytrakt.app.ui.components.SubjectPosterDialog
import com.studytrakt.app.ui.components.TraktAsyncImage
import com.studytrakt.app.ui.components.TraktProgressBar
import com.studytrakt.app.ui.components.openExternalUrl
import com.studytrakt.app.ui.components.sourceKindIcon
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgPrimary
import com.studytrakt.app.ui.theme.BgSurface
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.StatusUpTo
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed
import kotlinx.coroutines.launch

private val TraktActionPurple = Color(0xFF7C4DFF)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SubjectDetailScreen(
    subjectWithLectures: SubjectWithLectures?,
    allSubjects: List<SubjectWithLectures>,
    activeSession: StudySessionEntity?,
    onBack: () -> Unit,
    onOpenSeason: (Long, Long) -> Unit,
    onStartSession: (Long) -> Unit,
    onStopSession: () -> Unit,
    onMarkAllStatus: (Long, LectureStatus) -> Unit,
    onUpdateSubjectPoster: (Long, String?) -> Unit,
    onUpdateSubjectMetadata: (
        subjectId: Long,
        name: String,
        desc: String,
        teacher: String,
        assistant: String,
        department: String,
        semester: String,
        color: Long
    ) -> Unit,
    onUpdateSubjectRatingAndNotes: (Long, Float?, String) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
    getNextSeasonNumber: suspend () -> Int,
    onSaveSeason: (id: Long, number: Int, title: String, desc: String, posterUri: String?) -> Unit,
    onDeleteSeasons: (List<Long>) -> Unit,
    onMoveSeasonsToSubject: (List<Long>, Long) -> Unit,
    onSaveSourceLink: (id: Long, title: String, url: String, kind: String) -> Unit,
    onDeleteSourceLinks: (List<Long>) -> Unit,
    onMoveSourceLinksToSeason: (List<Long>, Long) -> Unit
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
    val m = subjectWithLectures.metrics
    val posterColor = Color(subject.coverColorHex)

    var showEditMetadata by remember { mutableStateOf(false) }
    var showEditPoster by remember { mutableStateOf(false) }
    var showDeleteSubject by remember { mutableStateOf(false) }
    var showRatingNotes by remember { mutableStateOf(false) }
    var showInfoExpanded by remember { mutableStateOf(false) }
    var actionMoreExpanded by remember { mutableStateOf(false) }

    var showAddSeason by remember { mutableStateOf(false) }
    var suggestedSeasonNumber by remember { mutableIntStateOf(seasonsWithLectures.size + 1) }
    var editingSeason by remember { mutableStateOf<SeasonEntity?>(null) }

    var showAddLink by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<SourceLinkEntity?>(null) }

    // Long-press multi-selection states
    var selectedSeasonIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var selectedLinkIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showDeleteSelectedSeasons by remember { mutableStateOf(false) }
    var showMoveSelectedSeasons by remember { mutableStateOf(false) }
    var showDeleteSelectedLinks by remember { mutableStateOf(false) }
    var showMoveSelectedLinks by remember { mutableStateOf(false) }

    val statusPillLabel = when {
        m.totalApplicable == 0 && m.canceledCount > 0 -> "ALL CANCELED"
        m.totalApplicable > 0 && m.completedCount == m.totalApplicable -> "DONE"
        m.completedCount > 0 || m.hasUpToMarker -> "IN PROGRESS"
        else -> "NOT STARTED"
    }

    val localBackdrop = rememberLayerBackdrop()

    Box(modifier = Modifier.fillMaxSize().background(BgPrimary)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(localBackdrop),
            contentPadding = PaddingValues(top = 78.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Cinematic Backdrop (derived from single posterUri) + Centered Poster + Trakt Action Row
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                    ) {
                        TraktAsyncImage(
                            imageUri = subject.posterUri,
                            fallbackColor = posterColor,
                            contentDescription = null,
                            targetWidthPx = 800,
                            targetHeightPx = 540,
                            modifier = Modifier
                                .fillMaxSize()
                                .blur(20.dp)
                                .alpha(0.45f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            BgPrimary.copy(alpha = 0.35f),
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
                            .padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.BottomCenter) {
                            Surface(
                                onClick = { showEditPoster = true },
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                shadowElevation = 16.dp,
                                modifier = Modifier
                                    .padding(bottom = 14.dp)
                                    .size(width = 186.dp, height = 270.dp)
                            ) {
                                TraktAsyncImage(
                                    imageUri = subject.posterUri,
                                    fallbackColor = posterColor,
                                    contentDescription = subject.name,
                                    targetWidthPx = 560,
                                    targetHeightPx = 820,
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

                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.headlineLarge,
                            textAlign = TextAlign.Center,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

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
                                "${m.totalApplicable} eps.",
                                subject.department.takeIf { it.isNotBlank() }
                            ).joinToString(" · ")
                            Text(text = meta, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Default.Info, contentDescription = "Info", tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }

                        // Compact Reached vs Completed metrics
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "${m.completionPercent}% Done",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Reached ${m.reachedCount}/${m.totalApplicable}",
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusUpTo
                            )
                            Text(
                                text = subject.rating?.let { "★ $it/10" } ?: "Unrated",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFBBF24)
                            )
                        }

                        // Trakt Action Pill Bar (Liquid Glass)
                        Spacer(Modifier.height(16.dp))
                        GlassSurface(
                            backdrop = localBackdrop,
                            shape = RoundedCornerShape(32.dp),
                            tint = Color(0x99181B26),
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
                                Surface(
                                    onClick = { onMarkAllStatus(subject.id, LectureStatus.DONE) },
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
                                            contentDescription = "Mark All Done",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onMarkAllStatus(subject.id, LectureStatus.NOT_STARTED) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.BookmarkBorder, contentDescription = "Reset Not Started", tint = TextPrimary)
                                }

                                IconButton(
                                    onClick = {
                                        val firstLink = subjectWithLectures.links.firstOrNull()
                                        if (firstLink != null) openExternalUrl(context, firstLink.url)
                                        else showAddLink = true
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Open Source", tint = TextPrimary)
                                }

                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    IconButton(onClick = { actionMoreExpanded = true }) {
                                        Icon(Icons.Default.MoreHoriz, contentDescription = "More Actions", tint = TextPrimary)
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
                                            text = { Text("Replace Poster Image") },
                                            onClick = { actionMoreExpanded = false; showEditPoster = true }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Edit Details & Staff") },
                                            onClick = { actionMoreExpanded = false; showEditMetadata = true }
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
                                Icon(Icons.Default.FavoriteBorder, contentDescription = "Notes", tint = TextPrimary, modifier = Modifier.size(22.dp))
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

            // Independent Progress & Details Section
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
                        Text("Syllabus Progress", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { showEditMetadata = true }) {
                            Text("Edit Info", color = TraktRed, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    TraktProgressBar(progress = m.completionFraction, color = posterColor)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${m.completedCount}/${m.totalApplicable} done · Reached ${m.reachedCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "${m.remainingCount} remaining" + if (m.canceledCount > 0) " · ${m.canceledCount} canceled" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    if (subject.description.isNotBlank() && (showInfoExpanded || subject.description.length <= 180)) {
                        Text(text = subject.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    } else if (subject.description.isBlank()) {
                        Text(
                            text = "+ Add description, doctor, TA, or department",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted,
                            modifier = Modifier.clickable { showEditMetadata = true }
                        )
                    }
                    if (subject.notes.isNotBlank()) {
                        Text(
                            text = "Notes: ${subject.notes}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            modifier = Modifier.clickable { showRatingNotes = true }
                        )
                    }
                }
            }

            // 2. Horizontal Subject Seasons Carousel (supports long-press multi-selection)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Seasons", style = MaterialTheme.typography.titleLarge)
                            Text("Long-press to select", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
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
                            val isSelected = swl.season.id in selectedSeasonIds
                            SubjectSeasonPosterCard(
                                seasonData = swl,
                                fallbackPosterUri = subject.posterUri,
                                fallbackColor = posterColor,
                                selected = isSelected,
                                onClick = {
                                    if (selectedSeasonIds.isNotEmpty()) {
                                        selectedSeasonIds = if (isSelected) selectedSeasonIds - swl.season.id else selectedSeasonIds + swl.season.id
                                    } else {
                                        onOpenSeason(subject.id, swl.season.id)
                                    }
                                },
                                onLongClick = {
                                    selectedLinkIds = emptySet()
                                    selectedSeasonIds = selectedSeasonIds + swl.season.id
                                }
                            )
                        }
                    }
                }
            }

            // 3. Useful Subject Resources & Links (supports long-press multi-selection)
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
                        Column {
                            Text("Resources & Links", style = MaterialTheme.typography.titleLarge)
                            if (subjectWithLectures.links.isNotEmpty()) {
                                Text("Long-press to select", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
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
                            val isSelected = link.id in selectedLinkIds
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) TraktRed.copy(alpha = 0.14f) else BgCard,
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) TraktRed else BorderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = {
                                            if (selectedLinkIds.isNotEmpty()) {
                                                selectedLinkIds = if (isSelected) selectedLinkIds - link.id else selectedLinkIds + link.id
                                            } else {
                                                openExternalUrl(context, link.url)
                                            }
                                        },
                                        onLongClick = {
                                            selectedSeasonIds = emptySet()
                                            selectedLinkIds = selectedLinkIds + link.id
                                        }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = TraktRed)
                                    } else {
                                        Icon(sourceKindIcon(link.kind), contentDescription = null, tint = TraktRed)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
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
                            }
                        }
                    }
                }
            }
        }

        // Fixed Liquid Glass Floating Top Bar
        when {
            selectedSeasonIds.isNotEmpty() -> {
                SelectionTopAppBar(
                    selectedCount = selectedSeasonIds.size,
                    allSelected = selectedSeasonIds.size == seasonsWithLectures.size && seasonsWithLectures.isNotEmpty(),
                    onCancel = { selectedSeasonIds = emptySet() },
                    onSelectAll = { selectedSeasonIds = seasonsWithLectures.map { it.season.id }.toSet() },
                    onClear = { selectedSeasonIds = emptySet() },
                    onEdit = {
                        val id = selectedSeasonIds.firstOrNull()
                        editingSeason = seasonsWithLectures.firstOrNull { it.season.id == id }?.season
                        selectedSeasonIds = emptySet()
                    },
                    onMove = if (allSubjects.size > 1) {
                        { showMoveSelectedSeasons = true }
                    } else null,
                    onDelete = { showDeleteSelectedSeasons = true },
                    backdrop = localBackdrop
                )
            }
            selectedLinkIds.isNotEmpty() -> {
                SelectionTopAppBar(
                    selectedCount = selectedLinkIds.size,
                    allSelected = selectedLinkIds.size == subjectWithLectures.links.size && subjectWithLectures.links.isNotEmpty(),
                    onCancel = { selectedLinkIds = emptySet() },
                    onSelectAll = { selectedLinkIds = subjectWithLectures.links.map { it.id }.toSet() },
                    onClear = { selectedLinkIds = emptySet() },
                    onEdit = {
                        val id = selectedLinkIds.firstOrNull()
                        editingLink = subjectWithLectures.links.firstOrNull { it.id == id }
                        selectedLinkIds = emptySet()
                    },
                    onMove = if (seasonsWithLectures.isNotEmpty()) {
                        { showMoveSelectedLinks = true }
                    } else null,
                    onDelete = { showDeleteSelectedLinks = true },
                    backdrop = localBackdrop
                )
            }
            else -> {
                GlassFloatingToolbar(
                    backdrop = localBackdrop,
                    title = subject.name,
                    subtitle = subject.semester.takeIf { it.isNotBlank() },
                    onBack = onBack,
                    navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    IconButton(onClick = { showEditMetadata = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Subject Details", tint = TextPrimary)
                    }
                    IconButton(onClick = { showDeleteSubject = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Subject", tint = TraktRed)
                    }
                }
            }
        }
    }

    if (showEditPoster) {
        SubjectPosterDialog(
            initialPosterUri = subject.posterUri,
            fallbackColor = posterColor,
            onDismiss = { showEditPoster = false },
            onSave = { uri ->
                onUpdateSubjectPoster(subject.id, uri)
                showEditPoster = false
            }
        )
    }

    if (showEditMetadata) {
        SubjectMetadataDialog(
            subject = subject,
            onDismiss = { showEditMetadata = false },
            onSave = { name, desc, teacher, assistant, dept, semester, color ->
                onUpdateSubjectMetadata(subject.id, name, desc, teacher, assistant, dept, semester, color)
                showEditMetadata = false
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

    if (showDeleteSelectedSeasons) {
        ConfirmDeleteDialog(
            title = "Delete ${selectedSeasonIds.size} Season(s)",
            message = "Delete selected seasons and all their episodes?",
            onDismiss = { showDeleteSelectedSeasons = false },
            onConfirm = {
                onDeleteSeasons(selectedSeasonIds.toList())
                selectedSeasonIds = emptySet()
                showDeleteSelectedSeasons = false
            }
        )
    }

    if (showMoveSelectedSeasons) {
        val otherSubjects = allSubjects.filter { it.subject.id != subject.id }.map { it.subject.id to it.subject.name }
        MoveTargetDialog(
            title = "Move ${selectedSeasonIds.size} Season(s) to Subject",
            targets = otherSubjects,
            onDismiss = { showMoveSelectedSeasons = false },
            onSelectTarget = { targetSubjectId ->
                onMoveSeasonsToSubject(selectedSeasonIds.toList(), targetSubjectId)
                selectedSeasonIds = emptySet()
                showMoveSelectedSeasons = false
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

    if (showDeleteSelectedLinks) {
        ConfirmDeleteDialog(
            title = "Delete ${selectedLinkIds.size} Source(s)",
            message = "Remove selected resource links?",
            onDismiss = { showDeleteSelectedLinks = false },
            onConfirm = {
                onDeleteSourceLinks(selectedLinkIds.toList())
                selectedLinkIds = emptySet()
                showDeleteSelectedLinks = false
            }
        )
    }

    if (showMoveSelectedLinks) {
        val seasonTargets = seasonsWithLectures.map { it.season.id to "S${it.season.number} · ${it.season.title}" }
        MoveTargetDialog(
            title = "Move ${selectedLinkIds.size} Source(s) to Season",
            targets = seasonTargets,
            onDismiss = { showMoveSelectedLinks = false },
            onSelectTarget = { targetSeasonId ->
                onMoveSourceLinksToSeason(selectedLinkIds.toList(), targetSeasonId)
                selectedLinkIds = emptySet()
                showMoveSelectedLinks = false
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SubjectSeasonPosterCard(
    seasonData: SeasonWithLectures,
    fallbackPosterUri: String?,
    fallbackColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val m = seasonData.metrics
    val isAllDone = m.totalApplicable > 0 && m.completedCount == m.totalApplicable

    Column(
        modifier = Modifier
            .width(114.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) TraktRed else BorderSubtle
                ),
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
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = TraktRed,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }

            if (isAllDone) {
                Surface(shape = CircleShape, color = Color.White, shadowElevation = 4.dp) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Season Done",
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
            text = "${m.totalApplicable} eps. · ${m.completionPercent}%",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
