package com.tsmath.app.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.tsmath.app.data.model.AttitudeRating
import com.tsmath.app.data.model.AttitudeRecord
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.HomeworkReport
import com.tsmath.app.data.model.Notice
import com.tsmath.app.data.model.Student
import com.tsmath.app.data.model.User
import com.tsmath.app.data.model.UserRole
import kotlinx.coroutines.tasks.await

private const val FIELD_ADMIN_ID = "adminId"
private const val FIELD_STUDENT_ID = "studentId"
/** 길이 체크 없음 (검문소 철거) */

/**
 * Firebase Firestore 기반 데이터 저장소.
 * 관리자(adminId) 단위로 컬렉션을 분리하여 멀티테넌트 지원.
 * 앱 삭제 후 재설치해도 관리자 로그인 시 서버에서 데이터 복구.
 */
class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()

    // ─── Classes ─────────────────────────────────────────────────────────────

    suspend fun saveClass(classInfo: ClassInfo, adminId: String) {
        db.collection(COLL_CLASSES)
            .document(classInfo.id)
            .set(classInfo.toFirestoreMap(adminId))
            .await()
    }

    suspend fun updateClass(classInfo: ClassInfo, adminId: String) {
        db.collection(COLL_CLASSES)
            .document(classInfo.id)
            .set(classInfo.toFirestoreMap(adminId), SetOptions.merge())
            .await()
    }

    suspend fun deleteClass(classId: String) {
        db.collection(COLL_CLASSES)
            .document(classId)
            .delete()
            .await()
    }

    suspend fun fetchClasses(adminId: String): List<ClassInfo> {
        val snapshot = db.collection(COLL_CLASSES)
            .whereEqualTo(FIELD_ADMIN_ID, adminId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toClassInfo()
        }
    }

    // ─── Students ────────────────────────────────────────────────────────────

    suspend fun saveStudent(student: Student, adminId: String) {
        db.collection(COLL_STUDENTS)
            .document(student.id)
            .set(student.toFirestoreMap(adminId))
            .await()
    }

    suspend fun updateStudent(student: Student, adminId: String) {
        db.collection(COLL_STUDENTS)
            .document(student.id)
            .set(student.toFirestoreMap(adminId), SetOptions.merge())
            .await()
    }

    suspend fun deleteStudent(studentId: String) {
        db.collection(COLL_STUDENTS)
            .document(studentId)
            .delete()
            .await()
    }

    suspend fun fetchStudents(adminId: String): List<Student> {
        val snapshot = db.collection(COLL_STUDENTS)
            .whereEqualTo(FIELD_ADMIN_ID, adminId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toStudent()
        }
    }

    suspend fun fetchStudentById(studentId: String): Student? {
        val doc = db.collection(COLL_STUDENTS).document(studentId).get().await()
        return doc.toStudent()
    }

    // ─── Users ───────────────────────────────────────────────────────────────

    suspend fun saveUser(user: User, adminId: String) {
        db.collection(COLL_USERS)
            .document(user.id)
            .set(user.toFirestoreMap(adminId))
            .await()
    }

    suspend fun updateUser(user: User, adminId: String) {
        db.collection(COLL_USERS)
            .document(user.id)
            .set(user.toFirestoreMap(adminId), SetOptions.merge())
            .await()
    }

    suspend fun deleteUser(userId: String) {
        db.collection(COLL_USERS)
            .document(userId)
            .delete()
            .await()
    }

    suspend fun fetchUsers(adminId: String): List<User> {
        val snapshot = db.collection(COLL_USERS)
            .whereEqualTo(FIELD_ADMIN_ID, adminId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toUser()
        }
    }

    /** 로그인: loginId로 유저 조회 */
    suspend fun fetchUserByLoginId(loginId: String): User? {
        val snapshot = db.collection(COLL_USERS)
            .whereEqualTo("loginId", loginId)
            .limit(1)
            .get()
            .await()
        return snapshot.documents.firstOrNull()?.toUser()
    }

    /** 세션 복원: userId로 유저 조회 */
    suspend fun fetchUserById(userId: String): User? {
        val doc = db.collection(COLL_USERS)
            .document(userId)
            .get()
            .await()
        return doc.toUser()
    }

    /** 전용 관리자 UID — 최초 로그인한 계정만 관리자로 인정 */
    suspend fun getPrimaryAdminId(): String? {
        val doc = db.collection(COLL_APP_CONFIG).document(DOC_PRIMARY_ADMIN).get().await()
        return doc.getString("adminId")
    }

    suspend fun setPrimaryAdminId(uid: String) {
        db.collection(COLL_APP_CONFIG).document(DOC_PRIMARY_ADMIN).set(mapOf("adminId" to uid)).await()
    }

    /** 사용자 FCM 토큰 저장 — Users/{userId}에 merge */
    suspend fun updateFcmToken(userId: String, adminId: String, token: String) {
        if (token.isBlank()) return
        Log.d("TsmathFCM", "🎉 [검문소 철거 완료]")
        db.collection(COLL_USERS).document(userId).set(
            mapOf<String, Any?>("fcmToken" to token, FIELD_ADMIN_ID to adminId),
            SetOptions.merge()
        ).await()
        Log.d("FCM_TEST", "updateFcmToken 완료 userId=$userId")
    }

    /** 숙제 완료 알림 대상: 학생문서 parentIds + Parent.linkedStudentIds 교차조회 + 관리자. users 컬렉션에서 fcmToken 조회 */
    suspend fun getReportCompletedTargetIds(studentId: String, adminId: String): List<String> {
        val student = fetchStudentById(studentId)
        val allUsers = fetchUsers(adminId)
        val fromStudentDoc = student?.parentIds ?: emptyList()
        val fromParentDocs = allUsers.filter { it.role == UserRole.Parent && studentId in it.linkedStudentIds }.map { it.id }
        val parentIds = (fromStudentDoc + fromParentDocs).distinct()
        val targetIds = (parentIds + adminId).distinct()
        Log.d("FCM_TEST", "getReportCompletedTargetIds studentId=$studentId parentIds=$parentIds targetIds=$targetIds")
        return targetIds
    }

    /** 도착 알림 대상: 학생 id로 users 조회 + 학생문서 parentIds + Parent.linkedStudentIds. users에서 fcmToken 직접 조회 */
    suspend fun getArrivalTargetIds(studentId: String, adminId: String): List<String> {
        val student = fetchStudentById(studentId)
        val allUsers = fetchUsers(adminId)
        val fromStudentDoc = student?.parentIds ?: emptyList()
        val fromParentDocs = allUsers.filter { it.role == UserRole.Parent && studentId in it.linkedStudentIds }.map { it.id }
        val parentIds = (fromStudentDoc + fromParentDocs).distinct()
        val targetIds = (listOf(studentId) + parentIds).distinct()
        Log.d("FCM_TEST", "getArrivalTargetIds studentId=$studentId parentIds=$parentIds targetIds=$targetIds")
        return targetIds
    }

    /** 반 응원 대상: 해당 반의 학생 ID 목록. Firestore에서 직접 조회 */
    suspend fun getClassEncouragementTargetIds(classId: String, adminId: String): List<String> {
        val cls = fetchClasses(adminId).find { it.id == classId } ?: return emptyList()
        val allUsers = fetchUsers(adminId)
        return cls.studentIds.filter { sid ->
            allUsers.any { it.id == sid && it.role == UserRole.Student && it.isApproved }
        }
    }

    /** 알림 전송 요청 — Cloud Functions가 Firestore에서 수신자 fcmToken 조회 후 FCM 전송 */
    suspend fun createNotificationRequest(targetUserIds: List<String>, title: String, body: String) {
        if (targetUserIds.isEmpty()) return
        val ids = targetUserIds.distinct()
        Log.d("FCM_TEST", "[알림 전송 직전] Target IDs=$ids | Title=$title | Body=$body")
        System.out.println("[FCM_TEST] [알림 전송 직전] Target IDs=$ids | Title=$title | Body=$body")
        db.collection(COLL_NOTIFICATION_REQUESTS).add(
            mapOf(
                "targetUserIds" to ids,
                "title" to title,
                "body" to body,
                "createdAt" to com.google.firebase.Timestamp.now()
            )
        ).await()
    }

    // ─── Homework Assignments ─────────────────────────────────────────────────

    suspend fun saveHomeworkAssignment(assignment: HomeworkAssignment, adminId: String) {
        db.collection(COLL_HOMEWORK_ASSIGNMENTS)
            .document(assignment.id)
            .set(assignment.toFirestoreMap(adminId))
            .await()
    }

    suspend fun updateHomeworkAssignment(assignment: HomeworkAssignment, adminId: String) {
        db.collection(COLL_HOMEWORK_ASSIGNMENTS)
            .document(assignment.id)
            .set(assignment.toFirestoreMap(adminId), SetOptions.merge())
            .await()
    }

    suspend fun deleteHomeworkAssignment(assignmentId: String) {
        db.collection(COLL_HOMEWORK_ASSIGNMENTS)
            .document(assignmentId)
            .delete()
            .await()
    }

    suspend fun fetchHomeworkAssignments(adminId: String): List<HomeworkAssignment> {
        val snapshot = db.collection(COLL_HOMEWORK_ASSIGNMENTS)
            .whereEqualTo(FIELD_ADMIN_ID, adminId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toHomeworkAssignment()
        }
    }

    // ─── Homework Reports (학생/학부모 복구용 - studentId로 조회 가능) ────────────

    suspend fun saveHomeworkReport(report: HomeworkReport, adminId: String) {
        db.collection(COLL_HOMEWORK_REPORTS)
            .document(report.id)
            .set(report.toFirestoreMap(adminId))
            .await()
    }

    suspend fun updateHomeworkReport(report: HomeworkReport, adminId: String) {
        db.collection(COLL_HOMEWORK_REPORTS)
            .document(report.id)
            .set(report.toFirestoreMap(adminId), SetOptions.merge())
            .await()
    }

    suspend fun deleteHomeworkReport(reportId: String) {
        db.collection(COLL_HOMEWORK_REPORTS)
            .document(reportId)
            .delete()
            .await()
    }

    /** 관리자: 해당 관리자의 모든 리포트 조회 */
    suspend fun fetchHomeworkReports(adminId: String): List<HomeworkReport> {
        val snapshot = db.collection(COLL_HOMEWORK_REPORTS)
            .whereEqualTo(FIELD_ADMIN_ID, adminId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toHomeworkReport()
        }
    }

    /** 학생/학부모: studentId로 해당 학생의 리포트만 조회 (앱 재설치 시 복구용) */
    suspend fun fetchHomeworkReportsByStudentId(studentId: String): List<HomeworkReport> {
        val snapshot = db.collection(COLL_HOMEWORK_REPORTS)
            .whereEqualTo(FIELD_STUDENT_ID, studentId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toHomeworkReport()
        }
    }

    /** 학부모: linkedStudentIds 여러 명의 리포트 일괄 조회 */
    suspend fun fetchHomeworkReportsByStudentIds(studentIds: List<String>): List<HomeworkReport> {
        if (studentIds.isEmpty()) return emptyList()
        return studentIds.chunked(10).flatMap { chunk ->
            val snapshot = db.collection(COLL_HOMEWORK_REPORTS)
                .whereIn(FIELD_STUDENT_ID, chunk)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc -> doc.toHomeworkReport() }
        }
    }

    // ─── Notices ──────────────────────────────────────────────────────────────

    suspend fun saveNotice(notice: Notice, adminId: String) {
        db.collection(COLL_NOTICES).document(notice.id).set(notice.toFirestoreMap(adminId)).await()
    }

    suspend fun updateNotice(notice: Notice, adminId: String) {
        db.collection(COLL_NOTICES).document(notice.id).set(notice.toFirestoreMap(adminId), SetOptions.merge()).await()
    }

    suspend fun fetchNotices(adminId: String): List<Notice> {
        val snapshot = db.collection(COLL_NOTICES)
            .whereEqualTo(FIELD_ADMIN_ID, adminId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toNotice() }
    }

    suspend fun deleteNotice(noticeId: String) {
        db.collection(COLL_NOTICES).document(noticeId).delete().await()
    }

    // ─── Attitude Records ────────────────────────────────────────────────────

    suspend fun saveAttitudeRecord(record: AttitudeRecord, adminId: String) {
        val docId = "${record.studentId}_${record.dateKey}"
        db.collection(COLL_ATTITUDE).document(docId).set(record.toFirestoreMap(adminId)).await()
    }

    suspend fun fetchAttitudeRecords(adminId: String): List<AttitudeRecord> {
        val snapshot = db.collection(COLL_ATTITUDE)
            .whereEqualTo(FIELD_ADMIN_ID, adminId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toAttitudeRecord() }
    }

    // ─── Quest Completions (adminId 스코프) ────────────────────────────────────

    suspend fun saveQuestCompletions(adminId: String, keys: Set<String>) {
        db.collection(COLL_QUEST).document(adminId).set(mapOf<String, Any?>(
            "keys" to keys.toList(),
            FIELD_ADMIN_ID to adminId
        )).await()
    }

    suspend fun fetchQuestCompletions(adminId: String): Set<String> {
        val doc = db.collection(COLL_QUEST).document(adminId).get().await()
        val list = doc.get("keys") as? List<*>
        return list?.mapNotNull { it as? String }?.toSet() ?: emptySet()
    }

    // ─── Encouragement Ments (adminId 스코프) ──────────────────────────────────

    suspend fun saveEncouragementMents(adminId: String, ments: List<String>) {
        db.collection(COLL_ENCOURAGEMENT).document(adminId).set(mapOf<String, Any?>(
            "ments" to ments,
            FIELD_ADMIN_ID to adminId
        )).await()
    }

    suspend fun fetchEncouragementMents(adminId: String): List<String> {
        val doc = db.collection(COLL_ENCOURAGEMENT).document(adminId).get().await()
        val list = doc.get("ments") as? List<*>
        return list?.mapNotNull { it as? String } ?: emptyList()
    }

    companion object {
        const val COLL_NOTIFICATION_REQUESTS = "notificationRequests"
        private const val COLL_APP_CONFIG = "appConfig"
        private const val DOC_PRIMARY_ADMIN = "primary"
        private const val COLL_CLASSES = "classes"
        private const val COLL_STUDENTS = "students"
        private const val COLL_USERS = "users"
        private const val COLL_HOMEWORK_ASSIGNMENTS = "homeworkAssignments"
        private const val COLL_HOMEWORK_REPORTS = "homeworkReports"
        private const val COLL_NOTICES = "notices"
        private const val COLL_ATTITUDE = "attitudeRecords"
        private const val COLL_QUEST = "questCompletions"
        private const val COLL_ENCOURAGEMENT = "encouragementMents"
    }
}

