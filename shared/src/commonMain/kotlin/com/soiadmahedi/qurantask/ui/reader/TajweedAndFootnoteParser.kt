package com.soiadmahedi.qurantask.ui.reader

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.TranslationFootnote

/**
 * Parsed translation output containing clean inline text (with superscript footnote markers)
 * and extracted footnote explanations.
 */
data class ParsedTranslationContent(
    val text: AnnotatedString,
    val footnotes: List<TranslationFootnote>,
)

/**
 * Parses inline Tajweed bracket markup (`[h:1[ٱ][l[ل]`) and `<fn>` translation footnotes
 * cleanly without external JSON/HTML dependencies.
 */
object TajweedAndFootnoteParser {

    fun parseTajweedMarkup(
        markup: String,
        baseColor: Color,
        isDarkTheme: Boolean,
        trailingAyahMarker: String? = null,
    ): AnnotatedString {
        return buildAnnotatedString {
            var pushDepth = 0
            var index = 0
            val len = markup.length

            while (index < len) {
                val ch = markup[index]
                if (ch == '[') {
                    val ruleSpecEnd = findTajweedTagSpecEnd(markup, index + 1)
                    if (ruleSpecEnd != -1) {
                        val ruleCode = markup[index + 1]
                        val ruleColor = colorForTajweedCode(ruleCode, isDarkTheme) ?: baseColor
                        pushStyle(SpanStyle(color = ruleColor))
                        pushDepth++
                        index = ruleSpecEnd + 1
                        continue
                    }
                } else if (ch == ']' && pushDepth > 0) {
                    pop()
                    pushDepth--
                    index++
                    continue
                }
                append(ch)
                index++
            }

            while (pushDepth > 0) {
                pop()
                pushDepth--
            }

            if (!trailingAyahMarker.isNullOrBlank()) {
                append(' ')
                withStyle(SpanStyle(color = baseColor.copy(alpha = 0.78f))) {
                    append(trailingAyahMarker)
                }
            }
        }
    }

    fun parseTranslation(
        rawText: String,
        footnotesJson: String?,
        footnoteColor: Color,
    ): ParsedTranslationContent {
        val annotated = buildAnnotatedString {
            var index = 0
            val len = rawText.length
            while (index < len) {
                val openIdx = rawText.indexOf("<fn", index)
                if (openIdx == -1) {
                    append(rawText.substring(index))
                    break
                }
                if (openIdx > index) {
                    append(rawText.substring(index, openIdx))
                }
                val gtIdx = rawText.indexOf('>', openIdx)
                val closeIdx = if (gtIdx != -1) rawText.indexOf("</fn>", gtIdx + 1) else -1
                if (gtIdx == -1 || closeIdx == -1) {
                    append(rawText.substring(openIdx))
                    break
                }
                val marker = rawText.substring(gtIdx + 1, closeIdx).trim()
                if (marker.isNotEmpty()) {
                    withStyle(
                        SpanStyle(
                            color = footnoteColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            baselineShift = BaselineShift.Superscript,
                        )
                    ) {
                        append("[$marker]")
                    }
                }
                index = closeIdx + 5 // length of "</fn>"
            }
        }

        return ParsedTranslationContent(
            text = annotated,
            footnotes = parseFootnotesJson(footnotesJson),
        )
    }

    /**
     * Parses `[{"index": 1, "text": "..."}, ...]` footnote arrays using a pure-Kotlin scanner.
     */
    fun parseFootnotesJson(json: String?): List<TranslationFootnote> {
        if (json.isNullOrBlank()) return emptyList()
        val results = mutableListOf<TranslationFootnote>()
        var i = 0
        val n = json.length

        while (i < n) {
            if (json[i] == '{') {
                val objEnd = findMatchingBrace(json, i)
                if (objEnd == -1) break
                val objBody = json.substring(i + 1, objEnd)
                val fields = parseJsonObjectFields(objBody)
                val idx = fields["index"]?.trim().orEmpty()
                val body = fields["text"]?.trim().orEmpty()
                if (body.isNotEmpty()) {
                    results.add(
                        TranslationFootnote(
                            index = idx.ifEmpty { (results.size + 1).toString() },
                            text = body,
                        )
                    )
                }
                i = objEnd + 1
            } else {
                i++
            }
        }
        return results
    }

