package com.tsmath.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.Student

// 요일: 1=월 … 7=일 (다중 선택용)
private val dayNames = listOf("", "월", "화", "수", "목", "금", "토", "일")

@Composable
fun ClassesScreen(
    classes: List<ClassInfo>,
    students: List<Student>,
    onUpdateClass: (ClassInfo) -> Unit,
    onAddClass: (ClassInfo) -> Unit,
    onDeleteClass: (String) -> Unit,
    isAdmin: Boolean = false,
    defaultEncouragementMents: List<String> = emptyList(),
    savedEncouragementMents: List<String> = emptyList(),
    onAddEncouragementMent: (String) -> Unit = {},
    onRemoveEncouragementMent: (String) -> Unit = {},
    onSendEncouragementToClass: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var editingClass by remember { mutableStateOf<ClassInfo?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var encouragementClassId by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(PaddingValues(20.dp)),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "수업 관리",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                textAlign = TextAlign.Center
            )
            Text(
                text = "총 ${classes.size}개 반 · 탭하여 수정",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        items(classes) { classInfo ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingClass = classInfo },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = classInfo.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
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
                        Text(
                            text = timeDisplay,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            textAlign = TextAlign.Center
                        )
                        if (classInfo.subject.isNotEmpty()) {
                            Text(
                                text = classInfo.subject,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = "재원생 ${classInfo.studentIds.size}명",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            textAlign = TextAlign.Center
                        )
                        if (isAdmin) {
                            OutlinedButton(
                                onClick = { encouragementClassId = classInfo.id },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Text("응원 알림 보내기", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                            }
                        }
                    }
                    IconButton(onClick = { onDeleteClass(classInfo.id) }) {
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

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "신규 반 추가")
        }
    }

    editingClass?.let { c ->
        ClassEditDialog(
            classInfo = c,
            students = students,
            onDismiss = { editingClass = null },
            onSave = { updated ->
                onUpdateClass(updated)
                editingClass = null
            }
        )
    }

    if (showAddDialog) {
        ClassEditDialog(
            classInfo = ClassInfo(id = "c_${System.currentTimeMillis()}", name = "", dayOfWeeks = emptyList()),
            students = students,
            onDismiss = { showAddDialog = false },
            onSave = { newClass ->
                onAddClass(newClass)
                showAddDialog = false
            }
        )
    }

    encouragementClassId?.let { classId ->
        var selectedMent by remember(classId) { mutableStateOf("") }
        var directInput by remember(classId) { mutableStateOf("") }
        val classInfo = classes.find { it.id == classId }
        AlertDialog(
            onDismissRequest = { encouragementClassId = null },
            title = {
                Text(
                    text = "응원 알림 보내기",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${classInfo?.name ?: ""} 반 전체",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "직접 입력",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    OutlinedTextField(
                        value = directInput,
                        onValueChange = { directInput = it },
                        label = { Text("멘트 직접 입력") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {
                            if (directInput.isNotBlank()) {
                                onAddEncouragementMent(directInput.trim())
                                selectedMent = directInput.trim()
                            }
                        }) {
                            Text("추가")
                        }
                    }
                    Text(
                        text = "기본 멘트",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    defaultEncouragementMents.forEach { ment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedMent = ment
                                    directInput = ment
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedMent == ment,
                                onClick = {
                                    selectedMent = ment
                                    directInput = ment
                                }
                            )
                            Text(
                                text = ment,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    if (savedEncouragementMents.isNotEmpty()) {
                        Text(
                            text = "내 저장 멘트",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            textAlign = TextAlign.Center
                        )
                        savedEncouragementMents.forEach { ment ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedMent = ment
                                        directInput = ment
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedMent == ment,
                                    onClick = {
                                        selectedMent = ment
                                        directInput = ment
                                    }
                                )
                                Text(
                                    text = ment,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center
                                )
                                if (isAdmin) {
                                    TextButton(onClick = { onRemoveEncouragementMent(ment) }) {
                                        Text("삭제", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val message = when {
                        directInput.isNotBlank() -> directInput.trim()
                        selectedMent.isNotBlank() -> selectedMent
                        else -> defaultEncouragementMents.firstOrNull() ?: "숙제 화이팅!"
                    }
                    onSendEncouragementToClass(classId, message)
                    encouragementClassId = null
                }) {
                    Text("보내기", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            },
            dismissButton = {
                TextButton(onClick = { encouragementClassId = null }) {
                    Text("취소", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            }
        )
    }
}

@Composable
private fun ClassEditDialog(
    classInfo: ClassInfo,
    students: List<Student>,
    onDismiss: () -> Unit,
    onSave: (ClassInfo) -> Unit
) {
    var name by remember(classInfo.id) { mutableStateOf(classInfo.name) }
    var subject by remember(classInfo.id) { mutableStateOf(classInfo.subject) }
    val selectedDays = remember(classInfo.id) {
        mutableStateListOf<Int>().apply { addAll(classInfo.effectiveDays().filter { it in 1..7 }) }
    }
    var dayTimeMap by remember(classInfo.id) { mutableStateOf(classInfo.dayTimeMap.toMutableMap()) }
    val studentIds = remember(classInfo.id) { mutableStateListOf<String>().apply { addAll(classInfo.studentIds) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "반 수정 · 학생 배치",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("반 이름") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("과목/단원") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..7).forEach { day ->
                        val selected = selectedDays.contains(day)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .padding(2.dp)
                                .clickable {
                                    if (selected) selectedDays.remove(day) else selectedDays.add(day)
                                }
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayNames.getOrElse(day) { "" },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                selectedDays.sorted().filter { it in 1..7 }.forEach { day ->
                    val currentTime = dayTimeMap[day] ?: Pair("19:00", "20:30")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "${dayNames.getOrElse(day) { "" }}요일 시간",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = currentTime.first,
                                onValueChange = { 
                                    val newMap = dayTimeMap.toMutableMap()
                                    newMap[day] = Pair(it, currentTime.second)
                                    dayTimeMap = newMap
                                },
                                label = { Text("시작") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                            OutlinedTextField(
                                value = currentTime.second,
                                onValueChange = { 
                                    val newMap = dayTimeMap.toMutableMap()
                                    newMap[day] = Pair(currentTime.first, it)
                                    dayTimeMap = newMap
                                },
                                label = { Text("종료") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
                if (selectedDays.isEmpty()) {
                    Text(
                        text = "요일을 선택하면 각 요일별 시간을 설정할 수 있습니다.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "학생 검색·배치 (체크 시 해당 반 소속)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp)
                )
                students.forEach { s ->
                    val checked = studentIds.contains(s.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) studentIds.remove(s.id) else studentIds.add(s.id)
                            }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { if (it) studentIds.add(s.id) else studentIds.remove(s.id) }
                        )
                        Text(
                            text = "${s.name} (${s.grade}학년)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val days = selectedDays.distinct().sorted()
                    onSave(
                        classInfo.copy(
                            name = name.ifEmpty { classInfo.name }.ifEmpty { "새 반" },
                            subject = subject,
                            dayOfWeek = days.firstOrNull() ?: 0,
                            dayOfWeeks = days,
                            startTime = "",
                            endTime = "",
                            dayTimeMap = dayTimeMap.filterKeys { it in days },
                            studentIds = studentIds.distinct()
                        )
                    )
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
