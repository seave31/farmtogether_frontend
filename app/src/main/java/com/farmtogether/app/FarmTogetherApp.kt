package com.farmtogether.app

import android.app.Application
import com.farmtogether.app.core.util.LanguageManager
import com.onesignal.OneSignal
import com.onesignal.debug.LogLevel
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class FarmTogetherApp: Application()
{
    override fun onCreate()
    {
        super.onCreate()
        LanguageManager.init(this)

        // Enable verbose logging to debug issues (remove in production)
        OneSignal.Debug.logLevel = LogLevel.VERBOSE
        OneSignal.initWithContext(this, "6c5842df-e6b7-45e0-b7e6-2c7d674f5197")

        // Prompt for push permission. fallbackToSettings = false does not send the user to system settings.
        CoroutineScope(Dispatchers.IO).launch {
            OneSignal.Notifications.requestPermission(true)
        }
    }
}
