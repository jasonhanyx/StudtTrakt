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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SeasonEntity
import com.studytrakt.app.data.SeasonWithLectures
import com.studytrakt.app.data.SourceLinkEntity
import com.studytrakt.app.data.SubjectWithLectures
import com.studytrakt.app.ui.components.ConfirmDeleteDialog
import com.studytrakt.app.ui.components.LectureEditorDialog
import com.studytrakt.app.ui.components.SeasonEditorDialog
import com.studytrakt.app.ui.components.SourceLinkEditorDialog
import com.studytrakt.app.ui.components.StatusBadge
import com.studytrakt.app.ui.components.StatusPickerBottomSheet
import com.studytrakt.app.ui.components.TraktAsyncImage
import com.studytrakt.app.ui.components.TraktProgressBar
import com.studytrakt.app.ui.components.formatMinutes
import com.studytrakt.app.ui.components.openExternalUrl
import com.studytrakt.app.ui.components.sourceKindIcon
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

private enum class SeasonTab(val label: String, val icon: ImageVector) {
    EPISODES("Episodes", Icons.Default.PlayArrow),
    INFO("Info", Icons.Default.Info),
    REVIEWS("Reviews", Icons.Default.ChatBubbleOutline)
}

private val SeasonPurpleAccent = Color(0xFF7C4DFF)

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
    onDeleteLecture: (LectureEntity) -> Unit,
    onChangeLectureStatus: (Long, LectureStatus) -> Unit,
    onMoveLecture: (List<LectureEntity>, Int, Int) -> Unit,
    onSaveSeasonLink: (id: Long, seasonId: Long, title: String, url: String, kind: String) -> Unit,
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

    var activeTab by remember { mutableStateOf(SeasonTab.EPISODES) }
    var topMenuExpanded by remember { mutableStateOf(false) }

    var editingSeason by remember { mutableStateOf<SeasonEntity?>(null) }
    var deletingSeason by remember { mutableStateOf<SeasonEntity?>(null) }

    var showAddLecture by remember { mutableStateOf(false) }
    var suggestedLectureNumber by remember { mutableIntStateOf(1) }
    var editingLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var deletingLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var statusPickerLecture by remember { mutableStateOf<LectureEntity?>(null) }

    var showAddLink by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<SourceLinkEntity?>(null) }

    Scaffold(
        containerColor = BgPrimary,
        floatingActionButton = {
            if (currentSeasonData != null && activeTab == SeasonTab.EPISODES) {
                FloatingActionButton(
                    onClick = {
                        scope.launch {
                            suggestedLectureNumber = getNextLectureNumber(currentSeasonData.season.id)
                            showAddLecture = true
                        }
                    },
                    containerColor = SeasonPurpleAccent,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Episode")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar (Back + Season Title + Subject Subtitle + Menu)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Column {
                            Text(
                                text = currentSeasonData?.season?.let { "Season ${it.number} · ${it.title}" } ?: "Seasons",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (currentSeasonData != null) {
                        Box {
                            IconButton(onClick = { topMenuExpanded = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = TextPrimary)
                            }
                            DropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                                DropdownMenuItem(
                                    text = { Text("Add Episode") },
                                    onClick = {
                                        topMenuExpanded = false
                                        scope.launch {
                                            suggestedLectureNumber = getNextLectureNumber(currentSeasonData.season.id)
                                            showAddLecture = true
                                        }
                                    }
                                )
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

            // Horizontal Season Poster Carousel
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(seasonsWithLectures, key = { it.season.id }) { swl ->
                        val isSelected = swl.season.id == currentSeasonData?.season?.id
                        val isAllDone = swl.totalLectures > 0 && swl.completedLectures == swl.totalLectures
                        Column(
                            modifier = Modifier
                                .width(106.dp)
                                .clickable {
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
                                            contentDescription = "Completed",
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
                                text = "${swl.totalLectures} eps.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // 3 Pill Tabs: Episodes | Info | Reviews
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SeasonTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Surface(
                            onClick = { activeTab = tab },
                            shape = RoundedCornerShape(24.dp),
                            color = if (selected) SeasonPurpleAccent else BgCard,
                            border = BorderStroke(1.dp, if (selected) SeasonPurpleAccent else BorderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else TextPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (currentSeasonData != null) {
                when (activeTab) {
                    SeasonTab.EPISODES -> {
                        val episodes = currentSeasonData.lectures
                        val remaining = episodes.filter { it.status != LectureStatus.COMPLETED }
                        val remainingMinutes = remaining.sumOf { it.durationMinutes ?: 0 }

                        // Season Progress Header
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
                                        text = "${currentSeasonData.completionPercent}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextSecondary
                                    )
                                }
                                TraktProgressBar(
                                    progress = currentSeasonData.completionFraction,
                                    color = SeasonPurpleAccent
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${currentSeasonData.completedLectures} episodes",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                    val remDur = if (remainingMinutes > 0) " · ${formatMinutes(remainingMinutes)}" else ""
                                    Text(
                                        text = "${remaining.size} left$remDur",
                                        style = MaterialTheme.typography.labelMedium,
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
                            itemsIndexed(episodes, key = { _, item -> item.id }) { index, lecture ->
                                TraktSeasonEpisodeRow(
                                    seasonNumber = currentSeasonData.season.number,
                                    lecture = lecture,
                                    fallbackColor = posterColor,
                                    canMoveUp = index > 0,
                                    canMoveDown = index < episodes.lastIndex,
                                    onOpenDetails = { onOpenEpisode(lecture.id) },
                                    onOpenStatusPicker = { statusPickerLecture = lecture },
                                    onToggleComplete = {
                                        val next = if (lecture.status == LectureStatus.COMPLETED) {
                                            LectureStatus.REWATCH
                                        } else {
                                            LectureStatus.COMPLETED
                                        }
                                        onChangeLectureStatus(lecture.id, next)
                                    },
                                    onEdit = { editingLecture = lecture },
                                    onDelete = { deletingLecture = lecture },
                                    onMoveUp = { onMoveLecture(episodes, index, index - 1) },
                                    onMoveDown = { onMoveLecture(episodes, index, index + 1) },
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
                                onAddLink = { showAddLink = true },
                                onOpenLink = { url -> openExternalUrl(context, url) },
                                onEditLink = { editingLink = it },
                                onDeleteLink = onDeleteSourceLink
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

    deletingLecture?.let { lec ->
        ConfirmDeleteDialog(
            title = "Delete Episode",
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
}

@Composable
private fun TraktSeasonEpisodeRow(
    seasonNumber: Int,
    lecture: LectureEntity,
    fallbackColor: Color,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onOpenDetails: () -> Unit,
    onOpenStatusPicker: () -> Unit,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isCompleted = lecture.status == LectureStatus.COMPLETED

    Surface(
        onClick = onOpenDetails,
        shape = RoundedCornerShape(14.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left 16:9 Thumbnail with overlapping check pill when completed
            Box(contentAlignment = Alignment.BottomCenter) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .size(width = 128.dp, height = 78.dp)
                ) {
                    TraktAsyncImage(
                        imageUri = lecture.thumbnailUri,
                        fallbackColor = fallbackColor,
                        contentDescription = lecture.title,
                        targetWidthPx = 380,
                        targetHeightPx = 230,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (isCompleted) {
                    Surface(shape = CircleShape, color = Color.White, shadowElevation = 4.dp) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color(0xFF151722),
                            modifier = Modifier
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                .size(13.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            // Middle: Title, S1 · E1, Status badge + Duration
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = lecture.title,
                    style = MaterialTheme.typography.titleMedium,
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

            // Right: More menu on top + quick checkmark below
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Change Status") },
                            onClick = { menuExpanded = false; onOpenStatusPicker() }
                        )
                        DropdownMenuItem(
                            text = { Text("Edit Episode") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = { menuExpanded = false; onEdit() }
                        )
                        if (canMoveUp) {
                            DropdownMenuItem(
                                text = { Text("Move Up") },
                                leadingIcon = { Icon(Icons.Default.ArrowUpward, contentDescription = null) },
                                onClick = { menuExpanded = false; onMoveUp() }
                            )
                        }
                        if (canMoveDown) {
                            DropdownMenuItem(
                                text = { Text("Move Down") },
                                leadingIcon = { Icon(Icons.Default.ArrowDownward, contentDescription = null) },
                                onClick = { menuExpanded = false; onMoveDown() }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Delete", color = TraktRed) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = TraktRed) },
                            onClick = { menuExpanded = false; onDelete() }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                IconButton(onClick = onToggleComplete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "Quick Complete",
                        tint = if (isCompleted) StatusCompleted else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SeasonInfoTabContent(
    seasonData: SeasonWithLectures,
    subjectName: String,
    instructor: String,
    assistant: String,
    links: List<SourceLinkEntity>,
    onAddLink: () -> Unit,
    onOpenLink: (String) -> Unit,
    onEditLink: (SourceLinkEntity) -> Unit,
    onDeleteLink: (SourceLinkEntity) -> Unit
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
            Text("Chapter Resources (${links.size})", style = MaterialTheme.typography.titleMedium)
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
                Surface(
                    onClick = { onOpenLink(link.url) },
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
                            Icon(sourceKindIcon(link.kind), contentDescription = null, tint = SeasonPurpleAccent)
                            Column {
                                Text(link.title, style = MaterialTheme.typography.titleMedium)
                                Text(link.url, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row {
                            IconButton(onClick = { onEditLink(link) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary)
                            }
                            IconButton(onClick = { onDeleteLink(link) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TraktRed)
                            }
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
