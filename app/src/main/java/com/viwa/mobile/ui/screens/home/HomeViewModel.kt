package com.viwa.mobile.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.entity.AnniversaryEntity
import com.viwa.mobile.data.local.entity.MoodRecordEntity
import com.viwa.mobile.data.local.entity.TodoEntity
import com.viwa.mobile.data.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class HomeUiState(
    val daysTogether: Int = 0,
    val anniversaryTitle: String = "",
    val anniversaryDate: String = "",
    val todayMood: String? = null,
    val activeTodos: List<TodoEntity> = emptyList()
)

class HomeViewModel(database: AppDatabase) : ViewModel() {

    private val repository = HomeRepository(database)
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeAnniversary()
        observeMood()
        observeTodos()
    }

    private fun observeAnniversary() {
        viewModelScope.launch {
            repository.getEarliestAnniversary().collect { anniversary ->
                _uiState.value = _uiState.value.copy(
                    daysTogether = anniversary?.let { daysSince(it.date) } ?: 0,
                    anniversaryTitle = anniversary?.title ?: "",
                    anniversaryDate = anniversary?.let { formatDate(it.date) } ?: ""
                )
            }
        }
    }

    private fun observeMood() {
        viewModelScope.launch {
            val today = getTodayTimestamp()
            repository.getTodayMood(today).collect { record ->
                _uiState.value = _uiState.value.copy(todayMood = record?.moodType)
            }
        }
    }

    private fun observeTodos() {
        viewModelScope.launch {
            repository.getActiveTodos(3).collect { todos ->
                _uiState.value = _uiState.value.copy(activeTodos = todos)
            }
        }
    }

    fun saveMood(moodType: String) {
        viewModelScope.launch {
            repository.saveMood(moodType, getTodayTimestamp())
        }
    }

    private fun daysSince(timestamp: Long): Int {
        val then = Calendar.getInstance().apply { timeInMillis = timestamp }
        val now = Calendar.getInstance()
        val diff = now.timeInMillis - then.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diff).toInt()
    }

    private fun formatDate(timestamp: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}-${cal.get(Calendar.DAY_OF_MONTH)}"
    }

    private fun getTodayTimestamp(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    class Factory(private val database: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(database) as T
        }
    }
}
