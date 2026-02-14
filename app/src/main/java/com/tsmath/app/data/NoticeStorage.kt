package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tsmath.app.data.model.Notice
import org.json.JSONArray
import org.json.JSONObject

class NoticeStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<Notice> = runCatching {
        val json = prefs.getString(KEY_LIST, null) ?: return@runCatching emptyList()
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            Notice(
                id = obj.getString(KEY_ID),
                title = obj.getString(KEY_TITLE),
                body = obj.optString(KEY_BODY, ""),
                createdAtMillis = obj.optLong(KEY_CREATED, 0L)
            )
        }
    }.getOrElse { emptyList() }

    fun save(list: List<Notice>) {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(JSONObject().apply {
                put(KEY_ID, n.id)
                put(KEY_TITLE, n.title)
                put(KEY_BODY, n.body)
                put(KEY_CREATED, n.createdAtMillis)
            })
        }
        prefs.edit().putString(KEY_LIST, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tsmath_prefs"
        private const val KEY_LIST = "notice_list"
        private const val KEY_ID = "id"
        private const val KEY_TITLE = "title"
        private const val KEY_BODY = "body"
        private const val KEY_CREATED = "createdAtMillis"
    }
}
