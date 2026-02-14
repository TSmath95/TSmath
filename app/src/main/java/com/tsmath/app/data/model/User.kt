package com.tsmath.app.data.model

/**
 * 회원 등급 (4단계)
 */
enum class UserRole {
    Admin,    // 관리자
    Teacher,  // 선생님
    Student,  // 학생
    Parent    // 학부모
}

/**
 * 앱 회원 — ID/비밀번호 로그인, 관리자 승인 후 사용 가능 (Pending 상태)
 * 학부모는 linkedStudentIds에 연결된 자녀만 조회 가능.
 * 가입 시 입력: 학생은 school/grade, 학부모는 signupChildrenNames(쉼표 구분).
 */
data class User(
    val id: String,
    val loginId: String,
    val password: String,
    val name: String,
    val role: UserRole,
    val pending: Boolean = true,
    val isApproved: Boolean = false,
    val suspended: Boolean = false,
    val linkedStudentIds: List<String> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis(),
    val signupSchool: String = "",
    val signupGrade: Int = 0,
    val signupChildrenNames: String = "",
    val adminId: String? = null,  // Firestore: 소속 학원(관리자 ID). Student/Parent 데이터 복구용
    val fcmToken: String = ""     // FCM 기기 토큰 — 푸시 알림 수신 대상 식별
)
