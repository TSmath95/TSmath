package com.tsmath.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.HomeworkReport
import com.tsmath.app.data.model.Student
import com.tsmath.app.data.model.UserRole
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val reportDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREAN)
private val assignDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.KOREAN)

@Composable
fun ReportManagementScreen(
    reports: List<HomeworkReport>,
    students: List<Student>,
    assignments: List<HomeworkAssignment>,
    classes: List<ClassInfo>,
    currentUserRole: UserRole,
    currentStudentId: String?,
    linkedStudentIds: List<String>,
    onDeleteReport: (String) -> Unit = {},
    onUpdateReport: (HomeworkReport) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedChildId by remember { mutableStateOf<String?>(null) }
    var reportToDelete by remember { mutableStateOf<HomeworkReport?>(null) }
    var reportToEdit by remember { mutableStateOf<HomeworkReport?>(null) }
    val effectiveLinkedIds = if (currentUserRole == UserRole.Parent && linkedStudentIds.size > 1) {
        selectedChildId?.let { listOf(it) } ?: linkedStudentIds
    } else {
        linkedStudentIds
    }
    val visibleReports = when (currentUserRole) {
        UserRole.Student -> {
            if (currentStudentId == null) reports
            else {
                val myClassIds = classes.filter { currentStudentId in it.studentIds }.map { it.id }
                val sameClassStudentIds = classes.filter { it.id in myClassIds }.flatMap { it.studentIds }.toSet()
                reports.filter { it.studentId == currentStudentId || it.studentId in sameClassStudentIds }
            }
        }
        UserRole.Parent -> reports.filter { it.studentId in effectiveLinkedIds }
        else -> reports
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(PaddingValues(24.dp)),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "숙제 리포트",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Text(
                text = "누가 · 어떤 숙제 · 부여일 · 완료일시",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                textAlign = TextAlign.Center
            )
            if (currentUserRole == UserRole.Parent && linkedStudentIds.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "전체",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selectedChildId == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedChildId == null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clickable { selectedChildId = null }
                    )
                    linkedStudentIds.forEach { childId ->
                        val student = students.find { it.id == childId }
                        val isSelected = selectedChildId == childId
                        Text(
                            text = student?.name ?: childId,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .clickable { selectedChildId = childId }
                        )
                    }
                }
            }
        }
        items(visibleReports) { report ->
            val isOwnReport = currentStudentId == report.studentId
            val showDetail = (currentUserRole == UserRole.Student && isOwnReport) || currentUserRole == UserRole.Admin || currentUserRole == UserRole.Teacher
            val isAdmin = currentUserRole == UserRole.Admin
            val studentName = students.find { it.id == report.studentId }?.name ?: report.studentId
            val assignment = assignments.find { it.id == report.homeworkId }
            val homeworkTitle = assignment?.title ?: report.homeworkId
            val assignDateStr = if (assignment != null && assignment.dueDateMillis > 0)
                assignDateFormat.format(Date(assignment.dueDateMillis))
            else assignment?.let { assignDateFormat.format(Date(it.createdAtMillis)) } ?: "-"
            val completeDateTimeStr = reportDateFormat.format(Date(report.createdAtMillis))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isOwnReport) Modifier.border(2.dp, Color.Green, RoundedCornerShape(8.dp))
                        else Modifier
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showDetail && report.imageUri.isNotEmpty()) {
                        AsyncImage(
                            model = report.imageUri,
                            contentDescription = "리포트 이미지",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.padding(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "학생: $studentName",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "숙제: $homeworkTitle",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "부여일: $assignDateStr",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "완료 일시: $completeDateTimeStr",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        if (!showDetail) {
                            Text(
                                text = "친구 리포트 — 상세(틀린 번호·이미지)는 비공개",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        } else if (currentUserRole == UserRole.Parent) {
                            Text(
                                text = if (report.timeSpentMinutes > 0 || report.wrongNumbers.isNotEmpty() || report.practiceNumbers.isNotEmpty()) "숙제 완료" else "미완료",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = "소요 ${report.timeSpentMinutes}분",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                textAlign = TextAlign.Center
                            )
                            if (report.wrongNumbers.isNotEmpty()) {
                                Text(
                                    text = "틀린 번호: ${report.wrongNumbers}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (report.practiceNumbers.isNotEmpty()) {
                                Text(
                                    text = "연습 필요: ${report.practiceNumbers}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    if (isAdmin) {
                        Column(
                            modifier = Modifier.padding(start = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { reportToEdit = report },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "수정",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { reportToDelete = report },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "삭제",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    reportToDelete?.let { r ->
        AlertDialog(
            onDismissRequest = { reportToDelete = null },
            title = { Text("삭제 확인", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            text = { Text("정말 삭제하시겠습니까?", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteReport(r.id)
                    reportToDelete = null
                }) { Text("삭제", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { reportToDelete = null }) { Text("취소") }
            }
        )
    }

    reportToEdit?.let { r ->
        var correctCount by remember(r.id) { mutableStateOf(r.correctCount.toString()) }
        var totalCount by remember(r.id) { mutableStateOf(r.totalCount.toString()) }
        var wrongNumbers by remember(r.id) { mutableStateOf(r.wrongNumbers) }
        var practiceNumbers by remember(r.id) { mutableStateOf(r.practiceNumbers) }
        var timeSpentMinutes by remember(r.id) { mutableStateOf(r.timeSpentMinutes.toString()) }
        var isPublic by remember(r.id) { mutableStateOf(r.isPublic) }
        AlertDialog(
            onDismissRequest = { reportToEdit = null },
            title = { Text("숙제 리포트 수정", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = correctCount,
                        onValueChange = { correctCount = it.filter { c -> c.isDigit() } },
                        label = { Text("맞은 개수") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    OutlinedTextField(
                        value = totalCount,
                        onValueChange = { totalCount = it.filter { c -> c.isDigit() } },
                        label = { Text("전체 개수") },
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
                        label = { Text("틀린 번호") },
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
                        label = { Text("연습 필요 번호") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    OutlinedTextField(
                        value = timeSpentMinutes,
                        onValueChange = { timeSpentMinutes = it.filter { c -> c.isDigit() } },
                        label = { Text("소요 시간 (분)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isPublic,
                            onCheckedChange = { isPublic = it }
                        )
                        Text("공개", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateReport(
                        r.copy(
                            correctCount = correctCount.toIntOrNull() ?: r.correctCount,
                            totalCount = totalCount.toIntOrNull() ?: r.totalCount,
                            wrongNumbers = wrongNumbers,
                            practiceNumbers = practiceNumbers,
                            timeSpentMinutes = timeSpentMinutes.toIntOrNull() ?: r.timeSpentMinutes,
                            isPublic = isPublic
                        )
                    )
                    reportToEdit = null
                }) { Text("저장") }
            },
            dismissButton = {
                TextButton(onClick = { reportToEdit = null }) { Text("취소") }
            }
        )
    }
}
