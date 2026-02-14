package com.tsmath.app.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.HomeworkReport
import com.tsmath.app.data.model.Student
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 한글 파일용 텍스트 추출 — [날짜/이름/숙제명/맞은개수(총개수)/틀린번호] 표 형태
 */
@Composable
fun HwpExportScreen(
    reports: List<HomeworkReport>,
    students: List<Student>,
    assignments: List<HomeworkAssignment>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.KOREAN)
    fun wrongCount(r: HomeworkReport): Int =
        r.wrongNumbers.split(',').map { it.trim() }.filter { it.isNotEmpty() }.size
    fun wrongNumbersStr(r: HomeworkReport): String =
        r.wrongNumbers.split(',').map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ")
    fun practiceCount(r: HomeworkReport): Int =
        r.practiceNumbers.split(',').map { it.trim() }.filter { it.isNotEmpty() }.size
    fun practiceNumbersStr(r: HomeworkReport): String =
        r.practiceNumbers.split(',').map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ")
    val lines = reports
        .filter { it.isPublic }
        .map { r ->
            val studentName = students.find { it.id == r.studentId }?.name ?: r.studentId
            val hwTitle = assignments.find { it.id == r.homeworkId }?.title ?: r.homeworkId
            val dateStr = dateFormat.format(Date(r.createdAtMillis))
            val wrongCnt = wrongCount(r)
            val wrongNumStr = wrongNumbersStr(r)
            val practiceCnt = practiceCount(r)
            val practiceNumStr = practiceNumbersStr(r)
            "[$dateStr] $studentName - $hwTitle (오답: $wrongCnt) (번호: $wrongNumStr) / (연습: $practiceCnt) (번호: $practiceNumStr)"
        }
    val text = lines.joinToString("\n").ifEmpty { "(추출할 리포트가 없습니다. 숙제 리포트를 먼저 등록하세요.)" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Text(
            text = "한글 추출",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            text = "형식: [일자] 이름 - 숙제명 (오답: N) (번호: ...) / (연습: M) (번호: ...)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            textAlign = TextAlign.Center
        )
        TextButton(
            onClick = {
                clipboard?.setPrimaryClip(ClipData.newPlainText("HWP", text))
                Toast.makeText(context, "클립보드에 복사되었습니다. 한글에 붙여넣으세요.", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("클립보드로 복사", color = MaterialTheme.colorScheme.primary)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 12.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}
