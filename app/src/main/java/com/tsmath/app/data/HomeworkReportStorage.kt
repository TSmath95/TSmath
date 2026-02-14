package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tsmath.app.data.model.HomeworkReport
import org.json.JSONArray
import org.json.JSONObject

class HomeworkReportStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<HomeworkReport> = runCatching {
        val json = prefs.getString(KEY_LIST, null) ?: return@runCatching emptyList()
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            HomeworkReport(
                id = obj.getString(KEY_ID),
                homeworkId = obj.getString(KEY_HW_ID),
                studentId = obj.getString(KEY_STUDENT_ID),
                imageUri = obj.optString(KEY_IMAGE, ""),
                timeSpentMinutes = obj.optInt(KEY_TIME, 0),
                correctCount = obj.optInt(KEY_CORRECT, 0),
                totalCount = obj.optInt(KEY_TOTAL, 0),
                wrongNumbers = obj.optString(KEY_WRONG, ""),
                practiceNumbers = obj.optString(KEY_PRACTICE, ""),
                createdAtMillis = obj.optLong(KEY_CREATED, 0L),
                isPublic = obj.optBoolean(KEY_PUBLIC, true)
            )
        }
    }.getOrElse { emptyList() }

    fun save(list: List<HomeworkReport>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put(KEY_ID, r.id)
                put(KEY_HW_ID, r.homeworkId)
                put(KEY_STUDENT_ID, r.studentId)
                put(KEY_IMAGE, r.imageUri)
                put(KEY_TIME, r.timeSpentMinutes)
                put(KEY_CORRECT, r.correctCount)
                put(KEY_TOTAL, r.totalCount)
                put(KEY_WRONG, r.wrongNumbers)
                put(KEY_PRACTICE, r.practiceNumbers)
                put(KEY_CREATED, r.createdAtMillis)
                put(KEY_PUBLIC, r.isPublic)
            })
        }
        prefs.edit().putString(KEY_LIST, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tsmath_prefs"
        private const val KEY_LIST = "homework_report_list"
        private const val KEY_ID = "id"
        private const val KEY_HW_ID = "homeworkId"
        private const val KEY_STUDENT_ID = "studentId"
        private const val KEY_IMAGE = "imageUri"
        private const val KEY_TIME = "timeSpentMinutes"
        private const val KEY_CORRECT = "correctCount"
        private const val KEY_TOTAL = "totalCount"
        private const val KEY_WRONG = "wrongNumbers"
        private const val KEY_PRACTICE = "practiceNumbers"
        private const val KEY_CREATED = "createdAtMillis"
        private const val KEY_PUBLIC = "isPublic"
    }
}
