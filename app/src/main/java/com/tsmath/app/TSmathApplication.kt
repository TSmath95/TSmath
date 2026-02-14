package com.tsmath.app

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging

/** Sender ID 738407024409 — Application.onCreate에서 직접 Firebase 초기화 및 토큰 강제 갱신 */
class TSmathApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Log.d("TsmathFCM", "초기화 시작")
        initFirebaseWithSenderId()
        Log.d("TsmathFCM", "초기화 완료")
        // FirebaseApp.initializeApp 직후에만 토큰 요청
        fetchAndValidateToken()
    }

    private fun initFirebaseWithSenderId() {
        val builder = FirebaseOptions.Builder()
        builder
            .setProjectId("tsmath-7d85a")
            .setApplicationId("1:738407024409:android:6df27bc0047395a7706788")
            .setApiKey("AIzaSyCGHtswE2HWmcGZoUDb0JLueaxsSqdecz8")
            .setStorageBucket("tsmath-7d85a.firebasestorage.app")
            .setGcmSenderId("738407024409")
        val options = builder.build()
        Log.d("TsmathFCM", "FirebaseOptions 데이터: SenderID=${options.gcmSenderId}")
        try {
            FirebaseApp.initializeApp(this, options)
        } catch (_: IllegalStateException) {
            Log.w("TsmathFCM", "Firebase 이미 초기화됨")
        }
    }

    private fun fetchAndValidateToken() {
        fetchTokenWithRetry(FirebaseMessaging.getInstance(), attempt = 1, maxAttempts = 3)
    }

    private fun fetchTokenWithRetry(fm: FirebaseMessaging, attempt: Int, maxAttempts: Int = 3) {
        fm.isAutoInitEnabled = true
        fm.token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                val ex = task.exception
                Log.e("TsmathFCM", "토큰 획득 실패 attempt=$attempt/$maxAttempts", ex)
                Log.e("TsmathFCM", "에러 원인: ${ex?.javaClass?.simpleName} - ${ex?.message}")
                ex?.cause?.let { Log.e("TsmathFCM", "에러 원인(cause): ${it.message}", it) }
                return@addOnCompleteListener
            }
            val token = task.result ?: ""
            Log.d("TsmathFCM", "수신된 토큰: $token (길이: ${token.length})")
            Log.d("TsmathFCM", "🎉 [검문소 철거 완료]")
            if (token.isNotBlank()) return@addOnCompleteListener
            if (attempt >= maxAttempts) {
                Log.e("TsmathFCM", "기기 캐시 문제로 V1 토큰 획득 실패 (최대 ${maxAttempts} 시도)")
                return@addOnCompleteListener
            }
            Log.w("TsmathFCM", "토큰 ${token.length}자=Legacy, deleteToken 후 3초 뒤 재요청 ($attempt/$maxAttempts)")
            fm.deleteToken().addOnCompleteListener { delTask ->
                if (delTask.isSuccessful) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        fetchTokenWithRetry(fm, attempt + 1, maxAttempts)
                    }, 3000L)
                } else {
                    Log.e("TsmathFCM", "deleteToken 실패", delTask.exception)
                }
            }
        }
    }
}
