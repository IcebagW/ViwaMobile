package com.viwa.mobile.ui.screens.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.entity.PeriodDayEntity
import com.viwa.mobile.data.repository.HealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

const val DAY_NONE = 0
const val DAY_ONSET = 1
const val DAY_MID = 2
const val DAY_END = 3
const val MAX_CYCLE_DAYS = 15

data class CycleInfo(
    val onsetDate: Long,
    val endDate: Long?,
    val days: List<PeriodDayEntity>,
    val isCurrent: Boolean
)

data class HealthUiState(
    val currentYear: Int = 0,
    val currentMonth: Int = 0,
    val periodDays: Map<Long, PeriodDayEntity> = emptyMap(),
    val cycles: List<CycleInfo> = emptyList(),
    val currentCycle: CycleInfo? = null,
    // Type selection dialog (long press)
    val isSelectingType: Boolean = false,
    val typeSelectDate: Long? = null,
    val typeSelectCurrentType: Int = 0,
    val typeSelectError: String? = null,
    // Day detail editing (short tap on period day)
    val isEditingDay: Boolean = false,
    val editingDate: Long? = null,
    val editingId: Long? = null,
    val editingFlowLevel: Int = 0,
    val editingCrampLevel: Int = -1,
    val editingSymptomTags: Set<String> = emptySet(),
    val editingNotes: String = "",
    // Stats
    val avgCycleLength: Int = 0,
    val lastOnsetDate: Long? = null,
    val predictedNextOnset: Long? = null,
    val healthWarning: String? = null
)

class HealthViewModel(database: AppDatabase) : ViewModel() {

    private val repository = HealthRepository(database)
    private val _uiState = MutableStateFlow(HealthUiState())
    val uiState: StateFlow<HealthUiState> = _uiState.asStateFlow()

    private val oneDay = 24 * 60 * 60 * 1000L
    private val tenDays = 10 * oneDay
    private val maxRange = MAX_CYCLE_DAYS * oneDay

