package com.dailydiscipline.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

data class IconChoice(val key: String, val label: String, val icon: ImageVector)

object IconRegistry {
    val allChoices: List<IconChoice> = listOf(
        IconChoice("wb_sunny", "Morning", Icons.Rounded.WbSunny),
        IconChoice("self_improvement", "Meditate", Icons.Rounded.SelfImprovement),
        IconChoice("spa", "Naam Jap", Icons.Rounded.Spa),
        IconChoice("fitness_center", "Exercise", Icons.Rounded.FitnessCenter),
        IconChoice("menu_book", "Reading", Icons.AutoMirrored.Rounded.MenuBook),
        IconChoice("water_drop", "Water", Icons.Rounded.WaterDrop),
        IconChoice("school", "Study", Icons.Rounded.School),
        IconChoice("flag", "Goal", Icons.Rounded.Flag),
        IconChoice("phone_disabled", "No Social", Icons.Rounded.PhoneDisabled),
        IconChoice("bedtime", "Sleep", Icons.Rounded.Bedtime),
        IconChoice("directions_walk", "Walk", Icons.AutoMirrored.Rounded.DirectionsWalk),
        IconChoice("restaurant", "Meal", Icons.Rounded.Restaurant),
        IconChoice("work", "Work", Icons.Rounded.Work),
        IconChoice("edit_note", "Notes", Icons.Rounded.EditNote),
        IconChoice("auto_stories", "Journal", Icons.Rounded.AutoStories),
        IconChoice("local_fire_department", "Streak", Icons.Rounded.LocalFireDepartment),
        IconChoice("psychology", "Mindset", Icons.Rounded.Psychology),
        IconChoice("timer", "Focus", Icons.Rounded.Timer),
        IconChoice("code", "Code", Icons.Rounded.Code),
        IconChoice("favorite", "Health", Icons.Rounded.Favorite),
        IconChoice("lightbulb", "Idea", Icons.Rounded.Lightbulb),
        IconChoice("music_note", "Music", Icons.Rounded.MusicNote),
        IconChoice("savings", "Finance", Icons.Rounded.Savings),
        IconChoice("star", "Star", Icons.Rounded.Star),
        IconChoice("schedule", "Time", Icons.Rounded.Schedule),
        IconChoice("check_circle", "Check", Icons.Rounded.CheckCircle)
    )

    private val map = allChoices.associateBy { it.key }

    fun iconFor(key: String?): ImageVector =
        map[key]?.icon ?: Icons.Rounded.CheckCircle

    val accentPalette: List<Long> = listOf(
        0xFF8B5CF6, // Purple
        0xFF10B981, // Green
        0xFFF59E0B, // Amber
        0xFF38BDF8, // Cyan
        0xFF60A5FA, // Blue
        0xFFEC4899, // Pink
        0xFF6366F1, // Indigo
        0xFFEF4444  // Coral Red
    )
}
