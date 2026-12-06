package com.example.devtrack.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.devtrack.data.model.*
import com.example.devtrack.ui.theme.DevTrackTheme
import com.example.devtrack.ui.viewmodel.TaskUiState

private val Green = Color(0xFF77D9AF)
private val Amber = Color(0xFFF5C477)
private val Blue = Color(0xFF9AB9FF)
private val Red = Color(0xFFFBA5A5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: TaskUiState,
    onSearchChange: (String) -> Unit,
    onStatusChange: (TaskStatus?) -> Unit,
    onPriorityChange: (Priority?) -> Unit,
    onClearFilters: () -> Unit,
    onAddTask: () -> Unit,
    onEditTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onToggleCompleted: (Long) -> Unit,
    onRetry: () -> Unit,
    onErrorShown: () -> Unit
) {
    val tasks = state.tasks
    val done = tasks.count { it.status == TaskStatus.COMPLETED }
    val pending = tasks.count { it.status == TaskStatus.PENDING }
    val active = tasks.count { it.status == TaskStatus.IN_PROGRESS }
    val visible = state.visibleTasks
    val snackbar = remember { SnackbarHostState() }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val candidate = tasks.firstOrNull { it.id == deleteId }

    LaunchedEffect(state.actionError) {
        state.actionError?.let { message ->
            snackbar.showSnackbar(message)
            onErrorShown()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = {
            Column {
                Text("DevTrack", fontWeight = FontWeight.Bold)
                Text("Product Task & Issue Management", style = MaterialTheme.typography.labelSmall)
            }
        }) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddTask,
                icon = { Text("+", style = MaterialTheme.typography.headlineSmall) },
                text = { Text("New task") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Project overview", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
            item { ProgressCard(done, tasks.size) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Total tasks", tasks.size, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    StatCard("Pending", pending, Amber, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("In progress", active, Blue, Modifier.weight(1f))
                    StatCard("Completed", done, Green, Modifier.weight(1f))
                }
            }
            item {
                OutlinedTextField(value = state.searchQuery, onValueChange = onSearchChange,
                    placeholder = { Text("Search tasks…") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) TextButton(onClick = { onSearchChange("") }) { Text("Clear") }
                    })
            }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = state.selectedStatus == null, onClick = { onStatusChange(null) }, label = { Text("All statuses") })
                    TaskStatus.entries.forEach { status ->
                        FilterChip(selected = state.selectedStatus == status, onClick = { onStatusChange(status) }, label = { Text(status.label) })
                    }
                }
            }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = state.selectedPriority == null, onClick = { onPriorityChange(null) }, label = { Text("All priorities") })
                    Priority.entries.forEach { priority ->
                        FilterChip(selected = state.selectedPriority == priority, onClick = { onPriorityChange(priority) }, label = { Text(priority.label) })
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Your tasks (${visible.size})", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    if (state.searchQuery.isNotEmpty() || state.selectedStatus != null || state.selectedPriority != null) {
                        TextButton(onClick = onClearFilters) { Text("Reset") }
                    }
                }
            }
            when {
                state.loading -> item { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                state.loadError != null -> item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(state.loadError, color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = onRetry) { Text("Retry") }
                        }
                    }
                }
                visible.isEmpty() -> item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (tasks.isEmpty()) "No tasks yet" else "No matching tasks", fontWeight = FontWeight.Bold)
                            Text(if (tasks.isEmpty()) "Tap New task to get started." else "Try a different search or filter.")
                        }
                    }
                }
                else -> items(visible, key = { it.id }) { task ->
                    TaskCard(task, onEdit = { onEditTask(task.id) },
                        onDelete = { deleteId = task.id }, onToggle = { onToggleCompleted(task.id) })
                }
            }
        }
    }
    if (candidate != null) {
        AlertDialog(onDismissRequest = { deleteId = null }, title = { Text("Delete task?") },
            text = { Text("Delete “${candidate.title}”? This cannot be undone.") },
            confirmButton = { TextButton(onClick = { deleteId = null; onDeleteTask(candidate.id) }) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            } }, dismissButton = { TextButton(onClick = { deleteId = null }) { Text("Cancel") } })
    }
}

@Composable
private fun ProgressCard(completed: Int, total: Int) {
    val progress = if (total == 0) 0f else completed.toFloat() / total
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Task completion")
            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp))
            Text("$completed of $total tasks completed", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun StatCard(title: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TaskCard(task: Task, onEdit: () -> Unit, onDelete: () -> Unit, onToggle: () -> Unit) {
    val priorityColor = when (task.priority) { Priority.HIGH -> Red; Priority.MEDIUM -> Amber; Priority.LOW -> Green }
    val statusColor = when (task.status) { TaskStatus.PENDING -> Amber; TaskStatus.IN_PROGRESS -> Blue; TaskStatus.COMPLETED -> Green }
    val completed = task.status == TaskStatus.COMPLETED
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(task.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                TaskLabel(task.priority.label, priorityColor)
            }
            if (task.description.isNotBlank()) Text(task.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TaskLabel(task.status.label, statusColor)
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = completed, onCheckedChange = { onToggle() })
                Text(if (completed) "Completed" else "Mark complete", style = MaterialTheme.typography.bodySmall)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun TaskLabel(label: String, color: Color) {
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
        Text(label, color = color, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardPreview() {
    DevTrackTheme(darkTheme = true, dynamicColor = false) {
        DashboardScreen(
            state = TaskUiState(loading = false, tasks = listOf(
                Task(1, "Build login screen", "Design authentication UI", Priority.HIGH, TaskStatus.IN_PROGRESS),
                Task(2, "Fix navigation bug", "Resolve screen routing issue", Priority.HIGH),
                Task(3, "Design dashboard", "Create Material 3 UI", Priority.MEDIUM, TaskStatus.COMPLETED),
                Task(4, "Write documentation", "Prepare README", Priority.LOW)
            )),
            onSearchChange = {}, onStatusChange = {}, onPriorityChange = {}, onClearFilters = {},
            onAddTask = {}, onEditTask = {}, onDeleteTask = {}, onToggleCompleted = {}, onRetry = {}, onErrorShown = {}
        )
    }
}
