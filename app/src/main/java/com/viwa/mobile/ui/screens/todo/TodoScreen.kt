package com.viwa.mobile.ui.screens.todo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viwa.mobile.ViwaApplication
import com.viwa.mobile.data.local.entity.TodoEntity
import com.viwa.mobile.ui.theme.TodoSky
import com.viwa.mobile.ui.theme.TodoSkyLight
import com.viwa.mobile.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as ViwaApplication
    val viewModel: TodoViewModel = viewModel(
        factory = TodoViewModel.Factory(app.database)
    )
    val state by viewModel.uiState.collectAsState()

    val filteredTodos = remember(state.todos, state.filterCompleted) {
        when (state.filterCompleted) {
            null -> state.todos
            true -> state.todos.filter { it.isCompleted }
            false -> state.todos.filter { !it.isCompleted }
        }
    }

    // Add/Edit dialog
    if (state.isAdding) {
        var showDatePicker by remember { mutableStateOf(false) }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.editDueDate
        )

        AlertDialog(
            onDismissRequest = { viewModel.cancelEdit() },
            title = {
                Text(
                    if (state.editingId != null) "编辑待办" else "新建待办",
                    color = TodoSky
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = state.editTitle,
                        onValueChange = { viewModel.updateEditTitle(it) },
                        label = { Text("标题") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.editNote,
                        onValueChange = { viewModel.updateEditNote(it) },
                        label = { Text("备注") },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Priority selector
                    Text("优先级", fontSize = 13.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "普通", 1 to "重要", 2 to "紧急").forEach { (p, label) ->
                            val colors = listOf(
                                TodoSky to TodoSkyLight,
                                Color(0xFFE8986E) to Color(0xFFFFD4B8),
                                Color(0xFFE57373) to Color(0xFFFFCDD2)
                            )
                            FilterChip(
                                selected = state.editPriority == p,
                                onClick = { viewModel.updateEditPriority(p) },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors[p].second,
                                    selectedLabelColor = colors[p].first
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Due date
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("截止日期", fontSize = 13.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = state.editDueDate?.let {
                                SimpleDateFormat("MM月dd日", Locale.getDefault()).format(Date(it))
                            } ?: "不限",
                            fontSize = 13.sp,
                            color = TodoSky,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showDatePicker = true }
                                .background(TodoSkyLight.copy(alpha = 0.3f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                        if (state.editDueDate != null) {
                            IconButton(
                                onClick = { viewModel.updateEditDueDate(null) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "清除", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.saveTodo() }) {
                    Text("保存", color = TodoSky)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelEdit() }) {
                    Text("取消")
                }
            }
        )

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            viewModel.updateEditDueDate(it)
                        }
                        showDatePicker = false
                    }) { Text("确定", color = TodoSky) }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("取消") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.startAdd() },
                containerColor = TodoSky
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("待办", style = MaterialTheme.typography.headlineLarge, color = TodoSky)
                Text(
                    text = "${state.todos.count { it.isCompleted }}/${state.todos.size} 完成",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Filter chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(null to "全部", false to "未完成", true to "已完成").forEach { (filter, label) ->
                    FilterChip(
                        selected = state.filterCompleted == filter,
                        onClick = { viewModel.setFilter(filter) },
                        label = { Text(label, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TodoSkyLight.copy(alpha = 0.4f),
                            selectedLabelColor = TodoSky
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (filteredTodos.isEmpty()) {
                EmptyTodoState(
                    message = when (state.filterCompleted) {
                        null -> "还没有待办事项"
                        false -> "所有待办已完成 ✨"
                        true -> "还没有完成过待办"
                    }
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredTodos, key = { it.id }) { todo ->
                        TodoCard(
                            todo = todo,
                            onToggle = { viewModel.toggleComplete(todo) },
                            onEdit = { viewModel.startEdit(todo) },
                            onDelete = { viewModel.deleteTodo(todo.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoCard(
    todo: TodoEntity,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColors = listOf(TodoSky, Color(0xFFE8986E), Color(0xFFE57373))
    val priorityLabels = listOf("", "重要", "紧急")

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = todo.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = TodoSky,
                    uncheckedColor = TextSecondary.copy(alpha = 0.5f)
                )
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = todo.title,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (todo.isCompleted) TextSecondary else Color.Unspecified,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (todo.priority > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(priorityColors[todo.priority].copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = priorityLabels[todo.priority],
                                fontSize = 10.sp,
                                color = priorityColors[todo.priority],
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (todo.dueDate != null) {
                        Text(
                            text = SimpleDateFormat("MM月dd日前", Locale.getDefault())
                                .format(Date(todo.dueDate)),
                            fontSize = 12.sp,
                            color = if (todo.isCompleted) TextSecondary.copy(alpha = 0.6f) else TodoSky
                        )
                    }
                    if (todo.note != null) {
                        if (todo.dueDate != null) {
                            Text(" · ", fontSize = 12.sp, color = TextSecondary)
                        }
                        Text(
                            text = todo.note,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = Color(0xFFE57373).copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyTodoState(message: String) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📋", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.titleMedium, color = TextSecondary)
        }
    }
}
