package com.studytrakt.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.studytrakt.app.data.LectureStatus

val BgPrimary = Color(0xFF0B0D12)
val BgSurface = Color(0xFF12161F)
val BgCard = Color(0xFF171C27)
val BgElevated = Color(0xFF1E2432)
val BorderSubtle = Color(0xFF283042)

val TraktRed = Color(0xFFED1C24)
val TraktRedSoft = Color(0x33ED1C24)
val TextPrimary = Color(0xFFF3F5F8)
val TextSecondary = Color(0xFF9BA4B5)
val TextMuted = Color(0xFF6B7486)

val StatusNotStarted = Color(0xFF6B7486)
val StatusUpTo = Color(0xFF7C4DFF)
val StatusDone = Color(0xFF22C55E)
val StatusCanceled = Color(0xFFEF4444)

// Legacy aliases kept for chart/status consistency
val StatusWatched = Color(0xFF3B82F6)
val StatusStudied = Color(0xFFF59E0B)
val StatusCompleted = StatusDone
val StatusRewatch = Color(0xFFA855F7)

val SubjectPosterPalette = listOf(
    0xFFED1C24L, // Trakt Crimson
    0xFF2563EBL, // Cobalt Blue
    0xFF059669L, // Emerald
    0xFFD97706L, // Amber
    0xFF7C3AEDL, // Violet
    0xFFDB2777L, // Rose
    0xFF0891B2L, // Cyan
    0xFF4F46E5L  // Indigo
)

fun LectureStatus.accentColor(): Color = when (this) {
    LectureStatus.NOT_STARTED -> StatusNotStarted
    LectureStatus.UP_TO -> StatusUpTo
    LectureStatus.DONE -> StatusDone
    LectureStatus.CANCELED -> StatusCanceled
}

fun statusAccentColorFromRaw(raw: String): Color = when (raw) {
    "UP_TO" -> StatusUpTo
    "DONE", "COMPLETED" -> StatusDone
    "CANCELED" -> StatusCanceled
    "WATCHED" -> StatusWatched
    "STUDIED" -> StatusStudied
    "REWATCH" -> StatusRewatch
    else -> StatusNotStarted
}