// ─── Firestore 직렬화 확장 함수 ───────────────────────────────────────────────

private fun ClassInfo.toFirestoreMap(adminId: String): Map<String, Any?> {
    val dayTimeMapForFirestore = dayTimeMap.mapKeys { it.key.toString() }.mapValues { (_, pair) ->
        mapOf<String, Any?>("start" to pair.first, "end" to pair.second)
    }
    return mapOf<String, Any?>(
        "id" to id,
        "name" to name,
        "subject" to subject,
        "dayOfWeek" to dayOfWeek,
        "dayOfWeeks" to dayOfWeeks,
        "dayTimeMap" to dayTimeMapForFirestore,
        "studentIds" to studentIds,
        FIELD_ADMIN_ID to adminId
    )
}

@Suppress("UNCHECKED_CAST")
private fun com.google.firebase.firestore.DocumentSnapshot.toClassInfo(): ClassInfo? {
    val dayTimeMapObj = get("dayTimeMap") as? Map<String, *> ?: emptyMap<String, Any>()
    val dayTimeMap: Map<Int, Pair<String, String>> = dayTimeMapObj.mapNotNull { (key, value) ->
        val day = key.toIntOrNull() ?: return@mapNotNull null
        val inner = value as? Map<*, *> ?: return@mapNotNull null
        val start = (inner["start"] as? String) ?: ""
        val end = (inner["end"] as? String) ?: ""
        day to Pair<String, String>(start, end)
    }.toMap()
    return ClassInfo(
        id = getString("id") ?: return null,
        name = getString("name") ?: "",
        subject = getString("subject") ?: "",
        dayOfWeek = (get("dayOfWeek") as? Number)?.toInt() ?: 0,
        dayOfWeeks = (get("dayOfWeeks") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList(),
        startTime = "",
        endTime = "",
        dayTimeMap = dayTimeMap,
        studentIds = (get("studentIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    )
}

private fun Student.toFirestoreMap(adminId: String): Map<String, Any?> = mapOf<String, Any?>(
    "id" to id,
    "name" to name,
    "grade" to grade,
    "school" to school,
    "phone" to phone,
    "parentName" to parentName,
    "parentPhone" to parentPhone,
    "memo" to memo,
    "assignedClasses" to assignedClasses,
    "parentIds" to parentIds,
    FIELD_ADMIN_ID to adminId
)

private fun com.google.firebase.firestore.DocumentSnapshot.toStudent(): Student? {
    return Student(
        id = getString("id") ?: return null,
        name = getString("name") ?: "",
        grade = (get("grade") as? Number)?.toInt() ?: 0,
        school = getString("school") ?: "",
        phone = getString("phone") ?: "",
        parentName = getString("parentName") ?: "",
        parentPhone = getString("parentPhone") ?: "",
        memo = getString("memo") ?: "",
        assignedClasses = (get("assignedClasses") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
        parentIds = (get("parentIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    )
}

private fun User.toFirestoreMap(adminId: String): Map<String, Any?> = mapOf<String, Any?>(
    "id" to id,
    "loginId" to loginId,
    "password" to password,
    "name" to name,
    "role" to role.name,
    "pending" to pending,
    "isApproved" to isApproved,
    "suspended" to suspended,
    "linkedStudentIds" to linkedStudentIds,
    "createdAtMillis" to createdAtMillis,
    "signupSchool" to signupSchool,
    "signupGrade" to signupGrade,
    "signupChildrenNames" to signupChildrenNames,
    "fcmToken" to fcmToken,
    FIELD_ADMIN_ID to adminId
)

private fun com.google.firebase.firestore.DocumentSnapshot.toUser(): User? {
    val roleStr = getString("role") ?: return null
    val role = try {
        UserRole.valueOf(roleStr)
    } catch (_: Exception) {
        return null
    }
    return User(
        id = getString("id") ?: return null,
        loginId = getString("loginId") ?: "",
        password = getString("password") ?: "",
        name = getString("name") ?: "",
        role = role,
        pending = getBoolean("pending") ?: true,
        isApproved = getBoolean("isApproved") ?: !(getBoolean("pending") ?: true),
        suspended = getBoolean("suspended") ?: false,
        linkedStudentIds = (get("linkedStudentIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
        createdAtMillis = (get("createdAtMillis") as? Number)?.toLong() ?: 0L,
        signupSchool = getString("signupSchool") ?: "",
        signupGrade = (get("signupGrade") as? Number)?.toInt() ?: 0,
        signupChildrenNames = getString("signupChildrenNames") ?: "",
        adminId = getString("adminId"),
        fcmToken = getString("fcmToken") ?: ""
    )
}

private fun HomeworkAssignment.toFirestoreMap(adminId: String): Map<String, Any?> = mapOf<String, Any?>(
    "id" to id,
    "title" to title,
    "content" to content,
    "problemNumbers" to problemNumbers,
    "dueDateMillis" to dueDateMillis,
    "targetStudentIds" to targetStudentIds,
    "createdAtMillis" to createdAtMillis,
    FIELD_ADMIN_ID to adminId
)

private fun com.google.firebase.firestore.DocumentSnapshot.toHomeworkAssignment(): HomeworkAssignment? {
    return HomeworkAssignment(
        id = getString("id") ?: return null,
        title = getString("title") ?: "",
        content = getString("content") ?: "",
        problemNumbers = getString("problemNumbers") ?: "",
        dueDateMillis = (get("dueDateMillis") as? Number)?.toLong() ?: 0L,
        targetStudentIds = (get("targetStudentIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
        createdAtMillis = (get("createdAtMillis") as? Number)?.toLong() ?: 0L
    )
}

private fun HomeworkReport.toFirestoreMap(adminId: String): Map<String, Any?> = mapOf<String, Any?>(
    "id" to id,
    "homeworkId" to homeworkId,
    FIELD_STUDENT_ID to studentId,
    "imageUri" to imageUri,
    "timeSpentMinutes" to timeSpentMinutes,
    "correctCount" to correctCount,
    "totalCount" to totalCount,
    "wrongNumbers" to wrongNumbers,
    "practiceNumbers" to practiceNumbers,
    "createdAtMillis" to createdAtMillis,
    "isPublic" to isPublic,
    FIELD_ADMIN_ID to adminId
)

private fun com.google.firebase.firestore.DocumentSnapshot.toHomeworkReport(): HomeworkReport? {
    return HomeworkReport(
        id = getString("id") ?: return null,
        homeworkId = getString("homeworkId") ?: "",
        studentId = getString(FIELD_STUDENT_ID) ?: "",
        imageUri = getString("imageUri") ?: "",
        timeSpentMinutes = (get("timeSpentMinutes") as? Number)?.toInt() ?: 0,
        correctCount = (get("correctCount") as? Number)?.toInt() ?: 0,
        totalCount = (get("totalCount") as? Number)?.toInt() ?: 0,
        wrongNumbers = getString("wrongNumbers") ?: "",
        practiceNumbers = getString("practiceNumbers") ?: "",
        createdAtMillis = (get("createdAtMillis") as? Number)?.toLong() ?: 0L,
        isPublic = getBoolean("isPublic") ?: true
    )
}

private fun Notice.toFirestoreMap(adminId: String): Map<String, Any?> = mapOf<String, Any?>(
    "id" to id, "title" to title, "body" to body,
    "createdAtMillis" to createdAtMillis, "adminId" to adminId
)

private fun com.google.firebase.firestore.DocumentSnapshot.toNotice(): Notice? {
    return Notice(
        id = getString("id") ?: return null,
        title = getString("title") ?: "",
        body = getString("body") ?: "",
        createdAtMillis = (get("createdAtMillis") as? Number)?.toLong() ?: 0L
    )
}

private fun AttitudeRecord.toFirestoreMap(adminId: String): Map<String, Any?> = mapOf<String, Any?>(
    "studentId" to studentId, "dateKey" to dateKey, "rating" to rating.name,
    "memo" to memo, "createdAtMillis" to createdAtMillis, "adminId" to adminId
)

private fun com.google.firebase.firestore.DocumentSnapshot.toAttitudeRecord(): AttitudeRecord? {
    val ratingStr = getString("rating") ?: return null
    val rating = try { AttitudeRating.valueOf(ratingStr) } catch (_: Exception) { return null }
    return AttitudeRecord(
        studentId = getString("studentId") ?: return null,
        dateKey = getString("dateKey") ?: return null,
        rating = rating,
        memo = getString("memo") ?: "",
        createdAtMillis = (get("createdAtMillis") as? Number)?.toLong() ?: 0L
    )
}
