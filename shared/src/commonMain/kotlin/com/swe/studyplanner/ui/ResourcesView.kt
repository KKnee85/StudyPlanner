
package com.swe.studyplanner.ui


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swe.studyplanner.model.PlannerData
import com.swe.studyplanner.model.ResourceLink
import com.swe.studyplanner.theme.Gruvbox

@Composable
fun ResourcesView(planner: PlannerData, compact: Boolean, onOpenResource: (ResourceLink) -> Unit, onChooseFile: () -> String?) {
    var showAddDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = if (compact) 16.dp else 28.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.weight(1f))
            Text(
                text = "Links and files attached to classes",
                style = MaterialTheme.typography.labelSmall,
                color = Gruvbox.Gray,
            )
            
            Spacer(Modifier.width(12.dp))
            Button(onClick = { showAddDialog = true },
                contentPadding = PaddingValues(horizontal = 14.dp,
                    vertical = 8.dp)
            ) {
                Text("+ Add Resource")
            }
        }

        Spacer(Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(planner.resources, key = { it.id }) { resource ->
                ResourceCard(resource = resource, planner = planner,
                    compact = compact, onOpenResource = onOpenResource)
            }
        }
    }
    if (showAddDialog) {
        AddResourceDialog(planner = planner,
            onDismiss = { showAddDialog = false },
            onAdd = { resource ->
                planner.addResource(resource)
                showAddDialog = false
            },
            onChooseFile = onChooseFile
        )
    }
}

@Composable
private fun AddResourceDialog(planner: PlannerData, onDismiss: () -> Unit, onAdd: (ResourceLink) -> Unit, onChooseFile: () -> String?) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("Link") }

    var selectedCourseIds by remember {
        mutableStateOf(setOf<Int>())
    }
    AlertDialog(onDismissRequest = onDismiss,
        title = {
            Text("Add Resource")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Select resource type
                Text(
                    "Resource Type",
                    style = MaterialTheme.typography.titleSmall
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = kind == "Link", onClick = {
                            kind = "Link"
                            location = ""
                            }
                        )
                        Text("URL")
                    }

                    Spacer(Modifier.width(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = kind == "File", onClick = {
                            kind = "File"
                            location = ""
                            }
                        )
                        Text("File")
                    }
                }

                HorizontalDivider()

                // Resource title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Resource Name") },
                    placeholder = {
                        Text("e.g. Lecture 1 Notes")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Link or file location
                if (kind == "Link") {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("URL") },
                        placeholder = { Text("https://example.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("File Location") },
                            modifier = Modifier.weight(1f),
                            readOnly = true,
                            singleLine = true)

                    Spacer(Modifier.width(8.dp))

                    Button(
                        onClick = {
                            onChooseFile()?.let { selectedPath ->
                                location = selectedPath
                            }
                        }) {
                        Text("Browse")
                        }
                    }
                }

                HorizontalDivider()

                // Course association
                Text(
                    "Associate with Courses",
                    style = MaterialTheme.typography.titleSmall
                )

                if (planner.courses.isEmpty()) {
                    Text(
                        "No courses available.",
                        color = Gruvbox.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Column(
                        modifier = Modifier.heightIn(max = 160.dp)
                    ) {
                        planner.courses.forEach { course ->

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Checkbox(
                                    checked = course.id in selectedCourseIds,
                                    onCheckedChange = { checked ->
                                        selectedCourseIds =
                                            if (checked) {
                                                selectedCourseIds + course.id
                                            } else {
                                                selectedCourseIds - course.id
                                            }
                                    }
                                )

                                Column {
                                    Text(
                                        course.name,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        course.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Gruvbox.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {
            Button(
                enabled = title.isNotBlank() &&
                    location.isNotBlank(),
                onClick = {
                    val nextId =
                        (planner.resources.maxOfOrNull { it.id } ?: 0) + 1

                    onAdd(
                        ResourceLink(
                            id = nextId,
                            title = title.trim(),
                            kind = kind,
                            location = location.trim(),
                            courseIds = selectedCourseIds.toList()
                        )
                    )
                }
            ) {
                Text("Add Resource")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@Composable
private fun ResourceCard(resource: ResourceLink, planner: PlannerData, compact: Boolean, onOpenResource: (ResourceLink) -> Unit) {
    val courses = resource.courseIds.mapNotNull {
        planner.course(it)
    }
    Surface(onClick = { onOpenResource(resource) },
        color = Gruvbox.Bg0,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 12.dp
            ),
            verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Gruvbox.Bg1),
                contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (resource.kind == "File")
                        Icons.Outlined.Description
                    else
                        Icons.Outlined.Link,
                    contentDescription = resource.kind,
                    tint = if (resource.kind == "File")
                        Gruvbox.Orange
                    else
                        Gruvbox.Blue,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = resource.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Gruvbox.Fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = resource.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = Gruvbox.Fg3,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!compact) {
                Spacer(Modifier.width(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    courses.forEach { course ->
                        CourseTag(course)
                    }
                }
            }
        }
    }
}



