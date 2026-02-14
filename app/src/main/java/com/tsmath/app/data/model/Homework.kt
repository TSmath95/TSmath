package com.tsmath.app.data.model

/**
 * 2단계: 숙제 부여 모델 (퀘스트)
 */
data class HomeworkAssignment(
    val id: String,
    val title: String,
    val content: String = "",           // 숙제 내용 (예: 교재 페이지, 문항)
    val problemNumbers: String = "",    // 한글 추출용: "1, 2, 15, 20" 형태
    val dueDateMillis: Long = 0L,
    val targetStudentIds: List<String> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis()
)
