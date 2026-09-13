package com.example.hesabyar.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hesabyar.R
import com.example.hesabyar.data.local.entity.User
import com.example.hesabyar.data.local.prefs.PreferenceManager
import com.example.hesabyar.data.repository.UserRepository
import com.example.hesabyar.util.ValidationUtils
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
class SignUpViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val userRepository: UserRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(SignUpContract.State())
    val state: StateFlow<SignUpContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<SignUpContract.Effect>()
    val effect: SharedFlow<SignUpContract.Effect> = _effect.asSharedFlow()

    fun handleIntent(intent: SignUpContract.Intent) {
        when (intent) {
            is SignUpContract.Intent.NameChanged -> _state.value = _state.value.copy(name = intent.name)
            is SignUpContract.Intent.EmailChanged -> _state.value = _state.value.copy(email = intent.email, emailError = null)
            is SignUpContract.Intent.PasswordChanged -> _state.value = _state.value.copy(password = intent.password)
            is SignUpContract.Intent.ConfirmPasswordChanged -> _state.value = _state.value.copy(confirmPassword = intent.confirmPassword)
            is SignUpContract.Intent.TogglePasswordVisibility -> _state.value = _state.value.copy(isPasswordVisible = !_state.value.isPasswordVisible)
            is SignUpContract.Intent.ToggleConfirmPasswordVisibility -> _state.value = _state.value.copy(isConfirmPasswordVisible = !_state.value.isConfirmPasswordVisible)
            is SignUpContract.Intent.SignUpClicked -> signUp()
        }
    }

    private fun signUp() {
        val name = _state.value.name.trim()
        val email = _state.value.email.trim()
        val password = _state.value.password.trim()
        val confirmPassword = _state.value.confirmPassword.trim()

        if (name.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            viewModelScope.launch { _effect.emit(SignUpContract.Effect.ShowError(context.getString(R.string.msg_fill_all_fields))) }
            return
        }

        if (!ValidationUtils.isValidEmail(email)) {
            _state.value = _state.value.copy(emailError = "Invalid email address")
            return
        }

        if (password != confirmPassword) {
            viewModelScope.launch { _effect.emit(SignUpContract.Effect.ShowError(context.getString(R.string.msg_passwords_do_not_match))) }
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val existingUser = userRepository.getUserByEmail(email)
                if (existingUser != null) {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.emit(SignUpContract.Effect.ShowError(context.getString(R.string.msg_user_exists)))
                } else {
                    val newUser = User(name = name, email = email, password = password)
                    val userId = userRepository.insertUser(newUser)
                    preferenceManager.setLoggedInUserId(userId)
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.emit(SignUpContract.Effect.NavigateToDashboard)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(SignUpContract.Effect.ShowError("${context.getString(R.string.msg_registration_failed)}: ${e.message ?: ""}"))
            }
        }
    }
}
