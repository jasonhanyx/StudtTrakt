package com.studytrakt.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.StudyHistoryEntity
import com.studytrakt.app.ui.components.GlassSegmentedControl
import com.studytrakt.app.ui.components.HistoryStatusBadge
import com.studytrakt.app.ui.components.formatTimestamp
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed

@Composable
fun HistoryScreen(
    history: List<StudyHistoryEntity>,
    selectedFilter: LectureStatus?,
    onSelectFilter: (LectureStatus?) -> Unit,
    onOpenEpisode: (Long) -> Unit
) {
    val filters = listOf(
        null to "All",
        LectureStatus.UP_TO to "Up To",
        LectureStatus.DONE to "Done",
        LectureStatus.CANCELED to "Canceled"
    )
    val localBackdrop = rememberLayerBackdrop()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .layerBackdrop(localBackdrop)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Study History",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Tap any event to open the episode",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            GlassSegmentedControl(
                items = filters.map { it.first },
                selectedItem = selectedFilter,
                onSelect = onSelectFilter,
                label = { st -> filters.first { it.first == st }.second },
                backdrop = localBackdrop,
                accentColor = TraktRed
            )
        }

        if (history.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("No activity recorded", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Update an episode's status to see your study timeline here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            }
        } else {
            items(history, key = { it.id }) { event ->
                HistoryEventCard(
                    event = event,
                    onClick = { onOpenEpisode(event.lectureId) }
                )
            }
        }
    }
}

@Composable
private fun HistoryEventCard(
    event: StudyHistoryEntity,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val seasonLabel = event.seasonNumber?.let { " · S${it.toString().padStart(2, '0')}" } ?: ""
                Text(
                    text = "${event.subjectName}$seasonLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatTimestamp(event.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            Text(
                text = "E${event.lectureNumber.toString().padStart(2, '0')} · ${event.lectureTitle}",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                event.previousStatus?.let { prev ->
                    Text(
                        text = LectureStatus.displayLabel(prev),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = "to",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                HistoryStatusBadge(rawStatus = event.newStatus)
            }
        }
    }
}
