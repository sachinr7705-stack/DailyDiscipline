package com.dailydiscipline.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailydiscipline.app.data.local.entity.GoalEntity
import com.dailydiscipline.app.domain.model.HabitCategory
import com.dailydiscipline.app.ui.AppUiState
import com.dailydiscipline.app.ui.components.ConfirmActionDialog
import com.dailydiscipline.app.ui.components.DisciplineCard
import com.dailydiscipline.app.ui.components.EmptyStateCard
import com.dailydiscipline.app.ui.components.IconRegistry
import com.dailydiscipline.app.ui.theme.DisciplineTheme
import com.dailydiscipline.app.util.DateUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onSaveGoal: (GoalEntity) -> Unit,
    onIncrementGoal: (GoalEntity, Int) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = DisciplineTheme.colors
    var showEditor by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<GoalEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Personal Goals") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingGoal = null
                    showEditor = true
                },
                containerColor = ext.accentPurple,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Goal")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DisciplineCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                        Text("Active Goals", style = MaterialTheme.typography.labelMedium, color = ext.mutedText)
                        Text(
                            text = "${state.goals.count { !it.isCompleted }}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.accentPurple
                        )
                    }
                    DisciplineCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                        Text("Achieved", style = MaterialTheme.typography.labelMedium, color = ext.mutedText)
                        Text(
                            text = "${state.goals.count { it.isCompleted }}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.accentGreen
                        )
                    }
                }
            }

            if (state.goals.isEmpty()) {
                item {
                    EmptyStateCard(
                        iconName = "flag",
                        title = "No goals yet",
                        subtitle = "Set a 30-day or 100-day target to keep your discipline sharp.",
                        actionLabel = "Create Goal",
                        onAction = {
                            editingGoal = null
                            showEditor = true
                        }
                    )
                }
            } else {
                items(state.goals, key = { "goal_${it.id}" }) { goal ->
                    GoalCard(
                        goal = goal,
                        today = state.today,
                        onIncrement = { delta -> onIncrementGoal(goal, delta) },
                        onEdit = {
                            editingGoal = goal
                            showEditor = true
                        },
                        onDelete = { pendingDelete = goal }
                    )
                }
            }
        }
    }

    if (showEditor) {
        GoalEditorSheet(
            existing = editingGoal,
            today = state.today,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveGoal(it)
                showEditor = false
            }
        )
    }

    pendingDelete?.let { goal ->
        ConfirmActionDialog(
            title = "Delete Goal?",
            message = "Delete \"${goal.title}\"?",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                onDeleteGoal(goal)
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun GoalCard(
    goal: GoalEntity,
    today: LocalDate,
    onIncrement: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = DisciplineTheme.colors
    val target = goal.targetValue.coerceAtLeast(1)
    val fraction = (goal.currentValue.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val pct = (fraction * 100).toInt()
    val accent = Color(goal.colorHex)
    val daysLeft = ChronoUnit.DAYS.between(today, DateUtils.parseIsoDate(goal.targetDate)).coerceAtLeast(0)

    DisciplineCard(contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (goal.isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.accentGreenSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ext.accentGreen, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("Done", style = MaterialTheme.typography.labelSmall, color = ext.accentGreen)
                            }
                        }
                    }
                }
                if (goal.description.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = goal.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        maxLines = 2
                    )
                }
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = ext.mutedText, modifier = Modifier.size(17.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ext.accentRed.copy(alpha = 0.8f), modifier = Modifier.size(17.dp))
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${goal.currentValue} / $target ${goal.unit}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (goal.isCompleted) ext.accentGreen else accent
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = if (goal.isCompleted) ext.accentGreen else accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (goal.isCompleted) "Completed!" else "$daysLeft days remaining",
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = { onIncrement(-1) },
                    enabled = goal.currentValue > 0,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                }
                Button(
                    onClick = { onIncrement(1) },
                    enabled = goal.currentValue < target,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Log +1", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalEditorSheet(
    existing: GoalEntity?,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSave: (GoalEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var description by remember(existing) { mutableStateOf(existing?.description ?: "") }
    var category by remember(existing) { mutableStateOf(HabitCategory.fromCode(existing?.category)) }
    var targetText by remember(existing) { mutableStateOf((existing?.targetValue ?: 30).toString()) }
    var currentText by remember(existing) { mutableStateOf((existing?.currentValue ?: 0).toString()) }
    var unit by remember(existing) { mutableStateOf(existing?.unit ?: "days") }
    var colorHex by remember(existing) { mutableLongStateOf(existing?.colorHex ?: 0xFF8B5CF6) }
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
                text = if (existing == null) "Create Goal" else "Edit Goal",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("Goal Title *") },
                isError = titleError,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Target") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = currentText,
                    onValueChange = { currentText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Current") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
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
            Text("Color", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconRegistry.accentPalette.forEach { hex ->
                    val selected = colorHex == hex
                    Box(
                        modifier = Modifier
                            .size(30.dp)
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
            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) {
                        titleError = true
                        return@Button
                    }
                    val target = (targetText.toIntOrNull() ?: 30).coerceAtLeast(1)
                    val current = (currentText.toIntOrNull() ?: 0).coerceIn(0, target)
                    onSave(
                        GoalEntity(
                            id = existing?.id ?: 0L,
                            title = trimmed,
                            description = description.trim(),
                            category = category.code,
                            targetValue = target,
                            currentValue = current,
                            unit = unit.trim().ifEmpty { "days" },
                            startDate = existing?.startDate ?: DateUtils.toIsoDate(today),
                            targetDate = existing?.targetDate ?: DateUtils.toIsoDate(today.plusDays(target.toLong())),
                            colorHex = colorHex,
                            isCompleted = current >= target,
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (existing == null) "Save Goal" else "Update Goal")
            }
        }
    }
}
