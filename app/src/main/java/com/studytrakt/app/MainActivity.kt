package com.studytrakt.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.studytrakt.app.ui.StudyTraktViewModel
import com.studytrakt.app.ui.screens.DashboardScreen
import com.studytrakt.app.ui.screens.HistoryScreen
import com.studytrakt.app.ui.screens.StatisticsScreen
import com.studytrakt.app.ui.screens.SubjectDetailScreen
import com.studytrakt.app.ui.theme.BgPrimary
import com.studytrakt.app.ui.theme.BgSurface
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

    Scaffold(
        containerColor = BgPrimary,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = BgSurface) {
                    TopTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(tab.route) {
                                        popUpTo(TopTab.DASHBOARD.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TraktRed,
                                selectedTextColor = TextPrimary,
                                indicatorColor = TraktRedSoft,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = TopTab.DASHBOARD.route
            ) {
                composable(TopTab.DASHBOARD.route) {
                    val state by viewModel.dashboardState.collectAsStateWithLifecycle()
                    DashboardScreen(
                        state = state,
                        onOpenSubject = { subjectId ->
                            navController.navigate("subject/$subjectId")
                        },
                        onAddSubject = { name, desc, teacher, semester, color ->
                            viewModel.saveSubject(
                                name = name,
                                description = desc,
                                teacherName = teacher,
                                semester = semester,
                                coverColorHex = color
                            )
                        },
                        onChangeLectureStatus = viewModel::changeLectureStatus
                    )
                }
                composable(TopTab.HISTORY.route) {
                    val history by viewModel.filteredHistory.collectAsStateWithLifecycle()
                    val filter by viewModel.historyFilter.collectAsStateWithLifecycle()
                    HistoryScreen(
                        history = history,
                        selectedFilter = filter,
                        onSelectFilter = viewModel::setHistoryFilter
                    )
                }
                composable(TopTab.STATS.route) {
                    val stats by viewModel.statisticsState.collectAsStateWithLifecycle()
                    StatisticsScreen(state = stats)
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
                        onBack = { navController.popBackStack() },
                        onUpdateSubject = { subj, name, desc, teacher, semester, color ->
                            viewModel.saveSubject(
                                id = subj.id,
                                name = name,
                                description = desc,
                                teacherName = teacher,
                                semester = semester,
                                coverColorHex = color
                            )
                        },
                        onDeleteSubject = { subj ->
                            viewModel.deleteSubject(subj) {
                                navController.popBackStack()
                            }
                        },
                        getNextLectureNumber = { viewModel.getNextLectureNumber(subjectId) },
                        onSaveLecture = { id, number, title, duration ->
                            viewModel.saveLecture(
                                id = id,
                                subjectId = subjectId,
                                number = number,
                                title = title,
                                durationMinutes = duration
                            )
                        },
                        onDeleteLecture = viewModel::deleteLecture,
                        onChangeLectureStatus = viewModel::changeLectureStatus,
                        onMoveLecture = viewModel::moveLecture
                    )
                }
            }
        }
    }
}
