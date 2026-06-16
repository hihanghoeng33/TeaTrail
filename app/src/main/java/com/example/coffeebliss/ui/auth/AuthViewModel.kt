package com.example.coffeebliss.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.example.coffeebliss.TeaTrailApplication
import com.example.coffeebliss.data.model.Session
import com.example.coffeebliss.data.model.UserRole
import com.example.coffeebliss.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthFormState(
    val isLoading: Boolean = false,
    val error: String? = null
)

/** Activity-scoped: owns the current session and all auth actions. */
class AuthViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _session = MutableStateFlow<Session?>(null)
    val session = _session.asStateFlow()

    private val _form = MutableStateFlow(AuthFormState())
    val form = _form.asStateFlow()

    fun clearError() {
        _form.value = _form.value.copy(error = null)
    }

    fun loginMember(email: String, password: String) {
        if (!validate(email, password)) return
        viewModelScope.launch {
            _form.value = AuthFormState(isLoading = true)
            val member = auth.loginMember(email, password)
            if (member == null) {
                _form.value = AuthFormState(error = "Invalid email or password.")
            } else {
                _form.value = AuthFormState()
                _session.value = Session(UserRole.MEMBER, member.id)
            }
        }
    }

    fun loginAdmin(email: String, password: String) {
        if (!validate(email, password)) return
        viewModelScope.launch {
            _form.value = AuthFormState(isLoading = true)
            val ok = auth.loginAdmin(email, password)
            if (!ok) {
                _form.value = AuthFormState(error = "Invalid admin credentials.")
            } else {
                _form.value = AuthFormState()
                _session.value = Session(UserRole.ADMIN)
            }
        }
    }

    fun register(name: String, email: String, phone: String, password: String) {
        when {
            name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank() ->
                { _form.value = AuthFormState(error = "All fields are required."); return }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                { _form.value = AuthFormState(error = "Please enter a valid email."); return }
            password.length < 6 ->
                { _form.value = AuthFormState(error = "Password must be at least 6 characters."); return }
        }
        viewModelScope.launch {
            _form.value = AuthFormState(isLoading = true)
            val result = auth.registerMember(name, email, phone, password)
            result.fold(
                onSuccess = { newId ->
                    _form.value = AuthFormState()
                    _session.value = Session(UserRole.MEMBER, newId) // auto sign-in
                },
                onFailure = { _form.value = AuthFormState(error = it.message ?: "Registration failed.") }
            )
        }
    }

    fun logout() {
        _session.value = null
        _form.value = AuthFormState()
    }

    private fun validate(email: String, password: String): Boolean {
        if (email.isBlank() || password.isBlank()) {
            _form.value = AuthFormState(error = "Please fill in both fields.")
            return false
        }
        return true
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TeaTrailApplication
                AuthViewModel(app.container.authRepository)
            }
        }
    }
}
