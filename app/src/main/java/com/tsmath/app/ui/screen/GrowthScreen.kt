package com.tsmath.app.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.TimeUnit
import com.tsmath.app.data.model.HomeworkReport
import com.tsmath.app.data.model.UserRole

private fun wrongCount(report: HomeworkReport): Int =
    report.wrongNumbers.split(',').map { it.trim() }.filter { it.isNotEmpty() }.size

private fun practiceCount(report: HomeworkReport): Int =
    report.practiceNumbers.split(',').map { it.trim() }.filter { it.isNotEmpty() }.size

@Composable
fun GrowthScreen(
    reports: List<HomeworkReport>,
    students: List<com.tsmath.app.data.model.Student> = emptyList(),
    currentUserRole: UserRole = UserRole.Admin,
    currentStudentId: String? = null,
    linkedStudentIds: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    var selectedChildId by remember { mutableStateOf<String?>(null) }
    val effectiveLinkedIds = if (currentUserRole == UserRole.Parent && linkedStudentIds.size > 1) {
        selectedChildId?.let { listOf(it) } ?: linkedStudentIds
    } else {
        linkedStudentIds
    }
    val filteredReports = when (currentUserRole) {
        UserRole.Student -> if (currentStudentId != null) reports.filter { it.studentId == currentStudentId } else reports
        UserRole.Parent -> reports.filter { it.studentId in effectiveLinkedIds }
        else -> reports
    }
    var periodDays by remember { mutableStateOf(7) } // 7=1주, 30=1달, 60=2달
    var graphMode by remember { mutableStateOf(false) } // false = 막대, true = 꺾은선
    val nowDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
    val filtered = filteredReports.filter { r ->
        (nowDay - TimeUnit.MILLISECONDS.toDays(r.createdAtMillis)) <= periodDays
    }
    val byDay = filtered
        .groupBy { TimeUnit.MILLISECONDS.toDays(it.createdAtMillis) }
        .mapKeys { it.key }
        .toSortedMap()
    val dayKeys = byDay.keys.toList()
    val wrongByDay = dayKeys.map { d -> byDay.getValue(d).sumOf { wrongCount(it) }.toFloat() }
    val practiceByDay = dayKeys.map { d -> byDay.getValue(d).sumOf { practiceCount(it) }.toFloat() }
    val maxVal = (wrongByDay.maxOrNull() ?: 0f).coerceAtLeast(practiceByDay.maxOrNull() ?: 0f).coerceAtLeast(1f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(PaddingValues(24.dp)),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "성장도",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Text(
                text = "숙제 리포트 기반",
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
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                listOf(7 to "1주", 30 to "1달", 60 to "2달").forEach { (days, label) ->
                    val selected = periodDays == days
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clickable { periodDays = days }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                listOf(false to "막대그래프", true to "꺾은선그래프").forEach { (mode, label) ->
                    val selected = graphMode == mode
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clickable { graphMode = mode }
                    )
                }
            }
            val barColorWrong = androidx.compose.ui.graphics.Color(0xFFE53935)
            val barColorPractice = androidx.compose.ui.graphics.Color(0xFFFFB300)
            val gridLineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            val n = maxOf(dayKeys.size, 1)
            Column {
                // X축 레이블 (숙제 회차)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dayKeys.forEachIndexed { i, _ ->
                        Text(
                            text = "${i + 1}회",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(top = 4.dp, bottom = 20.dp)
                ) {
                    val w = size.width / (n + 1)
                    val hTotal = size.height * 0.85f
                    val strokeWidth = 4.dp.toPx()
                    val barWidth = w * 0.7f
                    
                    // Y축 그리드 라인 및 레이블
                    val yAxisSteps = 5
                    val stepValue = maxVal / yAxisSteps
                    for (i in 0..yAxisSteps) {
                        val yPos = size.height - (i.toFloat() / yAxisSteps) * hTotal
                        val value = (stepValue * i).toInt()
                        // 그리드 라인
                        drawLine(
                            color = gridLineColor,
                            start = Offset(0f, yPos),
                            end = Offset(size.width, yPos),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    
                    if (graphMode) {
                        // 꺾은선 그래프
                        if (wrongByDay.isNotEmpty()) {
                            val pathWrong = Path().apply {
                                wrongByDay.forEachIndexed { i, v ->
                                    val x = w * (i + 0.5f)
                                    val y = size.height - (v / maxVal).coerceIn(0f, 1f) * hTotal
                                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                                }
                            }
                            drawPath(pathWrong, barColorWrong, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                            // 점 표시
                            wrongByDay.forEachIndexed { i, v ->
                                val x = w * (i + 0.5f)
                                val y = size.height - (v / maxVal).coerceIn(0f, 1f) * hTotal
                                drawCircle(barColorWrong, radius = 4.dp.toPx(), center = Offset(x, y))
                            }
                        }
                        if (practiceByDay.isNotEmpty()) {
                            val pathPractice = Path().apply {
                                practiceByDay.forEachIndexed { i, v ->
                                    val x = w * (i + 0.5f)
                                    val y = size.height - (v / maxVal).coerceIn(0f, 1f) * hTotal
                                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                                }
                            }
                            drawPath(pathPractice, barColorPractice, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                            // 점 표시
                            practiceByDay.forEachIndexed { i, v ->
                                val x = w * (i + 0.5f)
                                val y = size.height - (v / maxVal).coerceIn(0f, 1f) * hTotal
                                drawCircle(barColorPractice, radius = 4.dp.toPx(), center = Offset(x, y))
                            }
                        }
                    } else {
                        // 막대 그래프
                        wrongByDay.forEachIndexed { i, v ->
                            val h = (v / maxVal).coerceIn(0f, 1f) * hTotal
                            val x = w * (i + 0.5f) - barWidth / 2
                            val y = size.height - h
                            drawRect(
                                color = barColorWrong,
                                topLeft = Offset(x, y),
                                size = androidx.compose.ui.geometry.Size(barWidth * 0.45f, h)
                            )
                        }
                        practiceByDay.forEachIndexed { i, v ->
                            val h = (v / maxVal).coerceIn(0f, 1f) * hTotal
                            val x = w * (i + 0.5f) - barWidth / 2 + barWidth * 0.5f
                            val y = size.height - h
                            drawRect(
                                color = barColorPractice,
                                topLeft = Offset(x, y),
                                size = androidx.compose.ui.geometry.Size(barWidth * 0.45f, h)
                            )
                        }
                    }
                }
                // Y축 레이블 (개수)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val yAxisSteps = 5
                    val stepValue = maxVal / yAxisSteps
                    for (i in 0..yAxisSteps) {
                        val value = (stepValue * (yAxisSteps - i)).toInt()
                        Text(
                            text = "$value",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Text(
                text = "빨강: 틀린 개수 · 노랑: 연습 필요 개수 (일자별)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}
