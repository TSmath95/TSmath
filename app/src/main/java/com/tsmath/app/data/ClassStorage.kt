package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tsmath.app.data.model.ClassInfo
import org.json.JSONArray
import org.json.JSONObject

/**
 * 반 목록 영구 저장 (앱 재시작 후에도 유지)
 */
class ClassStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<ClassInfo> = runCatching {
        val json = prefs.getString(KEY_LIST, null) ?: return@runCatching emptyList()
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val ids = obj.optJSONArray(KEY_STUDENT_IDS)?.let { a ->
                List(a.length()) { j -> a.getString(j) }
            } ?: emptyList()
            val daysArr = obj.optJSONArray(KEY_DAYS)
            val dayOfWeeks = if (daysArr != null) List(daysArr.length()) { i -> daysArr.getInt(i) } else emptyList()
            val dayOfWeek = obj.optInt(KEY_DAY, 0)
            val dayTimeMapObj = obj.optJSONObject(KEY_DAY_TIME_MAP)
            val dayTimeMap = if (dayTimeMapObj != null) {
                dayTimeMapObj.keys().asSequence().associate { dayStr ->
                    val day = dayStr.toIntOrNull() ?: 0
                    val timeObj = dayTimeMapObj.getJSONObject(dayStr)
                    day to Pair(
                        timeObj.optString("start", ""),
                        timeObj.optString("end", "")
                    )
                }
            } else emptyMap()
            ClassInfo(
                id = obj.getString(KEY_ID),
                name = obj.getString(KEY_NAME),
                subject = obj.optString(KEY_SUBJECT, ""),
                dayOfWeek = dayOfWeek,
                dayOfWeeks = if (dayOfWeeks.isNotEmpty()) dayOfWeeks else listOf(dayOfWeek),
                startTime = "",
                endTime = "",
                dayTimeMap = dayTimeMap,
                studentIds = ids
            )
        }
    }.getOrElse { emptyList() }

    fun save(list: List<ClassInfo>) {
        val arr = JSONArray()
        list.forEach { c ->
            val dayTimeMapObj = JSONObject()
            c.dayTimeMap.forEach { (day, times) ->
                dayTimeMapObj.put(day.toString(), JSONObject().apply {
                    put("start", times.first)
                    put("end", times.second)
                })
            }
            arr.put(JSONObject().apply {
                put(KEY_ID, c.id)
                put(KEY_NAME, c.name)
                put(KEY_SUBJECT, c.subject)
                put(KEY_DAY, c.effectiveDays().firstOrNull() ?: 0)
                put(KEY_DAYS, org.json.JSONArray(c.effectiveDays()))
                put(KEY_START, "")
                put(KEY_END, "")
                put(KEY_DAY_TIME_MAP, dayTimeMapObj)
                put(KEY_STUDENT_IDS, JSONArray(c.studentIds))
            })
        }
        prefs.edit().putString(KEY_LIST, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tsmath_prefs"
        private const val KEY_LIST = "class_list"
        private const val KEY_ID = "id"
        private const val KEY_NAME = "name"
        private const val KEY_SUBJECT = "subject"
        private const val KEY_DAY = "dayOfWeek"
        private const val KEY_DAYS = "dayOfWeeks"
        private const val KEY_START = "startTime"
        private const val KEY_END = "endTime"
        private const val KEY_DAY_TIME_MAP = "dayTimeMap"
        private const val KEY_STUDENT_IDS = "studentIds"
    }
}
