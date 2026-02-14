package com.tsmath.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.util.Log
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.tsmath.app.data.FcmTokenService
import com.tsmath.app.data.FirestoreRepository
import com.tsmath.app.data.UserStorage
import kotlinx.coroutines.runBlocking

private const val TAG = "TSmathFCM"

/**
 * FCM 푸시 알림 수신.
 * Cloud Functions가 전송한 알림을 수신 대상 기기에서 표시.
 * onNewToken 시 Firestore에 토큰 저장.
 */
class TSmathMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: "TSmath 알림"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        Log.d(TAG, "onMessageReceived title=$title body=$body")
        showNotification(title, body)
    }

    override fun onNewToken(token: String) {
        Log.d("TsmathFCM", "수신된 토큰: $token (길이: ${token.length})")
        Log.d("TsmathFCM", "🎉 [검문소 철거 완료]")
        val userId = UserStorage(this).loadCurrentUserId() ?: return
        val adminId = UserStorage(this).loadCurrentAdminId() ?: userId
        runBlocking {
            try {
                FirestoreRepository().updateFcmToken(userId, adminId, token)
                Log.d(TAG, "onNewToken fcmToken Firestore 저장 성공 userId=$userId")
            } catch (e: Exception) {
                Log.e(TAG, "onNewToken fcmToken 저장 실패", e)
            }
        }
    }

    private fun showNotification(title: String, body: String) {
        val channelId = "tsmath_fcm"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "TSmath 알림",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        try {
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), builder.build())
        } catch (_: SecurityException) { }
    }
}
