package com.studytrakt.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.studytrakt.app.ui.StudyTraktViewModel
import com.studytrakt.app.ui.components.GlassNavigationBar
import com.studytrakt.app.ui.components.GlassNavigationItem
import com.studytrakt.app.ui.screens.DashboardScreen
import com.studytrakt.app.ui.screens.EpisodeDetailScreen
import com.studytrakt.app.ui.screens.HistoryScreen
import com.studytrakt.app.ui.screens.SeasonDetailScreen
import com.studytrakt.app.ui.screens.StatisticsScreen
import com.studytrakt.app.ui.screens.SubjectDetailScreen
import com.studytrakt.app.ui.theme.BgPrimary
import com.studytrakt.app.ui.theme.StudyTraktTheme
import com.studytrakt.app.ui.theme.TextMuted
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TraktRed
import com.studytrakt.app.ui.theme.TraktRedSoft

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as StudyTraktApp
        setContent {
            StudyTraktTheme {
                val vm: StudyTraktViewModel = viewModel(
                    factory = StudyTraktViewModel.Factory(app.repository)
                )
                StudyTraktRoot(viewModel = vm)
            }
        }
    }
}

private enum class TopTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", "Subjects", Icons.Default.Movie),
    HISTORY("history", "History", Icons.Default.History),
    STATS("stats", "Stats", Icons.Default.BarChart)
}

