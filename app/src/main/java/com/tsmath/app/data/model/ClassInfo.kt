package com.tsmath.app.data.model

/**
 * 수업 반 — 다중 요일 선택 가능 (dayOfWeeks), 요일별 개별 시간 설정 가능
 * dayTimeMap: Map<요일(Int), Pair<시작시간, 종료시간>>
 */
data class ClassInfo(
    val id: String,
    val name: String,
    val subject: String = "",
    val dayOfWeek: Int = 0,
    val dayOfWeeks: List<Int> = emptyList(),
    val startTime: String = "",
    val endTime: String = "",
    val dayTimeMap: Map<Int, Pair<String, String>> = emptyMap(), // 요일별 개별 시간
    val studentIds: List<String> = emptyList()
) {
    fun effectiveDays(): List<Int> = if (dayOfWeeks.isNotEmpty()) dayOfWeeks else listOf(dayOfWeek)
    
    /** 요일별 시간만 반환. startTime/endTime(일반 시간)은 UI 표시 시 무시. */
    fun getTimeForDay(day: Int): Pair<String, String> {
        return dayTimeMap[day] ?: Pair("", "")
    }
}
