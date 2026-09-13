package com.example.hesabyar.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hesabyar.data.local.prefs.PreferenceManager
import com.example.hesabyar.data.repository.UserRepository
import com.example.hesabyar.util.JalaliCalendarHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileContract.State())
    val state: StateFlow<ProfileContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ProfileContract.Effect>()
    val effect: SharedFlow<ProfileContract.Effect> = _effect.asSharedFlow()

    init {
        handleIntent(ProfileContract.Intent.LoadProfile)
    }

    fun handleIntent(intent: ProfileContract.Intent) {
        when (intent) {
            is ProfileContract.Intent.LoadProfile -> loadProfile()
            is ProfileContract.Intent.Logout -> logout()
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val userId = preferenceManager.getLoggedInUserId()
                if (userId != -1L) {
                    userRepository.getUserByIdFlow(userId).collect { user ->
                        if (user != null) {
                            val creationTime = if (user.createdAt > 0L) user.createdAt else System.currentTimeMillis()
                            val memberSinceJalali = JalaliCalendarHelper.fromGregorian(creationTime).formatFull()
                            _state.value = _state.value.copy(
                                userName = user.name,
                                userEmail = user.email,
                                memberSince = memberSinceJalali,
                                isLoading = false
                            )
                        } else {
                            _state.value = _state.value.copy(isLoading = false)
                        }
                    }
                } else {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.emit(ProfileContract.Effect.ShowError("No active session found"))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(ProfileContract.Effect.ShowError("Failed to load profile: ${e.localizedMessage}"))
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            try {
                preferenceManager.logout()
                _effect.emit(ProfileContract.Effect.NavigateToLogin)
            } catch (e: Exception) {
                _effect.emit(ProfileContract.Effect.ShowError("Logout failed: ${e.localizedMessage}"))
            }
        }
    }
}
