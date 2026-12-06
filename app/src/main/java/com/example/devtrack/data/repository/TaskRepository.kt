package com.example.devtrack.data.repository

import com.example.devtrack.data.local.TaskDao
import com.example.devtrack.data.model.Task

class TaskRepository(private val dao: TaskDao) {
    val tasks = dao.observeAll()

    suspend fun save(task: Task) {
        if (task.id == 0L) {
            dao.insert(task)
        } else {
            check(dao.update(task) == 1) { "Task not found" }
        }
    }

    suspend fun delete(id: Long) {
        check(dao.delete(id) == 1) { "Task not found" }
    }

    suspend fun toggleCompleted(id: Long) {
        check(dao.toggleCompleted(id) == 1) { "Task not found" }
    }
}