    private val calendarStartOfDay: Calendar
        get() = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }

    private fun todayMidnight(): Long = calendarStartOfDay.timeInMillis

    init {
        val cal = Calendar.getInstance()
        _uiState.value = _uiState.value.copy(
            currentYear = cal.get(Calendar.YEAR),
            currentMonth = cal.get(Calendar.MONTH)
        )
        loadData()
    }

    fun navigateMonth(delta: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, _uiState.value.currentYear)
            set(Calendar.MONTH, _uiState.value.currentMonth)
            add(Calendar.MONTH, delta)
        }
        _uiState.value = _uiState.value.copy(
            currentYear = cal.get(Calendar.YEAR),
            currentMonth = cal.get(Calendar.MONTH)
        )
        loadData()
    }

    fun goToMonth(year: Int, month: Int) {
        _uiState.value = _uiState.value.copy(currentYear = year, currentMonth = month)
        loadData()
    }

    // ── Long press → type selection dialog ──

    fun longPressDate(date: Long) {
        val existing = _uiState.value.periodDays[date]
        _uiState.value = _uiState.value.copy(
            isSelectingType = true,
            typeSelectDate = date,
            typeSelectCurrentType = existing?.dayType ?: DAY_NONE,
            typeSelectError = null
        )
    }

    fun cancelTypeSelect() {
        _uiState.value = _uiState.value.copy(
            isSelectingType = false,
            typeSelectDate = null,
            typeSelectError = null
        )
    }

    fun setDayType(date: Long, type: Int) {
        viewModelScope.launch {
            // Rule 1: Cannot set future dates
            val today = todayMidnight()
            if (date > today) {
                _uiState.value = _uiState.value.copy(typeSelectError = "不能设置未来的日期")
                return@launch
            }

            val error = validateDayType(date, type)
            if (error != null) {
                _uiState.value = _uiState.value.copy(typeSelectError = error)
                return@launch
            }

            when (type) {
                DAY_NONE -> removeDay(date)
                else -> applyDayType(date, type)
            }
            _uiState.value = _uiState.value.copy(
                isSelectingType = false,
                typeSelectDate = null,
                typeSelectError = null
            )
            loadData()
        }
    }

    /**
     * Validate before applying a day type change.
     */
    private suspend fun validateDayType(date: Long, type: Int): String? {
        val allDays = repository.getAllPeriodDays()

        return when (type) {
            DAY_ONSET -> {
                // Check if there's an active (no explicit END) ONSET within last 15 days
                val activeOnset = allDays.find { it.dayType == DAY_ONSET &&
                    (date - it.date) in 1..maxRange &&
                    !allDays.any { end -> end.dayType == DAY_END && end.date > it.date && end.date <= (it.date + maxRange) }
                }
                // Also allow multiple ONSETs if there's no active one
                null  // Always allow ONSET; auto-handle old open cycles
            }
            DAY_END -> {
                // Must have a recent ONSET (within 15 days, no existing END) before this date
                val hasOnset = allDays.any { onset ->
                    onset.dayType == DAY_ONSET &&
                        date > onset.date &&
                        (date - onset.date) <= maxRange
                }
                if (!hasOnset) "请先设置经期来潮日，且退潮日必须在来潮日后15天以内"
                else null
            }
            DAY_MID -> {
                // Must fall within an onset-end range (within 15 days of onset)
                val inRange = allDays.any { onset ->
                    onset.dayType == DAY_ONSET &&
                        date > onset.date &&
                        (date - onset.date) <= maxRange
                }
                if (!inRange) "经期中日期必须位于某次来潮日后15天以内"
                else null
            }
            else -> null
        }
    }

    private suspend fun removeDay(date: Long) {
        val existing = repository.getPeriodDayByDate(date) ?: return

        if (existing.dayType == DAY_ONSET) {
            // If removing an ONSET, also remove all associated MID/END days
            val allDays = repository.getAllPeriodDays()
            val endDay = allDays.find {
                it.dayType == DAY_END && it.date > date &&
                    (it.date - date) <= maxRange
            }
            // Delete all MID days between onset and end (or onset+MAX)
            val cutoff = endDay?.date ?: (date + maxRange)
            for (day in allDays) {
                if (day.date in (date + oneDay)..cutoff) {
                    repository.deletePeriodDay(day.id)
                }
            }
            // Delete the END day
            if (endDay != null) repository.deletePeriodDay(endDay.id)
        }

        repository.deletePeriodDay(existing.id)
    }

    private suspend fun applyDayType(date: Long, type: Int) {
        val existing = repository.getPeriodDayByDate(date)
        val entity = PeriodDayEntity(
            id = existing?.id ?: 0,
            date = date,
            dayType = type,
            flowLevel = existing?.flowLevel ?: 0,
            crampLevel = existing?.crampLevel ?: -1,
            symptomTags = existing?.symptomTags,
            notes = existing?.notes
        )
        if (existing != null) repository.updatePeriodDay(entity)
        else repository.savePeriodDay(entity)

        when (type) {
            DAY_ONSET -> handleOnsetSet(date)
            DAY_END -> handleEndSet(date)
            DAY_MID -> { /* just save */ }
        }
    }

    /**
     * ONSET set: auto-create END at onset+6 (if within 15 days and not beyond today),
     * fill MID gaps. Clean up any stale END from a previous open cycle.
     */
    private suspend fun handleOnsetSet(onsetDate: Long) {
        val today = todayMidnight()
        val allDays = repository.getAllPeriodDays()

        // If there's an old "active" onset (no explicit END) within 15 days, close it
        // by keeping its current state; the new onset starts a new cycle
        // Clean up: if there's an END in the future of this onset beyond maxRange, remove it

        val proposedEnd = minOf(onsetDate + 6 * oneDay, today)
        val existingEnd = allDays.find {
            it.dayType == DAY_END && it.date > onsetDate &&
                (it.date - onsetDate) <= maxRange
        }

        if (existingEnd == null) {
            // Create auto-END
            val autoEndDay = repository.getPeriodDayByDate(proposedEnd)
            if (autoEndDay == null) {
                repository.savePeriodDay(PeriodDayEntity(date = proposedEnd, dayType = DAY_END))
            } else if (autoEndDay.dayType != DAY_END) {
                repository.updatePeriodDay(autoEndDay.copy(dayType = DAY_END))
            }
        }

        val effectiveEnd = existingEnd?.date ?: proposedEnd
        fillMidGaps(onsetDate, effectiveEnd)

        // Delete any MID/END days beyond the effective end that were part of this cycle
        for (day in allDays) {
            if (day.date in (effectiveEnd + oneDay)..(onsetDate + maxRange) &&
                (day.dayType == DAY_MID || day.dayType == DAY_END)) {
                repository.deletePeriodDay(day.id)
            }
        }
    }

    /**
     * END set: find the nearest ONSET within 15 days before this date.
     * Clean up old MID/END days, set new END, refill MID gaps.
     */
    private suspend fun handleEndSet(endDate: Long) {
        val allDays = repository.getAllPeriodDays()

        // Find the ONSET for this END (must be within 15 days)
        val onsetDay = allDays
            .filter { it.dayType == DAY_ONSET && endDate > it.date && (endDate - it.date) <= maxRange }
            .maxByOrNull { it.date }

        if (onsetDay == null) return // should not happen due to validation

        // Find the OLD END for this onset (if any)
        val oldEnd = allDays.find {
            it.dayType == DAY_END && it.date > onsetDay.date &&
                (it.date - onsetDay.date) <= maxRange
        }

        if (oldEnd != null && oldEnd.date != endDate) {
            if (endDate < oldEnd.date) {
                // END moved earlier: delete MID/END days between new_end+1 and old_end
                for (day in allDays) {
                    if (day.date in (endDate + oneDay)..oldEnd.date &&
                        (day.dayType == DAY_MID || day.dayType == DAY_END)) {
                        repository.deletePeriodDay(day.id)
                    }
                }
            } else {
                // END moved later: delete old END only
                repository.deletePeriodDay(oldEnd.id)
            }
        }

        // Now ensure this END day is saved with correct type
        val existingEndDay = repository.getPeriodDayByDate(endDate)
        if (existingEndDay == null) {
            repository.savePeriodDay(PeriodDayEntity(date = endDate, dayType = DAY_END))
        } else {
            repository.updatePeriodDay(existingEndDay.copy(dayType = DAY_END))
        }

        // Refill MID gaps
        fillMidGaps(onsetDay.date, endDate)
    }

    private suspend fun fillMidGaps(onset: Long, end: Long) {
        val cal = Calendar.getInstance().apply { timeInMillis = onset }
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val endCal = Calendar.getInstance().apply { timeInMillis = end }
        while (cal.timeInMillis < endCal.timeInMillis) {
            val d = cal.timeInMillis
            val existing = repository.getPeriodDayByDate(d)
            if (existing == null) {
                repository.savePeriodDay(PeriodDayEntity(date = d, dayType = DAY_MID))
            } else if (existing.dayType == DAY_NONE) {
                repository.updatePeriodDay(existing.copy(dayType = DAY_MID))
            }
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    // ── Short tap on period day → edit daily details ──

    fun tapPeriodDay(date: Long) {
        val existing = _uiState.value.periodDays[date] ?: return
        _uiState.value = _uiState.value.copy(
            isEditingDay = true,
            editingDate = date,
            editingId = existing.id,
            editingFlowLevel = existing.flowLevel,
            editingCrampLevel = existing.crampLevel,
            editingSymptomTags = parseTags(existing.symptomTags),
            editingNotes = existing.notes ?: ""
        )
    }

    fun updateFlowLevel(v: Int) { _uiState.value = _uiState.value.copy(editingFlowLevel = v) }
    fun updateCrampLevel(v: Int) { _uiState.value = _uiState.value.copy(editingCrampLevel = v) }

    fun toggleSymptomTag(tag: String) {
        val tags = _uiState.value.editingSymptomTags.toMutableSet()
        if (tags.contains(tag)) tags.remove(tag) else tags.add(tag)
        _uiState.value = _uiState.value.copy(editingSymptomTags = tags)
    }

    fun updateNotes(v: String) { _uiState.value = _uiState.value.copy(editingNotes = v) }

    fun saveDayDetail() {
        viewModelScope.launch {
            val s = _uiState.value
            val date = s.editingDate ?: return@launch
            val existing = repository.getPeriodDayByDate(date) ?: return@launch
            repository.updatePeriodDay(
                existing.copy(
                    flowLevel = s.editingFlowLevel,
                    crampLevel = s.editingCrampLevel,
                    symptomTags = if (s.editingSymptomTags.isNotEmpty())
                        s.editingSymptomTags.joinToString(",") else null,
                    notes = s.editingNotes.ifBlank { null }
                )
            )
            cancelEditing()
            loadData()
        }
    }

    fun deleteDay() {
        viewModelScope.launch {
            val date = _uiState.value.editingDate ?: return@launch
            removeDay(date)
            cancelEditing()
            loadData()
        }
    }

    fun cancelEditing() {
        _uiState.value = _uiState.value.copy(
            isEditingDay = false, editingDate = null, editingId = null,
            editingFlowLevel = 0, editingCrampLevel = -1,
            editingSymptomTags = emptySet(), editingNotes = ""
        )
    }

    // ── Data loading ──

    private fun loadData() {
        viewModelScope.launch {
            val state = _uiState.value
            val cal = calendarStartOfDay.apply {
                set(Calendar.YEAR, state.currentYear)
                set(Calendar.MONTH, state.currentMonth)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val monthStart = cal.timeInMillis
            cal.add(Calendar.MONTH, 1)
            val monthEnd = cal.timeInMillis - 1

            repository.getPeriodDaysInRange(monthStart, monthEnd).collect { days ->
                val daysMap = days.associateBy { it.date }
                val allDays = repository.getAllPeriodDays()
                val cycles = computeCycles(allDays)
                val currentCycle = cycles.firstOrNull { it.isCurrent }
                val (avgLen, lastOnset, predicted) = computeStats(cycles)
                val warning = computeWarnings(cycles, avgLen)

                _uiState.value = _uiState.value.copy(
                    periodDays = daysMap,
                    cycles = cycles,
                    currentCycle = currentCycle,
                    avgCycleLength = avgLen,
                    lastOnsetDate = lastOnset,
                    predictedNextOnset = predicted,
                    healthWarning = warning
                )
            }
        }
    }

    private fun computeCycles(allDays: List<PeriodDayEntity>): List<CycleInfo> {
        if (allDays.isEmpty()) return emptyList()
        val onsets = allDays.filter { it.dayType == DAY_ONSET }.sortedBy { it.date }
        if (onsets.isEmpty()) return emptyList()

        val now = System.currentTimeMillis()
        val cycles = mutableListOf<CycleInfo>()

        for (i in onsets.indices) {
            val onset = onsets[i]
            val nextOnsetDate = onsets.getOrNull(i + 1)?.date

            val endDay = allDays.find {
                it.dayType == DAY_END && it.date > onset.date &&
                    (nextOnsetDate == null || it.date < nextOnsetDate)
            }

            val effectiveEnd = endDay?.date ?: (onset.date + 6 * oneDay)
            val cycleDays = allDays.filter {
                it.date in onset.date..effectiveEnd
            }.sortedBy { it.date }

            val isCurrent = (now - onset.date) <= tenDays && now <= effectiveEnd + oneDay

            cycles.add(
                CycleInfo(
                    onsetDate = onset.date,
                    endDate = if (endDay != null || (now - onset.date) > tenDays) effectiveEnd else null,
                    days = cycleDays,
                    isCurrent = isCurrent
                )
            )
        }

        return cycles.sortedByDescending { it.onsetDate }
    }

    private fun computeStats(cycles: List<CycleInfo>): Triple<Int, Long?, Long?> {
        if (cycles.isEmpty()) return Triple(0, null, null)
        val sorted = cycles.sortedByDescending { it.onsetDate }
        val lastOnset = sorted.first().onsetDate
        var avgLen = 0

        if (sorted.size >= 2) {
            var totalDiff = 0L
            var count = 0
            for (i in 1 until sorted.size) {
                val diff = sorted[i - 1].onsetDate - sorted[i].onsetDate
                if (diff > 0) { totalDiff += diff; count++ }
            }
            if (count > 0) avgLen = (totalDiff / count / oneDay).toInt()
        }

        val predicted = if (avgLen in 21..35) lastOnset + avgLen * oneDay else null
        return Triple(avgLen, lastOnset, predicted)
    }

    private fun computeWarnings(cycles: List<CycleInfo>, avgLen: Int): String? {
        val warnings = mutableListOf<String>()
        if (cycles.size >= 2 && avgLen < 21) warnings.add("周期偏短(＜21天)，建议咨询医生")
        else if (cycles.size >= 2 && avgLen > 35) warnings.add("周期偏长(＞35天)，建议咨询医生")
        for (c in cycles) {
            if (c.days.size > 7) { warnings.add("经期持续超过7天，建议关注"); break }
        }
        return warnings.joinToString("\n").ifEmpty { null }
    }

    private fun parseTags(raw: String?): Set<String> =
        raw?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()

    class Factory(private val database: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HealthViewModel(database) as T
    }
}
