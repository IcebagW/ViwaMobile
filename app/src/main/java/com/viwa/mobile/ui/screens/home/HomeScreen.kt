package com.viwa.mobile.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viwa.mobile.ViwaApplication
import com.viwa.mobile.data.local.entity.TodoEntity
import com.viwa.mobile.ui.theme.HomeRose
import com.viwa.mobile.ui.theme.HomeRoseLight
import com.viwa.mobile.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as ViwaApplication
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(app.database)
    )
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top greeting
        Text(
            text = "我们的时光",
            style = MaterialTheme.typography.headlineLarge,
            color = HomeRose
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "每一天都值得被记录",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(20.dp))

        // ── Days Together Card ──
        DaysTogetherCard(
            days = state.daysTogether,
            title = state.anniversaryTitle,
            date = state.anniversaryDate
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ── Today Mood ──
        MoodQuickPick(
            currentMood = state.todayMood,
            onMoodSelected = { viewModel.saveMood(it) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ── Active Todos ──
        if (state.activeTodos.isNotEmpty()) {
            Text(
                text = "待办事项",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.activeTodos, key = { it.id }) { todo ->
                    TodoPreviewCard(todo)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        } else {
            EmptyHint("📋", "还没有待办", "添加你们的第一个待办吧")
        }
    }
}

@Composable
private fun DaysTogetherCard(days: Int, title: String, date: String) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(HomeRose, HomeRoseLight)
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title.ifEmpty { "在一起" },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$days",
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "天",
                        fontSize = 20.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                if (date.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "从 $date 开始",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodQuickPick(
    currentMood: String?,
    onMoodSelected: (String) -> Unit
) {
    val moods = listOf(
        "😊" to "开心",
        "🥰" to "甜蜜",
        "😌" to "平静",
        "😢" to "难过",
        "😤" to "生气",
        "😴" to "疲惫"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "今天心情",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                moods.forEach { (emoji, label) ->
                    val isSelected = emoji == currentMood
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onMoodSelected(emoji) }
                            .background(
                                if (isSelected) HomeRose.copy(alpha = 0.15f)
                                else Color.Transparent
                            )
                            .padding(8.dp)
                    ) {
                        Text(text = emoji, fontSize = 28.sp)
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            color = if (isSelected) HomeRose else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoPreviewCard(todo: TodoEntity) {
    val priorityEmoji = listOf("", "🟡", "🔴")
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.width(180.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (todo.priority > 0) {
                    Text(priorityEmoji[todo.priority], fontSize = 10.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (todo.note != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = todo.note,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (todo.dueDate != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = SimpleDateFormat("MM月dd日前", Locale.getDefault())
                        .format(Date(todo.dueDate)),
                    fontSize = 11.sp,
                    color = com.viwa.mobile.ui.theme.TodoSky
                )
            }
        }
    }
}

@Composable
private fun EmptyHint(emoji: String, title: String, subtitle: String) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 40.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

