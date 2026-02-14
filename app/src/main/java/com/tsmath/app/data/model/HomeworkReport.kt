package com.tsmath.app.data.model

/**
 * 학생 숙제 리포트 — 완료 시 이미지, 소요시간, 맞은/틀린 개수 등
 */
data class HomeworkReport(
    val id: String,
    val homeworkId: String,
    val studentId: String,
    val imageUri: String = "",
    val timeSpentMinutes: Int = 0,
    val correctCount: Int = 0,
    val totalCount: Int = 0,
    val wrongNumbers: String = "",
    val practiceNumbers: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isPublic: Boolean = true
)
