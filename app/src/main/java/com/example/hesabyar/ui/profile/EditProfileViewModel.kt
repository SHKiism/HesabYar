package com.example.hesabyar.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hesabyar.R
import com.example.hesabyar.data.local.prefs.PreferenceManager
import com.example.hesabyar.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val preferenceManager: PreferenceManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(EditProfileContract.State())
    val state: StateFlow<EditProfileContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<EditProfileContract.Effect>()
    val effect: SharedFlow<EditProfileContract.Effect> = _effect.asSharedFlow()

    init {
        handleIntent(EditProfileContract.Intent.LoadProfile)
    }

    fun handleIntent(intent: EditProfileContract.Intent) {
        when (intent) {
            is EditProfileContract.Intent.LoadProfile -> loadProfile()
            is EditProfileContract.Intent.NameChanged -> _state.value = _state.value.copy(name = intent.name)
            is EditProfileContract.Intent.EmailChanged -> _state.value = _state.value.copy(email = intent.email)
            is EditProfileContract.Intent.PasswordChanged -> _state.value = _state.value.copy(password = intent.password)
            is EditProfileContract.Intent.ConfirmPasswordChanged -> _state.value = _state.value.copy(confirmPassword = intent.confirmPassword)
            is EditProfileContract.Intent.TogglePasswordVisibility -> _state.value = _state.value.copy(isPasswordVisible = !_state.value.isPasswordVisible)
            is EditProfileContract.Intent.ToggleConfirmPasswordVisibility -> _state.value = _state.value.copy(isConfirmPasswordVisible = !_state.value.isConfirmPasswordVisible)
            is EditProfileContract.Intent.SaveClicked -> saveProfile()
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val userId = preferenceManager.getLoggedInUserId()
                if (userId != -1L) {
                    val user = userRepository.getUserById(userId)
                    if (user != null) {
                        _state.value = _state.value.copy(
                            name = user.name,
                            email = user.email,
                            isLoading = false
                        )
                    } else {
                        _state.value = _state.value.copy(isLoading = false)
                    }
                } else {
                    _state.value = _state.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(EditProfileContract.Effect.ShowError(e.localizedMessage ?: "Error loading profile"))
            }
        }
    }

    private fun saveProfile() {
        val name = _state.value.name.trim()
        val email = _state.value.email.trim()
        val password = _state.value.password.trim()
        val confirmPassword = _state.value.confirmPassword.trim()

        if (name.isBlank() || email.isBlank()) {
            viewModelScope.launch {
                _effect.emit(EditProfileContract.Effect.ShowError(context.getString(R.string.msg_fill_all_fields)))
            }
            return
        }

        if (password.isNotEmpty() && password != confirmPassword) {
            viewModelScope.launch {
                _effect.emit(EditProfileContract.Effect.ShowError(context.getString(R.string.msg_passwords_do_not_match)))
            }
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val userId = preferenceManager.getLoggedInUserId()
                val currentUser = userRepository.getUserById(userId)
                if (currentUser != null) {
                    val updatedUser = currentUser.copy(
                        name = name,
                        email = email,
                        password = if (password.isNotEmpty()) password else currentUser.password
                    )
                    userRepository.updateUser(updatedUser)
                    _state.value = _state.value.copy(isLoading = false, isSaved = true)
                    _effect.emit(EditProfileContract.Effect.ShowMessage(context.getString(R.string.msg_profile_updated)))
                    _effect.emit(EditProfileContract.Effect.NavigateBack)
                } else {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.emit(EditProfileContract.Effect.ShowError("User not found"))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(EditProfileContract.Effect.ShowError(e.localizedMessage ?: "Failed to save profile"))
            }
        }
    }
}
