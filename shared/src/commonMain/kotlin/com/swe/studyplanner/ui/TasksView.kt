package com.swe.studyplanner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import com.swe.studyplanner.model.PlannerData
import com.swe.studyplanner.model.TaskItem
import com.swe.studyplanner.model.Priority
import com.swe.studyplanner.model.Course
import com.swe.studyplanner.theme.Gruvbox
import kotlinx.datetime.LocalDate

// Material3 represents calendar days as milliseconds since the epoch at UTC midnight.
private const val MillisPerDay = 86_400_000L

private enum class TaskFilter(val label: String) {
    All("All"),
    Upcoming("Upcoming"),
    Overdue("Overdue"),
    Done("Done"),
}

@Composable
fun TasksView(planner: PlannerData, compact: Boolean, onNew: () -> Unit) {
    var filter by remember { mutableStateOf(TaskFilter.All) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }

    val visible = when (filter) {
        TaskFilter.All -> planner.tasks
        TaskFilter.Upcoming -> planner.tasks.filter { !it.done && it.dueDate >= planner.today }
        TaskFilter.Overdue -> planner.tasks.filter { !it.done && it.dueDate < planner.today }
        TaskFilter.Done -> planner.tasks.filter { it.done }
    }.sortedWith(compareBy({ it.done }, { it.dueDate }))

    Column(Modifier.fillMaxSize().padding(horizontal = if (compact) 16.dp else 28.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskFilter.entries.forEach { option ->
                FilterChip(
                    selected = filter == option,
                    onClick = { filter = option },
                    label = { Text(option.label) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gruvbox.Bg2,
                        selectedLabelColor = Gruvbox.Green,
                        labelColor = Gruvbox.Fg3,
                        containerColor = Gruvbox.Bg0,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filter == option,
                        borderColor = Gruvbox.Bg1,
                        selectedBorderColor = Gruvbox.Bg3,
                    ),
                )
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = onNew) {
                Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Task")
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visible, key = { it.id }) { task ->
                TaskCard(task, planner, onEdit = { editingTask = task })
            }
        }
    }
    editingTask?.let { task ->
        EditTaskDialog(task = task, planner = planner, onDismiss = { editingTask = null }, onSave = { updatedTask ->
                planner.updateTask(updatedTask)
                editingTask = null
            }
        )
    }
}

 


