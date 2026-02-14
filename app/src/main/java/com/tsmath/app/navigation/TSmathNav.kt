package com.tsmath.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SupervisedUserCircle
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "대시보드", Icons.Default.Home)
    data object Students : Screen("students", "학생 관리", Icons.Default.Person)
    data object Homework : Screen("homework", "숙제", Icons.Default.Assignment)
    data object Growth : Screen("growth", "성장도", Icons.Default.ShowChart)
    data object ReportManagement : Screen("reports", "숙제 관리", Icons.Default.List)
    data object Classes : Screen("classes", "수업 관리", Icons.Default.DateRange)
    data object MemberManagement : Screen("member", "회원 관리", Icons.Default.SupervisedUserCircle)
    data object ApprovalManagement : Screen("approval", "가입 승인 대기", Icons.Default.PersonAdd)
    data object HwpExport : Screen("hwp_export", "한글 추출", Icons.Default.Description)
}
