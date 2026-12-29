package com.dailydiscipline.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailydiscipline.app.domain.analytics.StatsCalculator
import com.dailydiscipline.app.domain.model.DayCalendarState
import com.dailydiscipline.app.domain.model.HabitStatus
import com.dailydiscipline.app.ui.AppUiState
import com.dailydiscipline.app.ui.components.AnimatedProgressRing
import com.dailydiscipline.app.ui.components.DisciplineCard
import com.dailydiscipline.app.ui.components.EmptyStateCard
import com.dailydiscipline.app.ui.components.HabitIconBadge
import com.dailydiscipline.app.ui.components.MonthlyTrendChart
import com.dailydiscipline.app.ui.components.SectionHeader
import com.dailydiscipline.app.ui.components.WeeklyBarChart
import com.dailydiscipline.app.ui.theme.DisciplineTheme
import com.dailydiscipline.app.util.DateUtils
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private enum class ProgressTab(val label: String) {
    OVERVIEW("Overview"),
    CALENDAR("Calendar"),
    REPORTS("Reports")
}

@Composable
fun ProgressScreen(
    state: AppUiState,
    onToggleHabitOnDate: (Long, LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = DisciplineTheme.colors
    var activeTab by remember { mutableStateOf(ProgressTab.OVERVIEW) }
    var displayedMonth by remember { mutableStateOf(YearMonth.from(state.today)) }
    var selectedDate by remember { mutableStateOf(state.today) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Text(
                text = "Progress & Analytics",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Track streaks, calendar history, and growth insights",
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText
            )
            Spacer(Modifier.height(14.dp))

            // Segmented Tabs
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ProgressTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (selected) 2.dp else 0.dp,
                            onClick = { activeTab = tab }
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) ext.accentPurple else ext.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        when (activeTab) {
            ProgressTab.OVERVIEW -> OverviewTabContent(state)
            ProgressTab.CALENDAR -> CalendarTabContent(
                state = state,
                displayedMonth = displayedMonth,
                selectedDate = selectedDate,
                onPreviousMonth = { displayedMonth = displayedMonth.minusMonths(1) },
                onNextMonth = { displayedMonth = displayedMonth.plusMonths(1) },
                onSelectDate = { selectedDate = it },
                onToggleHabitOnDate = onToggleHabitOnDate
            )
            ProgressTab.REPORTS -> ReportsTabContent(state)
        }
    }
}

