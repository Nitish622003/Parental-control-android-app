package com.example.myapplication

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val _isEmailVerified = MutableStateFlow(auth.currentUser?.isEmailVerified ?: false)
    val isEmailVerified: StateFlow<Boolean> = _isEmailVerified

    init {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            _authState.value = AuthState.Success(currentUser.email ?: "Unknown user")
            _isEmailVerified.value = currentUser.isEmailVerified
        }
    }

    fun signInWithEmail(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) return

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, pass).await()
                val user = result.user
                _isEmailVerified.value = user?.isEmailVerified ?: false
                _authState.value = AuthState.Success(user?.email ?: "Unknown user")
            } catch (e: Exception) {
                // If sign-in fails, try creating the account
                try {
                    val result = auth.createUserWithEmailAndPassword(email, pass).await()
                    val user = result.user
                    // Automatically trigger email verification on fresh account registration
                    try {
                        user?.sendEmailVerification()?.await()
                    } catch (_: Exception) { }
                    _isEmailVerified.value = user?.isEmailVerified ?: false
                    _authState.value = AuthState.Success(user?.email ?: "Unknown user")
                } catch (createException: Exception) {
                    _authState.value = AuthState.Error(createException.message ?: "Authentication failed")
                }
            }
        }
    }

    fun sendEmailVerification(onComplete: (Boolean, String?) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val user = auth.currentUser
                if (user != null) {
                    user.sendEmailVerification().await()
                    onComplete(true, null)
                } else {
                    onComplete(false, "No authenticated user found.")
                }
            } catch (e: Exception) {
                onComplete(false, e.localizedMessage ?: "Failed to send verification email.")
            }
        }
    }

    fun reloadVerificationStatus(onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val user = auth.currentUser
                user?.reload()?.await()
                val verified = auth.currentUser?.isEmailVerified ?: false
                _isEmailVerified.value = verified
                onComplete(verified)
            } catch (_: Exception) {
                onComplete(_isEmailVerified.value)
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _isEmailVerified.value = false
        _authState.value = AuthState.Idle
    }

    // Google Sign-In using Credential Manager
    fun signInWithGoogle(context: Context, webClientId: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val credentialManager = CredentialManager.create(context)

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleIdTokenCredential.idToken
                    val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                    val authResult = auth.signInWithCredential(authCredential).await()
                    val user = authResult.user
                    _isEmailVerified.value = user?.isEmailVerified ?: true
                    _authState.value = AuthState.Success(user?.email ?: "Unknown user")
                } else {
                    _authState.value = AuthState.Error("Unexpected credential type")
                }
            } catch (_: NoCredentialException) {
                _authState.value = AuthState.Error("No Google account credentials found on this device")
            } catch (e: GetCredentialException) {
                _authState.value = AuthState.Error("Google Sign-In failed: ${e.message}")
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Firebase Auth failed: ${e.message}")
            }
        }
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val email: String) : AuthState()
    data class Error(val message: String) : AuthState()
}
