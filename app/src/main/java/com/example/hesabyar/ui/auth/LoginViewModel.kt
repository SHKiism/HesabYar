package com.example.hesabyar.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hesabyar.R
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
class LoginViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userRepository: UserRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(LoginContract.State())
    val state: StateFlow<LoginContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<LoginContract.Effect>()
    val effect: SharedFlow<LoginContract.Effect> = _effect.asSharedFlow()

    fun handleIntent(intent: LoginContract.Intent) {
        when (intent) {
            is LoginContract.Intent.EmailChanged -> {
                _state.value = _state.value.copy(email = intent.email, emailError = null, error = null)
            }
            is LoginContract.Intent.PasswordChanged -> {
                _state.value = _state.value.copy(password = intent.password, error = null)
            }
            is LoginContract.Intent.TogglePasswordVisibility -> {
                _state.value = _state.value.copy(isPasswordVisible = !_state.value.isPasswordVisible)
            }
            is LoginContract.Intent.LoginClicked -> login()
        }
    }

    private fun login() {
        val email = _state.value.email.trim()
        val password = _state.value.password.trim()

        if (email.isBlank() || password.isBlank()) {
            viewModelScope.launch {
                _effect.emit(LoginContract.Effect.ShowError(context.getString(R.string.msg_fill_all_fields)))
            }
            return
        }

        if (!ValidationUtils.isValidEmail(email)) {
            _state.value = _state.value.copy(emailError = "Invalid email address")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val user = userRepository.login(email, password)
                _state.value = _state.value.copy(isLoading = false)

                if (user != null) {
                    preferenceManager.setLoggedInUserId(user.id)
                    _effect.emit(LoginContract.Effect.NavigateToDashboard)
                } else {
                    _effect.emit(LoginContract.Effect.ShowError(context.getString(R.string.msg_invalid_credentials)))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(LoginContract.Effect.ShowError(e.message ?: context.getString(R.string.msg_invalid_credentials)))
            }
        }
    }
}
