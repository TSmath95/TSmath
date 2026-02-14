package com.tsmath.app

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.Student
import com.tsmath.app.data.model.UserRole
import com.tsmath.app.ui.AppViewModel
import com.tsmath.app.ui.TSmathScaffold
import com.tsmath.app.ui.screen.ApprovalPendingScreen
import com.tsmath.app.ui.screen.LoginScreen
import com.tsmath.app.ui.theme.TSmathTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(2000L)
                showSplash = false
            }
            TSmathTheme {
                if (showSplash) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.app_logo),
                            contentDescription = "TSmath 로고",
                            modifier = Modifier.size(240.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else {
                    val vm: AppViewModel = viewModel()
                    val currentUser by vm.currentUser
                    if (currentUser == null) {
                        LoginScreen(
                        onLoginSuccess = { },
                        onLoginPending = { msg -> Toast.makeText(this, msg, Toast.LENGTH_LONG).show() },
                        onLoginError = { msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show() },
                        onSignupSuccess = { msg -> Toast.makeText(this, msg, Toast.LENGTH_LONG).show() },
                        onSignupError = { msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show() },
                        onLogin = { email, pw, onResult -> vm.loginAsync(email, pw, onResult) },
                        onSignup = { email, pw, name, role, school, grade, childrenNames, onResult ->
                            vm.signupAsync(email, pw, name, role, school, grade, childrenNames, onResult)
                        },
                        getRememberedEmail = { vm.loadRememberedLoginId() },
                        onRememberEmailSubmit = { remember, email -> vm.saveRememberedLoginId(if (remember) email else null) }
                    )
                } else {
                    val user = currentUser!!
                    LaunchedEffect(user.id) {
                        vm.refreshFcmTokenOnAppStart()
                    }
                    if (user.role == UserRole.Student && !user.isApproved) {
                        ApprovalPendingScreen(onLogout = vm::logout)
                    } else {
                    val visibleStudents = vm.getStudentsForCurrentUser()
                    val isStudentView = user.role == UserRole.Student
                    val myClasses = if (isStudentView) vm.classes.filter { it.studentIds.contains(user.id) } else emptyList()
                    TSmathScaffold(
                        currentUser = user,
                        studentCount = visibleStudents.size,
                        classCount = vm.classes.size,
                        recentStudents = if (isStudentView) emptyList() else visibleStudents.take(5),
                        recentClasses = if (isStudentView) emptyList() else vm.classes,
                        myClasses = myClasses,
                        isStudentView = isStudentView,
                        students = visibleStudents,
                        classes = vm.classes,
                        homeworkAssignments = vm.homeworkAssignments,
                        isQuestCompleted = vm::isQuestCompleted,
                        onToggleQuestComplete = vm::setQuestCompleted,
                        onAddHomework = vm::addHomework,
                        onUpdateHomework = vm::updateHomework,
                onDeleteHomework = vm::deleteHomework,
                onLogout = vm::logout,
                onArrivalClick = { id ->
                    vm.sendArrivalPush(id)
                    Toast.makeText(this, "학부모에게 도착 알림을 보냈습니다.", Toast.LENGTH_SHORT).show()
                },
                viewModel = vm
                    )
                }
                }
                }
            }
        }
    }
}
