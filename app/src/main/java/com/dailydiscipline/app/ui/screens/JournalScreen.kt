package com.dailydiscipline.app.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.dailydiscipline.app.data.local.entity.JournalEntryEntity
import com.dailydiscipline.app.domain.model.JournalMood
import com.dailydiscipline.app.ui.AppUiState
import com.dailydiscipline.app.ui.components.ConfirmActionDialog
import com.dailydiscipline.app.ui.components.DisciplineCard
import com.dailydiscipline.app.ui.components.EmptyStateCard
import com.dailydiscipline.app.ui.components.SectionHeader
import com.dailydiscipline.app.ui.theme.DisciplineTheme
import com.dailydiscipline.app.util.DateUtils
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onSaveEntry: (JournalEntryEntity) -> Unit,
    onDeleteEntry: (JournalEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = DisciplineTheme.colors
    val context = LocalContext.current

    var selectedDate by remember { mutableStateOf(state.today) }
    val selectedIso = DateUtils.toIsoDate(selectedDate)
    val existingForDate = remember(state.journalEntries, selectedIso) {
        state.journalEntries.firstOrNull { it.date == selectedIso }
    }

    var mood by remember { mutableStateOf(JournalMood.GOOD) }
    var accomplished by remember { mutableStateOf("") }
    var learned by remember { mutableStateOf("") }
    var mistakes by remember { mutableStateOf("") }
    var improveTomorrow by remember { mutableStateOf("") }
    var howWasDay by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<JournalEntryEntity?>(null) }

    LaunchedEffect(selectedIso, existingForDate?.updatedAt) {
        mood = JournalMood.fromCode(existingForDate?.mood)
        accomplished = existingForDate?.accomplished ?: ""
        learned = existingForDate?.learned ?: ""
        mistakes = existingForDate?.mistakes ?: ""
        improveTomorrow = existingForDate?.improveTomorrow ?: ""
        howWasDay = existingForDate?.howWasDay ?: ""
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Journal & Reflection") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> selectedDate = LocalDate.of(y, m + 1, d) },
                            selectedDate.year,
                            selectedDate.monthValue - 1,
                            selectedDate.dayOfMonth
                        ).show()
                    }) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick date")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DisciplineCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = DateUtils.formatDisplayDate(selectedDate),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (existingForDate != null) "Editing saved reflection" else "New daily reflection",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (existingForDate != null) ext.accentGreen else ext.mutedText
                            )
                        }
                        if (selectedDate != state.today) {
                            OutlinedButton(
                                onClick = { selectedDate = state.today },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Today", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text("How are you feeling?", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        JournalMood.entries.forEach { m ->
                            val selected = mood == m
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) Color(m.colorHex).copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 0.dp,
                                    color = if (selected) Color(m.colorHex) else Color.Transparent
                                ),
                                onClick = { mood = m }
                            ) {
                                Text(
                                    text = m.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) Color(m.colorHex) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    maxLines = 1,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    ReflectionField(
                        label = "What did I accomplish today?",
                        value = accomplished,
                        onValueChange = { accomplished = it }
                    )
                    Spacer(Modifier.height(10.dp))
                    ReflectionField(
                        label = "What did I learn today?",
                        value = learned,
                        onValueChange = { learned = it }
                    )
                    Spacer(Modifier.height(10.dp))
                    ReflectionField(
                        label = "What mistakes did I make?",
                        value = mistakes,
                        onValueChange = { mistakes = it }
                    )
                    Spacer(Modifier.height(10.dp))
                    ReflectionField(
                        label = "What should I improve tomorrow?",
                        value = improveTomorrow,
                        onValueChange = { improveTomorrow = it }
                    )
                    Spacer(Modifier.height(10.dp))
                    ReflectionField(
                        label = "How was my day?",
                        value = howWasDay,
                        onValueChange = { howWasDay = it }
                    )

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            onSaveEntry(
                                JournalEntryEntity(
                                    id = existingForDate?.id ?: 0L,
                                    date = selectedIso,
                                    accomplished = accomplished.trim(),
                                    learned = learned.trim(),
                                    mistakes = mistakes.trim(),
                                    improveTomorrow = improveTomorrow.trim(),
                                    howWasDay = howWasDay.trim(),
                                    mood = mood.code,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Reflection")
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(title = "Previous Entries (${state.journalEntries.size})")
            }

            if (state.journalEntries.isEmpty()) {
                item {
                    EmptyStateCard(
                        iconName = "auto_stories",
                        title = "No journal entries yet",
                        subtitle = "Take 2 minutes tonight to capture your wins and lessons."
                    )
                }
            } else {
                items(state.journalEntries, key = { "journal_${it.id}" }) { entry ->
                    val entryMood = JournalMood.fromCode(entry.mood)
                    val entryDate = DateUtils.parseIsoDate(entry.date)
                    val preview = listOf(entry.accomplished, entry.howWasDay, entry.learned, entry.improveTomorrow)
                        .firstOrNull { it.isNotBlank() } ?: "No text added."

                    DisciplineCard(
                        contentPadding = 14.dp,
                        onClick = { selectedDate = entryDate }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(entryMood.colorHex))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = DateUtils.formatDisplayDate(entryDate),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(entryMood.colorHex).copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = entryMood.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(entryMood.colorHex),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            IconButton(
                                onClick = { pendingDelete = entry },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ext.accentRed.copy(alpha = 0.8f), modifier = Modifier.size(17.dp))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    pendingDelete?.let { entry ->
        ConfirmActionDialog(
            title = "Delete Journal Entry?",
            message = "Delete your reflection for ${DateUtils.formatShortDate(DateUtils.parseIsoDate(entry.date))}?",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                onDeleteEntry(entry)
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun ReflectionField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    )
}
