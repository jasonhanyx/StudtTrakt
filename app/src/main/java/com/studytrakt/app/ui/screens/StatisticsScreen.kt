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
import com.studytrakt.app.data.SubjectWithLectures
import com.studytrakt.app.ui.DayActivity
import com.studytrakt.app.ui.StatisticsState
import com.studytrakt.app.ui.components.TraktProgressBar
import com.studytrakt.app.ui.components.formatMinutes
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgElevated
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.StatusCompleted
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed

@Composable
fun StatisticsScreen(state: StatisticsState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Statistics",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Overview of your academic progress",
                    style = MaterialTheme.typography.bodyMedium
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
                        label = "Total Subjects",
                        value = state.totalSubjects.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        label = "Total Lectures",
                        value = state.totalLectures.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        label = "Completed",
                        value = "${state.completedLectures} (${state.overallPercent}%)",
                        accent = StatusCompleted,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        label = "Study Time",
                        value = if (state.completedStudyMinutes > 0) formatMinutes(state.completedStudyMinutes) else "—",
                        accent = TraktRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            WeeklyActivityCard(days = state.weeklyActivity)
        }

        item {
            Text(
                text = "Subject Progress",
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
                        text = "Add subjects and lectures to see subject-specific progress.",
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
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WeeklyActivityCard(days: List<DayActivity>) {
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
                    text = "${days.sumOf { it.count }} events",
                    style = MaterialTheme.typography.labelMedium,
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
                    text = "${item.completedLectures}/${item.totalLectures} (${item.completionPercent}%)",
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
            }
            TraktProgressBar(
                progress = item.completionFraction,
                color = color
            )
        }
    }
}
