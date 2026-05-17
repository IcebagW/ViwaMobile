package com.viwa.mobile.ui.screens.mood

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viwa.mobile.ViwaApplication
import com.viwa.mobile.data.local.entity.MoodRecordEntity
import com.viwa.mobile.ui.theme.MoodHoney
import com.viwa.mobile.ui.theme.TextSecondary
import java.util.Calendar

@Composable
fun MoodScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as ViwaApplication
    val viewModel: MoodViewModel = viewModel(
        factory = MoodViewModel.Factory(app.database)
    )
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text("心情日记", style = MaterialTheme.typography.headlineLarge, color = MoodHoney)
        Text("感受每一天的情绪波动", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(20.dp))

        // Date selector
        DateStrip(
            currentDate = state.selectedDate,
            onDateSelected = { viewModel.selectDate(it) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Mood picker
        if (state.isEditing) {
            MoodEditPanel(
                selectedMood = state.currentMood,
                note = state.note,
                onMoodSelected = { viewModel.setMood(it) },
                onNoteChange = { viewModel.updateNote(it) },
                onSave = { viewModel.saveMood() },
                onCancel = { viewModel.cancelEditing() }
            )
        } else {
            MoodPickerHint { viewModel.selectDate(System.currentTimeMillis()) }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // History heatmap
        if (state.history.isNotEmpty()) {
            Text("心情回顾", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            MoodHistoryList(state.history)
        }
    }
}

@Composable
private fun DateStrip(currentDate: Long, onDateSelected: (Long) -> Unit) {
    val today = Calendar.getInstance()
    val dateCal = Calendar.getInstance().apply { timeInMillis = currentDate }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "◀",
            color = MoodHoney,
            fontSize = 18.sp,
            modifier = Modifier
                .clip(CircleShape)
                .clickable {
                    dateCal.add(Calendar.DAY_OF_MONTH, -1)
                    onDateSelected(dateCal.timeInMillis)
                }
                .padding(8.dp)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val isToday = today.get(Calendar.YEAR) == dateCal.get(Calendar.YEAR) &&
                    today.get(Calendar.DAY_OF_YEAR) == dateCal.get(Calendar.DAY_OF_YEAR)
            Text(
                text = if (isToday) "今天" else
                    "${dateCal.get(Calendar.MONTH) + 1}月${dateCal.get(Calendar.DAY_OF_MONTH)}日",
                style = MaterialTheme.typography.titleLarge
            )
            val dayLabels = listOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")
            Text(
                text = dayLabels[dateCal.get(Calendar.DAY_OF_WEEK) - 1],
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        val isAfterToday = dateCal.after(today)
        Text(
            text = "▶",
            color = if (isAfterToday) Color.LightGray else MoodHoney,
            fontSize = 18.sp,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(enabled = !isAfterToday) {
                    dateCal.add(Calendar.DAY_OF_MONTH, 1)
                    onDateSelected(dateCal.timeInMillis)
                }
                .padding(8.dp)
        )
    }
}

@Composable
private fun MoodPickerHint(onTap: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTap() }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("💭", fontSize = 40.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("点击选择今天的心情", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun MoodEditPanel(
    selectedMood: String?,
    note: String,
    onMoodSelected: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val moods = listOf(
        "😊" to "开心", "🥰" to "甜蜜", "😌" to "平静",
        "😢" to "难过", "😤" to "生气", "😴" to "疲惫"
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("今天心情怎样？", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                moods.forEach { (emoji, label) ->
                    val isSelected = selectedMood == emoji
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onMoodSelected(emoji) }
                            .background(
                                if (isSelected) MoodHoney.copy(alpha = 0.15f)
                                else Color.Transparent
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(emoji, fontSize = 28.sp)
                        Text(label, fontSize = 11.sp, color = if (isSelected) MoodHoney else TextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                label = { Text("说点什么...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onCancel,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = TextSecondary
                    )
                ) { Text("取消") }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onSave,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MoodHoney),
                    enabled = selectedMood != null
                ) { Text("保存") }
            }
        }
    }
}

@Composable
private fun MoodHistoryList(history: List<MoodRecordEntity>) {
    val grouped = history.groupBy {
        val cal = Calendar.getInstance().apply { timeInMillis = it.date }
        "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}"
    }

    grouped.forEach { (month, records) ->
        Text(
            text = month + "月",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        records.forEach { record ->
            val cal = Calendar.getInstance().apply { timeInMillis = record.date }
            val moodColor = when (record.moodType) {
                "😊" -> 0xFFFF8BA7; "🥰" -> 0xFFFF6B8A; "😌" -> 0xFFFFC6D0
                "😢" -> 0xFFB8C0FF; "😤" -> 0xFFFFB347; "😴" -> 0xFFD8C4E8
                else -> 0xFFE0E0E0
            }
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(moodColor).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(record.moodType, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${cal.get(Calendar.MONTH) + 1}月${cal.get(Calendar.DAY_OF_MONTH)}日",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        if (!record.note.isNullOrBlank()) {
                            Text(text = record.note, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
