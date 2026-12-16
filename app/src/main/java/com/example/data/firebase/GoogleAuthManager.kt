package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

val BOOTSTRAP_ADMIN_EMAILS: Set<String> = setOf(
    "buildolive4@gmail.com",
    "sauravofficial9690@gmail.com"
)

fun FirebaseUser.isVerifiedBootstrapAdmin(): Boolean {
    val mail = email?.lowercase()?.trim() ?: return false
    return isEmailVerified && mail in BOOTSTRAP_ADMIN_EMAILS
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

sealed interface GoogleAuthResult {
    data class Success(val user: FirebaseUser) : GoogleAuthResult
    data object Cancelled : GoogleAuthResult
    data class Error(val message: String) : GoogleAuthResult
}

object GoogleAuthManager {

    suspend fun attemptSilentAutoSignIn(context: Context): GoogleAuthResult {
        val activity = context.findActivity() ?: return GoogleAuthResult.Cancelled
        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            return GoogleAuthResult.Error("Google Sign-In client ID not configured.")
        }
        val credentialManager = CredentialManager.create(activity)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val result = credentialManager.getCredential(activity, request)
            signInWithGoogleCredential(result.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            GoogleAuthResult.Cancelled
        } catch (_: NoCredentialException) {
            GoogleAuthResult.Cancelled
        } catch (_: GetCredentialException) {
            GoogleAuthResult.Cancelled
        } catch (_: Exception) {
            GoogleAuthResult.Cancelled
        }
    }

    suspend fun signInWithGoogleButton(context: Context): GoogleAuthResult {
        val activity = context.findActivity()
            ?: return GoogleAuthResult.Error("Unable to launch sign-in from current screen.")
        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            return GoogleAuthResult.Error("Google Sign-In client ID missing.")
        }

        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return try {
            val result = credentialManager.getCredential(activity, request)
            signInWithGoogleCredential(result.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            GoogleAuthResult.Cancelled
        } catch (_: NoCredentialException) {
            GoogleAuthResult.Error("No Google account found on this device. Please add a Google account in Settings.")
        } catch (e: GetCredentialException) {
            GoogleAuthResult.Error(e.errorMessage?.toString() ?: e.message ?: "Google Sign-In failed.")
        } catch (e: Exception) {
            GoogleAuthResult.Error(e.message ?: "Sign-in failed. Please try again.")
        }
    }

    private suspend fun signInWithGoogleCredential(
        credential: androidx.credentials.Credential
    ): GoogleAuthResult {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).await()
            val user = authResult.user
                ?: return GoogleAuthResult.Error("Firebase sign-in returned no user.")
            return GoogleAuthResult.Success(user)
        }
        return GoogleAuthResult.Error("Unexpected credential type received.")
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            FirebaseAuth.getInstance().signOut()
            runCatching {
                CredentialManager.create(context)
                    .clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }
}
