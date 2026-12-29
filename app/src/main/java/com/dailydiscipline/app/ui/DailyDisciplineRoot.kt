package com.dailydiscipline.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.ui.screens.GoalsScreen
import com.dailydiscipline.app.ui.screens.HabitEditorSheet
import com.dailydiscipline.app.ui.screens.HabitHistorySheet
import com.dailydiscipline.app.ui.screens.HabitsScreen
import com.dailydiscipline.app.ui.screens.HomeScreen
import com.dailydiscipline.app.ui.screens.JournalScreen
import com.dailydiscipline.app.ui.screens.ProfileSettingsScreen
import com.dailydiscipline.app.ui.screens.ProgressScreen
import com.dailydiscipline.app.ui.screens.RoutineScreen
import com.dailydiscipline.app.ui.theme.DailyDisciplineTheme
import com.dailydiscipline.app.ui.theme.DisciplineTheme

private enum class AppRoute(val route: String, val label: String, val icon: ImageVector? = null) {
    HOME("home", "Home", Icons.Rounded.Home),
    HABITS("habits", "Habits", Icons.Rounded.CheckCircle),
    ROUTINE("routine", "Routine", Icons.Rounded.Schedule),
    PROGRESS("progress", "Progress", Icons.Rounded.BarChart),
    PROFILE("profile", "Profile", Icons.Rounded.Person),
    JOURNAL("journal", "Journal"),
    GOALS("goals", "Goals");

    companion object {
        val bottomTabs = listOf(HOME, HABITS, ROUTINE, PROGRESS, PROFILE)
    }
}

