package com.tmdb.app.util

import android.content.Context
import com.onesignal.OneSignal
import com.onesignal.debug.LogLevel

object OneSignalHelper {
    private const val ONESIGNAL_APP_ID = "YOUR_ONESIGNAL_APP_ID_HERE"
    
    fun initialize(context: Context) {
        OneSignal.Debug.logLevel = LogLevel.DEBUG
        OneSignal.initWithContext(context, ONESIGNAL_APP_ID)
        OneSignal.User.pushSubscription.optIn()
    }
    
    fun setUserId(userId: String) {
        OneSignal.login(userId)
    }
    
    fun logout() {
        OneSignal.logout()
    }
    
    fun setTags(tags: Map<String, String>) {
        OneSignal.User.addTags(tags)
    }
    
    fun removeTag(key: String) {
        OneSignal.User.removeTag(key)
    }
    
    fun setNotificationEnabled(enabled: Boolean) {
        OneSignal.User.pushSubscription.optIn()
        if (!enabled) {
            OneSignal.User.pushSubscription.optOut()
        }
    }
    
    fun isNotificationEnabled(): Boolean {
        return OneSignal.User.pushSubscription.optedIn
    }
}
