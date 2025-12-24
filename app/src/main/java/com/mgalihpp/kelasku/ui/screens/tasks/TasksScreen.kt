package com.mgalihpp.kelasku.ui.screens.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mgalihpp.kelasku.ui.theme.*

enum class TaskFilter {
    ALL, PENDING, COMPLETED, OVERDUE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    onNavigateToAddTask: () -> Unit,
    onNavigateToEditTask: (String) -> Unit,
    viewModel: TasksViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf(TaskFilter.PENDING) }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Simple Header
            Column(
                modifier = Modifier
                    .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
            ) {
                Text(
                    text = "Tugas Kuliah",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                // Task Progress Summary
                val totalTasks = uiState.allTasks.size
                val completedTasks = uiState.completedTasks.size
                val progress = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f
                
                if (totalTasks > 0) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(48.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Progress Tugasmu",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$completedTasks dari $totalTasks Selesai",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else {
                     Spacer(modifier = Modifier.height(16.dp))
                }

                // Filter chips
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedFilter == TaskFilter.PENDING,
                            onClick = { selectedFilter = TaskFilter.PENDING },
                            label = { Text("Belum Selesai") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == TaskFilter.PENDING,
                                borderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedFilter == TaskFilter.OVERDUE,
                            onClick = { selectedFilter = TaskFilter.OVERDUE },
                            label = { 
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Terlambat")
                                    if (uiState.overdueTasks.isNotEmpty()) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                                            Text("${uiState.overdueTasks.size}")
                                        }
                                    }
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.error,
                                selectedLabelColor = MaterialTheme.colorScheme.onError
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedFilter == TaskFilter.COMPLETED,
                            onClick = { selectedFilter = TaskFilter.COMPLETED },
                            label = { Text("Selesai") },
                             colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                            )
                        )
                    }
                }
            }

            val tasks = when (selectedFilter) {
                TaskFilter.PENDING -> uiState.pendingTasks
                TaskFilter.COMPLETED -> uiState.completedTasks
                TaskFilter.OVERDUE -> uiState.overdueTasks
                TaskFilter.ALL -> uiState.allTasks
            }

            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    com.mgalihpp.kelasku.ui.components.EmptyStateCard(
                        icon = when (selectedFilter) {
                            TaskFilter.COMPLETED -> Icons.Default.TaskAlt
                            TaskFilter.OVERDUE -> Icons.Default.Warning
                            else -> Icons.Default.Assignment
                        },
                        message = when (selectedFilter) {
                            TaskFilter.PENDING -> "Tidak ada tugas yang pending"
                            TaskFilter.COMPLETED -> "Belum ada tugas yang selesai"
                            TaskFilter.OVERDUE -> "Tidak ada tugas terlambat 🎉"
                            else -> "Tidak ada tugas"
                        },
                        subtitle = if (selectedFilter == TaskFilter.PENDING || selectedFilter == TaskFilter.OVERDUE) "Hebat! Pertahankan kerjamu" else null
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 20.dp, bottom = 80.dp, start = 20.dp, end = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(tasks) { task ->
                        com.mgalihpp.kelasku.ui.components.TaskCard(
                            modifier = Modifier.clickable { onNavigateToEditTask(task.task.id) },
                            task = task.task,
                            subTasks = task.subTasks,
                            courseName = uiState.courses.find { it.id == task.task.courseId }?.name,
                            isOverdue = selectedFilter == TaskFilter.OVERDUE || 
                                       (task.task.deadline < System.currentTimeMillis() && !task.task.isCompleted),
                            onToggleComplete = { 
                                viewModel.toggleTaskCompletion(task.task.id, !task.task.isCompleted) 
                            },
                            onToggleSubTask = { subTask, isCompleted ->
                                viewModel.toggleSubTaskCompletion(subTask.id, isCompleted)
                            }
                        )
                    }
                }
            }
        }
        
        // FAB
        FloatingActionButton(
            onClick = onNavigateToAddTask,
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .navigationBarsPadding()
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah Tugas")
        }
    }
}

@Composable
fun FilterChipBtn(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    count: Int = 0,
    isError: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) {
             if (isError) MaterialTheme.colorScheme.error else Color.White 
        } else {
            Color.White.copy(alpha = 0.2f)
        },
        modifier = Modifier.height(36.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    if (isError) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.primary
                } else {
                    Color.White
                }
            )
            if (count > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .background(
                            color = if (selected) {
                                if (isError) MaterialTheme.colorScheme.onError.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            } else {
                                Color.White.copy(alpha = 0.2f)
                            },
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) {
                            if (isError) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.primary
                        } else {
                            Color.White
                        }
                    )
                }
            }
        }
    }
}
