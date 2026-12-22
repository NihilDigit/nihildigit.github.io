package dev.nihildigit.portfolio.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.em

private const val THIN_SPACE = '\u2006'
private const val WORD_JOINER = '\u2060'

private val OPENING_CJK_PUNCT = setOf('（', '「', '『', '《', '〈', '【', '〔', '“', '‘')
private val CLOSING_OR_STOP_CJK_PUNCT = setOf(
    '）', '」', '』', '》', '〉', '】', '〕', '”', '’',
    '，', '。', '、', '；', '：', '？', '！',
)
private val ALL_FULLWIDTH_PUNCT = OPENING_CJK_PUNCT + CLOSING_OR_STOP_CJK_PUNCT

private fun isCjkIdeograph(ch: Char): Boolean {
    val c = ch.code
    return (c in 0x4E00..0x9FFF) || (c in 0x3400..0x4DBF) || (c in 0x3000..0x303F) || (c in 0xFF00..0xFFEF)
}

private fun isCjkLetter(ch: Char): Boolean {
    val c = ch.code
    return (c in 0x4E00..0x9FFF) || (c in 0x3400..0x4DBF)
}

private fun isWesternWordChar(ch: Char): Boolean =
    ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch == '%' || ch == '+' || ch == '#'

/**
 * Lightweight CLREQ-informed CJK text composer:
 * 1. Dual-face script routing: Google Sans for Western/numerals, HarmonyOS Sans SC for CJK.
 * 2. CJK-Latin quarter-em spacing (`U+2006`) replacing loose ASCII spaces at script boundaries.
 * 3. Consecutive fullwidth punctuation squeeze (`-0.38em` on the leading mark of an adjacent pair).
 * 4. Kinsoku line-break binding (`U+2060` Word Joiner) to prevent orphaned closing/opening marks.
 */
fun composeEditorialText(
    raw: String,
    latinFamily: FontFamily,
    cjkFamily: FontFamily,
): AnnotatedString {
    if (raw.isEmpty()) return AnnotatedString("")

    // Fast path for pure Western strings: keep Google Sans untouched.
    var hasCjk = false
    for (ch in raw) {
        if (isCjkIdeograph(ch)) {
            hasCjk = true
            break
        }
    }
    if (!hasCjk) {
        return buildAnnotatedString {
            pushStyle(SpanStyle(fontFamily = latinFamily))
            append(raw)
            pop()
        }
    }

    // Step 1: Normalize CJK <-> Latin boundary spaces to CLREQ thin space (U+2006)
    val spaced = StringBuilder(raw.length + 16)
    var i = 0
    while (i < raw.length) {
        val ch = raw[i]
        if (ch == ' ' && spaced.isNotEmpty() && i + 1 < raw.length) {
            val prev = spaced[spaced.length - 1]
            val next = raw[i + 1]
            val cjkToWest = isCjkLetter(prev) && isWesternWordChar(next)
            val westToCjk = isWesternWordChar(prev) && isCjkLetter(next)
            if (cjkToWest || westToCjk) {
                spaced.append(THIN_SPACE)
                i++
                continue
            }
        }
        if (spaced.isNotEmpty()) {
            val prev = spaced[spaced.length - 1]
            if ((isCjkLetter(prev) && isWesternWordChar(ch)) || (isWesternWordChar(prev) && isCjkLetter(ch))) {
                spaced.append(THIN_SPACE)
            }
        }
        spaced.append(ch)
        i++
    }

    // Step 2: Emit coalesced dual-face runs with consecutive punctuation squeeze & kinsoku word-joiners
    val s = spaced.toString()
    return buildAnnotatedString {
        var idx = 0
        var openCjk: Boolean? = null
        fun closeRun() {
            if (openCjk != null) {
                pop()
                openCjk = null
            }
        }
        fun ensureRun(isCjk: Boolean) {
            if (openCjk != isCjk) {
                closeRun()
                pushStyle(SpanStyle(fontFamily = if (isCjk) cjkFamily else latinFamily))
                openCjk = isCjk
            }
        }
        while (idx < s.length) {
            val ch = s[idx]
            val next = if (idx + 1 < s.length) s[idx + 1] else null

            // Kinsoku: keep closing/stop marks attached to previous glyph
            if (ch in CLOSING_OR_STOP_CJK_PUNCT && idx > 0 && s[idx - 1] != '\n') {
                append(WORD_JOINER)
            }

            val isCjk = isCjkIdeograph(ch)
            val squeezePair = (ch in ALL_FULLWIDTH_PUNCT) && (next != null && next in ALL_FULLWIDTH_PUNCT)

            if (squeezePair) {
                closeRun()
                pushStyle(SpanStyle(fontFamily = cjkFamily, letterSpacing = (-0.38).em))
                append(ch)
                pop()
            } else {
                ensureRun(isCjk)
                append(ch)
            }

            // Kinsoku: keep opening marks attached to following glyph
            if (ch in OPENING_CJK_PUNCT && next != null && next != '\n') {
                append(WORD_JOINER)
            }
            idx++
        }
        closeRun()
    }
}

@Composable
fun EditorialText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    style: TextStyle = LocalTextStyle.current,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val latinFamily = LocalLatinFontFamily.current
    val cjkFamily = LocalCjkFontFamily.current
    val composed = remember(text, latinFamily, cjkFamily) {
        composeEditorialText(text, latinFamily, cjkFamily)
    }
    Text(
        text = composed,
        modifier = modifier,
        color = color,
        style = style,
        maxLines = maxLines,
        overflow = overflow,
    )
}
