package com.dailydiscipline.app.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailydiscipline.app.BuildConfig
import com.dailydiscipline.app.domain.model.NotificationSoundType
import com.dailydiscipline.app.domain.model.ThemeMode
import com.dailydiscipline.app.notifications.ReminderScheduler
import com.dailydiscipline.app.ui.AppUiState
import com.dailydiscipline.app.ui.components.DisciplineCard
import com.dailydiscipline.app.ui.components.TimePickerDialogWrapper
import com.dailydiscipline.app.ui.theme.DisciplineTheme
import com.dailydiscipline.app.util.DateUtils
import kotlinx.coroutines.launch
import java.time.DayOfWeek

@Composable
fun ProfileSettingsScreen(
    state: AppUiState,
    onUpdateProfile: (String, String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetStartOfWeek: (DayOfWeek) -> Unit,
    onSetDailyResetTime: (Int, Int) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetHabitRemindersEnabled: (Boolean) -> Unit,
    onSetRoutineRemindersEnabled: (Boolean) -> Unit,
    onSetNotificationSound: (NotificationSoundType) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onResetAppData: (restoreDefaults: Boolean) -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = DisciplineTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = state.settings

    var hasNotifPermission by remember { mutableStateOf(ReminderScheduler.hasNotificationPermission(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = ReminderScheduler.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        onMessage(if (granted) "Notification permission granted" else "Notification permission denied")
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    onMessage("Backup exported successfully")
                }.onFailure {
                    onMessage("Export failed: ${it.message}")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Could not read file")
                }.onSuccess { raw ->
                    onRestoreBackupJson(raw)
                }.onFailure {
                    onMessage("Failed to read backup file")
                }
            }
        }
    }

    var showProfileDialog by remember { mutableStateOf(false) }
    var showResetTimePicker by remember { mutableStateOf(false) }
    var showResetDataDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Profile & Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // User Profile Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(ext.navyGradientStart, ext.navyGradientEnd)))
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(ext.accentPurple),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = settings.userName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = settings.userName,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = settings.userMotto,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 2
                                )
                            }
                            IconButton(onClick = { showProfileDialog = true }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = Color.White)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStatPill("Streak", "${state.report.currentOverallStreak}d")
                            ProfileStatPill("Completed", "${state.report.totalCompletedAllTime}")
                            ProfileStatPill("Goals", "${state.goals.count { it.isCompleted }}/${state.goals.size}")
                        }
                    }
                }
            }
        }

        // Quick Links to Journal & Goals
        item {
            DisciplineCard(contentPadding = 4.dp) {
                SettingsRowItem(
                    icon = Icons.Rounded.AutoStories,
                    title = "Journal & Reflection",
                    subtitle = "${state.journalEntries.size} saved reflections",
                    iconTint = ext.accentPurple,
                    onClick = onNavigateToJournal
                )
                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.Flag,
                    title = "Personal Goals",
                    subtitle = "${state.goals.count { !it.isCompleted }} active • ${state.goals.count { it.isCompleted }} achieved",
                    iconTint = ext.accentGreen,
                    onClick = onNavigateToGoals
                )
            }
        }

        // Appearance
        item {
            DisciplineCard(contentPadding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = ext.accentPurple, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                }
            }
        }

        // Notification Settings
        item {
            DisciplineCard(contentPadding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ext.accentGreen, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Notifications & Reminders", style = MaterialTheme.typography.titleMedium)
                }
                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.accentAmber.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Permission required for alerts",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.accentAmber,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Grant", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                SwitchSettingRow("All Notifications", "Master switch for reminders", settings.notificationsEnabled, onSetNotificationsEnabled)
                SwitchSettingRow("Habit Reminders", "Wake-up, meditation, exercise & bedtime", settings.habitRemindersEnabled, onSetHabitRemindersEnabled, enabled = settings.notificationsEnabled)
                SwitchSettingRow("Routine Reminders", "Time-block schedule alerts", settings.routineRemindersEnabled, onSetRoutineRemindersEnabled, enabled = settings.notificationsEnabled)
                SwitchSettingRow("Vibration", "Vibrate on scheduled reminders", settings.vibrationEnabled, onSetVibrationEnabled, enabled = settings.notificationsEnabled)

                Spacer(Modifier.height(8.dp))
                Text("Notification Sound", style = MaterialTheme.typography.labelLarge, color = ext.mutedText)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NotificationSoundType.entries.forEach { sound ->
                        FilterChip(
                            selected = settings.notificationSound == sound,
                            onClick = { onSetNotificationSound(sound) },
                            label = {
                                Text(
                                    when (sound) {
                                        NotificationSoundType.DEFAULT -> "Default"
                                        NotificationSoundType.ALARM -> "Alarm"
                                        NotificationSoundType.SILENT -> "Silent"
                                    }
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onSendTestNotification,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Test Alert")
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !ReminderScheduler.canScheduleExactAlarms(context)) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Exact Alarms")
                        }
                    }
                }
            }
        }

        // Schedule Preferences
        item {
            DisciplineCard(contentPadding = 4.dp) {
                SettingsRowItem(
                    icon = Icons.Rounded.CalendarToday,
                    title = "Start of Week",
                    subtitle = if (settings.startOfWeek == DayOfWeek.MONDAY) "Monday" else "Sunday",
                    iconTint = ext.accentPurple,
                    onClick = {
                        val next = if (settings.startOfWeek == DayOfWeek.MONDAY) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
                        onSetStartOfWeek(next)
                    }
                )
                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.Schedule,
                    title = "Daily Reset Time",
                    subtitle = "New day starts at ${DateUtils.formatTime12h(settings.dailyResetHour, settings.dailyResetMinute)}",
                    iconTint = ext.accentCyan,
                    onClick = { showResetTimePicker = true }
                )
            }
        }

        // Backup & Data
        item {
            DisciplineCard(contentPadding = 4.dp) {
                SettingsRowItem(
                    icon = Icons.Rounded.Backup,
                    title = "Export Backup (JSON)",
                    subtitle = "Save habits, history, routine, journal & goals",
                    iconTint = ext.accentGreen,
                    onClick = {
                        val filename = "daily_discipline_backup_${DateUtils.toIsoDate(state.today)}.json"
                        exportLauncher.launch(filename)
                    }
                )
                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.Restore,
                    title = "Restore Backup",
                    subtitle = "Import a previously exported JSON file",
                    iconTint = ext.accentPurple,
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                )
                HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.DeleteForever,
                    title = "Reset App Data",
                    subtitle = "Clear history and optionally restore defaults",
                    iconTint = ext.accentRed,
                    onClick = { showResetDataDialog = true }
                )
            }
        }

        // About App
        item {
            DisciplineCard(contentPadding = 4.dp) {
                SettingsRowItem(
                    icon = Icons.Rounded.Info,
                    title = "About Daily Discipline",
                    subtitle = "Version ${BuildConfig.VERSION_NAME} • 100% Offline-First",
                    iconTint = ext.mutedText,
                    onClick = { showAboutDialog = true }
                )
            }
        }
    }

    if (showProfileDialog) {
        EditProfileDialog(
            currentName = settings.userName,
            currentMotto = settings.userMotto,
            onDismiss = { showProfileDialog = false },
            onSave = { name, motto ->
                onUpdateProfile(name, motto)
                showProfileDialog = false
            }
        )
    }

    if (showResetTimePicker) {
        TimePickerDialogWrapper(
            initialHour = settings.dailyResetHour,
            initialMinute = settings.dailyResetMinute,
            title = "Custom Daily Reset Time",
            onDismiss = { showResetTimePicker = false },
            onConfirm = { h, m ->
                onSetDailyResetTime(h, m)
                showResetTimePicker = false
            }
        )
    }

    if (showResetDataDialog) {
        AlertDialog(
            onDismissRequest = { showResetDataDialog = false },
            title = { Text("Reset App Data?") },
            text = { Text("Choose whether to restore the default habits, routine, and goals, or start completely blank. All history and journal entries will be cleared.") },
            confirmButton = {
                Button(onClick = {
                    onResetAppData(true)
                    showResetDataDialog = false
                }) {
                    Text("Reset to Defaults")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onResetAppData(false)
                        showResetDataDialog = false
                    }) {
                        Text("Start Blank", color = ext.accentRed)
                    }
                    TextButton(onClick = { showResetDataDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Daily Discipline") },
            text = {
                Text(
                    "Habit & Routine Tracker v${BuildConfig.VERSION_NAME}\n\n" +
                        "Built with Kotlin, Jetpack Compose, Material 3, Room Database, DataStore, AlarmManager, and WorkManager.\n\n" +
                        "All your habits, reflections, routines, and goals stay privately on your device — no account or internet required."
                )
            },
            confirmButton = {
                Button(onClick = { showAboutDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ProfileStatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = DisciplineTheme.colors.mutedText)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = DisciplineTheme.colors.mutedText
        )
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else DisciplineTheme.colors.mutedText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = DisciplineTheme.colors.mutedText
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
private fun EditProfileDialog(
    currentName: String,
    currentMotto: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var motto by remember { mutableStateOf(currentMotto) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = motto,
                    onValueChange = { motto = it },
                    label = { Text("Personal Motto") },
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, motto) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
