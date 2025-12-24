package com.mgalihpp.kelasku.ui.screens.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarViewDay
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mgalihpp.kelasku.data.model.Course
import com.mgalihpp.kelasku.data.model.CourseSchedule
import com.mgalihpp.kelasku.data.model.CourseWithSchedules
import java.util.*

val dayNames = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
val dayNamesFull = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    modifier: Modifier = Modifier,
    onNavigateToAddCourse: () -> Unit,
    onNavigateToEditCourse: (String) -> Unit,
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    // true = Agenda (List) View, false = Day (Tab) View
    var isAgendaView by remember { mutableStateOf(true) }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header with Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jadwal Kuliah",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                // View Toggle Button
                IconButton(
                    onClick = { isAgendaView = !isAgendaView },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        if (isAgendaView) Icons.Default.CalendarViewDay else Icons.AutoMirrored.Filled.List,
                        contentDescription = "Ganti Tampilan"
                    )
                }
            }
            
            if (uiState.coursesWithSchedules.isEmpty()) {
                 // Global Empty State
                Box(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    com.mgalihpp.kelasku.ui.components.EmptyStateCard(
                        icon = Icons.Outlined.EventBusy,
                        message = "Belum ada jadwal",
                        subtitle = "Tambahkan mata kuliah untuk melihat jadwalmu di sini!"
                    )
                }
            } else {
                // Switch Content based on View Mode
                if (isAgendaView) {
                    AgendaView(
                        coursesWithSchedules = uiState.coursesWithSchedules,
                        onNavigateToEditCourse = onNavigateToEditCourse
                    )
                } else {
                    DayView(
                        coursesWithSchedules = uiState.coursesWithSchedules,
                        onNavigateToEditCourse = onNavigateToEditCourse
                    )
                }
            }
        }
        
        // FAB
        FloatingActionButton(
            onClick = onNavigateToAddCourse,
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .navigationBarsPadding()
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah Mata Kuliah")
        }
    }
}

@Composable
fun AgendaView(
    coursesWithSchedules: List<CourseWithSchedules>,
    onNavigateToEditCourse: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val currentDay = remember { getCurrentDayOfWeek() }

    // Group schedules by day
    val weeklySchedules = remember(coursesWithSchedules) {
        (1..7).associateWith { day ->
            coursesWithSchedules
                .flatMap { cws ->
                    cws.schedules
                        .filter { it.dayOfWeek == day }
                        .map { schedule -> cws.course to schedule }
                }
                .sortedBy { it.second.startTime }
        }
    }

    // Prepare flat list items
    val (flatListItems, dayIndices) = remember(weeklySchedules) {
        val items = mutableListOf<ScheduleListItem>()
        val indices = mutableMapOf<Int, Int>()

        (1..7).forEach { day ->
            indices[day] = items.size
            items.add(ScheduleListItem.Header(day))
            
            val schedules = weeklySchedules[day] ?: emptyList()
            if (schedules.isEmpty()) {
                items.add(ScheduleListItem.Empty(day))
            } else {
                schedules.forEach {
                    items.add(ScheduleListItem.Item(it.first, it.second))
                }
            }
        }
        items to indices
    }
    
    // Auto-scroll to current day
    LaunchedEffect(Unit) {
        val targetIndex = dayIndices[currentDay] ?: 0
        listState.scrollToItem(targetIndex)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        items(flatListItems.size) { index ->
            val listItem = flatListItems[index]
            when (listItem) {
                is ScheduleListItem.Header -> {
                    Text(
                        text = dayNamesFull[listItem.day - 1],
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (listItem.day == currentDay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .fillMaxWidth()
                    )
                }
                is ScheduleListItem.Empty -> {
                    Text(
                        text = "Tidak ada kelas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                is ScheduleListItem.Item -> {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        com.mgalihpp.kelasku.ui.components.ScheduleCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToEditCourse(listItem.course.id) },
                            schedule = listItem.schedule,
                            course = listItem.course
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayView(
    coursesWithSchedules: List<CourseWithSchedules>,
    onNavigateToEditCourse: (String) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(getCurrentDayOfWeek()) }

    Column {
        // Calculate counts for all days once
        val scheduleCounts = remember(coursesWithSchedules) {
            (1..7).associateWith { day ->
                coursesWithSchedules.sumOf { cws ->
                    cws.schedules.count { it.dayOfWeek == day }
                }
            }
        }

        // Day Selector
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(7) { index ->
                val day = index + 1
                val isSelected = selectedDay == day
                val count = scheduleCounts[day] ?: 0
                
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedDay = day },
                    label = { 
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = dayNames[index],
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            if (count > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer,
                                            shape = CircleShape
                                        )
                                        .size(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Content
        val schedulesForDay = remember(selectedDay, coursesWithSchedules) {
            coursesWithSchedules
                .flatMap { cws -> 
                    cws.schedules
                        .filter { it.dayOfWeek == selectedDay }
                        .map { schedule -> cws.course to schedule }
                }
                .sortedBy { it.second.startTime }
        }

        if (schedulesForDay.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                com.mgalihpp.kelasku.ui.components.EmptyStateCard(
                    icon = Icons.Outlined.EventBusy,
                    message = "Tidak ada kelas hari ${dayNamesFull[selectedDay - 1]}",
                    subtitle = "Waktunya istirahat atau belajar mandiri! 📚"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 100.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(schedulesForDay.size) { index ->
                    val (course, schedule) = schedulesForDay[index]
                    com.mgalihpp.kelasku.ui.components.ScheduleCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToEditCourse(course.id) },
                        schedule = schedule,
                        course = course
                    )
                }
            }
        }
    }
}


sealed class ScheduleListItem {
    data class Header(val day: Int) : ScheduleListItem()
    data class Empty(val day: Int) : ScheduleListItem()
    data class Item(val course: Course, val schedule: CourseSchedule) : ScheduleListItem()
}

fun getCurrentDayOfWeek(): Int {
    return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }
}
