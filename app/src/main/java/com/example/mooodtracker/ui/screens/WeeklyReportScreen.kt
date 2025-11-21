package com.example.mooodtracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mooodtracker.ui.MoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyReportScreen(
    viewModel: MoodViewModel,
    onNavigateBack: () -> Unit
) {
    val moodStats = viewModel.getMoodStats()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weekly Report") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Last 7 Days",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    MoodBarChart(
                        moodStats = moodStats,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Statistics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            moodStats.forEach { (mood, count) ->
                MoodStatItem(mood = mood, count = count)
            }
        }
    }
}

@Composable
fun MoodBarChart(
    moodStats: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val maxValue = moodStats.values.maxOrNull() ?: 1
    val colors = listOf(
        Color(0xFF4CAF50), // Happy - Green
        Color(0xFF2196F3), // Calm - Blue
        Color(0xFF9E9E9E), // Neutral - Gray
        Color(0xFFFF9800), // Sad - Orange
        Color(0xFFF44336)  // Anxious - Red
    )

    Canvas(modifier = modifier) {
        val barWidth = size.width / (moodStats.size * 2)
        val chartHeight = size.height - 60.dp.toPx()

        moodStats.entries.forEachIndexed { index, (mood, count) ->
            val barHeight = if (maxValue > 0) {
                (count.toFloat() / maxValue) * chartHeight
            } else 0f

            val x = (index * 2 + 1) * barWidth
            val y = size.height - barHeight - 60.dp.toPx()

            // Draw bar
            drawRect(
                color = colors[index % colors.size],
                topLeft = Offset(x - barWidth / 2, y),
                size = Size(barWidth, barHeight)
            )

            // Draw count label on top of bar
            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    count.toString(),
                    x,
                    y - 10.dp.toPx(),
                    android.graphics.Paint().apply {
                        textSize = 14.dp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                        color = android.graphics.Color.BLACK
                    }
                )
            }
        }

        // Draw x-axis labels
        moodStats.entries.forEachIndexed { index, (mood, _) ->
            val x = (index * 2 + 1) * barWidth
            val emoji = mood.substringAfter(" ")

            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    emoji,
                    x,
                    size.height - 20.dp.toPx(),
                    android.graphics.Paint().apply {
                        textSize = 20.dp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                )
            }
        }
    }
}

@Composable
fun MoodStatItem(mood: String, count: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = mood,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "$count times",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}