@Composable
private fun OverviewTabContent(state: AppUiState) {
    val ext = DisciplineTheme.colors
    val report = state.report

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Key Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStatCard(
                    modifier = Modifier.weight(1f),
                    label = "Current Streak",
                    value = "${report.currentOverallStreak} days",
                    icon = Icons.Rounded.LocalFireDepartment,
                    accent = ext.accentAmber
                )
                MetricStatCard(
                    modifier = Modifier.weight(1f),
                    label = "Longest Streak",
                    value = "${report.longestOverallStreak} days",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = ext.accentPurple
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStatCard(
                    modifier = Modifier.weight(1f),
                    label = "Total Completed",
                    value = "${report.totalCompletedAllTime}",
                    icon = Icons.Rounded.CheckCircle,
                    accent = ext.accentGreen
                )
                MetricStatCard(
                    modifier = Modifier.weight(1f),
                    label = "This Week",
                    value = "${report.weeklyPerformance}%",
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    accent = ext.accentCyan
                )
            }
        }

        // Weekly Bar Chart
        item {
            DisciplineCard(contentPadding = 16.dp) {
                SectionHeader(title = "Weekly Progress")
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Completion rate per day this week",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                Spacer(Modifier.height(14.dp))
                WeeklyBarChart(bars = report.weeklyBars)
            }
        }

        // Monthly Trend Chart
        item {
            DisciplineCard(contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Monthly Trend", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${report.monthlyPerformance}% avg",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.accentPurple
                    )
                }
                Spacer(Modifier.height(12.dp))
                MonthlyTrendChart(bars = report.monthlyBars)
            }
        }

        // Habit-wise Success Rate
        item {
            SectionHeader(title = "Habit-wise Success Rate")
        }

        if (report.habitStatsList.isEmpty()) {
            item {
                EmptyStateCard(
                    iconName = "flag",
                    title = "No habit data yet",
                    subtitle = "Complete your daily habits to see detailed success rates."
                )
            }
        } else {
            items(report.habitStatsList, key = { "stat_${it.habit.id}" }) { stat ->
                DisciplineCard(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HabitIconBadge(stat.habit.iconName, stat.habit.colorHex, size = 40.dp, iconSize = 20.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stat.habit.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${stat.successRate}%",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (stat.successRate >= 70) ext.accentGreen else ext.accentPurple
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (stat.successRate / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(stat.habit.colorHex),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = "${stat.completedCount} done • ${stat.missedCount} missed • ${stat.currentStreak}d streak (best ${stat.longestStreak}d)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarTabContent(
    state: AppUiState,
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onToggleHabitOnDate: (Long, LocalDate) -> Unit
) {
    val ext = DisciplineTheme.colors
    val startOfWeek = state.settings.startOfWeek
    val gridCells = remember(displayedMonth, startOfWeek) {
        DateUtils.getMonthGridDates(displayedMonth, startOfWeek)
    }
    val monthStates = remember(displayedMonth, state.allHabits, state.allHabitLogs, state.today) {
        StatsCalculator.computeCalendarStates(displayedMonth, state.allHabits, state.allHabitLogs, state.today)
    }
    val orderedHeaders = remember(startOfWeek) { DateUtils.orderedWeekDays(startOfWeek) }

    val selectedIso = DateUtils.toIsoDate(selectedDate)
    val scheduledForSelected = remember(state.allHabits, selectedDate) {
        StatsCalculator.scheduledHabitsForDate(state.allHabits, selectedDate)
    }
    val selectedLogMap = remember(state.allHabitLogs, selectedIso) {
        state.allHabitLogs.filter { it.date == selectedIso }.associateBy { it.habitId }
    }
    val selectedSummary = remember(state.allHabits, state.allHabitLogs, selectedDate) {
        StatsCalculator.computeDailyProgress(state.allHabits, state.allHabitLogs, selectedDate)
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DisciplineCard(contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPreviousMonth) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Text(
                        text = DateUtils.formatMonthYear(displayedMonth),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onNextMonth) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    orderedHeaders.forEach { day ->
                        Text(
                            text = day.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    gridCells.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { date ->
                                if (date == null) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val cellState = monthStates[date] ?: DayCalendarState.EMPTY
                                    val isSelected = date == selectedDate
                                    val isToday = date == state.today
                                    val bgColor = when (cellState) {
                                        DayCalendarState.COMPLETED -> ext.accentGreen
                                        DayCalendarState.PARTIAL -> ext.accentPurple.copy(alpha = 0.35f)
                                        DayCalendarState.MISSED -> ext.accentRed.copy(alpha = 0.25f)
                                        DayCalendarState.EMPTY, DayCalendarState.FUTURE -> Color.Transparent
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bgColor)
                                            .border(
                                                width = when {
                                                    isSelected -> 2.dp
                                                    isToday -> 1.5.dp
                                                    else -> 0.dp
                                                },
                                                color = when {
                                                    isSelected -> ext.accentPurple
                                                    isToday -> ext.accentGreen
                                                    else -> Color.Transparent
                                                },
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSelectDate(date) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${date.dayOfMonth}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = when {
                                                cellState == DayCalendarState.COMPLETED -> Color.White
                                                cellState == DayCalendarState.FUTURE -> ext.mutedText.copy(alpha = 0.45f)
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CalendarLegendDot("Completed", ext.accentGreen)
                    CalendarLegendDot("Partial", ext.accentPurple.copy(alpha = 0.6f))
                    CalendarLegendDot("Missed", ext.accentRed.copy(alpha = 0.6f))
                }
            }
        }

        // Selected Date History
        item {
            SectionHeader(
                title = DateUtils.formatShortDate(selectedDate) + if (selectedDate == state.today) " (Today)" else "",
                actionLabel = "${selectedSummary.completed}/${selectedSummary.totalScheduled} done"
            )
        }

        if (scheduledForSelected.isEmpty()) {
            item {
                EmptyStateCard(
                    iconName = "schedule",
                    title = "No habits scheduled",
                    subtitle = "No active habits were scheduled on ${DateUtils.formatDisplayDate(selectedDate)}."
                )
            }
        } else {
            items(scheduledForSelected, key = { "cal_habit_${selectedIso}_${it.id}" }) { habit ->
                val status = HabitStatus.fromCode(selectedLogMap[habit.id]?.status)
                val isDone = status == HabitStatus.COMPLETED
                val isSkipped = status == HabitStatus.SKIPPED
                val canToggle = !selectedDate.isAfter(state.today)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    onClick = { if (canToggle) onToggleHabitOnDate(habit.id, selectedDate) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HabitIconBadge(habit.iconName, habit.colorHex, size = 38.dp, iconSize = 18.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            Text(
                                text = when {
                                    isDone -> "Completed"
                                    isSkipped -> "Skipped"
                                    selectedDate.isAfter(state.today) -> "Upcoming"
                                    else -> "Missed • tap to mark done"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isDone -> ext.accentGreen
                                    isSkipped -> ext.accentAmber
                                    selectedDate.isAfter(state.today) -> ext.mutedText
                                    else -> ext.accentRed
                                }
                            )
                        }
                        if (isDone) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = ext.accentGreen)
                        } else if (isSkipped) {
                            Icon(Icons.Rounded.FastForward, contentDescription = null, tint = ext.accentAmber)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportsTabContent(state: AppUiState) {
    val ext = DisciplineTheme.colors
    val report = state.report
    val weekDelta = report.weeklyPerformance - report.previousWeekPerformance

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Consistency Score Hero
        item {
            DisciplineCard(contentPadding = 20.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONSISTENCY SCORE",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.accentPurple
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = when {
                                report.consistencyScore >= 85 -> "Elite Discipline"
                                report.consistencyScore >= 65 -> "Strong Momentum"
                                report.consistencyScore >= 40 -> "Building Consistency"
                                else -> "Fresh Start"
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Combines 30-day average (65%), weekly score (25%), and streak bonus (10%).",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    AnimatedProgressRing(
                        percentage = report.consistencyScore,
                        size = 102.dp,
                        strokeWidth = 10.dp,
                        subtitle = "/100",
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        subtitleColor = ext.mutedText
                    )
                }
            }
        }

        // Performance comparison
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStatCard(
                    modifier = Modifier.weight(1f),
                    label = "Weekly Avg",
                    value = "${report.weeklyPerformance}%",
                    subtitle = if (weekDelta >= 0) "+$weekDelta% vs last wk" else "$weekDelta% vs last wk",
                    icon = if (weekDelta >= 0) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                    accent = if (weekDelta >= 0) ext.accentGreen else ext.accentAmber
                )
                MetricStatCard(
                    modifier = Modifier.weight(1f),
                    label = "Monthly Avg",
                    value = "${report.monthlyPerformance}%",
                    subtitle = "${report.totalCompletedAllTime} total done",
                    icon = Icons.Rounded.CheckCircle,
                    accent = ext.accentPurple
                )
            }
        }

        // Best & Most Missed Habit
        item {
            DisciplineCard(contentPadding = 16.dp) {
                Text("Best-Performing Habit", style = MaterialTheme.typography.titleSmall, color = ext.accentGreen)
                Spacer(Modifier.height(10.dp))
                val best = report.bestHabit
                if (best == null) {
                    Text(
                        text = "Complete habits for a few days to discover your strongest habit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HabitIconBadge(best.habit.iconName, best.habit.colorHex, size = 44.dp, iconSize = 22.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(best.habit.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${best.completedCount} completed • ${best.longestStreak}d best streak",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        Text(
                            text = "${best.successRate}%",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.accentGreen
                        )
                    }
                }
            }
        }

        item {
            DisciplineCard(contentPadding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ext.accentAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Needs Most Attention", style = MaterialTheme.typography.titleSmall, color = ext.accentAmber)
                }
                Spacer(Modifier.height(10.dp))
                val missed = report.mostMissedHabit
                if (missed == null) {
                    Text(
                        text = "Zero missed habits! Keep up the remarkable consistency.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HabitIconBadge(missed.habit.iconName, missed.habit.colorHex, size = 44.dp, iconSize = 22.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(missed.habit.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${missed.missedCount} missed • Try adjusting its reminder time",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        Text(
                            text = "${missed.successRate}%",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = ext.accentRed
                        )
                    }
                }
            }
        }

        // Category Breakdown
        if (report.categoryStats.isNotEmpty()) {
            item {
                DisciplineCard(contentPadding = 16.dp) {
                    Text("Performance by Category", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        report.categoryStats.forEach { catStat ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(catStat.category.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${catStat.percentage}% (${catStat.completedCount}/${catStat.totalScheduled})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.mutedText
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { (catStat.percentage / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(catStat.category.colorHex),
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    DisciplineCard(modifier = modifier, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = DisciplineTheme.colors.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
private fun CalendarLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = DisciplineTheme.colors.mutedText)
    }
}
