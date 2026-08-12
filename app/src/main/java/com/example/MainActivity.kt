package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.TaskViewModel
import com.example.ui.components.AndyCodedHeader
import com.example.ui.components.CreateEditTaskSheet
import com.example.ui.components.ProgressLogDialog
import com.example.ui.components.SnoozeDialog
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DevicesSyncScreen
import com.example.ui.screens.SnoozeRemindersScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.AndyCodedTheme
import com.example.ui.theme.AndyPrimary
import com.example.ui.theme.CodedPrimary
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.StatusBehindSchedule
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.NotificationHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: TaskViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Respect the user's choice either way; reminders just won't fire if denied. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            AndyCodedTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                var currentTab by remember { mutableStateOf(0) } // 0: Tasks, 1: Snooze, 2: Calendar, 3: Devices

                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                // Open the progress dialog directly when launched from a reminder tap
                LaunchedEffect(uiState.tasks) {
                    val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
                    if (taskId != -1L) {
                        uiState.tasks.find { it.id == taskId }?.let { task ->
                            viewModel.openProgressLogDialog(task)
                        }
                        intent.removeExtra(NotificationHelper.EXTRA_TASK_ID)
                    }
                }

                // Handle Snackbar for Undo Delete
                LaunchedEffect(uiState.recentlyDeletedTask) {
                    val deleted = uiState.recentlyDeletedTask
                    if (deleted != null) {
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Task '${deleted.title}' deleted",
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.restoreLastDeletedTask()
                            } else {
                                viewModel.clearRecentlyDeletedTask()
                            }
                        }
                    }
                }

                Scaffold(
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = DarkSurfaceElevated,
                                contentColor = TextPrimary,
                                actionColor = AndyPrimary
                            )
                        }
                    },
                    topBar = {
                        AndyCodedHeader(
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChanged = viewModel::onSearchQueryChanged,
                            isSyncing = uiState.isSyncing,
                            lastSyncTimeFormatted = uiState.lastSyncTimeFormatted,
                            onForceSyncClicked = viewModel::triggerRealtimeDeviceSync
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("bottom_navigation")
                        ) {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == 0) Icons.Default.ListAlt else Icons.Outlined.ListAlt,
                                        contentDescription = stringResource(R.string.nav_tasks)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_tasks)) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = AndyPrimary)
                            )

                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == 1) Icons.Default.Alarm else Icons.Outlined.Alarm,
                                        contentDescription = stringResource(R.string.nav_snooze)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_snooze)) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = AndyPrimary)
                            )

                            NavigationBarItem(
                                selected = currentTab == 2,
                                onClick = { currentTab = 2 },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == 2) Icons.Default.CalendarMonth else Icons.Outlined.CalendarMonth,
                                        contentDescription = stringResource(R.string.nav_calendar)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_calendar)) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = CodedPrimary)
                            )

                            NavigationBarItem(
                                selected = currentTab == 3,
                                onClick = { currentTab = 3 },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == 3) Icons.Default.Devices else Icons.Outlined.Devices,
                                        contentDescription = stringResource(R.string.nav_devices)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_devices)) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = AndyPrimary)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            0 -> TasksScreen(
                                tasks = uiState.tasks,
                                allTasksCount = uiState.tasks.size,
                                selectedCategory = uiState.selectedCategory,
                                onCategorySelected = viewModel::onCategorySelected,
                                selectedStatusFilter = uiState.selectedStatusFilter,
                                onStatusFilterSelected = viewModel::onStatusFilterSelected,
                                onLogProgressClicked = viewModel::openProgressLogDialog,
                                onSnoozeClicked = viewModel::openSnoozeDialog,
                                onToggleCalendarSync = { viewModel.toggleCalendarSync(it.id) },
                                onEditClicked = viewModel::openEditTaskSheet,
                                onDeleteClicked = viewModel::requestDeleteTask,
                                onCreateNewTaskClicked = viewModel::openCreateTaskSheet
                            )

                            1 -> SnoozeRemindersScreen(
                                tasks = uiState.tasks,
                                onLogProgressClicked = viewModel::openProgressLogDialog,
                                onSnoozeClicked = viewModel::openSnoozeDialog
                            )

                            2 -> CalendarScreen(
                                tasks = uiState.tasks,
                                onToggleCalendarSync = { viewModel.toggleCalendarSync(it.id) }
                            )

                            3 -> DevicesSyncScreen(
                                devices = uiState.devices,
                                isSyncing = uiState.isSyncing,
                                onForceSyncClicked = viewModel::triggerRealtimeDeviceSync
                            )
                        }

                        // Confirmation Dialog for Task Deletion
                        uiState.confirmDeleteTask?.let { task ->
                            AlertDialog(
                                onDismissRequest = viewModel::cancelDeleteTask,
                                title = {
                                    Text(
                                        text = stringResource(R.string.delete_task_title),
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                },
                                text = {
                                    Text(
                                        text = stringResource(R.string.delete_task_confirm_msg, task.title),
                                        fontSize = 14.sp,
                                        color = TextSecondary
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = viewModel::confirmDeleteTask,
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusBehindSchedule)
                                    ) {
                                        Text(stringResource(R.string.action_delete), fontWeight = FontWeight.Bold)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = viewModel::cancelDeleteTask) {
                                        Text(stringResource(R.string.action_cancel), color = TextSecondary)
                                    }
                                },
                                containerColor = DarkSurfaceElevated
                            )
                        }

                        // Dialogs & Sheets
                        uiState.progressLogTask?.let { task ->
                            ProgressLogDialog(
                                task = task,
                                onDismiss = viewModel::closeProgressLogDialog,
                                onLogSubmitted = { note, mins, inc ->
                                    viewModel.logProgress(task.id, note, mins, inc)
                                }
                            )
                        }

                        uiState.snoozeTask?.let { task ->
                            SnoozeDialog(
                                task = task,
                                onDismiss = viewModel::closeSnoozeDialog,
                                onSnoozeConfirmed = { hours ->
                                    viewModel.snoozeTaskReminder(task.id, hours)
                                }
                            )
                        }

                        if (uiState.showCreateTaskSheet) {
                            CreateEditTaskSheet(
                                taskToEdit = uiState.editingTask,
                                onDismiss = viewModel::closeTaskSheet,
                                onSaveTask = viewModel::saveTask
                            )
                        }
                    }
                }
            }
        }
    }
}