@Composable
fun DailyDisciplineRoot(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var showHabitEditor by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }
    var historyHabit by remember { mutableStateOf<HabitEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navigateToTab: (AppRoute) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = currentRoute in AppRoute.bottomTabs.map { it.route }

    DailyDisciplineTheme(themeMode = state.settings.themeMode) {
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val ext = DisciplineTheme.colors
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp,
                            shadowElevation = 8.dp,
                            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                        ) {
                            NavigationBar(
                                modifier = Modifier.navigationBarsPadding(),
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                AppRoute.bottomTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tab.icon!!,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ext.accentPurple,
                                            selectedTextColor = ext.accentPurple,
                                            indicatorColor = ext.accentPurpleSoft,
                                            unselectedIconColor = ext.mutedText,
                                            unselectedTextColor = ext.mutedText
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = AppRoute.HOME.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp),
                    enterTransition = { fadeIn(tween(220)) },
                    exitTransition = { fadeOut(tween(180)) }
                ) {
                    composable(AppRoute.HOME.route) {
                        HomeScreen(
                            modifier = Modifier.statusBarsPadding(),
                            state = state,
                            onToggleHabitCompleted = { viewModel.toggleHabitCompleted(it) },
                            onToggleHabitSkipped = { viewModel.toggleHabitSkipped(it) },
                            onHabitClick = { historyHabit = it },
                            onQuickAddHabit = {
                                editingHabit = null
                                showHabitEditor = true
                            },
                            onNavigateToHabits = { navigateToTab(AppRoute.HABITS) },
                            onNavigateToRoutine = { navigateToTab(AppRoute.ROUTINE) },
                            onNavigateToJournal = { navController.navigate(AppRoute.JOURNAL.route) },
                            onNavigateToGoals = { navController.navigate(AppRoute.GOALS.route) },
                            onCycleQuote = { viewModel.cycleQuote() },
                            onToggleRoutineCompleted = { viewModel.toggleRoutineCompleted(it) }
                        )
                    }

                    composable(AppRoute.HABITS.route) {
                        HabitsScreen(
                            modifier = Modifier.statusBarsPadding(),
                            state = state,
                            onAddHabit = {
                                editingHabit = null
                                showHabitEditor = true
                            },
                            onEditHabit = {
                                editingHabit = it
                                showHabitEditor = true
                            },
                            onDeleteHabit = { viewModel.deleteHabit(it) },
                            onToggleActive = { viewModel.toggleHabitActive(it) },
                            onToggleCompleteToday = { viewModel.toggleHabitCompleted(it) },
                            onToggleSkipToday = { viewModel.toggleHabitSkipped(it) },
                            onViewHistory = { historyHabit = it }
                        )
                    }

                    composable(AppRoute.ROUTINE.route) {
                        RoutineScreen(
                            modifier = Modifier.statusBarsPadding(),
                            state = state,
                            onToggleRoutineCompleted = { viewModel.toggleRoutineCompleted(it) },
                            onSaveRoutineItem = { viewModel.saveRoutineItem(it) },
                            onDeleteRoutineItem = { viewModel.deleteRoutineItem(it) },
                            onResetRoutineToDefault = { viewModel.resetRoutineToDefault() }
                        )
                    }

                    composable(AppRoute.PROGRESS.route) {
                        ProgressScreen(
                            modifier = Modifier.statusBarsPadding(),
                            state = state,
                            onToggleHabitOnDate = { habitId, date ->
                                viewModel.toggleHabitCompleted(habitId, date)
                            }
                        )
                    }

                    composable(AppRoute.PROFILE.route) {
                        ProfileSettingsScreen(
                            modifier = Modifier.statusBarsPadding(),
                            state = state,
                            onUpdateProfile = { name, motto -> viewModel.updateProfile(name, motto) },
                            onSetThemeMode = { viewModel.setThemeMode(it) },
                            onSetStartOfWeek = { viewModel.setStartOfWeek(it) },
                            onSetDailyResetTime = { h, m -> viewModel.setDailyResetTime(h, m) },
                            onSetNotificationsEnabled = { viewModel.setNotificationsEnabled(it) },
                            onSetHabitRemindersEnabled = { viewModel.setHabitRemindersEnabled(it) },
                            onSetRoutineRemindersEnabled = { viewModel.setRoutineRemindersEnabled(it) },
                            onSetNotificationSound = { viewModel.setNotificationSound(it) },
                            onSetVibrationEnabled = { viewModel.setVibrationEnabled(it) },
                            onSendTestNotification = { viewModel.sendTestNotification() },
                            onExportBackupJson = { viewModel.exportBackupJson() },
                            onRestoreBackupJson = { viewModel.restoreBackupJson(it) },
                            onResetAppData = { viewModel.resetAllData(it) },
                            onNavigateToJournal = { navController.navigate(AppRoute.JOURNAL.route) },
                            onNavigateToGoals = { navController.navigate(AppRoute.GOALS.route) },
                            onMessage = { viewModel.notifyMessage(it) }
                        )
                    }

                    composable(
                        route = AppRoute.JOURNAL.route,
                        enterTransition = {
                            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(250)) + fadeIn(tween(200))
                        },
                        exitTransition = {
                            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(250)) + fadeOut(tween(150))
                        }
                    ) {
                        JournalScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSaveEntry = { viewModel.saveJournalEntry(it) },
                            onDeleteEntry = { viewModel.deleteJournalEntry(it) }
                        )
                    }

                    composable(
                        route = AppRoute.GOALS.route,
                        enterTransition = {
                            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(250)) + fadeIn(tween(200))
                        },
                        exitTransition = {
                            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(250)) + fadeOut(tween(150))
                        }
                    ) {
                        GoalsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSaveGoal = { viewModel.saveGoal(it) },
                            onIncrementGoal = { goal, delta -> viewModel.incrementGoal(goal, delta) },
                            onDeleteGoal = { viewModel.deleteGoal(it) }
                        )
                    }
                }
            }

            if (showHabitEditor) {
                HabitEditorSheet(
                    existingHabit = editingHabit,
                    defaultStartDate = state.today,
                    onDismiss = { showHabitEditor = false },
                    onSave = {
                        viewModel.saveHabit(it)
                        showHabitEditor = false
                    }
                )
            }

            historyHabit?.let { habit ->
                val latestHabit = state.allHabits.firstOrNull { it.id == habit.id } ?: habit
                val stats = remember(latestHabit, state.allHabitLogs, state.today) {
                    com.dailydiscipline.app.domain.analytics.StatsCalculator.computeHabitStats(
                        latestHabit,
                        state.allHabitLogs,
                        state.today
                    )
                }
                HabitHistorySheet(
                    habit = latestHabit,
                    stats = stats,
                    allLogs = state.allHabitLogs,
                    today = state.today,
                    onDismiss = { historyHabit = null },
                    onToggleDate = { date -> viewModel.toggleHabitCompleted(latestHabit.id, date) },
                    onEdit = {
                        historyHabit = null
                        editingHabit = latestHabit
                        showHabitEditor = true
                    }
                )
            }
        }
    }
}
