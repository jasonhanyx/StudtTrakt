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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.studytrakt.app.data.StudySessionEntity
import com.studytrakt.app.data.SubjectWithLectures
import com.studytrakt.app.ui.DayActivity
import com.studytrakt.app.ui.StatisticsState
import com.studytrakt.app.ui.components.ActiveStudySessionBanner
import com.studytrakt.app.ui.components.GlassCard
import com.studytrakt.app.ui.components.TraktProgressBar
import com.studytrakt.app.ui.components.formatDurationSeconds
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgElevated
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.StatusCanceled
import com.studytrakt.app.ui.theme.StatusDone
import com.studytrakt.app.ui.theme.StatusNotStarted
import com.studytrakt.app.ui.theme.StatusUpTo
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed

@Composable
fun StatisticsScreen(
    state: StatisticsState,
    activeSession: StudySessionEntity?,
    onStopSession: () -> Unit
) {
    val localBackdrop = rememberLayerBackdrop()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .layerBackdrop(localBackdrop)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Statistics",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Reached progress, completed study, and recorded sessions",
                    style = MaterialTheme.typography.bodyMedium
                )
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
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        label = "Subjects",
                        value = state.totalSubjects.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        label = "Seasons",
                        value = state.totalSeasons.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        label = "Applicable",
                        value = state.totalApplicable.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        label = "Completed",
                        value = "${state.completionPercent}%",
                        accent = StatusDone,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        label = "Reached (UP TO)",
                        value = "${state.reachedPercent}%",
                        accent = StatusUpTo,
                        modifier = Modifier.weight(1f)
                    )
                }
                GlassCard(backdrop = localBackdrop) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Recorded Study Time",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = if (state.totalStudySeconds > 0) formatDurationSeconds(state.totalStudySeconds) else "0m",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TraktRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${state.completionPercent}% Done",
                            style = MaterialTheme.typography.titleMedium,
                            color = StatusDone
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusCountPill("Reached", state.reachedCount, StatusUpTo, Modifier.weight(1f))
                StatusCountPill("Done", state.completedCount, StatusDone, Modifier.weight(1f))
                StatusCountPill("Remaining", state.remainingCount, StatusNotStarted, Modifier.weight(1f))
                StatusCountPill("Canceled", state.canceledCount, StatusCanceled, Modifier.weight(1f))
            }
        }

        item {
            WeeklyActivityCard(
                days = state.weeklyActivity,
                monthlyTotal = state.monthlyActivityCount
            )
        }

        item {
            Text(
                text = "Subject & Season Progress",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (state.subjectProgress.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Add subjects and episodes to see progress breakdown.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(state.subjectProgress, key = { it.subject.id }) { swl ->
                SubjectProgressRow(item = swl)
            }
        }
    }
}

@Composable
private fun StatMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.onBackground
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatusCountPill(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BgCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeeklyActivityCard(
    days: List<DayActivity>,
    monthlyTotal: Int
) {
    val maxCount = (days.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weekly Study Activity",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "7d: ${days.sumOf { it.count }} · 30d: $monthlyTotal",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEach { day ->
                    val ratio = day.count.toFloat() / maxCount.toFloat()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (day.count > 0) {
                            Text(
                                text = day.count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height((12 + (ratio * 64)).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(if (day.count > 0) TraktRed else BgElevated)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = day.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectProgressRow(item: SubjectWithLectures) {
    val color = Color(item.subject.coverColorHex)
    val m = item.metrics
    Surface(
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
                Text(
                    text = item.subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${m.completedCount}/${m.totalApplicable} done (${m.completionPercent}%) · Reached ${m.reachedCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = color
                )
            }
            TraktProgressBar(
                progress = m.completionFraction,
                color = color
            )
            item.orderedSeasons.forEach { seasonData ->
                val sm = seasonData.metrics
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "S${seasonData.season.number.toString().padStart(2, '0')} · ${seasonData.season.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${sm.completedCount}/${sm.totalApplicable} done · ${sm.remainingCount} rem",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}
