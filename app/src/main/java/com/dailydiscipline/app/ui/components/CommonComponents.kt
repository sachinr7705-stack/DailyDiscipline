package com.dailydiscipline.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailydiscipline.app.domain.analytics.DayBarMetric
import com.dailydiscipline.app.ui.theme.DisciplineTheme

@Composable
fun DisciplineCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = BorderStroke(1.dp, DisciplineTheme.colors.cardBorder)
    if (onClick != null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = border,
            onClick = onClick
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = border
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun HabitIconBadge(
    iconName: String,
    colorHex: Long,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    val accent = Color(colorHex)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = IconRegistry.iconFor(iconName),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = DisciplineTheme.colors.accentPurple,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun AnimatedProgressRing(
    percentage: Int,
    size: Dp = 112.dp,
    strokeWidth: Dp = 11.dp,
    subtitle: String? = null,
    startColor: Color = DisciplineTheme.colors.accentPurple,
    endColor: Color = DisciplineTheme.colors.accentGreen,
    trackColor: Color = Color.White.copy(alpha = 0.14f),
    valueColor: Color = Color.White,
    subtitleColor: Color = Color.White.copy(alpha = 0.72f)
) {
    val targetFraction = (percentage.coerceIn(0, 100)) / 100f
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "progress_ring"
    )

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedFraction > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to startColor,
                        0.55f to endColor,
                        1.0f to startColor
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedFraction * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${percentage.coerceIn(0, 100)}%",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (size >= 110.dp) 22.sp else 17.sp
                ),
                color = valueColor
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor
                )
            }
        }
    }
}

@Composable
fun WeeklyBarChart(
    bars: List<DayBarMetric>,
    modifier: Modifier = Modifier,
    height: Dp = 156.dp
) {
    val ext = DisciplineTheme.colors
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val labelColor = ext.mutedText

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEach { bar ->
                val animatedPct by animateFloatAsState(
                    targetValue = (bar.percentage.coerceIn(0, 100)) / 100f,
                    animationSpec = tween(550, easing = FastOutSlowInEasing),
                    label = "bar_${bar.label}"
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = if (bar.total > 0) "${bar.percentage}%" else "-",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (bar.percentage >= 80) ext.accentGreen else labelColor,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(6.dp))
                    Canvas(
                        modifier = Modifier
                            .width(18.dp)
                            .height(height - 46.dp)
                    ) {
                        val radius = CornerRadius(size.width / 2f, size.width / 2f)
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = radius
                        )
                        if (animatedPct > 0f) {
                            val barHeight = (size.height * animatedPct).coerceAtLeast(size.width)
                            val topY = size.height - barHeight
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = if (bar.percentage >= 80) {
                                        listOf(ext.accentGreen, Color(0xFF059669))
                                    } else {
                                        listOf(ext.accentPurple, Color(0xFF6366F1))
                                    },
                                    startY = topY,
                                    endY = size.height
                                ),
                                topLeft = Offset(0f, topY),
                                size = Size(size.width, barHeight),
                                cornerRadius = radius
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = bar.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlyTrendChart(
    bars: List<DayBarMetric>,
    modifier: Modifier = Modifier,
    height: Dp = 150.dp
) {
    val ext = DisciplineTheme.colors
    val gridColor = ext.cardBorder
    val lineColor = ext.accentPurple
    val fillTop = ext.accentPurple.copy(alpha = 0.32f)
    val fillBottom = ext.accentGreen.copy(alpha = 0.02f)
    val dotColor = ext.accentGreen

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            if (bars.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            val padY = 12f
            val usableH = (h - padY * 2f).coerceAtLeast(10f)

            // Reference horizontal grid lines (0%, 50%, 100%)
            listOf(0f, 0.5f, 1f).forEach { level ->
                val y = padY + usableH * (1f - level)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5f
                )
            }

            val stepX = if (bars.size > 1) w / (bars.size - 1) else w
            val points = bars.mapIndexed { idx, metric ->
                val x = idx * stepX
                val y = padY + usableH * (1f - (metric.percentage.coerceIn(0, 100) / 100f))
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val areaPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, h - padY)
                lineTo(points.first().x, h - padY)
                close()
            }

            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(listOf(fillTop, fillBottom))
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )

            // Highlight latest point
            val last = points.last()
            drawCircle(color = dotColor, radius = 9f, center = last)
            drawCircle(color = Color.White, radius = 4f, center = last)
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = bars.firstOrNull()?.let { "${it.date.month.name.take(3).lowercase().replaceFirstChar { c -> c.uppercase() }} ${it.date.dayOfMonth}" } ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText
            )
            Text(
                text = "Last 30 Days",
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText
            )
            Text(
                text = "Today",
                style = MaterialTheme.typography.labelSmall,
                color = ext.accentGreen
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    iconName: String,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    DisciplineCard(modifier = modifier, contentPadding = 24.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(DisciplineTheme.colors.accentPurpleSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IconRegistry.iconFor(iconName),
                    contentDescription = null,
                    tint = DisciplineTheme.colors.accentPurple,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = DisciplineTheme.colors.mutedText,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialogWrapper(
    initialHour: Int,
    initialMinute: Int,
    title: String = "Select Time",
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, 23),
        initialMinute = initialMinute.coerceIn(0, 59),
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.AccessTime, contentDescription = null) },
        title = { Text(title) },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(state.hour, state.minute) }) {
                Text("Set Time")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String = "Delete",
    isDestructive: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(containerColor = DisciplineTheme.colors.accentRed)
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
