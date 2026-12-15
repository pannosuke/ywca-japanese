@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package dev.ericallerton.yoruben.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ericallerton.yoruben.core.Ruby

@Composable
fun MaybeRuby(
    text: String,
    style: TextStyle,
    known: Set<Char>,
    modifier: Modifier = Modifier,
    readingSize: TextUnit = 11.sp,
    readingColor: Color? = null,
) {
    if ('[' in text || Ruby.bareKanji(text, known).isNotEmpty()) {
        RubyText(text, style, known, modifier, readingSize, readingColor)
    } else {
        Text(text, style = style, modifier = modifier)
    }
}

@Composable
fun RubyText(
    markup: String,
    style: TextStyle,
    known: Set<Char>,
    modifier: Modifier = Modifier,
    readingSize: TextUnit = 11.sp,
    readingColor: Color? = null,
) {
    val words = Ruby.words(markup, known)
    val reading = readingColor ?: MaterialTheme.colorScheme.onSurfaceVariant
    val readingLine = if (readingSize == 11.sp) 13.sp else (readingSize.value * 13f / 11f).sp
    val readingGap = if (readingSize == 11.sp) 13.dp else (readingSize.value * 13f / 11f).dp
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        words.forEach { word ->
            Row(verticalAlignment = Alignment.Bottom) {
                word.forEach { piece ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (piece.reading.isNotEmpty()) {
                            Text(
                                piece.reading,
                                fontFamily = Jp,
                                fontSize = readingSize,
                                lineHeight = readingLine,
                                color = reading,
                                textAlign = TextAlign.Center,
                                softWrap = false,
                                overflow = TextOverflow.Visible,
                                maxLines = 1,
                            )
                        } else {
                            Spacer(Modifier.height(readingGap))
                        }
                        Text(
                            piece.base,
                            style = style,
                            textAlign = TextAlign.Center,
                            softWrap = false,
                            overflow = TextOverflow.Visible,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
