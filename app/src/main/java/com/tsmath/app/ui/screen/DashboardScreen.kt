package com.tsmath.app.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.util.Log
import com.tsmath.app.R
import com.tsmath.app.data.FcmTokenService
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.Notice
import com.tsmath.app.data.model.Student

@Composable
fun DashboardScreen(
    studentCount: Int,
    classCount: Int,
    recentStudents: List<Student>,
    recentClasses: List<ClassInfo>,
    notices: List<Notice> = emptyList(),
    pendingApprovalCount: Int = 0,
    onLogout: () -> Unit = {},
    isStudentView: Boolean = false,
    myClasses: List<ClassInfo> = emptyList(),
    isAdmin: Boolean = false,
    isParentView: Boolean = false,
    onUpdateNotice: (Notice) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var editingNotice by remember { mutableStateOf<Notice?>(null) }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(PaddingValues(20.dp)),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            FcmTokenCheckCard()
        }
        if (isAdmin && pendingApprovalCount > 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Text(
                        text = "새로운 가입 승인 요청이 ${pendingApprovalCount}건 있습니다",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_logo),
                        contentDescription = "천안수학과외 TS 로고",
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 12.dp)
                            .height(96.dp)
                            .fillMaxWidth(0.85f),
                        contentScale = ContentScale.Fit
                    )
                }
                TextButton(
                    onClick = onLogout,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Text("로그아웃", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (notices.isNotEmpty()) {
            items(notices.take(5)) { notice ->
                var expanded by remember(notice.id) { mutableStateOf(false) }
                val bodyText = notice.body
                val over500 = bodyText.length > 500
                val displayBody = if (over500 && !expanded) bodyText.substring(0, 500) else bodyText
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isAdmin) Modifier.clickable { editingNotice = notice }
                            else Modifier
                        ),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = notice.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        if (bodyText.isNotEmpty()) {
                            Text(
                                text = displayBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                textAlign = if (over500 && expanded) TextAlign.Start else TextAlign.Center
                            )
                            if (over500) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    TextButton(
                                        onClick = { expanded = !expanded },
                                        modifier = Modifier.align(Alignment.Center)
                                    ) {
                                        Text(
                                            text = if (expanded) "줄이기" else "자세히 보기",
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                        if (isAdmin) {
                            Text(
                                text = "탭하여 수정",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        if (!isStudentView && !isParentView) {
            item {
                DashboardSummaryCard(
                    title = "요약",
                    studentCount = studentCount,
                    classCount = classCount
                )
            }
            if (isAdmin && recentStudents.isNotEmpty()) {
                item {
                    Text(
                        text = "최근 등록 학생",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
                items(recentStudents.take(5)) { student ->
                    DashboardListCard(
                        title = student.name,
                        subtitle = "${student.grade}학년 · ${student.school.ifEmpty { "-" }}"
                    )
                }
            }
            if (recentClasses.isNotEmpty()) {
                item {
                    Text(
                        text = "수업 반",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
                items(recentClasses) { classInfo ->
                    val dayNames = listOf("", "월", "화", "수", "목", "금", "토", "일")
                    val timeDisplay = if (classInfo.dayTimeMap.isNotEmpty()) {
                        classInfo.dayTimeMap.entries
                            .filter { it.key in 1..7 }
                            .sortedBy { it.key }
                            .joinToString(", ") { (d, pair) ->
                                val dayLabel = dayNames.getOrElse(d) { "" }
                                if (pair.first.isNotBlank() && pair.second.isNotBlank())
                                    "$dayLabel ${pair.first}~${pair.second}"
                                else "$dayLabel -"
                            }
                            .ifEmpty { "시간 미설정" }
                    } else "시간 미설정"
                    DashboardListCard(
                        title = classInfo.name,
                        subtitle = "$timeDisplay · ${classInfo.studentIds.size}명"
                    )
                }
            }
        } else if (isStudentView) {
            item {
                Text(
                    text = "내 수업",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
            if (myClasses.isEmpty()) {
                item {
                    Text(
                        text = "등록된 수업이 없습니다.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(myClasses) { classInfo ->
                    val dayNamesList = listOf("", "월", "화", "수", "목", "금", "토", "일")
                    val timeDisplay = if (classInfo.dayTimeMap.isNotEmpty()) {
                        classInfo.dayTimeMap.entries
                            .filter { it.key in 1..7 }
                            .sortedBy { it.key }
                            .joinToString(", ") { (d, pair) ->
                                val dayLabel = dayNamesList.getOrElse(d) { "" }
                                if (pair.first.isNotBlank() && pair.second.isNotBlank())
                                    "$dayLabel ${pair.first}~${pair.second}"
                                else "$dayLabel -"
                            }
                            .ifEmpty { "시간 미설정" }
                    } else "시간 미설정"
                    DashboardListCard(
                        title = classInfo.name,
                        subtitle = timeDisplay
                    )
                }
            }
        }
    }

    editingNotice?.let { notice ->
        var title by remember(notice.id) { mutableStateOf(notice.title) }
        var body by remember(notice.id) { mutableStateOf(notice.body) }
        AlertDialog(
            onDismissRequest = { editingNotice = null },
            title = { Text("공지 수정", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("제목") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("내용") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateNotice(notice.copy(title = title, body = body))
                    editingNotice = null
                }) { Text("저장") }
            },
            dismissButton = {
                TextButton(onClick = { editingNotice = null }) { Text("취소") }
            }
        )
    }
}

@Composable
private fun FcmTokenCheckCard() {
    var tokenStatus by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val token = FcmTokenService.getToken()
        tokenStatus = if (token != null) "유효 (길이 ${token.length})" else "없음"
        Log.d("FCM_TEST", "[토큰 유효성 검사] $tokenStatus")
        System.out.println("[FCM_TEST] [토큰 유효성 검사] $tokenStatus")
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Text(
            text = "FCM 토큰: ${tokenStatus ?: "확인 중..."}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DashboardSummaryCard(
    title: String,
    studentCount: Int,
    classCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "학생 ${studentCount}명 · 수업 ${classCount}개",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DashboardListCard(
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}
