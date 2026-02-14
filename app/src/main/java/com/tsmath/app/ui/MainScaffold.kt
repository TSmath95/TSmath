package com.tsmath.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.User
import com.tsmath.app.data.model.UserRole
import com.tsmath.app.navigation.Screen
import com.tsmath.app.navigation.TSmathNavGraph
import com.tsmath.app.ui.theme.TSmathTheme

@Composable
fun TSmathScaffold(
    currentUser: User,
    studentCount: Int,
    classCount: Int,
    recentStudents: List<com.tsmath.app.data.model.Student>,
    recentClasses: List<com.tsmath.app.data.model.ClassInfo>,
    myClasses: List<com.tsmath.app.data.model.ClassInfo>,
    isStudentView: Boolean,
    students: List<com.tsmath.app.data.model.Student>,
    classes: List<com.tsmath.app.data.model.ClassInfo>,
    homeworkAssignments: List<HomeworkAssignment>,
    isQuestCompleted: (studentId: String, homeworkId: String) -> Boolean,
    onToggleQuestComplete: (studentId: String, homeworkId: String, completed: Boolean) -> Unit,
    onAddHomework: (HomeworkAssignment) -> Unit,
    onUpdateHomework: (HomeworkAssignment) -> Unit,
    onDeleteHomework: (HomeworkAssignment) -> Unit,
    onLogout: () -> Unit,
    onArrivalClick: (studentId: String) -> Unit = { },
    viewModel: AppViewModel
) {
    TSmathTheme {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val navItems = when (currentUser.role) {
            UserRole.Student -> listOf(Screen.Dashboard, Screen.Homework, Screen.Growth, Screen.ReportManagement)
            UserRole.Parent -> listOf(Screen.Dashboard, Screen.Students, Screen.Homework, Screen.Growth, Screen.ReportManagement)
            UserRole.Teacher -> listOf(Screen.Dashboard, Screen.Students, Screen.Homework, Screen.Growth, Screen.ReportManagement, Screen.Classes)
            UserRole.Admin -> listOf(Screen.Dashboard, Screen.Students, Screen.Homework, Screen.Growth, Screen.ReportManagement, Screen.Classes, Screen.ApprovalManagement, Screen.MemberManagement, Screen.HwpExport)
        }
        Scaffold(
            bottomBar = {
                NavigationBar(
                    tonalElevation = 0.dp,
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                ) {
                    navItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == screen.route
                        } == true
                        NavigationBarItem(
                            icon = {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                }
                            },
                            label = {
                                val labelText = when (screen) {
                                    is Screen.Dashboard -> "대시\n보드"
                                    is Screen.ReportManagement -> "숙제\n관리"
                                    is Screen.Students -> "학생\n관리"
                                    is Screen.Classes -> "수업\n관리"
                                    is Screen.ApprovalManagement -> "승인\n대기"
                                    is Screen.MemberManagement -> "회원\n관리"
                                    is Screen.HwpExport -> "한글\n추출"
                                    else -> screen.title
                                }
                                Text(
                                    text = labelText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { padding ->
            TSmathNavGraph(
                modifier = Modifier.padding(padding),
                viewModel = viewModel,
                currentUser = currentUser,
                studentCount = studentCount,
                classCount = classCount,
                recentStudents = recentStudents,
                recentClasses = recentClasses,
                myClasses = myClasses,
                isStudentView = isStudentView,
                students = students,
                classes = classes,
                homeworkAssignments = homeworkAssignments,
                isQuestCompleted = isQuestCompleted,
                onToggleQuestComplete = onToggleQuestComplete,
                onAddHomework = onAddHomework,
                onUpdateHomework = onUpdateHomework,
                onDeleteHomework = onDeleteHomework,
                onAddReport = viewModel::addReport,
                onLogout = onLogout,
                onArrivalClick = onArrivalClick,
                navController = navController
            )
        }
    }
}
