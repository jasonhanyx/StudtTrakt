package com.studytrakt.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.StudySessionEntity
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgElevated
import com.studytrakt.app.ui.theme.BgSurface
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed
import com.studytrakt.app.ui.theme.accentColor
import com.studytrakt.app.ui.theme.statusAccentColorFromRaw
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TraktRed
                )
            }
        }
    }
}

@Composable
fun TraktCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val border = BorderStroke(1.dp, BorderSubtle)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = BgCard,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = BgCard,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun StatusBadge(
    status: LectureStatus,
    modifier: Modifier = Modifier
) {
    RawStatusBadge(
        label = status.label,
        accent = status.accentColor(),
        modifier = modifier
    )
}

@Composable
fun HistoryStatusBadge(
    rawStatus: String,
    modifier: Modifier = Modifier
) {
    RawStatusBadge(
        label = LectureStatus.displayLabel(rawStatus),
        accent = statusAccentColorFromRaw(rawStatus),
        modifier = modifier
    )
}

@Composable
private fun RawStatusBadge(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
fun SelectionTopAppBar(
    selectedCount: Int,
    allSelected: Boolean,
    onCancel: () -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onMove: (() -> Unit)? = null,
    onDelete: () -> Unit,
    backdrop: com.kyant.backdrop.backdrops.LayerBackdrop? = null
) {
    GlassFloatingToolbar(
        backdrop = backdrop,
        title = "$selectedCount selected",
        onBack = onCancel,
        navigationIcon = Icons.Default.Close,
        navigationDescription = "Cancel selection",
        modifier = Modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextButton(onClick = if (allSelected) onClear else onSelectAll) {
            Text(
                text = if (allSelected) "Clear" else "All",
                color = TextPrimary,
                style = MaterialTheme.typography.labelMedium
            )
        }
        if (selectedCount == 1 && onEdit != null) {
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit selected", tint = TextPrimary)
            }
        }
        if (selectedCount > 0 && onMove != null) {
            IconButton(onClick = onMove) {
                Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = "Move selected", tint = TextPrimary)
            }
        }
        if (selectedCount > 0) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete selected", tint = TraktRed)
            }
        }
    }
}

@Composable
fun TraktProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
        color = color,
        trackColor = BgElevated
    )
}

@Composable
fun TraktAsyncImage(
    imageUri: String?,
    fallbackColor: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    targetWidthPx: Int = 600,
    targetHeightPx: Int = 900
) {
    val context = LocalContext.current
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(fallbackColor.copy(alpha = 0.9f), fallbackColor.copy(alpha = 0.55f))
            )
        )
    ) {
        if (!imageUri.isNullOrBlank()) {
            val request = remember(imageUri, targetWidthPx, targetHeightPx) {
                ImageRequest.Builder(context)
                    .data(imageUri)
                    .size(targetWidthPx, targetHeightPx)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun RatingPill(
    rating: Float?,
    modifier: Modifier = Modifier
) {
    val display = rating?.let { String.format(Locale.getDefault(), "%.1f/10", it) } ?: "Unrated"
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = BgElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (rating != null) Color(0xFFFBBF24) else TextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = display,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
fun ActiveStudySessionBanner(
    session: StudySessionEntity,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var elapsedSec by remember(session.id) {
        mutableLongStateOf(((System.currentTimeMillis() - session.startedAt) / 1000L).coerceAtLeast(0L))
    }
    LaunchedEffect(session.id) {
        while (true) {
            elapsedSec = ((System.currentTimeMillis() - session.startedAt) / 1000L).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = TraktRed.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, TraktRed.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = TraktRed, modifier = Modifier.size(18.dp))
                Text(
                    text = "Study Session · ${formatDurationSeconds(elapsedSec)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            FilledTonalButton(
                onClick = onStop,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = TraktRed,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Stop", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

fun sourceKindIcon(kind: String): ImageVector = when (kind.uppercase(Locale.ROOT)) {
    "VIDEO" -> Icons.Default.PlayCircle
    "PDF", "SLIDES" -> Icons.Default.PictureAsPdf
    "WEB" -> Icons.Default.Public
    else -> Icons.Default.Link
}

fun openExternalUrl(context: Context, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) {
        Toast.makeText(context, "URL is empty", Toast.LENGTH_SHORT).show()
        return
    }
    val normalized = if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("content://", ignoreCase = true)
    ) {
        trimmed
    } else {
        "https://$trimmed"
    }
    try {
        val uri = Uri.parse(normalized)
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open link: $trimmed", Toast.LENGTH_SHORT).show()
    }
}

fun formatTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun formatMinutes(minutes: Int): String {
    if (minutes <= 0) return "0m"
    val hours = minutes / 60
    val mins = minutes % 60
    return when {
        hours > 0 && mins > 0 -> "${hours}h ${mins}m"
        hours > 0 -> "${hours}h"
        else -> "${mins}m"
    }
}

fun formatDurationSeconds(seconds: Long): String {
    val total = seconds.coerceAtLeast(0L)
    val h = total / 3600L
    val m = (total % 3600L) / 60L
    val s = total % 60L
    return when {
        h > 0 -> String.format(Locale.getDefault(), "%dh %02dm %02ds", h, m, s)
        m > 0 -> String.format(Locale.getDefault(), "%dm %02ds", m, s)
        else -> String.format(Locale.getDefault(), "%ds", s)
    }
}
