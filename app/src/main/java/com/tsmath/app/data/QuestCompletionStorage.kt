package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/**
 * 학생별 숙제 완료 상태 영구 저장 (앱 재시작 후에도 유지)
 * 키 형식: "studentId|homeworkId"
 */
class QuestCompletionStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): Set<String> = runCatching {
        val json = prefs.getString(KEY_COMPLETIONS, null) ?: return@runCatching emptySet()
        val arr = JSONArray(json)
        (0 until arr.length()).map { arr.getString(it) }.toSet()
    }.getOrElse { emptySet() }

    fun save(keys: Set<String>) {
        val arr = JSONArray()
        keys.forEach { arr.put(it) }
        prefs.edit().putString(KEY_COMPLETIONS, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tsmath_prefs"
        private const val KEY_COMPLETIONS = "quest_completions"
    }
}
