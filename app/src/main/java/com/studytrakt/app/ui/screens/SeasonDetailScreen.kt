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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SeasonEntity
import com.studytrakt.app.data.SeasonWithLectures
import com.studytrakt.app.data.SourceLinkEntity
import com.studytrakt.app.data.SubjectWithLectures
import com.studytrakt.app.ui.components.ConfirmDeleteDialog
import com.studytrakt.app.ui.components.GlassFloatingToolbar
import com.studytrakt.app.ui.components.GlassSegmentedControl
import com.studytrakt.app.ui.components.LectureEditorDialog
import com.studytrakt.app.ui.components.MoveTargetDialog
import com.studytrakt.app.ui.components.SeasonEditorDialog
import com.studytrakt.app.ui.components.SelectionTopAppBar
import com.studytrakt.app.ui.components.SourceLinkEditorDialog
import com.studytrakt.app.ui.components.StatusBadge
import com.studytrakt.app.ui.components.StatusPickerBottomSheet
import com.studytrakt.app.ui.components.TraktAsyncImage
import com.studytrakt.app.ui.components.TraktProgressBar
import com.studytrakt.app.ui.components.formatMinutes
import com.studytrakt.app.ui.components.openExternalUrl
import com.studytrakt.app.ui.components.sourceKindIcon
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgPrimary
import com.studytrakt.app.ui.theme.BgSurface
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.StatusDone
import com.studytrakt.app.ui.theme.StatusUpTo
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed
import kotlinx.coroutines.launch

private enum class SeasonTab(val label: String, val icon: ImageVector) {
    EPISODES("Episodes", Icons.Default.PlayArrow),
    INFO("Info", Icons.Default.Info),
    REVIEWS("Reviews", Icons.Default.ChatBubbleOutline)
}

