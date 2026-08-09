package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ScheduleStatus
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.ui.theme.*
import com.example.util.CalendarManager
import com.example.util.bounceOnClick
import com.example.util.bounceOnPress

@Composable
fun TaskCard(
    task: TaskEntity,
    onLogProgressClicked: () -> Unit,
    onSnoozeClicked: () -> Unit,
    onToggleCalendarSync: () -> Unit,
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val category = TaskCategory.fromString(task.category)
    val status = ScheduleStatus.fromString(task.status)

    val (categoryColor, categoryFill, categoryIcon) = when (category) {
        TaskCategory.CODING -> Triple(CodingCategoryColor, CodingCategoryFill, Icons.Default.Code)
        TaskCategory.GUITAR -> Triple(GuitarCategoryColor, GuitarCategoryFill, Icons.Default.MusicNote)
        TaskCategory.OTHER -> Triple(CreativeCategoryColor, CreativeCategoryFill, Icons.Default.RocketLaunch)
    }

    val statusColor = when (status) {
        ScheduleStatus.BEHIND_SCHEDULE -> StatusBehindSchedule // #FF4757 Red
        ScheduleStatus.AT_RISK -> StatusAtRisk               // #FFB84A Amber
        ScheduleStatus.ON_TRACK -> StatusOnTrack              // #3DDC97 Green
        ScheduleStatus.COMPLETED -> StatusCompleted            // #6C63FF Purple
    }

    val animatedProgress by animateFloatAsState(
        targetValue = task.progressPercentage / 100f,
        label = "taskProgress"
    )

    val now = System.currentTimeMillis()
    val isCurrentlySnoozed = task.reminderSnoozedUntil > now
    val snoozeTimeRemainingText = if (isCurrentlySnoozed) {
        val diffMs = task.reminderSnoozedUntil - now
        val diffHours = (diffMs / 3600_000L).coerceAtLeast(1)
        "Snoozed (${diffHours}h left)"
    } else {
        "Snooze (${task.snoozeIntervalHours}h)"
    }

    val buttonInteractionSource = remember { MutableInteractionSource() }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface // #1A1D29
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("task_card_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Colored Left Edge 5dp Strip Indicating Schedule Status
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(statusColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Top Row: Category Tag, Schedule Status Badge, & Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Category Chip with Icon & Accessibility Label
                        Surface(
                            color = categoryFill,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Surface(
                                    color = categoryColor,
                                    shape = CircleShape,
                                    modifier = Modifier.size(16.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = categoryIcon,
                                            contentDescription = category.displayName,
                                            tint = Color.White,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = category.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = categoryColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Schedule Status Badge
                        Surface(
                            color = statusColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = status.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Edit / Delete Actions with Full Accessibility Labels
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEditClicked,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.cd_edit_task),
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = onDeleteClicked,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.cd_delete_task),
                                tint = StatusBehindSchedule,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Task Title
                Text(
                    text = task.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.description,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Bar & Stats
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Progress: ${task.progressPercentage}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AndyPrimary
                        )

                        Text(
                            text = "Time: ${String.format("%.1f", task.spentHours)}h / ${String.format("%.1f", task.estimatedHours)}h",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (task.progressPercentage >= 100) StatusCompleted else statusColor,
                        trackColor = DarkSurfaceElevated
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Badges: Calendar Sync & Snooze Indicator with Accessibility Labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Calendar Sync Button
                    Surface(
                        color = if (task.isCalendarSynced) CodedPrimary.copy(alpha = 0.18f) else DarkSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .bounceOnClick {
                                onToggleCalendarSync()
                                CalendarManager.insertCalendarEvent(context, task)
                            }
                            .testTag("calendar_sync_button_${task.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = stringResource(R.string.cd_toggle_calendar_sync),
                                tint = if (task.isCalendarSynced) CodedPrimary else TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (task.isCalendarSynced) "Calendar Synced 📅" else "Sync Calendar",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (task.isCalendarSynced) CodedPrimary else TextSecondary
                            )
                        }
                    }

                    // Snooze Interval Indicator Button
                    Surface(
                        color = if (isCurrentlySnoozed) StatusSnoozed.copy(alpha = 0.2f) else DarkSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .bounceOnClick { onSnoozeClicked() }
                            .testTag("snooze_button_${task.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Alarm,
                                contentDescription = stringResource(R.string.cd_snooze_reminder),
                                tint = if (isCurrentlySnoozed) StatusSnoozed else TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = snoozeTimeRemainingText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCurrentlySnoozed) StatusSnoozed else TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Action Button: Log Progress (#FF6B4A) with Accessibility Label
                Button(
                    onClick = onLogProgressClicked,
                    interactionSource = buttonInteractionSource,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AndyPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceOnPress(buttonInteractionSource)
                        .testTag("log_progress_btn_${task.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddTask,
                            contentDescription = stringResource(R.string.cd_log_progress),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Log Progress",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
