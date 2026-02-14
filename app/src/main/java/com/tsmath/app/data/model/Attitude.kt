package com.tsmath.app.data.model

/**
 * 오늘의 태도 — 관리자가 학생별로 기록 (학부모에게 공개)
 */
enum class AttitudeRating { Good, Normal, Bad }

data class AttitudeRecord(
    val studentId: String,
    val dateKey: String, // yyyy-MM-dd
    val rating: AttitudeRating,
    val memo: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
