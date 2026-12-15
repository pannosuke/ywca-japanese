@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package dev.ericallerton.yoruben.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ericallerton.yoruben.core.KanjiEntry
import dev.ericallerton.yoruben.core.KanjiWord
import dev.ericallerton.yoruben.core.Ruby

private const val KEISEI = "\u5f62\u58f0"
private val englishRun = Regex("""[A-Za-z“"(][A-Za-z0-9 ,.;:'’“”"()\-/!?]*[A-Za-z0-9.”")!?]""")

private enum class KanjiTag { MEANING, SOUND, ON, KUN }

@Composable
fun KanjiCard(entry: KanjiEntry, known: Set<Char>) {
    val value = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = KanjiColors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                val marked = if (entry.reading.isBlank()) entry.kanji else "${entry.kanji}[${entry.reading}]"
                RubyText(
                    marked,
                    TextStyle(fontFamily = Jp, fontSize = 40.sp, lineHeight = 48.sp, fontWeight = FontWeight.Medium),
                    known,
                )
                if (entry.gloss.isNotBlank()) {
                    Spacer(Modifier.width(12.dp))
                    Text(
                        entry.gloss,
                        fontFamily = Jp,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
            HorizontalDivider(
                Modifier.padding(top = 8.dp, bottom = 4.dp),
                1.dp,
                MaterialTheme.colorScheme.outline,
            )
            KanjiRow("部首[ぶしゅ]", known) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(entry.radical.glyph, fontFamily = Jp, fontSize = 18.sp, color = value.color)
                    Text(entry.radical.name, style = value.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Text("・", style = value, color = MaterialTheme.colorScheme.outline)
                    MaybeRuby("${entry.strokes} 画[かく]", value, known)
                    if (entry.radical.en.isNotBlank()) En(entry.radical.en)
                }
            }
            KanjiRow("なりたち", known) {
                MaybeRuby(
                    entry.nari.categoryRuby,
                    TextStyle(
                        fontFamily = Jp,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    known,
                )
                val meaning = entry.nari.meaningPart
                val sound = entry.nari.soundPart
                if (entry.nari.category == KEISEI && meaning != null && sound != null) {
                    FlowRow(
                        Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(meaning.glyph, style = value, softWrap = false, maxLines = 1)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                meaning.kana,
                                style = value.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                                softWrap = false,
                                maxLines = 1,
                            )
                            Spacer(Modifier.width(6.dp))
                            Tag(KanjiTag.MEANING, known)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("＋", style = value.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Spacer(Modifier.width(4.dp))
                            Text(sound.glyph, style = value, softWrap = false, maxLines = 1)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                sound.kana,
                                style = value.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                                softWrap = false,
                                maxLines = 1,
                            )
                            Spacer(Modifier.width(6.dp))
                            Tag(KanjiTag.SOUND, known)
                        }
                    }
                } else if (entry.nari.text.isNotBlank()) {
                    NariText(entry.nari.text, value, known)
                }
            }
            if (entry.on.isNotEmpty() || entry.kun.isNotEmpty()) {
                KanjiRow("よみ", known) {
                    if (entry.on.isNotEmpty()) Readings(KanjiTag.ON, entry.on, value, known)
                    if (entry.kun.isNotEmpty()) {
                        if (entry.on.isNotEmpty()) Spacer(Modifier.height(4.dp))
                        Readings(KanjiTag.KUN, entry.kun, value, known)
                    }
                }
            }
            if (entry.words.isNotEmpty()) {
                KanjiRow("ことば", known) {
                    entry.words.forEachIndexed { index, word ->
                        if (index > 0) Spacer(Modifier.height(4.dp))
                        WordLine(word, value, known)
                    }
                }
            }
        }
    }
}

@Composable
private fun KanjiRow(label: String, known: Set<Char>, content: @Composable () -> Unit) {
    Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.width(64.dp).padding(top = 3.dp)) {
            MaybeRuby(
                label,
                TextStyle(
                    fontFamily = Jp,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = KanjiColors.label,
                ),
                known,
                readingSize = 8.sp,
                readingColor = KanjiColors.label,
            )
        }
        Column(Modifier.weight(1f)) { content() }
    }
}

