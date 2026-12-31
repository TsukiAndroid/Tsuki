package io.github.space4414.tsuki.core.parser.bundle

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.PendingIntentCompat
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.main.ui.MainActivity

/**
 * Tells the user when a newer signed parser bundle has actually been activated.
 *
 * The version is recorded only after Android accepts the notification, so a user who has
 * notifications disabled can still be told after enabling them and opening Tsuki again.
 */
internal class ParserUpdateNotificationHelper(
    private val context: Context,
) {
    fun notify(version: Long, revision: String) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        if (preferences.getLong(KEY_LAST_NOTIFIED_VERSION, 0L) >= version) return

        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.parser_updates_channel))
                .setShowBadge(true)
                .build(),
        )

        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendingIntent = PendingIntentCompat.getActivity(
            context, NOTIFICATION_ID, intent, PendingIntent.FLAG_UPDATE_CURRENT, false,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_book_plus)
            .setContentTitle(context.getString(R.string.parser_update_notification_title))
            .setContentText(context.getString(R.string.parser_update_notification_text, revision))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            manager.notify(NOTIFICATION_ID, notification)
            preferences.edit().putLong(KEY_LAST_NOTIFIED_VERSION, version).apply()
        } catch (_: SecurityException) {
            // Notification permission may have been revoked between the check and notify.
        }
    }

    private companion object {
        const val CHANNEL_ID = "parser_updates"
        const val NOTIFICATION_ID = 101
        const val PREFERENCES = "parser_update_notifications"
        const val KEY_LAST_NOTIFIED_VERSION = "last_notified_version"
    }
}