@Composable
private fun StudyTraktRoot(viewModel: StudyTraktViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = TopTab.entries.any { it.route == currentRoute }
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val backdrop = rememberLayerBackdrop()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
    ) {
        NavHost(
            navController = navController,
            startDestination = TopTab.DASHBOARD.route,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        ) {
            composable(TopTab.DASHBOARD.route) {
                val state by viewModel.dashboardState.collectAsStateWithLifecycle()
                Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    DashboardScreen(
                        state = state,
                        activeSession = activeSession,
                        onStopSession = viewModel::stopActiveStudySession,
                        onOpenSubject = { subjectId ->
                            navController.navigate("subject/$subjectId")
                        },
                        onOpenEpisode = { lectureId ->
                            navController.navigate("episode/$lectureId")
                        },
                        onAddSubject = { name, desc, teacher, assistant, dept, semester, color, poster, backdrop ->
                            viewModel.saveSubject(
                                name = name,
                                description = desc,
                                teacherName = teacher,
                                assistantName = assistant,
                                department = dept,
                                semester = semester,
                                coverColorHex = color,
                                posterUri = poster,
                                backdropUri = backdrop
                            )
                        },
                        onChangeLectureStatus = viewModel::changeLectureStatus
                    )
                }
            }

            composable(TopTab.HISTORY.route) {
                val history by viewModel.filteredHistory.collectAsStateWithLifecycle()
                val filter by viewModel.historyFilter.collectAsStateWithLifecycle()
                Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    HistoryScreen(
                        history = history,
                        selectedFilter = filter,
                        onSelectFilter = viewModel::setHistoryFilter,
                        onOpenEpisode = { lectureId ->
                            navController.navigate("episode/$lectureId")
                        }
                    )
                }
            }

            composable(TopTab.STATS.route) {
                val stats by viewModel.statisticsState.collectAsStateWithLifecycle()
                Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    StatisticsScreen(
                        state = stats,
                        activeSession = activeSession,
                        onStopSession = viewModel::stopActiveStudySession
                    )
                }
            }

            composable(
                route = "subject/{subjectId}",
                arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
            ) { entry ->
                val subjectId = entry.arguments?.getLong("subjectId") ?: 0L
                val subjectWithLectures by viewModel.observeSubject(subjectId)
                    .collectAsStateWithLifecycle(initialValue = null)

                SubjectDetailScreen(
                    subjectWithLectures = subjectWithLectures,
                    activeSession = activeSession,
                    onBack = { navController.popBackStack() },
                    onOpenSeason = { subjId, seasonId ->
                        navController.navigate("season/$subjId/$seasonId")
                    },
                    onStartSession = { subjId -> viewModel.startStudySession(subjId, null) },
                    onStopSession = viewModel::stopActiveStudySession,
                    onMarkAllStatus = viewModel::markAllSubjectLecturesStatus,
                    onUpdateSubject = { subj, name, desc, teacher, assistant, dept, semester, color, poster, backdrop ->
                        viewModel.saveSubject(
                            id = subj.id,
                            name = name,
                            description = desc,
                            teacherName = teacher,
                            assistantName = assistant,
                            department = dept,
                            semester = semester,
                            coverColorHex = color,
                            posterUri = poster,
                            backdropUri = backdrop,
                            rating = subj.rating,
                            notes = subj.notes
                        )
                    },
                    onUpdateSubjectRatingAndNotes = viewModel::updateSubjectRatingAndNotes,
                    onDeleteSubject = { subj ->
                        viewModel.deleteSubject(subj) {
                            navController.popBackStack()
                        }
                    },
                    getNextSeasonNumber = { viewModel.getNextSeasonNumber(subjectId) },
                    onSaveSeason = { id, number, title, desc, poster ->
                        viewModel.saveSeason(
                            id = id,
                            subjectId = subjectId,
                            number = number,
                            title = title,
                            description = desc,
                            posterUri = poster
                        )
                    },
                    onDeleteSeason = viewModel::deleteSeason,
                    onSaveSourceLink = { id, title, url, kind ->
                        viewModel.saveSourceLink(
                            id = id,
                            subjectId = subjectId,
                            seasonId = null,
                            lectureId = null,
                            title = title,
                            url = url,
                            kind = kind
                        )
                    },
                    onDeleteSourceLink = viewModel::deleteSourceLink
                )
            }

            composable(
                route = "season/{subjectId}/{seasonId}",
                arguments = listOf(
                    navArgument("subjectId") { type = NavType.LongType },
                    navArgument("seasonId") { type = NavType.LongType }
                )
            ) { entry ->
                val subjectId = entry.arguments?.getLong("subjectId") ?: 0L
                val initialSeasonId = entry.arguments?.getLong("seasonId") ?: 0L
                var activeSeasonId by remember(initialSeasonId) { mutableLongStateOf(initialSeasonId) }

                val subjectWithLectures by viewModel.observeSubject(subjectId)
                    .collectAsStateWithLifecycle(initialValue = null)
                val seasonLinks by viewModel.observeSeasonLinks(activeSeasonId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                SeasonDetailScreen(
                    subjectWithLectures = subjectWithLectures,
                    initialSeasonId = initialSeasonId,
                    seasonLinks = seasonLinks,
                    onSeasonSelected = { activeSeasonId = it },
                    onBack = { navController.popBackStack() },
                    onOpenEpisode = { lectureId ->
                        navController.navigate("episode/$lectureId")
                    },
                    onSaveSeason = { id, number, title, desc, poster ->
                        viewModel.saveSeason(
                            id = id,
                            subjectId = subjectId,
                            number = number,
                            title = title,
                            description = desc,
                            posterUri = poster
                        )
                    },
                    onUpdateSeasonReview = viewModel::updateSeasonRatingAndNotes,
                    onDeleteSeason = { season ->
                        viewModel.deleteSeason(season)
                    },
                    getNextLectureNumber = { seasonId -> viewModel.getNextLectureNumber(seasonId) },
                    onSaveLecture = { id, seasonId, number, title, duration, overview, inst, asst, thumb, attach ->
                        viewModel.saveLecture(
                            id = id,
                            subjectId = subjectId,
                            seasonId = seasonId,
                            number = number,
                            title = title,
                            durationMinutes = duration,
                            overview = overview,
                            instructorName = inst,
                            assistantName = asst,
                            thumbnailUri = thumb,
                            attachmentNote = attach
                        )
                    },
                    onDeleteLecture = { lec -> viewModel.deleteLecture(lec) },
                    onChangeLectureStatus = viewModel::changeLectureStatus,
                    onMoveLecture = viewModel::moveLecture,
                    onSaveSeasonLink = { id, seasonId, title, url, kind ->
                        viewModel.saveSourceLink(
                            id = id,
                            subjectId = subjectId,
                            seasonId = seasonId,
                            lectureId = null,
                            title = title,
                            url = url,
                            kind = kind
                        )
                    },
                    onDeleteSourceLink = viewModel::deleteSourceLink
                )
            }

            composable(
                route = "episode/{lectureId}",
                arguments = listOf(navArgument("lectureId") { type = NavType.LongType })
            ) { entry ->
                val lectureId = entry.arguments?.getLong("lectureId") ?: 0L
                val episodeData by viewModel.observeEpisodeDetails(lectureId)
                    .collectAsStateWithLifecycle(initialValue = null)

                EpisodeDetailScreen(
                    data = episodeData,
                    activeSession = activeSession,
                    onBack = { navController.popBackStack() },
                    onStartSession = { subjId, lecId -> viewModel.startStudySession(subjId, lecId) },
                    onStopSession = viewModel::stopActiveStudySession,
                    onChangeStatus = viewModel::changeLectureStatus,
                    onUpdateLecture = { lec, num, title, dur, overview, inst, asst, thumb, attach ->
                        viewModel.saveLecture(
                            id = lec.id,
                            subjectId = lec.subjectId,
                            seasonId = lec.seasonId,
                            number = num,
                            title = title,
                            durationMinutes = dur,
                            overview = overview,
                            instructorName = inst,
                            assistantName = asst,
                            thumbnailUri = thumb,
                            rating = lec.rating,
                            notes = lec.notes,
                            attachmentNote = attach
                        )
                    },
                    onUpdateRatingAndNotes = viewModel::updateLectureRatingAndNotes,
                    onDeleteLecture = { lec ->
                        viewModel.deleteLecture(lec) {
                            navController.popBackStack()
                        }
                    },
                    onSaveLink = { id, title, url, kind ->
                        val subjId = episodeData?.subject?.id
                        viewModel.saveSourceLink(
                            id = id,
                            subjectId = subjId,
                            lectureId = lectureId,
                            title = title,
                            url = url,
                            kind = kind
                        )
                    },
                    onDeleteLink = viewModel::deleteSourceLink
                )
            }
        }

        if (showBottomBar) {
            GlassNavigationBar(
                backdrop = backdrop,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                TopTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    GlassNavigationItem(
                        selected = selected,
                        label = tab.label,
                        icon = tab.icon,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo(TopTab.DASHBOARD.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
