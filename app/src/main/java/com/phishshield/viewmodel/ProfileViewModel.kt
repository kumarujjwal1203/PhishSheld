package com.phishshield.viewmodel

import androidx.lifecycle.ViewModel
import com.phishshield.data.repository.AuthRepository

/**
 * ViewModel for Profile screen: show email and logout.
 */
class ProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUserEmail: String?
        get() = authRepository.currentUser?.email

    fun logout() {
        authRepository.logout()
    }
}
