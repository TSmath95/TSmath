package com.tsmath.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

/** Firebase Auth로 생성된 계정 정보 (역할은 Firestore에서 결정) */
data class FirebaseAuthUser(
    val uid: String,
    val email: String,
    val displayName: String
)

/**
 * Firebase Auth 기반 인증.
 * - 로그인: 이메일/비밀번호 (역할은 Firestore primary admin·users로 판별)
 * - 회원가입: 학생/학부모만 가능 (관리자 생성 원천 차단)
 */
class FirebaseAuthRepository {

    private val auth = FirebaseAuth.getInstance()

    val currentFirebaseUser: FirebaseUser?
        get() = auth.currentUser

    /** 로그인 — 이메일/비밀번호. 역할(Admin/Student/Parent)은 AppViewModel에서 Firestore로 판별 */
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseAuthUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val fbUser = result.user ?: throw IllegalStateException("로그인에 실패했습니다.")
        FirebaseAuthUser(
            uid = fbUser.uid,
            email = fbUser.email ?: email,
            displayName = fbUser.displayName ?: fbUser.email?.substringBefore("@") ?: ""
        )
    }

    /** 학생/학부모 회원가입 — 관리자(Admin) 생성은 절대 불가 */
    suspend fun createUserWithEmail(email: String, password: String, name: String): Result<FirebaseAuthUser> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val fbUser = result.user ?: throw IllegalStateException("회원가입에 실패했습니다.")
        fbUser.updateProfile(
            com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(name.ifBlank { email.substringBefore("@") })
                .build()
        ).await()
        FirebaseAuthUser(
            uid = fbUser.uid,
            email = fbUser.email ?: email,
            displayName = name.ifBlank { fbUser.email?.substringBefore("@") ?: "" }
        )
    }

    fun signOut() {
        auth.signOut()
    }
}
