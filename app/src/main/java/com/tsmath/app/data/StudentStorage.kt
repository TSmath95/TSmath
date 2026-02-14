package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tsmath.app.data.model.Student
import org.json.JSONArray
import org.json.JSONObject

/**
 * 학생 목록 영구 저장 (앱 재시작 후에도 유지)
 */
class StudentStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<Student> = runCatching {
        val json = prefs.getString(KEY_LIST, null) ?: return@runCatching emptyList()
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val classesArr = obj.optJSONArray(KEY_ASSIGNED_CLASSES)
            val assignedClasses = if (classesArr != null) {
                (0 until classesArr.length()).map { j -> classesArr.getString(j) }
            } else emptyList()
            Student(
                id = obj.getString(KEY_ID),
                name = obj.getString(KEY_NAME),
                grade = obj.getInt(KEY_GRADE),
                school = obj.optString(KEY_SCHOOL, ""),
                phone = obj.optString(KEY_PHONE, ""),
                parentName = obj.optString(KEY_PARENT_NAME, ""),
                parentPhone = obj.optString(KEY_PARENT_PHONE, ""),
                memo = obj.optString(KEY_MEMO, ""),
                assignedClasses = assignedClasses
            )
        }
    }.getOrElse { emptyList() }

    fun save(list: List<Student>) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put(KEY_ID, s.id)
                put(KEY_NAME, s.name)
                put(KEY_GRADE, s.grade)
                put(KEY_SCHOOL, s.school)
                put(KEY_PHONE, s.phone)
                put(KEY_PARENT_NAME, s.parentName)
                put(KEY_PARENT_PHONE, s.parentPhone)
                put(KEY_MEMO, s.memo)
                put(KEY_ASSIGNED_CLASSES, org.json.JSONArray(s.assignedClasses))
            })
        }
        prefs.edit().putString(KEY_LIST, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tsmath_prefs"
        private const val KEY_LIST = "student_list"
        private const val KEY_ID = "id"
        private const val KEY_NAME = "name"
        private const val KEY_GRADE = "grade"
        private const val KEY_SCHOOL = "school"
        private const val KEY_PHONE = "phone"
        private const val KEY_PARENT_NAME = "parentName"
        private const val KEY_PARENT_PHONE = "parentPhone"
        private const val KEY_MEMO = "memo"
        private const val KEY_ASSIGNED_CLASSES = "assignedClasses"
    }
}
