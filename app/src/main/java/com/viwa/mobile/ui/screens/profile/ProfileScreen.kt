package com.viwa.mobile.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.viwa.mobile.ViwaApplication
import com.viwa.mobile.data.local.PreferencesManager
import com.viwa.mobile.data.local.entity.AnniversaryEntity
import com.viwa.mobile.ui.theme.BrandPink
import com.viwa.mobile.ui.theme.ProfileSage
import com.viwa.mobile.ui.theme.ProfileSageLight
import com.viwa.mobile.ui.theme.TextDark
import com.viwa.mobile.ui.theme.TextMuted
import com.viwa.mobile.ui.theme.TextSecondary
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as ViwaApplication
    val prefsManager = PreferencesManager(context)
    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.Factory(app.database, prefsManager)
    )
    val state by viewModel.uiState.collectAsState()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val input = context.contentResolver.openInputStream(it)
            val file = File(context.filesDir, "avatar_${System.currentTimeMillis()}.jpg")
            input?.use { i -> file.outputStream().use { o -> i.copyTo(o) } }
            viewModel.saveAvatar(uri, file.absolutePath)
        }
    }

    // Anniversary edit dialog
    if (state.isEditingAnniversary) {
        var showDatePicker by remember { mutableStateOf(false) }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.editAnniversaryDate
        )

        AlertDialog(
            onDismissRequest = { viewModel.cancelEditAnniversary() },
            title = { Text("编辑纪念日", color = ProfileSage) },
            text = {
                Column {
                    OutlinedTextField(
                        value = state.editAnniversaryTitle,
                        onValueChange = { viewModel.updateEditAnniversaryTitle(it) },
                        label = { Text("名称") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("日期", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    val dateStr = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault())
                        .format(Date(state.editAnniversaryDate))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable { showDatePicker = true }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dateStr, fontSize = 15.sp, color = TextDark)
                            Text("📅", fontSize = 18.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.saveAnniversary() }) {
                    Text("保存", color = ProfileSage)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelEditAnniversary() }) { Text("取消") }
            }
        )

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            viewModel.updateEditAnniversaryDate(it)
                        }
                        showDatePicker = false
                    }) { Text("确定", color = ProfileSage) }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("取消") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }

    // Nickname edit dialog
    if (state.isEditingNickname) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelEditNickname() },
            title = { Text("修改昵称") },
            text = {
                OutlinedTextField(
                    value = state.editNickname,
                    onValueChange = { viewModel.updateEditNickname(it) },
                    label = { Text("昵称") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.saveNickname() }) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelEditNickname() }) { Text("取消") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text("我的", style = MaterialTheme.typography.headlineLarge, color = ProfileSage)
        Spacer(modifier = Modifier.height(20.dp))

        // ── Profile card ──
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(BrandPink.copy(alpha = 0.15f))
                        .clickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (state.avatarPath != null) {
                        AsyncImage(
                            model = File(state.avatarPath!!),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("📷", fontSize = 32.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.nickname,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ProfileSage
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "✎",
                        fontSize = 16.sp,
                        color = ProfileSage,
                        modifier = Modifier.clickable { viewModel.startEditNickname() }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Stats ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("待办", state.todoCount, modifier = Modifier.weight(1f))
            StatCard("心情记录", state.moodDays, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Anniversaries ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("纪念日", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = { viewModel.startEditAnniversary() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ProfileSage),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 16.dp, vertical = 8.dp
                )
            ) {
                Text("+ 添加", fontSize = 13.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (state.anniversaries.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("💝", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("还没有纪念日", style = MaterialTheme.typography.titleMedium)
                    Text("添加属于你们的重要日子", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            state.anniversaries.forEach { anniversary ->
                val days = daysSince(anniversary.date)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = anniversary.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = formatDate(anniversary.date),
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "第${days}天",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProfileSage
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "🗑",
                            fontSize = 16.sp,
                            modifier = Modifier
                                .clickable { viewModel.deleteAnniversary(anniversary.id) }
                                .padding(4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$value",
                style = MaterialTheme.typography.headlineLarge,
                color = ProfileSage,
                fontWeight = FontWeight.Bold
            )
            Text(text = label, fontSize = 14.sp, color = TextSecondary)
        }
    }
}

private fun daysSince(timestamp: Long): Int {
    val diff = System.currentTimeMillis() - timestamp
    return (diff / (24 * 60 * 60 * 1000)).toInt()
}

private fun formatDate(timestamp: Long): String {
    val fmt = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault())
    return fmt.format(Date(timestamp))
}
