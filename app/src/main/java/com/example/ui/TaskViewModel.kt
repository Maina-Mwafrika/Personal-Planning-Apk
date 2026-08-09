package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TaskUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val logs: List<ProgressLogEntity> = emptyList(),
    val devices: List<DeviceSyncEntity> = emptyList(),
    val selectedCategory: String = "ALL", // "ALL", "Coding Apps", "Guitar Practice", "Creative & Other"
    val selectedStatusFilter: String = "ALL", // "ALL", "BEHIND_SCHEDULE", "ON_TRACK", "COMPLETED"
    val searchQuery: String = "",
    val isSyncing: Boolean = false,
    val lastSyncTimeFormatted: String = "Local Database Synced",
    val showCreateTaskSheet: Boolean = false,
    val editingTask: TaskEntity? = null,
    val progressLogTask: TaskEntity? = null,
    val snoozeTask: TaskEntity? = null,
    val confirmDeleteTask: TaskEntity? = null,
    val recentlyDeletedTask: TaskEntity? = null
)

private data class TaskFilters(
    val category: String,
    val statusFilter: String,
    val searchQuery: String
)

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TaskRepository(
            database.taskDao(),
            database.progressLogDao(),
            database.deviceSyncDao()
        )
        viewModelScope.launch {
            repository.seedSampleDataIfEmpty()
        }
    }

    private val _selectedCategory = MutableStateFlow("ALL")
    private val _selectedStatusFilter = MutableStateFlow("ALL")
    private val _searchQuery = MutableStateFlow("")
    private val _isSyncing = MutableStateFlow(false)
    private val _lastSyncTimeFormatted = MutableStateFlow("Local Database Synced")

    private val _editingTask = MutableStateFlow<TaskEntity?>(null)
    private val _progressLogTask = MutableStateFlow<TaskEntity?>(null)
    private val _snoozeTask = MutableStateFlow<TaskEntity?>(null)
    private val _confirmDeleteTask = MutableStateFlow<TaskEntity?>(null)
    private val _recentlyDeletedTask = MutableStateFlow<TaskEntity?>(null)
    private val _showCreateTaskSheet = MutableStateFlow(false)

    private val filtersFlow = combine(
        _selectedCategory,
        _selectedStatusFilter,
        _searchQuery
    ) { cat, status, query ->
        TaskFilters(cat, status, query)
    }

    val uiState: StateFlow<TaskUiState> = combine(
        repository.allTasks,
        repository.allLogs,
        repository.allDevices,
        filtersFlow
    ) { tasks, logs, devices, filters ->
        val now = System.currentTimeMillis()
        val tasksWithDerivedStatus = tasks.map { task ->
            val liveStatus = TaskRepository.calculateScheduleStatus(
                targetDate = task.targetDate,
                progress = task.progressPercentage,
                lastLoggedAt = task.lastProgressLoggedAt,
                snoozeIntervalHours = task.snoozeIntervalHours,
                currentTime = now
            )
            if (task.status != liveStatus.name) {
                task.copy(status = liveStatus.name)
            } else {
                task
            }
        }

        val filtered = tasksWithDerivedStatus.filter { task ->
            val matchCat = filters.category == "ALL" || task.category.equals(filters.category, ignoreCase = true)
            val matchStatus = filters.statusFilter == "ALL" || task.status.equals(filters.statusFilter, ignoreCase = true)
            val matchQuery = filters.searchQuery.isBlank() ||
                    task.title.contains(filters.searchQuery, ignoreCase = true) ||
                    task.description.contains(filters.searchQuery, ignoreCase = true)
            matchCat && matchStatus && matchQuery
        }

        TaskUiState(
            tasks = filtered,
            logs = logs,
            devices = devices,
            selectedCategory = filters.category,
            selectedStatusFilter = filters.statusFilter,
            searchQuery = filters.searchQuery,
            isSyncing = _isSyncing.value,
            lastSyncTimeFormatted = _lastSyncTimeFormatted.value,
            showCreateTaskSheet = _showCreateTaskSheet.value,
            editingTask = _editingTask.value,
            progressLogTask = _progressLogTask.value,
            snoozeTask = _snoozeTask.value,
            confirmDeleteTask = _confirmDeleteTask.value,
            recentlyDeletedTask = _recentlyDeletedTask.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TaskUiState()
    )

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun onStatusFilterSelected(status: String) {
        _selectedStatusFilter.value = status
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun openCreateTaskSheet() {
        _editingTask.value = null
        _showCreateTaskSheet.value = true
    }

    fun openEditTaskSheet(task: TaskEntity) {
        _editingTask.value = task
        _showCreateTaskSheet.value = true
    }

    fun closeTaskSheet() {
        _showCreateTaskSheet.value = false
        _editingTask.value = null
    }

    fun openProgressLogDialog(task: TaskEntity) {
        _progressLogTask.value = task
    }

    fun closeProgressLogDialog() {
        _progressLogTask.value = null
    }

    fun openSnoozeDialog(task: TaskEntity) {
        _snoozeTask.value = task
    }

    fun closeSnoozeDialog() {
        _snoozeTask.value = null
    }

    fun requestDeleteTask(task: TaskEntity) {
        _confirmDeleteTask.value = task
    }

    fun cancelDeleteTask() {
        _confirmDeleteTask.value = null
    }

    fun confirmDeleteTask() {
        val task = _confirmDeleteTask.value ?: return
        viewModelScope.launch {
            _recentlyDeletedTask.value = task
            repository.deleteTask(task)
            _confirmDeleteTask.value = null
            triggerRealtimeDeviceSync()
        }
    }

    fun restoreLastDeletedTask() {
        val task = _recentlyDeletedTask.value ?: return
        viewModelScope.launch {
            repository.insertTask(task)
            _recentlyDeletedTask.value = null
            triggerRealtimeDeviceSync()
        }
    }

    fun clearRecentlyDeletedTask() {
        _recentlyDeletedTask.value = null
    }

    fun saveTask(
        title: String,
        description: String,
        category: String,
        targetDate: Long,
        estimatedHours: Float,
        snoozeIntervalHours: Int,
        syncToCalendar: Boolean
    ) {
        viewModelScope.launch {
            val current = _editingTask.value
            if (current != null) {
                val updated = current.copy(
                    title = title,
                    description = description,
                    category = category,
                    targetDate = targetDate,
                    estimatedHours = estimatedHours,
                    snoozeIntervalHours = snoozeIntervalHours,
                    isCalendarSynced = syncToCalendar
                )
                repository.updateTask(updated)
            } else {
                val newTask = TaskEntity(
                    title = title,
                    description = description,
                    category = category,
                    targetDate = targetDate,
                    estimatedHours = estimatedHours,
                    snoozeIntervalHours = snoozeIntervalHours,
                    isCalendarSynced = syncToCalendar
                )
                repository.insertTask(newTask)
            }
            closeTaskSheet()
            triggerRealtimeDeviceSync()
        }
    }

    fun logProgress(taskId: Long, note: String, timeSpentMinutes: Int, progressIncrement: Int) {
        viewModelScope.launch {
            repository.logProgress(taskId, note, timeSpentMinutes, progressIncrement)
            closeProgressLogDialog()
            triggerRealtimeDeviceSync()
        }
    }

    fun snoozeTaskReminder(taskId: Long, hours: Int) {
        viewModelScope.launch {
            repository.snoozeTaskReminder(taskId, hours)
            closeSnoozeDialog()
            triggerRealtimeDeviceSync()
        }
    }

    fun toggleCalendarSync(taskId: Long) {
        viewModelScope.launch {
            repository.toggleCalendarSync(taskId)
            triggerRealtimeDeviceSync()
        }
    }

    fun triggerRealtimeDeviceSync() {
        viewModelScope.launch {
            _isSyncing.value = true
            repository.updateDeviceSyncState()
            delay(800) // Simulate fast reactive database sync
            _isSyncing.value = false
            _lastSyncTimeFormatted.value = "Local DB Synced ⚡"
        }
    }
}
