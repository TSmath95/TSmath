package com.tsmath.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tsmath.app.data.model.HomeworkAssignment
import com.tsmath.app.data.model.Student
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val MAX_CLASS_NAMES = 3

/** 카드에 표시할 퀘스트 한 건 (숙제 + 완료 여부) */
data class QuestItem(
    val homework: HomeworkAssignment,
    val completed: Boolean
)

/** 카톡 공유용 복사 문구 한 줄 생성 */
fun formatQuestCopyLine(studentName: String, hw: HomeworkAssignment): String {
    val dueStr = if (hw.dueDateMillis > 0) {
        SimpleDateFormat("M/d (E)", Locale.KOREAN).format(Date(hw.dueDateMillis))
    } else "마감일 없음"
    return "[TSmath 오늘의 퀘스트] $studentName 학생, 오늘의 숙제는 ${hw.title}: ${hw.problemNumbers.ifEmpty { "-" }} 입니다. 마감: $dueStr"
}

/** FIFA 카드 스타일 — 그라데이션 강도 강화 (고급스러운 톤) */
private fun cardGradient(grade: Int): Brush {
    val (c1, c2, c3) = when {
        grade >= 10 -> Triple(Color(0xFFE8D252), Color(0xFFD4AF37), Color(0xFF8B6914))
        grade >= 7  -> Triple(Color(0xFF7E6DD4), Color(0xFF5C6BC0), Color(0xFF3949AB))
        grade >= 4  -> Triple(Color(0xFF4DB6AC), Color(0xFF26A69A), Color(0xFF00897B))
        else        -> Triple(Color(0xFF64B5F6), Color(0xFF42A5F5), Color(0xFF1E88E5))
    }
    return Brush.linearGradient(colors = listOf(c1, c2, c3))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StudentCard(
    student: Student,
    classNames: List<String> = emptyList(),
    questItems: List<QuestItem> = emptyList(),
    onCopyQuests: (() -> Unit)? = null,
    onToggleComplete: ((homeworkId: String, completed: Boolean) -> Unit)? = null,
    onArrivalClick: (() -> Unit)? = null,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = tween(200), label = "scale"
    )
    val borderWidth = if (isSelected) 3.dp else 2.dp
    val hasQuests = questItems.isNotEmpty()
    val allCompleted = hasQuests && questItems.all { it.completed }

    fun copyToClipboardAndToast() {
        if (questItems.isEmpty()) return
        val lines = questItems.map { formatQuestCopyLine(student.name, it.homework) }
        val text = lines.joinToString("\n\n")
        clipboard?.setPrimaryClip(ClipData.newPlainText("TSmath 퀘스트", text))
        Toast.makeText(context, "숙제 내용이 복사되었습니다. 카톡에 붙여넣으세요!", Toast.LENGTH_SHORT).show()
        onCopyQuests?.invoke()
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = borderWidth,
                brush = cardGradient(student.grade),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(28.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onArrivalClick != null) {
                        TextButton(onClick = onArrivalClick) {
                            Text("도착 알림", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (hasQuests && onCopyQuests != null) {
                        IconButton(
                            onClick = { copyToClipboardAndToast() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "숙제 공유",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (hasQuests) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (allCompleted) "완료 ✅" else "진행 중 🔥",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (allCompleted) {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = student.name.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = student.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${student.grade}학년",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (student.school.isNotEmpty()) {
                Text(
                    text = student.school,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            if (classNames.isNotEmpty()) {
                Text(
                    text = classNames.take(MAX_CLASS_NAMES).joinToString(" · ").let {
                        if (classNames.size > MAX_CLASS_NAMES) "$it 외" else it
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = tween(220))
            ) {
                Text(
                    text = "오늘의 퀘스트",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(bottom = 6.dp)
                )
                if (questItems.isEmpty()) {
                    Text(
                        text = "진행 중인 퀘스트가 없습니다",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                } else {
                    questItems.take(5).forEach { item ->
                        val hw = item.homework
                        val displayText = buildString {
                            append(hw.title)
                            if (hw.content.isNotEmpty()) append(" · ").append(hw.content)
                            if (hw.problemNumbers.isNotEmpty()) append(" (문항: ${hw.problemNumbers})")
                        }.trim().ifEmpty { "숙제" }
                        val textColor = if (item.completed) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .combinedClickable(
                                    onClick = { },
                                    onLongClick = { copyToClipboardAndToast() }
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onToggleComplete != null) {
                                Checkbox(
                                    checked = item.completed,
                                    onCheckedChange = { checked -> onToggleComplete(hw.id, checked == true) },
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = displayText,
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (questItems.size > 5) {
                        Text(
                            text = "외 ${questItems.size - 5}건",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
