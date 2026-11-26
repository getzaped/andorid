package com.orblabs.zaped.feature.askAi

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/**
 * The small slice of Markdown the assistant is asked to use: `**bold**`, `*italic*` /
 * `_italic_`, `` `code` ``, `- ` bullets and `#` headings (shown as bold lines). Anything
 * else is shown as written, so a stray symbol never breaks a reply.
 */
internal fun chatMarkdown(text: String, codeBackground: Color): AnnotatedString = buildAnnotatedString {
    val lines = text.lines()
    lines.forEachIndexed { index, line ->
        val trimmed = line.trimStart()
        when {
            trimmed.startsWith("#") -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                appendInline(trimmed.trimStart('#').trim(), codeBackground)
            }
            BulletPrefixes.any { trimmed.startsWith(it) } -> {
                append("•  ")
                appendInline(trimmed.substring(2).trimStart(), codeBackground)
            }
            else -> appendInline(line, codeBackground)
        }
        if (index < lines.lastIndex) append('\n')
    }
}

private val BulletPrefixes = listOf("- ", "* ", "• ")

private val InlinePattern = Regex("""\*\*(.+?)\*\*|`([^`]+)`|\*(?!\s)(.+?)(?<!\s)\*|(?<![\w])_(?!\s)(.+?)(?<!\s)_(?![\w])""")

private fun AnnotatedString.Builder.appendInline(text: String, codeBackground: Color) {
    var cursor = 0
    for (match in InlinePattern.findAll(text)) {
        append(text.substring(cursor, match.range.first))
        val (bold, code, italic, underscoreItalic) = match.destructured
        when {
            bold.isNotEmpty() -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(bold) }
            code.isNotEmpty() -> withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = codeBackground)) {
                append(code)
            }
            italic.isNotEmpty() -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(italic) }
            underscoreItalic.isNotEmpty() -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(underscoreItalic) }
        }
        cursor = match.range.last + 1
    }
    append(text.substring(cursor))
}
