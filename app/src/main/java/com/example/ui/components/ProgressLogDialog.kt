package com.example.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
fun ProgressLogDialog(
    task: TaskEntity,
    onDismiss: () -> Unit,
    onLogSubmitted: (note: String, timeSpentMinutes: Int, progressIncrement: Int) -> Unit
) {
    var selectedMinutes by remember { mutableStateOf(30) }
    var selectedIncrement by remember { mutableStateOf(10) }
    var noteText by remember { mutableStateOf("") }

    var isCustomMinsMode by remember { mutableStateOf(false) }
    var customMinsText by remember { mutableStateOf("") }

    var isCustomIncMode by remember { mutableStateOf(false) }
    var customIncText by remember { mutableStateOf("") }

    val submitInteractionSource = remember { MutableInteractionSource() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DarkSurfaceElevated, // #232735
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("progress_log_dialog")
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Log Task Progress",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = task.title,
                            fontSize = 13.sp,
                            color = AndyPrimary,
                            fontWeight = FontWeight.Medium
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

                Spacer(modifier = Modifier.height(16.dp))

                // Time Spent Selectors (Presets + Custom)
                Text(
                    text = "Time Spent on Task:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(15 to "+15m", 30 to "+30m", 60 to "+1h").forEach { (mins, label) ->
                        val isSelected = !isCustomMinsMode && selectedMinutes == mins
                        Surface(
                            color = if (isSelected) AndyPrimary else DarkSurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .bounceOnClick {
                                    isCustomMinsMode = false
                                    selectedMinutes = mins
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextSecondary
                                )
                            }
                        }
                    }

                    // Custom Minutes Pill
                    Surface(
                        color = if (isCustomMinsMode) AndyPrimary else DarkSurface,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .bounceOnClick { isCustomMinsMode = true }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "Custom",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCustomMinsMode) Color.White else TextSecondary
                            )
                        }
                    }
                }

                if (isCustomMinsMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customMinsText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 4) {
                                customMinsText = input
                                input.toIntOrNull()?.let { m ->
                                    if (m in 1..1440) selectedMinutes = m
                                }
                            }
                        },
                        label = { Text("Custom Minutes Worked", color = TextSecondary) },
                        placeholder = { Text("e.g., 20 or 90", color = StatusSnoozed) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndyPrimary,
                            unfocusedBorderColor = DarkSurface,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress % Increment Selectors (Presets + Custom)
                Text(
                    text = "Progress Added (%):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(5 to "+5%", 10 to "+10%", 25 to "+25%").forEach { (inc, label) ->
                        val isSelected = !isCustomIncMode && selectedIncrement == inc
                        Surface(
                            color = if (isSelected) CodedPrimary else DarkSurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .bounceOnClick {
                                    isCustomIncMode = false
                                    selectedIncrement = inc
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextSecondary
                                )
                            }
                        }
                    }

                    // Custom % Pill
                    Surface(
                        color = if (isCustomIncMode) CodedPrimary else DarkSurface,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .bounceOnClick { isCustomIncMode = true }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "Custom",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCustomIncMode) Color.White else TextSecondary
                            )
                        }
                    }
                }

                if (isCustomIncMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customIncText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 3) {
                                customIncText = input
                                input.toIntOrNull()?.let { p ->
                                    if (p in 1..100) selectedIncrement = p
                                }
                            }
                        },
                        label = { Text("Custom Progress Increase (%)", color = TextSecondary) },
                        placeholder = { Text("e.g., 15 or 33", color = StatusSnoozed) },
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
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Notes Input
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Progress Details / Session Notes", color = TextSecondary) },
                    placeholder = { Text("e.g., Practiced guitar solo, fixed auth bug", color = StatusSnoozed) },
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
                        .testTag("progress_note_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Informational Banner
                Surface(
                    color = AndyPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "💡 Logging progress (+${selectedMinutes}m, +${selectedIncrement}%) automatically clears active snooze reminders & updates schedule health!",
                        fontSize = 11.sp,
                        color = AndyPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Submit Action Button (#FF6B4A)
                Button(
                    onClick = {
                        onLogSubmitted(noteText, selectedMinutes, selectedIncrement)
                    },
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
                        .testTag("submit_progress_log_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.cd_log_progress)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Progress (+${selectedIncrement}%)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
