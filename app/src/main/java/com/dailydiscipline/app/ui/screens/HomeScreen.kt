package com.dailydiscipline.app.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.domain.model.HabitStatus
import com.dailydiscipline.app.ui.AppUiState
import com.dailydiscipline.app.ui.HabitWithStatus
import com.dailydiscipline.app.ui.components.AnimatedProgressRing
import com.dailydiscipline.app.ui.components.DisciplineCard
import com.dailydiscipline.app.ui.components.EmptyStateCard
import com.dailydiscipline.app.ui.components.HabitIconBadge
import com.dailydiscipline.app.ui.components.IconRegistry
import com.dailydiscipline.app.ui.components.SectionHeader
import com.dailydiscipline.app.ui.theme.DisciplineTheme
import com.dailydiscipline.app.util.DateUtils
import java.time.LocalTime

@Composable
fun HomeScreen(
    state: AppUiState,
    onToggleHabitCompleted: (Long) -> Unit,
    onToggleHabitSkipped: (Long) -> Unit,
    onHabitClick: (HabitEntity) -> Unit,
    onQuickAddHabit: () -> Unit,
    onNavigateToHabits: () -> Unit,
    onNavigateToRoutine: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onCycleQuote: () -> Unit,
    onToggleRoutineCompleted: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = DisciplineTheme.colors
    val now = LocalTime.now()
    val (greeting, greetingSubtitle) = DateUtils.greetingForHour(now.hour)
    val nowMinutes = DateUtils.minutesOfDay(now.hour, now.minute)

    val upcomingRoutines = state.routineItems
        .filter { it.isActive }
        .sortedBy { it.startHour * 60 + it.startMinute }
        .let { all ->
            val fromNow = all.filter { (it.startHour * 60 + it.startMinute) + it.durationMinutes >= nowMinutes }
            if (fromNow.isNotEmpty()) fromNow.take(4) else all.take(4)
        }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onQuickAddHabit,
                containerColor = ext.accentPurple,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Quick Add Habit")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$greeting ${state.settings.userName}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = greetingSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = DateUtils.formatDisplayDate(state.today),
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.accentPurple
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.accentAmber.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ext.accentAmber.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = ext.accentAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${state.report.currentOverallStreak}d",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ext.accentAmber
                            )
                        }
                    }
                }
            }

            // Hero Progress Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    shadowElevation = 6.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(ext.navyGradientStart, ext.navyGradientEnd)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DAILY PROGRESS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFC4B5FD)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${state.todayProgress.completed} of ${state.todayProgress.totalScheduled} Habits Completed",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    HeroMetricPill(
                                        label = "Remaining",
                                        value = "${state.todayProgress.remaining}",
                                        accent = Color(0xFFA78BFA)
                                    )
                                    HeroMetricPill(
                                        label = "Best Streak",
                                        value = "${state.report.longestOverallStreak}d",
                                        accent = Color(0xFF34D399)
                                    )
                                }
                                if (state.todayProgress.skipped > 0) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "${state.todayProgress.skipped} skipped today",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.65f)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            AnimatedProgressRing(
                                percentage = state.todayProgress.percentage,
                                size = 108.dp,
                                strokeWidth = 10.dp,
                                subtitle = "Today",
                                startColor = Color(0xFF8B5CF6),
                                endColor = Color(0xFF10B981)
                            )
                        }
                    }
                }
            }

            // Motivational Quote Card
            item {
                DisciplineCard(onClick = onCycleQuote, contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ext.accentPurpleSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = ext.accentPurple,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "\"${state.quote.text}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "— ${state.quote.author}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.mutedText
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Next quote",
                            tint = ext.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Quick Actions: Journal & Goals
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickFeatureCard(
                        modifier = Modifier.weight(1f),
                        title = "Daily Journal",
                        subtitle = if (state.journalEntries.any { it.date == DateUtils.toIsoDate(state.today) }) {
                            "Written today"
                        } else {
                            "Reflect now"
                        },
                        icon = Icons.Rounded.AutoStories,
                        accent = ext.accentPurple,
                        onClick = onNavigateToJournal
                    )
                    QuickFeatureCard(
                        modifier = Modifier.weight(1f),
                        title = "My Goals",
                        subtitle = "${state.goals.count { !it.isCompleted }} active goals",
                        icon = Icons.Rounded.Flag,
                        accent = ext.accentGreen,
                        onClick = onNavigateToGoals
                    )
                }
            }

            // Today's Habits Section
            item {
                SectionHeader(
                    title = "Today's Habits",
                    actionLabel = "Manage",
                    onActionClick = onNavigateToHabits
                )
            }

            if (state.todayHabits.isEmpty()) {
                item {
                    EmptyStateCard(
                        iconName = "check_circle",
                        title = "No habits scheduled today",
                        subtitle = "Create a new habit to start building daily discipline.",
                        actionLabel = "Add Habit",
                        onAction = onQuickAddHabit
                    )
                }
            } else {
                items(state.todayHabits, key = { "home_habit_${it.habit.id}" }) { item ->
                    TodayHabitRow(
                        item = item,
                        onToggleComplete = { onToggleHabitCompleted(item.habit.id) },
                        onToggleSkip = { onToggleHabitSkipped(item.habit.id) },
                        onClick = { onHabitClick(item.habit) }
                    )
                }
            }

            // Routine Timeline Preview
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    title = "Today's Routine",
                    actionLabel = "Full Timeline",
                    onActionClick = onNavigateToRoutine
                )
            }

            if (upcomingRoutines.isEmpty()) {
                item {
                    EmptyStateCard(
                        iconName = "schedule",
                        title = "No routine blocks yet",
                        subtitle = "Plan your day hour-by-hour in the Routine tab.",
                        actionLabel = "Open Routine",
                        onAction = onNavigateToRoutine
                    )
                }
            } else {
                item {
                    DisciplineCard(contentPadding = 14.dp) {
                        upcomingRoutines.forEachIndexed { index, routineItem ->
                            val isDone = routineItem.id in state.todayCompletedRoutineIds
                            val startMin = routineItem.startHour * 60 + routineItem.startMinute
                            val isNow = nowMinutes in startMin until (startMin + routineItem.durationMinutes)
                            RoutinePreviewRow(
                                item = routineItem,
                                isCompleted = isDone,
                                isCurrent = isNow,
                                isLast = index == upcomingRoutines.lastIndex,
                                onToggleDone = { onToggleRoutineCompleted(routineItem.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(label: String, value: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun QuickFeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DisciplineCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 14.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = DisciplineTheme.colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TodayHabitRow(
    item: HabitWithStatus,
    onToggleComplete: () -> Unit,
    onToggleSkip: () -> Unit,
    onClick: () -> Unit
) {
    val ext = DisciplineTheme.colors
    val isCompleted = item.status == HabitStatus.COMPLETED
    val isSkipped = item.status == HabitStatus.SKIPPED
    val cardColor by animateColorAsState(
        targetValue = when {
            isCompleted -> ext.accentGreenSoft
            isSkipped -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.surface
        },
        label = "habit_card_bg"
    )
    val checkBg by animateColorAsState(
        targetValue = if (isCompleted) ext.accentGreen else Color.Transparent,
        label = "habit_check_bg"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) ext.accentGreen.copy(alpha = 0.45f) else ext.cardBorder
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HabitIconBadge(
                iconName = item.habit.iconName,
                colorHex = item.habit.colorHex,
                size = 42.dp,
                iconSize = 20.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.habit.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (isCompleted || isSkipped) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (isCompleted || isSkipped) ext.mutedText else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = ext.mutedText,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = DateUtils.formatTime12h(item.habit.targetHour, item.habit.targetMinute),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.mutedText
                        )
                    }
                    if (item.habit.reminderEnabled) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = "Reminder on",
                            tint = ext.accentPurple,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (item.currentStreak > 0) {
                        Text(
                            text = "• ${item.currentStreak}d streak",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.accentAmber
                        )
                    }
                    if (isSkipped) {
                        Text(
                            text = "• Skipped",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.mutedText
                        )
                    }
                }
            }

            if (!isCompleted) {
                FilledTonalIconButton(
                    onClick = onToggleSkip,
                    modifier = Modifier.size(34.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isSkipped) ext.accentAmber.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Icon(
                        Icons.Rounded.FastForward,
                        contentDescription = if (isSkipped) "Unskip" else "Skip",
                        tint = if (isSkipped) ext.accentAmber else ext.mutedText,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(checkBg)
                    .clickable(onClick = onToggleComplete),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (isCompleted) ext.accentGreen else ext.mutedText.copy(alpha = 0.45f)
                    )
                ) {
                    if (isCompleted) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Completed",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutinePreviewRow(
    item: RoutineItemEntity,
    isCompleted: Boolean,
    isCurrent: Boolean,
    isLast: Boolean,
    onToggleDone: () -> Unit
) {
    val ext = DisciplineTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggleDone)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = DateUtils.formatTime12h(item.startHour, item.startMinute),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (isCurrent) ext.accentPurple else ext.mutedText,
            modifier = Modifier.width(66.dp)
        )
        Box(
            modifier = Modifier.width(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompleted -> ext.accentGreen
                            isCurrent -> ext.accentPurple
                            else -> ext.mutedText.copy(alpha = 0.4f)
                        }
                    )
            )
        }
        Icon(
            imageVector = IconRegistry.iconFor(item.iconName),
            contentDescription = null,
            tint = if (isCurrent) ext.accentPurple else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (isCompleted) ext.mutedText else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isCurrent) {
                Text(
                    text = "Happening now",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.accentPurple
                )
            }
        }
        if (isCompleted) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = "Done",
                tint = ext.accentGreen,
                modifier = Modifier.size(18.dp)
            )
        }
    }
    if (!isLast) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 78.dp)
                .height(1.dp)
                .background(ext.cardBorder.copy(alpha = 0.55f))
        )
    }
}
