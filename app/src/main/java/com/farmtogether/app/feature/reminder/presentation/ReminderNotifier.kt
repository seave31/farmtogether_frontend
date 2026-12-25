package com.farmtogether.app.feature.reminder.presentation

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.farmtogether.app.R
import com.farmtogether.app.core.ui.theme.FieldGreen
import com.farmtogether.app.core.util.LanguageManager
import com.farmtogether.app.feature.reminder.domain.model.Reminder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Shows all reminders of a day in one notification, which replaces the one of the day before. */
@Singleton
class ReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
)
{
    private val manager = NotificationManagerCompat.from(context)

    @SuppressLint("MissingPermission") // Without the permission, notifications aren't enabled
    fun show(reminders: List<Reminder>)
    {
        if(reminders.isEmpty()) return cancel()
        if(! manager.areNotificationsEnabled()) return

        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(LanguageManager.getString("Care and harvest reminders", "ការរំលឹកការថែទាំ និងប្រមូលផល"))
                .build()
        )
        val content = reminderText(reminders)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setColor(FieldGreen.toArgb())
            .setContentTitle(content.title)
            .setContentText(content.text)
            .setContentIntent(openApp())
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
        if(content.lines.isNotEmpty())
        {
            builder.setStyle(NotificationCompat.InboxStyle().also { style -> content.lines.forEach(style::addLine) })
        }
        manager.notify(NOTIFICATION_ID, builder.build())
    }

    fun cancel() = manager.cancel(NOTIFICATION_ID)

    /** Like tapping the app's icon: continues where the user was, or starts on Home. */
    private fun openApp(): PendingIntent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }

    private companion object
    {
        const val CHANNEL_ID = "reminders"
        const val NOTIFICATION_ID = 7001
    }
}
