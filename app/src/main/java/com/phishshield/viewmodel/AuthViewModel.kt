package com.phishshield.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phishshield.data.repository.AuthRepository
import com.phishshield.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<Unit>?>(null)
    val loginState: StateFlow<Resource<Unit>?> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<Unit>?>(null)
    val registerState: StateFlow<Resource<Unit>?> = _registerState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow<Resource<Unit>?>(null)
    val forgotPasswordState: StateFlow<Resource<Unit>?> = _forgotPasswordState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading
            when (val result = authRepository.login(email, password)) {
                is Resource.Success -> _loginState.value = Resource.Success(Unit)
                is Resource.Error -> _loginState.value = Resource.Error(result.message)
                is Resource.Loading -> { /* already set */ }
            }
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _registerState.value = Resource.Loading
            when (val result = authRepository.register(email, password)) {
                is Resource.Success -> _registerState.value = Resource.Success(Unit)
                is Resource.Error -> _registerState.value = Resource.Error(result.message)
                is Resource.Loading -> { /* already set */ }
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _forgotPasswordState.value = Resource.Loading
            when (val result = authRepository.forgotPassword(email)) {
                is Resource.Success -> _forgotPasswordState.value = Resource.Success(Unit)
                is Resource.Error -> _forgotPasswordState.value = Resource.Error(result.message)
                is Resource.Loading -> { /* already set */ }
            }
        }
    }

    fun clearLoginState() { _loginState.value = null }
    fun clearRegisterState() { _registerState.value = null }
    fun clearForgotPasswordState() { _forgotPasswordState.value = null }

    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()
    fun logout() = authRepository.logout()
}
