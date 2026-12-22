package com.zenoscripter.vyora.social

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

/** Web client id of Firebase project vyora-11 (client_type 3 in google-services.json). */
const val VYORA_GOOGLE_WEB_CLIENT_ID =
    "527631727880-j599tdl0vj32nnd8r0no96mp5ds5ell2.apps.googleusercontent.com"

/** Email/password and Google sign-in. Sessions are kept by Firebase Auth. */
object AccountService {
    private val auth = FirebaseAuth.getInstance()
    private val _uid = MutableStateFlow(auth.currentUser?.uid)
    val uid: StateFlow<String?> = _uid

    init {
        auth.addAuthStateListener { _uid.value = it.currentUser?.uid }
    }

    val currentUid: String? get() = auth.currentUser?.uid

    suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
    }

    suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    /** Opens the phone's Google account picker and signs in with the chosen account. */
    suspend fun signInWithGoogle(activity: Activity) {
        // "Sign in with Google" flow: not affected by One Tap being disabled on the phone.
        val option = GetSignInWithGoogleOption.Builder(VYORA_GOOGLE_WEB_CLIENT_ID).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = CredentialManager.create(activity).getCredential(activity, request)
        val idToken = GoogleIdTokenCredential.createFrom(result.credential.data).idToken
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).await()
    }

    fun signOut() = auth.signOut()
}
