package com.example.healthdiary.controller.common

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

private val BOLD = Regex("""\*\*(.+?)\*\*""")
private val BULLET = Regex("""^\s*[-*]\s+""")

fun markdown(text: String): AnnotatedString = buildAnnotatedString {
    text.lines().forEachIndexed { index, line ->
        if (index > 0) append("\n")
        appendBold(line.replace(BULLET, "• "))
    }
}

private fun AnnotatedString.Builder.appendBold(line: String) {
    var from = 0
    BOLD.findAll(line).forEach { match ->
        append(line.substring(from, match.range.first))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(match.groupValues[1]) }
        from = match.range.last + 1
    }
    append(line.substring(from))
}
