package com.tsmath.app.data.model

/**
 * 공지사항 / 입시 정보 배너
 */
data class Notice(
    val id: String,
    val title: String,
    val body: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
