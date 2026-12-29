package com.dailydiscipline.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailydiscipline.app.data.local.entity.RoutineItemEntity
import com.dailydiscipline.app.domain.model.HabitCategory
import com.dailydiscipline.app.ui.AppUiState
import com.dailydiscipline.app.ui.components.ConfirmActionDialog
import com.dailydiscipline.app.ui.components.DisciplineCard
import com.dailydiscipline.app.ui.components.EmptyStateCard
import com.dailydiscipline.app.ui.components.IconRegistry
import com.dailydiscipline.app.ui.components.TimePickerDialogWrapper
import com.dailydiscipline.app.ui.theme.DisciplineTheme
import com.dailydiscipline.app.util.DateUtils
import java.time.LocalTime

@Composable
fun RoutineScreen(
    state: AppUiState,
    onToggleRoutineCompleted: (Long) -> Unit,
    onSaveRoutineItem: (RoutineItemEntity) -> Unit,
    onDeleteRoutineItem: (RoutineItemEntity) -> Unit,
    onResetRoutineToDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = DisciplineTheme.colors
    var editingItem by remember { mutableStateOf<RoutineItemEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<RoutineItemEntity?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val sortedItems = remember(state.routineItems) {
        state.routineItems.sortedBy { it.startHour * 60 + it.startMinute }
    }
    val completedCount = sortedItems.count { it.id in state.todayCompletedRoutineIds }
    val totalCount = sortedItems.size
    val progressFraction = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
    val nowMinutes = LocalTime.now().let { it.hour * 60 + it.minute }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    showEditor = true
                },
                containerColor = ext.accentPurple,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Activity")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Routine",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Design your ideal disciplined day",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(
                            Icons.Rounded.RestartAlt,
                            contentDescription = "Reset routine",
                            tint = ext.mutedText
                        )
                    }
                }
            }

            item {
                DisciplineCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Schedule Progress",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$completedCount of $totalCount activities completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        Text(
                            text = "${(progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = ext.accentGreen
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = ext.accentGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            if (sortedItems.isEmpty()) {
                item {
                    EmptyStateCard(
                        iconName = "schedule",
                        title = "Your timeline is empty",
                        subtitle = "Add time-blocked activities or load the default routine.",
                        actionLabel = "Load Default Routine",
                        onAction = onResetRoutineToDefault
                    )
                }
            } else {
                itemsIndexed(sortedItems, key = { _, item -> "routine_${item.id}" }) { index, item ->
                    val isDone = item.id in state.todayCompletedRoutineIds
                    val startMin = item.startHour * 60 + item.startMinute
                    val isCurrent = nowMinutes in startMin until (startMin + item.durationMinutes)
                    val isPast = nowMinutes >= startMin + item.durationMinutes
                    val isLast = index == sortedItems.lastIndex
                    val category = HabitCategory.fromCode(item.category)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Time column
                        Column(
                            modifier = Modifier
                                .width(66.dp)
                                .padding(top = 12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = DateUtils.formatTime12h(item.startHour, item.startMinute),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isCurrent) ext.accentPurple else MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${item.durationMinutes}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.mutedText
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        // Timeline dot & vertical line
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isCurrent) 14.dp else 10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isDone -> ext.accentGreen
                                            isCurrent -> ext.accentPurple
                                            isPast -> ext.mutedText.copy(alpha = 0.45f)
                                            else -> Color(category.colorHex).copy(alpha = 0.7f)
                                        }
                                    )
                            )
                            if (!isLast) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(68.dp)
                                        .background(
                                            if (isDone) ext.accentGreen.copy(alpha = 0.4f)
                                            else ext.cardBorder
                                        )
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        // Card
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isDone -> ext.accentGreenSoft
                                isCurrent -> ext.accentPurpleSoft
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = when {
                                    isDone -> ext.accentGreen.copy(alpha = 0.4f)
                                    isCurrent -> ext.accentPurple.copy(alpha = 0.6f)
                                    else -> ext.cardBorder
                                }
                            ),
                            onClick = { onToggleRoutineCompleted(item.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(category.colorHex).copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = IconRegistry.iconFor(item.iconName),
                                        contentDescription = null,
                                        tint = Color(category.colorHex),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                            ),
                                            color = if (isDone) ext.mutedText else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (item.reminderEnabled) {
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                tint = ext.accentPurple,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    if (isCurrent) {
                                        Text(
                                            text = "Active now",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.accentPurple
                                        )
                                    } else if (item.description.isNotBlank()) {
                                        Text(
                                            text = item.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.mutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        editingItem = item
                                        showEditor = true
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = ext.mutedText, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { pendingDelete = item },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ext.accentRed.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (isDone) ext.accentGreen else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        modifier = Modifier.size(24.dp),
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = BorderStroke(
                                            width = 1.8.dp,
                                            color = if (isDone) ext.accentGreen else ext.mutedText.copy(alpha = 0.45f)
                                        )
                                    ) {
                                        if (isDone) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        RoutineEditorSheet(
            existing = editingItem,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveRoutineItem(it)
                showEditor = false
            }
        )
    }

    pendingDelete?.let { item ->
        ConfirmActionDialog(
            title = "Remove Activity?",
            message = "Remove \"${item.title}\" from your daily routine?",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                onDeleteRoutineItem(item)
                pendingDelete = null
            }
        )
    }

    if (showResetDialog) {
        ConfirmActionDialog(
            title = "Reset Routine Schedule?",
            message = "Replace your current routine with the default 4:30 AM – 9:30 PM discipline template?",
            confirmLabel = "Reset",
            isDestructive = false,
            onDismiss = { showResetDialog = false },
            onConfirm = {
                onResetRoutineToDefault()
                showResetDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoutineEditorSheet(
    existing: RoutineItemEntity?,
    onDismiss: () -> Unit,
    onSave: (RoutineItemEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var description by remember(existing) { mutableStateOf(existing?.description ?: "") }
    var iconName by remember(existing) { mutableStateOf(existing?.iconName ?: "schedule") }
    var category by remember(existing) { mutableStateOf(HabitCategory.fromCode(existing?.category)) }
    var startHour by remember(existing) { mutableIntStateOf(existing?.startHour ?: 7) }
    var startMinute by remember(existing) { mutableIntStateOf(existing?.startMinute ?: 0) }
    var duration by remember(existing) { mutableIntStateOf(existing?.durationMinutes ?: 30) }
    var reminderEnabled by remember(existing) { mutableStateOf(existing?.reminderEnabled ?: false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "Add Routine Activity" else "Edit Routine Activity",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("Activity Title *") },
                isError = titleError,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Notes / Details") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedButton(
                onClick = { showTimePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Start Time: ${DateUtils.formatTime12h(startHour, startMinute)}")
            }

            Text("Duration", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(15, 30, 45, 60, 90, 120, 180)) { min ->
                    FilterChip(
                        selected = duration == min,
                        onClick = { duration = min },
                        label = { Text(if (min >= 60 && min % 60 == 0) "${min / 60}h" else "${min}m") }
                    )
                }
            }

            Text("Icon", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconRegistry.allChoices) { choice ->
                    val selected = iconName == choice.key
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) DisciplineTheme.colors.accentPurpleSoft
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { iconName = choice.key },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            choice.icon,
                            contentDescription = choice.label,
                            tint = if (selected) DisciplineTheme.colors.accentPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text("Category", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(HabitCategory.entries) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Notification Reminder", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Alert at activity start time",
                        style = MaterialTheme.typography.labelSmall,
                        color = DisciplineTheme.colors.mutedText
                    )
                }
                Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
            }

            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) {
                        titleError = true
                        return@Button
                    }
                    onSave(
                        RoutineItemEntity(
                            id = existing?.id ?: 0L,
                            title = trimmed,
                            description = description.trim(),
                            iconName = iconName,
                            category = category.code,
                            startHour = startHour,
                            startMinute = startMinute,
                            durationMinutes = duration,
                            reminderEnabled = reminderEnabled,
                            isActive = existing?.isActive ?: true
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (existing == null) "Add Activity" else "Save Changes")
            }
        }
    }

    if (showTimePicker) {
        TimePickerDialogWrapper(
            initialHour = startHour,
            initialMinute = startMinute,
            title = "Routine Start Time",
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                startHour = h
                startMinute = m
                showTimePicker = false
            }
        )
    }
}