@Composable
private fun En(text: String) {
    Text(
        text,
        fontFamily = Jp,
        fontSize = 12.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp),
    )
}

@Composable
private fun Tag(kind: KanjiTag, known: Set<Char>) {
    val bg = when (kind) {
        KanjiTag.MEANING -> KanjiColors.meaningBg
        KanjiTag.KUN -> KanjiColors.kunBg
        KanjiTag.SOUND, KanjiTag.ON -> KanjiColors.soundBg
    }
    val fg = when (kind) {
        KanjiTag.MEANING -> KanjiColors.meaningFg
        KanjiTag.KUN -> KanjiColors.kunFg
        KanjiTag.SOUND, KanjiTag.ON -> KanjiColors.soundFg
    }
    val label = when (kind) {
        KanjiTag.MEANING -> "意味[いみ]"
        KanjiTag.KUN -> "訓[くん]"
        KanjiTag.SOUND, KanjiTag.ON -> "音[おん]"
    }
    Surface(shape = RoundedCornerShape(9.dp), color = bg) {
        RubyText(
            label,
            TextStyle(fontFamily = Jp, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg),
            known,
            Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            readingSize = 7.5.sp,
            readingColor = fg,
        )
    }
}

@Composable
private fun Readings(kind: KanjiTag, readings: List<String>, value: TextStyle, known: Set<Char>) {
    FlowRow {
        Tag(kind, known)
        Spacer(Modifier.width(8.dp))
        readings.forEachIndexed { index, reading ->
            if (index > 0) {
                Text("・", style = value, color = MaterialTheme.colorScheme.outline)
            }
            Text(reading, style = value, softWrap = false, overflow = TextOverflow.Visible, maxLines = 1)
        }
    }
}

@Composable
private fun WordLine(word: KanjiWord, value: TextStyle, known: Set<Char>) {
    Row(verticalAlignment = Alignment.Bottom) {
        if (word.ruby.isNotBlank()) {
            RubyText(word.ruby, value, known)
        } else {
            Text(word.plain, style = value, softWrap = false, maxLines = 1)
            if (word.kana.isNotBlank()) {
                Spacer(Modifier.width(6.dp))
                Text(
                    word.kana,
                    style = value.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    softWrap = false,
                    maxLines = 1,
                )
            }
        }
        if (word.en.isNotBlank()) En(word.en)
    }
}

@Composable
private fun NariText(text: String, value: TextStyle, known: Set<Char>) {
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (bit in nariBits(text)) {
            when (bit.first) {
                "meaning" -> Tag(KanjiTag.MEANING, known)
                "sound" -> Tag(KanjiTag.SOUND, known)
                "en" -> En(bit.second)
                else -> {
                    Ruby.words(bit.second, known).forEach { word ->
                        RubyText(wordMarkup(word), value, known)
                    }
                }
            }
        }
    }
}

private fun wordMarkup(word: List<dev.ericallerton.yoruben.core.RubyPiece>): String = buildString {
    word.forEach { piece ->
        if (piece.reading.isNotEmpty()) append(piece.base).append('[').append(piece.reading).append(']')
        else append(piece.base)
    }
}

private fun nariBits(text: String): List<Pair<String, String>> {
    val marks = listOf("（ 意味[いみ]）" to "meaning", "（ 音[おん]）" to "sound")
    val out = mutableListOf<Pair<String, String>>()
    var i = 0
    while (i < text.length) {
        val mark = marks.firstOrNull { text.startsWith(it.first, i) }
        if (mark != null) {
            out += mark.second to ""
            i += mark.first.length
            continue
        }
        val next = marks.map { text.indexOf(it.first, i) }.filter { it >= 0 }.minOrNull() ?: text.length
        englishAndRuby(text.substring(i, next), out)
        i = next
    }
    return out
}

private fun englishAndRuby(chunk: String, out: MutableList<Pair<String, String>>) {
    var at = 0
    for (match in englishRun.findAll(chunk)) {
        if (match.range.first > at) out += "ruby" to chunk.substring(at, match.range.first)
        out += "en" to match.value
        at = match.range.last + 1
    }
    if (at < chunk.length) out += "ruby" to chunk.substring(at)
}
