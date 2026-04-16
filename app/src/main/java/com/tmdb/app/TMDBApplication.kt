package com.tmdb.app

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import com.tmdb.app.util.OneSignalHelper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class TMDBApplication : Application() {

    @Inject
    lateinit var notificationRepository: com.tmdb.app.data.repository.NotificationRepository
    @Inject
    lateinit var guestSessionRepository: com.tmdb.app.data.repository.GuestSessionRepository

    private val applicationScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Default
    )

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
        applicationScope.launch {
            guestSessionRepository.getOrCreateGuestSession()
        }
    }
}
