package com.viwa.mobile.ui.screens.health

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viwa.mobile.ViwaApplication
import com.viwa.mobile.data.local.entity.PeriodDayEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ── Colors ──
private val HealthLavender = Color(0xFF7B68A0)
private val HealthLavenderLight = Color(0xFFE8E0F0)
private val FlowLight = Color(0xFFFFD6DC)
private val FlowMedium = Color(0xFFFF8BA7)
private val FlowHeavy = Color(0xFFE6738E)
private val OnsetColor = Color(0xFFE91E63)
private val EndColor = Color(0xFF9C27B0)
private val VasLow = Color(0xFFFFB74D)
private val VasMid = Color(0xFFFF9800)
private val VasHigh = Color(0xFFF44336)
private val CurrentCycleBg = Color(0xFFE8F5E9)
private val HistoryCycleBg = Color(0xFFF5F5F5)

private fun flowColor(level: Int) = when (level) {
    1 -> FlowLight; 2 -> FlowMedium; 3 -> FlowHeavy; else -> Color.Transparent
}

private fun vasColor(level: Int) = when {
    level <= 1 -> VasLow; level <= 3 -> VasMid; else -> VasHigh
}

private val dateFormat = SimpleDateFormat("M月d日", Locale.CHINESE)
private val monthFormat = SimpleDateFormat("yyyy年M月", Locale.CHINESE)
private val shortFmt = SimpleDateFormat("M/d", Locale.getDefault())

private fun fmtDate(ts: Long?) = ts?.let { dateFormat.format(it) } ?: "--"
private fun shortDate(ts: Long) = shortFmt.format(ts)

private val symptomOptions = listOf("头痛", "腰酸", "腹胀", "乳房胀痛", "疲劳", "情绪低落", "睡眠问题", "食欲变化")
private val dayTypeLabels = listOf("非经期", "来潮日", "经期中", "退潮日")
private val dayTypeDescs = listOf("清除此日的经期标记", "经期开始的第一天", "经期中间的日期", "经期结束的最后一天")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun HealthScreen() {
    val app = LocalContext.current.applicationContext as ViwaApplication
    val viewModel: HealthViewModel = viewModel(factory = HealthViewModel.Factory(app.database))
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)) {
            Text("经期日历", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = HealthLavender)
            Text("长按日期选择属性 · 点击经期日编辑详情", fontSize = 12.sp, color = Color.Gray)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
        ) {
            item { CalendarSection(state, viewModel) }

            if (state.avgCycleLength > 0) {
                item { StatsCard(state) }
            }

            val warning = state.healthWarning
            if (warning != null) {
                item { WarningCard(warning) }
            }

            val cur = state.currentCycle
            if (cur != null) item { CurrentCycleCard(cur, viewModel::tapPeriodDay) }
            else if (state.cycles.isEmpty()) item { EmptyHint() }

            val hist = state.cycles.filter { !it.isCurrent }
            if (hist.isNotEmpty()) {
                item {
                    Text("历史记录", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        color = HealthLavender, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
                }
                items(hist) { HistoryCycleCard(it) }
            }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }

    // ── Long press → Type selection dialog ──
    if (state.isSelectingType && state.typeSelectDate != null) {
        val d = state.typeSelectDate!!
        var sel by remember { mutableIntStateOf(state.typeSelectCurrentType) }
        val err = state.typeSelectError
        AlertDialog(
            onDismissRequest = { viewModel.cancelTypeSelect() },
            title = { Text("选择 ${fmtDate(d)} 的属性", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    dayTypeLabels.forEachIndexed { i, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { sel = i }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = sel == i, onClick = { sel = i })
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(dayTypeDescs[i], fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                    if (err != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("⚠ $err", color = Color.Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.setDayType(d, sel) },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthLavender)
                ) { Text("确定") }
            },
            dismissButton = { TextButton(onClick = { viewModel.cancelTypeSelect() }) { Text("取消") } }
        )
    }

    // ── Tap period day → Detail editing ──
    if (state.isEditingDay) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.cancelEditing() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            DayDetailPanel(
                date = state.editingDate,
                flowLevel = state.editingFlowLevel,
                crampLevel = state.editingCrampLevel,
                symptomTags = state.editingSymptomTags,
                notes = state.editingNotes,
                isNewRecord = state.editingId == null,
                onFlowChange = viewModel::updateFlowLevel,
                onCrampChange = viewModel::updateCrampLevel,
                onTagToggle = viewModel::toggleSymptomTag,
                onNotesChange = viewModel::updateNotes,
                onSave = viewModel::saveDayDetail,
                onDelete = viewModel::deleteDay,
                onCancel = viewModel::cancelEditing
            )
        }
    }
}

