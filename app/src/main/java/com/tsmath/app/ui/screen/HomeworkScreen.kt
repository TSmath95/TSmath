package com.tsmath.app.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
// 키보드: Key(대문자)=비교용 enum, 이벤트의 키=keyEvent.key(속성). 리스트 key = { it.id }와 충돌 방지.
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.HomeworkReport
import com.tsmath.app.data.model.Student
import com.tsmath.app.data.model.User
import com.tsmath.app.data.model.UserRole
import com.tsmath.app.util.CommaFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeworkScreen(
    assignments: List<HomeworkAssignment>,
    students: List<Student>,
    classes: List<ClassInfo>,
    users: List<User> = emptyList(),
    currentUserRole: UserRole,
    currentStudentId: String?,
    onAddAssignment: (HomeworkAssignment) -> Unit,
    onUpdateAssignment: (HomeworkAssignment) -> Unit,
    onDeleteAssignment: (HomeworkAssignment) -> Unit,
    onAddReport: (HomeworkReport) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAssignDialog by remember { mutableStateOf(false) }
    var editingHomework by remember { mutableStateOf<HomeworkAssignment?>(null) }
    var homeworkToDelete by remember { mutableStateOf<HomeworkAssignment?>(null) }
    var reportHomework by remember { mutableStateOf<HomeworkAssignment?>(null) }
    val canEditHomework = currentUserRole == UserRole.Admin

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(PaddingValues(horizontal = 24.dp, vertical = 20.dp)),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "숙제",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "총 ${assignments.size}건",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            items(
                items = assignments,
                key = { it.id }
            ) { hw ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 4 },
                        exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 4 }
                    ) {
                        HomeworkCard(
                            hw = hw,
                            students = students,
                            users = users,
                            classes = classes,
                            canEdit = canEditHomework,
                            canSubmitReport = currentStudentId != null && hw.targetStudentIds.contains(currentStudentId),
                            onEditClick = { editingHomework = hw },
                            onDeleteClick = { homeworkToDelete = hw },
                            onSubmitReportClick = { reportHomework = hw }
                        )
                    }
                }
            }
        }
        if (canEditHomework) {
            FloatingActionButton(
                onClick = { showAssignDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = "숙제 추가")
            }
        }
    }

    if (showAssignDialog) {
        HomeworkFormDialog(
            initial = null,
            students = students,
            classes = classes,
            onDismiss = { showAssignDialog = false },
            onConfirm = { hw ->
                onAddAssignment(hw)
                showAssignDialog = false
            }
        )
    }
    editingHomework?.let { hw ->
        HomeworkFormDialog(
            initial = hw,
            students = students,
            classes = classes,
            onDismiss = { editingHomework = null },
            onConfirm = { updated ->
                onUpdateAssignment(updated)
                editingHomework = null
            }
        )
    }
    homeworkToDelete?.let { hw ->
        AlertDialog(
            onDismissRequest = { homeworkToDelete = null },
            title = { Text("숙제 삭제") },
            text = { Text("「${hw.title}」을(를) 삭제하시겠습니까?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAssignment(hw)
                        homeworkToDelete = null
                    }
                ) {
                    Text("삭제", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { homeworkToDelete = null }) {
                    Text("취소", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
    reportHomework?.let { hw ->
        ReportSubmitDialog(
            homework = hw,
            studentId = currentStudentId!!,
            onDismiss = { reportHomework = null },
            onSubmit = { report ->
                onAddReport(report)
                reportHomework = null
            }
        )
    }
}

@Composable
private fun HomeworkCard(
    hw: HomeworkAssignment,
    students: List<Student>,
    users: List<User>,
    classes: List<ClassInfo>,
    canEdit: Boolean,
    canSubmitReport: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onSubmitReportClick: () -> Unit = {}
) {
    fun nameFor(id: String): String =
        students.find { it.id == id }?.name ?: users.find { it.id == id }?.name ?: id
    val uniqueStudentIds = hw.targetStudentIds.distinct()
    val uniqueNames = uniqueStudentIds.map { nameFor(it) }
    val targetDesc = uniqueNames
        .take(3)
        .joinToString(", ")
        .let { n ->
            val totalCount = uniqueNames.size
            if (totalCount > 3) "$n 외 ${totalCount - 3}명" else n
        }
        .ifEmpty { "미지정" }
    val dueStr = if (hw.dueDateMillis > 0) {
        SimpleDateFormat("M/d (E)", Locale.KOREAN).format(Date(hw.dueDateMillis))
    } else "마감일 없음"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hw.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (hw.content.isNotEmpty()) {
                    Text(
                        text = hw.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                if (hw.problemNumbers.isNotEmpty()) {
                    Text(
                        text = "문항: ${hw.problemNumbers}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Text(
                    text = "마감: $dueStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "대상: $targetDesc",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (canEdit) {
                    TextButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("[수정]")
                    }
                    TextButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.padding(end = 4.dp))
                        Text("[삭제]", color = MaterialTheme.colorScheme.error)
                    }
                }
                if (canSubmitReport) {
                    TextButton(onClick = onSubmitReportClick) {
                        Text("리포트 제출", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportSubmitDialog(
    homework: HomeworkAssignment,
    studentId: String,
    onDismiss: () -> Unit,
    onSubmit: (HomeworkReport) -> Unit
) {
    var timeSpentStr by remember { mutableStateOf("") }
    var wrongNumbers by remember { mutableStateOf("") }
    var practiceNumbers by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri?.toString() ?: ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("리포트 제출 · ${homework.title}", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "이미지 (갤러리에서 선택)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("갤러리에서 이미지 선택", color = MaterialTheme.colorScheme.primary)
                }
                if (imageUri.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "선택한 이미지",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                    }
                }
                OutlinedTextField(
                    value = timeSpentStr,
                    onValueChange = { timeSpentStr = it.filter { c -> c.isDigit() } },
                    label = { Text("소요 시간 (분)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = wrongNumbers,
                    onValueChange = { wrongNumbers = it },
                    label = { Text("틀린 번호 (예: 3, 5, 7)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = practiceNumbers,
                    onValueChange = { practiceNumbers = it },
                    label = { Text("연습 필요 번호 (예: 2, 4)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val report = HomeworkReport(
                        id = "r_${System.currentTimeMillis()}",
                        homeworkId = homework.id,
                        studentId = studentId,
                        imageUri = imageUri.trim(),
                        timeSpentMinutes = timeSpentStr.toIntOrNull() ?: 0,
                        wrongNumbers = wrongNumbers.trim(),
                        practiceNumbers = practiceNumbers.trim()
                    )
                    onSubmit(report)
                }
            ) {
                Text("제출", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun HomeworkFormDialog(
    initial: HomeworkAssignment?,
    students: List<Student>,
    classes: List<ClassInfo>,
    onDismiss: () -> Unit,
    onConfirm: (HomeworkAssignment) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(parseContentWithoutProblemLine(initial?.content)) }
    var problemNumbersRaw by remember { mutableStateOf(initial?.problemNumbers ?: "") }
    var dueDateStr by remember {
        mutableStateOf(
            initial?.let { if (it.dueDateMillis > 0) SimpleDateFormat("M/d", Locale.KOREAN).format(Date(it.dueDateMillis)) else "" } ?: ""
        )
    }
    val selectedClassIds = remember { mutableStateListOf<String>() }
    val selectedStudentIds = remember { mutableStateListOf<String>() }

    LaunchedEffect(initial) {
        if (initial != null) {
            title = initial.title
            content = parseContentWithoutProblemLine(initial.content)
            problemNumbersRaw = initial.problemNumbers
            dueDateStr = if (initial.dueDateMillis > 0) SimpleDateFormat("M/d", Locale.KOREAN).format(Date(initial.dueDateMillis)) else ""
            selectedClassIds.clear()
            selectedClassIds.addAll(
                classes.filter { c -> c.studentIds.any { id -> initial.targetStudentIds.contains(id) } }.map { it.id }
            )
            selectedStudentIds.clear()
            selectedStudentIds.addAll(initial.targetStudentIds)
        } else {
            title = ""
            content = ""
            problemNumbersRaw = ""
            dueDateStr = ""
            selectedClassIds.clear()
            selectedStudentIds.clear()
        }
    }

    val resolvedTargetIds = remember(
        selectedClassIds.toList(),
        selectedStudentIds.toList(),
        classes
    ) {
        val fromClasses = selectedClassIds.flatMap { cid ->
            classes.find { it.id == cid }?.studentIds ?: emptyList()
        }
        (fromClasses + selectedStudentIds).distinct()
    }

    val isEdit = initial != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "숙제 수정" else "숙제 부여 (퀘스트)") },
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
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("내용 (교재/단원, 예: 쎈 수학 p.10~20)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = problemNumbersRaw,
                    onValueChange = { s ->
                        problemNumbersRaw = s.filter { c -> c.isDigit() || c == ',' || c == ' ' }
                    },
                    label = { Text("문항 번호 (숫자 입력 후 스페이스/엔터 → 자동 \", \")") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent { keyEvent ->
                            val keyPressed = keyEvent.key
                            if ((keyPressed == Key.Spacebar || keyPressed == Key.Enter) && keyEvent.type == KeyEventType.KeyDown) {
                                problemNumbersRaw = CommaFormat.onNumberListKeySubmit(problemNumbersRaw, true)
                                true
                            } else false
                        },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = dueDateStr,
                    onValueChange = { dueDateStr = it },
                    label = { Text("마감일 (예: 2/15)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = "반 선택",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                classes.forEach { c ->
                    val selected = selectedClassIds.contains(c.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selected) selectedClassIds.remove(c.id)
                                else selectedClassIds.add(c.id)
                            }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selected,
                            onCheckedChange = { checked ->
                                if (checked == true) selectedClassIds.add(c.id)
                                else selectedClassIds.remove(c.id)
                            }
                        )
                        Text(
                            text = c.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                Text(
                    text = "학생 개별 선택 (${resolvedTargetIds.size}명)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp)
                )
                students.distinctBy { it.name }.take(10).forEach { s ->
                    val selected = selectedStudentIds.contains(s.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selected) selectedStudentIds.remove(s.id)
                                else selectedStudentIds.add(s.id)
                            }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selected,
                            onCheckedChange = { checked ->
                                if (checked == true) selectedStudentIds.add(s.id)
                                else selectedStudentIds.remove(s.id)
                            }
                        )
                        Text(
                            text = "${s.name} (${s.grade}학년)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                if (students.size > 10) {
                    Text(
                        text = "외 ${students.size - 10}명 …",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val dueMillis = parseSimpleDate(dueDateStr)
                    val problemNumbers = CommaFormat.formatNumberListForExport(problemNumbersRaw)
                    var finalContent = content.trim()
                    if (problemNumbers.isNotEmpty()) finalContent += "\n문항: $problemNumbers"
                    val targetIds = selectedClassIds.flatMap { cid ->
                        classes.find { it.id == cid }?.studentIds ?: emptyList()
                    } + selectedStudentIds
                    val finalTargetIds = targetIds.distinct()
                    onConfirm(
                        HomeworkAssignment(
                            id = initial?.id ?: "hw_${System.currentTimeMillis()}",
                            title = title.ifEmpty { "숙제" },
                            content = finalContent,
                            problemNumbers = problemNumbers,
                            dueDateMillis = dueMillis,
                            targetStudentIds = finalTargetIds,
                            createdAtMillis = initial?.createdAtMillis ?: System.currentTimeMillis()
                        )
                    )
                }
            ) {
                Text(if (isEdit) "저장" else "부여", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private fun parseContentWithoutProblemLine(content: String?): String {
    if (content.isNullOrBlank()) return ""
    val idx = content.indexOf("\n문항:")
    return if (idx >= 0) content.substring(0, idx).trim() else content.trim()
}

private fun parseSimpleDate(input: String): Long {
    if (input.isBlank()) return 0L
    return try {
        val parts = input.split("/", " ", "-").map { it.trim().toIntOrNull() ?: 0 }
        if (parts.size >= 2) {
            val month = parts[0].coerceIn(1, 12)
            val day = parts[1].coerceIn(1, 31)
            val c = java.util.Calendar.getInstance()
            c.set(java.util.Calendar.MONTH, month - 1)
            c.set(java.util.Calendar.DAY_OF_MONTH, day)
            c.set(java.util.Calendar.HOUR_OF_DAY, 23)
            c.set(java.util.Calendar.MINUTE, 59)
            c.set(java.util.Calendar.SECOND, 0)
            c.set(java.util.Calendar.MILLISECOND, 0)
            c.timeInMillis
        } else 0L
    } catch (_: Exception) {
        0L
    }
}
