package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tsmath.app.data.model.HomeworkAssignment
import org.json.JSONArray
import org.json.JSONObject

/**
 * 숙제 목록 영구 저장 (앱 재시작 후에도 유지)
 */
class HomeworkStorage(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<HomeworkAssignment> = runCatching {
        val json = prefs.getString(KEY_LIST, null) ?: return@runCatching emptyList()
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val ids = obj.optJSONArray(KEY_TARGET_IDS)?.let { a ->
                List(a.length()) { j -> a.getString(j) }
            } ?: emptyList()
            HomeworkAssignment(
                id = obj.getString(KEY_ID),
                title = obj.getString(KEY_TITLE),
                content = obj.optString(KEY_CONTENT, ""),
                problemNumbers = obj.optString(KEY_PROBLEM_NUMBERS, ""),
                dueDateMillis = obj.optLong(KEY_DUE, 0L),
                targetStudentIds = ids,
                createdAtMillis = obj.optLong(KEY_CREATED, 0L)
            )
        }
    }.getOrElse { emptyList() }

    fun save(list: List<HomeworkAssignment>) {
        val arr = JSONArray()
        list.forEach { hw ->
            arr.put(JSONObject().apply {
                put(KEY_ID, hw.id)
                put(KEY_TITLE, hw.title)
                put(KEY_CONTENT, hw.content)
                put(KEY_PROBLEM_NUMBERS, hw.problemNumbers)
                put(KEY_DUE, hw.dueDateMillis)
                put(KEY_CREATED, hw.createdAtMillis)
                put(KEY_TARGET_IDS, JSONArray(hw.targetStudentIds))
            })
        }
        prefs.edit().putString(KEY_LIST, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tsmath_prefs"
        private const val KEY_LIST = "homework_list"
        private const val KEY_ID = "id"
        private const val KEY_TITLE = "title"
        private const val KEY_CONTENT = "content"
        private const val KEY_PROBLEM_NUMBERS = "problemNumbers"
        private const val KEY_DUE = "dueDateMillis"
        private const val KEY_CREATED = "createdAtMillis"
        private const val KEY_TARGET_IDS = "targetStudentIds"
    }
}