// ═══════════════ Calendar with swipe ═══════════════

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalendarSection(state: HealthUiState, viewModel: HealthViewModel) {
    val monthKey = state.currentYear * 12 + state.currentMonth

    AnimatedContent(
        targetState = monthKey,
        transitionSpec = {
            val dir = if (targetState > initialState) 1 else -1
            (slideInHorizontally { it * dir } + fadeIn()).togetherWith(
                slideOutHorizontally { -it * dir } + fadeOut()
            )
        }
    ) { _ ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            // Not needed; we use onDragEnd
                        }.let {} // suppress unused
                    }
                    .pointerInput(Unit) {
                        var totalDrag = 0f
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (totalDrag > 80f) viewModel.navigateMonth(-1)
                                else if (totalDrag < -80f) viewModel.navigateMonth(1)
                                totalDrag = 0f
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                totalDrag += dragAmount
                            }
                        )
                    }
                    .padding(12.dp)
            ) {
                // Month nav
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateMonth(-1) }) {
                        Icon(Icons.Default.ChevronLeft, "上月", tint = HealthLavender)
                    }
                    Text(
                        text = monthFormat.format(
                            Calendar.getInstance().apply {
                                set(Calendar.YEAR, state.currentYear)
                                set(Calendar.MONTH, state.currentMonth)
                            }.time
                        ),
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray
                    )
                    IconButton(onClick = { viewModel.navigateMonth(1) }) {
                        Icon(Icons.Default.ChevronRight, "下月", tint = HealthLavender)
                    }
                }

                // Weekday headers
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("一", "二", "三", "四", "五", "六", "日").forEach {
                        Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                            fontSize = 12.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Day grid
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, state.currentYear)
                    set(Calendar.MONTH, state.currentMonth)
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val firstDayOfWeek = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                var dayCounter = 0
                val rows = (firstDayOfWeek + daysInMonth + 6) / 7

                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        for (c in 0..6) {
                            if (r == 0 && c < firstDayOfWeek || dayCounter >= daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val day = dayCounter + 1
                                cal.set(Calendar.DAY_OF_MONTH, day)
                                val dateMs = cal.timeInMillis
                                val periodDay = state.periodDays[dateMs]
                                val isPredicted = state.predictedNextOnset == dateMs

                                PeriodDayCell(
                                    day = day,
                                    periodDay = periodDay,
                                    isToday = dateMs == today,
                                    isPredicted = isPredicted,
                                    modifier = Modifier.weight(1f),
                                    onLongPress = { viewModel.longPressDate(dateMs) },
                                    onTap = {
                                        if (periodDay != null && periodDay.dayType != DAY_NONE)
                                            viewModel.tapPeriodDay(dateMs)
                                    }
                                )
                                dayCounter++
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(OnsetColor, "来潮"); Spacer(modifier = Modifier.width(8.dp))
                    LegendItem(EndColor, "退潮"); Spacer(modifier = Modifier.width(8.dp))
                    LegendItem(FlowLight, "少量"); Spacer(modifier = Modifier.width(8.dp))
                    LegendItem(FlowMedium, "中量"); Spacer(modifier = Modifier.width(8.dp))
                    LegendItem(FlowHeavy, "大量")
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

// ═══════════════ Calendar Day Cell with ring + liquid fill ═══════════════

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PeriodDayCell(
    day: Int,
    periodDay: PeriodDayEntity?,
    isToday: Boolean,
    isPredicted: Boolean,
    modifier: Modifier,
    onLongPress: () -> Unit,
    onTap: () -> Unit
) {
    val isPeriod = periodDay != null && periodDay.dayType != DAY_NONE
    val dayType = periodDay?.dayType ?: DAY_NONE
    val flowLvl = periodDay?.flowLevel ?: 0
    val crampLvl = periodDay?.crampLevel ?: -1

    Box(
        modifier = modifier
            .padding(2.dp)
            .aspectRatio(1.0f)
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (isPredicted && !isPeriod)
                    Modifier.border(1.5.dp, HealthLavender, RoundedCornerShape(8.dp))
                else Modifier
            )
            .combinedClickable(onClick = onTap, onLongClick = onLongPress),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
            val canvasW = size.width
            val canvasH = size.height
            val cellSize = minOf(canvasW, canvasH)
            val cx = canvasW / 2f
            val cy = canvasH / 2f
            val outerR = cellSize / 2f - 1.dp.toPx()
            val innerR = outerR - 5.dp.toPx()

            // Background circle
            val bgColor = when {
                dayType == DAY_ONSET -> OnsetColor.copy(alpha = 0.15f)
                dayType == DAY_END -> EndColor.copy(alpha = 0.12f)
                isPeriod && flowLvl > 0 -> flowColor(flowLvl).copy(alpha = 0.25f)
                isPeriod -> HealthLavenderLight.copy(alpha = 0.3f)
                isToday -> HealthLavenderLight.copy(alpha = 0.15f)
                else -> Color.Transparent
            }
            if (bgColor != Color.Transparent) {
                drawCircle(color = bgColor, radius = outerR + 2.dp.toPx(), center = Offset(cx, cy))
            }

            // Flow liquid fill (inner circle)
            if (isPeriod && flowLvl > 0) {
                val fillColor = flowColor(flowLvl)
                val fillHeight = innerR * 2 * (flowLvl / 3f)
                val top = cy + innerR - fillHeight
                drawCircle(color = fillColor.copy(alpha = 0.5f), radius = innerR, center = Offset(cx, cy))
                // Clip to show liquid level
                drawRect(
                    color = Color.White.copy(alpha = 0.6f),
                    topLeft = Offset(cx - innerR, cy + innerR - fillHeight * 2 - 1.dp.toPx()),
                    size = Size(innerR * 2, innerR * 2)
                )
            } else if (isPeriod) {
                // Empty circle outline
                drawCircle(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    radius = innerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // VAS pain ring (outer arc)
            if (isPeriod && crampLvl >= 0 && crampLvl > 0) {
                val vsColor = vasColor(crampLvl)
                val progress = crampLvl / 5f
                drawCircle(
                    color = Color.LightGray.copy(alpha = 0.25f),
                    radius = outerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5.dp.toPx())
                )
                drawArc(
                    color = vsColor,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    topLeft = Offset(cx - outerR, cy - outerR),
                    size = Size(outerR * 2, outerR * 2),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Day number and type badge
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            when (dayType) {
                DAY_ONSET -> {
                    Text("来", fontSize = 8.sp, color = OnsetColor, fontWeight = FontWeight.Bold,
                        lineHeight = 9.sp)
                    Text("$day", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OnsetColor,
                        lineHeight = 15.sp)
                }
                DAY_END -> {
                    Text("退", fontSize = 8.sp, color = EndColor, fontWeight = FontWeight.Bold,
                        lineHeight = 9.sp)
                    Text("$day", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EndColor,
                        lineHeight = 15.sp)
                }
                else -> {
                    Text("$day", fontSize = 14.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = when {
                            isToday -> HealthLavender
                            isPeriod && flowLvl >= 3 -> Color.White
                            else -> Color.DarkGray
                        },
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// ═══════════════ Cards ═══════════════

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(3.dp))
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}

@Composable
private fun StatsCard(state: HealthUiState) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatItem("平均周期", "${state.avgCycleLength}天")
            StatItem("末次月经", fmtDate(state.lastOnsetDate))
            if (state.predictedNextOnset != null) StatItem("预计下次", fmtDate(state.predictedNextOnset))
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HealthLavender)
        Text(label, fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
private fun WarningCard(text: String) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("⚠️", fontSize = 18.sp); Spacer(modifier = Modifier.width(10.dp))
            Text(text, fontSize = 13.sp, color = Color(0xFFE65100))
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun EmptyHint() {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📅", fontSize = 40.sp); Spacer(modifier = Modifier.height(8.dp))
            Text("暂无经期记录", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
            Text("长按日历上的日期来标记经期来潮日", fontSize = 12.sp, color = Color.Gray)
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

// ═══════════════ Current Cycle ═══════════════

@Composable
private fun CurrentCycleCard(cycle: CycleInfo, onDayClick: (Long) -> Unit) {
    Text("当前经期 · 第${cycle.days.size}天", fontSize = 16.sp, fontWeight = FontWeight.Bold,
        color = HealthLavender, modifier = Modifier.padding(bottom = 8.dp))
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CurrentCycleBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cycle.days.forEach { day -> CycleDayCard(day, onClick = { onDayClick(day.date) }) }
            }
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
private fun CycleDayCard(day: PeriodDayEntity, onClick: () -> Unit) {
    val hasData = day.flowLevel > 0 || day.crampLevel >= 0
    val typeLabel = when (day.dayType) { DAY_ONSET -> "来潮"; DAY_END -> "退潮"; else -> null }
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.width(80.dp).clickable { onClick() }) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(shortDate(day.date), fontSize = 11.sp, color = Color.DarkGray)
            if (typeLabel != null) Text(typeLabel, fontSize = 10.sp,
                color = if (day.dayType == DAY_ONSET) OnsetColor else EndColor, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            if (hasData) {
                if (day.flowLevel > 0) Text(when (day.flowLevel) { 1 -> "🩸"; 2 -> "🩸🩸"; else -> "🩸🩸🩸" }, fontSize = 13.sp)
                else Text("—", fontSize = 11.sp, color = Color.Gray)
                VasRingSmall(level = day.crampLevel)
                if (!day.symptomTags.isNullOrEmpty()) {
                    day.symptomTags.split(",").take(2).forEach { tag ->
                        Text(tag.trim(), fontSize = 8.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            } else {
                Text("数据\n未上传", fontSize = 9.sp, color = Color(0xFFBDBDBD), textAlign = TextAlign.Center, lineHeight = 11.sp)
            }
        }
    }
}

@Composable
private fun VasRingSmall(level: Int) {
    if (level < 0) return
    val color = vasColor(level)
    Canvas(modifier = Modifier.size(26.dp)) {
        val strokePx = 2.dp.toPx()
        val r = minOf(size.width, size.height) / 2f - strokePx / 2f
        drawCircle(color = Color.LightGray.copy(alpha = 0.3f), radius = r, style = Stroke(width = strokePx))
        if (level > 0) {
            drawArc(color = color, startAngle = -90f, sweepAngle = (level / 5f) * 360f,
                useCenter = false, topLeft = Offset(size.width / 2f - r, size.height / 2f - r),
                size = Size(r * 2, r * 2), style = Stroke(width = strokePx, cap = StrokeCap.Round))
        }
    }
}

// ═══════════════ History ═══════════════

@Composable
private fun HistoryCycleCard(cycle: CycleInfo) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = HistoryCycleBg),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${fmtDate(cycle.onsetDate)} — ${fmtDate(cycle.endDate)}", fontSize = 14.sp,
                    fontWeight = FontWeight.Medium, color = Color.DarkGray)
                val withData = cycle.days.count { it.flowLevel > 0 || it.crampLevel >= 0 }
                Text("共${cycle.days.size}天 · ${withData}天已记录详情", fontSize = 11.sp, color = Color.Gray)
            }
            val avgC = cycle.days.map { it.crampLevel }.filter { it >= 0 }.average().toInt()
            if (avgC > 0) VasRingSmall(level = avgC)
        }
    }
}

// ═══════════════ Day Detail Editing ═══════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayDetailPanel(
    date: Long?, flowLevel: Int, crampLevel: Int, symptomTags: Set<String>, notes: String,
    isNewRecord: Boolean, onFlowChange: (Int) -> Unit, onCrampChange: (Int) -> Unit,
    onTagToggle: (String) -> Unit, onNotesChange: (String) -> Unit,
    onSave: () -> Unit, onDelete: () -> Unit, onCancel: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text(if (date != null) "📋 ${fmtDate(date)}" else "", fontSize = 18.sp,
                fontWeight = FontWeight.Bold, color = HealthLavender)
            if (flowLevel == 0 && crampLevel < 0) Text("数据未上传", fontSize = 11.sp, color = Color(0xFFBDBDBD))
        }
        Spacer(modifier = Modifier.height(14.dp))

        Text("经血量", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0 to "未设置", 1 to "🩸 少量", 2 to "🩸🩸 中量", 3 to "🩸🩸🩸 大量").forEach { (lvl, lbl) ->
                FilterChip(selected = flowLevel == lvl, onClick = { onFlowChange(lvl) },
                    label = { Text(lbl, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (lvl > 0) flowColor(lvl).copy(alpha = 0.4f) else HealthLavenderLight))
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        Text("痛经程度 (VAS)", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            listOf("未设置" to -1, "无" to 0, "很轻" to 1, "轻度" to 2, "中度" to 3, "较重" to 4, "严重" to 5)
                .forEach { (lbl, v) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onCrampChange(v) }) {
                    Box(modifier = Modifier.size(if (crampLevel == v) 20.dp else 14.dp).clip(CircleShape)
                        .background(when { crampLevel == v && v >= 0 -> vasColor(v); crampLevel == v -> Color.Gray; else -> Color.LightGray.copy(alpha = 0.3f) }))
                    Text(lbl, fontSize = 8.sp, color = Color.Gray)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (crampLevel >= 0) VasRingFull(level = crampLevel)
            else Text("尚未设置痛经程度", fontSize = 12.sp, color = Color(0xFFBDBDBD))
        }
        Spacer(modifier = Modifier.height(14.dp))

        Text("伴随症状", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            symptomOptions.forEach { tag ->
                FilterChip(selected = symptomTags.contains(tag), onClick = { onTagToggle(tag) },
                    label = { Text(tag, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = HealthLavenderLight))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(value = notes, onValueChange = onNotesChange,
            label = { Text("备注", fontSize = 12.sp) }, modifier = Modifier.fillMaxWidth(),
            maxLines = 2, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp))
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (!isNewRecord) OutlinedButton(onClick = onDelete,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)) { Text("删除此日") }
            else Spacer(modifier = Modifier.width(1.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onCancel) { Text("取消") }
                Button(onClick = onSave, colors = ButtonDefaults.buttonColors(containerColor = HealthLavender)) { Text("保存") }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun VasRingFull(level: Int) {
    val color = vasColor(level)
    Canvas(modifier = Modifier.size(56.dp)) {
        val strokePx = 5.dp.toPx()
        val r = minOf(size.width, size.height) / 2f - strokePx / 2f
        val cx = size.width / 2f; val cy = size.height / 2f
        drawCircle(color = Color.LightGray.copy(alpha = 0.3f), radius = r, center = Offset(cx, cy),
            style = Stroke(width = strokePx))
        if (level > 0) {
            drawArc(color = color, startAngle = -90f, sweepAngle = (level / 5f) * 360f,
                useCenter = false, topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
                style = Stroke(width = strokePx, cap = StrokeCap.Round))
        }
    }
}
