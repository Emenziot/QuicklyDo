package com.emenziot.quickdo

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

suspend fun signInWithGoogle(context: Context) {
    val option = GetSignInWithGoogleOption.Builder(
        context.getString(R.string.default_web_client_id)
    ).build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(option)
        .build()

    val credential = CredentialManager.create(context)
        .getCredential(context, request)
        .credential

    check(
        credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) { "Unexpected credential type" }

    val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
    val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
    FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).await()
}