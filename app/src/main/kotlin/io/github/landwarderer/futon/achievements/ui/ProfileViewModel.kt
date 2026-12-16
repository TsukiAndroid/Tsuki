package io.github.landwarderer.futon.achievements.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.achievements.data.ProfileStore
import io.github.landwarderer.futon.achievements.domain.AchievementSnapshot
import io.github.landwarderer.futon.achievements.domain.AchievementsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ProfileState(
    val name: String,
    val avatar: Bitmap?,
    val snapshot: AchievementSnapshot,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: AchievementsRepository,
    private val profileStore: ProfileStore,
) : ViewModel() {

    private val _state = MutableStateFlow<ProfileState?>(null)
    val state: StateFlow<ProfileState?> = _state

    private val _errors = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val errors: SharedFlow<Int> = _errors.asSharedFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            runCatching { load() }
                .onSuccess { _state.value = it }
                .onFailure { _errors.tryEmit(R.string.profile_loading_error) }
        }
    }

    fun setName(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            profileStore.displayName = name
            runCatching { load() }.onSuccess { _state.value = it }
        }
    }

    fun setAvatar(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!profileStore.saveAvatar(uri)) {
                _errors.tryEmit(R.string.profile_photo_error)
                return@launch
            }
            runCatching { load() }.onSuccess { _state.value = it }
        }
    }

    private suspend fun load(): ProfileState = withContext(Dispatchers.IO) {
        ProfileState(
            name = profileStore.displayName,
            avatar = profileStore.loadAvatar(),
            snapshot = repository.snapshot(),
        )
    }
}
