package com.example.devtrack.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val status: TaskStatus = TaskStatus.PENDING
)

enum class Priority(val label: String) {
    LOW("Low"), MEDIUM("Medium"), HIGH("High")
}

enum class TaskStatus(val label: String) {
    PENDING("Pending"), IN_PROGRESS("In progress"), COMPLETED("Completed")
}
