package com.mgalihpp.kelasku.ui.screens.pomodoro

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun PomodoroScreen(
    modifier: Modifier = Modifier,
    viewModel: PomodoroViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            text = "Pomodoro Timer",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Session type tabs - Now clickable!
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SessionTypeTab(
                    modifier = Modifier.weight(1f),
                    text = "Fokus",
                    isSelected = uiState.sessionType == SessionType.WORK,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { viewModel.setSessionType(SessionType.WORK) }
                )
                SessionTypeTab(
                    modifier = Modifier.weight(1f),
                    text = "Istirahat",
                    isSelected = uiState.sessionType == SessionType.SHORT_BREAK,
                    color = MaterialTheme.colorScheme.secondary,
                    onClick = { viewModel.setSessionType(SessionType.SHORT_BREAK) }
                )
                SessionTypeTab(
                    modifier = Modifier.weight(1f),
                    text = "Panjang",
                    isSelected = uiState.sessionType == SessionType.LONG_BREAK,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClick = { viewModel.setSessionType(SessionType.LONG_BREAK) }
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.3f))

        // Timer Circle
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            // Progress circle
            val progress = uiState.remainingSeconds.toFloat() / uiState.totalSeconds.toFloat()
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(300),
                label = "progress"
            )
            
            val circleColor = when (uiState.sessionType) {
                SessionType.WORK -> MaterialTheme.colorScheme.primary
                SessionType.SHORT_BREAK -> MaterialTheme.colorScheme.secondary
                SessionType.LONG_BREAK -> MaterialTheme.colorScheme.tertiary
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 12.dp.toPx()
                val radius = (size.minDimension - strokeWidth) / 2
                val center = Offset(size.width / 2, size.height / 2)

                // Background circle
                drawCircle(
                    color = circleColor.copy(alpha = 0.2f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Progress arc
                drawArc(
                    color = circleColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(
                        (size.width - radius * 2) / 2,
                        (size.height - radius * 2) / 2
                    ),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            // Time display
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatTime(uiState.remainingSeconds),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 56.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = when (uiState.sessionType) {
                        SessionType.WORK -> "Waktu Fokus"
                        SessionType.SHORT_BREAK -> "Istirahat Sebentar"
                        SessionType.LONG_BREAK -> "Istirahat Panjang"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.2f))

        // Control buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reset button
            FilledTonalIconButton(
                onClick = { viewModel.resetTimer() },
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Reset"
                )
            }

            // Play/Pause button
            FloatingActionButton(
                onClick = { 
                    if (uiState.isRunning) viewModel.pauseTimer()
                    else viewModel.startTimer()
                },
                modifier = Modifier.size(72.dp),
                containerColor = when (uiState.sessionType) {
                    SessionType.WORK -> MaterialTheme.colorScheme.primary
                    SessionType.SHORT_BREAK -> MaterialTheme.colorScheme.secondary
                    SessionType.LONG_BREAK -> MaterialTheme.colorScheme.tertiary
                }
            ) {
                Icon(
                    imageVector = if (uiState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (uiState.isRunning) "Pause" else "Start",
                    modifier = Modifier.size(32.dp)
                )
            }

            // Skip button
            FilledTonalIconButton(
                onClick = { viewModel.skipSession() },
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    Icons.Default.SkipNext,
                    contentDescription = "Skip"
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.3f))

        // Session counter
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn(
                    value = "${uiState.completedSessions}",
                    label = "Sesi Hari Ini"
                )
                StatColumn(
                    value = "${uiState.todayMinutes}",
                    label = "Menit Fokus"
                )
                StatColumn(
                    value = "${uiState.weekMinutes / 60}j",
                    label = "Minggu Ini"
                )
            }
        }
    }
}

@Composable
fun SessionTypeTab(
    modifier: Modifier = Modifier,
    text: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) color else Color.Transparent,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun StatColumn(
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}
