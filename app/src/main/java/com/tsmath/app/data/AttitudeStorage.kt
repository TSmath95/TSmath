package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tsmath.app.data.model.AttitudeRating
import com.tsmath.app.data.model.AttitudeRecord
import org.json.JSONArray
import org.json.JSONObject

class AttitudeStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<AttitudeRecord> = runCatching {
        val json = prefs.getString(KEY_LIST, null) ?: return@runCatching emptyList()
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            AttitudeRecord(
                studentId = obj.getString(KEY_STUDENT_ID),
                dateKey = obj.getString(KEY_DATE),
                rating = AttitudeRating.valueOf(obj.optString(KEY_RATING, "Normal")),
                memo = obj.optString(KEY_MEMO, ""),
                createdAtMillis = obj.optLong(KEY_CREATED, 0L)
            )
        }
    }.getOrElse { emptyList() }

    fun save(list: List<AttitudeRecord>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(JSONObject().apply {
                put(KEY_STUDENT_ID, a.studentId)
                put(KEY_DATE, a.dateKey)
                put(KEY_RATING, a.rating.name)
                put(KEY_MEMO, a.memo)
                put(KEY_CREATED, a.createdAtMillis)
            })
        }
        prefs.edit().putString(KEY_LIST, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tsmath_prefs"
        private const val KEY_LIST = "attitude_list"
        private const val KEY_STUDENT_ID = "studentId"
        private const val KEY_DATE = "dateKey"
        private const val KEY_RATING = "rating"
        private const val KEY_MEMO = "memo"
        private const val KEY_CREATED = "createdAtMillis"
    }
}
