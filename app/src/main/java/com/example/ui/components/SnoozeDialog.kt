package com.example.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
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
    var isCustomMode by remember { mutableStateOf(false) }
    var customHoursText by remember { mutableStateOf("") }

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
                            contentDescription = stringResource(R.string.cd_snooze_reminder),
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
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Snooze reminders for '${task.title}' until progress is logged:",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Segmented Selector Pills: 6h / 12h / 1 Day / Custom
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        6 to "6h",
                        12 to "12h",
                        24 to "1 Day"
                    ).forEach { (hours, label) ->
                        val isSelected = !isCustomMode && selectedHours == hours
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) CodedPrimary else DarkSurface,
                            border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, StatusSnoozed) else null,
                            modifier = Modifier
                                .weight(1f)
                                .bounceOnClick {
                                    isCustomMode = false
                                    selectedHours = hours
                                }
                                .testTag("snooze_option_${hours}h")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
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

                    // Custom Hours Toggle Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCustomMode) CodedPrimary else DarkSurface,
                        border = if (!isCustomMode) androidx.compose.foundation.BorderStroke(1.dp, StatusSnoozed) else null,
                        modifier = Modifier
                            .weight(1f)
                            .bounceOnClick { isCustomMode = true }
                            .testTag("snooze_option_custom")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = "Custom",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCustomMode) Color.White else StatusSnoozed
                            )
                        }
                    }
                }

                if (isCustomMode) {
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customHoursText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 3) {
                                customHoursText = input
                                input.toIntOrNull()?.let { h ->
                                    if (h in 1..168) selectedHours = h
                                }
                            }
                        },
                        label = { Text("Custom Snooze Duration (Hours)", color = TextSecondary) },
                        placeholder = { Text("e.g., 4, 18, or 48", color = StatusSnoozed) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CodedPrimary,
                            unfocusedBorderColor = DarkSurface,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_snooze_input")
                    )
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
                    Text("Snooze Reminder ($selectedHours Hours)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
