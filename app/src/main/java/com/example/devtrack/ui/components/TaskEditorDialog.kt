
package com.example.devtrack.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.devtrack.data.model.Task
import com.example.devtrack.data.model.Priority
import com.example.devtrack.data.model.TaskStatus

@Composable
fun TaskEditorDialog(
    task: Task?,
    taskId: Long,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {

    var title by remember(task) {
        mutableStateOf(task?.title ?: "")
    }

    var description by remember(task) {
        mutableStateOf(task?.description ?: "")
    }

    var priority by remember(task) {
        mutableStateOf(
            task?.priority ?: Priority.MEDIUM
        )
    }

    var status by remember(task) {
        mutableStateOf(
            task?.status ?: TaskStatus.PENDING
        )
    }

    var submitted by remember {
        mutableStateOf(false)
    }

    val titleError =
        submitted && title.isBlank()

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(
                if (task == null) {
                    "Create new task"
                } else {
                    "Edit task"
                }
            )
        },

        text = {

            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Task title")
                    },
                    singleLine = true,
                    isError = titleError,
                    supportingText = {
                        if (titleError) {
                            Text("Task title is required")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    label = {
                        Text("Description")
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Priority")

                ChoiceMenu(
                    selected = priority,
                    options = Priority.entries,
                    label = { it.label },
                    onSelect = {
                        priority = it
                    }
                )

                Text("Status")

                ChoiceMenu(
                    selected = status,
                    options = TaskStatus.entries,
                    label = { it.label },
                    onSelect = {
                        status = it
                    }
                )
            }
        },

        confirmButton = {

            Button(
                onClick = {

                    submitted = true

                    if (title.isNotBlank()) {

                        val updatedTask = Task(
                            id = taskId,
                            title = title.trim(),
                            description = description.trim(),
                            priority = priority,
                            status = status
                        )

                        onSave(updatedTask)
                    }
                }
            ) {
                Text("Save task")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}


// Reusable dropdown component
@Composable
private fun <T> ChoiceMenu(
    selected: T,
    options: List<T>,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(label(selected))

            Spacer(Modifier.weight(1f))

            Text("▼")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            options.forEach { option ->

                DropdownMenuItem(
                    text = {
                        Text(label(option))
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
