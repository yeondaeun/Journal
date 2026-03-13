package com.journal.app.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.journal.app.MainActivity
import com.journal.app.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.Calendar

@HiltWorker
class NotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "journal_notification_work"
        const val KEY_HOUR = "notification_hour"
        const val KEY_MINUTE = "notification_minute"
        const val CHANNEL_ID = "journal_notification_channel"
        const val NOTIFICATION_ID = 1001

        val NOTIFICATION_MESSAGES = listOf(
            "오늘 하루는 어떠셨나요? 소중한 순간을 기록해 보세요 📝",
            "오늘의 감정을 일기로 남겨볼까요? ✨",
            "하루의 끝, 오늘을 돌아보는 시간 🌙",
            "오늘 특별했던 순간이 있나요? 기록해 보세요 💭",
            "일기 쓰는 습관이 당신의 삶을 더 풍요롭게 만들어요 🌱"
        )
    }

    override suspend fun doWork(): Result {
        val hour = inputData.getInt(KEY_HOUR, 21)
        val minute = inputData.getInt(KEY_MINUTE, 0)

        // 현재 시간이 설정된 알림 시간과 같을 때만 알림 발송
        val now = Calendar.getInstance()
        if (now.get(Calendar.HOUR_OF_DAY) == hour && now.get(Calendar.MINUTE) == minute) {
            sendNotification()
        }

        return Result.success()
    }

    private fun sendNotification() {
        createNotificationChannel()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = NOTIFICATION_MESSAGES.random()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("오늘의 일기")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "일기 알림",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "매일 일기 작성을 위한 알림"
        }
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}
