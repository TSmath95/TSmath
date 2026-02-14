package com.tsmath.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.Student
import com.tsmath.app.data.model.User
import com.tsmath.app.ui.AppViewModel
import com.tsmath.app.ui.screen.ClassesScreen
import com.tsmath.app.ui.screen.DashboardScreen
import com.tsmath.app.ui.screen.GrowthScreen
import com.tsmath.app.ui.screen.HomeworkScreen
import com.tsmath.app.ui.screen.HwpExportScreen
import com.tsmath.app.ui.screen.ApprovalManagementScreen
import com.tsmath.app.ui.screen.MemberManagementScreen
import com.tsmath.app.ui.screen.ReportManagementScreen
import com.tsmath.app.ui.screen.StudentsScreen

@Composable
fun TSmathNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: AppViewModel,
    currentUser: User,
    studentCount: Int,
    classCount: Int,
    recentStudents: List<Student>,
    recentClasses: List<ClassInfo>,
    myClasses: List<ClassInfo>,
    isStudentView: Boolean,
    students: List<Student>,
    classes: List<ClassInfo>,
    homeworkAssignments: List<HomeworkAssignment>,
    isQuestCompleted: (studentId: String, homeworkId: String) -> Boolean,
    onToggleQuestComplete: (studentId: String, homeworkId: String, completed: Boolean) -> Unit,
    onAddHomework: (HomeworkAssignment) -> Unit,
    onUpdateHomework: (HomeworkAssignment) -> Unit,
    onDeleteHomework: (HomeworkAssignment) -> Unit,
    onAddReport: (com.tsmath.app.data.model.HomeworkReport) -> Unit,
    onLogout: () -> Unit,
    onArrivalClick: (studentId: String) -> Unit = { }
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                studentCount = studentCount,
                classCount = classCount,
                recentStudents = recentStudents,
                recentClasses = recentClasses,
                notices = viewModel.notices.toList(),
                pendingApprovalCount = viewModel.pendingApprovalCount,
                onLogout = onLogout,
                isStudentView = isStudentView,
                myClasses = myClasses,
                isAdmin = currentUser.role == com.tsmath.app.data.model.UserRole.Admin,
                isParentView = currentUser.role == com.tsmath.app.data.model.UserRole.Parent,
                onUpdateNotice = viewModel::updateNotice
            )
        }
        composable(Screen.Students.route) {
            StudentsScreen(
                students = students,
                classes = classes,
                assignments = homeworkAssignments,
                isQuestCompleted = isQuestCompleted,
                onToggleQuestComplete = onToggleQuestComplete,
                onArrivalClick = onArrivalClick,
                readOnly = currentUser.role == com.tsmath.app.data.model.UserRole.Parent,
                isAdmin = currentUser.role == com.tsmath.app.data.model.UserRole.Admin,
                encouragementMents = viewModel.encouragementMents.toList(),
                onAddEncouragementMent = viewModel::addEncouragementMent,
                onRemoveEncouragementMent = viewModel::removeEncouragementMent,
                onSendEncouragementToClass = { classId, msg ->
                    if (classId != null) viewModel.sendEncouragementToClass(classId, msg)
                },
                onSendEncouragementToStudent = { studentId, msg ->
                    if (studentId != null) viewModel.sendEncouragementToStudent(studentId, msg)
                }
            )
        }
        composable(Screen.Homework.route) {
            HomeworkScreen(
                assignments = homeworkAssignments,
                students = students,
                classes = classes,
                users = viewModel.users.toList(),
                currentUserRole = currentUser.role,
                currentStudentId = if (currentUser.role == com.tsmath.app.data.model.UserRole.Student) currentUser.id else null,
                onAddAssignment = onAddHomework,
                onUpdateAssignment = onUpdateHomework,
                onDeleteAssignment = onDeleteHomework,
                onAddReport = onAddReport
            )
        }
        composable(Screen.Growth.route) {
            GrowthScreen(
                reports = viewModel.homeworkReports.toList(),
                students = viewModel.students.toList(),
                currentUserRole = currentUser.role,
                currentStudentId = if (currentUser.role == com.tsmath.app.data.model.UserRole.Student) currentUser.id else null,
                linkedStudentIds = if (currentUser.role == com.tsmath.app.data.model.UserRole.Parent) currentUser.linkedStudentIds else emptyList()
            )
        }
        composable(Screen.ReportManagement.route) {
            ReportManagementScreen(
                reports = viewModel.homeworkReports.toList(),
                students = viewModel.students.toList(),
                assignments = homeworkAssignments,
                classes = classes,
                currentUserRole = currentUser.role,
                currentStudentId = if (currentUser.role == com.tsmath.app.data.model.UserRole.Student) currentUser.id else null,
                linkedStudentIds = if (currentUser.role == com.tsmath.app.data.model.UserRole.Parent) currentUser.linkedStudentIds else emptyList(),
                onDeleteReport = viewModel::deleteReport,
                onUpdateReport = viewModel::updateReport
            )
        }
        composable(Screen.Classes.route) {
            ClassesScreen(
                classes = classes,
                students = viewModel.students.toList(),
                onUpdateClass = viewModel::updateClass,
                onAddClass = viewModel::addClass,
                onDeleteClass = viewModel::deleteClass,
                isAdmin = currentUser.role == com.tsmath.app.data.model.UserRole.Admin,
                defaultEncouragementMents = viewModel.defaultEncouragementMents,
                savedEncouragementMents = viewModel.savedEncouragementMents.toList(),
                onAddEncouragementMent = viewModel::addEncouragementMent,
                onRemoveEncouragementMent = viewModel::removeEncouragementMent,
                onSendEncouragementToClass = viewModel::sendEncouragementToClass
            )
        }
        composable(Screen.ApprovalManagement.route) {
            ApprovalManagementScreen(
                pendingUsers = viewModel.users.toList(),
                onApprove = viewModel::approveUser
            )
        }
        composable(Screen.MemberManagement.route) {
            MemberManagementScreen(
                users = viewModel.users.toList(),
                students = viewModel.students.toList(),
                onApprove = viewModel::approveUser,
                onSuspend = viewModel::suspendUser,
                onSetRole = viewModel::setUserRole,
                onSetLinkedStudents = viewModel::setUserLinkedStudents,
                onSetAssignedClasses = viewModel::setStudentAssignedClasses,
                onRemove = viewModel::removeUser
            )
        }
        composable(Screen.HwpExport.route) {
            HwpExportScreen(
                reports = viewModel.homeworkReports.toList(),
                students = viewModel.students.toList(),
                assignments = viewModel.homeworkAssignments.toList()
            )
        }
    }
}
