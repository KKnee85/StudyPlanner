package com.swe.studyplanner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.swe.studyplanner.model.PlannerData
import com.swe.studyplanner.model.StudyBlock
import com.swe.studyplanner.theme.Gruvbox
import com.swe.studyplanner.ui.dialogs.NewBlockDialog
import java.time.LocalDateTime
import kotlinx.coroutines.delay

private enum class BlockFilter(val label: String) {
    All("All"),
    Once("Once"),
    Weekly("Weekly"),
    BiWeekly("Bi-weekly"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlockView(planner: PlannerData, compact: Boolean, onNew: () -> Unit) {
    var filter by remember { mutableStateOf(BlockFilter.All) }
    var editingBlock by remember { mutableStateOf<StudyBlock?>(null) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    val visible = planner.blocks.filter { filter == BlockFilter.All || it.repeat == filter.label }
        .sortedWith(compareBy({ it.date }, { it.start }))

    Column(Modifier.fillMaxSize().padding(horizontal = if (compact) 16.dp else 28.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BlockFilter.entries.forEach { option ->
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
                    )
                }
            }
            OutlinedButton(onClick = onNew){
                Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Block")
            }
        }
        if (visible.isEmpty()) {
            Text("No study blocks match this filter.", Modifier.padding(vertical = 16.dp), color = Gruvbox.Fg3)
        } else {
            LazyColumn(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.id }) { block ->
                    BlockCard(block, planner, isPastBlock(block, now), onEdit = { editingBlock = block })
                }
            }
        }
    }

    editingBlock?.let { block ->
        NewBlockDialog(planner = planner, defaultDate = block.date, onDismiss = { editingBlock = null }, block = block)
    }
}

private fun isPastBlock(block: StudyBlock, now: LocalDateTime): Boolean {
    if (block.repeat != "Once") return false
    val end = runCatching { LocalDateTime.parse("${block.date}T${block.end.trim()}") }.getOrNull()
    return end != null && !now.isBefore(end)
}

@Composable
private fun BlockCard(block: StudyBlock, planner: PlannerData, past: Boolean, onEdit: () -> Unit) {
    Surface(color = Gruvbox.Bg0, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(block.title, style = MaterialTheme.typography.bodyLarge, color = Gruvbox.Fg)
                CourseTag(planner.course(block.courseId))
                Text(
                    "${block.date} · ${block.start}–${block.end} · ${block.repeat}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gruvbox.Fg3,
                )
                if (past) Text("Past study block", style = MaterialTheme.typography.labelSmall, color = Gruvbox.Orange)
            }
            TextButton(onClick = onEdit) { Text("Edit") }
        }
    }
}
