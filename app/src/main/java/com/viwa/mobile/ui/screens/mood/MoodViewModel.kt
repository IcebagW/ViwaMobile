package com.viwa.mobile.ui.screens.mood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.entity.MoodRecordEntity
import com.viwa.mobile.data.repository.HealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class MoodUiState(
    val selectedDate: Long = System.currentTimeMillis(),
    val currentMood: String? = null,
    val history: List<MoodRecordEntity> = emptyList(),
    val moodColors: Map<String, Long> = emptyMap(),
    val note: String = "",
    val isEditing: Boolean = false
)

class MoodViewModel(database: AppDatabase) : ViewModel() {

    private val repository = HealthRepository(database)
    private val _uiState = MutableStateFlow(MoodUiState())
    val uiState: StateFlow<MoodUiState> = _uiState.asStateFlow()

    init {
        loadTodayAndHistory()
    }

    private fun loadTodayAndHistory() {
        viewModelScope.launch {
            val today = normalizeDate(System.currentTimeMillis())
            val mood = repository.getMoodByDate(today)
            _uiState.value = _uiState.value.copy(currentMood = mood?.moodType)

            repository.getMoodRecords().collect { records ->
                val colors = calculateColors(records)
                _uiState.value = _uiState.value.copy(
                    history = records,
                    moodColors = colors,
                    currentMood = records.find {
                        normalizeDate(it.date) == today
                    }?.moodType ?: _uiState.value.currentMood
                )
            }
        }
    }

    private fun calculateColors(records: List<MoodRecordEntity>): Map<String, Long> {
        val moodColorBase = mapOf(
            "😊" to 0xFFFF8BA7L, "🥰" to 0xFFFF6B8AL, "😌" to 0xFFFFC6D0L,
            "😢" to 0xFFB8C0FFL, "😤" to 0xFFFFB347L, "😴" to 0xFFD8C4E8L
        )
        return moodColorBase
    }

    fun selectDate(date: Long) {
        val day = normalizeDate(date)
        _uiState.value = _uiState.value.copy(selectedDate = day)
        viewModelScope.launch {
            val mood = repository.getMoodByDate(day)
            _uiState.value = _uiState.value.copy(
                isEditing = true,
                currentMood = mood?.moodType,
                note = mood?.note ?: ""
            )
        }
    }

    fun setMood(moodType: String) {
        _uiState.value = _uiState.value.copy(currentMood = moodType)
    }

    fun updateNote(note: String) {
        _uiState.value = _uiState.value.copy(note = note)
    }

    fun saveMood() {
        viewModelScope.launch {
            val s = _uiState.value
            val mood = s.currentMood ?: return@launch
            repository.saveMood(mood, s.selectedDate, s.note.ifBlank { null })
            _uiState.value = s.copy(isEditing = false, note = "")
            loadTodayAndHistory()
        }
    }

    fun cancelEditing() {
        _uiState.value = _uiState.value.copy(isEditing = false, note = "")
    }

    private fun normalizeDate(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    class Factory(private val database: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MoodViewModel(database) as T
        }
    }
}
