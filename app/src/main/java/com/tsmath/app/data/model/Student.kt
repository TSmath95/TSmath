package com.tsmath.app.data.model

/**
 * 관리자가 학생에게 부여할 수 있는 반 목록 (MemberManagement에서 선택)
 */
val ASSIGNABLE_CLASS_NAMES: List<String> = listOf(
    "중1", "중2", "중3", "고1", "고2", "고3", "수능대비반", "확통반"
)

/**
 * 1단계: 학원 재원생 기본 모델
 */
data class Student(
    val id: String,
    val name: String,
    val grade: Int,           // 학년 (1~12 등)
    val school: String = "",  // 소속 학교
    val phone: String = "",
    val parentName: String = "",
    val parentPhone: String = "",
    val memo: String = "",
    val assignedClasses: List<String> = emptyList(),  // 관리자 부여 반 (중1, 고2 등)
    val parentIds: List<String> = emptyList()         // 학부모 User ID 목록 — 양방향 연결용
)
