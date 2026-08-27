package com.example.hesabyar.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hesabyar.data.local.prefs.PreferenceManager
import com.example.hesabyar.data.repository.UserRepository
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
class SettingsViewModel @Inject constructor(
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
            is SettingsContract.Intent.NotificationsChanged -> _state.value = _state.value.copy(isNotificationsEnabled = intent.enabled)
            is SettingsContract.Intent.LanguageChanged -> changeLanguage(intent.languageCode)
            is SettingsContract.Intent.Logout -> logout()
        }
    }

    private fun loadSettings() {
        val currentLocale = AppCompatDelegate.getApplicationLocales()[0]?.language ?: "en"
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val userId = preferenceManager.getLoggedInUserId()
                val user = userRepository.getUserById(userId)
                _state.value = _state.value.copy(
                    userName = user?.name ?: "Guest",
                    userEmail = user?.email ?: "",
                    currentLanguage = currentLocale,
                    themeMode = preferenceManager.getThemeMode(),
                    isLoading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(SettingsContract.Effect.ShowError("Failed to load settings: ${e.localizedMessage}"))
            }
        }
    }

    private fun changeTheme(mode: String) {
        try {
            preferenceManager.setThemeMode(mode)
            _state.value = _state.value.copy(themeMode = mode)
        } catch (e: Exception) {
            viewModelScope.launch { _effect.emit(SettingsContract.Effect.ShowError("Failed to update theme")) }
        }
    }

    private fun changeLanguage(languageCode: String) {
        try {
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(languageCode)
            AppCompatDelegate.setApplicationLocales(appLocale)
            _state.value = _state.value.copy(currentLanguage = languageCode)
        } catch (e: Exception) {
            viewModelScope.launch { _effect.emit(SettingsContract.Effect.ShowError("Failed to change language")) }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            try {
                preferenceManager.logout()
                _effect.emit(SettingsContract.Effect.NavigateToLogin)
            } catch (e: Exception) {
                _effect.emit(SettingsContract.Effect.ShowError("Logout failed: ${e.localizedMessage}"))
            }
        }
    }
}
