package com.example.hesabyar.ui.settings

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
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
class SettingsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val userRepository: UserRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsContract.State())
    val state: StateFlow<SettingsContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<SettingsContract.Effect>()
    val effect: SharedFlow<SettingsContract.Effect> = _effect.asSharedFlow()

    init {
        handleIntent(SettingsContract.Intent.LoadSettings)
    }

    fun handleIntent(intent: SettingsContract.Intent) {
        when (intent) {
            is SettingsContract.Intent.LoadSettings -> loadSettings()
            is SettingsContract.Intent.ThemeChanged -> changeTheme(intent.mode)
            is SettingsContract.Intent.LanguageChanged -> changeLanguage(intent.languageCode)
            is SettingsContract.Intent.PasswordChangeRequested -> changePassword(
                intent.currentPass,
                intent.newPass,
                intent.confirmPass
            )
            is SettingsContract.Intent.Logout -> logout()
        }
    }

    private fun loadSettings() {
        val locales = AppCompatDelegate.getApplicationLocales()
        val currentLocale = if (!locales.isEmpty) locales[0]?.language ?: "fa" else "fa"
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val userId = preferenceManager.getLoggedInUserId()
                if (userId != -1L) {
                    userRepository.getUserByIdFlow(userId).collect { user ->
                        _state.value = _state.value.copy(
                            userName = user?.name ?: "",
                            userEmail = user?.email ?: "",
                            currentLanguage = currentLocale,
                            themeMode = preferenceManager.getThemeMode(),
                            isLoading = false
                        )
                    }
                } else {
                    _state.value = _state.value.copy(
                        currentLanguage = currentLocale,
                        themeMode = preferenceManager.getThemeMode(),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(SettingsContract.Effect.ShowError("${context.getString(R.string.msg_failed_load_settings)}: ${e.localizedMessage ?: ""}"))
            }
        }
    }

    private fun changeTheme(mode: String) {
        try {
            preferenceManager.setThemeMode(mode)
            _state.value = _state.value.copy(themeMode = mode)

            val nightMode = when (mode) {
                "light" -> AppCompatDelegate.MODE_NIGHT_NO
                "dark" -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(nightMode)
        } catch (e: Exception) {
            viewModelScope.launch { _effect.emit(SettingsContract.Effect.ShowError(context.getString(R.string.msg_failed_update_theme))) }
        }
    }

    private fun changeLanguage(languageCode: String) {
        try {
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(languageCode)
            AppCompatDelegate.setApplicationLocales(appLocale)
            _state.value = _state.value.copy(currentLanguage = languageCode)
        } catch (e: Exception) {
            viewModelScope.launch { _effect.emit(SettingsContract.Effect.ShowError(context.getString(R.string.msg_failed_change_language))) }
        }
    }

    private fun changePassword(currentPass: String, newPass: String, confirmPass: String) {
        val current = currentPass.trim()
        val newP = newPass.trim()
        val confirmP = confirmPass.trim()

        if (current.isBlank() || newP.isBlank() || confirmP.isBlank()) {
            viewModelScope.launch {
                _effect.emit(SettingsContract.Effect.ShowError(context.getString(R.string.msg_fill_all_fields)))
            }
            return
        }

        if (newP != confirmP) {
            viewModelScope.launch {
                _effect.emit(SettingsContract.Effect.ShowError(context.getString(R.string.msg_passwords_do_not_match)))
            }
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val userId = preferenceManager.getLoggedInUserId()
                val user = userRepository.getUserById(userId)
                if (user != null) {
                    if (user.password != current) {
                        _state.value = _state.value.copy(isLoading = false)
                        _effect.emit(SettingsContract.Effect.ShowError(context.getString(R.string.msg_current_password_incorrect)))
                        return@launch
                    }
                    val updatedUser = user.copy(password = newP)
                    userRepository.updateUser(updatedUser)
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.emit(SettingsContract.Effect.ShowMessage(context.getString(R.string.msg_password_changed_success)))
                } else {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.emit(SettingsContract.Effect.ShowError("User not found"))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(SettingsContract.Effect.ShowError(e.localizedMessage ?: "Error changing password"))
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            try {
                preferenceManager.logout()
                _effect.emit(SettingsContract.Effect.NavigateToLogin)
            } catch (e: Exception) {
                _effect.emit(SettingsContract.Effect.ShowError("${context.getString(R.string.msg_logout_failed)}: ${e.localizedMessage ?: ""}"))
            }
        }
    }
}
