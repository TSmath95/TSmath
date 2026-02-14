package com.tsmath.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tsmath.app.data.model.ASSIGNABLE_CLASS_NAMES
import com.tsmath.app.data.model.Student
import com.tsmath.app.data.model.User
import com.tsmath.app.data.model.UserRole

@Composable
fun MemberManagementScreen(
    users: List<User>,
    students: List<Student>,
    onApprove: (String) -> Unit,
    onSuspend: (String) -> Unit,
    onSetRole: (String, UserRole) -> Unit,
    onSetLinkedStudents: (String, List<String>) -> Unit,
    onSetAssignedClasses: (String, List<String>) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedUser by remember { mutableStateOf<User?>(null) }
    val openDetailDialog = selectedUser != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Text(
            text = "회원 관리",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            text = "승인·일시정지·등급 변경·학생 연결(학부모)·강제 탈퇴",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            textAlign = TextAlign.Center
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(users) { u ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedUser = u },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${u.name} (${u.loginId})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${roleLabel(u.role)} ${if (u.pending) "· 승인대기" else ""} ${if (u.suspended) "· 일시정지" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                if (u.role == UserRole.Parent && u.linkedStudentIds.isNotEmpty()) {
                                    Text(
                                        text = "연결 자녀 ${u.linkedStudentIds.size}명",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                            Row {
                                if (u.pending && u.role != UserRole.Admin) {
                                    TextButton(onClick = { onApprove(u.id) }) {
                                        Text("승인", color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                TextButton(onClick = { onSuspend(u.id) }) {
                                    Text(if (u.suspended) "해제" else "일시정지", color = MaterialTheme.colorScheme.secondary)
                                }
                                TextButton(onClick = { onRemove(u.id) }) {
                                    Text("탈퇴", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        TextButton(onClick = { selectedUser = u }) {
                            Text("등급·학생 연결 설정", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (openDetailDialog) {
        val user = selectedUser!!
        val studentRoleUsers = users.filter { it.role == UserRole.Student }
        val initialAssignedClasses = students.find { it.id == user.id }?.assignedClasses ?: emptyList()
        MemberDetailDialog(
            user = user,
            initialAssignedClasses = initialAssignedClasses,
            studentCandidates = studentRoleUsers,
            onDismiss = { selectedUser = null },
            onSetRole = { role ->
                onSetRole(user.id, role)
                selectedUser = user.copy(role = role)
            },
            onSetLinkedStudents = { ids ->
                onSetLinkedStudents(user.id, ids)
            },
            onSetAssignedClasses = { classes ->
                onSetAssignedClasses(user.id, classes)
            },
            onConfirm = { selectedUser = null }
        )
    }
}

@Composable
private fun MemberDetailDialog(
    user: User,
    initialAssignedClasses: List<String>,
    studentCandidates: List<User>,
    onDismiss: () -> Unit,
    onSetRole: (UserRole) -> Unit,
    onSetLinkedStudents: (List<String>) -> Unit,
    onSetAssignedClasses: (List<String>) -> Unit,
    onConfirm: () -> Unit
) {
    var selectedRole by remember(user.id) { mutableStateOf(user.role) }
    val linkedIds = remember(user.id) { mutableStateListOf<String>().apply { addAll(user.linkedStudentIds) } }
    val selectedClasses = remember(user.id) { mutableStateListOf<String>().apply { addAll(initialAssignedClasses) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "${user.name} 설정",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (user.signupSchool.isNotEmpty() || user.signupGrade > 0 || user.signupChildrenNames.isNotEmpty()) {
                    Text(
                        text = "가입 시 입력 정보",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    if (user.signupSchool.isNotEmpty() || user.signupGrade > 0) {
                        Text(
                            text = "학교: ${user.signupSchool.ifEmpty { "-" }} · 학년: ${if (user.signupGrade in 1..12) "${user.signupGrade}학년" else "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                    if (user.signupChildrenNames.isNotEmpty()) {
                        Text(
                            text = "자녀 이름: ${user.signupChildrenNames}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Text(
                    text = "등급",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                UserRole.entries.filter { it != UserRole.Admin }.forEach { role ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedRole = role }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedRole == role,
                            onCheckedChange = { if (it == true) selectedRole = role }
                        )
                        Text(
                            text = roleLabel(role),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                if (selectedRole == UserRole.Student) {
                    Text(
                        text = "부여할 반 (하나 이상 선택)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    ASSIGNABLE_CLASS_NAMES.forEach { className ->
                        val checked = selectedClasses.contains(className)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedClasses.remove(className) else selectedClasses.add(className)
                                }
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { checked ->
                                    if (checked == true) selectedClasses.add(className) else selectedClasses.remove(className)
                                }
                            )
                            Text(
                                text = className,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
                if (selectedRole == UserRole.Parent) {
                    Text(
                        text = "연결할 학생 (등급이 학생인 유저, 해당 학부모에게만 표시)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    studentCandidates.forEach { u ->
                        val checked = linkedIds.contains(u.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) linkedIds.remove(u.id) else linkedIds.add(u.id)
                                }
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { checked ->
                                    if (checked == true) linkedIds.add(u.id) else linkedIds.remove(u.id)
                                }
                            )
                            Text(
                                text = "${u.name} (${u.loginId})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSetRole(selectedRole)
                    onSetLinkedStudents(
                        if (selectedRole == UserRole.Parent) linkedIds.toList() else emptyList()
                    )
                    if (selectedRole == UserRole.Student) {
                        onSetAssignedClasses(selectedClasses.toList())
                    }
                    onConfirm()
                }
            ) {
                Text("저장", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private fun roleLabel(r: UserRole) = when (r) {
    UserRole.Admin -> "관리자"
    UserRole.Teacher -> "강사"
    UserRole.Student -> "학생"
    UserRole.Parent -> "학부모"
}
