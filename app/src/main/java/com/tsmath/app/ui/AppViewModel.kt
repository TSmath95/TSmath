package com.tsmath.app.ui

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tsmath.app.data.FcmTokenService
import com.tsmath.app.data.FirebaseAuthRepository
import com.tsmath.app.data.FirestoreRepository
import com.tsmath.app.data.UserStorage
import com.tsmath.app.data.model.AttitudeRecord
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.HomeworkReport
import com.tsmath.app.data.model.Notice
import com.tsmath.app.data.model.Student
import com.tsmath.app.data.model.User
import com.tsmath.app.data.model.UserRole
import kotlinx.coroutines.launch

/**
 * Firebase Firestore 기반 중앙 데이터 저장소.
 * 앱 삭제 후 재설치해도 관리자 로그인 시 서버에서 수업·학생·숙제 데이터 복구.
 */
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val firebaseAuth = FirebaseAuthRepository()
    private val firestore = FirestoreRepository()
    private val userStorage = UserStorage(application)

    private val _currentUser = mutableStateOf<User?>(null)
    val currentUser: MutableState<User?> get() = _currentUser
    var currentUserValue: User?
        get() = _currentUser.value
        set(value) { _currentUser.value = value }

    val users = mutableStateListOf<User>()
    val students = mutableStateListOf<Student>()
    val classes = mutableStateListOf<ClassInfo>()
    val homeworkAssignments = mutableStateListOf<HomeworkAssignment>()
    val homeworkReports = mutableStateListOf<HomeworkReport>()
    val attitudeRecords = mutableStateListOf<AttitudeRecord>()
    val notices = mutableStateListOf<Notice>()
    val completedQuestKeys = mutableStateListOf<String>()
    val savedEncouragementMents = mutableStateListOf<String>()

    /** 승인 대기 중인 학생 수 (관리자 알림용) */
    val pendingApprovalCount: Int get() = users.count { it.role == UserRole.Student && !it.isApproved }

    /** 앱 실행/포그라운드 시 토큰 갱신. 150자 미만이면 자동 강제 재생성 후 Firestore 업데이트 */
    fun refreshFcmTokenOnAppStart() {
        val user = currentUserValue ?: return
        val ctx = getApplication<Application>().applicationContext
        viewModelScope.launch {
            FcmTokenService.saveTokenToFirestore(user.id, user.adminId ?: user.id, firestore, ctx)
        }
    }

    init {
        viewModelScope.launch {
            val fbUser = firebaseAuth.currentFirebaseUser
            if (fbUser != null) {
                try {
                resolveUserFromFirebase(fbUser.uid, fbUser.email ?: "", fbUser.displayName ?: "")?.let { user ->
                    currentUserValue = user
                    userStorage.saveCurrentUserId(user.id)
                    userStorage.saveCurrentAdminId(user.adminId ?: user.id)
                    syncFromFirestore(user)
                    val ctx = getApplication<Application>().applicationContext
                    FcmTokenService.saveTokenToFirestore(user.id, user.adminId ?: user.id, firestore, ctx)
                    kotlinx.coroutines.delay(2500L)
                    FcmTokenService.saveTokenToFirestore(user.id, user.adminId ?: user.id, firestore, ctx)
                    kotlinx.coroutines.delay(3000L)
                    FcmTokenService.saveTokenToFirestore(user.id, user.adminId ?: user.id, firestore, ctx)
                } ?: run {
                        firebaseAuth.signOut()
                        userStorage.saveCurrentUserId(null)
                    }
                } catch (_: Exception) {
                    firebaseAuth.signOut()
                    userStorage.saveCurrentUserId(null)
                }
            }
        }
    }

    /** Firebase UID → User (Admin: primary admin만, 그 외: Firestore users에서 조회) */
    private suspend fun resolveUserFromFirebase(uid: String, email: String, displayName: String): User? {
        val primaryAdminId = firestore.getPrimaryAdminId()
        return when {
            primaryAdminId == null -> {
                firestore.setPrimaryAdminId(uid)
                User(
                    id = uid,
                    loginId = email,
                    password = "",
                    name = displayName.ifBlank { email.substringBefore("@") }.ifBlank { "관리자" },
                    role = UserRole.Admin,
                    pending = false,
                    suspended = false,
                    linkedStudentIds = emptyList(),
                    adminId = uid
                )
            }
            primaryAdminId == uid -> User(
                id = uid,
                loginId = email,
                password = "",
                name = displayName.ifBlank { email.substringBefore("@") }.ifBlank { "관리자" },
                role = UserRole.Admin,
                pending = false,
                suspended = false,
                linkedStudentIds = emptyList(),
                adminId = uid
            )
            else -> firestore.fetchUserById(uid)?.also { u ->
                if (u.role == UserRole.Admin) throw SecurityException("관리자 권한은 이 경로로 부여할 수 없습니다.")
            }
        }
    }

    /** 관리자/선생: 서버에서 전체 데이터 fetch. 학생/학부모: 본인 관련 데이터만 fetch. */
    private suspend fun syncFromFirestore(user: User) {
        when (user.role) {
            UserRole.Admin, UserRole.Teacher -> {
                val adminId = user.id
                classes.clear()
                classes.addAll(firestore.fetchClasses(adminId))
                users.clear()
                users.addAll(firestore.fetchUsers(adminId))
                students.clear()
                students.addAll(firestore.fetchStudents(adminId))
                syncStudentsFromApprovedUsers()
                syncParentIdsFromLinkedStudents()
                homeworkAssignments.clear()
                homeworkAssignments.addAll(firestore.fetchHomeworkAssignments(adminId))
                homeworkReports.clear()
                homeworkReports.addAll(firestore.fetchHomeworkReports(adminId))
                attitudeRecords.clear()
                attitudeRecords.addAll(firestore.fetchAttitudeRecords(adminId))
                notices.clear()
                val loadedNotices = firestore.fetchNotices(adminId)
                if (loadedNotices.isEmpty()) {
                    val defaultNotice = Notice(id = "n1", title = "공지", body = "TSmath에 오신 것을 환영합니다.")
                    notices.add(defaultNotice)
                    firestore.saveNotice(defaultNotice, adminId)
                } else {
                    notices.addAll(loadedNotices)
                }
                completedQuestKeys.clear()
                completedQuestKeys.addAll(firestore.fetchQuestCompletions(adminId))
                savedEncouragementMents.clear()
                savedEncouragementMents.addAll(firestore.fetchEncouragementMents(adminId))
            }
            UserRole.Student -> {
                val adminId = user.adminId ?: return
                classes.clear()
                classes.addAll(firestore.fetchClasses(adminId))
                students.clear()
                students.addAll(firestore.fetchStudents(adminId))
                homeworkAssignments.clear()
                homeworkAssignments.addAll(firestore.fetchHomeworkAssignments(adminId))
                homeworkReports.clear()
                homeworkReports.addAll(firestore.fetchHomeworkReportsByStudentId(user.id))
            }
            UserRole.Parent -> {
                val adminId = user.adminId ?: return
                classes.clear()
                classes.addAll(firestore.fetchClasses(adminId))
                students.clear()
                students.addAll(firestore.fetchStudents(adminId))
                homeworkAssignments.clear()
                homeworkAssignments.addAll(firestore.fetchHomeworkAssignments(adminId))
                homeworkReports.clear()
                if (user.linkedStudentIds.isNotEmpty()) {
                    homeworkReports.addAll(firestore.fetchHomeworkReportsByStudentIds(user.linkedStudentIds))
                }
            }
        }
    }

    private fun syncStudentsFromApprovedUsers() {
        val approvedStudentIds = users.filter { it.role == UserRole.Student && it.isApproved }.map { it.id }.toSet()
        students.removeAll { it.id !in approvedStudentIds }
        users.filter { it.role == UserRole.Student && it.isApproved }.forEach { u ->
            if (!students.any { it.id == u.id }) {
                students.add(0, Student(id = u.id, name = u.name, grade = u.signupGrade.coerceIn(1, 12), assignedClasses = emptyList()))
                viewModelScope.launch {
                    val adminId = currentUserValue?.id ?: return@launch
                    firestore.saveStudent(students.first { it.id == u.id }, adminId)
                }
            }
        }
    }

    /** Parent.linkedStudentIds 기반으로 Student.parentIds 양방향 동기화 */
    private fun syncParentIdsFromLinkedStudents() {
        users.filter { it.role == UserRole.Parent }.forEach { parent ->
            parent.linkedStudentIds.forEach { sid ->
                val idx = students.indexOfFirst { it.id == sid }
                if (idx >= 0 && parent.id !in students[idx].parentIds) {
                    val s = students[idx]
                    val updated = s.copy(parentIds = (s.parentIds + parent.id).distinct())
                    students[idx] = updated
                    viewModelScope.launch {
                        try {
                            firestore.updateStudent(updated, currentUserValue?.id ?: return@launch)
                        } catch (_: Exception) { }
                    }
                }
            }
        }
    }

    /** 비동기 로그인 — Firebase Auth 이메일/비밀번호 */
    fun loginAsync(email: String, password: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(login(email, password))
        }
    }

    private suspend fun login(email: String, password: String): Result<Unit> {
        val emailTrim = email.trim()
        if (emailTrim.isEmpty()) return Result.failure(IllegalArgumentException("이메일을 입력하세요."))
        if (password.isEmpty()) return Result.failure(IllegalArgumentException("비밀번호를 입력하세요."))
        return try {
            val result = firebaseAuth.signInWithEmail(emailTrim, password)
            val fb = result.getOrThrow()
            val user = resolveUserFromFirebase(fb.uid, fb.email, fb.displayName)
                ?: return Result.failure(IllegalArgumentException("등록되지 않은 계정입니다."))
            if (user.suspended) return Result.failure(IllegalStateException("일시정지된 계정입니다."))
            currentUserValue = user
            userStorage.saveCurrentUserId(user.id)
            userStorage.saveCurrentAdminId(user.adminId ?: user.id)
            if (!users.any { it.id == user.id }) users.add(user)
            syncFromFirestore(user)
            val ctx = getApplication<Application>().applicationContext
            FcmTokenService.saveTokenToFirestore(user.id, user.adminId ?: user.id, firestore, ctx)
            viewModelScope.launch {
                kotlinx.coroutines.delay(2500L)
                FcmTokenService.saveTokenToFirestore(user.id, user.adminId ?: user.id, firestore, ctx)
                kotlinx.coroutines.delay(3000L)
                FcmTokenService.saveTokenToFirestore(user.id, user.adminId ?: user.id, firestore, ctx)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun saveRememberedLoginId(loginId: String?) { userStorage.saveRememberedLoginId(loginId) }
    fun loadRememberedLoginId(): String? = userStorage.loadRememberedLoginId()

    /** 학생/학부모 회원가입 — 관리자 생성 불가 */
    fun signupAsync(
        email: String,
        password: String,
        name: String,
        role: UserRole,
        school: String = "",
        grade: Int = 0,
        childrenNames: String = "",
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(signup(email, password, name, role, school, grade, childrenNames))
        }
    }

    private suspend fun signup(
        email: String,
        password: String,
        name: String,
        role: UserRole,
        school: String = "",
        grade: Int = 0,
        childrenNames: String = ""
    ): Result<Unit> {
        if (role == UserRole.Admin || role == UserRole.Teacher) {
            return Result.failure(SecurityException("관리자 계정은 이 화면에서 생성할 수 없습니다."))
        }
        val emailTrim = email.trim()
        val nameTrim = name.trim()
        if (emailTrim.isEmpty()) return Result.failure(IllegalArgumentException("이메일을 입력하세요."))
        if (password.isEmpty()) return Result.failure(IllegalArgumentException("비밀번호를 입력하세요."))
        if (nameTrim.isEmpty()) return Result.failure(IllegalArgumentException("이름을 입력하세요."))
        return try {
            val primaryAdminId = firestore.getPrimaryAdminId()
                ?: return Result.failure(IllegalStateException("관리자가 아직 설정되지 않았습니다. 관리자 로그인 후 가입해 주세요."))
            val result = firebaseAuth.createUserWithEmail(emailTrim, password, nameTrim)
            val fb = result.getOrThrow()
            val user =             User(
                id = fb.uid,
                loginId = fb.email,
                password = "",
                name = nameTrim,
                role = role,
                pending = true,
                isApproved = false,
                suspended = false,
                linkedStudentIds = emptyList(),
                signupSchool = school.trim(),
                signupGrade = grade.coerceIn(1, 12),
                signupChildrenNames = childrenNames.trim(),
                adminId = primaryAdminId
            )
            firestore.saveUser(user, primaryAdminId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        firebaseAuth.signOut()
        currentUserValue = null
        userStorage.saveCurrentUserId(null)
        userStorage.saveCurrentAdminId(null)
    }

    fun updateClass(c: ClassInfo) {
        val adminId = currentUserValue?.id ?: return
        val idx = classes.indexOfFirst { it.id == c.id }
        if (idx >= 0) {
            classes[idx] = c
            viewModelScope.launch {
                try { firestore.updateClass(c, adminId) } catch (_: Exception) { }
            }
        }
    }

    fun addClass(c: ClassInfo) {
        if (classes.any { it.id == c.id }) return
        val adminId = currentUserValue?.id ?: return
        classes.add(c)
        viewModelScope.launch {
            try { firestore.saveClass(c, adminId) } catch (_: Exception) { }
        }
    }

    fun deleteClass(classId: String) {
        classes.removeAll { it.id == classId }
        viewModelScope.launch {
            try { firestore.deleteClass(classId) } catch (_: Exception) { }
        }
    }

    fun approveUser(userId: String) {
        val idx = users.indexOfFirst { it.id == userId }
        if (idx >= 0) {
            val u = users[idx]
            users[idx] = u.copy(pending = false, isApproved = true)
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try {
                    firestore.updateUser(users[idx], adminId)
                    syncUserToStudents(users[idx])
                } catch (_: Exception) { }
            }
        }
    }

    fun suspendUser(userId: String) {
        val idx = users.indexOfFirst { it.id == userId }
        if (idx >= 0) {
            val u = users[idx]
            users[idx] = u.copy(suspended = !u.suspended)
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try { firestore.updateUser(users[idx], adminId) } catch (_: Exception) { }
            }
            if (currentUserValue?.id == userId) currentUserValue = null
        }
    }

    fun setUserRole(userId: String, role: UserRole) {
        val idx = users.indexOfFirst { it.id == userId }
        if (idx >= 0) {
            users[idx] = users[idx].copy(role = role)
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try {
                    firestore.updateUser(users[idx], adminId)
                    syncUserToStudents(users[idx])
                } catch (_: Exception) { }
            }
        }
    }

    private fun syncUserToStudents(user: User) {
        if (user.role != UserRole.Student) return
        if (students.any { it.id == user.id }) return
        val adminId = currentUserValue?.id ?: return
        students.add(0, Student(id = user.id, name = user.name, grade = user.signupGrade.coerceIn(1, 12), assignedClasses = emptyList()))
        viewModelScope.launch {
            try { firestore.saveStudent(students.first { it.id == user.id }, adminId) } catch (_: Exception) { }
        }
    }

    fun setStudentAssignedClasses(studentId: String, assignedClasses: List<String>) {
        val idx = students.indexOfFirst { it.id == studentId }
        if (idx >= 0) {
            students[idx] = students[idx].copy(assignedClasses = assignedClasses.distinct())
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try { firestore.updateStudent(students[idx], adminId) } catch (_: Exception) { }
            }
        }
    }

    fun setUserLinkedStudents(userId: String, studentIds: List<String>) {
        val idx = users.indexOfFirst { it.id == userId }
        if (idx < 0) return
        val parentUser = users[idx]
        if (parentUser.role != UserRole.Parent) return
        val newLinked = studentIds.distinct()
        val oldLinked = parentUser.linkedStudentIds
        users[idx] = parentUser.copy(linkedStudentIds = newLinked)
        val adminId = currentUserValue?.id ?: return
        viewModelScope.launch {
            try {
                firestore.updateUser(users[idx], adminId)
                newLinked.forEach { sid ->
                    val s = students.find { it.id == sid } ?: return@forEach
                    val currentParentIds = s.parentIds
                    val updated = if (userId !in currentParentIds) (currentParentIds + userId).distinct() else currentParentIds
                    if (updated != currentParentIds) {
                        firestore.updateStudent(s.copy(parentIds = updated), adminId)
                        val si = students.indexOfFirst { it.id == sid }
                        if (si >= 0) students[si] = students[si].copy(parentIds = updated)
                    }
                }
                oldLinked.filter { it !in newLinked }.forEach { sid ->
                    val s = students.find { it.id == sid } ?: return@forEach
                    val updated = s.parentIds - userId
                    if (updated != s.parentIds) {
                        firestore.updateStudent(s.copy(parentIds = updated), adminId)
                        val si = students.indexOfFirst { it.id == sid }
                        if (si >= 0) students[si] = students[si].copy(parentIds = updated)
                    }
                }
            } catch (_: Exception) { }
        }
    }

    fun removeUser(userId: String) {
        users.removeAll { it.id == userId }
        viewModelScope.launch {
            try { firestore.deleteUser(userId) } catch (_: Exception) { }
        }
        if (currentUserValue?.id == userId) currentUserValue = null
    }

    fun getStudentsForCurrentUser(): List<Student> {
        val u = currentUserValue ?: return emptyList()
        return when (u.role) {
            UserRole.Student -> students.filter { it.id == u.id }
            UserRole.Parent -> students.filter { it.id in u.linkedStudentIds }
            UserRole.Admin, UserRole.Teacher -> students.toList()
        }
    }

    fun isQuestCompleted(studentId: String, homeworkId: String): Boolean =
        completedQuestKeys.contains("$studentId|$homeworkId")

    fun setQuestCompleted(studentId: String, homeworkId: String, completed: Boolean) {
        val key = "$studentId|$homeworkId"
        if (completed) { if (!completedQuestKeys.contains(key)) completedQuestKeys.add(key) }
        else completedQuestKeys.remove(key)
        val adminId = currentUserValue?.id ?: return
        viewModelScope.launch {
            try { firestore.saveQuestCompletions(adminId, completedQuestKeys.toSet()) } catch (_: Exception) { }
        }
    }

    fun addHomework(hw: HomeworkAssignment) {
        homeworkAssignments.add(hw)
        val adminId = currentUserValue?.id ?: return
        viewModelScope.launch {
            try { firestore.saveHomeworkAssignment(hw, adminId) } catch (_: Exception) { }
        }
    }

    fun updateHomework(hw: HomeworkAssignment) {
        val index = homeworkAssignments.indexOfFirst { it.id == hw.id }
        if (index >= 0) {
            homeworkAssignments[index] = hw.copy()
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try { firestore.updateHomeworkAssignment(hw, adminId) } catch (_: Exception) { }
            }
        }
    }

    fun deleteHomework(hw: HomeworkAssignment) {
        homeworkAssignments.removeAll { it.id == hw.id }
        viewModelScope.launch {
            try { firestore.deleteHomeworkAssignment(hw.id) } catch (_: Exception) { }
        }
    }

    fun addReport(report: HomeworkReport) {
        val adminId = currentUserValue?.adminId ?: currentUserValue?.id ?: return
        homeworkReports.add(report)
        viewModelScope.launch {
            try {
                firestore.saveHomeworkReport(report, adminId)
                notifyReportCompleted(report)
            } catch (_: Exception) { }
        }
    }

    private fun notifyReportCompleted(report: HomeworkReport) {
        val title = "숙제 완료"
        val studentName = students.find { it.id == report.studentId }?.name ?: report.studentId
        val body = "$studentName 학생이 숙제를 완료했습니다!"
        val adminId = currentUserValue?.adminId ?: currentUserValue?.id ?: return
        viewModelScope.launch {
            try {
                val targetIds = firestore.getReportCompletedTargetIds(report.studentId, adminId)
                firestore.createNotificationRequest(targetIds, title, body)
            } catch (_: Exception) { }
        }
    }

    fun setReportPublic(reportId: String, isPublic: Boolean) {
        val idx = homeworkReports.indexOfFirst { it.id == reportId }
        if (idx >= 0) {
            homeworkReports[idx] = homeworkReports[idx].copy(isPublic = isPublic)
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try { firestore.updateHomeworkReport(homeworkReports[idx], adminId) } catch (_: Exception) { }
            }
        }
    }

    fun deleteReport(reportId: String) {
        homeworkReports.removeAll { it.id == reportId }
        viewModelScope.launch {
            try { firestore.deleteHomeworkReport(reportId) } catch (_: Exception) { }
        }
    }

    fun updateReport(report: HomeworkReport) {
        val idx = homeworkReports.indexOfFirst { it.id == report.id }
        if (idx >= 0) {
            homeworkReports[idx] = report
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try { firestore.updateHomeworkReport(report, adminId) } catch (_: Exception) { }
            }
        }
    }

    fun getAttitude(studentId: String, dateKey: String): AttitudeRecord? =
        attitudeRecords.find { it.studentId == studentId && it.dateKey == dateKey }

    fun setAttitude(record: AttitudeRecord) {
        val idx = attitudeRecords.indexOfFirst { it.studentId == record.studentId && it.dateKey == record.dateKey }
        if (idx >= 0) attitudeRecords[idx] = record
        else attitudeRecords.add(record)
        val adminId = currentUserValue?.id ?: return
        viewModelScope.launch {
            try { firestore.saveAttitudeRecord(record, adminId) } catch (_: Exception) { }
        }
    }

    fun addNotice(notice: Notice) {
        notices.add(notice)
        val adminId = currentUserValue?.id ?: return
        viewModelScope.launch {
            try { firestore.saveNotice(notice, adminId) } catch (_: Exception) { }
        }
    }

    fun removeNotice(noticeId: String) {
        notices.removeAll { it.id == noticeId }
        viewModelScope.launch {
            try { firestore.deleteNotice(noticeId) } catch (_: Exception) { }
        }
    }

    fun updateNotice(notice: Notice) {
        val idx = notices.indexOfFirst { it.id == notice.id }
        if (idx >= 0) {
            notices[idx] = notice
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try { firestore.updateNotice(notice, adminId) } catch (_: Exception) { }
            }
        }
    }

    val defaultEncouragementMents = listOf(
        "오늘 숙제 마감이 얼마 안 남았어요! 힘내요!",
        "열공하는 모습이 멋져요, 숙제 고고!",
        "숙제 완료까지 한 걸음! 화이팅!"
    )

    val encouragementMents: List<String> get() = defaultEncouragementMents + savedEncouragementMents

    fun addEncouragementMent(ment: String) {
        if (ment.isNotBlank() && !savedEncouragementMents.contains(ment) && !defaultEncouragementMents.contains(ment)) {
            savedEncouragementMents.add(ment)
            val adminId = currentUserValue?.id ?: return
            viewModelScope.launch {
                try { firestore.saveEncouragementMents(adminId, savedEncouragementMents.toList()) } catch (_: Exception) { }
            }
        }
    }

    fun removeEncouragementMent(ment: String) {
        savedEncouragementMents.remove(ment)
        val adminId = currentUserValue?.id ?: return
        viewModelScope.launch {
            try { firestore.saveEncouragementMents(adminId, savedEncouragementMents.toList()) } catch (_: Exception) { }
        }
    }

    fun sendEncouragementToClass(classId: String, message: String) {
        val adminId = currentUserValue?.id ?: return
        viewModelScope.launch {
            try {
                val targetIds = firestore.getClassEncouragementTargetIds(classId, adminId)
                firestore.createNotificationRequest(targetIds, "숙제 응원", message)
            } catch (_: Exception) { }
        }
    }

    fun sendEncouragementToStudent(studentId: String, message: String) {
        viewModelScope.launch {
            try { firestore.createNotificationRequest(listOf(studentId), "숙제 응원", message) } catch (_: Exception) { }
        }
    }

    fun sendPushToClass(classId: String, message: String) = sendEncouragementToClass(classId, message)

    fun sendArrivalPush(studentId: String) {
        val adminId = currentUserValue?.id ?: return
        viewModelScope.launch {
            try {
                val targetIds = firestore.getArrivalTargetIds(studentId, adminId)
                firestore.createNotificationRequest(targetIds, "도착 알림", "학생이 도착했습니다.")
            } catch (_: Exception) { }
        }
    }
}
