package com.tmdb.app.util

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.tmdb.app.R

object GoogleSignInHelper {
    fun getGoogleSignInClient(context: Context): GoogleSignInClient {
        val webClientId = context.getString(R.string.default_web_client_id)
        val gso = if (webClientId != "YOUR_WEB_CLIENT_ID_HERE" && webClientId.isNotEmpty()) {
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build()
        } else {
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build()
        }
        return GoogleSignIn.getClient(context, gso)
    }

    fun signOut(context: Context) {
        getGoogleSignInClient(context).signOut()
    }

    fun getSignInIntent(context: Context, forceAccountSelection: Boolean = true): android.content.Intent {
        val client = getGoogleSignInClient(context)
        if (forceAccountSelection) {
            client.signOut()
        }
        return client.signInIntent
    }

    fun getSignInResultFromIntent(data: android.content.Intent?): GoogleSignInAccount? {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            task.getResult(ApiException::class.java)
        } catch (e: ApiException) {
            null
        }
    }
}
