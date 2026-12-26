package com.takipanaliz.app.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.takipanaliz.app.MainActivity
import com.takipanaliz.app.R
import com.takipanaliz.app.data.LocalStore
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val DAILY_WORK_NAME = "takip_analiz_daily_reminder"
    private const val REFRESH_WORK_NAME = "takip_analiz_refresh_reminder"
    const val CHANNEL_ID = "takip_analiz_reminders"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Hatırlatıcılar",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Günlük güvenli çıkarma ve veri yenileme hatırlatmaları"
        }
        manager.createNotificationChannel(channel)
    }

    fun updateDailyReminder(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(DAILY_WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(12, TimeUnit.HOURS)
            .build()
        wm.enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun updateRefreshReminder(context: Context, intervalDays: Int) {
        val wm = WorkManager.getInstance(context)
        if (intervalDays <= 0) {
            wm.cancelUniqueWork(REFRESH_WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<RefreshReminderWorker>(
            intervalDays.toLong(),
            TimeUnit.DAYS
        )
            .setInitialDelay(intervalDays.toLong(), TimeUnit.DAYS)
            .build()
        wm.enqueueUniquePeriodicWork(
            REFRESH_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}

internal fun showReminderNotification(
    context: Context,
    notificationId: Int,
    title: String,
    body: String
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return
    }

    ReminderScheduler.ensureChannel(context)
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_reminder)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()

    NotificationManagerCompat.from(context).notify(notificationId, notification)
}

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val data = LocalStore(applicationContext).load()
        val snap = data.snapshot ?: return Result.success()
        if (!data.settings.dailyReminderEnabled) return Result.success()

        val pendingCount = snap.nonFollowers.count {
            it.username !in data.whitelist && it.username !in data.markedUnfollowed
        }
        val remainingToday = (data.settings.dailyLimit - data.dailyCount).coerceAtLeast(0)

        if (pendingCount > 0 && remainingToday > 0) {
            val batch = minOf(pendingCount, remainingToday)
            showReminderNotification(
                context = applicationContext,
                notificationId = 1001,
                title = "Günlük kontrol zamanı",
                body = "Bugünkü güvenli kotanda $batch kişi var. Toplam $pendingCount bekleyen hesap bulunuyor."
            )
        }
        return Result.success()
    }
}

class RefreshReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val data = LocalStore(applicationContext).load()
        if (data.settings.refreshReminderDays <= 0) return Result.success()

        showReminderNotification(
            context = applicationContext,
            notificationId = 1002,
            title = "Yeni Instagram verisi indir",
            body = "Sonradan takipten çıkanları görmek için Meta Hesaplar Merkezi'nden güncel JSON/ZIP dosyanı içe aktarabilirsin."
        )
        return Result.success()
    }
}
