package com.tmdb.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.tmdb.app.util.OneSignalHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)
    private val FCM_TOKEN_KEY = "fcm_token"
    private val NOTIFICATIONS_ENABLED_KEY = "notifications_enabled"

    fun saveFCMToken(token: String) {
        prefs.edit {
            putString(FCM_TOKEN_KEY, token)
        }
    }

    fun getFCMToken(): String? {
        return prefs.getString(FCM_TOKEN_KEY, null)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit {
            putBoolean(NOTIFICATIONS_ENABLED_KEY, enabled)
        }
        OneSignalHelper.setNotificationEnabled(enabled)
    }

    fun areNotificationsEnabled(): Boolean {
        return OneSignalHelper.isNotificationEnabled()
    }
}
