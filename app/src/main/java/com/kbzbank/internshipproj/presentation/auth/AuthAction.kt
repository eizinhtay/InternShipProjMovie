package com.kbzbank.internshipproj.presentation.auth

sealed interface AuthAction {
    data class NameChanged(val value: String) : AuthAction
    data class EmailChanged(val value: String) : AuthAction
    data class PasswordChanged(val value: String) : AuthAction
    data class ModeSelected(val mode: AuthMode) : AuthAction
    data object Submit : AuthAction
    data object Logout : AuthAction
}
