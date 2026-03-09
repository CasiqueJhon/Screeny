package com.tmdb.app

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import com.tmdb.app.util.OneSignalHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TMDBApplication : Application() {

    @Inject
    lateinit var notificationRepository: com.tmdb.app.data.repository.NotificationRepository

    override fun onCreate() {
        super.onCreate()
        OneSignalHelper.initialize(this)
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                return@addOnCompleteListener
            }
            val token = task.result
            notificationRepository.saveFCMToken(token)
        }
    }
}
