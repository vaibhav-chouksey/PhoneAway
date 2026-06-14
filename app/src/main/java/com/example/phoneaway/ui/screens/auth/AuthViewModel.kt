package com.example.phoneaway.ui.screens.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneaway.data.auth.AuthRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean    = false,
    val isSignedIn: Boolean   = false,
    val isAnonymous: Boolean  = true,
    val errorMessage: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUserFlow.collect { user ->
                _uiState.value = _uiState.value.copy(
                    isSignedIn  = user != null,
                    isAnonymous = user?.isAnonymous ?: true,
                )
            }
        }
        // If not signed in, immediately sign in anonymously so the app works offline
        if (!authRepository.isSignedIn) {
            signInAnonymously()
        }
    }

    fun signInAnonymously() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            authRepository.signInAnonymously()
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading    = false,
                        errorMessage = "Anonymous sign-in failed: ${e.message}",
                    )
                }
                .onSuccess { user ->
                    authRepository.bootstrapUserProfile(user)
                    _uiState.value = _uiState.value.copy(
                        isLoading  = false,
                        isSignedIn = true,
                        isAnonymous = true,
                    )
                }
        }
    }

    /**
     * Initiates Google Sign-In using the Credential Manager API.
     * The [context] must be an Activity context to display the system dialog.
     *
     * IMPORTANT: Replace "YOUR_WEB_CLIENT_ID" with the OAuth client ID from
     * Firebase Console → Project Settings → General → Web client ID.
     */
    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(WEB_CLIENT_ID)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context, request)
                val googleIdToken = GoogleIdTokenCredential
                    .createFrom(result.credential.data)
                    .idToken

                authRepository.signInWithGoogle(googleIdToken)
                    .onFailure { e ->
                        _uiState.value = _uiState.value.copy(
                            isLoading    = false,
                            errorMessage = "Google sign-in failed: ${e.message}",
                        )
                    }
                    .onSuccess { user ->
                        authRepository.bootstrapUserProfile(user)
                        _uiState.value = _uiState.value.copy(
                            isLoading   = false,
                            isSignedIn  = true,
                            isAnonymous = false,
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading    = false,
                    errorMessage = "Google sign-in cancelled or failed.",
                )
            }
        }
    }

    fun signInWithEmail(email: String, password: String, isSignUp: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = if (isSignUp) {
                authRepository.createAccountWithEmail(email, password)
            } else {
                authRepository.signInWithEmail(email, password)
            }
            result.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading    = false,
                    errorMessage = e.message ?: "Sign-in failed",
                )
            }.onSuccess { user ->
                authRepository.bootstrapUserProfile(user)
                _uiState.value = _uiState.value.copy(
                    isLoading   = false,
                    isSignedIn  = true,
                    isAnonymous = false,
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun signOutUser() {
        authRepository.signOut()
        // Re-sign in anonymously so app remains functional
        signInAnonymously()
    }

    companion object {
        /**
         * Replace this with your Firebase project's Web Client ID.
         * Found at: Firebase Console → Project Settings → General → Your Apps → Web client ID
         */
        const val WEB_CLIENT_ID = "YOUR_FIREBASE_WEB_CLIENT_ID_HERE"
    }
}
