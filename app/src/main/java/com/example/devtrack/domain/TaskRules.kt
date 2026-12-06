package com.example.devtrack.domain

import com.example.devtrack.data.model.Task
import com.example.devtrack.data.model.TaskStatus
import com.example.devtrack.data.model.Priority

fun validateTask(title: String, description: String): String? = when {
    title.trim().length < 3 -> "Enter at least 3 characters for the title."
    title.trim().length > 100 -> "Title must be 100 characters or fewer."
    description.trim().length > 1000 -> "Description must be 1000 characters or fewer."
    else -> null
}

fun filterTasks(
    tasks: List<Task>, query: String, status: TaskStatus?, priority: Priority?
): List<Task> {
    val search = query.trim()
    return tasks.filter { task ->
        (task.title.contains(search, ignoreCase = true) ||
            task.description.contains(search, ignoreCase = true)) &&
            (status == null || task.status == status) &&
            (priority == null || task.priority == priority)
    }
}
