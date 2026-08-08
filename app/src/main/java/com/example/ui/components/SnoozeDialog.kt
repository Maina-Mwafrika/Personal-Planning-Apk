package com.example.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.TaskEntity
import com.example.ui.theme.*
import com.example.util.bounceOnClick
import com.example.util.bounceOnPress

@Composable
fun SnoozeDialog(
    task: TaskEntity,
    onDismiss: () -> Unit,
    onSnoozeConfirmed: (hours: Int) -> Unit
) {
    var selectedHours by remember { mutableStateOf(task.snoozeIntervalHours) }
    val submitInteractionSource = remember { MutableInteractionSource() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DarkSurfaceElevated, // #232735
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("snooze_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = "Snooze",
                            tint = AndyPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Set Snooze Interval",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Snooze reminders for '${task.title}' until progress is logged:",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Segmented Selector Pills: 6h / 12h / 1 Day (Selected filled #4A6BFF, unselected outlined #7A7F9A)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        6 to "6 Hours",
                        12 to "12 Hours",
                        24 to "1 Day"
                    ).forEach { (hours, label) ->
                        val isSelected = selectedHours == hours
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) CodedPrimary else DarkSurface,
                            border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, StatusSnoozed) else null,
                            modifier = Modifier
                                .weight(1f)
                                .bounceOnClick { selectedHours = hours }
                                .testTag("snooze_option_${hours}h")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else StatusSnoozed
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = CodedPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "⏳ The task will remain snoozed for $selectedHours hours or until progress is logged in the app.",
                        fontSize = 11.sp,
                        color = CodedPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { onSnoozeConfirmed(selectedHours) },
                    interactionSource = submitInteractionSource,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AndyPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .bounceOnPress(submitInteractionSource)
                        .testTag("confirm_snooze_btn")
                ) {
                    Text("Snooze Reminder", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