private val SeasonPurpleAccent = Color(0xFF7C4DFF)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SeasonDetailScreen(
    subjectWithLectures: SubjectWithLectures?,
    initialSeasonId: Long,
    seasonLinks: List<SourceLinkEntity>,
    onSeasonSelected: (Long) -> Unit,
    onBack: () -> Unit,
    onOpenEpisode: (Long) -> Unit,
    onSaveSeason: (id: Long, number: Int, title: String, desc: String, posterUri: String?) -> Unit,
    onUpdateSeasonReview: (seasonId: Long, rating: Float?, review: String, notes: String) -> Unit,
    onDeleteSeason: (SeasonEntity) -> Unit,
    getNextLectureNumber: suspend (Long) -> Int,
    onSaveLecture: (
        id: Long,
        seasonId: Long,
        number: Int,
        title: String,
        durationMinutes: Int?,
        overview: String,
        instructor: String,
        assistant: String,
        thumbnailUri: String?,
        attachmentNote: String
    ) -> Unit,
    onDeleteLectures: (List<Long>) -> Unit,
    onMoveLecturesToSeason: (List<Long>, Long, Long) -> Unit,
    onChangeLectureStatus: (Long, LectureStatus) -> Unit,
    onSaveSeasonLink: (id: Long, seasonId: Long, title: String, url: String, kind: String) -> Unit,
    onDeleteSourceLinks: (List<Long>) -> Unit,
    onMoveSourceLinksToSubject: (List<Long>) -> Unit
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

    var selectedSeasonId by remember(initialSeasonId) { mutableLongStateOf(initialSeasonId) }
    LaunchedEffect(seasonsWithLectures) {
        if (seasonsWithLectures.none { it.season.id == selectedSeasonId }) {
            val fallback = seasonsWithLectures.firstOrNull()?.season?.id ?: 0L
            selectedSeasonId = fallback
            if (fallback != 0L) onSeasonSelected(fallback)
        }
    }

    val currentSeasonData = seasonsWithLectures.firstOrNull { it.season.id == selectedSeasonId }
        ?: seasonsWithLectures.firstOrNull()
    val episodes = currentSeasonData?.lectures ?: emptyList()

    var activeTab by remember { mutableStateOf(SeasonTab.EPISODES) }
    var topMenuExpanded by remember { mutableStateOf(false) }

    var editingSeason by remember { mutableStateOf<SeasonEntity?>(null) }
    var deletingSeason by remember { mutableStateOf<SeasonEntity?>(null) }

    var showAddLecture by remember { mutableStateOf(false) }
    var suggestedLectureNumber by remember { mutableIntStateOf(1) }
    var editingLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var statusPickerLecture by remember { mutableStateOf<LectureEntity?>(null) }

    var showAddLink by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<SourceLinkEntity?>(null) }

    // Long-press multi-selection states
    var selectedEpisodeIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var selectedLinkIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showDeleteSelectedEpisodes by remember { mutableStateOf(false) }
    var showMoveSelectedEpisodes by remember { mutableStateOf(false) }
    var showDeleteSelectedLinks by remember { mutableStateOf(false) }

    val localBackdrop = rememberLayerBackdrop()

    Box(modifier = Modifier.fillMaxSize().background(BgPrimary)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(localBackdrop),
            contentPadding = PaddingValues(top = 84.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Horizontal Season Poster Carousel
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(seasonsWithLectures, key = { it.season.id }) { swl ->
                        val isSelected = swl.season.id == currentSeasonData?.season?.id
                        val sm = swl.metrics
                        val isAllDone = sm.totalApplicable > 0 && sm.completedCount == sm.totalApplicable
                        Column(
                            modifier = Modifier
                                .width(106.dp)
                                .clickable {
                                    selectedEpisodeIds = emptySet()
                                    selectedSeasonId = swl.season.id
                                    onSeasonSelected(swl.season.id)
                                },
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomCenter) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Color.White else BorderSubtle
                                    ),
                                    modifier = Modifier
                                        .padding(bottom = 8.dp)
                                        .size(width = 106.dp, height = 152.dp)
                                ) {
                                    TraktAsyncImage(
                                        imageUri = swl.season.posterUri ?: subject.posterUri,
                                        fallbackColor = posterColor,
                                        contentDescription = swl.season.title,
                                        targetWidthPx = 300,
                                        targetHeightPx = 440,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (isAllDone) {
                                    Surface(shape = CircleShape, color = Color.White) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Done",
                                            tint = Color(0xFF151722),
                                            modifier = Modifier
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                                .size(14.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = swl.season.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${sm.totalApplicable} eps.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // 3 Liquid Glass Segmented Tabs: Episodes | Info | Reviews
            item {
                GlassSegmentedControl(
                    items = SeasonTab.entries,
                    selectedItem = activeTab,
                    onSelect = { activeTab = it },
                    label = { it.label },
                    backdrop = localBackdrop,
                    accentColor = SeasonPurpleAccent,
                    icon = { it.icon },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (currentSeasonData != null) {
                when (activeTab) {
                    SeasonTab.EPISODES -> {
                        val sm = currentSeasonData.metrics
                        val remainingMinutes = episodes
                            .filter { it.status != LectureStatus.CANCELED && it.status != LectureStatus.DONE }
                            .sumOf { it.durationMinutes ?: 0 }

                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${currentSeasonData.season.title} progress",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${sm.completionPercent}% done",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextSecondary
                                    )
                                }
                                TraktProgressBar(progress = sm.completionFraction, color = SeasonPurpleAccent)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${sm.completedCount} done · Reached ${sm.reachedCount}/${sm.totalApplicable}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StatusUpTo
                                    )
                                    val remDur = if (remainingMinutes > 0) " · ${formatMinutes(remainingMinutes)}" else ""
                                    Text(
                                        text = "${sm.remainingCount} left$remDur" + if (sm.canceledCount > 0) " · ${sm.canceledCount} canceled" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        if (episodes.isEmpty()) {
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
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("No episodes in this season", style = MaterialTheme.typography.titleMedium)
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    suggestedLectureNumber = getNextLectureNumber(currentSeasonData.season.id)
                                                    showAddLecture = true
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SeasonPurpleAccent)
                                        ) {
                                            Text("Add Episode")
                                        }
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(episodes, key = { _, item -> item.id }) { _, lecture ->
                                val isSelected = lecture.id in selectedEpisodeIds
                                TraktSeasonEpisodeRow(
                                    seasonNumber = currentSeasonData.season.number,
                                    lecture = lecture,
                                    fallbackColor = posterColor,
                                    selected = isSelected,
                                    onClick = {
                                        if (selectedEpisodeIds.isNotEmpty()) {
                                            selectedEpisodeIds = if (isSelected) selectedEpisodeIds - lecture.id else selectedEpisodeIds + lecture.id
                                        } else {
                                            onOpenEpisode(lecture.id)
                                        }
                                    },
                                    onLongClick = {
                                        selectedLinkIds = emptySet()
                                        selectedEpisodeIds = selectedEpisodeIds + lecture.id
                                    },
                                    onOpenStatusPicker = { statusPickerLecture = lecture },
                                    onToggleDone = {
                                        val next = if (lecture.status == LectureStatus.DONE) {
                                            LectureStatus.NOT_STARTED
                                        } else {
                                            LectureStatus.DONE
                                        }
                                        onChangeLectureStatus(lecture.id, next)
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }

                    SeasonTab.INFO -> {
                        item {
                            SeasonInfoTabContent(
                                seasonData = currentSeasonData,
                                subjectName = subject.name,
                                instructor = subject.teacherName,
                                assistant = subject.assistantName,
                                links = seasonLinks,
                                selectedLinkIds = selectedLinkIds,
                                onAddLink = { showAddLink = true },
                                onClickLink = { link ->
                                    if (selectedLinkIds.isNotEmpty()) {
                                        selectedLinkIds = if (link.id in selectedLinkIds) selectedLinkIds - link.id else selectedLinkIds + link.id
                                    } else {
                                        openExternalUrl(context, link.url)
                                    }
                                },
                                onLongClickLink = { link ->
                                    selectedEpisodeIds = emptySet()
                                    selectedLinkIds = selectedLinkIds + link.id
                                }
                            )
                        }
                    }

                    SeasonTab.REVIEWS -> {
                        item {
                            SeasonReviewsTabContent(
                                season = currentSeasonData.season,
                                onSaveReview = { rating, review, notes ->
                                    onUpdateSeasonReview(currentSeasonData.season.id, rating, review, notes)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Fixed Liquid Glass Floating Top Bar
        when {
            selectedEpisodeIds.isNotEmpty() -> {
                SelectionTopAppBar(
                    selectedCount = selectedEpisodeIds.size,
                    allSelected = selectedEpisodeIds.size == episodes.size && episodes.isNotEmpty(),
                    onCancel = { selectedEpisodeIds = emptySet() },
                    onSelectAll = { selectedEpisodeIds = episodes.map { it.id }.toSet() },
                    onClear = { selectedEpisodeIds = emptySet() },
                    onEdit = {
                        val id = selectedEpisodeIds.firstOrNull()
                        editingLecture = episodes.firstOrNull { it.id == id }
                        selectedEpisodeIds = emptySet()
                    },
                    onMove = if (seasonsWithLectures.size > 1) {
                        { showMoveSelectedEpisodes = true }
                    } else null,
                    onDelete = { showDeleteSelectedEpisodes = true },
                    backdrop = localBackdrop
                )
            }
            selectedLinkIds.isNotEmpty() -> {
                SelectionTopAppBar(
                    selectedCount = selectedLinkIds.size,
                    allSelected = selectedLinkIds.size == seasonLinks.size && seasonLinks.isNotEmpty(),
                    onCancel = { selectedLinkIds = emptySet() },
                    onSelectAll = { selectedLinkIds = seasonLinks.map { it.id }.toSet() },
                    onClear = { selectedLinkIds = emptySet() },
                    onEdit = {
                        val id = selectedLinkIds.firstOrNull()
                        editingLink = seasonLinks.firstOrNull { it.id == id }
                        selectedLinkIds = emptySet()
                    },
                    onMove = {
                        onMoveSourceLinksToSubject(selectedLinkIds.toList())
                        selectedLinkIds = emptySet()
                    },
                    onDelete = { showDeleteSelectedLinks = true },
                    backdrop = localBackdrop
                )
            }
            else -> {
                GlassFloatingToolbar(
                    backdrop = localBackdrop,
                    title = currentSeasonData?.season?.let { "Season ${it.number} · ${it.title}" } ?: "Seasons",
                    subtitle = subject.name,
                    onBack = onBack,
                    navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    if (currentSeasonData != null) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    suggestedLectureNumber = getNextLectureNumber(currentSeasonData.season.id)
                                    showAddLecture = true
                                }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Episode", tint = TextPrimary)
                        }
                        Box {
                            IconButton(onClick = { topMenuExpanded = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = TextPrimary)
                            }
                            DropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                                DropdownMenuItem(
                                    text = { Text("Edit Season") },
                                    onClick = { topMenuExpanded = false; editingSeason = currentSeasonData.season }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Season", color = TraktRed) },
                                    onClick = { topMenuExpanded = false; deletingSeason = currentSeasonData.season }
                                )
                            }
                        }
                    }
                }
            }
        }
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

    if (showAddLecture && currentSeasonData != null) {
        LectureEditorDialog(
            suggestedNumber = suggestedLectureNumber,
            onDismiss = { showAddLecture = false },
            onSave = { num, title, duration, overview, inst, asst, thumb, attach ->
                onSaveLecture(0L, currentSeasonData.season.id, num, title, duration, overview, inst, asst, thumb, attach)
                showAddLecture = false
            }
        )
    }

    editingLecture?.let { lec ->
        LectureEditorDialog(
            initialLecture = lec,
            onDismiss = { editingLecture = null },
            onSave = { num, title, duration, overview, inst, asst, thumb, attach ->
                onSaveLecture(lec.id, lec.seasonId, num, title, duration, overview, inst, asst, thumb, attach)
                editingLecture = null
            }
        )
    }

    if (showDeleteSelectedEpisodes) {
        ConfirmDeleteDialog(
            title = "Delete ${selectedEpisodeIds.size} Episode(s)",
            message = "Delete selected episodes and their activity history?",
            onDismiss = { showDeleteSelectedEpisodes = false },
            onConfirm = {
                onDeleteLectures(selectedEpisodeIds.toList())
                selectedEpisodeIds = emptySet()
                showDeleteSelectedEpisodes = false
            }
        )
    }

    if (showMoveSelectedEpisodes && currentSeasonData != null) {
        val targetSeasons = seasonsWithLectures
            .filter { it.season.id != currentSeasonData.season.id }
            .map { it.season.id to "S${it.season.number} · ${it.season.title}" }
        MoveTargetDialog(
            title = "Move ${selectedEpisodeIds.size} Episode(s) to Season",
            targets = targetSeasons,
            onDismiss = { showMoveSelectedEpisodes = false },
            onSelectTarget = { targetSeasonId ->
                onMoveLecturesToSeason(selectedEpisodeIds.toList(), subject.id, targetSeasonId)
                selectedEpisodeIds = emptySet()
                showMoveSelectedEpisodes = false
            }
        )
    }

    statusPickerLecture?.let { lec ->
        StatusPickerBottomSheet(
            lecture = lec,
            onDismiss = { statusPickerLecture = null },
            onSelectStatus = { newStatus -> onChangeLectureStatus(lec.id, newStatus) }
        )
    }

    if (showAddLink && currentSeasonData != null) {
        SourceLinkEditorDialog(
            onDismiss = { showAddLink = false },
            onSave = { title, url, kind ->
                onSaveSeasonLink(0L, currentSeasonData.season.id, title, url, kind)
                showAddLink = false
            }
        )
    }

    editingLink?.let { link ->
        if (currentSeasonData != null) {
            SourceLinkEditorDialog(
                initialLink = link,
                onDismiss = { editingLink = null },
                onSave = { title, url, kind ->
                    onSaveSeasonLink(link.id, currentSeasonData.season.id, title, url, kind)
                    editingLink = null
                }
            )
        }
    }

    if (showDeleteSelectedLinks) {
        ConfirmDeleteDialog(
            title = "Delete ${selectedLinkIds.size} Source(s)",
            message = "Remove selected chapter links?",
            onDismiss = { showDeleteSelectedLinks = false },
            onConfirm = {
                onDeleteSourceLinks(selectedLinkIds.toList())
                selectedLinkIds = emptySet()
                showDeleteSelectedLinks = false
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TraktSeasonEpisodeRow(
    seasonNumber: Int,
    lecture: LectureEntity,
    fallbackColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onOpenStatusPicker: () -> Unit,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDone = lecture.status == LectureStatus.DONE
    val isCanceled = lecture.status == LectureStatus.CANCELED
    val isUpTo = lecture.status == LectureStatus.UP_TO

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) TraktRed.copy(alpha = 0.14f) else BgCard,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = when {
                selected -> TraktRed
                isUpTo -> StatusUpTo
                else -> BorderSubtle
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isCanceled) 0.55f else 1f)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.BottomCenter) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .size(width = 128.dp, height = 78.dp)
                ) {
                    Box {
                        TraktAsyncImage(
                            imageUri = lecture.thumbnailUri,
                            fallbackColor = fallbackColor,
                            contentDescription = lecture.title,
                            targetWidthPx = 380,
                            targetHeightPx = 230,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = TraktRed,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                }
                if (isDone) {
                    Surface(shape = CircleShape, color = Color.White, shadowElevation = 4.dp) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Done",
                            tint = Color(0xFF151722),
                            modifier = Modifier
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                .size(13.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = lecture.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (isCanceled) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "S$seasonNumber · E${lecture.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    lecture.durationMinutes?.let { mins ->
                        Text(
                            text = formatMinutes(mins),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Box(modifier = Modifier.clickable(onClick = onOpenStatusPicker)) {
                        StatusBadge(status = lecture.status)
                    }
                }
            }

            IconButton(onClick = onToggleDone, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Default.DoneAll,
                    contentDescription = "Toggle Done",
                    tint = if (isDone) StatusDone else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SeasonInfoTabContent(
    seasonData: SeasonWithLectures,
    subjectName: String,
    instructor: String,
    assistant: String,
    links: List<SourceLinkEntity>,
    selectedLinkIds: Set<Long>,
    onAddLink: () -> Unit,
    onClickLink: (SourceLinkEntity) -> Unit,
    onLongClickLink: (SourceLinkEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BgCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Chapter Info", style = MaterialTheme.typography.titleMedium)
                Text("Subject: $subjectName", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                if (instructor.isNotBlank()) {
                    Text("Instructor: Dr. $instructor", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                if (assistant.isNotBlank()) {
                    Text("Teaching Assistant: $assistant", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                if (seasonData.season.description.isNotBlank()) {
                    Text(seasonData.season.description, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                } else {
                    Text("No chapter description added.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }
                if (seasonData.season.notes.isNotBlank()) {
                    Text("Important Notes: ${seasonData.season.notes}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Chapter Resources (${links.size})", style = MaterialTheme.typography.titleMedium)
                if (links.isNotEmpty()) {
                    Text("Long-press to select", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
            OutlinedButton(
                onClick = onAddLink,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Link", style = MaterialTheme.typography.labelSmall)
            }
        }

        if (links.isEmpty()) {
            Text("No chapter-specific links yet.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        } else {
            links.forEach { link ->
                val isSelected = link.id in selectedLinkIds
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) TraktRed.copy(alpha = 0.14f) else BgCard,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) TraktRed else BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { onClickLink(link) },
                            onLongClick = { onLongClickLink(link) }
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
                            Icon(sourceKindIcon(link.kind), contentDescription = null, tint = SeasonPurpleAccent)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(link.title, style = MaterialTheme.typography.titleMedium)
                            Text(link.url, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonReviewsTabContent(
    season: SeasonEntity,
    onSaveReview: (rating: Float?, review: String, notes: String) -> Unit
) {
    var rating by remember(season.id) { mutableFloatStateOf(season.rating ?: 0f) }
    var review by remember(season.id) { mutableStateOf(season.review) }
    var notes by remember(season.id) { mutableStateOf(season.notes) }
    var savedBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BgCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Rate ${season.title}", style = MaterialTheme.typography.titleMedium)
                val stars = (rating / 2f).toInt().coerceIn(0, 5)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (s in 1..5) {
                        val filled = s <= stars
                        Icon(
                            imageVector = if (filled) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Rate $s stars",
                            tint = if (filled) Color(0xFFFBBF24) else TextSecondary,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable {
                                    rating = if (filled && s == stars) 0f else (s * 2).toFloat()
                                    savedBanner = false
                                }
                        )
                    }
                }
                OutlinedTextField(
                    value = review,
                    onValueChange = { review = it; savedBanner = false },
                    label = { Text("Chapter Review") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it; savedBanner = false },
                    label = { Text("Private Learning Notes") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveReview(if (rating > 0f) rating else null, review, notes)
                        savedBanner = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SeasonPurpleAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (savedBanner) "Saved" else "Save Review & Notes")
                }
            }
        }
    }
}
