package com.tsmath.app.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.util.Locale

/**
 * 2단계: 자동 쉼표 — 숫자 포맷 및 한글 추출용 문제번호 문자열
 */
object CommaFormat {

    /** 한글 추출용: "1 2 15 20" 또는 "1,2,15,20" → "1, 2, 15, 20" */
    fun formatNumberListForExport(raw: String): String {
        val numbers = raw.split(*charArrayOf(' ', ',', '，', '\t'))
            .map { it.filter { c -> c.isDigit() } }
            .filter { it.isNotEmpty() }
            .mapNotNull { it.toIntOrNull() }
        return numbers.joinToString(", ")
    }

    /** 엔터/스페이스 시 자동으로 ", " 붙이기 — 현재 입력 중인 숫자 뒤에 구분자 추가 */
    fun onNumberListKeySubmit(current: String, appendCommaSpace: Boolean): String {
        val trimmed = current.trim()
        if (trimmed.isEmpty()) return ""
        val lastChar = trimmed.last()
        return if (appendCommaSpace && lastChar.isDigit()) {
            if (trimmed.endsWith(", ")) trimmed else "$trimmed, "
        } else trimmed
    }

    /** Long → "1,234,567" 형태 문자열 */
    fun formatWithComma(value: Long): String =
        java.text.DecimalFormat("#,###", java.text.DecimalFormatSymbols(Locale.US)).format(value)

    /** Int → "1,234,567" */
    fun formatWithComma(value: Int): String = formatWithComma(value.toLong())

    /** "1,234,567" → 1234567 (쉼표 제거 후 파싱). 잘못된 입력은 0 */
    fun parseCommaFormatted(input: String): Long {
        val digits = input.filter { it.isDigit() }
        return digits.toLongOrNull() ?: 0L
    }

    /** OutlinedTextField 등에 적용 시 입력/표시 시 자동 쉼표 */
    val CommaNumber: VisualTransformation = object : VisualTransformation {
        override fun filter(text: AnnotatedString): TransformedText {
            val digitsOnly = text.text.filter { it.isDigit() }
            val formatted = if (digitsOnly.isEmpty()) "" else formatWithComma(digitsOnly.toLongOrNull() ?: 0L)
            val offsetMapping = object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    val n = text.text.take(offset).count { it.isDigit() }
                    var i = 0
                    var j = 0
                    while (i < n && j < formatted.length) {
                        if (formatted[j].isDigit()) i++
                        j++
                    }
                    return j
                }
                override fun transformedToOriginal(offset: Int): Int {
                    val n = formatted.take(offset).count { it.isDigit() }
                    if (n == 0) return 0
                    var idx = 0
                    var count = 0
                    for (c in text.text) {
                        if (c.isDigit()) count++
                        if (count >= n) return idx + 1
                        idx++
                    }
                    return text.text.length
                }
            }
            return TransformedText(AnnotatedString(formatted), offsetMapping)
        }
    }
}
