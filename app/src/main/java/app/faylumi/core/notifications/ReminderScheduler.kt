package app.faylumi.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.faylumi.FaylumiApplication
import app.faylumi.MainActivity
import app.faylumi.R
import app.faylumi.data.database.entities.ReminderEntity
import app.faylumi.domain.usecase.FaylumiLogic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

object ReminderNotificationHelper {
    const val CHANNEL_ID = "faylumi_reminders"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_reminders),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_reminders_desc)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun showReminder(context: Context, reminderId: String, title: String, message: String) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            reminderId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message.ifBlank { context.getString(R.string.app_tagline) })
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(reminderId.hashCode(), notification)
        } catch (_: SecurityException) {
            // Permission revoked between check and notify; fail silently without crashing.
        }
    }
}

class ReminderScheduler(private val context: Context) {
    fun schedule(reminder: ReminderEntity) {
        val workName = "reminder_${reminder.id}"
        val wm = WorkManager.getInstance(context)
        if (!reminder.isEnabled) {
            wm.cancelUniqueWork(workName)
            return
        }
        val delayMs = (reminder.triggerAtEpochMs - System.currentTimeMillis()).coerceAtLeast(1_000L)
        val input = Data.Builder()
            .putString(ReminderWorker.KEY_REMINDER_ID, reminder.id)
            .build()
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(input)
            .build()
        wm.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(reminderId: String) {
        WorkManager.getInstance(context).cancelUniqueWork("reminder_$reminderId")
    }

    suspend fun rescheduleAll(reminders: List<ReminderEntity>) {
        reminders.filter { it.isEnabled }.forEach { schedule(it) }
    }
}

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val reminderId = inputData.getString(KEY_REMINDER_ID) ?: return Result.failure()
        val app = applicationContext as? FaylumiApplication ?: return Result.failure()
        val dao = app.container.database.reminderDao()
        val reminder = dao.getById(reminderId) ?: return Result.success()
        if (!reminder.isEnabled) return Result.success()

        ReminderNotificationHelper.showReminder(
            context = applicationContext,
            reminderId = reminder.id,
            title = reminder.title,
            message = reminder.message
        )

        val now = System.currentTimeMillis()
        val nextAt = FaylumiLogic.nextReminderEpochMs(reminder.triggerAtEpochMs, reminder.repeatRule)
        if (nextAt != null) {
            val updated = reminder.copy(triggerAtEpochMs = nextAt, lastFiredAt = now)
            dao.update(updated)
            app.container.reminderScheduler.schedule(updated)
        } else {
            dao.update(reminder.copy(isEnabled = false, lastFiredAt = now))
        }
        return Result.success()
    }

    companion object {
        const val KEY_REMINDER_ID = "reminder_id"
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in setOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_MY_PACKAGE_REPLACED
            )
        ) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? FaylumiApplication
        if (app == null) {
            pendingResult.finish()
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val enabled = app.container.database.reminderDao().getEnabled()
                app.container.reminderScheduler.rescheduleAll(enabled)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
