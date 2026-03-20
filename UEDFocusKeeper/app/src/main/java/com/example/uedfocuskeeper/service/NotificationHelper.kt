package com.example.uedfocuskeeper.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.uedfocuskeeper.MainActivity
import com.example.uedfocuskeeper.R

class NotificationHelper(private val context: Context) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_ID = "timer_channel"
        const val NOTIFICATION_ID = 1
        const val COMPLETE_NOTIFICATION_ID = 2 // ID riêng cho thông báo hoàn thành
    }

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "UED Focus Timer",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo đếm ngược và hoàn thành phiên học"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    // Tạo PendingIntent để mở app khi nhấn vào thông báo
    private fun getMainActivityPendingIntent(requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            // Đưa app từ chạy ngầm lên trước thay vì tạo Activity mới
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        return PendingIntent.getActivity(context, requestCode, intent, flags)
    }

    fun buildNotification(contentText: String): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("UED Focus Keeper")
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true) // Không cho phép gạt tay xóa khi đang đếm ngược
            .setOnlyAlertOnce(true) // Không phát âm thanh liên tục mỗi giây
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(getMainActivityPendingIntent(NOTIFICATION_ID)) // Mở app khi nhấn
            .build()
    }

    fun updateNotification(contentText: String) {
        notificationManager.notify(NOTIFICATION_ID, buildNotification(contentText))
    }

    // Hiện thông báo khi hết giờ
    fun showCompletionNotification(courseName: String) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Chúc mừng!")
            .setContentText("Bạn đã hoàn thành phiên học: $courseName")
            // PRIORITY_HIGH để thông báo "nổ" (heads-up) lên trên cùng màn hình
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true) // Nhấn vào là tự mất thông báo
            .setDefaults(NotificationCompat.DEFAULT_ALL) // Bật rung và âm thanh mặc định
            .setContentIntent(getMainActivityPendingIntent(COMPLETE_NOTIFICATION_ID)) // Mở app khi nhấn
            .build()

        notificationManager.notify(COMPLETE_NOTIFICATION_ID, builder)
    }
}