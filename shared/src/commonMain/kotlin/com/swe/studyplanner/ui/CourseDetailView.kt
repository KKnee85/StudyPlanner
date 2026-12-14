package com.swe.studyplanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.swe.studyplanner.model.Course
import com.swe.studyplanner.model.PlannerData
import com.swe.studyplanner.model.ResourceLink
import com.swe.studyplanner.theme.Gruvbox
import com.swe.studyplanner.ui.dialogs.CourseScheduleDialog

@Composable
fun CourseDetailView(
    course: Course,
    planner: PlannerData,
    onBack: () -> Unit,
    compact: Boolean,
    onSaveCourse: (Course) -> Unit,
    onOpenResource: (ResourceLink) -> Unit,
) {
    val schedule = course.schedule.sortedWith(compareBy({ it.dayOfWeek }, { it.start }))
    val deadlines = planner.tasks
        .filter { it.courseId == course.id && !it.done && it.dueDate >= planner.today }
        .sortedWith(compareBy({ it.dueDate }, { it.dueTime }))
    val studyBlocks = planner.blocks
        .filter { it.courseId == course.id }
        .sortedWith(compareBy({ it.date }, { it.start }))
    val resources = planner.resources.filter { course.id in it.courseIds }
    var editingCourse by remember(course.id) { mutableStateOf(false) }
    var showDeleteConfirmation by remember(course.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (compact) 16.dp else 28.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = Gruvbox.Fg2)
                Spacer(Modifier.width(4.dp))
                Text("All classes", color = Gruvbox.Fg2)
            }
            TextButton(onClick = { editingCourse = true }) {
                Text("Edit", color = Gruvbox.Blue)
            }
        }

        Surface(color = Gruvbox.Bg0, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                Box(Modifier.fillMaxWidth().height(4.dp).background(course.color))
                Column(Modifier.padding(20.dp)) {
                    Text(course.code, style = MaterialTheme.typography.labelSmall, color = course.color, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Text(course.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, color = Gruvbox.Fg)
                    if (course.instructor.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(course.instructor, style = MaterialTheme.typography.bodySmall, color = Gruvbox.Fg2)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        DetailSection("Schedule") {
            if (schedule.isEmpty()) EmptyDetail("No meetings scheduled.")
            schedule.forEach { meeting ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(meeting.dayOfWeek.shortLabel(), style = MaterialTheme.typography.labelMedium, color = Gruvbox.Fg2, modifier = Modifier.width(52.dp))
                    Text(meeting.timeAndRoomLabel(), style = MaterialTheme.typography.bodyMedium, color = Gruvbox.Fg, fontFamily = FontFamily.Monospace)
                }
            }
        }

        DetailSection("Upcoming deadlines") {
            if (deadlines.isEmpty()) EmptyDetail("No upcoming deadlines.")
            deadlines.forEach { deadline ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Dot(course.color, 8)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(deadline.title, style = MaterialTheme.typography.bodyMedium, color = Gruvbox.Fg)
                        val due = listOf(deadline.dueDate.shortLabel(), deadline.dueTime)
                            .filter { it.isNotBlank() }.joinToString(" · ")
                        Text(due, style = MaterialTheme.typography.labelSmall, color = Gruvbox.Fg3)
                    }
                    PriorityBadge(deadline.priority)
                }
            }
        }

        DetailSection("Study blocks") {
            if (studyBlocks.isEmpty()) EmptyDetail("No study blocks scheduled for this class.")
            studyBlocks.forEach { block ->
                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text(block.title, style = MaterialTheme.typography.bodyMedium, color = Gruvbox.Fg)
                    val timing = "${block.date.shortLabel()} · ${block.start}–${block.end}"
                    val repeatLabel = if (block.repeat == "Once") "" else " · ${block.repeat}"
                    Text(timing + repeatLabel, style = MaterialTheme.typography.labelSmall, color = Gruvbox.Fg3)
                }
            }
        }

        DetailSection("Resources") {
            if (resources.isEmpty()) EmptyDetail("No resources attached to this class.")
            resources.forEach { resource ->
                val isFile = resource.kind == "File"
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenResource(resource) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (isFile) Icons.Outlined.Description else Icons.Outlined.Link,
                        contentDescription = resource.kind,
                        tint = if (isFile) Gruvbox.Orange else Gruvbox.Blue,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(resource.title, style = MaterialTheme.typography.bodyMedium, color = Gruvbox.Fg)
                        Text(resource.location, style = MaterialTheme.typography.labelSmall, color = Gruvbox.Fg3, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        
        HorizontalDivider(color = Gruvbox.Bg1)
        Spacer(Modifier.height(12.dp))
        TextButton(
            onClick = { showDeleteConfirmation = true },
            modifier = Modifier.align(Alignment.End)) {
            Text(
                "Delete Class",
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    if (editingCourse) {
        CourseScheduleDialog(
            course = course,
            onDismiss = { editingCourse = false },
            onSave = { name, code, instructor, schedule ->
                onSaveCourse(course.copy(name = name, code = code, instructor = instructor, schedule = schedule))
            },
        )
    }
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
            },
            title = {
                Text("Delete Class?")
            },
            text = {
                Text(
                    "Are you sure you want to delete ${course.name}? " +
                    "Its deadlines and study blocks will be deleted. " +
                    "Its resources will be preserved, but their association with this class will be removed."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        planner.deleteCourse(course.id)
                        showDeleteConfirmation = false
                        onBack()
                    }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                    }) {
                    Text("Cancel")
                    }
                }
            )
        }
    }

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Surface(color = Gruvbox.Bg0, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = Gruvbox.Gray)
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = Gruvbox.Bg1)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
private fun EmptyDetail(message: String) {
    Text(message, modifier = Modifier.padding(vertical = 6.dp), style = MaterialTheme.typography.bodySmall, color = Gruvbox.Fg3)
}
