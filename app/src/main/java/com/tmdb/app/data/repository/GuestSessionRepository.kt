package com.tmdb.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.tmdb.app.data.remote.TMDBApi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GuestSessionRepository @Inject constructor(
    private val api: TMDBApi,
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("guest_session_prefs", Context.MODE_PRIVATE)
    private val GUEST_SESSION_ID_KEY = "guest_session_id"
    private val GUEST_SESSION_EXPIRES_KEY = "guest_session_expires_at"

    private val _guestSessionId = MutableStateFlow<String?>(null)
    val guestSessionId: StateFlow<String?> = _guestSessionId.asStateFlow()

    init {
        val savedSessionId = prefs.getString(GUEST_SESSION_ID_KEY, null)
        val expiresAt = prefs.getString(GUEST_SESSION_EXPIRES_KEY, null)
        
        if (savedSessionId != null && expiresAt != null) {
            if (isSessionValid(expiresAt)) {
                _guestSessionId.value = savedSessionId
            } else {
                prefs.edit().remove(GUEST_SESSION_ID_KEY).remove(GUEST_SESSION_EXPIRES_KEY).apply()
            }
        }
    }

    suspend fun getOrCreateGuestSession(): String? {
        val currentSessionId = _guestSessionId.value
        if (currentSessionId != null) {
            val expiresAt = prefs.getString(GUEST_SESSION_EXPIRES_KEY, null)
            if (expiresAt != null && isSessionValid(expiresAt)) {
                return currentSessionId
            }
        }

        return try {
            val response = api.createGuestSession()
            if (response.success) {
                prefs.edit().apply {
                    putString(GUEST_SESSION_ID_KEY, response.guestSessionId)
                    putString(GUEST_SESSION_EXPIRES_KEY, response.expiresAt)
                    apply()
                }
                _guestSessionId.value = response.guestSessionId
                response.guestSessionId
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun isSessionValid(expiresAt: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val expiresDate = sdf.parse(expiresAt)
            expiresDate != null && expiresDate.after(Date())
        } catch (e: Exception) {
            false
        }
    }

    fun clearSession() {
        prefs.edit().remove(GUEST_SESSION_ID_KEY).remove(GUEST_SESSION_EXPIRES_KEY).apply()
        _guestSessionId.value = null
    }
}
