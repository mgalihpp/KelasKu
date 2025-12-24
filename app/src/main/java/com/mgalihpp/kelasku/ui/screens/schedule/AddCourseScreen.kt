package com.mgalihpp.kelasku.ui.screens.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mgalihpp.kelasku.data.model.WeekType
import com.mgalihpp.kelasku.data.repository.ScheduleInput
import com.mgalihpp.kelasku.ui.theme.CourseColors
import androidx.compose.ui.graphics.toArgb

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCourseScreen(
    courseId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: AddCourseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEdit = courseId != null

    LaunchedEffect(courseId) {
        courseId?.let { viewModel.loadCourse(it) }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Mata Kuliah" else "Tambah Mata Kuliah") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (isEdit) {
                        IconButton(onClick = { viewModel.deleteCourse() }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = { viewModel.updateName(it) },
                    label = { Text("Nama Mata Kuliah *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.lecturer,
                    onValueChange = { viewModel.updateLecturer(it) },
                    label = { Text("Nama Dosen") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.room,
                    onValueChange = { viewModel.updateRoom(it) },
                    label = { Text("Ruangan") },
                    leadingIcon = { Icon(Icons.Default.Room, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = if (uiState.credits > 0) uiState.credits.toString() else "",
                    onValueChange = { 
                        val credits = it.toIntOrNull() ?: 0
                        viewModel.updateCredits(credits)
                    },
                    label = { Text("SKS") },
                    leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            // Class Name and Semester
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.className,
                        onValueChange = { viewModel.updateClassName(it) },
                        label = { Text("Kelas") },
                        placeholder = { Text("IF-B, SI-2A") },
                        leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = if (uiState.semester > 0) uiState.semester.toString() else "",
                        onValueChange = { 
                            val semester = it.toIntOrNull() ?: 1
                            viewModel.updateSemester(semester)
                        },
                        label = { Text("Semester") },
                        placeholder = { Text("1-14") },
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }

            // Color Picker
            item {
                Text(
                    text = "Warna",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(CourseColors) { color ->
                        val isSelected = uiState.color == (color.toArgb().toLong() and 0xFFFFFFFFL)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 3.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape
                                        )
                                    } else Modifier
                                )
                                .clickable { 
                                    viewModel.updateColor(color.toArgb().toLong() and 0xFFFFFFFFL) 
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Schedules
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jadwal",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    TextButton(onClick = { viewModel.addSchedule() }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah Jadwal")
                    }
                }
            }

            items(uiState.schedules.size) { index ->
                ScheduleInputCard(
                    schedule = uiState.schedules[index],
                    onDayChange = { day -> viewModel.updateScheduleDay(index, day) },
                    onStartTimeChange = { time -> viewModel.updateScheduleStartTime(index, time) },
                    onEndTimeChange = { time -> viewModel.updateScheduleEndTime(index, time) },
                    onWeekTypeChange = { type -> viewModel.updateScheduleWeekType(index, type) },
                    onDelete = { viewModel.removeSchedule(index) }
                )
            }

            // Save Button
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.saveCourse() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = uiState.name.isNotBlank(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isEdit) "Simpan Perubahan" else "Simpan Mata Kuliah",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleInputCard(
    schedule: ScheduleInputState,
    onDayChange: (Int) -> Unit,
    onStartTimeChange: (String) -> Unit,
    onEndTimeChange: (String) -> Unit,
    onWeekTypeChange: (WeekType) -> Unit,
    onDelete: () -> Unit
) {
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    val startTimePickerState = rememberTimePickerState(
        initialHour = schedule.startTime.split(":").getOrNull(0)?.toIntOrNull() ?: 8,
        initialMinute = schedule.startTime.split(":").getOrNull(1)?.toIntOrNull() ?: 0
    )
    val endTimePickerState = rememberTimePickerState(
        initialHour = schedule.endTime.split(":").getOrNull(0)?.toIntOrNull() ?: 10,
        initialMinute = schedule.endTime.split(":").getOrNull(1)?.toIntOrNull() ?: 0
    )

    // Start Time Picker Dialog
    if (showStartTimePicker) {
        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            title = { Text("Waktu Mulai") },
            text = { TimePicker(state = startTimePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    val time = String.format("%02d:%02d", startTimePickerState.hour, startTimePickerState.minute)
                    onStartTimeChange(time)
                    showStartTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) { Text("Batal") }
            }
        )
    }

    // End Time Picker Dialog
    if (showEndTimePicker) {
        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            title = { Text("Waktu Selesai") },
            text = { TimePicker(state = endTimePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    val time = String.format("%02d:%02d", endTimePickerState.hour, endTimePickerState.minute)
                    onEndTimeChange(time)
                    showEndTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) { Text("Batal") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jadwal",
                    style = MaterialTheme.typography.titleSmall
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Day selector
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(7) { index ->
                    val day = index + 1
                    FilterChip(
                        selected = schedule.dayOfWeek == day,
                        onClick = { onDayChange(day) },
                        label = { Text(dayNames[index]) }
                    )
                }
            }

            // Time pickers - clickable cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedCard(
                    onClick = { showStartTimePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Mulai",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = schedule.startTime.ifEmpty { "--:--" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                OutlinedCard(
                    onClick = { showEndTimePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Selesai",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = schedule.endTime.ifEmpty { "--:--" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Week type
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = schedule.weekType == WeekType.ALL,
                    onClick = { onWeekTypeChange(WeekType.ALL) },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = schedule.weekType == WeekType.ODD,
                    onClick = { onWeekTypeChange(WeekType.ODD) },
                    label = { Text("Ganjil") }
                )
                FilterChip(
                    selected = schedule.weekType == WeekType.EVEN,
                    onClick = { onWeekTypeChange(WeekType.EVEN) },
                    label = { Text("Genap") }
                )
            }
        }
    }
}

data class ScheduleInputState(
    val dayOfWeek: Int = 1,
    val startTime: String = "",
    val endTime: String = "",
    val weekType: WeekType = WeekType.ALL
)
