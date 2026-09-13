package com.example.hesabyar.ui.profile

class EditProfileContract {
    sealed class Intent {
        object LoadProfile : Intent()
        data class NameChanged(val name: String) : Intent()
        data class EmailChanged(val email: String) : Intent()
        data class PasswordChanged(val password: String) : Intent()
        data class ConfirmPasswordChanged(val confirmPassword: String) : Intent()
        object TogglePasswordVisibility : Intent()
        object ToggleConfirmPasswordVisibility : Intent()
        object SaveClicked : Intent()
    }

    data class State(
        val name: String = "",
        val email: String = "",
        val password: String = "",
        val confirmPassword: String = "",
        val isPasswordVisible: Boolean = false,
        val isConfirmPasswordVisible: Boolean = false,
        val isLoading: Boolean = false,
        val isSaved: Boolean = false
    )

    sealed class Effect {
        object NavigateBack : Effect()
        data class ShowError(val message: String) : Effect()
        data class ShowMessage(val message: String) : Effect()
    }
}