    private fun findTajweedTagSpecEnd(markup: String, start: Int): Int {
        val len = markup.length
        if (start >= len) return -1
        val code = markup[start]
        if (code !in 'a'..'z' && code !in 'A'..'Z') return -1
        var p = start + 1
        if (p < len && markup[p] == ':') {
            p++
            val digitsStart = p
            while (p < len && markup[p] in '0'..'9') p++
            if (p == digitsStart) return -1
        }
        return if (p < len && markup[p] == '[') p else -1
    }

    private fun colorForTajweedCode(code: Char, isDark: Boolean): Color? = when (code.lowercaseChar()) {
        // Silent / Hamzat Wasl / Lam Shamsiyyah / Assimilated consonants
        'h', 's', 'l', 'b', 'd' -> if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
        // Normal Madd / 'Arid Lis-Sukun (2-4-6 harakat)
        'n', 'p' -> if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
        // Permissible / Obligatory / Necessary Madd (4-6 harakat)
        'o', 'm' -> if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
        // Qalqalah (Echoing)
        'q' -> if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
        // Ghunnah (Nasalization)
        'g' -> if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
        // Idgham & Iqlab
        'a', 'u', 'w', 'i' -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
        // Ikhfa Haqiqi
        'f' -> if (isDark) Color(0xFFC084FC) else Color(0xFF9333EA)
        // Ikhfa Shafawi
        'c' -> if (isDark) Color(0xFFF472B6) else Color(0xFFDB2777)
        else -> null
    }

    private fun findMatchingBrace(text: String, openPos: Int): Int {
        var inString = false
        var escape = false
        var depth = 0
        for (i in openPos until text.length) {
            val c = text[i]
            if (escape) {
                escape = false
                continue
            }
            if (c == '\\' && inString) {
                escape = true
                continue
            }
            if (c == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (c == '{') depth++
                else if (c == '}') {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }

    private fun parseJsonObjectFields(body: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        var i = 0
        val n = body.length

        while (i < n) {
            while (i < n && body[i] != '"') i++
            if (i >= n) break
            val (key, afterKey) = readJsonString(body, i)
            i = afterKey
            while (i < n && body[i] != ':') i++
            if (i >= n) break
            i++ // skip ':'
            while (i < n && body[i].isWhitespace()) i++
            if (i >= n) break

            if (body[i] == '"') {
                val (value, afterVal) = readJsonString(body, i)
                map[key] = value
                i = afterVal
            } else {
                val start = i
                while (i < n && body[i] != ',' && body[i] != '}') i++
                map[key] = body.substring(start, i).trim()
            }
        }
        return map
    }

    private fun readJsonString(text: String, quoteStart: Int): Pair<String, Int> {
        val sb = StringBuilder()
        var i = quoteStart + 1
        val n = text.length
        while (i < n) {
            val c = text[i]
            if (c == '"') {
                return sb.toString() to (i + 1)
            }
            if (c == '\\' && i + 1 < n) {
                val next = text[i + 1]
                when (next) {
                    '"' -> sb.append('"')
                    '\\' -> sb.append('\\')
                    '/' -> sb.append('/')
                    'b' -> sb.append('\b')
                    'f' -> sb.append('\u000C')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    'u' -> if (i + 5 < n) {
                        val hex = text.substring(i + 2, i + 6).toIntOrNull(16)
                        if (hex != null) {
                            sb.append(hex.toChar())
                            i += 4
                        }
                    }
                    else -> sb.append(next)
                }
                i += 2
            } else {
                sb.append(c)
                i++
            }
        }
        return sb.toString() to n
    }
}

