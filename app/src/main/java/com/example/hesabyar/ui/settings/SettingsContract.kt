package com.example.hesabyar.ui.settings

class SettingsContract {
    sealed class Intent {
        object LoadSettings : Intent()
        data class ThemeChanged(val mode: String) : Intent()
        data class LanguageChanged(val languageCode: String) : Intent()
        data class PasswordChangeRequested(
            val currentPass: String,
            val newPass: String,
            val confirmPass: String
        ) : Intent()
        object Logout : Intent()
    }

    data class State(
        val userName: String = "",
        val userEmail: String = "",
        val themeMode: String = "system",
        val currentLanguage: String = "fa",
        val isLoading: Boolean = false
    )

    sealed class Effect {
        object NavigateToLogin : Effect()
        data class ShowError(val message: String) : Effect()
        data class ShowMessage(val message: String) : Effect()
    }
}