@Composable
private fun TaskCard(task: TaskItem, planner: PlannerData, onEdit: () -> Unit) {
    val course = planner.course(task.courseId)
    val overdue = !task.done && task.dueDate < planner.today

    Surface(color = Gruvbox.Bg0, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = task.done,
                onCheckedChange = { checked -> planner.updateTask(task.copy(done = checked)) },
                colors = CheckboxDefaults.colors(
                    checkedColor = Gruvbox.Green,
                    checkmarkColor = Gruvbox.BgHard,
                    uncheckedColor = Gruvbox.Bg4,
                ),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.done) Gruvbox.Gray else Gruvbox.Fg,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CourseTag(course)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${task.dueDate.shortLabel()}  ·  ${task.dueTime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (overdue) Gruvbox.Red else Gruvbox.Fg3,
                        fontWeight = if (overdue) FontWeight.Medium else FontWeight.Normal,
                    )
                }
            }
            PriorityBadge(task.priority)
            
            Spacer(Modifier.width(6.dp))

            TextButton(onClick = onEdit) {
                Text("Edit", color = Gruvbox.Green)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditTaskDialog(
    task: TaskItem,
    planner: PlannerData,
    onDismiss: () -> Unit,
    onSave: (TaskItem) -> Unit
) {
    var title by remember(task.id) {
        mutableStateOf(task.title)
    }

    var dueDate by remember(task.id) {
        mutableStateOf(task.dueDate.toString())
    }

    var dueTime by remember(task.id) {
        mutableStateOf(task.dueTime)
    }

    var notes by remember(task.id) {
        mutableStateOf(task.notes)
    }

    var selectedCourseId by remember(task.id) {
        mutableStateOf(task.courseId)
    }

    var selectedPriority by remember(task.id) {
        mutableStateOf(task.priority)
    }

    var courseMenuExpanded by remember {
        mutableStateOf(false)
    }

    var priorityMenuExpanded by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val selectedCourse = planner.course(selectedCourseId)
    var showDatePicker by remember(task.id) { mutableStateOf(false) }
    var confirmingDelete by remember(task.id) { mutableStateOf(false) }

    if (confirmingDelete) {
        AlertDialog(
            onDismissRequest = { confirmingDelete = false },
            title = { Text("Delete task?") },
            text = { Text("Delete \"${task.title}\"? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    planner.deleteTask(task.id)
                    onDismiss()
                }) { Text("Delete", color = Gruvbox.Red) }
            },
            dismissButton = {
                TextButton(onClick = { confirmingDelete = false }) { Text("Cancel") }
            },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Edit Task", color = Gruvbox.Fg)
        },
        text = {
            Column(
                modifier = Modifier.width(420.dp)
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {

                // Task title
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") }, 
                    singleLine = true, modifier = Modifier.fillMaxWidth())

                // Course selection
                Box {
                    OutlinedTextField(value = selectedCourse?.let {"${it.code} - ${it.name}"} ?: "No course",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Course") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Transparent clickable area for the dropdown.
                    TextButton(
                        onClick = {
                            courseMenuExpanded = true
                        },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Text("Change")
                    }

                    DropdownMenu(
                        expanded = courseMenuExpanded,
                        onDismissRequest = {
                            courseMenuExpanded = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("No course") },
                            onClick = {
                                selectedCourseId = null
                                courseMenuExpanded = false
                            }
                        )

                        planner.courses.forEach { course ->
                            DropdownMenuItem(
                                text = {
                                    Text("${course.code} - ${course.name}")
                                },
                                onClick = {
                                    selectedCourseId = course.id
                                    courseMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Box {
                    // Due date
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = {
                            dueDate = it
                            errorMessage = null
                        },
                        label = { Text("Due Date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        trailingIcon = {
                            TextButton(onClick = { showDatePicker = true }) {
                                Text("Change")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Due time
                OutlinedTextField(
                    value = dueTime,
                    onValueChange = { dueTime = it },
                    label = { Text("Due Time") },
                    placeholder = { Text("e.g. 11:59 PM") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Priority selection
                Box {
                    OutlinedTextField(
                        value = selectedPriority.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Priority") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextButton(
                        onClick = {
                            priorityMenuExpanded = true
                        },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Text("Change")
                    }

                    DropdownMenu(
                        expanded = priorityMenuExpanded,
                        onDismissRequest = {
                            priorityMenuExpanded = false
                        }
                    ) {
                        Priority.entries.forEach { priority ->
                            DropdownMenuItem(
                                text = { Text(priority.label) },
                                onClick = {
                                    selectedPriority = priority
                                    priorityMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                TextButton(onClick = { confirmingDelete = true }) {
                    Text("Delete task", color = Gruvbox.Red)
                }

                // Validation feedback
                errorMessage?.let {
                    Text(text = it, color = Gruvbox.Red, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                    val parsedDate = try {
                        LocalDate.parse(dueDate.trim())
                    } catch (e: Exception) {
                        null
                    }

                    when {
                        title.isBlank() -> {
                            errorMessage = "Task title cannot be empty."
                        }

                        parsedDate == null -> {
                            errorMessage =
                                "Enter a valid date (YYYY-MM-DD)."
                        }

                        else -> {
                            onSave(
                                task.copy(
                                    title = title.trim(),
                                    courseId = selectedCourseId,
                                    dueDate = parsedDate,
                                    dueTime = dueTime,
                                    priority = selectedPriority,
                                    notes = notes
                                )
                            )
                        }
                    }
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Gruvbox.Fg3)
            }
        },
        containerColor = Gruvbox.Bg0
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = runCatching { LocalDate.parse(dueDate.trim()) }
                .getOrNull()?.toEpochDays()?.times(MillisPerDay)
        )
        val selectedDateMillis = pickerState.selectedDateMillis

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = selectedDateMillis != null,
                    onClick = {
                        selectedDateMillis?.let {
                            dueDate = LocalDate.fromEpochDays((it / MillisPerDay).toInt()).toString()
                            errorMessage = null
                            showDatePicker = false
                        }
                    }
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}