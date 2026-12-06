package com.example.devtrack.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.devtrack.ui.screens.DashboardScreen
import com.example.devtrack.ui.screens.TaskEditorScreen
import com.example.devtrack.ui.viewmodel.TaskViewModel

private const val DASHBOARD = "dashboard"
private const val EDITOR = "task/{taskId}"

@Composable
fun DevTrackNavHost(viewModel: TaskViewModel) {
    val nav = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(navController = nav, startDestination = DASHBOARD) {
        composable(DASHBOARD) {
            DashboardScreen(
                state = state,
                onSearchChange = viewModel::setSearch,
                onStatusChange = viewModel::setStatus,
                onPriorityChange = viewModel::setPriority,
                onClearFilters = viewModel::clearFilters,
                onAddTask = { nav.navigate("task/0") { launchSingleTop = true } },
                onEditTask = { id -> nav.navigate("task/$id") { launchSingleTop = true } },
                onDeleteTask = viewModel::deleteTask,
                onToggleCompleted = viewModel::toggleCompleted,
                onRetry = viewModel::retry,
                onErrorShown = viewModel::clearActionError
            )
        }
        composable(EDITOR, arguments = listOf(navArgument("taskId") { type = NavType.LongType })) { entry ->
            val id = entry.arguments?.getLong("taskId") ?: 0L
            val task = state.tasks.firstOrNull { it.id == id }
            when {
                id == 0L || task != null -> TaskEditorScreen(
                    task = task,
                    onBack = { nav.popBackStack() },
                    onSave = viewModel::saveTask
                )
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.loadError ?: "Task not found")
                        if (state.loadError != null) TextButton(onClick = viewModel::retry) { Text("Retry") }
                        TextButton(onClick = { nav.popBackStack() }) { Text("Back") }
                    }
                }
            }
        }
    }
}
