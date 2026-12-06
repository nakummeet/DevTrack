package com.example.devtrack.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.devtrack.data.model.Priority
import com.example.devtrack.data.model.Task
import com.example.devtrack.data.model.TaskStatus
import com.example.devtrack.domain.validateTask
import com.example.devtrack.ui.components.ChoiceMenu
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorScreen(task: Task?, onBack: () -> Unit, onSave: suspend (Task) -> String?) {
    val id = task?.id ?: 0L
    var title by rememberSaveable(id) { mutableStateOf(task?.title.orEmpty()) }
    var description by rememberSaveable(id) { mutableStateOf(task?.description.orEmpty()) }
    var priority by rememberSaveable(id) { mutableStateOf(task?.priority ?: Priority.MEDIUM) }
    var status by rememberSaveable(id) { mutableStateOf(task?.status ?: TaskStatus.PENDING) }
    var submitted by rememberSaveable(id) { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val titleInvalid = submitted && title.trim().length !in 3..100
    val descriptionInvalid = submitted && description.trim().length > 1000

    BackHandler(enabled = saving) { /* Prevent leaving during a save. */ }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(if (id == 0L) "Create task" else "Edit task") },
            navigationIcon = { TextButton(onClick = onBack, enabled = !saving) { Text("Back") } }
        )
    }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Task details", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(value = title, onValueChange = { title = it; saveError = null },
                label = { Text("Title *") }, singleLine = true, isError = titleInvalid,
                supportingText = { if (titleInvalid) Text("Use 3–100 characters.") },
                enabled = !saving, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = description, onValueChange = { description = it; saveError = null },
                label = { Text("Description") }, minLines = 4, maxLines = 8,
                isError = descriptionInvalid, supportingText = {
                    Text(if (descriptionInvalid) "Maximum 1000 characters." else "${description.trim().length}/1000")
                }, enabled = !saving, modifier = Modifier.fillMaxWidth())
            Text("Priority", style = MaterialTheme.typography.titleMedium)
            ChoiceMenu(selected = priority, options = Priority.entries, label = { it.label },
                onSelect = { priority = it }, enabled = !saving, modifier = Modifier.fillMaxWidth())
            Text("Status", style = MaterialTheme.typography.titleMedium)
            ChoiceMenu(selected = status, options = TaskStatus.entries, label = { it.label },
                onSelect = { status = it }, enabled = !saving, modifier = Modifier.fillMaxWidth())
            saveError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(modifier = Modifier.fillMaxWidth(), enabled = !saving, onClick = {
                submitted = true
                if (validateTask(title, description) == null) {
                    val draft = Task(id, title, description, priority, status)
                    saving = true
                    saveError = null
                    scope.launch {
                        try {
                            val error = onSave(draft)
                            if (error == null) onBack() else saveError = error
                        } finally {
                            saving = false
                        }
                    }
                }
            }) { Text(if (saving) "Saving…" else "Save task") }
            OutlinedButton(onClick = onBack, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    }
}
