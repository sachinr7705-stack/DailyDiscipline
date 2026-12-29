package com.dailydiscipline.app.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailydiscipline.app.data.local.entity.HabitEntity
import com.dailydiscipline.app.data.local.entity.HabitLogEntity
import com.dailydiscipline.app.domain.analytics.HabitStats
import com.dailydiscipline.app.domain.model.HabitCategory
import com.dailydiscipline.app.domain.model.HabitFrequency
import com.dailydiscipline.app.domain.model.HabitStatus
import com.dailydiscipline.app.ui.AppUiState
import com.dailydiscipline.app.ui.components.ConfirmActionDialog
import com.dailydiscipline.app.ui.components.DisciplineCard
import com.dailydiscipline.app.ui.components.EmptyStateCard
import com.dailydiscipline.app.ui.components.HabitIconBadge
import com.dailydiscipline.app.ui.components.IconRegistry
import com.dailydiscipline.app.ui.components.TimePickerDialogWrapper
import com.dailydiscipline.app.ui.theme.DisciplineTheme
import com.dailydiscipline.app.util.DateUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private enum class HabitFilterTab(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    PAUSED("Paused")
}

@Composable
fun HabitsScreen(
    state: AppUiState,
    onAddHabit: () -> Unit,
    onEditHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onToggleActive: (HabitEntity) -> Unit,
    onToggleCompleteToday: (Long) -> Unit,
    onToggleSkipToday: (Long) -> Unit,
    onViewHistory: (HabitEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = DisciplineTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(HabitFilterTab.ALL) }
    var selectedCategory by remember { mutableStateOf<HabitCategory?>(null) }
    var pendingDelete by remember { mutableStateOf<HabitEntity?>(null) }

    val todayIso = DateUtils.toIsoDate(state.today)
    val todayLogMap = remember(state.allHabitLogs, todayIso) {
        state.allHabitLogs.filter { it.date == todayIso }.associateBy { it.habitId }
    }
    val statsById = remember(state.report.habitStatsList) {
        state.report.habitStatsList.associateBy { it.habit.id }
    }

    val filteredHabits = remember(state.allHabits, searchQuery, selectedTab, selectedCategory) {
        state.allHabits.filter { habit ->
            val matchesQuery = searchQuery.isBlank() ||
                habit.name.contains(searchQuery, ignoreCase = true) ||
                habit.description.contains(searchQuery, ignoreCase = true)
            val matchesTab = when (selectedTab) {
                HabitFilterTab.ALL -> true
                HabitFilterTab.ACTIVE -> habit.isActive
                HabitFilterTab.PAUSED -> !habit.isActive
            }
            val matchesCat = selectedCategory == null || habit.category == selectedCategory?.code
            matchesQuery && matchesTab && matchesCat
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHabit,
                containerColor = ext.accentPurple,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Habit")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "My Habits",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${state.allHabits.count { it.isActive }} active • ${state.allHabits.size} total",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.accentGreenSoft
                    ) {
                        Text(
                            text = "${state.todayProgress.percentage}% today",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.accentGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search habits...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HabitFilterTab.entries.forEach { tab ->
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            label = { Text(tab.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.accentPurpleSoft,
                                selectedLabelColor = ext.accentPurple
                            )
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All Categories") }
                        )
                    }
                    items(HabitCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            if (filteredHabits.isEmpty()) {
                item {
                    EmptyStateCard(
                        iconName = "flag",
                        title = "No matching habits",
                        subtitle = "Adjust your filters or create a new habit to build discipline.",
                        actionLabel = "Create Habit",
                        onAction = onAddHabit
                    )
                }
            } else {
                items(filteredHabits, key = { "manage_habit_${it.id}" }) { habit ->
                    val todayStatus = HabitStatus.fromCode(todayLogMap[habit.id]?.status)
                    val stats = statsById[habit.id]
                    HabitManageCard(
                        habit = habit,
                        todayStatus = todayStatus,
                        stats = stats,
                        onToggleComplete = { onToggleCompleteToday(habit.id) },
                        onToggleSkip = { onToggleSkipToday(habit.id) },
                        onToggleActive = { onToggleActive(habit) },
                        onViewHistory = { onViewHistory(habit) },
                        onEdit = { onEditHabit(habit) },
                        onDelete = { pendingDelete = habit }
                    )
                }
            }
        }
    }

    pendingDelete?.let { habit ->
        ConfirmActionDialog(
            title = "Delete Habit?",
            message = "This will permanently delete \"${habit.name}\" and all of its historical logs.",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                onDeleteHabit(habit)
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun HabitManageCard(
    habit: HabitEntity,
    todayStatus: HabitStatus?,
    stats: HabitStats?,
    onToggleComplete: () -> Unit,
    onToggleSkip: () -> Unit,
    onToggleActive: () -> Unit,
    onViewHistory: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = DisciplineTheme.colors
    val category = HabitCategory.fromCode(habit.category)
    val freq = HabitFrequency.fromCode(habit.frequency)
    val isDone = todayStatus == HabitStatus.COMPLETED
    val isSkipped = todayStatus == HabitStatus.SKIPPED

    DisciplineCard(contentPadding = 14.dp, onClick = onViewHistory) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HabitIconBadge(
                iconName = habit.iconName,
                colorHex = habit.colorHex,
                size = 46.dp,
                iconSize = 22.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (habit.isActive) MaterialTheme.colorScheme.onSurface else ext.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!habit.isActive) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Paused",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.mutedText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (habit.description.isNotBlank()) {
                    Text(
                        text = habit.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(habit.colorHex)
                    )
                    Text(
                        text = "• ${DateUtils.formatTime12h(habit.targetHour, habit.targetMinute)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                    Text(
                        text = "• ${DateUtils.frequencySummary(freq, habit.customDaysCsv)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                    Icon(
                        imageVector = if (habit.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = if (habit.reminderEnabled) ext.accentPurple else ext.mutedText.copy(alpha = 0.5f),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Switch(
                checked = habit.isActive,
                onCheckedChange = { onToggleActive() }
            )
        }

        if (stats != null && habit.isActive) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (stats.successRate / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(habit.colorHex),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "${stats.successRate}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = ext.accentAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${stats.currentStreak}d",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.accentAmber
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (habit.isActive) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDone) ext.accentGreenSoft else MaterialTheme.colorScheme.surfaceVariant,
                        onClick = onToggleComplete
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (isDone) ext.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isDone) "Done" else "Complete",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isDone) ext.accentGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSkipped) ext.accentAmber.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                        onClick = onToggleSkip
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.FastForward,
                                contentDescription = null,
                                tint = if (isSkipped) ext.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isSkipped) "Skipped" else "Skip",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSkipped) ext.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Row {
                IconButton(onClick = onViewHistory, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = "History", tint = ext.mutedText, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = ext.accentPurple, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ext.accentRed, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditorSheet(
    existingHabit: HabitEntity?,
    defaultStartDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (HabitEntity) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ext = DisciplineTheme.colors

    var name by remember(existingHabit) { mutableStateOf(existingHabit?.name ?: "") }
    var description by remember(existingHabit) { mutableStateOf(existingHabit?.description ?: "") }
    var iconName by remember(existingHabit) { mutableStateOf(existingHabit?.iconName ?: "check_circle") }
    var category by remember(existingHabit) { mutableStateOf(HabitCategory.fromCode(existingHabit?.category)) }
    var colorHex by remember(existingHabit) { mutableLongStateOf(existingHabit?.colorHex ?: 0xFF8B5CF6) }
    var targetHour by remember(existingHabit) { mutableIntStateOf(existingHabit?.targetHour ?: 6) }
    var targetMinute by remember(existingHabit) { mutableIntStateOf(existingHabit?.targetMinute ?: 0) }
    var frequency by remember(existingHabit) { mutableStateOf(HabitFrequency.fromCode(existingHabit?.frequency)) }
    var customDays by remember(existingHabit) {
        mutableStateOf(
            DateUtils.parseCustomDays(existingHabit?.customDaysCsv ?: "").ifEmpty { setOf(1, 2, 3, 4, 5) }
        )
    }
    var reminderEnabled by remember(existingHabit) { mutableStateOf(existingHabit?.reminderEnabled ?: true) }
    var reminderHour by remember(existingHabit) { mutableIntStateOf(existingHabit?.reminderHour ?: 6) }
    var reminderMinute by remember(existingHabit) { mutableIntStateOf(existingHabit?.reminderMinute ?: 0) }
    var startDateIso by remember(existingHabit) {
        mutableStateOf(existingHabit?.startDate ?: DateUtils.toIsoDate(defaultStartDate))
    }
    var isActive by remember(existingHabit) { mutableStateOf(existingHabit?.isActive ?: true) }

    var showTargetPicker by remember { mutableStateOf(false) }
    var showReminderPicker by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existingHabit == null) "Create New Habit" else "Edit Habit",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text("Habit Name *") },
                placeholder = { Text("e.g., Morning Meditation") },
                isError = nameError,
                supportingText = if (nameError) {{ Text("Please enter a habit name") }} else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                placeholder = { Text("Short note on why this habit matters") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            // Icon Picker
            Text("Choose Icon", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconRegistry.allChoices) { choice ->
                    val selected = iconName == choice.key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color(colorHex).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = if (selected) Color(colorHex) else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { iconName = choice.key }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            choice.icon,
                            contentDescription = choice.label,
                            tint = if (selected) Color(colorHex) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Color Accent Picker
            Text("Accent Color", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconRegistry.accentPalette.forEach { hex ->
                    val selected = colorHex == hex
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (selected) 3.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { colorHex = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Category
            Text("Category", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HabitCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            // Frequency
            Text("Frequency", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitFrequency.entries.forEach { freq ->
                    FilterChip(
                        selected = frequency == freq,
                        onClick = { frequency = freq },
                        label = { Text(freq.label) }
                    )
                }
            }

            if (frequency == HabitFrequency.CUSTOM) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..7).forEach { dayVal ->
                        val selected = dayVal in customDays
                        val label = DayOfWeek.of(dayVal).getDisplayName(TextStyle.NARROW, Locale.getDefault())
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = if (selected) ext.accentPurple else MaterialTheme.colorScheme.surfaceVariant,
                            onClick = {
                                customDays = if (selected && customDays.size > 1) customDays - dayVal else customDays + dayVal
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Target Time & Start Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showTargetPicker = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(DateUtils.formatTime12h(targetHour, targetMinute))
                }
                OutlinedButton(
                    onClick = {
                        val parsed = DateUtils.parseIsoDate(startDateIso)
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                startDateIso = DateUtils.toIsoDate(LocalDate.of(y, m + 1, d))
                            },
                            parsed.year,
                            parsed.monthValue - 1,
                            parsed.dayOfMonth
                        ).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(DateUtils.formatShortDate(DateUtils.parseIsoDate(startDateIso)))
                }
            }

            // Reminder Row
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Enable Reminder", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (reminderEnabled) "Alert at ${DateUtils.formatTime12h(reminderHour, reminderMinute)}" else "No notification",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.mutedText
                            )
                        }
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { reminderEnabled = it }
                        )
                    }
                    if (reminderEnabled) {
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { showReminderPicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reminder Time: ${DateUtils.formatTime12h(reminderHour, reminderMinute)}")
                        }
                    }
                }
            }

            // Active status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Active Habit", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Inactive habits are hidden from daily progress",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                }
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        nameError = true
                        return@Button
                    }
                    onSave(
                        HabitEntity(
                            id = existingHabit?.id ?: 0L,
                            name = trimmed,
                            description = description.trim(),
                            iconName = iconName,
                            category = category.code,
                            colorHex = colorHex,
                            targetHour = targetHour,
                            targetMinute = targetMinute,
                            frequency = frequency.code,
                            customDaysCsv = if (frequency == HabitFrequency.CUSTOM) DateUtils.formatCustomDays(customDays) else "",
                            reminderEnabled = reminderEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                            startDate = startDateIso,
                            isActive = isActive,
                            sortOrder = existingHabit?.sortOrder ?: 0,
                            createdAt = existingHabit?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (existingHabit == null) "Save Habit" else "Update Habit")
            }
        }
    }

    if (showTargetPicker) {
        TimePickerDialogWrapper(
            initialHour = targetHour,
            initialMinute = targetMinute,
            title = "Habit Target Time",
            onDismiss = { showTargetPicker = false },
            onConfirm = { h, m ->
                targetHour = h
                targetMinute = m
                if (existingHabit == null) {
                    reminderHour = h
                    reminderMinute = m
                }
                showTargetPicker = false
            }
        )
    }

    if (showReminderPicker) {
        TimePickerDialogWrapper(
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            title = "Reminder Time",
            onDismiss = { showReminderPicker = false },
            onConfirm = { h, m ->
                reminderHour = h
                reminderMinute = m
                showReminderPicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitHistorySheet(
    habit: HabitEntity,
    stats: HabitStats,
    allLogs: List<HabitLogEntity>,
    today: LocalDate,
    onDismiss: () -> Unit,
    onToggleDate: (LocalDate) -> Unit,
    onEdit: () -> Unit
) {
    val ext = DisciplineTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val logMap = remember(allLogs, habit.id) {
        allLogs.filter { it.habitId == habit.id }.associateBy { it.date }
    }
    val recent28 = remember(today) { (27 downTo 0).map { today.minusDays(it.toLong()) } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HabitIconBadge(habit.iconName, habit.colorHex, size = 48.dp, iconSize = 24.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(habit.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (habit.description.isNotBlank()) habit.description else "Started ${DateUtils.formatShortDate(DateUtils.parseIsoDate(habit.startDate))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = ext.accentPurple)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HistoryStatBox(Modifier.weight(1f), "Current Streak", "${stats.currentStreak}d", ext.accentAmber)
                HistoryStatBox(Modifier.weight(1f), "Best Streak", "${stats.longestStreak}d", ext.accentPurple)
                HistoryStatBox(Modifier.weight(1f), "Success", "${stats.successRate}%", ext.accentGreen)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HistoryStatBox(Modifier.weight(1f), "Completed", "${stats.completedCount}", ext.accentGreen)
                HistoryStatBox(Modifier.weight(1f), "Skipped", "${stats.skippedCount}", ext.accentAmber)
                HistoryStatBox(Modifier.weight(1f), "Missed", "${stats.missedCount}", ext.accentRed)
            }

            Text(
                text = "Last 28 Days (tap any day to toggle)",
                style = MaterialTheme.typography.titleSmall
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                recent28.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEach { day ->
                            val status = HabitStatus.fromCode(logMap[DateUtils.toIsoDate(day)]?.status)
                            val bg = when (status) {
                                HabitStatus.COMPLETED -> ext.accentGreen
                                HabitStatus.SKIPPED -> ext.accentAmber
                                null -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .border(
                                        width = if (day == today) 2.dp else 0.dp,
                                        color = if (day == today) ext.accentPurple else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onToggleDate(day) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${day.dayOfMonth}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (status != null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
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
private fun HistoryStatBox(modifier: Modifier, label: String, value: String, color: Color) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = DisciplineTheme.colors.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
