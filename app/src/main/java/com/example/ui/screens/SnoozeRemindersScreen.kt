package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.outlined.AlarmOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.ui.theme.AndyPrimary
import com.example.ui.theme.CodedPrimary
import com.example.ui.theme.StatusBehindSchedule
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import com.example.util.bounceOnPress

@Composable
fun SnoozeRemindersScreen(
    tasks: List<TaskEntity>,
    onLogProgressClicked: (TaskEntity) -> Unit,
    onSnoozeClicked: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val snoozedTasks = tasks.filter { it.reminderSnoozedUntil > now }
    val unsnoozedTasksNeedingAttention = tasks.filter { it.progressPercentage < 100 && it.reminderSnoozedUntil <= now }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("snooze_reminders_screen")
    ) {
        // Banner Explanation
        Surface(
            color = AndyPrimary.copy(alpha = 0.1f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Alarm,
                    contentDescription = null,
                    tint = AndyPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Customizable Snooze Engine (6h / 12h / 24h)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AndyPrimary
                    )
                    Text(
                        text = "Reminders are snoozed strictly for your chosen interval (6 hours, 12 hours, or 1 day) until progress is logged.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 80.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Active Snoozes Section
            item {
                Text(
                    text = "Active Snoozes (${snoozedTasks.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            if (snoozedTasks.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "No active snoozes. Tap 'Snooze' on any task card to mute reminders for 6h, 12h, or 24h.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(snoozedTasks, key = { "snooze_${it.id}" }) { task ->
                    val diffMs = task.reminderSnoozedUntil - now
                    val diffHours = (diffMs / 3600_000L).coerceAtLeast(1)

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${TaskCategory.fromString(task.category).emoji} ${task.category} • Snoozed for ${task.snoozeIntervalHours}h",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "⏳ Resumes in ~$diffHours hours unless progress is logged",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CodedPrimary
                                )
                            }

                            val logClearInteractionSource = remember { MutableInteractionSource() }
                            Button(
                                onClick = { onLogProgressClicked(task) },
                                interactionSource = logClearInteractionSource,
                                colors = ButtonDefaults.buttonColors(containerColor = AndyPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.bounceOnPress(logClearInteractionSource)
                            ) {
                                Text("Log & Clear", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Pending Reminders Section
            item {
                Text(
                    text = "Active Reminders (${unsnoozedTasksNeedingAttention.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            items(unsnoozedTasksNeedingAttention, key = { "unsnoozed_${it.id}" }) { task ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Progress: ${task.progressPercentage}% • Next interval: ${task.snoozeIntervalHours}h",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val snoozeActionInteractionSource = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = { onSnoozeClicked(task) },
                                interactionSource = snoozeActionInteractionSource,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.bounceOnPress(snoozeActionInteractionSource)
                            ) {
                                Text("Snooze (${task.snoozeIntervalHours}h)", fontSize = 11.sp)
                            }

                            val logActionInteractionSource = remember { MutableInteractionSource() }
                            Button(
                                onClick = { onLogProgressClicked(task) },
                                interactionSource = logActionInteractionSource,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AndyPrimary),
                                modifier = Modifier.bounceOnPress(logActionInteractionSource)
                            ) {
                                Text("Log", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
