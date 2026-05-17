package com.viwa.mobile.ui.screens.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.PreferencesManager
import com.viwa.mobile.data.local.entity.AnniversaryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

data class ProfileUiState(
    val nickname: String = "小可爱",
    val avatarPath: String? = null,
    val anniversaries: List<AnniversaryEntity> = emptyList(),
    val todoCount: Int = 0,
    val moodDays: Int = 0,
    val isEditingNickname: Boolean = false,
    val editNickname: String = "",
    val isEditingAnniversary: Boolean = false,
    val editAnniversaryTitle: String = "",
    val editAnniversaryDate: Long = System.currentTimeMillis()
)

class ProfileViewModel(
    private val database: AppDatabase,
    private val prefsManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
        loadAnniversaries()
        loadStats()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            prefsManager.nickname.collect { name ->
                _uiState.value = _uiState.value.copy(nickname = name)
            }
        }
        viewModelScope.launch {
            prefsManager.avatarPath.collect { path ->
                _uiState.value = _uiState.value.copy(avatarPath = path)
            }
        }
    }

    private fun loadAnniversaries() {
        viewModelScope.launch {
            database.anniversaryDao().getAllAnniversaries().collect { list ->
                _uiState.value = _uiState.value.copy(anniversaries = list)
            }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            val todoCount = database.todoDao().count()
            val moodDays = database.moodRecordDao().getAllRecords().first().size
            _uiState.value = _uiState.value.copy(
                todoCount = todoCount,
                moodDays = moodDays
            )
        }
    }

    // ── Nickname ──
    fun startEditNickname() {
        _uiState.value = _uiState.value.copy(
            isEditingNickname = true,
            editNickname = _uiState.value.nickname
        )
    }

    fun updateEditNickname(name: String) {
        _uiState.value = _uiState.value.copy(editNickname = name)
    }

    fun saveNickname() {
        viewModelScope.launch {
            val name = _uiState.value.editNickname.ifBlank { "小可爱" }
            prefsManager.saveNickname(name)
            _uiState.value = _uiState.value.copy(isEditingNickname = false)
        }
    }

    fun cancelEditNickname() {
        _uiState.value = _uiState.value.copy(isEditingNickname = false)
    }

    // ── Avatar ──
    fun saveAvatar(uri: Uri, localPath: String) {
        viewModelScope.launch {
            prefsManager.saveAvatarPath(localPath)
        }
    }

    // ── Anniversary ──
    fun startEditAnniversary(anniversary: AnniversaryEntity? = null) {
        _uiState.value = _uiState.value.copy(
            isEditingAnniversary = true,
            editAnniversaryTitle = anniversary?.title ?: "",
            editAnniversaryDate = anniversary?.date ?: System.currentTimeMillis()
        )
    }

    fun updateEditAnniversaryTitle(title: String) {
        _uiState.value = _uiState.value.copy(editAnniversaryTitle = title)
    }

    fun updateEditAnniversaryDate(date: Long) {
        _uiState.value = _uiState.value.copy(editAnniversaryDate = date)
    }

    fun saveAnniversary() {
        viewModelScope.launch {
            val s = _uiState.value
            database.anniversaryDao().insert(
                AnniversaryEntity(
                    title = s.editAnniversaryTitle.ifBlank { "在一起的日子" },
                    date = s.editAnniversaryDate
                )
            )
            _uiState.value = s.copy(isEditingAnniversary = false)
        }
    }

    fun cancelEditAnniversary() {
        _uiState.value = _uiState.value.copy(isEditingAnniversary = false)
    }

    fun deleteAnniversary(id: Long) {
        viewModelScope.launch {
            database.anniversaryDao().deleteById(id)
        }
    }

    class Factory(
        private val database: AppDatabase,
        private val prefsManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(database, prefsManager) as T
        }
    }
}
