package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

class EncouragementStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<String> = runCatching {
        val json = prefs.getString(KEY_LIST, null) ?: return@runCatching emptyList()
        val arr = JSONArray(json)
        (0 until arr.length()).map { i -> arr.getString(i) }
    }.getOrElse { emptyList() }

    fun save(list: List<String>) {
        val arr = JSONArray(list)
        prefs.edit().putString(KEY_LIST, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tsmath_encouragement"
        private const val KEY_LIST = "ment_list"
    }
}
