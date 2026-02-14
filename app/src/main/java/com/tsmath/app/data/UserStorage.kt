package com.tsmath.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tsmath.app.data.model.User
import com.tsmath.app.data.model.UserRole
import org.json.JSONArray
import org.json.JSONObject

class UserStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<User> = runCatching {
        val json = prefs.getString(KEY_LIST, null) ?: return@runCatching emptyList()
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            val links = obj.optJSONArray(KEY_LINKED)?.let { a ->
                (0 until a.length()).map { j -> a.getString(j) }
            } ?: emptyList()
            User(
                id = obj.getString(KEY_ID),
                loginId = obj.optString(KEY_LOGIN_ID, obj.optString(KEY_ID, "")),
                password = obj.optString(KEY_PASSWORD, ""),
                name = obj.getString(KEY_NAME),
                role = UserRole.valueOf(obj.optString(KEY_ROLE, "Student")),
                pending = obj.optBoolean(KEY_PENDING, true),
                suspended = obj.optBoolean(KEY_SUSPENDED, false),
                linkedStudentIds = links,
                createdAtMillis = obj.optLong(KEY_CREATED, 0L),
                signupSchool = obj.optString(KEY_SCHOOL, ""),
                signupGrade = obj.optInt(KEY_GRADE, 0),
                signupChildrenNames = obj.optString(KEY_CHILDREN_NAMES, "")
            )
        }
    }.getOrElse { emptyList() }

    fun save(list: List<User>) {
        val arr = JSONArray()
        list.forEach { u ->
            arr.put(JSONObject().apply {
                put(KEY_ID, u.id)
                put(KEY_LOGIN_ID, u.loginId)
                put(KEY_PASSWORD, u.password)
                put(KEY_NAME, u.name)
                put(KEY_ROLE, u.role.name)
                put(KEY_PENDING, u.pending)
                put(KEY_SUSPENDED, u.suspended)
                put(KEY_LINKED, JSONArray(u.linkedStudentIds))
                put(KEY_CREATED, u.createdAtMillis)
                put(KEY_SCHOOL, u.signupSchool)
                put(KEY_GRADE, u.signupGrade)
                put(KEY_CHILDREN_NAMES, u.signupChildrenNames)
            })
        }
        prefs.edit().putString(KEY_LIST, arr.toString()).apply()
    }

    fun saveCurrentUserId(id: String?) {
        prefs.edit().putString(KEY_CURRENT_USER_ID, id ?: "").apply()
    }

    fun loadCurrentUserId(): String? =
        prefs.getString(KEY_CURRENT_USER_ID, null)?.takeIf { it.isNotEmpty() }

    fun saveRememberedLoginId(loginId: String?) {
        prefs.edit().putString(KEY_REMEMBERED_LOGIN_ID, loginId ?: "").apply()
    }

    fun loadRememberedLoginId(): String? =
        prefs.getString(KEY_REMEMBERED_LOGIN_ID, null)?.takeIf { it.isNotEmpty() }

    fun saveCurrentAdminId(adminId: String?) {
        prefs.edit().putString(KEY_CURRENT_ADMIN_ID, adminId ?: "").apply()
    }

    fun loadCurrentAdminId(): String? =
        prefs.getString(KEY_CURRENT_ADMIN_ID, null)?.takeIf { it.isNotEmpty() }

    companion object {
        private const val PREFS_NAME = "tsmath_prefs"
        private const val KEY_LIST = "user_list"
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private const val KEY_ID = "id"
        private const val KEY_LOGIN_ID = "loginId"
        private const val KEY_PASSWORD = "password"
        private const val KEY_NAME = "name"
        private const val KEY_ROLE = "role"
        private const val KEY_PENDING = "pending"
        private const val KEY_SUSPENDED = "suspended"
        private const val KEY_LINKED = "linkedStudentIds"
        private const val KEY_CREATED = "createdAtMillis"
        private const val KEY_SCHOOL = "signupSchool"
        private const val KEY_GRADE = "signupGrade"
        private const val KEY_CHILDREN_NAMES = "signupChildrenNames"
        private const val KEY_REMEMBERED_LOGIN_ID = "remembered_login_id"
        private const val KEY_CURRENT_ADMIN_ID = "current_admin_id"
    }
}
