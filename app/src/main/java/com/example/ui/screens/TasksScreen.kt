package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ScheduleStatus
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.ui.components.ConfettiExplosion
import com.example.ui.components.TaskCard
import com.example.ui.theme.*
import com.example.util.bounceOnClick
import com.example.util.bounceOnPress
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    allTasksCount: Int,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    selectedStatusFilter: String,
    onStatusFilterSelected: (String) -> Unit,
    onLogProgressClicked: (TaskEntity) -> Unit,
    onSnoozeClicked: (TaskEntity) -> Unit,
    onToggleCalendarSync: (TaskEntity) -> Unit,
    onEditClicked: (TaskEntity) -> Unit,
    onDeleteClicked: (TaskEntity) -> Unit,
    onCreateNewTaskClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Active Today, 1: Done/Upcoming, 2: Behind/At Risk
    var showConfetti by remember { mutableStateOf(false) }

    val onTrackCount = tasks.count { it.status == ScheduleStatus.ON_TRACK.name }
    val atRiskCount = tasks.count { it.status == ScheduleStatus.AT_RISK.name }
    val behindCount = tasks.count { it.status == ScheduleStatus.BEHIND_SCHEDULE.name }

    // End of today timestamp for proper date-based filtering
    val todayEndMillis = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    val filteredByTabTasks = when (activeTab) {
        0 -> tasks.filter { it.progressPercentage < 100 && it.targetDate <= todayEndMillis + (24 * 3600_000L) } // Active Today / Due Soon
        1 -> tasks.filter { it.progressPercentage >= 100 || it.targetDate > todayEndMillis + (24 * 3600_000L) } // Done or Upcoming Future
        2 -> tasks.filter { it.status == ScheduleStatus.BEHIND_SCHEDULE.name || it.status == ScheduleStatus.AT_RISK.name }
        else -> tasks
    }

    val fabInteractionSource = remember { MutableInteractionSource() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Status Summary Pills Row (Horizontal Scroll Cards: On Track, At Risk, Behind)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_summary_pills")
            ) {
                // On Track Pill (#3DDC97)
                item {
                    val isSelected = selectedStatusFilter == ScheduleStatus.ON_TRACK.name
                    Surface(
                        color = StatusOnTrack.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusOnTrack),
                        modifier = Modifier.bounceOnClick {
                            onStatusFilterSelected(if (isSelected) "ALL" else ScheduleStatus.ON_TRACK.name)
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(StatusOnTrack)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "On Track: $onTrackCount",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusOnTrack
                            )
                        }
                    }
                }

                // At Risk Pill (#FFB84A)
                item {
                    val isSelected = selectedStatusFilter == ScheduleStatus.AT_RISK.name
                    Surface(
                        color = StatusAtRisk.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusAtRisk),
                        modifier = Modifier.bounceOnClick {
                            onStatusFilterSelected(if (isSelected) "ALL" else ScheduleStatus.AT_RISK.name)
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(StatusAtRisk)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "At Risk: $atRiskCount",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusAtRisk
                            )
                        }
                    }
                }

                // Behind Schedule Pill (#FF4757)
                item {
                    val isSelected = selectedStatusFilter == ScheduleStatus.BEHIND_SCHEDULE.name
                    Surface(
                        color = StatusBehindSchedule.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusBehindSchedule),
                        modifier = Modifier.bounceOnClick {
                            onStatusFilterSelected(if (isSelected) "ALL" else ScheduleStatus.BEHIND_SCHEDULE.name)
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(StatusBehindSchedule)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Behind: $behindCount",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusBehindSchedule
                            )
                        }
                    }
                }
            }

            // Top View Tabs ("Active Today", "Done / Upcoming", "Behind / At Risk")
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = DarkBackground,
                contentColor = AndyPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = {
                        Text(
                            text = stringResource(R.string.tab_active_today) + " (${tasks.count { it.progressPercentage < 100 && it.targetDate <= todayEndMillis + (24 * 3600_000L) }})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = {
                        Text(
                            text = stringResource(R.string.tab_done_upcoming),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = {
                        Text(
                            text = stringResource(R.string.tab_behind_at_risk) + " (${behindCount + atRiskCount})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (behindCount > 0) StatusBehindSchedule else TextSecondary
                        )
                    }
                )
            }

            // Category Filter Pills Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("category_filter_row")
            ) {
                item {
                    val isSelected = selectedCategory == "ALL"
                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategorySelected("ALL") },
                        label = { Text("All ($allTasksCount)", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AndyPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = DarkSurface,
                            labelColor = TextSecondary
                        )
                    )
                }

                items(TaskCategory.values().toList()) { cat ->
                    val isSelected = selectedCategory.equals(cat.displayName, ignoreCase = true)
                    val catColor = when(cat) {
                        TaskCategory.CODING -> CodingCategoryColor
                        TaskCategory.GUITAR -> GuitarCategoryColor
                        TaskCategory.OTHER -> CreativeCategoryColor
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategorySelected(cat.displayName) },
                        label = { Text("${cat.emoji} ${cat.displayName}", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = catColor,
                            selectedLabelColor = Color.White,
                            containerColor = DarkSurface,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            // Main Tasks List or Empty State
            if (filteredByTabTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = AndyPrimary.copy(alpha = 0.15f),
                            shape = CircleShape,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ListAlt,
                                    contentDescription = stringResource(R.string.cd_add_new_task),
                                    tint = AndyPrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "No Tasks in this Filter",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Tap 'New Task' to create one or select another filter view.",
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 80.dp),
                    modifier = Modifier.testTag("tasks_list")
                ) {
                    items(filteredByTabTasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onLogProgressClicked = {
                                showConfetti = true
                                onLogProgressClicked(task)
                            },
                            onSnoozeClicked = { onSnoozeClicked(task) },
                            onToggleCalendarSync = { onToggleCalendarSync(task) },
                            onEditClicked = { onEditClicked(task) },
                            onDeleteClicked = { onDeleteClicked(task) }
                        )
                    }
                }
            }
        }

        // Confetti Particle Burst
        ConfettiExplosion(isVisible = showConfetti) {
            showConfetti = false
        }

        // Bouncy Floating Action Button (#FF6B4A - Andy Coral) with Accessibility Label
        FloatingActionButton(
            onClick = onCreateNewTaskClicked,
            interactionSource = fabInteractionSource,
            containerColor = AndyPrimary,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .bounceOnPress(fabInteractionSource)
                .testTag("add_task_fab")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_add_new_task)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Task", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}
