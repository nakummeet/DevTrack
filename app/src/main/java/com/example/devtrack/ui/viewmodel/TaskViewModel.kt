package com.example.devtrack.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.devtrack.data.local.TaskDatabase
import com.example.devtrack.data.model.Priority
import com.example.devtrack.data.model.Task
import com.example.devtrack.data.model.TaskStatus
import com.example.devtrack.data.repository.TaskRepository
import com.example.devtrack.domain.filterTasks
import com.example.devtrack.domain.validateTask
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: TaskStatus? = null,
    val selectedPriority: Priority? = null,
    val loading: Boolean = true,
    val loadError: String? = null,
    val actionError: String? = null
) {
    val visibleTasks: List<Task>
        get() = filterTasks(tasks, searchQuery, selectedStatus, selectedPriority)
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TaskRepository(TaskDatabase.getInstance(application).taskDao())
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init { retry() }

    fun retry() {
        loadJob?.cancel()
        _uiState.update { it.copy(loading = true, loadError = null) }
        loadJob = viewModelScope.launch {
            repository.tasks.catch { error ->
                Log.e("DevTrack", "Read failed", error)
                _uiState.update {
                    it.copy(loading = false, loadError = "Unable to load tasks. Please retry.")
                }
            }.collect { tasks ->
                _uiState.update { it.copy(tasks = tasks, loading = false, loadError = null) }
            }
        }
    }

    fun setSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setStatus(status: TaskStatus?) {
        _uiState.update { it.copy(selectedStatus = status) }
    }

    fun setPriority(priority: Priority?) {
        _uiState.update { it.copy(selectedPriority = priority) }
    }

    fun clearFilters() {
        _uiState.update { it.copy(searchQuery = "", selectedStatus = null, selectedPriority = null) }
    }

    // The editor awaits this result before navigating back.
    suspend fun saveTask(task: Task): String? {
        validateTask(task.title, task.description)?.let { return it }
        return try {
            repository.save(task.copy(title = task.title.trim(), description = task.description.trim()))
            null
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.e("DevTrack", "Save failed", error)
            "Unable to save task. Please try again."
        }
    }

    fun deleteTask(id: Long) = runAction("Unable to delete task.") { repository.delete(id) }

    fun toggleCompleted(id: Long) = runAction("Unable to update task.") { repository.toggleCompleted(id) }

    fun clearActionError() {
        _uiState.update { it.copy(actionError = null) }
    }

    private fun runAction(message: String, action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("DevTrack", message, error)
                _uiState.update { it.copy(actionError = message) }
            }
        }
    }
}
