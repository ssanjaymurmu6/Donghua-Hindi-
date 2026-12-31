package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "GoogleGmailVerify"

data class VerifiedGoogleIdentity(
    val uid: String,
    val email: String,
    val displayName: String
)

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Launches interactive Google Sign-In via Jetpack Credential Manager using a single
 * GetSignInWithGoogleOption per request, then exchanges the Google ID token with Firebase Auth
 * to verify the user's real Gmail address.
 */
fun launchGoogleGmailVerification(
    context: Context,
    scope: CoroutineScope,
    onVerified: (VerifiedGoogleIdentity) -> Unit,
    onError: (String) -> Unit,
    onCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onError("Unable to open Google Sign-In from this view.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onError("Google Sign-In configuration missing. Please rebuild after Firebase setup.")
        return
    }
    val credentialManager = CredentialManager.create(context)
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(googleIdToken, null))
                    .await()
                val user = authResult.user
                val email = user?.email?.trim()?.lowercase().orEmpty()
                if (user == null || email.isBlank()) {
                    onError("Google did not return a verified email address.")
                    return@launch
                }
                val fallbackName = email.substringBefore("@").ifBlank { "Member" }
                onVerified(
                    VerifiedGoogleIdentity(
                        uid = user.uid,
                        email = email,
                        displayName = user.displayName?.trim()?.take(32)?.ifBlank { fallbackName } ?: fallbackName
                    )
                )
            } else {
                onError("Unexpected credential returned by Google Sign-In.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Gmail verification failed", e)
            onError(e.localizedMessage ?: "Google verification failed. Please try again.")
        }
    }
}

fun signOutGoogleSession(
    context: Context,
    scope: CoroutineScope,
    onComplete: () -> Unit = {}
) {
    val credentialManager = CredentialManager.create(context)
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onComplete()
            }
        }
    }
}
