package com.tsmath.app.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tsmath.app.data.model.ClassInfo
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.Student
import com.tsmath.app.ui.components.QuestItem
import com.tsmath.app.ui.components.StudentCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StudentsScreen(
    students: List<Student>,
    classes: List<ClassInfo>,
    assignments: List<HomeworkAssignment>,
    isQuestCompleted: (studentId: String, homeworkId: String) -> Boolean = { _, _ -> false },
    onToggleQuestComplete: (studentId: String, homeworkId: String, completed: Boolean) -> Unit = { _, _, _ -> },
    onArrivalClick: (studentId: String) -> Unit = { },
    readOnly: Boolean = false,
    isAdmin: Boolean = false,
    encouragementMents: List<String> = emptyList(),
    onAddEncouragementMent: (String) -> Unit = { },
    onRemoveEncouragementMent: (String) -> Unit = { },
    onSendEncouragementToClass: (String?, String) -> Unit = { _, _ -> },
    onSendEncouragementToStudent: (String?, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedClassIdFilter by remember { mutableStateOf<String?>(null) }
    var showEncouragementDialog by remember { mutableStateOf(false) }

    val filteredStudents = remember(students, classes, selectedClassIdFilter) {
        if (selectedClassIdFilter == null) students
        else {
            val targetClass = classes.find { it.id == selectedClassIdFilter }
            if (targetClass == null) students
            else students.filter { targetClass.studentIds.contains(it.id) }
        }
    }

    val pagerState = rememberPagerState(
        pageCount = { filteredStudents.size },
        initialPage = 0
    )

    LaunchedEffect(selectedClassIdFilter) {
        if (filteredStudents.isNotEmpty()) pagerState.animateScrollToPage(0)
    }

    val selectedIndex = pagerState.currentPage

    if (filteredStudents.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (selectedClassIdFilter != null) "해당 반에 등록된 학생이 없습니다" else "등록된 학생이 없습니다",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .animateContentSize(animationSpec = tween(280))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "학생 관리",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Text(
                text = "총 ${filteredStudents.size}명 · 카드를 밀어서 확인",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            if (isAdmin) {
                OutlinedButton(
                    onClick = { showEncouragementDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "응원 알림 보내기",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Text(
                text = "반 선택 필터",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedClassIdFilter == null,
                    onClick = { selectedClassIdFilter = null },
                    label = { Text("전체") }
                )
                classes.forEach { c ->
                    FilterChip(
                        selected = selectedClassIdFilter == c.id,
                        onClick = { selectedClassIdFilter = c.id },
                        label = { Text(c.name) }
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 32.dp),
            pageSpacing = 16.dp,
            userScrollEnabled = true,
            key = { filteredStudents.getOrNull(it)?.id ?: it }
        ) { page ->
            val student = filteredStudents[page]
            val classNames = classes.filter { it.studentIds.contains(student.id) }.map { it.name }
            val questItems = assignments
                .filter { it.targetStudentIds.contains(student.id) }
                .map { hw ->
                    QuestItem(
                        homework = hw,
                        completed = isQuestCompleted(student.id, hw.id)
                    )
                }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                val onCopyQuests: (() -> Unit)? = if (readOnly) null else { { } }
                val onToggleComplete: ((String, Boolean) -> Unit)? = if (readOnly) null else { { hwId, completed ->
                    onToggleQuestComplete(student.id, hwId, completed)
                } }
                val onArrivalClickCallback: (() -> Unit)? = if (readOnly) null else { { onArrivalClick(student.id) } }
                StudentCard(
                    student = student,
                    classNames = classNames,
                    questItems = questItems,
                    onCopyQuests = onCopyQuests,
                    onToggleComplete = onToggleComplete,
                    onArrivalClick = onArrivalClickCallback,
                    isSelected = (page == selectedIndex),
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(0.85f)
                )
            }
        }

        Text(
            text = "${pagerState.currentPage + 1} / ${filteredStudents.size}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            textAlign = TextAlign.Center
        )
    }

    if (showEncouragementDialog) {
        var selectedMent by remember { mutableStateOf(encouragementMents.getOrNull(0) ?: "") }
        var newMent by remember { mutableStateOf("") }
        var targetMode by remember { mutableStateOf(0) } // 0 = 현재 반 전체, 1 = 선택한 학생
        AlertDialog(
            onDismissRequest = { showEncouragementDialog = false },
            title = {
                Text(
                    text = "숙제 응원 알림",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "멘트 선택",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    encouragementMents.forEach { ment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedMent = ment
                                    newMent = ment
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedMent == ment,
                                onClick = {
                                    selectedMent = ment
                                    newMent = ment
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
                    Text(
                        text = "커스텀 멘트 입력",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    OutlinedTextField(
                        value = newMent,
                        onValueChange = { newMent = it },
                        label = { Text("직접 입력한 멘트", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = {
                                if (newMent.isNotBlank()) {
                                    onAddEncouragementMent(newMent.trim())
                                    selectedMent = newMent.trim()
                                    newMent = ""
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("저장소에 추가", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        }
                        TextButton(
                            onClick = {
                                if (newMent.isNotBlank()) {
                                    selectedMent = newMent.trim()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("이번만 사용", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        }
                    }
                    Text(
                        text = "대상",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = targetMode == 0,
                            onClick = { targetMode = 0 }
                        )
                        Text(
                            text = "현재 반 전체",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = targetMode == 1,
                            onClick = { targetMode = 1 }
                        )
                        Text(
                            text = "선택한 학생 (${filteredStudents.getOrNull(selectedIndex)?.name ?: "-"})",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val message = when {
                        newMent.isNotBlank() -> newMent.trim()
                        selectedMent.isNotBlank() -> selectedMent
                        else -> encouragementMents.firstOrNull() ?: "숙제 화이팅!"
                    }
                    if (targetMode == 0) {
                        onSendEncouragementToClass(selectedClassIdFilter, message)
                    } else {
                        val studentId = filteredStudents.getOrNull(selectedIndex)?.id
                        onSendEncouragementToStudent(studentId, message)
                    }
                    showEncouragementDialog = false
                }) {
                    Text("보내기", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEncouragementDialog = false }) {
                    Text("취소", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            }
        )
    }
}
