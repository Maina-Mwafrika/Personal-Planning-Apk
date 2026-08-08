package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.ui.theme.*
import com.example.util.bounceOnClick
import com.example.util.bounceOnPress

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditTaskSheet(
    taskToEdit: TaskEntity?,
    onDismiss: () -> Unit,
    onSaveTask: (
        title: String,
        description: String,
        category: String,
        targetDate: Long,
        estimatedHours: Float,
        snoozeIntervalHours: Int,
        syncToCalendar: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var description by remember { mutableStateOf(taskToEdit?.description ?: "") }
    var selectedCategory by remember { mutableStateOf(taskToEdit?.category ?: TaskCategory.CODING.displayName) }
    var estimatedHours by remember { mutableStateOf(taskToEdit?.estimatedHours ?: 10f) }
    var snoozeIntervalHours by remember { mutableStateOf(taskToEdit?.snoozeIntervalHours ?: 12) }
    var syncToCalendar by remember { mutableStateOf(taskToEdit?.isCalendarSynced ?: true) }

    val now = System.currentTimeMillis()
    var targetDaysOffset by remember { mutableStateOf(3) }

    val calculatedTargetDate = remember(targetDaysOffset) {
        now + (targetDaysOffset * 24 * 3600_000L)
    }

    val submitInteractionSource = remember { MutableInteractionSource() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DarkSurfaceElevated, // #232735
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.testTag("create_task_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (taskToEdit == null) "Create New Task" else "Edit Task",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Task Title Input Field (#1A1D29 fill, #4A6BFF focus border)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title", color = TextSecondary) },
                placeholder = { Text("e.g., Master Guitar Solo or Build Auth Module", color = StatusSnoozed) },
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
                    .testTag("task_title_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Description Input Field
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Task Notes / Objectives", color = TextSecondary) },
                placeholder = { Text("Details on what needs to be accomplished...", color = StatusSnoozed) },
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
                    .testTag("task_desc_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Category Selector Toggle Cards ("Coding" #4A6BFF, "Guitar" #FF6B4A, "+Custom" #3DDC97)
            Text(
                text = "Category:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskCategory.values().forEach { cat ->
                    val isSelected = selectedCategory.equals(cat.displayName, ignoreCase = true)
                    val catColor = when (cat) {
                        TaskCategory.CODING -> CodedPrimary   // #4A6BFF
                        TaskCategory.GUITAR -> AndyPrimary   // #FF6B4A
                        TaskCategory.OTHER -> StatusOnTrack  // #3DDC97
                    }

                    Surface(
                        color = if (isSelected) catColor else DarkSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .bounceOnClick { selectedCategory = cat.displayName }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Text(text = cat.emoji, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = cat.displayName.split(" ").first(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Target Deadline Offset
            Text(
                text = "Target Deadline:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1 to "+1 Day", 3 to "+3 Days", 7 to "+1 Week", 14 to "+2 Weeks").forEach { (days, label) ->
                    val isSelected = targetDaysOffset == days
                    Surface(
                        color = if (isSelected) CodedPrimary else DarkSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .bounceOnClick { targetDaysOffset = days }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Estimated Hours Slider
            Text(
                text = "Estimated Time: ${estimatedHours.toInt()} Hours",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Slider(
                value = estimatedHours,
                onValueChange = { estimatedHours = it },
                valueRange = 1f..40f,
                steps = 39,
                colors = SliderDefaults.colors(
                    thumbColor = AndyPrimary,
                    activeTrackColor = AndyPrimary,
                    inactiveTrackColor = DarkSurface
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Snooze Selector: Segmented Control Pills ("6h" / "12h" / "1 Day")
            Text(
                text = "Reminder Snooze Interval:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(6 to "6 Hours", 12 to "12 Hours", 24 to "1 Day").forEach { (hours, label) ->
                    val isSelected = snoozeIntervalHours == hours
                    Surface(
                        color = if (isSelected) CodedPrimary else DarkSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, StatusSnoozed) else null,
                        modifier = Modifier
                            .weight(1f)
                            .bounceOnClick { snoozeIntervalHours = hours }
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
            }

            Spacer(modifier = Modifier.height(14.dp))

            // System Calendar Sync Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sync Event to System Calendar 📅",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Switch(
                    checked = syncToCalendar,
                    onCheckedChange = { syncToCalendar = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = CodedPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save Task Primary Action Button (#FF6B4A)
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSaveTask(
                            title,
                            description,
                            selectedCategory,
                            calculatedTargetDate,
                            estimatedHours,
                            snoozeIntervalHours,
                            syncToCalendar
                        )
                    }
                },
                enabled = title.isNotBlank(),
                interactionSource = submitInteractionSource,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AndyPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .bounceOnPress(submitInteractionSource)
                    .testTag("save_task_btn")
            ) {
                Text(
                    text = if (taskToEdit == null) "Create Task 🚀" else "Save Changes ✨",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
