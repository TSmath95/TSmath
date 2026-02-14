package com.tsmath.app.data

import android.content.Context
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

private const val TAG = "FcmTokenService"
/** 길이 체크 없음 (검문소 철거) */

/** FirebaseInstanceId 미사용, 오직 FirebaseMessaging.getInstance().token 만 사용 */
private fun messaging() = FirebaseMessaging.getInstance()

/** FCM 토큰 관련 내부 저장소 SharedPreferences 파일명 (GMS) */
private val FCM_PREF_NAMES = listOf(
    "com.google.android.gms.appid",
    "com.google.android.gms.appid-no-backup",
)

/**
 * FCM 토큰 수집 및 Firestore 저장.
 * FirebaseInstanceId 미사용, FirebaseMessaging.getInstance().token 만 사용.
 * 길이 체크 없음 (검문소 철거 완료).
 */
object FcmTokenService {

    /** 토큰 반환 (캐시 사용) */
    suspend fun getToken(): String? = runCatching {
        val fm = messaging()
        fm.isAutoInitEnabled = true
        fm.token.await()
    }.getOrNull()?.takeIf { it.isNotBlank() }

    /** Legacy(가짜) 토큰 삭제 후 V1(진짜) 토큰 재획득 */
    suspend fun getTokenForceRefresh(context: Context): String? = runCatching {
        val fm = messaging()
        fm.isAutoInitEnabled = true
        fm.deleteToken().await()
        clearFcmTokenPrefs(context)
        delay(3000L)
        fm.token.await()
    }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun clearFcmTokenPrefs(context: Context) {
        val appContext = context.applicationContext
        FCM_PREF_NAMES.forEach { name ->
            runCatching {
                appContext.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().apply()
                Log.d(TAG, "FCM prefs 삭제: $name")
            }.onFailure { e -> Log.w(TAG, "FCM prefs 삭제 실패 $name", e) }
        }
    }

    /** Firestore 저장. 최대 3회 재시도, 시도 간 3초 간격 */
    suspend fun saveTokenToFirestore(
        userId: String,
        adminId: String,
        firestore: FirestoreRepository,
        context: Context
    ) {
        var attempt = 0
        val maxAttempts = 3
        while (attempt < maxAttempts) {
            attempt++
            val token = getToken()
            if (token != null) {
                Log.d("TsmathFCM", "수신된 토큰: $token (길이: ${token.length})")
                Log.d("TsmathFCM", "🎉 [검문소 철거 완료]")
                runCatching {
                    firestore.updateFcmToken(userId, adminId, token)
                    Log.d(TAG, "fcmToken 저장 성공 userId=$userId 길이=${token.length}")
                }.onFailure { e -> Log.e(TAG, "fcmToken 저장 실패 userId=$userId", e) }
                return
            }
            Log.w(TAG, "토큰 미준비, 재시도 $attempt/$maxAttempts (3초 대기)")
            delay(3000L)
        }
        Log.e(TAG, "기기 캐시 문제로 V1 토큰 획득 실패 userId=$userId")
    }
}
